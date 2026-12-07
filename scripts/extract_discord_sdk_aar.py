#!/usr/bin/env python3
"""Extract and validate the Android AAR from Discord's SDK download."""

import argparse
import hashlib
import os
from pathlib import Path
from pathlib import PurePosixPath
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
    candidate_files: list[Path] = []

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
                    valid_candidates = []
                    for entry in candidates:
                        with tempfile.NamedTemporaryFile(
                            dir=destination.parent,
                            prefix=f".{destination.name}.candidate.",
                            delete=False,
                        ) as candidate_file:
                            candidate_path = Path(candidate_file.name)
                        candidate_files.append(candidate_path)
                        with bundle.open(entry) as source, candidate_path.open(
                            "wb"
                        ) as output:
                            shutil.copyfileobj(source, output)
                        if is_sdk_aar(candidate_path):
                            valid_candidates.append(
                                (
                                    entry.filename,
                                    sha256(candidate_path),
                                    candidate_path,
                                    "release" in {
                                        part.casefold()
                                        for part in PurePosixPath(entry.filename).parts
                                    },
                                )
                            )

                    if not valid_candidates:
                        raise ValueError(
                            f"None of the {len(candidates)} {SDK_AAR_NAME} files "
                            "in the SDK bundle contains the required Discord "
                            "Prefab package."
                        )
                    release_candidates = [
                        candidate for candidate in valid_candidates if candidate[3]
                    ]
                    preferred_candidates = release_candidates or valid_candidates
                    distinct_digests = {
                        candidate[1] for candidate in preferred_candidates
                    }
                    if len(distinct_digests) > 1:
                        candidate_paths = ", ".join(
                            candidate[0] for candidate in preferred_candidates
                        )
                        variant = "release " if release_candidates else ""
                        raise ValueError(
                            f"The SDK bundle contains multiple different "
                            f"Prefab-enabled {variant}{SDK_AAR_NAME} files: "
                            f"{candidate_paths}."
                        )
                    shutil.copyfile(preferred_candidates[0][2], temporary_path)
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
        for candidate_path in candidate_files:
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
