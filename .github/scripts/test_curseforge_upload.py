"""Tests for curseforge_upload.py: the full release matrix against a stand-in CurseForge. No token or network needed.

Run from the repository root: python3 -m unittest discover -s .github/scripts -p 'test_*.py'
"""
import io
import json
import os
import re
import shutil
import tempfile
import unittest
import zipfile
from email.parser import BytesParser
from email.policy import HTTP
from pathlib import Path
from unittest import mock

import curseforge_upload as cf

REPO = Path(__file__).resolve().parents[2]
VERSION = "1.3.0"
PROJECT = "1764995"
CHANGELOG = f"# {VERSION}\n\n- New behaviors.\n\n# 1.2.0\n\n- Older notes.\n"

# One jar per Minecraft version and loader, 14 in all: the same matrix as Better World Generation.
MATRIX = {
    "1.20.1": ["fabric", "forge"],
    "1.21.1": ["fabric", "forge", "neoforge"],
    "26.1.2": ["fabric", "forge", "neoforge"],
    "26.2": ["fabric", "forge", "neoforge"],
    "26.3": ["fabric", "forge", "neoforge"],
}
MINECRAFT = list(MATRIX)
CELLS = [(minecraft, loader) for minecraft, loaders in MATRIX.items() for loader in loaders]
LOADER_NAMES = {"fabric": "Fabric", "forge": "Forge", "neoforge": "NeoForge"}


def jar_file_name(minecraft, loader, version=VERSION):
    return f"villagersalive-{version}+mc{minecraft}-{loader}.jar"


def descriptors(minecraft, loader, version=VERSION, declared_minecraft=None):
    """The mod descriptor a real jar of this cell carries, as {path: text}."""
    declared = declared_minecraft or minecraft
    if loader == "fabric":
        return {"fabric.mod.json": json.dumps({
            "schemaVersion": 1, "id": "villagersalive", "version": version,
            "depends": {"fabricloader": ">=0.16.14", "minecraft": declared, "java": ">=21"}})}
    if loader == "forge":
        return {"META-INF/mods.toml": f'''modLoader="javafml"
loaderVersion="[0,)"
license="MIT"

[[mods]]
modId="villagersalive"
version="{version}"

[[dependencies.villagersalive]]
modId="forge"
mandatory=true
versionRange="[52,53)"

[[dependencies.villagersalive]]
modId="minecraft"
mandatory=true
versionRange="[{declared}]"
''', "pack.mcmeta": '{"pack": {"description": "Villagers Are Alive! resources", "pack_format": 34}}',
                "META-INF/MANIFEST.MF": "Manifest-Version: 1.0\nMixinConfigs: villagersalive.mixins.json\n"}
    return {"META-INF/neoforge.mods.toml": f'''modLoader="javafml"
loaderVersion="[4,)"
license="MIT"

[[mods]]
modId="villagersalive"
version="{version}"

[[dependencies.villagersalive]]
modId="neoforge"
type="required"
versionRange="[21.1.200,21.2)"

[[dependencies.villagersalive]]
modId="minecraft"
type="required"
versionRange="[{declared}]"
'''}


def write_jar(path, files):
    with zipfile.ZipFile(path, "w") as archive:
        archive.writestr("com/buildwithoutreason/villagersalive/VillagersAlive.class", path.name)
        for name, text in files.items():
            archive.writestr(name, text)


class FakeCurseForge:
    """Answers like CurseForge's upload API and records every upload."""

    TYPES = [{"id": 5, "slug": "minecraft-1-20"}, {"id": 6, "slug": "minecraft-1-21"}, {"id": 7, "slug": "minecraft-26-1"},
             {"id": 8, "slug": "minecraft-26-2"}, {"id": 9, "slug": "minecraft-26-3"}, {"id": 50, "slug": "bukkit"},
             {"id": 68441, "slug": "modloader"}, {"id": 75208, "slug": "environment"}]

    def __init__(self, token, missing=(), fail_on_upload=None):
        self.token = token
        self.uploads = []
        self.fail_on_upload = fail_on_upload
        type_of = {name: 5 if name.startswith("1.20") else 6 if name.startswith("1.21") else 7 if name.startswith("26.1") else
                   8 if name == "26.2" else 9 for name in MINECRAFT}
        versions = [(name, type_id) for name, type_id in type_of.items()]
        versions += [("1.21.1", 50)]  # the same name under another game version type
        versions += [(name, 68441) for name in ("Forge", "Fabric", "NeoForge", "Quilt")]
        versions += [(name, 75208) for name in ("Client", "Server")]
        self.versions = [{"id": 1000 + index, "gameVersionTypeID": type_id, "name": name}
                         for index, (name, type_id) in enumerate(versions) if name not in missing]
        self.names = {v["id"]: v["name"] for v in self.versions}

    def call(self, path, data=None, content_type=None):
        if path == "/game/versions":
            return self.versions
        if path == "/game/version-types":
            return self.TYPES
        assert path == f"/projects/{PROJECT}/upload-file", path
        if self.fail_on_upload is not None and len(self.uploads) == self.fail_on_upload:
            raise cf.ReleaseError(f"CurseForge answered 500 for {path}: down")
        message = BytesParser(policy=HTTP).parsebytes(
            f"Content-Type: {content_type}\r\n\r\n".encode() + data)
        parts = {part.get_param("name", header="content-disposition"): part for part in message.iter_parts()}
        file_part = parts["file"]
        self.uploads.append({"metadata": json.loads(parts["metadata"].get_content()),
                             "filename": file_part.get_filename(),
                             "bytes": file_part.get_payload(decode=True)})
        return {"id": 9000 + len(self.uploads)}


