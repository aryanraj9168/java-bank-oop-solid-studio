param(
    [switch]$IncludeUi
)

$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $PSScriptRoot
$MainOut = Join-Path $Root "out\main"
$TestOut = Join-Path $Root "out\test"
$ResourcesDir = Join-Path $Root "src\main\resources"

$Javac = if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin\javac.exe"))) {
    Join-Path $env:JAVA_HOME "bin\javac.exe"
} else {
    "javac"
}

$FxPath = $null
if ($env:PATH_TO_FX -and (Test-Path $env:PATH_TO_FX)) {
    $FxPath = $env:PATH_TO_FX
} elseif (Test-Path (Join-Path $Root "lib\javafx")) {
    $fxJars = Get-ChildItem -Path (Join-Path $Root "lib\javafx") -Filter "javafx-*.jar" -ErrorAction SilentlyContinue
    if ($fxJars.Count -ge 3) {
        $FxPath = Join-Path $Root "lib\javafx"
    }
}

New-Item -ItemType Directory -Force -Path $MainOut, $TestOut | Out-Null

$AllMainFiles = Get-ChildItem -Recurse -Path (Join-Path $Root "src\main\java") -Filter "*.java" |
    Select-Object -ExpandProperty FullName
$CoreFiles = $AllMainFiles | Where-Object { $_ -notmatch "[\\/]com[\\/]bank[\\/]ui[\\/]" }
$UiFiles = $AllMainFiles | Where-Object { $_ -match "[\\/]com[\\/]bank[\\/]ui[\\/]" }
$TestFiles = Get-ChildItem -Recurse -Path (Join-Path $Root "src\test\java") -Filter "*.java" |
    Select-Object -ExpandProperty FullName

Write-Host "Compiling $($CoreFiles.Count) core Java source files..."
& $Javac -J-XX:-UsePerfData --release 21 -encoding UTF-8 -d $MainOut @CoreFiles
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

if ($UiFiles.Count -gt 0) {
    if ($FxPath) {
        Write-Host "Compiling $($UiFiles.Count) JavaFX UI source files (OpenJFX: $FxPath)..."
        & $Javac -J-XX:-UsePerfData --release 21 -encoding UTF-8 --module-path $FxPath --add-modules javafx.controls -cp $MainOut -d $MainOut @UiFiles
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    } elseif ($IncludeUi) {
        Write-Error "JavaFX SDK not found. Run .\scripts\setup-javafx.ps1 first or set PATH_TO_FX."
        exit 1
    } else {
        Write-Host "Skipping JavaFX UI compilation (run .\scripts\setup-javafx.ps1 to enable GUI)."
    }
}

if (Test-Path $ResourcesDir) {
    Copy-Item -Path (Join-Path $ResourcesDir "*") -Destination $MainOut -Recurse -Force -ErrorAction SilentlyContinue
}

Write-Host "Compiling $($TestFiles.Count) test source files..."
& $Javac -J-XX:-UsePerfData --release 21 -encoding UTF-8 -cp $MainOut -d $TestOut @TestFiles
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Build succeeded -> $MainOut & $TestOut"
