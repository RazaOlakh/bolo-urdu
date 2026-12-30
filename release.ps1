#Requires -Version 7.3
param([Parameter(Mandatory)][string]$Notes)
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
Set-Location $PSScriptRoot
$repo='RazaOlakh/bolo-urdu'
if (git status --porcelain) {throw 'Commit changes first'}
if ((git branch --show-current) -ne 'main') {throw 'Release from main'}
$v=([xml](Get-Content AndroidManifest.xml -Raw)).manifest.versionName
if ($v -notmatch '^[0-9]+(\.[0-9]+)+$'){throw 'Invalid version'}
$tag="v$v"
$apk="Bolo-Urdu-$v.apk"
& ./build.ps1
git push origin main
if ((gh api "repos/$repo/commits/main" --jq .sha) -ne (git rev-parse HEAD)){throw 'Remote mismatch'}
gh release create $tag --repo $repo --draft --target (git rev-parse HEAD) --title "Bolo Urdu $v" --notes $Notes $apk
gh workflow run release.yml --repo $repo --ref main -f "tag=$tag"
