# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
# Purpose: Enforce observable first-party ownership and physical source-line conventions.
# Responsibility: Report exact violations and bounded literal exceptions without hiding debt.

"""Check Git-tracked first-party source; semantic grouping and documentation still require review."""

import argparse
import hashlib
import json
from pathlib import Path
import subprocess

SUFFIXES = {".kt", ".kts", ".py", ".ps1", ".cjs", ".gradle"}
HEADER_FIELDS = ("Copyright (c) 2026 EIDO AUTOMATION S.L.", "Purpose:", "Responsibility:")
LIMIT = 120


def inspect_source(path: str, text: str, exceptions: dict[str, dict[str, str]]) -> dict:
    """Measure one file and report missing headers/overlong lines, matching exceptions by exact bytes.

    Exceptions identify a path plus line SHA-256, so editing a literal invalidates its old exception.
    Counts are source metrics, not documentation coverage, aesthetic quality or certification.
    """
    lines = text.splitlines()
    violations = []
    accepted = []

    for field in HEADER_FIELDS:
        if field not in "\n".join(lines[:15]):
            violations.append({"rule": "header", "field": field})

    for number, line in enumerate(lines, start=1):
        if len(line) <= LIMIT:
            continue

        digest = hashlib.sha256(line.encode("utf-8")).hexdigest()
        entry = exceptions.get(f"{path}:{digest}")
        finding = {"rule": "line-length", "line": number, "length": len(line)}

        if entry and entry.get("reason") and entry.get("review"):
            accepted.append({**finding, **entry})
        else:
            violations.append(finding)

    return {
        "path": path,
        "physicalLines": len(lines),
        "nonblankLines": sum(bool(line.strip()) for line in lines),
        "violations": violations,
        "literalExceptions": accepted,
    }


def main() -> int:
    """Check the tracked tree, emit a machine-readable report and fail on unreviewed violations."""
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--report", type=Path, default=Path("build/reports/engineering/source.json"))
    args = parser.parse_args()
    root = Path(__file__).resolve().parents[1]
    tracked = subprocess.check_output(["git", "ls-files"], cwd=root, text=True).splitlines()
    paths = [name for name in tracked if Path(name).suffix in SUFFIXES and not name.startswith("gradle/")]

    if not paths:
        raise RuntimeError("No tracked first-party source found; refusing an empty successful check")

    exceptions = json.loads((root / "config/source-exceptions.json").read_text(encoding="utf-8"))
    rows = [inspect_source(name, (root / name).read_text(encoding="utf-8-sig"), exceptions) for name in paths]
    count = sum(len(row["violations"]) for row in rows)
    report = {
        "revision": subprocess.check_output(["git", "rev-parse", "HEAD"], cwd=root, text=True).strip(),
        "files": rows,
        "violations": count,
        "limitations": "Tracked working-tree content; no semantic spacing/KDoc or untracked-source assurance.",
    }
    args.report.parent.mkdir(parents=True, exist_ok=True)
    args.report.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    print(json.dumps({"files": len(rows), "violations": count, "report": str(args.report)}))

    return 1 if count else 0


if __name__ == "__main__":
    raise SystemExit(main())
