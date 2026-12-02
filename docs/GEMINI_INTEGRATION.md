# Gemini distribution and validation

EIDO exposes on-device AppFunctions; it does not embed a Gemini chatbot or use private APIs, accessibility automation or UI scraping. Android MCP here refers to the native AppFunctions integration, not a self-hosted HTTP MCP server.

Native Gemini access is an external milestone. Obtain Connected Apps Platform developer-preview access and the appropriate organization/Play release permissions. Link an eligible Play app in Google Connected Console, prepare its public card and policy URLs, submit an AAB, and complete authorized testing and review. Use a separate test Play app for early experiments. Do not publish, accept organizational terms, create paid accounts or upload artifacts on behalf of the owner without their authorization.

Prepare: app icon, concise description, capabilities, example prompts, localized metadata, privacy policy and terms. Complete connected-app details before uploading the integration bundle. Use the console's current tester and release workflow, then verify actual invocation on an authorized device with consent enabled. Keep redacted evidence of discovery, successful calls, error cases and revocation. Public availability is not implied by having an APK with schemas.

No connected account, preview approval or authorized Gemini test session was supplied for this project. The deliverable therefore makes no claim that “Hey Google” or Gemini can currently discover EIDO Select. Local use remains independent of that approval.

Canonical workflow and requirements: [Google Connected Console guide](https://developer.android.com/ai/appfunctions/create-manage-connected-apps). Recheck it before submission because the program can change.
