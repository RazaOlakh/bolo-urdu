# Purple Bolo release runbook

Read [project context](handoff.md) and [build prerequisites](../CONTRIBUTING.md). Use PowerShell 7.3+ from this repository. For documentation changes, review, commit, push and verify the remote commit. Only publish a new APK for an installable change.

## Signed builds

- Purple 1.29, version code 30, 19,830,659 bytes. Release APK SHA-256 `d76c3f958084d280139f2e52afb49255aefdf5b603a7fc0fa34f5b602f1c8765`. Local build passed the regression tests, signature check and both ARM ABI checks. No Android device was connected for visual testing.

- Purple 1.28, version code 29, 19,830,657 bytes. Release APK SHA-256 `c2ea1c5d70cc3b4d7c2e85021b984cc2ec72c1f589fd749c9bb21bfa48cccaa0`. Verified the purple signer and both ARM library sets. The in-app updater matches the published `Bolo-Access-<version>.apk` and GitHub asset digest.

- Purple 1.27, version code 28, 19,818,369 bytes. Release APK SHA-256 `b1a1d29719164e6feb29af228b059cf768ea44c9695f8d28c82f7573781a29bd`. Verified the existing purple signer and both ARM library sets. The redesign uses the same package and local app data migration path.

- Purple 1.26, version code 27, 19,806,081 bytes. Release APK SHA-256 `bb4921d3dbc987000b6100cc42b25020a4324371c2f8a4af68ad918b59d29d2e`. Verified both ARM library sets and the existing purple signer. Pin new Whisper downloads to revisions and hashes in OfflineCatalog. Keep the existing models-v1 assets intact. Run PackCheck probe before publishing and check the [offline model results](dictation-tests.md).

- Purple 1.25, version code 26, 19,801,987 bytes. Release APK SHA-256 `57a4adbfbaa3e64a7427ca237756005d6d718e8ca7da4adde5765626b5209650`. Verified five native libraries per ABI and the previous purple signer.
- Purple 1.24, version code 25, 27,538,917 bytes. Local SHA-256 `cbd0ed2a1e92e70dbfa9ecf653f2acddb682728d15220b1d34809ed4e791f29a`.
- Purple 1.23, version code 24, 27,538,920 bytes. Local SHA-256 `0326a595691b858a424778da149484966ac41dbb959bd500c3faabdb3fdc6513`. Rebuild JNI with prepare-tiny.ps1 for the runFile entry point. The separate models-v1 release contains five unchanged data files, licenses and SHA256SUMS.txt. Never overwrite those assets. For new model revisions publish a separate versioned data release with latest disabled, bump both the URL and local storage version and refresh the digest checks in CI.

- Purple 1.22, version code 23, file `Bolo-Access-1.22.apk`, 448,145,225 bytes. Local SHA-256 `5ffd8ab5d19b91e826d4c0d00ba8d9f1017f948b921a05a389dc7717bef35007`.

