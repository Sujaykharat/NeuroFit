$ErrorActionPreference = "Stop"

$Version = "8.7"
$Zip = "gradle-$Version-bin.zip"
$Url = "https://services.gradle.org/distributions/$Zip"
$GradleHome = Join-Path $PSScriptRoot "..\gradle-$Version"
$GradleBat = Join-Path $GradleHome "bin\gradle.bat"
$RepoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")

Set-Location $RepoRoot

if (-not (Test-Path $Zip)) {
  Write-Host "Downloading $Url"
  Invoke-WebRequest -Uri $Url -OutFile $Zip
} else {
  Write-Host "Using existing $Zip"
}

if (-not (Test-Path $GradleHome)) {
  Write-Host "Extracting $Zip"
  Expand-Archive -Force $Zip -DestinationPath $RepoRoot
}

if (-not (Test-Path $GradleBat)) {
  throw "Gradle not found at $GradleBat"
}

Write-Host "Gradle:"
& $GradleBat -v

Write-Host "Generating wrapper..."
& $GradleBat wrapper --gradle-version $Version

Write-Host "Done."

