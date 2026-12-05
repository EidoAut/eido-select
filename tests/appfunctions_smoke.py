# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide appfunctions smoke for EIDO Select.
# Responsibility: Produce isolated engineering evidence without modifying production records.

"""Exercise Android registry dispatch against the explicit synthetic fixture.

Run only on the emulator prepared by AssistantIntegrationTest with keepDemoFixture=true.
No device is selected implicitly. Does not grant EIDO consent or alter contacts.
"""

import argparse
import json
from pathlib import Path
import shlex
import subprocess

parser = argparse.ArgumentParser()
parser.add_argument("--serial", required=True)
parser.add_argument("--output", default="docs/validation/appfunctions-dispatch.json")
args = parser.parse_args()
evidence = {}


def invoke(name, parameters, expected_error=False):
    """Invoke the Android AppFunction smoke scenario and verify the requested success or error outcome."""
    identifier = "com.eido.select.integrations.BaseEidoAppFunctionService#" + name
    command = (
        "cmd app_function execute-app-function --package com.eido.select --function "
        + shlex.quote(identifier)
        + " --parameters "
        + shlex.quote(json.dumps(parameters))
    )
    result = subprocess.run(
        ["adb", "-s", args.serial, "shell", command],
        capture_output=True,
        text=True,
        timeout=45,
        check=False,
    )
    output = result.stdout + result.stderr
    assert (result.returncode != 0) == expected_error, output
    assert "PRIVATE" not in output, "Private data escaped the projection"
    evidence[name] = output
    return output


search = json.loads(invoke("searchContacts", {"criteria": {"query": "TIA Portal"}}))
matches = search["androidAppfunctionsReturnValue"]
assert len(matches) == 2, "Prepare the two-contact test fixture first"
ids = [match["profile"][0]["id"][0] for match in matches]
assert all(match["profile"][0]["phone"] == [""] for match in matches)
for name in ("findBestContact", "findBusinessPartners"):
    response = json.loads(invoke(name, {"criteria": {"query": "TIA Portal"}}))
    assert len(response["androidAppfunctionsReturnValue"]) == 2
assert ids[0] in invoke("getContactProfile", {"contactId": ids[0]})
comparison = json.loads(invoke("compareContacts", {"contactIds": ids, "criteria": {"query": "TIA Portal"}}))
assert len(comparison["androidAppfunctionsReturnValue"]) == 2
assert "Alex Demo 1" in invoke("getFollowUpContacts", {})
assert "Alex Demo 1" in invoke("getMyProfessionalCard", {})
invalid = invoke("getFollowUpContacts", {"maxResults": 100}, expected_error=True)
assert "code 1001" in invalid or "Invalid criteria" in invalid
evidence["invalidLimit"] = evidence.pop("getFollowUpContacts")
invoke("getFollowUpContacts", {})
Path(args.output).write_text(json.dumps(evidence, indent=2), encoding="utf-8")
print("PASS: seven OS-dispatched functions, default limit, private-field filtering and invalid-limit error")
