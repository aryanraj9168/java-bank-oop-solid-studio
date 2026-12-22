$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $PSScriptRoot
$FxVersion = "21.0.6"
$FxDir = Join-Path $Root "lib\javafx"
$BaseUrl = "https://repo1.maven.org/maven2/org/openjfx"
$Classifier = "win"
$Modules = @("javafx-base", "javafx-graphics", "javafx-controls")

New-Item -ItemType Directory -Force -Path $FxDir | Out-Null

foreach ($mod in $Modules) {
    $jarName = "$mod-$FxVersion-$Classifier.jar"
    $target = Join-Path $FxDir $jarName
    if (Test-Path $target) {
        Write-Host "Already present: $jarName"
        continue
    }
    $url = "$BaseUrl/$mod/$FxVersion/$jarName"
    Write-Host "Downloading $jarName from Maven Central..."
    Invoke-WebRequest -Uri $url -OutFile $target -UseBasicParsing
}

Write-Host "OpenJFX $FxVersion ($Classifier) ready in $FxDir"