class ReleaseTest(unittest.TestCase):
    def setUp(self):
        self.root = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.root)
        (self.root / "gradle.properties").write_text(
            f"mod_id=villagersalive\nmod_name=Villagers Are Alive!\nmod_version={VERSION}\n")
        (self.root / "CHANGELOG.md").write_text(CHANGELOG)
        self.jars = self.root / "build" / "release"
        self.jars.mkdir(parents=True)
        for minecraft in MINECRAFT:
            self.add_target(minecraft)
        self.fake = None
        os.environ["CURSEFORGE_TOKEN"] = "test-token"
        self.addCleanup(os.environ.pop, "CURSEFORGE_TOKEN", None)

    def add_target(self, minecraft, folder=None):
        target = self.root / "versions" / (folder or minecraft)
        target.mkdir(parents=True)
        loaders = MATRIX.get(minecraft, ["fabric", "neoforge"])
        (target / "version.properties").write_text(
            f"minecraft_version={minecraft}\nloaders={','.join(loaders)}\njava_version=21\n")
        for loader in loaders:
            write_jar(self.jars / jar_file_name(minecraft, loader), descriptors(minecraft, loader))

    def run_script(self, *args, **fake_options):
        lines = []

        def connect(token):
            self.fake = FakeCurseForge(token, **fake_options)
            return self.fake

        cf.run(list(args), root=self.root, connect=connect, out=lines.append)
        return "\n".join(lines)

    def assert_fails(self, message, *args, **fake_options):
        with self.assertRaises(cf.ReleaseError) as caught:
            self.run_script(*args, **fake_options)
        self.assertIn(message, str(caught.exception))
        if self.fake:
            self.assertEqual(self.fake.uploads, [], "nothing may be uploaded after a failed check")
        return str(caught.exception)


