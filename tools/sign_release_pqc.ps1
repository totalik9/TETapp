param(
    [string]$UnsignedApk = "C:\Users\IPP\Documents\Projects\TETapp\app\build\outputs\apk\release\app-release-unsigned.apk",
    [string]$OutApk = "C:\Users\IPP\Documents\Projects\TETapp\app\build\outputs\apk\release\TET-Elektrotehnika-v1.7-pqc-release.apk"
)

$ErrorActionPreference = "Stop"
$env:JAVA_HOME = "C:\tools\jdk-25"
$bt = "C:\tools\android-sdk\build-tools\37.0.0"
$signDir = "C:\Users\IPP\.tetapp-signing"
$passFile = Join-Path $signDir "pass.txt"
$ec1Ks = Join-Path $signDir "tetapp-classical-ec.p12"
$ec2Ks = Join-Path $signDir "tetapp-classical-ec-v32.p12"
$pqKs = Join-Path $signDir "tetapp-pqc-mldsa87.p12"
$linEc = Join-Path $signDir "lineage-ec.bin"
$linPq = Join-Path $signDir "lineage-pqc.bin"

$alignedApk = Join-Path (Split-Path $OutApk) "app-release-aligned.apk"
Remove-Item $alignedApk, $OutApk -ErrorAction SilentlyContinue

& (Join-Path $bt "zipalign.exe") -p -f 4 $UnsignedApk $alignedApk
if ($LASTEXITCODE -ne 0) { throw "zipalign failed with exit code $LASTEXITCODE" }

$env:TET_KS_PASS = (Get-Content -Raw $passFile).Trim()
try {
    & (Join-Path $bt "apksigner.bat") sign `
        --out $OutApk `
        --min-sdk-version 35 `
        --v2-signing-enabled true `
        --v3-signing-enabled true `
        --ks $ec1Ks --ks-type PKCS12 --ks-key-alias tetapp-ec --ks-pass "env:TET_KS_PASS" `
        --next-signer `
        --ks $ec2Ks --ks-type PKCS12 --ks-key-alias tetapp-ec2 --ks-pass "env:TET_KS_PASS" --signer-lineage $linEc --hybrid-signer-role classical `
        --next-signer `
        --ks $pqKs --ks-type PKCS12 --ks-key-alias tetapp-mldsa --ks-pass "env:TET_KS_PASS" --signer-lineage $linPq --hybrid-signer-role pqc `
        $alignedApk
    if ($LASTEXITCODE -ne 0) { throw "apksigner sign failed with exit code $LASTEXITCODE" }
} finally {
    Remove-Item Env:\TET_KS_PASS -ErrorAction SilentlyContinue
    Remove-Item $alignedApk -ErrorAction SilentlyContinue
}

Write-Host "`nSigned APK: $OutApk"
& (Join-Path $bt "apksigner.bat") verify --verbose --print-certs --min-sdk-version 35 $OutApk
if ($LASTEXITCODE -ne 0) { throw "apksigner verify failed with exit code $LASTEXITCODE" }
