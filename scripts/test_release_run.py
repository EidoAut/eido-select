# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
# Purpose: Reject unsafe reuse of similarly named CI artifacts.
# Responsibility: Exercise release provenance boundaries using synthetic GitHub metadata.

"""Offline regression tests for exact-revision validation reuse."""

import copy
import unittest

from check_release_run import validate_run

REPOSITORY = "example/synthetic"
REVISION = "a" * 40
RUN = {
    "status": "completed",
    "conclusion": "success",
    "event": "push",
    "path": ".github/workflows/android.yml",
    "head_branch": "main",
    "head_sha": REVISION,
    "repository": {"full_name": REPOSITORY},
    "head_repository": {"full_name": REPOSITORY},
}


class ReleaseRunTest(unittest.TestCase):
    """Keep stale, foreign and incomplete artifacts outside the signing boundary."""

    def test_exact_completed_main_validation(self) -> None:
        """Allow the successful validation run for the selected repository and revision."""
        validate_run(RUN, REPOSITORY, REVISION)

    def test_wrong_execution_identity(self) -> None:
        """Reject every mandatory run attribute independently, including PR success and stale SHA."""
        replacements = {
            "status": "in_progress",
            "conclusion": "failure",
            "event": "pull_request",
            "path": ".github/workflows/other.yml",
            "head_branch": "feature/example",
            "head_sha": "b" * 40,
        }
        for key, value in replacements.items():
            with self.subTest(key=key), self.assertRaises(ValueError):
                validate_run({**RUN, key: value}, REPOSITORY, REVISION)

    def test_foreign_or_missing_repository(self) -> None:
        """Reject fork-origin artifacts and absent repository ownership metadata."""
        for key in ("repository", "head_repository"):
            for value in ({}, {"full_name": "other/fork"}):
                run = copy.deepcopy(RUN)
                run[key] = value
                with self.subTest(key=key, value=value), self.assertRaises(ValueError):
                    validate_run(run, REPOSITORY, REVISION)

    def test_revision_must_be_full_sha(self) -> None:
        """A branch name or abbreviated SHA cannot identify the artifact approved for signing."""
        for revision in ("main", "abc123", ""):
            with self.subTest(revision=revision), self.assertRaises(ValueError):
                validate_run(RUN, REPOSITORY, revision)


if __name__ == "__main__":
    unittest.main()
