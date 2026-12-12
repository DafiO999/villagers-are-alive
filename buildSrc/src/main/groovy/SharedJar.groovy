import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import groovy.text.SimpleTemplateEngine
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.*
import org.gradle.api.provider.*
import org.gradle.api.tasks.*
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes
import org.objectweb.asm.commons.ClassRemapper
import org.objectweb.asm.commons.Remapper

import java.util.jar.Attributes
import java.util.jar.Manifest
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

/** Bundles compiled implementations under distinct packages so only the matching mixins and code load. */
abstract class SharedJar extends DefaultTask {
    @InputFiles @PathSensitive(PathSensitivity.NAME_ONLY)
    abstract ConfigurableFileCollection getReleaseJars()

    @InputDirectory @PathSensitive(PathSensitivity.RELATIVE)
    abstract DirectoryProperty getBootstrap()

    @InputFile @PathSensitive(PathSensitivity.NONE)
    abstract RegularFileProperty getNeoForgeMetadata()

    @Input abstract MapProperty<String, String> getVariantKeys()
    @Input abstract MapProperty<String, String> getNeoForgeRanges()
    @Input abstract Property<String> getModVersion()
    @OutputFile abstract RegularFileProperty getArchive()

    private static final String MOD_PACKAGE = 'com/buildwithoutreason/villagersalive/'
    private static final String MIXIN_PACKAGE = MOD_PACKAGE + 'mixin/'
    private static final String BOOTSTRAP_PACKAGE = MOD_PACKAGE.replace('/', '.') + 'shared.'
    private static final String MIXIN_CONFIG = 'villagersalive.mixins.json'

    @TaskAction
    void pack() {
        File output = archive.get().asFile
        output.parentFile.mkdirs()
        Map<String, File> sources = releaseJars.files.collectEntries { [(it.name): it] }
        Map<String, Map<String, File>> loaders = [:].withDefault { [:] }
        variantKeys.get().each { name, key ->
            def (loader, minecraft) = key.split('/')
            loaders[loader][minecraft] = sources[name]
        }

        output.withOutputStream { stream ->
            new ZipOutputStream(stream).withCloseable { zip ->
                Manifest manifest = new Manifest()
                manifest.mainAttributes.put(Attributes.Name.MANIFEST_VERSION, '1.0')
                if (loaders.containsKey('fabric')) {
                    SharedJar.withJar(loaders.fabric.values().first()) { jar ->
                        Attributes original = new Manifest(jar.getInputStream(jar.getEntry('META-INF/MANIFEST.MF'))).mainAttributes
                        ['Fabric-Mapping-Namespace', 'Fabric-Loom-Mixin-Remap-Type', 'Fabric-Jar-Type'].each { name ->
                            String value = original.getValue(name)
                            if (value != null) manifest.mainAttributes.putValue(name, value)
                        }
                    }
                }
                ByteArrayOutputStream manifestBytes = new ByteArrayOutputStream()
                manifest.write(manifestBytes)
                SharedJar.write(zip, 'META-INF/MANIFEST.MF', manifestBytes.toByteArray())

                SharedJar.withJar(sources.values().first()) { jar ->
                    ['LICENSE', 'villagersalive.png'].each { name -> SharedJar.write(zip, name, SharedJar.read(jar, name)) }
                }
                File classes = bootstrap.get().asFile
                classes.eachFileRecurse { file ->
                    if (file.file) SharedJar.write(zip, classes.toPath().relativize(file.toPath()).join('/'), file.bytes)
                }
                loaders.each { loader, variants -> packLoader(zip, loader, variants) }
            }
        }
    }

