# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
# Purpose: Package only an independently verified, owner-signed release APK.
# Responsibility: Fail closed on artifact identity, certificate and distribution prerequisites.

"""Validate an already signed APK; never create keys, sign code or publish a release."""

import argparse
import hashlib
import json
from pathlib import Path
import re
import shutil
import subprocess
import zipfile

METADATA = dict(
    line.split("=", 1)
    for line in (Path(__file__).resolve().parents[1] / "config/release.properties")
    .read_text(encoding="utf-8")
    .splitlines()
    if line and not line.startswith("#")
)
VERSION = METADATA["versionName"]
VERSION_CODE = int(METADATA["versionCode"])
if not re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+", VERSION):
    raise ValueError("Invalid release version")
DOCUMENTS = (
    "RELEASE_NOTES.md",
    "INSTALLATION.md",
    "KNOWN_ISSUES.md",
    "PRIVACY.md",
    "THIRD_PARTY_NOTICES.md",
)


def validate_identity(badging: str, certificate: str, expected_digest: str) -> None:
    """Reject wrong versions, debug builds and certificates outside owner authorization.

    Args:
        badging: Successful aapt dump badging output for the actual APK.
        certificate: Successful apksigner verify --print-certs output.
        expected_digest: Owner-approved SHA-256 certificate fingerprint, not a private key.

    Raises:
        ValueError: If any mandatory artifact identity constraint is not met.
    """
    digest = expected_digest.replace(":", "").lower()

    if not re.fullmatch(r"[0-9a-f]{64}", digest):
        raise ValueError("An approved certificate SHA-256 fingerprint is required")

    identity = re.findall(
        r"^package: name='([^']+)' versionCode='([^']+)' versionName='([^']+)'",
        badging,
        re.MULTILINE,
    )
    minimum_sdk = re.findall(r"^sdkVersion:'([^']+)'$", badging, re.MULTILINE)
    target_sdk = re.findall(r"^targetSdkVersion:'([^']+)'$", badging, re.MULTILINE)
    expected = [("com.eido.select", str(VERSION_CODE), VERSION)]

    if identity != expected or minimum_sdk != ["29"] or target_sdk != ["36"] or "application-debuggable" in badging:
        raise ValueError("APK identity or release configuration does not match the release")

    observed = re.findall(r"Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]+)", certificate)

    if [value.lower() for value in observed] != [digest] or "Android Debug" in certificate:
        raise ValueError("APK is not signed solely by the approved distribution certificate")


def validate_archive(apk: Path) -> None:
    """Reject optional weights and missing/altered upstream notices; ZIP and integrity failures propagate."""
    with zipfile.ZipFile(apk) as archive:
        weights = [
            name for name in archive.namelist() if name.endswith((".litertlm", ".gguf", ".traineddata", ".tflite"))
        ]

    if weights:
        raise ValueError("Optional model weights must not be bundled in the release APK")

    notices = Path(__file__).resolve().parents[1] / "licenses"
    with zipfile.ZipFile(apk) as archive:
        for source in notices.rglob("*"):
            if not source.is_file():
                continue
            entry = "assets/" + source.relative_to(notices).as_posix()
            if entry not in archive.namelist() or archive.read(entry) != source.read_bytes():
                raise ValueError(f"Missing or altered upstream notice: {entry}")


def package(apk: Path, output: Path, revision: str) -> None:
    """Copy validated distribution inputs to a new directory and hash the exact final bytes.

    The caller must validate identity/signature first. Existing output directories are rejected
    to prevent stale artifacts from being silently reused. Source documents must all exist.
    """
    root = Path(__file__).resolve().parents[1]
    documents = root / f"docs/release/v{VERSION}"

    for name in DOCUMENTS:
        if not (documents / name).is_file():
            raise FileNotFoundError(f"Missing distribution document: {name}")

    output.mkdir(parents=True, exist_ok=False)
    target = output / f"EIDO-Select-v{VERSION}.apk"
    shutil.copyfile(apk, target)

    for name in DOCUMENTS:
        shutil.copyfile(documents / name, output / name)

    (output / "PROVENANCE.json").write_text(
        json.dumps({"revision": revision, "version": VERSION, "versionCode": VERSION_CODE}, indent=2) + "\n",
        encoding="utf-8",
    )

    shutil.copyfile(root / "LICENSE", output / "LICENSE.txt")

    checksums = []

    for path in sorted(output.iterdir()):
        with path.open("rb") as stream:
            checksum = hashlib.file_digest(stream, "sha256").hexdigest()

        checksums.append(f"{checksum}  {path.name}")

    (output / "SHA256SUMS.txt").write_text("\n".join(checksums) + "\n", encoding="utf-8")


def main() -> None:
    """Verify tools' successful output before producing distribution artifacts; errors fail the CLI."""
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apk", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--apksigner", required=True)
    parser.add_argument("--aapt", required=True)
    parser.add_argument("--certificate-sha256", required=True)
    args = parser.parse_args()

    certificate = subprocess.check_output(
        [args.apksigner, "verify", "--verbose", "--print-certs", str(args.apk)],
        text=True,
    )
    badging = subprocess.check_output([args.aapt, "dump", "badging", str(args.apk)], text=True)
    validate_identity(badging, certificate, args.certificate_sha256)
    validate_archive(args.apk)

    root = Path(__file__).resolve().parents[1]
    revision = subprocess.check_output(["git", "rev-parse", "HEAD"], cwd=root, text=True).strip()
    package(args.apk, args.output, revision)


if __name__ == "__main__":
    main()
