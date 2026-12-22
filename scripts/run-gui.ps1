param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$AppArgs
)

$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $PSScriptRoot
$MainOut = Join-Path $Root "out\main"
$DefaultFxDir = Join-Path $Root "lib\javafx"

if (-not ($env:PATH_TO_FX -and (Test-Path $env:PATH_TO_FX))) {
    $fxJars = Get-ChildItem -Path $DefaultFxDir -Filter "javafx-*.jar" -ErrorAction SilentlyContinue
    if ($fxJars.Count -lt 3) {
        & (Join-Path $PSScriptRoot "setup-javafx.ps1")
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    }
    $FxPath = $DefaultFxDir
} else {
    $FxPath = $env:PATH_TO_FX
}

& (Join-Path $PSScriptRoot "build.ps1") -IncludeUi
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$Java = if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\java.exe"))) {
    Join-Path $env:JAVA_HOME "bin\java.exe"
} else {
    "java"
}

$FxCache = Join-Path $Root "out\.openjfx-cache"
New-Item -ItemType Directory -Force -Path $FxCache | Out-Null

Write-Host "Launching Bank JavaFX Studio..."
& $Java -XX:-UsePerfData "-Djavafx.cachedir=$FxCache" --module-path $FxPath --add-modules javafx.controls -cp $MainOut com.bank.ui.BankFxApp @AppArgs
exit $LASTEXITCODE