class MatrixTest(ReleaseTest):
    def test_one_target_per_cell_in_release_order(self):
        targets = cf.release_targets(self.root)
        self.assertEqual(len(targets), 14)
        self.assertEqual(sorted((t.minecraft, t.loader) for t in targets), sorted(CELLS))
        self.assertEqual([t.minecraft for t in targets][:4], ["1.20.1", "1.20.1", "1.21.1", "1.21.1"])
        self.assertEqual([t.minecraft for t in targets][-3:], ["26.3"] * 3)
        self.assertEqual([t.loader for t in targets][-3:], ["fabric", "forge", "neoforge"])

    def test_verify_accepts_the_full_matrix(self):
        output = self.run_script("--verify")
        self.assertIn("14 jars, one per build target.", output)
        self.assertIsNone(self.fake, "--verify must not contact CurseForge")

    def test_dry_run_shows_every_jar_with_its_name_and_tags(self):
        output = self.run_script("--tag", f"v{VERSION}", "--dry-run")
        for minecraft, loader in CELLS:
            name = f"Villagers Are Alive! {VERSION} for {LOADER_NAMES[loader]} {minecraft}"
            line = next(line for line in output.splitlines() if line.startswith(jar_file_name(minecraft, loader)))
            self.assertIn(f'"{name}"', line)
            self.assertIn(f"{minecraft}, {LOADER_NAMES[loader]}, Client, Server", line)
            self.assertNotIn("requires", line)
        self.assertIn("- New behaviors.", output)
        self.assertNotIn("Older notes", output)
        self.assertIsNone(self.fake, "--dry-run must not contact CurseForge")

    def test_check_resolves_every_tag_and_uploads_nothing(self):
        output = self.run_script("--tag", f"v{VERSION}", "--check", "--notes-out", str(self.root / "notes.md"))
        self.assertIn("All CurseForge tags found.", output)
        self.assertEqual(self.fake.uploads, [])
        self.assertEqual((self.root / "notes.md").read_text(), "- New behaviors.\n")

    def test_upload_publishes_each_jar_once_with_its_own_metadata(self):
        self.run_script("--tag", f"v{VERSION}", "--project", PROJECT)
        uploads = {upload["filename"]: upload for upload in self.fake.uploads}
        self.assertEqual(len(self.fake.uploads), 14)
        self.assertEqual(set(uploads), {jar_file_name(mc, loader) for mc, loader in CELLS})
        bukkit_1_21_1 = next(v["id"] for v in self.fake.versions if v["gameVersionTypeID"] == 50)
        for minecraft, loader in CELLS:
            with self.subTest(minecraft=minecraft, loader=loader):
                upload = uploads[jar_file_name(minecraft, loader)]
                metadata = upload["metadata"]
                self.assertEqual(upload["bytes"], (self.jars / upload["filename"]).read_bytes())
                self.assertEqual(metadata["displayName"],
                                 f"Villagers Are Alive! {VERSION} for {LOADER_NAMES[loader]} {minecraft}")
                self.assertEqual(sorted(self.fake.names[i] for i in metadata["gameVersions"]),
                                 sorted([minecraft, LOADER_NAMES[loader], "Client", "Server"]))
                self.assertNotIn(bukkit_1_21_1, metadata["gameVersions"])
                self.assertEqual(metadata["releaseType"], "release")
                self.assertEqual(metadata["changelog"], "- New behaviors.\n")
                self.assertEqual(metadata["changelogType"], "markdown")
                self.assertNotIn("relations", metadata)


