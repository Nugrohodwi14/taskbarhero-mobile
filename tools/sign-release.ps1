# Run interactively with a local JDK and Android Build Tools. Passwords stay off the command line.
param(
    [Parameter(Mandatory)][string]$KeyStore,
    [Parameter(Mandatory)][string]$KeyAlias,
    [string]$Unsigned = "$PSScriptRoot/../build/phase-10/unsigned",
    [string]$Output = "$PSScriptRoot/../build/phase-10/signed"
)
$ErrorActionPreference = "Stop"
$KeyStore = (Resolve-Path -LiteralPath $KeyStore).Path
$apk = (Resolve-Path "$Unsigned/apk/release/app-release-unsigned.apk").Path
$bundle = (Resolve-Path "$Unsigned/bundle/release/app-release.aab").Path
foreach ($tool in "apksigner", "jarsigner", "zipalign") {
    Get-Command $tool -ErrorAction Stop | Out-Null
}
New-Item -ItemType Directory -Path $Output -Force | Out-Null
$signedApk = Join-Path $Output "Rel-Neon-1.0.0.apk"
$signedBundle = Join-Path $Output "Rel-Neon-1.0.0.aab"
if ((Test-Path $signedApk) -or (Test-Path $signedBundle)) { throw "Choose an empty output directory" }
zipalign -c -P 16 4 $apk
if ($LASTEXITCODE) { throw "APK alignment failed" }
apksigner sign --ks $KeyStore --ks-key-alias $KeyAlias --out $signedApk $apk
if ($LASTEXITCODE) { throw "APK signing failed" }
apksigner verify --verbose --print-certs $signedApk
if ($LASTEXITCODE) { throw "APK signature verification failed" }
jarsigner -keystore $KeyStore -signedjar $signedBundle $bundle $KeyAlias
if ($LASTEXITCODE) { throw "Bundle signing failed" }
jarsigner -verify -strict -keystore $KeyStore $signedBundle $KeyAlias
if ($LASTEXITCODE) { throw "Bundle verification failed" }
Get-FileHash -Algorithm SHA256 -LiteralPath $signedApk,$signedBundle
