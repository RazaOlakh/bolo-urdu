![Bolo Urdu — Android voice dictation](docs/bolo.svg)

# Bolo Urdu

[Data and privacy](PRIVACY.md) · [Verify the signer](SECURITY.md) · [Build or contribute](CONTRIBUTING.md)

## New in 1.29

The floating keyboard button uses the original blue and violet waveform. Hold it to open the language menu.

## Language switching and updates

With the keyboard open, tap Bolo’s floating mic to start or stop. Hold the mic until its ring lights up to choose **Urdu script**, **Roman Urdu**, **Urdu script + English**, or **English only**. The choice is saved on this phone and applies to the next recording. You can also change it in **Settings → Voice & language → Language**.

Roman Urdu uses local phonetic spelling. In Urdu script mode, Latin words are rendered phonetically in Urdu script. The mixed mode keeps Latin spelling when the engine or personal dictionary supplies it. With TinyASR selected, English uses a downloaded multilingual Whisper model. If you have none, download one from **Offline models** first.

Open the Settings gear to check GitHub for updates. Tap **Download Bolo** when a new release is available, then **Install Bolo**. Android asks for confirmation and applies the phone’s app installation rules.

## Purple interface

Dictate opens with a purple microphone, a transcript preview and a keyboard bubble switch. Tap **Full text** for a selectable transcript. **Clear** offers **Undo** until the next recording. Use the bottom bar to go to **History** or **Dictionary**.

Open the gear for **Appearance**, **Keyboard bubble**, **Voice & language**, and **Tools**. Choose **Dark** or **Light** in Appearance. Dark is the first-launch default. The home voice selector shows **Offline** when the selected local model is installed.

## Offline models

Choose from **seven offline models**. Open **Offline models → Compare all models** to see how much you need to download and how often words were wrong in a small Urdu test. The app downloads only what you choose.

| Model | Download | Urdu word error rate |
| --- | ---: | ---: |
| TinyASR | 45.1 MB | 11.3% |
| Whisper Tiny | 103.6 MB | 81.0% |
| Whisper Base | 160.6 MB | 57.0% |
| Whisper Small | 375.5 MB | 40.8% |
| Whisper Medium | 946.1 MB | 33.8% |
| Whisper Turbo | 1,036.6 MB | 69.0% |
| Whisper Large V3 | 1,775.8 MB | 34.9% |

Lower is better. These are [desktop results](docs/dictation-tests.md) on 13 read Urdu clips with 284 reference words, before dictionary or AI corrections. Mixed Urdu and English, accents and phone performance can differ. The three largest models can run slowly or close the app on low-memory or 32-bit phones. Start with **TinyASR** if space or memory is limited.

### Recording and compatibility

Tap **Mic** to record on the main screen. **Cancel** discards the current take before you tap **Stop** and restores your previous draft. Use **Read full text** to review longer dictations. Bubble settings, voice choices and tools have separate headings. Buttons stack when labels need more room.

One full APK supports both 32-bit ARMv7 with NEON and 64-bit ARM. Android selects the matching libraries during installation. The download is smaller because the native libraries are compressed. Allow extra space for installation. Both offline engines remain available. Galaxy A14 installation and 32-bit dictation still need device confirmation.

## Personal dictionary and history

A new installation starts with an **empty dictionary**. Open **Dictionary → + Add word** to save your own spelling pairs on this device. When updating, keep the old app installed. Custom entries stay active. Exact matches to the previous built-in list are stored separately on that phone. Use **Dictionary → Previous words → Restore** to bring them back without replacing your edits, or **Delete archive** to discard them.

**History → Save on this phone** is off by default. Turn it on to keep the last 50 dictations as text. Turning it off stops new saves. **History → Clear → Delete** removes the saved entries without touching your dictionary. Bolo does not sync these lists. Online dictation still sends speech to the selected provider.

## Models and upgrades

The APK is **19.8 MB**. Use **Phone speech service** or **Groq** without downloading any Bolo models. For local dictation, open **Offline models** and choose **Download** under one model. Prefer Wi-Fi. Wait for **Ready**, then tap **Use model** or close if already selected. Pause, Resume and Remove are in the same screen. If Android stops the app, reopen it and resume. A server may restart an interrupted file.

Update purple 1.20–1.28 in place. Updates from releases before 1.23 require a separate model download. Download only the ones you want. Bolo keeps your selected engine and will prompt for missing weights before recording. Comparison also needs TinyASR. Your existing spelling rules are imported into a local SQLite dictionary. Search in either language and tap a result to edit it. Open **Voice** to choose **TinyASR · Offline**. Tap **Mic**, speak, then tap **Stop**. The bubble uses the same engine. The screenshots below show the earlier layout.

