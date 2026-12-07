#!/usr/bin/env python3
"""Extract and validate the Android AAR from Discord's SDK download."""

import argparse
import hashlib
import os
from pathlib import Path
import shutil
import tempfile
import zipfile


SDK_AAR_NAME = "discord_partner_sdk.aar"
PREFAB_FILES = {
    "prefab/prefab.json",
    "prefab/modules/discord_partner_sdk/module.json",
}


def is_sdk_aar(path: Path) -> bool:
    try:
        with zipfile.ZipFile(path) as aar:
            return PREFAB_FILES.issubset(set(aar.namelist()))
    except (OSError, zipfile.BadZipFile):
        return False


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as source:
        for chunk in iter(lambda: source.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def extract_sdk_aar(download: Path, destination: Path) -> None:
    destination.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.NamedTemporaryFile(
        dir=destination.parent, prefix=f".{destination.name}.", delete=False
    ) as temporary:
        temporary_path = Path(temporary.name)
    with tempfile.NamedTemporaryFile(
        dir=destination.parent, prefix=f".{destination.name}.candidate.", delete=False
    ) as candidate_file:
        candidate_path = Path(candidate_file.name)

    try:
        if is_sdk_aar(download):
            shutil.copyfile(download, temporary_path)
        else:
            try:
                with zipfile.ZipFile(download) as bundle:
                    candidates = [
                        entry
                        for entry in bundle.infolist()
                        if Path(entry.filename).name == SDK_AAR_NAME
                        and not entry.is_dir()
                    ]
                    if not candidates:
                        raise ValueError(
                            f"Could not find {SDK_AAR_NAME} in the SDK bundle."
                        )
                    selected_digest = None
                    selected_path = None
                    for entry in candidates:
                        with bundle.open(entry) as source, candidate_path.open(
                            "wb"
                        ) as output:
                            shutil.copyfileobj(source, output)
                        if not is_sdk_aar(candidate_path):
                            continue

                        candidate_digest = sha256(candidate_path)
                        if selected_digest is None:
                            shutil.copyfile(candidate_path, temporary_path)
                            selected_digest = candidate_digest
                            selected_path = entry.filename
                        elif candidate_digest != selected_digest:
                            raise ValueError(
                                "The SDK bundle contains multiple different "
                                f"Prefab-enabled {SDK_AAR_NAME} files: "
                                f"{selected_path} and {entry.filename}."
                            )
                    if selected_digest is None:
                        raise ValueError(
                            f"None of the {len(candidates)} {SDK_AAR_NAME} files "
                            "in the SDK bundle contains the required Discord "
                            "Prefab package."
                        )
            except zipfile.BadZipFile as error:
                raise ValueError(
                    "The Discord SDK download is neither a valid AAR nor a valid ZIP bundle."
                ) from error

        if not is_sdk_aar(temporary_path):
            raise ValueError(
                f"The downloaded {SDK_AAR_NAME} is missing the Discord Social SDK "
                "Prefab package required by the native build."
            )
        os.replace(temporary_path, destination)
    finally:
        temporary_path.unlink(missing_ok=True)
        candidate_path.unlink(missing_ok=True)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("download", type=Path)
    parser.add_argument("destination", type=Path)
    args = parser.parse_args()
    extract_sdk_aar(args.download, args.destination)
    print(f"Prepared and validated {args.destination}.")


if __name__ == "__main__":
    main()
