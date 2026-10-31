$ErrorActionPreference = 'Stop'
$AndroidRoot = $PSScriptRoot
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw 'Install Android Studio or JDK 17 before building Viora Android.' }
if (-not (Get-Command gradle -ErrorAction SilentlyContinue)) { throw 'Gradle is not installed. Open android/ in Android Studio or install Gradle 8.13, then rerun this script.' }
Push-Location $AndroidRoot
try {
  gradle --version
  if ($LASTEXITCODE -ne 0) { throw 'Could not start Gradle.' }
  gradle :app:assembleDebug
  if ($LASTEXITCODE -ne 0) { throw 'Android debug APK build failed.' }
  $ApkPath = Join-Path $AndroidRoot 'app\build\outputs\apk\debug\app-debug.apk'
  if (-not (Test-Path -LiteralPath $ApkPath -PathType Leaf)) { throw 'Gradle finished but the expected debug APK was not created.' }
  Write-Host "Debug APK created: $ApkPath"
} finally { Pop-Location }
