# Dictation evidence and test plan

Return to the [project handoff](handoff.md). Use invented test sentences. Never ask for an API key in chat or upload personal audio to Git.

## Floating button appearance 1.29

Compare the keyboard bubble with the approved 1.26-style reference. Check the idle waveform, recording and finishing indicators at both bubble sizes. Hold the bubble to see the thick outline and language menu, then dismiss it and verify the original rim returns. Confirm tap, drag and keyboard visibility as in 1.28. This visual and gesture check requires an Android device.

## Language and updates 1.28

Run the standard Android build, Check and PackCheck suites, dictionary, contrast, word scoring and ABI checks. Check covers release version ordering, language fallbacks, spelling modes, English multipart settings and separation of taps, holds and drags. On the desktop, check the latest GitHub release JSON contains the uploaded versioned purple APK, size and SHA-256 digest.

On a test phone, enable the bubble and open a keyboard in another app. Tap to start, tap to stop, and hold to see the ring and four language choices. Move the bubble during a press and verify the menu stays closed. Open the menu and choose a mode during recording. Verify the current take keeps its language, the next take uses the new one, and closing the keyboard dismisses the menu. Check near each screen edge and in both colors with large fonts and TalkBack. Record Urdu script, Roman Urdu, mixed Urdu and English, and English with the appropriate engine. Verify clipboard and direct insertion, earlier text, history and no online fallback when an English model is missing.

To test in-app update delivery, install a release with the updater and offer a newer compatible release through the project workflow. Check up-to-date, offline error, download, retry, final digest, successful Android confirmation and blocked installation paths. Use a disposable device profile or emulator. The desktop checks do not exercise Android's installation UI.

## Purple redesign 1.27

Run `./build.ps1 -Development` and `./build.ps1 -Access` on Windows with the existing BoloKit. Run `python test/contrast.py`, `python test/dictionary.py`, `python test/wer.py` and the Java Check and PackCheck suites. The build runs Check and inspects both ARM ELF sets through test/abi.py. The release workflow repeats the JVM and Python checks and validates the certificate, package version, file size and APK contents. The history test covers preserving a legacy row with an unknown date and adding a date to a new row.

On Android, compare Dark and Light at 360 × 720 and 412 × 846 dp. Set a larger font, rotate, and check TalkBack and keyboard insets. Use an invented English paragraph, an Urdu paragraph and a mixed Urdu-English sentence. Verify exact copy, full text and clear recovery. Start, stop and cancel dictation, deny microphone permission, and repeat with an installed offline model and networking disabled. Check bubble placement and both modes. Change fields during a direct-typing test and verify the draft can be opened in Bolo. Upgrade a disposable installation to check dictionary, saved history, voice settings and weights. These device checks and screenshots are pending.

## Comparing offline models in 1.26

| Model | Download | Urdu word error rate | Word edits |
| --- | ---: | ---: | ---: |
| TinyASR | 45.1 MB | 11.3% | 32 |
| Whisper Tiny | 103.6 MB | 81.0% | 230 |
| Whisper Base | 160.6 MB | 57.0% | 162 |
| Whisper Small | 375.5 MB | 40.8% | 116 |
| Whisper Medium | 946.1 MB | 33.8% | 96 |
| Whisper Turbo | 1,036.6 MB | 69.0% | 196 |
| Whisper Large V3 | 1,775.8 MB | 34.9% | 99 |

These figures measure recognition on 13 short read Urdu recordings (284 reference words) on desktop. They measure raw model output before the personal dictionary, app-specific text filters or AI correction. They do not measure conversational Urdu, code-switching, speed, memory or Android reliability. Small samples and different decoding settings can change the ranking.

Word error rate is the total number of substituted, deleted and inserted words divided by the total number of reference words. Lower is better. Extra words can push this rate above 100%. The scorer lowercases, strips marks U+064B through U+065F and extracts Unicode word sequences. Both engines received the same 16 kHz audio rounded to signed 16-bit samples. TinyASR used its Urdu model with voice detection. Whisper used the multilingual INT8 files with sherpa-onnx 1.12.26, Urdu transcription, four CPU threads and 1.5 seconds of trailing silence. Each clip was decoded as one utterance.

