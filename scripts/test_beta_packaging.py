# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
# Purpose: Verify rejection of unsafe distribution artifacts without real signing credentials.
# Responsibility: Exercise artifact identity and weight-exclusion gates with synthetic fixtures.

"""Run with python -m unittest discover -s scripts -p test_beta_packaging.py."""

from pathlib import Path
import tempfile
import unittest
import zipfile

from package_beta import validate_archive, validate_identity

DIGEST = "ab" * 32
BADGING = (
    "package: name='com.eido.select' versionCode='18' versionName='0.1.0-beta.1'\n"
    "sdkVersion:'29'\ntargetSdkVersion:'36'\n"
)
CERTIFICATE = f"Signer #1 certificate DN: CN=Synthetic fixture\nSigner #1 certificate SHA-256 digest: {DIGEST}"


class BetaPackagingTest(unittest.TestCase):
    """Keep unsigned/debug/wrong-version/model-bearing packages outside distribution."""

    def test_authorized_identity(self) -> None:
        """Accept only the expected release identity and matching synthetic fingerprint."""
        validate_identity(BADGING, CERTIFICATE, DIGEST)

    def test_wrong_version_or_debug_flag(self) -> None:
        """Reject version drift and debuggability even with a matching certificate."""
        for badging in (BADGING.replace("18", "17"), BADGING + "application-debuggable"):
            with self.subTest(badging=badging), self.assertRaises(ValueError):
                validate_identity(badging, CERTIFICATE, DIGEST)

    def test_label_cannot_spoof_package_identity(self) -> None:
        """Only the anchored package record can authorize identity; a label containing expected text cannot."""
        badging = BADGING.replace("com.eido.select", "com.example.wrong")
        badging += "application-label: package: name='com.eido.select'"
        with self.assertRaises(ValueError):
            validate_identity(badging, CERTIFICATE, DIGEST)

    def test_wrong_missing_or_debug_certificate(self) -> None:
        """Reject missing, mismatched and Android debug signer metadata."""
        for certificate in ("", CERTIFICATE.replace(DIGEST, "cd" * 32), CERTIFICATE + "Android Debug"):
            with self.subTest(certificate=certificate), self.assertRaises(ValueError):
                validate_identity(BADGING, certificate, DIGEST)

    def test_missing_approval_fingerprint(self) -> None:
        """An absent owner fingerprint must never authorize the observed signer automatically."""
        with self.assertRaises(ValueError):
            validate_identity(BADGING, CERTIFICATE, "")

    def test_weights_are_rejected(self) -> None:
        """Use small synthetic ZIPs to verify that optional weights stay outside distribution."""
        with tempfile.TemporaryDirectory() as temporary:
            apk = Path(temporary) / "fixture.apk"

            with zipfile.ZipFile(apk, "w") as archive:
                archive.writestr("classes.dex", b"synthetic")

            with self.assertRaisesRegex(ValueError, "notice"):
                validate_archive(apk)

            notices = Path(__file__).resolve().parents[1] / "licenses"
            with zipfile.ZipFile(apk, "a") as archive:
                for source in notices.rglob("*"):
                    if source.is_file():
                        archive.write(source, "assets/" + source.relative_to(notices).as_posix())

            validate_archive(apk)

            with zipfile.ZipFile(apk, "a") as archive:
                archive.writestr("assets/eng.traineddata", b"synthetic")

            with self.assertRaises(ValueError):
                validate_archive(apk)


if __name__ == "__main__":
    unittest.main()
