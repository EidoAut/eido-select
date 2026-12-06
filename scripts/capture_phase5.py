# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide capture phase5 for EIDO Select.
# Responsibility: Run the named engineering workflow with explicit inputs and observable results.

"""Capture opt-in synthetic Phase V component fixtures on a disposable emulator only."""

import argparse
import json
import subprocess
import time
from pathlib import Path

parser = argparse.ArgumentParser()
parser.add_argument("--adb", required=True)
parser.add_argument("--serial", default="emulator-5556")
parser.add_argument("--locale", choices=["en", "es"], default="es")
parser.add_argument("--width", type=int, nargs="*", default=[320, 360, 393, 412])
args = parser.parse_args()
if not args.serial.startswith("emulator-"):
    raise SystemExit("Only disposable emulators are permitted.")
root = Path(__file__).resolve().parents[1] / "docs/design/phase5/after" / args.locale


def run(*arguments):
    """Run the selected emulator command with argument boundaries preserved; command failures propagate."""
    return subprocess.check_output([args.adb, "-s", args.serial, *arguments], timeout=300)


def assert_unobscured():
    """Reject a capture obscured by the Android lock screen before collecting visual evidence."""
    windows = run("shell", "dumpsys", "window", "windows")
    if b"Application Not Responding" in windows or b"Application Error" in windows:
        raise RuntimeError("System failure dialog obscures the fixture; reject capture.")


try:
    run("shell", "cmd", "locale", "set-app-locales", "com.eido.select", "--locales", args.locale)
    run("shell", "wm", "density", "160")
    for width in args.width:
        for scale in [1.0, 1.5]:
            run("shell", "wm", "size", f"{width}x852")
            run("shell", "settings", "put", "system", "font_scale", str(scale))
            target = root / f"{width}-font{int(scale * 100)}"
            target.mkdir(parents=True, exist_ok=True)
            assert_unobscured()
            started = time.monotonic()
            output = run(
                "shell",
                "am",
                "instrument",
                "-w",
                "-e",
                "class",
                "com.eido.select.PhaseFiveVisualTest#syntheticProfessionalSurfaces",
                "-e",
                "phase5",
                "true",
                "com.eido.select.test/androidx.test.runner.AndroidJUnitRunner",
            )
            (target / "test.txt").write_bytes(output)
            if b"OK (1 test)" not in output:
                raise RuntimeError(f"Fixture failed: {target}")
            assert_unobscured()
            names = run("exec-out", "run-as", "com.eido.select", "ls", "files").decode().split()
            for name in names:
                if name.startswith("phase5-") and name.endswith(".png"):
                    (target / name).write_bytes(run("exec-out", "run-as", "com.eido.select", "cat", "files/" + name))
            (target / "configuration.json").write_text(
                json.dumps(
                    {
                        "syntheticOnly": True,
                        "locale": args.locale,
                        "widthDp": width,
                        "fontScale": scale,
                        "elapsedSeconds": round(time.monotonic() - started, 2),
                        "serial": args.serial,
                        "api": run("shell", "getprop", "ro.build.version.sdk").decode().strip(),
                    },
                    indent=2,
                ),
                encoding="utf-8",
            )
            print(target.name, "passed", flush=True)
finally:
    run("shell", "settings", "put", "system", "font_scale", "1.0")
    run("shell", "wm", "size", "reset")
    run("shell", "wm", "density", "reset")
