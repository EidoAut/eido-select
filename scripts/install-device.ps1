# Copyright (c) 2026 EIDO AUTOMATION S.L.
# All rights reserved.
#
# Purpose: Provide install device for EIDO Select.
# Responsibility: Run the named engineering workflow with explicit inputs and observable results.

param([string]$Serial, [string]$Apk, [switch]$Build)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$adbCommand = Get-Command adb -ErrorAction SilentlyContinue
$adbCandidates = @(
    "$env:ANDROID_HOME\platform-tools\adb.exe",
    "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe",
    "${env:ProgramFiles(x86)}\Android\android-sdk\platform-tools\adb.exe",
    "$projectRoot\.tools\android-sdk\platform-tools\adb.exe"
)
$adbPath = if ($adbCommand) { $adbCommand.Source } else { $adbCandidates | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1 }
if (!$adbPath) { throw 'ADB not found. Install Android SDK Platform Tools and add adb to PATH.' }
$devices = & $adbPath devices
if ($LASTEXITCODE -ne 0) { throw 'ADB could not list devices.' }
$authorized = @($devices | Where-Object { $_ -match '^\S+\s+device$' } | ForEach-Object { ($_ -split '\s+')[0] })
if ($devices -match '\s+unauthorized') { Write-Warning 'Unlock the phone and accept Allow USB debugging. Keep USB tethering connected if it supplies Internet; check authorization on the phone first.' }
if ($devices -match '\s+offline') { Write-Warning 'A device is offline. Check its screen; do not interrupt USB tethering while it supplies Internet.' }
if (!$Serial) {
    if ($authorized.Count -ne 1) { throw "Expected one authorized device; found $($authorized.Count). Connect a phone with USB debugging or pass -Serial." }
    $Serial = $authorized[0]
}
if ($Serial -notin $authorized) { throw 'Selected device is not authorized. Check adb devices and the phone screen.' }
if (!$Apk) { $Apk = Join-Path $projectRoot 'app\build\outputs\apk\debug\app-debug.apk' }
if ($Build -or !(Test-Path -LiteralPath $Apk)) {
    Push-Location $projectRoot
    try { & '.\gradlew.bat' ':app:assembleDebug' '--console=plain'; if ($LASTEXITCODE -ne 0) { throw 'APK build failed. Configure JAVA_HOME with JDK 21 and Android SDK in local.properties.' } }
    finally { Pop-Location }
}
if (!(Test-Path -LiteralPath $Apk)) { throw 'APK file not found.' }
& $adbPath -s $Serial install -r $Apk
if ($LASTEXITCODE -ne 0) { throw 'Installation failed. Check free space and signing compatibility. Existing data was not erased; do not uninstall to work around a signature error without a backup.' }
& $adbPath -s $Serial shell am start -n 'com.eido.select/.MainActivity'
if ($LASTEXITCODE -ne 0) { throw 'Installation succeeded but launch failed. Open EIDO Select manually.' }
Write-Output 'EIDO Select installed and launched. Existing data retained. Use Settings > Local intelligence to activate an installed model; advanced model import is in Settings > Advanced. Downloads are optional.'
