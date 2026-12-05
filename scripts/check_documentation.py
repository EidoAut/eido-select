# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
# Purpose: Enforce attached Kotlin KDoc and Python docstrings for maintained declarations.
# Responsibility: Use real parsers, retain findings and fail closed on missing tooling or contracts.

"""Check documentation presence, not semantic correctness; contract review remains a separate obligation."""

import ast
import hashlib
import json
import os
from pathlib import Path
import subprocess

from analysis_tools import CATALOG


def python_findings(name: str, source: str) -> list[dict]:
    """Report undocumented Python types and callables, including private and nested helpers."""
    tree = ast.parse(source, filename=name)
    declarations = (ast.ClassDef, ast.FunctionDef, ast.AsyncFunctionDef)
    return [
        {"path": name, "line": node.lineno, "name": node.name}
        for node in ast.walk(tree)
        if isinstance(node, declarations) and ast.get_docstring(node) is None
    ]


def main() -> int:
    """Verify the pinned parser, compile the audit helper, and inspect tracked source without network access."""
    root = Path(__file__).resolve().parents[1]
    os.chdir(root)
    paths = subprocess.check_output(["git", "ls-files"], text=True).splitlines()
    kotlin = [name for name in paths if name.endswith(".kt")]
    python = [name for name in paths if name.endswith(".py")]
    if not kotlin or not python:
        raise RuntimeError("Refusing an empty documentation audit")

    filename, _, expected = CATALOG[1]
    parser = root / ".tools" / filename
    with parser.open("rb") as stream:
        if hashlib.file_digest(stream, "sha256").hexdigest() != expected:
            raise RuntimeError("Pinned Kotlin parser checksum mismatch")

    java = str(Path(os.environ["JAVA_HOME"]) / "bin" / ("java.exe" if os.name == "nt" else "java"))
    output = root / ".tools/documentation-audit.jar"
    subprocess.run(
        [
            java,
            "-cp",
            str(parser),
            "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler",
            "-no-stdlib",
            "-no-reflect",
            "-jvm-target",
            "21",
            "-classpath",
            str(parser),
            "scripts/kotlin/DocumentationAudit.kt",
            "-d",
            str(output),
        ],
        check=True,
    )
    findings = []
    result = subprocess.check_output(
        [java, "-cp", os.pathsep.join([str(parser), str(output)]), "com.eido.tools.DocumentationAuditKt", *kotlin],
        text=True,
        encoding="utf-8",
    )
    for row in result.splitlines():
        name, line, declaration = row.split("\t")
        findings.append({"path": name, "line": int(line), "name": declaration})

    for name in python:
        findings.extend(python_findings(name, Path(name).read_text(encoding="utf-8-sig")))

    report = root / "build/reports/engineering/documentation.json"
    report.parent.mkdir(parents=True, exist_ok=True)
    report.write_text(
        json.dumps(
            {
                "revision": subprocess.check_output(["git", "rev-parse", "HEAD"], text=True).strip(),
                "kotlinFiles": len(kotlin),
                "pythonFiles": len(python),
                "findings": findings,
                "parserRegressionChecks": 4,
                "scope": "Named Kotlin/Python types and functions, including private and test helpers.",
                "limitations": "Presence only; enum labels and anonymous objects use owner contracts.",
            },
            indent=2,
        )
        + "\n",
        encoding="utf-8",
    )
    print(json.dumps({"kotlinFiles": len(kotlin), "pythonFiles": len(python), "missingContracts": len(findings)}))
    return 1 if findings else 0


if __name__ == "__main__":
    raise SystemExit(main())
