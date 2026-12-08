# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
# Purpose: Exercise installation and launch of the actual release APK on a disposable emulator.
# Responsibility: Record observed startup and screenshot evidence without using a physical user's storage.

"""Install and launch an APK only on an explicitly selected emulator; never uninstall or reset data."""

import argparse
import json
import re
from pathlib import Path
import subprocess
import time
import xml.etree.ElementTree as ET


def navigate(base: list[str], output: Path) -> list[str]:
    """Exercise public navigation on the actual APK without granting consent or downloading assets."""
    visited = []
    for label in ("Network", "My Card", "Search", "Scan", "Overview"):
        subprocess.run(
            base + ["shell", "uiautomator", "dump", "/data/local/tmp/eido-smoke.xml"],
            check=True,
            capture_output=True,
            timeout=30,
        )
        xml = subprocess.check_output(base + ["shell", "cat", "/data/local/tmp/eido-smoke.xml"], timeout=15)
        nodes = [
            node for node in ET.fromstring(xml).iter("node") if label in (node.get("text"), node.get("content-desc"))
        ]
        if not nodes:
            raise RuntimeError(f"Missing navigation target: {label}; requires English unlocked first-use emulator")
        bounds = [int(value) for value in re.findall(r"\d+", nodes[-1].get("bounds", ""))]
        if len(bounds) != 4:
            raise RuntimeError(f"Invalid navigation bounds: {label}")
        x1, y1, x2, y2 = bounds
        subprocess.run(
            base + ["shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2)], check=True, timeout=15
        )
        time.sleep(2)
        subprocess.run(
            base + ["shell", "uiautomator", "dump", "/data/local/tmp/eido-smoke.xml"],
            check=True,
            capture_output=True,
            timeout=30,
        )
        screen = subprocess.check_output(base + ["shell", "cat", "/data/local/tmp/eido-smoke.xml"], timeout=15)
        tree = ET.fromstring(screen)
        selected = [node for node in tree.iter("node") if node.get("selected") == "true"]
        if not any(
            label in (child.get("text"), child.get("content-desc")) for node in selected for child in node.iter("node")
        ):
            raise RuntimeError(f"Navigation did not select {label}")
        name = label.lower().replace(" ", "-")
        (output / f"{name}.xml").write_bytes(screen)
        (output / f"{name}.png").write_bytes(
            subprocess.check_output(base + ["exec-out", "screencap", "-p"], timeout=15)
        )
        visited.append(label)
    return visited


def main() -> None:
    """Reject physical targets, then verify the installed app resumes without an observed Java crash."""
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apk", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--adb", default="adb")
    parser.add_argument("--serial", default="emulator-5554")
    args = parser.parse_args()

    if not args.serial.startswith("emulator-"):
        raise ValueError("Release smoke testing requires an isolated disposable emulator")

    base = [args.adb, "-s", args.serial]
    args.output.mkdir(parents=True, exist_ok=True)
    subprocess.run(base + ["install", "-r", str(args.apk)], check=True, capture_output=True, timeout=120)
    subprocess.run(base + ["shell", "am", "force-stop", "com.eido.select"], check=True, timeout=15)
    subprocess.run(base + ["logcat", "-c"], check=True, timeout=15)
    launch = subprocess.check_output(
        base + ["shell", "am", "start", "-W", "-n", "com.eido.select/.MainActivity"],
        text=True,
        timeout=30,
    )

    visited = navigate(base, args.output)

    # Allow asynchronous composition and startup faults to appear before observing the resumed activity.
    time.sleep(5)
    activities = subprocess.check_output(base + ["shell", "dumpsys", "activity", "activities"], text=True, timeout=15)
    crashes = subprocess.check_output(base + ["logcat", "-d", "-b", "crash"], text=True, timeout=15)
    resumed = [line.strip() for line in activities.splitlines() if "ResumedActivity" in line]
    passed = "Status: ok" in launch and any("com.eido.select" in line for line in resumed)
    passed = passed and "Process: com.eido.select" not in crashes

    (args.output / "startup.json").write_text(
        json.dumps(
            {
                "passed": passed,
                "navigation": visited,
                "launch": launch,
                "resumed": resumed,
                "limitations": (
                    "Installation, startup and five navigation routes only; CRUD/failure regressions run separately. "
                    "No optical/native-model evaluation."
                ),
            },
            indent=2,
        )
        + "\n",
        encoding="utf-8",
    )
    (args.output / "screen.png").write_bytes(
        subprocess.check_output(base + ["exec-out", "screencap", "-p"], timeout=15)
    )

    if not passed:
        raise RuntimeError("Release did not remain resumed; inspect the retained smoke evidence")


if __name__ == "__main__":
    main()