Run `python test/wer.py` for normalization and edit-distance checks. To repeat the Whisper method with your own local data, install sherpa-onnx 1.12.26 and run `python test/wer.py MODEL_DIRECTORY medium MANIFEST.json`. Change medium to the desired filename prefix. The manifest is a JSON array with a pcm path relative to the manifest and a ref string per entry. Use mono 16 kHz little-endian float32 PCM up to 25 seconds long. Keep all recordings and references outside Git. Only aggregate results belong in the repository.

Compile src/ModelPack.java, src/OfflineCatalog.java and test/PackCheck.java together. Run PackCheck with the optional argument probe to request byte ranges for all 20 assets. The original live mode downloads only the five GitHub assets. Verify every new revision against its immutable upstream hashes before releasing.

On device, test the comparison at narrow widths, large fonts and with TalkBack. Test each chosen download, switching voices, a cold restart, airplane mode and deleting the selected pack. Check that offline recording prompts for missing files without switching to an online service. Try longer speech across a 25-second window, especially near pauses. Check memory on both ARM architectures and avoid assuming the largest models will fit.

## One APK for both ARM architectures in 1.25

Run `python test/abi.py Bolo-Access-1.25.apk` to validate ELF headers and presence of both JNI symbols. Check the package, certificate and Android minimum. This cannot establish that Android accepted an install or that a native library successfully loaded.

Pending on real devices, test a fresh install and an in-place purple upgrade. Record model number, Android version, supported ABIs if available and exact installer error if blocked. Keep security settings enabled. Confirm the dictionary, history and existing offline downloads remain available. Try phone dictation and each downloaded model on 32-bit and 64-bit ARM. Check a short recording first and monitor memory during longer sessions, especially on 32-bit Android. Confirm a missing model does not trigger an online fallback.

## Personal storage 1.24

On separate test profiles check a blank installation and an in-place purple upgrade. Seed the older app with a fictional custom rule, an edited default and a deleted default. Check that edits survive, deleted words stay absent and only old exact matches appear under Previous words. Test restore after adding a conflicting key and test archive deletion separately. Restart each time. Verify History starts off, then opt in, dictate twice without clearing, and confirm separate entries. Check the bubble, comparison exclusion, 50-entry limit, disabling, clearing and dictionary persistence. These phone checks are pending.

## Samsung phone report for 1.23

The user reported that direct insertion worked while Advanced Protection was temporarily paused, after Android allowed restricted settings for Bolo and the Direct typing service was enabled. With protection back on, the next dictation required a manual paste. This is a functional result on one phone. The follow-up screenshot showed the Bolo 1.23 Direct typing row greyed out under Accessibility → Installed apps. This shows the control was unavailable. The underlying switch state and editor connection were not visible. Do not assume the permission was permanently revoked. The model download and airplane-mode tests remain separate.

## Download checks for 1.23

Compile src/ModelPack.java and test/PackCheck.java with Java 17 and run app.bolo.urdumix.PackCheck. The deterministic checks cover truncated, oversized and incorrect content, resume, ignored ranges, pause and removal. Passing the optional argument live downloads all five assets (about 421 MB) to a temporary directory, verifies each against the pinned digest and clears them. Both desktop runs passed. An incomplete local JDK lacked extnet, so the live test used the complete JDK.

On ARM64 Android, test clean install and updating a purple installation with a selected offline engine. Verify no automatic download, no unexpected online fallback, missing-model prompts, pause, restart, low storage, removal and redownload. Confirm TinyASR and Whisper Small produce text in airplane mode after download. Test the bubble and comparison separately. Desktop downloads do not prove Android inference.

## Dictionary checks for 1.22

The Java checks cover trimmed keys, duplicate precedence, empty values, embedded equals signs, malformed lines, blank dictionaries and round trips. Run `python test/dictionary.py` for desktop SQLite rollback, uniqueness, update, delete and reopen checks using the app schema. Both passed locally. These do not exercise Android lifecycle or UI.

On a test device, add a fictional custom rule in 1.21 and update in place. Check migration, Urdu and English search, Add, duplicate prevention, rename, Cancel, Delete confirmation and persistence after restart. Delete the last entry in a disposable profile and ensure it stays empty on restart. Test normal dictation in both the home panel and bubble after an edit. Check that the keyboard leaves Save visible.

## Evidence through 1.21

