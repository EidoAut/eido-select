# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide audit dependencies for EIDO Select.
# Responsibility: Run the named engineering workflow with explicit inputs and observable results.

"""Inventory cached Maven licenses and optionally query OSV for exact resolved public coordinates.

Only dependency names/versions leave the machine with --query-osv. No source, contact data,
credentials or model files are sent. Missing metadata is reported, never guessed.
"""

import argparse
import datetime
import json
from pathlib import Path
import urllib.request
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
NS = {"m": "http://maven.apache.org/POM/4.0.0"}


def licenses(cache, group, name, version, visited=None):
    """Follow locally cached parent POMs at most once per coordinate; no metadata is downloaded."""
    visited = set() if visited is None else visited
    identity = (group, name, version)
    if identity in visited or len(visited) >= 12:
        return []
    visited.add(identity)
    for path in (cache / group / name / version).glob("*/*.pom"):
        root = ET.parse(path).getroot()
        entries = [
            {"name": item.findtext("m:name", "", NS), "url": item.findtext("m:url", "", NS)}
            for item in root.findall("m:licenses/m:license", NS)
        ]
        if entries:
            return entries
        parent = root.find("m:parent", NS)
        if parent is not None:
            return licenses(
                cache, *(parent.findtext("m:" + key, "", NS) for key in ["groupId", "artifactId", "version"]), visited
            )
    return []


def main():
    """Produce evidence; an OSV transport failure fails this invocation instead of reporting zero findings."""
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--query-osv", action="store_true")
    parser.add_argument("--cache", type=Path, default=Path.home() / ".gradle/caches/modules-2/files-2.1")
    args = parser.parse_args()
    folder = ROOT / "build/reports/engineering"
    artifacts = json.loads((folder / "dependencies.json").read_text(encoding="utf-8-sig"))
    rows = []
    for item in artifacts:
        if item["name"] == "domain" and item["group"] in ("", "EIDO Select", "EidoSelect"):
            continue
        rows.append({**item, "licenses": licenses(args.cache, item["group"], item["name"], item["version"])})
    report = {
        "checkedAtUtc": datetime.datetime.now(datetime.timezone.utc).isoformat(),
        "artifacts": rows,
        "osvQueried": args.query_osv,
        "limitations": "Maven coordinate coverage only; native bundled components and legal compatibility need review.",
    }
    if args.query_osv:
        queries = [
            {"package": {"name": f"{item['group']}:{item['name']}", "ecosystem": "Maven"}, "version": item["version"]}
            for item in rows
        ]
        request = urllib.request.Request(
            "https://api.osv.dev/v1/querybatch",
            data=json.dumps({"queries": queries}).encode(),
            headers={"Content-Type": "application/json"},
        )
        with urllib.request.urlopen(request, timeout=60) as response:
            results = json.load(response)["results"]
        if len(results) != len(rows):
            raise RuntimeError("Incomplete vulnerability response")
        for item, result in zip(rows, results):
            item["osvVulnerabilities"] = result.get("vulns", [])
            item["osvNextPageToken"] = result.get("next_page_token")
        if any(item["osvNextPageToken"] for item in rows):
            raise RuntimeError("OSV pagination requires review; do not treat as a complete scan")
    (folder / "dependency-audit.json").write_text(json.dumps(report, indent=2), encoding="utf-8")
    print(
        json.dumps(
            {
                "artifacts": len(rows),
                "missingLicenseMetadata": sum(not r["licenses"] for r in rows),
                "vulnerableCoordinates": [
                    f"{r['group']}:{r['name']}:{r['version']}" for r in rows if r.get("osvVulnerabilities")
                ],
            }
        )
    )
    if any(row.get("osvVulnerabilities") for row in rows):
        raise SystemExit(1)


if __name__ == "__main__":
    main()
