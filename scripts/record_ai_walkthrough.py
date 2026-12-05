# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide record ai walkthrough for EIDO Select.
# Responsibility: Run the named engineering workflow with explicit inputs and observable results.

"""Record a real local-AI query on the connected phone, strictly within its existing demo."""

import argparse
import json
from pathlib import Path
import re
import subprocess
import time

parser = argparse.ArgumentParser()
parser.add_argument("--adb", required=True)
parser.add_argument("--serial", required=True)
parser.add_argument("--output", default=".tools/ai-recording-original.mp4")
args = parser.parse_args()
base = [args.adb, "-s", args.serial]
output = Path(args.output).resolve()
output.parent.mkdir(parents=True, exist_ok=True)
report = Path("docs/engineering/ai-video")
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


assert not shell("pidof", "screenrecord", check=False).stdout.strip(), "Another recorder is active"
original_locale = re.search(r"\[(.*)\]", read("cmd", "locale", "get-app-locales", "com.eido.select"))[1]
recorder = None
test = None
pid = None
started = time.monotonic()
try:
    shell(
        "run-as", "com.eido.select", "rm", "-f", "files/ai-video-ready", "files/ai-video-start", "files/ai-video-done"
    )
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
                "com.eido.select.AiWalkthroughTest#naturalLanguageSearch",
                "-e",
                "aiWalkthrough",
                "true",
                "com.eido.select.test/androidx.test.runner.AndroidJUnitRunner",
            ],
            stdout=log,
            stderr=subprocess.STDOUT,
        )
        deadline = time.monotonic() + 120
        while not marker("ai-video-ready"):
            assert test.poll() is None and time.monotonic() < deadline, "Guide setup failed; see video-interactions.txt"
            time.sleep(0.25)
        with (report / "screenrecord.txt").open("wb") as recorder_log:
            recorder = subprocess.Popen(
                base
                + [
                    "shell",
                    "screenrecord",
                    "--bit-rate",
                    "3000000",
                    "--size",
                    "720x1600",
                    "--time-limit",
                    "180",
                    "/sdcard/eido-ai-guide.mp4",
                ],
                stdout=recorder_log,
                stderr=subprocess.STDOUT,
            )
            time.sleep(1)
            pid = read("pidof", "screenrecord")
            assert pid.isdecimal(), "Recorder failed to start"
            shell("run-as", "com.eido.select", "touch", "files/ai-video-start")
            deadline = time.monotonic() + 175
            while not marker("ai-video-done"):
                assert test.poll() is None and time.monotonic() < deadline, "Guide interaction failed"
                time.sleep(0.25)
            shell("kill", "-2", pid)
            recorder.wait(timeout=20)
            pid = None
        test.wait(timeout=30)
    assert "OK (1 test)" in (report / "video-interactions.txt").read_text(), "Guide test failed"
    subprocess.run(base + ["pull", "/sdcard/eido-ai-guide.mp4", str(output)], check=True, capture_output=True)
    subprocess.run(
        base + ["push", str(output), "/data/local/tmp/eido-ai-guide-review.mp4"], check=True, capture_output=True
    )
    shell("run-as", "com.eido.select", "cp", "/data/local/tmp/eido-ai-guide-review.mp4", "files/review.mp4")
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
        "-e",
        "aiVideo",
        "true",
        "com.eido.select.test/androidx.test.runner.AndroidJUnitRunner",
    )
    (report / "video-decode.txt").write_bytes(review.stdout)
    assert b"OK (1 test)" in review.stdout, "Recorded video did not pass decoder validation"
    frames = report / "video-frames"
    frames.mkdir(exist_ok=True)
    metadata = json.loads(read("run-as", "com.eido.select", "cat", "files/video-review.json"))
    for millis in metadata["frameTimes"]:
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
            "captions": "None; actual Spanish app UI",
            "audio": False,
            "realModelConversation": True,
        }
    )
    (report / "video.json").write_text(json.dumps(metadata, indent=2), encoding="utf-8")
    evidence = read("run-as", "com.eido.select", "cat", "files/ai-video-evidence.json")
    (report / "inference.json").write_text(evidence, encoding="utf-8")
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
    shell("cmd", "locale", "set-app-locales", "com.eido.select", "--locales", original_locale)