| Test | Observed result | Limits |
| --- | --- | --- |
| Desktop TinyASR vs saved Groq output | 13 Urdu read-speech clips, 284 reference words. TinyASR had 32 word edits (11.3%). Groq had 55 (19.4%). TinyASR had fewer edits on 8 clips, tied on 4 and more on 1. | Small Urdu sample. Groq responses were previously saved. The exact earlier request settings were not independently verified. This does not establish mixed-script performance, phone latency or battery use. |
| Automated checks | [Check.java](../test/Check.java) passed during the 1.21 build. The release workflow also passed. | Covers gestures, manual stop, trailing words, mixed script, corrections and Groq request construction. No real microphone, permissions or UI exercised by these checks. |
| In-app correction examples | A prior phone run showed 15/16 matches and 16/16 safety checks, with sample 2 flagged. An earlier run used only 12 examples. | Different sets and uncertain checkbox state. These tests use text and cannot measure speech recognition. |
| Protected Samsung phone | Purple 1.20 produced a draft through the bubble. The user tapped Paste. | No direct typing success demonstrated under Advanced Protection. Test 1.21 separately. |

The desktop comparison paired the base test clip and 12 FLEURS clips by ID with archived references and Groq text. Audio was 16 kHz mono float32. A repeat quantized samples to signed 16-bit scale with the same aggregate result. TinyASR ran locally in Urdu with default beam and 4 threads. Lowercase the text, strip U+064B through U+065F and tokenize Unicode word runs. Sum word-level Levenshtein edits across clips and divide by the total reference word count. This counts spelling and script differences. The local fixtures and archived results are outside this repository. A fresh clone cannot reproduce those numbers without matching inputs.

## Compare one utterance on the phone

1. Open **Voice**. Set a Groq key privately in the app if needed. Saving selects Groq, so reselect the preferred engine before testing. Verify the microphone permission.
2. Open **Compare & test → Record once** and review the prompt. After confirmation and Stop, this test sends the same recording to Groq even if the everyday engine is offline. Stay in the app until both results appear.
3. Speak one sentence, including natural pauses. Tap **Stop**. Check **Last result** within 5 minutes. Comparison uses raw transcripts before AI correction and local spelling rules. The 1.24 Groq prompt omits brand examples. Test unfamiliar names too. TinyASR uses one language, Urdu.
4. Score missing and added words, exact English spelling, script, digits, prices, negation and first and last words separately. Count a failed request as an error condition, not a valid transcript. Repeat in quiet and with background noise. Report the sample count and both results.
5. Test normal bubble dictation separately with the saved dictionary and optional Groq AI correction. For Groq, inspect the raw Whisper text, AI proposal and acceptance state, local rules and final draft. Clear temporary results after review.

## Suggested utterances

These are future test prompts, separate from the desktop benchmark.

1. آج میں نے Carrefour اور Amazon پر Samsung Galaxy A18 5G کی قیمت 206 یورو دیکھی۔
2. میں نے Decathlon سے Nike کے جوتے اور Adidas کی جرابیں خریدیں۔
3. کیا اس ایپ میں Save کا بٹن ہے؟
4. اب مجھے یاد نہیں، رہنے دو۔
5. پہلے Google Maps کھولو، پھر delivery شروع کرو۔
6. میں نے MediaMarkt میں Google Pixel 8a اور Motorola Moto G56 دیکھے۔
7. آج 2.50 یورو کی بوتل نہیں خریدنی۔
8. مجھے WhatsApp پر جواب مت بھیجنا۔
9. میرا انٹرنیٹ چل رہا ہے، مگر Bluetooth بند ہے۔
10. یہ وقت لکھ لو، اوقات اور اوکے۔

Past reports included loss of the opening word اب, confusion between یاد and جات, and Save becoming “shut” after AI processing. Compare the stages before adding a replacement. A blanket substitution could corrupt a genuine command. Test a pause longer than 2 seconds and confirm the last two words survive manual Stop.

## Phone regression checklist

- Update purple 1.20 without deleting either installation. Check active engine, API key availability, custom words and bubble position. Test Save and Cancel in the dictionary and reopen the app.
- In airplane mode test TinyASR and Whisper Small separately. Restore connectivity for the explicit comparison. Verify that comparison leaves the selected engine unchanged.
- Verify bubble appearance and dismissal with Samsung Keyboard, free drag to the right edge, simultaneous Wispr visibility, rotation, lock, reset, tap filtering and vibration. Cancel during processing and check for stale output.
- Test denied microphone access, blank speech, network failure and foreground interruption. Use the [consent and editor checks](accessibility-review.md) on test data. Record what passed, failed or was skipped.
