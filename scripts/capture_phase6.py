# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide capture phase6 for EIDO Select.
# Responsibility: Run the named engineering workflow with explicit inputs and observable results.

"""Capture actual synthetic Compose components at EN/ES widths and font scales on an emulator only."""

import argparse
import json
from pathlib import Path
import subprocess
import time

ROOT = Path(__file__).resolve().parents[1]


def main():
    """Capture the explicitly selected engineering scenario and preserve its observed output."""
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--adb", required=True)
    parser.add_argument("--serial", default="emulator-5556")
    parser.add_argument("--width", nargs="+", type=int, default=[320, 360, 393, 412])
    args = parser.parse_args()
    if not args.serial.startswith("emulator-"):
        raise SystemExit("Only disposable emulators are permitted.")

    def run(*arguments):
        """Run the selected emulator command with argument boundaries preserved; command failures propagate."""
        return subprocess.check_output([args.adb, "-s", args.serial, *arguments], timeout=240)

    target = ROOT / "docs/engineering/phase6/visual/after"
    try:
        run("shell", "wm", "density", "160")
        for locale in ["en", "es"]:
            run("shell", "cmd", "locale", "set-app-locales", "com.eido.select", "--locales", locale)
            for width in args.width:
                for scale in [1.0, 1.5]:
                    run("shell", "wm", "size", f"{width}x852")
                    run("shell", "settings", "put", "system", "font_scale", str(scale))
                    destination = target / locale / f"{width}-font{int(scale * 100)}"
                    destination.mkdir(parents=True, exist_ok=True)
                    windows = run("shell", "dumpsys", "window", "windows")
                    if b"Application Not Responding" in windows or b"Application Error" in windows:
                        raise RuntimeError("System failure obscures fixture; reject screenshots.")
                    start = time.monotonic()
                    output = run(
                        "shell",
                        "am",
                        "instrument",
                        "-w",
                        "-e",
                        "class",
                        "com.eido.select.PhaseFiveVisualTest#syntheticProfessionalSurfaces,"
                        "com.eido.select.PhaseSixVisualTest#backupStatesAtConfiguredLocaleAndScale",
                        "-e",
                        "phase5",
                        "true",
                        "-e",
                        "phase6",
                        "true",
                        "com.eido.select.test/androidx.test.runner.AndroidJUnitRunner",
                    )
                    (destination / "test.txt").write_bytes(output)
                    if b"OK (2 tests)" not in output:
                        raise RuntimeError(f"Fixture failed: {destination}")
                    names = run("exec-out", "run-as", "com.eido.select", "ls", "files").decode().split()
                    for name in names:
                        if name.startswith(("phase5-", "phase6-")) and name.endswith(".png"):
                            (destination / name).write_bytes(
                                run("exec-out", "run-as", "com.eido.select", "cat", "files/" + name)
                            )
                    (destination / "configuration.json").write_text(
                        json.dumps(
                            {
                                "syntheticOnly": True,
                                "locale": locale,
                                "widthDp": width,
                                "fontScale": scale,
                                "seconds": round(time.monotonic() - start, 3),
                                "serial": args.serial,
                            },
                            indent=2,
                        ),
                        encoding="utf-8",
                    )
                    print(locale, width, scale, "captured", flush=True)
    finally:
        run("shell", "wm", "size", "reset")
        run("shell", "wm", "density", "reset")
        run("shell", "settings", "put", "system", "font_scale", "1.0")


if __name__ == "__main__":
    main()
