# Copyright (c) 2026 EIDO AUTOMATION S.L.
# SPDX-License-Identifier: MIT
# Purpose: Validate one release identity before builds and packaging.
# Responsibility: Keep prepared and published versions distinct without breaking the live download.

"""Check release metadata and optionally expose safe workflow environment values."""

import argparse
from pathlib import Path
import re


def main() -> None:
    """Reject unsafe metadata, missing release documents and stale published-download links."""
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--github-env", type=Path)
    args = parser.parse_args()
    root = Path(__file__).resolve().parents[1]
    values = dict(line.split("=", 1) for line in (root / "config/release.properties").read_text().splitlines())
    version = values["versionName"]
    published = values["publishedVersion"]
    if not all(re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+", item) for item in (version, published)):
        raise ValueError("Invalid version")
    if not values["versionCode"].isdigit() or int(values["versionCode"]) <= 0:
        raise ValueError("Invalid version code")
    for name in ("RELEASE_NOTES", "INSTALLATION", "KNOWN_ISSUES", "PRIVACY", "THIRD_PARTY_NOTICES"):
        if not (root / f"docs/release/v{version}/{name}.md").is_file():
            raise ValueError(f"Missing release document: {name}")
    link = f"releases/download/v{published}/EIDO-Select-v{published}.apk"
    if link not in (root / "README.md").read_text(encoding="utf-8"):
        raise ValueError("README download disagrees with publishedVersion")
    if args.github_env:
        with args.github_env.open("a", encoding="utf-8") as output:
            output.write(f"EIDO_VERSION={version}\nEIDO_VERSION_CODE={values['versionCode']}\n")
    print(f"Prepared {version}; published download remains {published}")


if __name__ == "__main__":
    main()
