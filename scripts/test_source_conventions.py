# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
# Purpose: Verify source gates reject missing ownership and unreviewed overlong lines.
# Responsibility: Test boundaries, encodings and exception invalidation with synthetic text.

"""Run using unittest discovery; fixtures never modify repository source."""

import hashlib
import unittest

from check_source import inspect_source

HEADER = (
    "# Copyright (c) 2026 EIDO AUTOMATION S.L.\n# Purpose: Synthetic gate fixture.\n# Responsibility: Validate only.\n"
)


class SourceConventionsTest(unittest.TestCase):
    """Validate the gate rather than mirroring application formatting."""

    def test_exact_limit_and_unicode_crlf(self) -> None:
        """Count characters consistently and accept exactly 120 with CRLF and non-ASCII text."""
        result = inspect_source("fixture.py", HEADER + "é" * 120 + "\r\n", {})

        self.assertEqual([], result["violations"])

    def test_over_limit(self) -> None:
        """Reject the first character beyond the physical-line maximum."""
        result = inspect_source("fixture.py", HEADER + "x" * 121, {})

        self.assertEqual("line-length", result["violations"][0]["rule"])

    def test_empty_file_is_not_compliant(self) -> None:
        """Missing source metadata cannot be hidden behind zero measured lines."""
        self.assertEqual(3, len(inspect_source("fixture.py", "", {})["violations"]))

    def test_exact_literal_exception_does_not_cover_changes(self) -> None:
        """A reviewed literal exception must stop matching when either its path or bytes change."""
        line = "x" * 121
        digest = hashlib.sha256(line.encode()).hexdigest()
        exceptions = {f"fixture.py:{digest}": {"reason": "Synthetic literal", "review": "test only"}}

        self.assertFalse(inspect_source("fixture.py", HEADER + line, exceptions)["violations"])
        self.assertTrue(inspect_source("other.py", HEADER + line, exceptions)["violations"])
        self.assertTrue(inspect_source("fixture.py", HEADER + line + "x", exceptions)["violations"])


if __name__ == "__main__":
    unittest.main()