    protected void packLoader(ZipOutputStream zip, String loader, Map<String, File> variants) {
        String mixinFile = "villagersalive-${loader}.mixins.json"
        String bootstrapClass = BOOTSTRAP_PACKAGE + (loader == 'fabric' ? 'FabricBundle' : 'NeoForgeBundle')
        List<String> versions = variants.keySet().sort { a, b -> Preprocess.compare(a, b) }
        List<String> catalog = []
        Map mixinConfig
        SharedJar.withJar(variants[versions.first()]) { jar ->
            mixinConfig = SharedJar.parseJson(jar, MIXIN_CONFIG)
            if (loader == 'fabric') {
                Map metadata = SharedJar.parseJson(jar, 'fabric.mod.json')
                metadata.entrypoints.main = [bootstrapClass]
                metadata.mixins = [mixinFile]
                metadata.depends.minecraft = versions
                SharedJar.writeJson(zip, 'fabric.mod.json', metadata)
            } else {
                String text = new SimpleTemplateEngine().createTemplate(neoForgeMetadata.get().asFile.getText('UTF-8')).make([
                    version: modVersion.get(),
                    neoforge_range: versions.collect { neoForgeRanges.get()[it] }.join(','),
                    minecraft_range: versions.collect { "[${it}]" }.join(','),
                    mixin_config: mixinFile
                ]).toString()
                SharedJar.write(zip, 'META-INF/neoforge.mods.toml', text.getBytes('UTF-8'))
            }
        }
        ['mixins', 'client', 'server'].each { mixinConfig.remove(it) }
        mixinConfig.plugin = bootstrapClass + '$Mixins'
        writeJson(zip, mixinFile, mixinConfig)

        versions.each { minecraft ->
            String variant = "${loader}.v${minecraft.replace('.', '_')}"
            SharedJar.withJar(variants[minecraft]) { jar ->
                Map config = SharedJar.parseJson(jar, MIXIN_CONFIG)
                catalog.add("${minecraft}=${variant}")
                ['mixins', 'client', 'server'].each { side ->
                    catalog.add("${minecraft}.${side}=${(config[side] ?: []).join(',')}")
                }
                SharedJar.packClasses(zip, jar, variant)
            }
        }
        write(zip, "villagersalive-${loader}-variants.properties", (catalog.join('\n') + '\n').getBytes('UTF-8'))
    }

    private static void packClasses(ZipOutputStream zip, ZipFile jar, String variant) {
        String path = variant.replace('.', '/') + '/'
        Remapper remapper = new Remapper(Opcodes.ASM9) {
            @Override
            String map(String name) {
                if (name.startsWith(MIXIN_PACKAGE)) return MIXIN_PACKAGE + path + name.substring(MIXIN_PACKAGE.length())
                if (name.startsWith(MOD_PACKAGE)) return MOD_PACKAGE + 'variant/' + path + name.substring(MOD_PACKAGE.length())
                return name
            }
        }
        jar.entries().each { entry ->
            if (!entry.name.endsWith('.class')) return
            // The shared bootstrap owns the loader entry point and calls the selected variant directly.
            if (entry.name.startsWith(MOD_PACKAGE + 'fabric/') || entry.name.startsWith(MOD_PACKAGE + 'neoforge/')) return
            if (!entry.name.startsWith(MOD_PACKAGE)) throw new GradleException("Unexpected class in ${jar.name}: ${entry.name}")
            ClassReader reader = new ClassReader(read(jar, entry.name))
            ClassWriter writer = new ClassWriter(0)
            reader.accept(new ClassRemapper(writer, remapper), 0)
            write(zip, remapper.map(reader.className) + '.class', writer.toByteArray())
        }
    }

    private static void withJar(File file, Closure action) {
        new ZipFile(file).withCloseable(action)
    }

    private static byte[] read(ZipFile jar, String name) {
        ZipEntry entry = jar.getEntry(name)
        if (entry == null) throw new GradleException("Missing ${name} in ${jar.name}")
        return jar.getInputStream(entry).withCloseable { it.bytes }
    }

    private static Map parseJson(ZipFile jar, String name) {
        return new JsonSlurper().parse(read(jar, name)) as Map
    }

    private static void writeJson(ZipOutputStream zip, String name, Map data) {
        write(zip, name, (JsonOutput.prettyPrint(JsonOutput.toJson(data)) + '\n').getBytes('UTF-8'))
    }

    private static void write(ZipOutputStream zip, String name, byte[] bytes) {
        ZipEntry entry = new ZipEntry(name)
        entry.time = 0
        zip.putNextEntry(entry)
        zip.write(bytes)
        zip.closeEntry()
    }
}
