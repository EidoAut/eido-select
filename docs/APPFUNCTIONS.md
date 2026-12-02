# AppFunctions adapter

Verified against Google Maven AppFunctions **1.0.0** and the actual generated sources. The setup page still showed rc01 while the release page and Maven metadata showed stable 1.0.0. Compile SDK 37 and AGP 9.1.1 are used. Min SDK remains 29; AppFunctions service/manager access is guarded for supported devices.

The modern abstract `BaseEidoAppFunctionService` uses `@AppFunctionServiceEntryPoint`, `@AppFunctionDeclaration` and typed `@AppFunctionSerializable` DTOs. KSP generates `EidoAppFunctionService`, the schema and serializer factories. Hilt injects repository provider and privacy settings. All methods run through a shared IO-dispatched authorization/error/rate guard.

Seven read-only methods: searchContacts, findBestContact, getContactProfile, compareContacts, findBusinessPartners, getFollowUpContacts, getMyProfessionalCard. Required and preferred criteria are typed lists. Results contain authorized profile fields, evidence, relevance, unmet preferences and unknown facts. No SQL, arbitrary storage, mutation or deletion is exposed.

Optional object strings are nullable. Omitted result limit is zero and resolved to five inside the implementation. All limits are validated. English KDoc is embedded in generated schemas. Inline property KDoc follows the official skill guidance.

In 1.0.0, the actual compiler generates IDs as `EidoAppFunctionService.FUNCTION_ID_*`, rather than the separate `Base…Ids` class described in part of the guide. The implementation uses the verified generated constants. Functions start disabled. Settings attempts to update OS availability; every invocation independently checks stored consent and rechecks it before return.

Diagnostics reports manager availability, not Gemini approval. Direct instrumented tests call all seven methods with real Room/DataStore storage. A separate API 37 emulator successfully indexed and dispatched all seven functions through `cmd app_function`, including omission defaults, withheld phone/notes and structured rejection of invalid limits. A call before consent was denied by the service. See `tests/appfunctions_smoke.py` and saved validation evidence. The older Android 16 image returned `No shell command implementation.` and did not index the service.

On a compatible testing device:

```sh
adb -s SERIAL shell cmd app_function help
adb -s SERIAL shell cmd app_function list-app-functions --package com.eido.select
adb -s SERIAL shell cmd app_function execute-app-function --package com.eido.select --function 'com.eido.select.integrations.BaseEidoAppFunctionService#searchContacts' --parameters '{"criteria":{"query":"Siemens TIA Portal"}}'
```

Inspect the device's help and generated metadata first; commands vary by system version. Enable explicit consent in the app and authorize selected contacts before positive tests. Verify denial after revocation. Test omitted parameters, invalid limits, unavailable identifiers, hidden fields, archived contacts, no matches and cancellation. Use Google's AppFunctions Testing Agent where available. Do not equate method tests with registry or Gemini validation.

The official [Testing Agent](https://github.com/android/appfunctions/tree/main/agent) was built and run on the API 37 emulator using its documented shell-identity instrumentation. It discovered EIDO Select and manually invoked `getMyProfessionalCard` successfully. This development-only testing privilege is not part of EIDO or its release runtime. No remote LLM/API key was used. See TEST_RESULTS.md for the pinned agent commit and screenshot.

To reproduce the automated registry check on a disposable emulator, install the app and test APK, run `adb -s SERIAL shell am instrument -w -e class com.eido.select.AssistantIntegrationTest -e keepDemoFixture true com.eido.select.test/androidx.test.runner.AndroidJUnitRunner`, then `python tests/appfunctions_smoke.py --serial SERIAL`. This explicit flag retains two synthetic records in the demo database and enables test consent. Never run it on a user's real device.

Sources consulted 2026-12-02: [overview](https://developer.android.com/ai/appfunctions), [setup](https://developer.android.com/ai/appfunctions/add-appfunctions), [releases](https://developer.android.com/jetpack/androidx/releases/appfunctions), [official skill](https://github.com/android/skills/tree/main/device-ai/appfunctions). The official skill was applied for service architecture, KDoc and test commands.
