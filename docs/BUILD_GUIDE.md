# Build guide

Pinned build: Gradle 9.3.1, AGP 9.1.1, Kotlin/Compose compiler 2.4.21, KSP 2.3.14, Hilt 2.60.1, Room 2.8.5, AppFunctions 1.0.0, Compose BOM 2026.11.01. Exact remaining dependencies are in `app/build.gradle.kts`. Compatibility was checked by dependency resolution and compilation, not merely by choosing latest versions.

Requirements: JDK 21, Android SDK Platform 37.0, Build Tools 36.0.0, platform-tools. Dependencies must be downloaded once. The installed app operates without Internet; first builds do not.

Windows PowerShell:

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-21'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
# local.properties: sdk.dir=C:/path/to/Android/Sdk
./gradlew.bat :domain:test :app:assembleDebug :app:lintDebug
./gradlew.bat :app:assembleDebugAndroidTest
adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk
adb -s emulator-5554 install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s emulator-5554 shell am instrument -w com.eido.select.test/androidx.test.runner.AndroidJUnitRunner
```

Linux:

```sh
export JAVA_HOME=/path/to/jdk-21
export ANDROID_HOME="$HOME/Android/Sdk"
chmod +x gradlew
./gradlew :domain:test :app:assembleDebug :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

Open the root folder in Android Studio. Use JDK 21 for Gradle. `local.properties`, `.tools`, build products and development machine paths are not tracked. This session used a local SDK under `.tools/android-sdk` because the system SDK directory was not writable. Point a new checkout at its own SDK.

Release: `./gradlew :app:assembleRelease :app:bundleRelease`. These artifacts are unsigned unless the owner supplies a separately managed signing configuration. Never reuse the debug key for production. See release guide.

AGP documentation: https://developer.android.com/build/releases/agp-9-1-0-release-notes

For API 37 emulators, use current Android command-line tools. Older avdmanager versions can incorrectly write `target=android-0` into the AVD's root INI for a `37.0` system image. Verify `target=android-37.0`; the incorrect value caused a SurfaceFlinger crash loop in this session despite `sys.boot_completed=1`. The verified API 37 test environment used Emulator 37.3.10 with SwiftShader and WHPX after correcting that metadata.

For a cached build, add `--offline`. Local AI models are separate, optional downloads; no model download is needed to compile or run conventional features. See TESTING.md before running Android tests on a real phone.
