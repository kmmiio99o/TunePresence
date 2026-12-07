import tempfile
import unittest
import zipfile
from pathlib import Path

from scripts.extract_discord_sdk_aar import extract_sdk_aar, is_sdk_aar


PREFAB_FILES = (
    "prefab/prefab.json",
    "prefab/modules/discord_partner_sdk/module.json",
)


class ExtractDiscordSdkAarTest(unittest.TestCase):
    def setUp(self) -> None:
        self.temporary_directory = tempfile.TemporaryDirectory()
        self.addCleanup(self.temporary_directory.cleanup)
        self.root = Path(self.temporary_directory.name)

    def make_aar(self, path: Path) -> None:
        with zipfile.ZipFile(path, "w") as archive:
            archive.writestr("AndroidManifest.xml", "<manifest/>")
            for entry in PREFAB_FILES:
                archive.writestr(entry, "{}")

    def make_bundle(
        self, path: Path, aar_paths: list[tuple[Path, str]]
    ) -> None:
        with zipfile.ZipFile(path, "w") as archive:
            for aar, variant in aar_paths:
                archive.write(aar, f"SDK/lib/{variant}/discord_partner_sdk.aar")

    def test_extracts_prefab_aar_from_sdk_bundle(self) -> None:
        aar = self.root / "source.aar"
        self.make_aar(aar)
        bundle = self.root / "sdk.zip"
        with zipfile.ZipFile(bundle, "w") as archive:
            archive.write(aar, "DiscordSocialSdk/android/discord_partner_sdk.aar")

        destination = self.root / "app/libs/discord_partner_sdk.aar"
        extract_sdk_aar(bundle, destination)

        self.assertTrue(is_sdk_aar(destination))
        self.assertEqual(aar.read_bytes(), destination.read_bytes())

    def test_accepts_direct_prefab_aar(self) -> None:
        aar = self.root / "discord_partner_sdk.aar"
        self.make_aar(aar)
        destination = self.root / "output.aar"

        extract_sdk_aar(aar, destination)

        self.assertEqual(aar.read_bytes(), destination.read_bytes())

    def test_rejects_bundle_without_sdk_aar(self) -> None:
        bundle = self.root / "sdk.zip"
        with zipfile.ZipFile(bundle, "w") as archive:
            archive.writestr("readme.txt", "No Android SDK")
        destination = self.root / "output.aar"

        with self.assertRaisesRegex(ValueError, "Could not find"):
            extract_sdk_aar(bundle, destination)

        self.assertFalse(destination.exists())

    def test_accepts_identical_duplicate_sdk_aars(self) -> None:
        aar = self.root / "source.aar"
        self.make_aar(aar)
        bundle = self.root / "sdk.zip"
        self.make_bundle(bundle, [(aar, "release"), (aar, "backup")])
        destination = self.root / "output.aar"

        extract_sdk_aar(bundle, destination)

        self.assertEqual(aar.read_bytes(), destination.read_bytes())

    def test_prefers_release_aar_over_debug_aar(self) -> None:
        debug = self.root / "debug.aar"
        release = self.root / "release.aar"
        self.make_aar(debug)
        with zipfile.ZipFile(release, "w") as archive:
            archive.writestr("AndroidManifest.xml", "<manifest/>")
            for entry in PREFAB_FILES:
                archive.writestr(entry, "{}")
            archive.writestr("variant.txt", "release build")
        bundle = self.root / "sdk.zip"
        self.make_bundle(bundle, [(debug, "debug"), (release, "release")])
        destination = self.root / "output.aar"

        extract_sdk_aar(bundle, destination)

        self.assertEqual(release.read_bytes(), destination.read_bytes())

    def test_reports_distinct_valid_sdk_aars(self) -> None:
        first = self.root / "first.aar"
        second = self.root / "second.aar"
        self.make_aar(first)
        with zipfile.ZipFile(second, "w") as archive:
            archive.writestr("AndroidManifest.xml", "<manifest/>")
            for entry in PREFAB_FILES:
                archive.writestr(entry, "{}")
            archive.writestr("variant.txt", "different SDK build")
        bundle = self.root / "sdk.zip"
        self.make_bundle(bundle, [(first, "variant-a"), (second, "variant-b")])

        with self.assertRaisesRegex(ValueError, "multiple different"):
            extract_sdk_aar(bundle, self.root / "output.aar")

    def test_rejects_aar_without_discord_prefab_package(self) -> None:
        aar = self.root / "source.aar"
        with zipfile.ZipFile(aar, "w") as archive:
            archive.writestr("AndroidManifest.xml", "<manifest/>")
        bundle = self.root / "sdk.zip"
        with zipfile.ZipFile(bundle, "w") as archive:
            archive.write(aar, "discord_partner_sdk.aar")

        with self.assertRaisesRegex(ValueError, "Prefab package"):
            extract_sdk_aar(bundle, self.root / "output.aar")


if __name__ == "__main__":
    unittest.main()
