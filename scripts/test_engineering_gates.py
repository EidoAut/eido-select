# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide test engineering gates for EIDO Select.
# Responsibility: Run the named engineering workflow with explicit inputs and observable results.

"""Offline regression tests for repository gates; all credentials and POMs are synthetic."""

import tempfile
from pathlib import Path
import unittest

from audit_dependencies import licenses
from check_repository import scan


class RepositoryGateTest(unittest.TestCase):
    """Regression tests for bounded secret detection and honest dependency-license inventory."""

    def test_secret_detection_reports_only_rule_and_path(self):
        """Regression: secret detection reports only rule and path."""
        marker = b"-----BEGIN " + b"PRIVATE KEY-----"
        self.assertEqual([{"path": "fixture.txt", "rule": "private-key"}], scan("fixture.txt", marker))

    def test_weights_are_rejected_even_without_text(self):
        """Regression: weights are rejected even without text."""
        self.assertEqual("forbidden-artifact", scan("weights.litertlm", b"\x00")[0]["rule"])
        self.assertEqual([], scan("logo.png", b"\x00"))

    def test_missing_license_is_not_invented(self):
        """Regression: missing license is not invented."""
        with tempfile.TemporaryDirectory() as directory:
            self.assertEqual([], licenses(Path(directory), "example", "missing", "1"))

    def test_parent_license_and_cycle_are_bounded(self):
        """Regression: parent license and cycle are bounded."""
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            child = root / "example" / "child" / "1" / "hash"
            parent = root / "example" / "parent" / "1" / "hash"
            child.mkdir(parents=True)
            parent.mkdir(parents=True)
            prefix = '<project xmlns="http://maven.apache.org/POM/4.0.0">'
            (child / "child.pom").write_text(
                prefix + "<parent><groupId>example</groupId>"
                "<artifactId>parent</artifactId><version>1</version></parent></project>"
            )
            target = parent / "parent.pom"
            target.write_text(
                prefix + "<licenses><license><name>Fixture license</name>"
                "<url>https://example.invalid/license</url></license></licenses></project>"
            )
            self.assertEqual("Fixture license", licenses(root, "example", "child", "1")[0]["name"])
            target.write_text(
                prefix + "<parent><groupId>example</groupId>"
                "<artifactId>child</artifactId><version>1</version></parent></project>"
            )
            self.assertEqual([], licenses(root, "example", "child", "1"))


if __name__ == "__main__":
    unittest.main()
