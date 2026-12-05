# Owner-controlled beta signing and draft distribution

No distribution key was found in the project configuration and none has been created. Do not send private keys/passwords in chat or commit them. Do not substitute Android debug signing for distribution authorization.

## Owner procedure

Use Android Studio's Generate Signed App Bundle or APK workflow to create/select a signing key in a secure location outside this repository. The owner chooses identity, alias, strong passwords, custody and encrypted offline backup. Confirm that the certificate belongs to the intended publisher and retain it for compatible future updates. This procedure is prepared, not executed here. See [Android signing guidance](https://developer.android.com/studio/publish/app-signing).

Configure a protected GitHub environment named beta-distribution with required owner reviewers and restrict deployment branches. Add secrets EIDO_KEYSTORE_BASE64, EIDO_STORE_PASSWORD, EIDO_KEY_PASSWORD and EIDO_KEY_ALIAS through GitHub's secure settings. Base64 is transport encoding, not encryption. Set EIDO_CERTIFICATE_SHA256 to the approved public certificate digest and EIDO_BETA_PREPARATION_APPROVED=true only after owner review of licensing, notices and release gates. See [GitHub environment/secrets guidance](https://docs.github.com/en/actions/how-tos/write-workflows/choose-what-workflows-do/use-secrets).

The manual beta-draft workflow reuses quality checks, retrieves the unsigned release from the same run, aligns/signs it in temporary runner storage, verifies signature/package/version/debuggability/model exclusion, creates checksums, installs/launches the signed APK on an isolated emulator, and creates only an unpublished draft pre-release. It never makes the repository public or publishes the draft. Existing release/tag collisions must be reviewed, never overwritten automatically. Signing material is deleted in an always-run cleanup step; use trusted ephemeral runners only.

Workflow dispatch is available after GitHub has the workflow on its default branch. This task does not merge main. Review the branch and workflow before the owner explicitly approves integration. Required environment protection must be configured by the owner; a YAML environment name alone does not establish approval protection.

Local packaging command (after authorized external signing):

```text
python scripts/package_beta.py --apk <signed-apk> --output <new-output-directory> --apksigner <sdk-apksigner> --aapt <sdk-aapt> --certificate-sha256 <approved-public-digest>
```

The package script rejects missing/mismatched/debug certificates and wrong package/version. apksigner verification must succeed first. SHA256SUMS identifies bytes, not publisher authorization. Retain the source revision, signature fingerprint, test results and installation evidence with each beta. See [apksigner](https://developer.android.com/tools/apksigner) and [draft release CLI](https://cli.github.com/manual/gh_release_create).
