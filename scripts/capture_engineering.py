# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide capture engineering for EIDO Select.
# Responsibility: Run the named engineering workflow with explicit inputs and observable results.

"""Capture opt-in synthetic fixtures on a disposable emulator, never a physical phone.

Run after installing matching debug/test APKs. No model or network configuration is changed.
"""

import argparse
import subprocess
from pathlib import Path

parser = argparse.ArgumentParser()
parser.add_argument("--adb", required=True)
parser.add_argument("--serial", default="emulator-5556")
parser.add_argument("--stage", choices=["before", "after"], required=True)
args = parser.parse_args()
if not args.serial.startswith("emulator-"):
    raise SystemExit("This fixture runner only supports disposable emulators.")
root = Path(__file__).resolve().parents[1] / "docs/engineering/screenshots" / args.stage


def run(*a):
    """Run the selected emulator command with argument boundaries preserved; command failures propagate."""
    return subprocess.check_output([args.adb, "-s", args.serial, *a])


classes = (
    "com.eido.select.RefinementVisualTest,"
    "com.eido.select.PhaseThreeUiTest#syntheticConversationAndStressCapture,"
    "com.eido.select.PhaseFourVisualTest#realisticDossierAndConversation"
)
try:
    run("shell", "wm", "density", "160")
    for width, scale in [(360, 1.0), (320, 1.5)]:
        run("shell", "wm", "size", f"{width}x800")
        run("shell", "settings", "put", "system", "font_scale", str(scale))
        target = root / (str(width) if scale == 1.0 else str(width) + "-font150")
        target.mkdir(parents=True, exist_ok=True)
        windows = run("shell", "dumpsys", "window", "windows")
        if b"Application Not Responding" in windows or b"Application Error" in windows:
            raise RuntimeError("System dialog obscures capture; resolve emulator failure first")
        result = run(
            "shell",
            "am",
            "instrument",
            "-w",
            "-e",
            "class",
            classes,
            "-e",
            "visual",
            "true",
            "-e",
            "phase4",
            "true",
            "com.eido.select.test/androidx.test.runner.AndroidJUnitRunner",
        )
        (target / "test.txt").write_bytes(result)
        print(width, scale, result.decode()[-160:], flush=True)
        if b"OK (3 tests)" not in result:
            raise RuntimeError("Visual test failure; inspect test.txt before accepting any captures")
        names = run("exec-out", "run-as", "com.eido.select", "ls", "files").decode().split()
        for name in names:
            if name.startswith(("refinement-", "phase3-", "phase4-")) and name.endswith(".png"):
                (target / name).write_bytes(run("exec-out", "run-as", "com.eido.select", "cat", "files/" + name))
finally:
    run("shell", "settings", "put", "system", "font_scale", "1.0")
    run("shell", "wm", "size", "reset")
    run("shell", "wm", "density", "reset")
