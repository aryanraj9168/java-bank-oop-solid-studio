$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $PSScriptRoot
$MainOut = Join-Path $Root "out\main"
$TestOut = Join-Path $Root "out\test"

& (Join-Path $PSScriptRoot "build.ps1")
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$Java = if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\java.exe"))) {
    Join-Path $env:JAVA_HOME "bin\java.exe"
} else {
    "java"
}

& $Java -XX:-UsePerfData -cp "$MainOut;$TestOut" com.bank.AllTests
exit $LASTEXITCODE
