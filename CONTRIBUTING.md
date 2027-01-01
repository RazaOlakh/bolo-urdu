# Contributing to Bolo Urdu

Start with the [project handoff](docs/handoff.md), [test plan](docs/dictation-tests.md) and [purple release guide](docs/purple-release.md). The current build packages both offline engines. Prepare TinyASR before running any build variant.

For installation on a phone, use the [beginner guide](README.md). These instructions are for people modifying the source.

## Report a dictation problem

Open an [issue](https://github.com/RazaOlakh/bolo-urdu/issues) with your Android and Bolo versions, speech engine, AI correction setting, and whether you used the bubble or main screen. Give a **made-up** sentence, the expected text and the actual result. For Groq, the comparison dialog can help identify which stage changed the text. Remove private details. See [security reporting](SECURITY.md) for sensitive issues.

## Build a development APK on Windows

Use PowerShell 7.3+, Git, a JDK 17 distribution and Android SDK Platform 35 with Build Tools 35.0.0. This project uses a PowerShell build script. No Groq account or production signing key is needed.

```powershell
git clone https://github.com/RazaOlakh/bolo-urdu.git
cd bolo-urdu
$kit = "$HOME\AppData\Local\Temp\BoloKit"
New-Item -ItemType Directory -Force "$kit\offline" | Out-Null
# The build takes license notices directly from this checkout.
```

Stage the following folders inside `$kit`. The folder names matter. This temporary directory can be cleared by Windows. Keep downloads elsewhere if you want to reuse them.

| Destination under BoloKit | Contents |
| --- | --- |
| `jdk-17` | JDK root with `bin/java.exe` and `bin/keytool.exe` |
| `android-35` | Android SDK `platforms/android-35` contents including `android.jar` |
| `android-15` | SDK `build-tools/35.0.0` contents including `aapt2.exe`, `zipalign.exe` and `lib/apksigner.jar` |
| `offline/runtime.aar` | [sherpa-onnx 1.12.20 Android runtime](https://github.com/k2-fsa/sherpa-onnx/releases/download/v1.12.20/sherpa-onnx-1.12.20.aar) |
| `offline/classes.jar` | Extract this file from the root of `runtime.aar` using a ZIP reader |
| `offline/kotlin.jar` | [Kotlin standard library 2.1.21](https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/kotlin-stdlib/2.1.21/kotlin-stdlib-2.1.21.jar) |
| `offline/r8.jar` | [R8 8.9.35](https://dl.google.com/dl/android/maven2/com/android/tools/r8/8.9.35/r8-8.9.35.jar) |
| `offline/sherpa-onnx-whisper-small` | Extract the [multilingual Small archive](https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/sherpa-onnx-whisper-small.tar.bz2) into `offline`. Keep `small-encoder.int8.onnx`, `small-decoder.int8.onnx` and `small-tokens.txt` in this folder. |

<details>
<summary>SHA-256 hashes of the dependency downloads used for 1.19</summary>

```text
e3905b1258b577d8d374db798618602ceaaff5805cbf9b356ab25267cd98144d  runtime.aar
263bdc679e1f62012db7b091796279b6d71cf36f4797a98ff1ace05835f201c8  kotlin.jar
204b2fc2b0f4e888dc0ef748b58090def1bf4185068d36abbb94841dbc7107a8  r8.jar
486a46afbb7ba798507190ffe02fea2dd726049af212e774537efac6afb210a6  sherpa-onnx-whisper-small.tar.bz2
```

</details>

From the repository root run

```powershell
./prepare-tiny.ps1
./build.ps1 -Development
```

This compiles the app, runs `test/Check.java`, bundles ARM64 libraries and the model, signs the APK and verifies its signature. The output ends in `-dev.apk`. Its test keystore is created under `%LOCALAPPDATA%\BoloUrduDev` with a public development password. Never use it for production. The development build uses the same package name and a different signature. Test on a separate ARM64 device or emulator to avoid removing an official installation.

## Submit a change

Fork the repository, create a branch, and keep each pull request focused. Add a regression case for text changes. Check Urdu script, English names, numbers, negation, pauses and trailing words. For UI changes include manual test steps. Check `git status` and `git diff --cached` before committing. The ignore list is intentionally restrictive. Add explicit exceptions for any new source files. Keep keys, device logs, recordings, local preferences and APKs out of commits.

## Original green releases

These are historical instructions for the original app. For the current purple app follow the [purple release guide](docs/purple-release.md).

Only the maintainer with the original keystore and repository write access should run `release.ps1`. Fork maintainers must first change the repository name in that script and the signing fingerprint in the workflow.

1. Increment both versions in `AndroidManifest.xml`, commit on `main` and start with a clean tree.
2. With GitHub CLI authenticated, run `./release.ps1 -Notes "Describe the changes"`. The production build uses `%LOCALAPPDATA%\BoloUrduBuild\bolo.p12` and a masked password prompt.
3. The script pushes main, creates a signed APK draft and dispatches [the workflow](.github/workflows/release.yml). Monitor [Actions](https://github.com/RazaOlakh/bolo-urdu/actions). It reruns text tests, checks the package, version and certificate, adds checksums and publishes.
4. Verify the release assets and compare the downloaded APK against the local build. If publication fails, inspect the draft and correct missing assets before rerunning the workflow for the same tag.

## Separate Bolo 1.20 build

Use PowerShell 7.3+ on Windows and run `./build.ps1 -Access` to create the purple Bolo 1.20 app with the distinct application ID `app.bolo.urdumix.access`. It can coexist with Bolo Urdu. It uses separate preferences, permissions and API keys. This build is for device testing. It does not confer any Android accessibility verification.

On the first build the signer creates a separate PKCS12 keystore in the local Windows profile under `AppData\Local\BoloUrduBuild\Access120`. It stores a randomly generated password encrypted with Windows DPAPI for the current user. Later builds reuse those files and check the signing certificate. Preserve the original Windows profile and keep an independent secure backup before migrating devices. Copying the encrypted password file alone to another computer does not make it usable. Never commit signing files or passwords. The release workflow checks a separate package and certificate for each supported release family.

### TinyASR and the purple update

Before building 1.21 or 1.22, install Git, Python 3, Rust stable with the aarch64-linux-android target and Android NDK r27d on Windows. Set ANDROID_NDK_HOME to the NDK root. Run ./prepare-tiny.ps1 with PowerShell 7.3+ to verify source and model hashes and build the ARM64 JNI library. Then run ./build.ps1 -Access with the existing BoloKit prerequisites. Never distribute a different signing key as an update. The release workflow checks the purple package and signing certificate for 1.20, 1.21 and 1.22.
