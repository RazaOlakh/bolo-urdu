# Bolo Urdu

Urdu and English dictation on Android 10+ (ARM64). [Download the current APK](https://github.com/RazaOlakh/bolo-urdu/releases/latest) while signed in. Verify the file against SHA256SUMS.txt before installing. Keep your existing installation to retain settings.

## Dictate

Choose the phone speech service, local Whisper Small or Groq Whisper Large V3. Allow microphone access and enable the overlay for the optional bubble. Tap to record, tap again to finish, then paste via your keyboard. Direct insertion requires compatible accessibility access. Clipboard mode works with Advanced Protection.

Offline recognition runs on the phone. Phone recognition may use the network. Groq mode sends audio after Stop, and optional AI correction sends text. Supply your own key in the app. A comparison of the last Groq dictation stays in memory for up to five minutes. Keyboard clipboard history is separate.

## Release from Windows

Use PowerShell 7.3+, Git and authenticated GitHub CLI. The original build workstation signs locally. Keep the original bolo.p12 in %LOCALAPPDATA%/BoloUrduBuild and enter its password at the masked prompt. Never commit signing material or API keys.

The workstation needs %LOCALAPPDATA%/Temp/BoloKit with a jdk-17* folder, Android build tools in android-15, platform android-35/android.jar and offline/ containing runtime.aar (sherpa-onnx), its classes.jar, kotlin.jar, r8.jar, licenses/ and sherpa-onnx-whisper-small/ (small-encoder.int8.onnx, small-decoder.int8.onnx and small-tokens.txt). These dependencies are provisioned separately. Bundled notices are in assets/licenses.

1. Increment versionName and versionCode in AndroidManifest.xml. Commit on main.
2. Run `./release.ps1 -Notes "Describe the changes"`. It builds, tests, signs and uploads a draft, then dispatches the release workflow.
3. Check [Actions](https://github.com/RazaOlakh/bolo-urdu/actions). The workflow reruns regression tests, validates the package, version and signing certificate, then attaches checksums and publishes. After an interrupted upload, inspect the draft assets and rerun the workflow with the existing tag once complete.

Source history starts with 1.19. The 1.11–1.18 archive contains historical APKs only.
