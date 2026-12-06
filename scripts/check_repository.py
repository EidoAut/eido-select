# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide check repository for EIDO Select.
# Responsibility: Run the named engineering workflow with explicit inputs and observable results.

"""Fail on high-confidence committed secrets, weights, keys or unpinned CI actions.

This offline gate is deliberately bounded and does not claim exhaustive secret detection.
Only paths and rule identifiers are reported, never matching secret values.
"""

import argparse
import json
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[1]
SECRET_RULES = {
    "private-key": re.compile(rb"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----"),
    "github-token": re.compile(rb"gh[pousr]_[A-Za-z0-9]{36,}"),
    "github-fine-grained": re.compile(rb"github_pat_[A-Za-z0-9_]{70,}"),
    "aws-access-key": re.compile(rb"AKIA[0-9A-Z]{16}"),
}
FORBIDDEN_SUFFIXES = {".jks", ".keystore", ".litertlm", ".gguf", ".tflite", ".traineddata", ".part"}
MAX_TEXT_BYTES = 16 * 1024 * 1024


def git(*args):
    """Use argument arrays; repository paths never become shell code."""
    return subprocess.check_output(["git", *args], cwd=ROOT)


def scan(path, data):
    """Check owned source/documentation bytes; binary assets are not decoded as text."""
    findings = []
    if Path(path).suffix.lower() in FORBIDDEN_SUFFIXES or path == "local.properties" or path.startswith(".tools/"):
        findings.append({"path": path, "rule": "forbidden-artifact"})
    if len(data) <= MAX_TEXT_BYTES and b"\x00" not in data:
        for rule, pattern in SECRET_RULES.items():
            if pattern.search(data):
                findings.append({"path": path, "rule": rule})
    return findings


def main():
    """Scan current tracked files; optionally scan each historical blob once with an explicit size cap."""
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--history", action="store_true")
    args = parser.parse_args()
    findings = []
    paths = git("ls-files", "-z").decode().split("\0")
    for name in filter(None, paths):
        path = ROOT / name
        if path.is_file():
            findings.extend(scan(name, path.read_bytes()))
    history_count = 0
    if args.history:
        objects = [line.partition(" ") for line in git("rev-list", "--objects", "--all").decode().splitlines()]
        process = subprocess.Popen(
            ["git", "cat-file", "--batch"], cwd=ROOT, stdin=subprocess.PIPE, stdout=subprocess.PIPE
        )
        try:
            for object_id, separator, name in objects:
                if not separator:
                    continue
                process.stdin.write((object_id + "\n").encode())
                process.stdin.flush()
                header = process.stdout.readline().decode().split()
                size = int(header[2])
                if size <= MAX_TEXT_BYTES:
                    data = process.stdout.read(size)
                else:
                    remaining = size
                    while remaining:
                        remaining -= len(process.stdout.read(min(remaining, 65536)))
                    data = b""
                process.stdout.read(1)
                if header[1] == "blob":
                    history_count += 1
                    findings.extend(scan(name, data))
        finally:
            process.stdin.close()
            process.stdout.close()
            if process.wait() != 0:
                raise RuntimeError("Historical object scan failed")
    for path in (ROOT / ".github/workflows").glob("*.yml"):
        for action in re.findall(r"uses:\s*([^\s#]+)", path.read_text(encoding="utf-8-sig")):
            if not action.startswith("./") and not re.fullmatch(r"[^@]+@[0-9a-f]{40}", action):
                findings.append({"path": path.relative_to(ROOT).as_posix(), "rule": "unpinned-action"})
    for path in [*(ROOT / "app/src").rglob("*.kt"), *(ROOT / "domain/src").rglob("*.kt")]:
        if re.search(r"^import .*\.\*$", path.read_text(encoding="utf-8-sig"), re.MULTILINE):
            findings.append({"path": path.relative_to(ROOT).as_posix(), "rule": "wildcard-import"})
    report = {
        "trackedPaths": len(paths) - 1,
        "historicalBlobs": history_count,
        "findings": findings,
        "limitations": "High-confidence patterns only; text cap 16 MiB; not a full credential audit.",
    }
    target = ROOT / "build/reports/engineering/hygiene.json"
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(report, indent=2), encoding="utf-8")
    print(json.dumps(report))
    raise SystemExit(bool(findings))


if __name__ == "__main__":
    main()
