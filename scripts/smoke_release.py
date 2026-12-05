# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
# Purpose: Exercise installation and launch of the actual release APK on a disposable emulator.
# Responsibility: Record observed startup and screenshot evidence without using a physical user's storage.

"""Install and launch an APK only on an explicitly selected emulator; never uninstall or reset data."""

import argparse
import json
from pathlib import Path
import subprocess
import time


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
                "launch": launch,
                "resumed": resumed,
                "limitations": (
                    "Installation/startup smoke only; not a full release functional or native-model evaluation."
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
