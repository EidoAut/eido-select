# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide record walkthrough for EIDO Select.
# Responsibility: Run the named engineering workflow with explicit inputs and observable results.

"""Record the opt-in Android guide on an emulator without reading real contacts."""

import argparse
import json
from pathlib import Path
import re
import subprocess
import time

parser = argparse.ArgumentParser()
parser.add_argument("--adb", required=True)
parser.add_argument("--serial", default="emulator-5556")
parser.add_argument("--output", default="docs/demos/EIDO-Select-guia-es.mp4")
args = parser.parse_args()
base = [args.adb, "-s", args.serial]
output = Path(args.output).resolve()
output.parent.mkdir(parents=True, exist_ok=True)
report = Path("docs/engineering/skills-demo")
report.mkdir(parents=True, exist_ok=True)


def shell(*command, check=True):
    """Execute an ADB shell command; the caller explicitly chooses whether nonzero exit is tolerated."""
    return subprocess.run(base + ["shell", *command], capture_output=True, check=check, timeout=30)


def read(*command):
    """Read command output as bytes without decoding or modifying the captured artifact."""
    return shell(*command).stdout.decode().strip()


def marker(name):
    """Poll a named test handshake marker without assuming that recording has started."""
    return shell("run-as", "com.eido.select", "test", "-f", "files/" + name, check=False).returncode == 0


assert read("getprop", "ro.kernel.qemu") == "1", "Only a disposable emulator may be recorded"
assert not shell("pidof", "screenrecord", check=False).stdout.strip(), "Another recorder is active"
original = {
    "size": read("wm", "size"),
    "density": read("wm", "density"),
    "font": read("settings", "get", "system", "font_scale"),
    "night": read("cmd", "uimode", "night").split(":")[-1].strip(),
    "locale": re.search(r"\[(.*)\]", read("cmd", "locale", "get-app-locales", "com.eido.select"))[1],
}
recorder = None
test = None
pid = None
started = time.monotonic()
try:
    shell("wm", "size", "720x1600")
    shell("wm", "density", "320")
    shell("settings", "put", "system", "font_scale", "1.0")
    shell("cmd", "uimode", "night", "yes")
    shell("run-as", "com.eido.select", "rm", "-f", "files/video-ready", "files/video-start", "files/video-done")
    with (report / "video-interactions.txt").open("wb") as log:
        test = subprocess.Popen(
            base
            + [
                "shell",
                "am",
                "instrument",
                "-w",
                "-r",
                "-e",
                "class",
                "com.eido.select.ProductWalkthroughTest#recordSpanishGuide",
                "-e",
                "walkthrough",
                "true",
                "com.eido.select.test/androidx.test.runner.AndroidJUnitRunner",
            ],
            stdout=log,
            stderr=subprocess.STDOUT,
        )
        deadline = time.monotonic() + 90
        while not marker("video-ready"):
            assert test.poll() is None and time.monotonic() < deadline, "Guide setup failed; see video-interactions.txt"
            time.sleep(0.25)
        with (report / "screenrecord.txt").open("wb") as recorder_log:
            recorder = subprocess.Popen(
                base
                + ["shell", "screenrecord", "--bit-rate", "1500000", "--time-limit", "150", "/sdcard/eido-guide.mp4"],
                stdout=recorder_log,
                stderr=subprocess.STDOUT,
            )
            time.sleep(1)
            pid = read("pidof", "screenrecord")
            assert pid.isdecimal(), "Recorder failed to start"
            shell("run-as", "com.eido.select", "touch", "files/video-start")
            deadline = time.monotonic() + 140
            while not marker("video-done"):
                assert test.poll() is None and time.monotonic() < deadline, "Guide interaction failed"
                time.sleep(0.25)
            shell("kill", "-2", pid)
            recorder.wait(timeout=20)
            pid = None
        test.wait(timeout=30)
    assert "OK (1 test)" in (report / "video-interactions.txt").read_text(), "Guide test failed"
    subprocess.run(base + ["pull", "/sdcard/eido-guide.mp4", str(output)], check=True, capture_output=True)
    subprocess.run(
        base + ["push", str(output), "/data/local/tmp/eido-guide-review.mp4"], check=True, capture_output=True
    )
    shell("run-as", "com.eido.select", "cp", "/data/local/tmp/eido-guide-review.mp4", "files/review.mp4")
    review = shell(
        "am",
        "instrument",
        "-w",
        "-r",
        "-e",
        "class",
        "com.eido.select.WalkthroughVideoReviewTest",
        "-e",
        "videoReview",
        "true",
        "com.eido.select.test/androidx.test.runner.AndroidJUnitRunner",
    )
    (report / "video-decode.txt").write_bytes(review.stdout)
    assert b"OK (1 test)" in review.stdout, "Recorded video did not pass decoder validation"
    frames = report / "video-frames"
    frames.mkdir(exist_ok=True)
    for millis in (4000, 14000, 26000, 40000, 50000):
        frame = subprocess.check_output(
            base + ["exec-out", "run-as", "com.eido.select", "cat", f"files/video-frame-{millis}.png"]
        )
        assert frame.startswith(b"\x89PNG")
        (frames / f"{millis}.png").write_bytes(frame)
    metadata = json.loads(read("run-as", "com.eido.select", "cat", "files/video-review.json"))
    metadata.update(
        {
            "sourceRevision": subprocess.check_output(["git", "rev-parse", "HEAD"]).decode().strip(),
            "bytes": output.stat().st_size,
            "elapsedSeconds": round(time.monotonic() - started, 2),
            "captions": "Spanish, test-only overlay",
            "audio": False,
            "realModelConversation": False,
        }
    )
    (report / "video.json").write_text(json.dumps(metadata, indent=2), encoding="utf-8")
    print(output)
    print(json.dumps(metadata))
finally:
    if pid:
        shell("kill", "-2", pid, check=False)
    if test and test.poll() is None:
        try:
            test.wait(timeout=40)
        except subprocess.TimeoutExpired:
            test.terminate()
    for key in ("size", "density"):
        override = re.search(r"Override \w+:\s*(\S+)", original[key])
        shell("wm", key, override[1] if override else "reset")
    shell("settings", "put", "system", "font_scale", original["font"])
    shell("cmd", "uimode", "night", original["night"])
    shell("cmd", "locale", "set-app-locales", "com.eido.select", "--locales", original["locale"])