To try mixed speech, set your Groq key under **Voice**. Open **Compare & test → Record once**, confirm **Record**, speak a sentence and tap **Stop**. Try “آج کی meeting صبح 10 بجے ہے۔” Check spelling, missing words and digits. Bolo sends this one recording to Groq even if you normally use offline dictation. It shows both transcripts before correction and dictionary substitutions. The Groq prompt does not include your spelling list. Try unfamiliar names too. Reopen **Last result** within 5 minutes.

> **Purple Bolo 1.29** installs alongside [green Bolo 1.19](https://github.com/RazaOlakh/bolo-urdu/releases/tag/v1.19). Your settings, dictionary and API key stay in the original app. Enable only one bubble at a time. If Advanced Protection blocks direct typing, keep it on and tap Paste on your keyboard.

**Speak in Urdu, keep English names in English, and use the keyboard you already know.** Bolo turns speech into text you can paste into messages, notes and other apps. After downloading a model, you can dictate offline without signing in.

**[Download the Android app](https://github.com/RazaOlakh/bolo-urdu/releases/latest)** · **[اردو میں مکمل رہنمائی](README.ur.md)** · [Report a problem](https://github.com/RazaOlakh/bolo-urdu/issues) · [Build from source](CONTRIBUTING.md)

Android 10 or newer · ARMv7 NEON and ARM64 phones · 19.8 MB plus optional models · [MIT license](LICENSE)

> آج میں نے Carrefour اور Amazon پر Samsung Galaxy کی قیمت چیک کی ہے۔

This is an example of mixed Urdu and English. Recognition varies with pronunciation, background noise and the speech engine. Check names, prices and numbers before sending.

## See Bolo in action

<p align="center">
  <a href="docs/controls.jpg"><img src="docs/controls.jpg" width="25%" alt="Bolo home screen with Mic, speech engine choices and bubble controls"></a>
  <a href="docs/bubble.svg"><img src="docs/bubble.svg" width="34.5%" alt="Illustration of the movable waveform above the keyboard, recording and finishing"></a>
  <a href="docs/compare.jpg"><img src="docs/compare.jpg" width="36%" alt="Bolo comparison dialog showing the original Urdu transcript, AI edits, local rules and final draft"></a>
</p>

Tap any image to enlarge it. The outer screenshots show Bolo’s controls and a real correction comparison. The centre illustration shows the bubble in clipboard mode.

**Tap once** to start speaking. **Tap again** to finish. Keep the keyboard open and tap **Paste** when Bolo says it copied your words.

## Install on your phone

1. Open the **[latest release](https://github.com/RazaOlakh/bolo-urdu/releases/latest)** on your Android phone. Scroll down to **Assets** and expand it if needed.
2. Tap the file ending in **.apk**. For version 1.29, choose **Bolo-Access-1.29.apk**. The ZIP and TAR files contain code for developers.
3. Wait for the download to finish. Open **My Files → Downloads** or your browser’s downloads and tap the APK. [Optional file check](#verify-a-download).
4. If Android asks whether this browser or file manager may install apps, review the source first. If you allow it, turn that permission back off after installation. Keep your phone’s security protections enabled. If installation is blocked by policy, stop there.
5. Tap **Install**, then **Open**. For an update, install the new APK over the existing app to preserve settings.

## Your first message

1. Open **Offline models**, download **TinyASR** and choose **Use model**.
2. Tap **Mic**. Allow microphone access while using the app. If the button still says **Mic**, tap it again.
3. Wait for the microphone to be ready and say a short sentence. Try “آج میں نے Google Maps کھولا۔”
4. Tap **Stop** and wait for the words to appear. Offline processing can take a moment.
5. Tap **Copy**. In your messaging app, press and hold the text box and choose **Paste**. Review the message and send it yourself.
6. Tap **Clear** in Bolo before starting a separate draft. Otherwise, new speech can be added to the existing text.

## Use the floating bubble

The bubble is a movable microphone shortcut. You can keep Samsung Keyboard or another keyboard.

1. Turn on **Keyboard bubble** on the Dictate screen. If asked, allow **Appear on top** (also called **Display over other apps**) for Bolo Urdu, then return to Bolo.
2. Open a note and tap where you want to type. Keep the keyboard open so the bubble stays visible.
3. Drag the waveform icon to a comfortable spot. Tap once to start speaking and again to stop. Stay in the same text box while Bolo finishes.
4. When you see **Copied · Tap Paste**, tap the clipboard suggestion on the keyboard or press and hold the text box and choose **Paste**.

**To hide it**, tap **Turn off bubble** in Bolo. Android may display an ongoing notification while the overlay is enabled.

**Direct typing** is optional on compatible Android 13+ devices. If available, **Direct typing off · Set up** opens Accessibility settings. Review this powerful permission before enabling **Bolo Urdu – Direct typing**. If Advanced Protection blocks it, leave protection on and use Paste. In supported editors you can also select an existing word, choose **Bolo · Append** from the selection menu, dictate, then tap **Append** to add text after that word.

## Choose a speech engine

| Option | Where speech is processed | When to try it |
| --- | --- | --- |
| **TinyASR · Offline** | On the phone | Smaller download for Urdu. |
| **Whisper Tiny, Base, Small, Medium, Turbo or Large V3 · Offline** | On the phone | Private notes, no internet or no account. Speed depends on the phone. |
| **Phone speech service** | Your phone’s speech provider may use its servers | Try this if offline recognition is slow. Urdu support depends on the provider. |
| **Groq · Whisper Large V3 · Online** | Audio goes to Groq after you tap Stop | Compare recognition of mixed-language sentences. Requires internet and your own API key. |

### Optional online setup

An API key is a private credential that lets Bolo use your Groq account. Your provider’s usage limits and charges may apply.

1. Sign in to the [Groq console](https://console.groq.com/keys), create a key and copy it in full, including `gsk_`.
2. In Bolo, open **Voice**, tap **Set Groq API key**, paste the key and choose **Save & select**. Check that the online engine is selected. Recordings in this mode are limited to 10 minutes.
3. Try a short sentence first. **AI correction** additionally sends the transcript to Groq for editing. The checkbox saves automatically. Leave it off if you prefer the original recognition with local spelling rules.
4. To remove the saved key, tap **Manage Groq API key → Remove**. Revoke compromised keys in the Groq console.

The key is encrypted on the phone using Android Keystore. Clear the key from keyboard clipboard history after setup. Never post keys, private messages or recordings in a public issue.

### Teach Bolo a spelling

Open **Dictionary** and search for the word Bolo wrote or the spelling you want. Tap a result to edit it. To remove an entry, tap **Delete** and confirm. For a new spelling, tap **+ Add word**. Enter the two parts separately without an equals sign.

| What Bolo heard | Preferred spelling |
| --- | --- |
| کارفور | Carrefour |
| واٹس ایپ | WhatsApp |

Tap **Save** and try the phrase again. Use specific phrases to avoid changing unrelated words. The dictionary changes written text after recognition.

## Troubleshooting

| What happened? | What to try |
| --- | --- |
| The bubble disappeared | Open the keyboard in a normal text field, check **Appear on top**, then try **Reset bubble position**. Closing the keyboard can cancel a recording. |
| The words went to the clipboard | Tap **Paste**. This is expected when direct typing is unavailable. Keyboard history may keep a separate copy. |
| The first word is missing | Wait for the ready message before you speak. Finish the last word before tapping **Stop**. |
| A word changed during correction | Within 5 minutes, tap **Compare & test → Last result** after a Groq recording. Compare Whisper, AI, local rules and the final draft. Tap **Clear** in that dialog to discard the comparison. |
| The internet is down or the key fails | Choose a previously downloaded offline model. The two Groq test buttons are optional and send sample text to Groq. |
| Android says the package cannot be installed | Check Android version, ARM support, free space and the exact installer message. Keep security protections enabled. A build signed by someone else cannot update the official app. Avoid uninstalling if you need your saved settings. |

## Verify a download

Each [release](https://github.com/RazaOlakh/bolo-urdu/releases) includes **SHA256SUMS.txt**. It lists a fingerprint for each APK. On Windows, open PowerShell in the download folder and run this command for version 1.29.

```powershell
Get-FileHash .\Bolo-Access-1.29.apk -Algorithm SHA256
```

Compare every character of the hash with the line for that file. Uppercase and lowercase are equivalent. If they differ, discard the download.

## Open source

[Contributing and building](CONTRIBUTING.md) · [Security reports](SECURITY.md) · [Release workflow](.github/workflows/release.yml)

Bolo’s own code and documentation are available under the [MIT license](LICENSE). Bolo uses [TinyASR and its optional Urdu model](https://github.com/dkaraush/tinyasr/tree/82df8aaa266baacd80f54f80459028dd24e55b31) (Apache 2.0), [Silero VAD](https://github.com/snakers4/silero-vad) (MIT), [Whisper](licenses/Whisper.txt), [sherpa-onnx](licenses/Sherpa.txt), [ONNX Runtime](licenses/ONNXRuntime.txt) and [Kotlin](licenses/Kotlin.txt) under their respective licenses. Online services have separate terms.

Source history starts with version 1.19. The [1.11–1.18 archive](https://github.com/RazaOlakh/bolo-urdu/releases/tag/archive-1.11-1.18) contains historical APKs only.
