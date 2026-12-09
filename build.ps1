param(
    [string]$Version = "1.0.0"
)

$ErrorActionPreference = "Stop"

if ($Version -notmatch '^\d+(\.\d+){1,3}$') {
    throw "La version doit contenir 2 à 4 nombres séparés par des points, par exemple 1.0.0."
}
$installerPath = Join-Path .\build\dist "KeepYourMoney-$Version.exe"
if (Test-Path -LiteralPath $installerPath) {
    throw "L'installateur existe déjà : $installerPath. Choisissez une nouvelle version avec -Version, par exemple -Version 1.0.1."
}
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    throw "Maven est introuvable. Installez Maven et ajoutez mvn au PATH."
}
if (-not (Get-Command jpackage -ErrorAction SilentlyContinue)) {
    throw "jpackage est introuvable. Installez un JDK 25 et ajoutez son dossier bin au PATH."
}

mvn clean verify
if ($LASTEXITCODE -ne 0) {
    throw "La compilation ou les tests Maven ont échoué."
}

# jpackage requiert WiX Toolset pour creer un installateur Windows EXE.
if (-not (Get-Command candle.exe -ErrorAction SilentlyContinue) -or
    -not (Get-Command light.exe -ErrorAction SilentlyContinue)) {
    throw "WiX Toolset 3 est requis pour créer l'installateur EXE. Consultez le README."
}

if (Test-Path .\build\input) {
    Remove-Item -Recurse -Force .\build\input
}
New-Item -ItemType Directory -Force .\build\input, .\build\dist | Out-Null
Copy-Item .\target\keepyourmoney.jar .\build\input\

jpackage `
  --type exe `
  --name KeepYourMoney `
  --app-version $Version `
  --input .\build\input `
  --main-jar keepyourmoney.jar `
  --main-class com.keepyourmoney.gui.Launcher `
  --icon .\packaging\windows\favicon.ico `
  --dest .\build\dist `
  --java-options "--enable-native-access=ALL-UNNAMED" `
  --java-options "-Dfile.encoding=UTF-8" `
  --win-per-user-install `
  --win-menu `
  --win-shortcut `
  --win-upgrade-uuid "5b9e9491-e555-47d1-8667-7f6aaf0b7a24"

if ($LASTEXITCODE -ne 0) {
    throw "La création de l'installateur Windows a échoué."
}

Write-Host "Installateur prêt : .\build\dist\KeepYourMoney-$Version.exe"