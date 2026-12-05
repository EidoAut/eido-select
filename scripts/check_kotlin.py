# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide check kotlin for EIDO Select.
# Responsibility: Run the named engineering workflow with explicit inputs and observable results.

"""Pinned Kotlin checks. Downloads occur only with explicit --bootstrap (never models).

Run from the repository root with JAVA_HOME pointing to JDK 21. Baselines are
reviewed debt; do not regenerate them automatically in CI.
"""

import argparse
import hashlib
import os
from pathlib import Path
import subprocess
import urllib.request

parser = argparse.ArgumentParser()
parser.add_argument("--bootstrap", action="store_true")
parser.add_argument("--format", action="store_true")
parser.add_argument("--raw", action="store_true", help="Report all Detekt debt, without baseline")
args = parser.parse_args()
root = Path(__file__).resolve().parents[1]
os.chdir(root)
tools = root / ".tools"
reports = root / "build/reports/engineering"
tools.mkdir(exist_ok=True)
reports.mkdir(parents=True, exist_ok=True)
catalog = [
    (
        "ktlint-1.8.0.jar",
        "https://github.com/ktlint/ktlint/releases/download/1.8.0/ktlint",
        "a3fd620207d5c40da6ca789b95e7f823c54e854b7fade7f613e91096a3706d75",
    ),
    (
        "detekt-2.0.0-alpha.7.jar",
        "https://github.com/detekt/detekt/releases/download/v2.0.0-alpha.7/detekt-cli-2.0.0-alpha.7-all.jar",
        "c28467b0cfb164007dbc8427f5246fc557b5c84e6e99b20a9831503144580ac6",
    ),
]
for filename, url, expected in catalog:
    path = tools / filename
    if not path.exists():
        if not args.bootstrap:
            raise SystemExit(f"Missing {filename}; explicitly run --bootstrap to fetch analysis tools.")
        temporary = path.with_suffix(".part")
        urllib.request.urlretrieve(url, temporary)
        with temporary.open("rb") as downloaded:
            if hashlib.file_digest(downloaded, "sha256").hexdigest() != expected:
                raise SystemExit(f"Checksum mismatch: {filename}")
        temporary.replace(path)
    with path.open("rb") as source:
        if hashlib.file_digest(source, "sha256").hexdigest() != expected:
            raise SystemExit(f"Checksum mismatch: {filename}")

java = str(Path(os.environ["JAVA_HOME"]) / "bin" / ("java.exe" if os.name == "nt" else "java"))
ktlint = [java, "-jar", str(tools / catalog[0][0])]
if args.format:
    ktlint.append("--format")
ktlint += ["**/*.kt", "**/*.kts", "!**/build/**", "!**/.tools/**", "!**/.gradle/**"]
detekt = [
    java,
    "-jar",
    str(tools / catalog[1][0]),
    "--input",
    os.pathsep.join(["app/src", "domain/src"]),
    "--analysis-mode",
    "light",
    "--build-upon-default-config",
    "--config",
    "config/detekt.yml",
    "--report",
    "checkstyle:" + str(reports / "detekt.xml"),
]
if not args.raw:
    detekt += ["--baseline", "config/detekt-baseline.xml"]
failed = False
for name, command in [("ktlint", ktlint), ("detekt", detekt)]:
    result = subprocess.run(command, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    (reports / (name + ".txt")).write_bytes(result.stdout)
    print(f"{name}: exit {result.returncode}; report {reports / (name + '.txt')}", flush=True)
    failed |= result.returncode != 0
raise SystemExit(1 if failed else 0)
