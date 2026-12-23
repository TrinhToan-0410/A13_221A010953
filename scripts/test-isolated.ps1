param([string]$Adb = "adb", [string]$Serial = "emulator-5554")
$ErrorActionPreference = "Stop"
$projectRoot = Split-Path $PSScriptRoot -Parent
$package = "vn.edu.vhu.ltdd.a12sqlite.remaining"
$logDir = Join-Path $projectRoot "build/isolated-test"
New-Item -ItemType Directory -Force -Path $logDir | Out-Null
Push-Location $projectRoot
try {
    & ./gradlew.bat -PtestBuildType=remaining :app:assembleRemaining :app:assembleRemainingAndroidTest :app:lintRemaining --console=plain
    if ($LASTEXITCODE -ne 0) { throw "Gradle failed" }
    & $Adb -s $Serial install -r app/build/outputs/apk/remaining/app-remaining.apk
    if ($LASTEXITCODE -ne 0) { throw "App install failed" }
    & $Adb -s $Serial install -r app/build/outputs/apk/androidTest/remaining/app-remaining-androidTest.apk
    if ($LASTEXITCODE -ne 0) { throw "Test install failed" }
    # Chỉ xóa dữ liệu package thử cố định; không tác động A12/A13 chính.
    & $Adb -s $Serial shell pm clear $package
    if ($LASTEXITCODE -ne 0) { throw "Fixture reset failed" }
    $runnerOutput = & $Adb -s $Serial shell am instrument -w -r "$package.test/androidx.test.runner.AndroidJUnitRunner"
    $runnerOutput | Set-Content -Encoding utf8 (Join-Path $logDir "instrumentation.txt")
    $runnerOutput | Write-Output
    if (($runnerOutput -join "`n") -notmatch 'OK \(10 tests\)' -or ($runnerOutput -join "`n") -match 'INSTRUMENTATION_STATUS_CODE: -3') {
        throw "Expected all 10 instrumented tests to pass without skips"
    }
} finally { Pop-Location }
