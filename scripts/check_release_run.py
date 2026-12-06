# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
# Purpose: Authorize artifact reuse only from successful validation of the exact main revision.
# Responsibility: Fail closed on workflow identity, repository, revision and execution status.

"""Validate GitHub run metadata before downloading an unsigned distribution artifact."""

import argparse
import json
from pathlib import Path
import re


def validate_run(run: dict, repository: str, revision: str) -> None:
    """Reject foreign, stale, PR, incomplete or failed runs even when their artifact name matches."""
    expected = {
        "status": "completed",
        "conclusion": "success",
        "event": "push",
        "path": ".github/workflows/android.yml",
        "head_branch": "main",
        "head_sha": revision,
    }
    if not re.fullmatch(r"[0-9a-f]{40}", revision):
        raise ValueError("An exact source revision is required")
    if any(run.get(key) != value for key, value in expected.items()):
        raise ValueError("Validation run does not approve this main revision")
    for key in ("repository", "head_repository"):
        if run.get(key, {}).get("full_name") != repository:
            raise ValueError("Validation run belongs to another repository")


def main() -> None:
    """Read API metadata without secrets and fail before artifact download if provenance differs."""
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--metadata", type=Path, required=True)
    parser.add_argument("--repository", required=True)
    parser.add_argument("--revision", required=True)
    args = parser.parse_args()
    validate_run(json.loads(args.metadata.read_text(encoding="utf-8")), args.repository, args.revision)
    print("Successful validation of the exact main revision confirmed")


if __name__ == "__main__":
    main()
