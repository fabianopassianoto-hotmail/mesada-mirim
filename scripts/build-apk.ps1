$ErrorActionPreference = 'Stop'
$toolsRoot = 'D:\DevTools\Android'
$sdkPath = Join-Path $toolsRoot 'Sdk'
$jdkPath = Get-ChildItem (Join-Path $toolsRoot 'jdk21') -Directory | Select-Object -First 1 -ExpandProperty FullName

$env:JAVA_HOME = $jdkPath
$env:ANDROID_HOME = $sdkPath
$env:ANDROID_SDK_ROOT = $sdkPath
$env:GRADLE_USER_HOME = 'D:\DevTools\Gradle'
$env:TEMP = Join-Path $toolsRoot 'temp'
$env:TMP = $env:TEMP

Set-Location (Split-Path $PSScriptRoot -Parent)
if (-not (Test-Path 'local.properties')) {
    "sdk.dir=$($sdkPath.Replace('\', '\\'))" | Set-Content -Encoding Ascii 'local.properties'
}

& .\gradlew.bat assembleDebug --no-daemon
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Write-Host 'APK: app\build\outputs\apk\debug\app-debug.apk'
