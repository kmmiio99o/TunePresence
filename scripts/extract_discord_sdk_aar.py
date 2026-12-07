#!/usr/bin/env python3
"""Extract and validate the Android AAR from Discord's SDK download."""

import argparse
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


def extract_sdk_aar(download: Path, destination: Path) -> None:
    destination.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.NamedTemporaryFile(
        dir=destination.parent, prefix=f".{destination.name}.", delete=False
    ) as temporary:
        temporary_path = Path(temporary.name)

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
                    if len(candidates) != 1:
                        raise ValueError(
                            f"Expected exactly one {SDK_AAR_NAME} in the SDK bundle; "
                            f"found {len(candidates)}."
                        )
                    with bundle.open(candidates[0]) as source, temporary_path.open(
                        "wb"
                    ) as output:
                        shutil.copyfileobj(source, output)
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


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("download", type=Path)
    parser.add_argument("destination", type=Path)
    args = parser.parse_args()
    extract_sdk_aar(args.download, args.destination)
    print(f"Prepared and validated {args.destination}.")


if __name__ == "__main__":
    main()
