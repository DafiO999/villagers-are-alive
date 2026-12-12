import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.*

/**
 * Copies source roots into one directory, resolving version directives line by line.
 *
 * <pre>
 * //#if MC >= 1.21.5 && FABRIC
 * //$ activeOnNewerVersions();
 * //#else
 * olderCode();
 * //#endif
 * </pre>
 *
 * Lines of the selected branch lose a leading {@code //$ } marker; lines of other branches become blank, so
 * compiler line numbers still match the original files. Conditions support MC comparisons, FABRIC, FORGE, NEOFORGE,
 * {@code !}, {@code &&} and {@code ||}.
 */
abstract class Preprocess extends DefaultTask {
    @InputFiles @PathSensitive(PathSensitivity.RELATIVE) @SkipWhenEmpty @IgnoreEmptyDirectories
    abstract ConfigurableFileCollection getRoots()
    @Input abstract Property<String> getMinecraft()
    @Input abstract Property<String> getLoader()
    @OutputDirectory abstract DirectoryProperty getOutput()

    private static final Set<String> TEXT = ['java', 'json', 'toml', 'mcmeta', 'txt', 'properties'] as Set

    @TaskAction
    void run() {
        File out = output.get().asFile
        out.deleteDir()
        out.mkdirs()
        roots.files.findAll { it.directory }.each { File root ->
            root.eachFileRecurse { File file ->
                if (file.directory) return
                File target = new File(out, root.toPath().relativize(file.toPath()).toString())
                target.parentFile.mkdirs()
                String extension = file.name.contains('.') ? file.name.substring(file.name.lastIndexOf('.') + 1) : ''
                if (TEXT.contains(extension)) target.setText(process(file.getText('UTF-8'), file.path), 'UTF-8')
                else target.bytes = file.bytes
            }
        }
    }

    String process(String text, String origin) {
        List<String> result = []
        // Each frame: [parentActive, branchTaken, currentActive]
        List<boolean[]> stack = []
        boolean active = true
        int number = 0
        for (String line : text.split('\n', -1)) {
            number++
            String trimmed = line.trim()
            if (trimmed.startsWith('//#if ')) {
                boolean value = active && evaluate(trimmed.substring(6), origin, number)
                stack.add([active, value, value] as boolean[])
                active = value
                result.add('')
            } else if (trimmed.startsWith('//#elif ')) {
                boolean[] frame = frame(stack, origin, number)
                boolean value = frame[0] && !frame[1] && evaluate(trimmed.substring(8), origin, number)
                frame[1] = frame[1] || value
                active = value
                result.add('')
            } else if (trimmed == '//#else') {
                boolean[] frame = frame(stack, origin, number)
                active = frame[0] && !frame[1]
                frame[1] = true
                result.add('')
            } else if (trimmed == '//#endif') {
                boolean[] frame = frame(stack, origin, number)
                stack.removeLast()
                active = frame[0]
                result.add('')
            } else if (!active) {
                result.add('')
            } else {
                result.add(line.replaceFirst(/^(\s*)\/\/\$ ?/, '$1'))
            }
        }
        if (!stack.isEmpty()) throw new IllegalStateException("$origin: unterminated //#if")
        return result.join('\n')
    }

    static boolean[] frame(List<boolean[]> stack, String origin, int number) {
        if (stack.isEmpty()) throw new IllegalStateException("$origin:$number: directive without //#if")
        return stack.last()
    }

    boolean evaluate(String expression, String origin, int number) {
        expression.split(/\|\|/).any { String any ->
            any.split(/&&/).every { String part -> evaluateAtom(part.trim(), origin, number) }
        }
    }

    boolean evaluateAtom(String atom, String origin, int number) {
        if (atom.startsWith('!')) return !evaluateAtom(atom.substring(1).trim(), origin, number)
        if (atom == 'FABRIC' || atom == 'FORGE' || atom == 'NEOFORGE') return loader.get().equalsIgnoreCase(atom)
        def match = atom =~ /^MC\s*(>=|<=|==|!=|>|<)\s*([0-9.]+)$/
        if (!match.matches()) throw new IllegalStateException("$origin:$number: cannot evaluate '$atom'")
        int comparison = compare(minecraft.get(), match.group(2))
        switch (match.group(1)) {
            case '>=': return comparison >= 0
            case '<=': return comparison <= 0
            case '>': return comparison > 0
            case '<': return comparison < 0
            case '==': return comparison == 0
            default: return comparison != 0
        }
    }

    static int compare(String a, String b) {
        List<Integer> left = a.tokenize('.').collect { it as int }
        List<Integer> right = b.tokenize('.').collect { it as int }
        for (int i = 0; i < Math.max(left.size(), right.size()); i++) {
            int difference = (i < left.size() ? left[i] : 0) - (i < right.size() ? right[i] : 0)
            if (difference != 0) return difference
        }
        return 0
    }
}