class FailureTest(ReleaseTest):
    def test_missing_jar(self):
        (self.jars / jar_file_name("1.21.1", "neoforge")).unlink()
        self.assert_fails("Missing villagersalive-1.3.0+mc1.21.1-neoforge.jar", "--tag", f"v{VERSION}",
                          "--project", PROJECT)

    def test_unexpected_jar(self):
        write_jar(self.jars / "villagersalive-1.21.x-1.3.0.jar", descriptors("1.21.1", "fabric"))
        self.assert_fails("Unexpected villagersalive-1.21.x-1.3.0.jar", "--verify")

    def test_jar_for_another_minecraft_version(self):
        write_jar(self.jars / jar_file_name("26.2", "fabric"), descriptors("26.2", "fabric", declared_minecraft="26.3"))
        self.assert_fails("declares Minecraft 26.3, not 26.2", "--verify")

    def test_neoforge_jar_for_another_minecraft_version(self):
        write_jar(self.jars / jar_file_name("26.2", "neoforge"),
                  descriptors("26.2", "neoforge", declared_minecraft="26.2,26.3"))
        self.assert_fails("declares Minecraft [26.2,26.3], not [26.2]", "--verify")

    def test_jar_with_another_mod_version(self):
        write_jar(self.jars / jar_file_name("1.21.1", "fabric"), descriptors("1.21.1", "fabric", version="1.2.0"))
        self.assert_fails("mod version is 1.2.0, not 1.3.0", "--verify")

    def test_jar_built_for_another_loader(self):
        write_jar(self.jars / jar_file_name("1.21.1", "neoforge"), descriptors("1.21.1", "fabric"))
        self.assert_fails("expected only META-INF/neoforge.mods.toml for NeoForge, found fabric.mod.json", "--verify")

    def test_multi_loader_jar(self):
        files = descriptors("26.3", "fabric") | descriptors("26.3", "neoforge")
        write_jar(self.jars / jar_file_name("26.3", "fabric"), files)
        self.assert_fails("expected only fabric.mod.json for Fabric", "--verify")

    def test_damaged_jar(self):
        (self.jars / jar_file_name("1.20.1", "fabric")).write_bytes(b"not a zip")
        self.assert_fails("villagersalive-1.3.0+mc1.20.1-fabric.jar: not a valid jar", "--verify")

    def test_forge_jar_without_pack_mcmeta(self):
        files = descriptors("1.20.1", "forge")
        del files["pack.mcmeta"]
        write_jar(self.jars / jar_file_name("1.20.1", "forge"), files)
        self.assert_fails("has no pack.mcmeta", "--verify")

    def test_forge_jar_without_mixin_config_in_its_manifest(self):
        files = descriptors("26.3", "forge")
        files["META-INF/MANIFEST.MF"] = "Manifest-Version: 1.0\n"
        write_jar(self.jars / jar_file_name("26.3", "forge"), files)
        self.assert_fails("its manifest names no mixin config", "--verify")

    def test_forge_jar_for_another_minecraft_version(self):
        write_jar(self.jars / jar_file_name("1.21.1", "forge"), descriptors("1.21.1", "forge", declared_minecraft="1.21"))
        self.assert_fails("declares Minecraft [1.21], not [1.21.1]", "--verify")

    def test_version_with_an_unknown_loader(self):
        props = self.root / "versions" / "26.3" / "version.properties"
        props.write_text(props.read_text().replace("loaders=fabric,forge,neoforge", "loaders=fabric,quilt"))
        self.assert_fails("versions/26.3: unknown loader 'quilt'", "--verify")

    def test_required_mod_without_curseforge_project(self):
        files = descriptors("1.21.1", "fabric")
        metadata = json.loads(files["fabric.mod.json"])
        metadata["depends"]["fabric-api"] = "*"
        write_jar(self.jars / jar_file_name("1.21.1", "fabric"), {"fabric.mod.json": json.dumps(metadata)})
        self.assert_fails("requires fabric-api, which has no CurseForge project", "--verify")

    def test_folder_that_is_not_its_minecraft_version(self):
        self.add_target("26.3", folder="26.4")
        self.assert_fails("versions/26.4: minecraft_version is 26.3, not 26.4", "--verify")

    def test_tag_that_is_not_mod_version(self):
        self.assert_fails("Tag v1.3.1 does not match mod_version 1.3.0", "--tag", "v1.3.1", "--project", PROJECT)

    def test_missing_changelog_section(self):
        (self.root / "CHANGELOG.md").write_text("# 1.2.0\n\n- Older notes.\n")
        self.assert_fails("CHANGELOG.md has no section '# 1.3.0'", "--tag", f"v{VERSION}", "--project", PROJECT)

    def test_unknown_curseforge_tags_stop_every_upload(self):
        message = self.assert_fails("CurseForge tags that can't be used", "--tag", f"v{VERSION}", "--project",
                                    PROJECT, missing=("26.3", "NeoForge"))
        self.assertIn("26.3 (minecraft): no such tag", message)
        self.assertIn("NeoForge (loader): no such tag", message)

    def test_missing_token(self):
        os.environ.pop("CURSEFORGE_TOKEN")
        self.assert_fails("CURSEFORGE_TOKEN is not set", "--tag", f"v{VERSION}", "--check")

    def test_failed_upload_names_the_jars_left(self):
        with self.assertRaises(cf.ReleaseError) as caught:
            self.run_script("--tag", f"v{VERSION}", "--project", PROJECT, fail_on_upload=12)
        self.assertEqual(len(self.fake.uploads), 12)
        left = str(caught.exception).split("Not uploaded: ")[1].split(", ")
        self.assertEqual(len(left), 2)
        self.assertNotIn(self.fake.uploads[-1]["filename"], left)


class RepositoryTest(unittest.TestCase):
    def test_versions_folder_builds_the_release_matrix(self):
        targets = cf.release_targets(REPO)
        self.assertEqual(sorted((t.minecraft, t.loader) for t in targets), sorted(CELLS),
                         "update MATRIX here when a version or loader is added or dropped")

    def test_jar_names_match_the_gradle_build(self):
        build = (REPO / "build.gradle").read_text()
        self.assertIn('version = "${rootProject.mod_version}+mc${mcVersion}-${loaderName}"', build)
        self.assertIn("base.archivesName = rootProject.mod_id", build)
        properties = cf.read_properties(REPO / "gradle.properties")
        self.assertEqual(properties["mod_id"], "villagersalive")
        for target in cf.release_targets(REPO):
            self.assertEqual(cf.jar_name("villagersalive", VERSION, target),
                             f"villagersalive-{VERSION}+mc{target.minecraft}-{target.loader}.jar")

    def test_workflow_pins_actions_and_keeps_the_token_in_the_publish_job(self):
        workflow = (REPO / ".github" / "workflows" / "build.yml").read_text()
        for action in re.findall(r"uses:\s*(\S+)", workflow):
            self.assertRegex(action, r"@[0-9a-f]{40}$", f"{action} is not pinned to a commit")
        build, publish = workflow.split("\n  publish:\n")
        self.assertNotIn("secrets.", build)
        self.assertIn("contents: read", build)
        self.assertIn("environment: release", publish)
        self.assertIn("contents: write", publish)


if __name__ == "__main__":
    unittest.main()