- [1.21](https://github.com/RazaOlakh/bolo-urdu/releases/tag/v1.21) was published from `a02ee84` by [run 53164129176](https://github.com/RazaOlakh/bolo-urdu/actions/runs/53164129176). Android version code 22, minimum API 29, target 35, ARM64.
- Package `app.bolo.urdumix.access`, file `Bolo-Access-1.21.apk`, 448,128,772 bytes. SHA-256 `f212e3902155fea9d8bc862fe271749fb1a5c5623d3071a708b841c1f7957d58` matched the uploaded asset.
- Purple certificate SHA-256 `66054f6af71f3fbda947649b15d4fb47874732e42f9dce302f6655e05c63ec40`. This public fingerprint identifies the signing certificate. The private key and DPAPI-protected password stay outside the repository. Use the existing maintainer Windows profile. Stop if the signing material is missing or the certificate changes. A new key would break in-place updates.
- The green app uses `app.bolo.urdumix`. The current [release.ps1](../release.ps1) targets that original package. Purple releases use the steps below.

## Prepare and test

1. Check `git status -sb`, `git remote -v`, `gh auth status` and the latest published tag. Confirm the intended repo and branch. Keep unrelated work untouched. Avoid staging the parent workspace.
2. Increment versionName and versionCode in [AndroidManifest.xml](../AndroidManifest.xml). Update both hard-coded purple labels in [build.ps1](../build.ps1) and the purple version condition in [release.yml](../.github/workflows/release.yml). At 1.29 only versions 1.20 through 1.29 select the purple certificate. A future version will take the green branch unless updated. Refresh both guides and the handoff.
3. The signer refuses to overwrite an existing APK. Before rebuilding the same unpublished version, verify the previous hash and archive the previous local build outside the repo. Stage BoloKit as described in CONTRIBUTING. [prepare-tiny.ps1](../prepare-tiny.ps1) verifies pinned sources, builds Rust static libraries for aarch64-linux-android and armv7-linux-androideabi with NEON and links the JNI bridge with NDK clang. On the original machine Rust was installed under BoloKit/tiny with separate cargo and rustup homes. If needed, use these session-local settings.

```powershell
$kit = Join-Path $HOME 'AppData/Local/Temp/BoloKit'
if (Test-Path "$kit/tiny/cargo/bin/cargo.exe") {
    $env:CARGO_HOME = "$kit/tiny/cargo"
    $env:RUSTUP_HOME = "$kit/tiny/rustup"
    $env:Path = "$env:CARGO_HOME/bin;$env:Path"
}
rustup target add aarch64-linux-android armv7-linux-androideabi
./prepare-tiny.ps1
./build.ps1 -Access
```

4. Review the build tests and signing output. Check version, application ID, both ARM library sets, models and licenses. Follow [device checks](dictation-tests.md) and document untested cases. Do not silently disable phone security. Keep development builds and test signers off production installations.
5. Review the diff, stage intended paths explicitly and run `git diff --cached --check`. The ignore file uses an allowlist. Check that new required files are tracked. Keep APKs, keys and local fixtures out of Git. Commit on main.

## Publish from a clean tree

Use a fresh tag for the new version. Check existing drafts first. Resume a failed draft after inspecting its assets and workflow logs. Never overwrite an already published version.

```powershell
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
$repo = 'RazaOlakh/bolo-urdu'
if ((git branch --show-current) -ne 'main' -or (git status --porcelain)) { throw 'Check branch and working tree' }
$v = ([xml](Get-Content AndroidManifest.xml -Raw)).manifest.versionName
$apk = "Bolo-Access-$v.apk"
$sha = git rev-parse HEAD
$hash = (Get-FileHash $apk -Algorithm SHA256).Hash.ToLowerInvariant()
git push origin main
if ((gh api "repos/$repo/commits/main" --jq .sha) -ne $sha) { throw 'Remote mismatch' }
$notes = Read-Host 'Release notes including device test status'
gh release create "v$v" $apk --repo $repo --draft --target $sha --title "Bolo $v" --notes $notes
gh workflow run release.yml --repo $repo --ref main -f "tag=v$v"
```

Watch the reported run with `gh run watch RUN_ID --exit-status`. The workflow tests Java logic, downloads the draft APK, checks the package, version and signer, adds SHA256SUMS.txt and publishes. It does not build the APK or test the phone. Keep main on the same commit while it runs.

```powershell
$r = gh release view "v$v" --repo $repo --json isDraft,assets,url | ConvertFrom-Json
$a = $r.assets | Where-Object name -eq $apk
if ($r.isDraft -or $a.state -ne 'uploaded' -or $a.size -ne (Get-Item $apk).Length -or
    $a.digest -ne "sha256:$hash" -or 'SHA256SUMS.txt' -notin $r.assets.name) { throw 'Verify published assets' }
$r.url
```

Share the verified release and download links. State whether installation and phone tests actually ran.
