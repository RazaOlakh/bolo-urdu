# Bolo Urdu project handoff

Start with the [English](../README.md) or [Urdu](../README.ur.md) user guide. For a change, read the [test plan](dictation-tests.md) and [release guide](purple-release.md). These notes preserve decisions from development through [purple 1.21](https://github.com/RazaOlakh/bolo-urdu/releases/tag/v1.21), source commit `a02ee84`. Check Git history for later changes.

## Open source maintenance

The maintainer explicitly wants Bolo public. Keep the existing MIT license for original work, bundle attribution with APKs, and review each new dependency separately. Maintain [privacy information](../PRIVACY.md), [both signing fingerprints](../SECURITY.md) and build instructions. Keep user credentials and fixtures outside the public tree. Never upload the parent workspace.

## Bolo 1.29 floating button appearance

The maintainer approved the 1.26 dark floating button with its cyan and violet rim and six waveform bars. The change is confined to the Bubble renderer. Keep the 1.28 long-press language menu and its thick outline, microphone state transitions and movement behavior. The in-app microphone and purple layout are separate. The approval preview is local and stays outside Git. The signed build and gesture regressions passed. The appearance in the keyboard overlay still needs a device check.

## Bolo 1.28 language modes and updates

The maintainer wants Urdu script, Roman Urdu, Urdu script with English spellings, and English only as private preferences. Save the choice on the phone and apply it at the next recording boundary. The original mixed mode remains the default. Main exposes it in Voice & language. The keyboard bubble uses a non-focusable popup, shows a thick ring while it is open, and gives touch, long press and drag distinct behavior. Existing overlay permission, keyboard visibility, clipboard and direct insertion rules still apply. The label reports the recording's active language while it is running.

LanguageMode provides local phonetic script conversion and selects the English or Urdu recognition route. Apply it only to newly dictated text and use the same rendered text for clipboard, insertion and optional history. No reformatting of existing text on a preference change. English routes through the chosen Phone, Groq or multilingual Whisper recognizer. When TinyASR is selected, it can use a locally downloaded multilingual Whisper pack. Without one it prompts for setup. Do not silently use a network provider. Offline Roman Urdu uses phonetic rules and general Urdu spellings. Unwritten vowels, English names and code-switching can vary by engine.

AppUpdate checks the published purple APK in the public GitHub release. The app checks version, expected asset path, response length, SHA-256, Android package, version code and installed signer. It caches the verified APK privately. UpdateFile provides a read-only URI grant for the Android installer, which asks for consent and applies device policy. No photos, speech, keys or user files leave the device in the release request. Keep the existing signer and naming convention.

Desktop language, touch and release ordering checks passed. The stable GitHub API response provides the asset length and digest. ADB found no connected test phone or emulator. The [device checklist](dictation-tests.md#language-and-updates-128) covers keyboard overlay focus, live recognition and Android installation consent.

## Bolo 1.27 purple redesign

The maintainer approved the purple handoff. Its dark and light home references establish a transcript card, waveform and circular mic, compact voice selector, keyboard bubble switch and three tabs. The other two images show branding and the overlay in another app. The extracted references stay local. No poster art or demonstration text ships in the APK.

Main owns the tab layout and Settings. DictateView uses Panel for the draft, microphone, copy and clear actions. History and Dictionary are in-page views with their existing SQLite operations. Settings contains Appearance, Keyboard bubble controls and test field, Voice & language with the model catalogue and Groq settings, and Tools with comparison and sample tests. The home selector uses the same saved engine. The full-text viewer keeps text selectable and copies the original draft. There is no playback control because the prior app provides a viewer only.

Ui provides both palettes and the persistent default-dark setting. Theme recreation retains the in-memory draft, tab and dictionary query. Home and bubble share the active Panel recording guard. The bubble retains a draft in memory if direct insertion loses its original field. Clipboard mode still uses Paste. Lexicon schema 3 adds dates to new history entries. Existing entries have an unknown date and remain readable.

Verified on desktop with the [existing test commands](dictation-tests.md#purple-redesign-127), a development build and a signed build. ADB found no test device or emulator. Rendered screenshots, font scaling, rotation, TalkBack, live dictation and direct insertion require device verification.

## Bolo 1.26 offline model choice

Users want to choose their own offline model after comparing download size and measured Urdu word error rate. Keep a single APK with optional weights. Preserve existing voice IDs and installed files. The [English](../README.md) and [Urdu](../README.ur.md) tables and [measurement notes](dictation-tests.md) describe the same 13-clip desktop sample. Avoid star ratings or inferred accuracy for mixed language speech.

OfflineCatalog adds multilingual Whisper Tiny, Base, Medium, Turbo and Large V3 from pinned Hugging Face revisions. ModelPack retains the original GitHub assets for TinyASR and Whisper Small. SHA-256 verification happens before installation. ModelDialog shows a collapsible comparison, per-model results and a memory warning for large packs. Main and Panel share the saved choice. LocalSpeech snapshots it for each recording and releases the previous Whisper recognizer on the serial decoder worker. Whisper uses up to 25 seconds of context and splits near a quiet point to reduce repeated work on large models. The separate Groq comparison still uses TinyASR.

Desktop checks covered all seven models, asset ranges on all 20 files, download recovery, word scoring, dictation logic, contrast, layout and SQLite. Device installation, actual Android inference, large-model memory use and mixed Urdu-English measurement remain open. Next, verify offline use after an in-place upgrade and test the new comparison with TalkBack.

## Bolo 1.25 interface and delivery

The maintainer resumed publishing and requested [v1.25](https://github.com/RazaOlakh/bolo-urdu/releases/tag/v1.25) via the verified GitHub release workflow. The 1.25 signed build includes both architectures and the native UI update. See [the review and device checklist](native-design.md) and [APK fingerprint](purple-release.md). The old screenshots show an earlier layout.

Keep Android Java Views and the purple identity. Use mobile-first design, design-system, accessibility-review and interface-critique guidance. The shared Ui and LayoutRules classes handle adaptive button rows, gutters, contrast and focus. Panel groups the manual microphone and draft, keeps Cancel available before Stop and restores the earlier draft. Main groups the keyboard bubble, voice and library controls. HistoryView, DictionaryView and ModelDialog show load status and recovery actions. No extra UI libraries.

Local compile, desktop layout policy checks at six widths and three densities, eight contrast pairs, SQLite, model pack and Java regressions, signing and ABI checks passed. No rendered device test, TalkBack audit or A14 installation yet. Verify those before claiming compatibility.

## 1.25 single ARM APK

A Galaxy A14 user reported a generic install failure with 1.24. No exact package manager error or OS ABI has been collected. The user explicitly wants one full app. Never split off a Lite edition. Preserve the package ID, signing certificate, dictionary, optional history and on-demand model downloads. The old build shipped only ARM64. The new build includes both ARM64 and ARMv7 NEON and compresses native libraries for extraction by Android. The installer chooses one ABI.

See [native preparation](../prepare-tiny.ps1), [packaging](../build.ps1), [ABI tests](../test/abi.py) and [device plan](dictation-tests.md). Use a complete NDK r27d including ARM compiler runtime and libunwind. Rust 1.101 warns about the explicit NEON target feature, which the pinned ARMv7 inline assembly requires. Revisit this flag on compiler upgrades. Desktop Java and SQLite tests passed. The signed 19.8 MB APK passed both ABI checks with the purple certificate. No physical Galaxy install or 32-bit speech test yet. Do not assume an architecture mismatch or change phone security settings.

## 1.24 personal storage

The maintainer wants no shared starter dictionary or personal history in releases. [Lexicon](../src/Lexicon.java) schema 2 starts empty. Legacy preferences and v1 SQLite upgrades separate exact matches via [OldDefaults](../src/OldDefaults.java) fingerprints. Old versions did not record provenance. An identical manually entered pair also moves to the local archive, so offer Restore or Delete in DictionaryView. Restore skips collisions. Remove the obsolete list preference only after successful opening. No bundled brand list in Mix or Groq. Keep real user data out of fixtures and builds.

[HistoryView](../src/HistoryView.java) manages opt-in last-50 local text and clear. Panel records only new session text via Dictation.spoken(), with consent checked before recording and saving. The five-minute comparison remains separate. These lists belong to one installation, with no cross-device sync.

Desktop Java, model pack and SQLite checks passed. All 67 distinct former pairs matched the migration fingerprints. No literal pair in the signed DEX and no database file in the APK. Pending physical upgrade and fresh-install checks in the [test plan](dictation-tests.md). Previous releases and Git history still include the old public defaults.

## 1.23 optional models

The maintainer requested smaller app downloads. [ModelDialog](../src/ModelDialog.java) manages two optional packs via [ModelPack](../src/ModelPack.java). The signed APK contains the runtimes and notices. Only data files are downloaded, each into private no-backup storage under speech-v1. Completed files are promoted from partial files after length and SHA-256 checks. A user must resume interrupted work after process death. The app preserves offline selections on upgrades and checks availability before capture. Never silently route offline audio to the cloud.

The comparison requires TinyASR and a Groq key. The 1.22 SQLite dictionary, bubble and online route are retained. The model assets are pinned to [models-v1](https://github.com/RazaOlakh/bolo-urdu/releases/tag/models-v1). Keep that release accessible for installed clients.

## 1.22 update

The maintainer requested a friendlier UI and SQLite. [DictionaryView](../src/DictionaryView.java) supports bilingual substring search, separate input fields, duplicate warnings and confirmed deletion. [Lexicon](../src/Lexicon.java) imports the effective 1.21 rules into dictionary.db on first creation, using the last value for duplicate spellings. An empty old dictionary stays empty. Through 1.23 original legacy text remained as a local fallback. Edits go to SQLite only. The bubble and the app share a cached rule snapshot. Through 1.23 this database held only spelling pairs. An older build cannot see subsequent SQLite edits.

The signed purple 1.22 build passed desktop checks. Test the upgrade and keyboard layout on a physical phone before claiming device success. The earlier product history follows.

## What the user wants

A small draggable voice bubble for everyday dictation in Pakistani Urdu across messaging and other apps. Keep Samsung Keyboard as the default. Keep Google Voice Typing available. Wispr Flow is the usability reference. The maintainer liked its mixed writing and wanted an alternative when the weekly allowance ran out. Other tools tested sometimes translated whole sentences, wrote brands phonetically or required permissions blocked by the phone. The priority is accurate mixed speech, even when internet is available. An offline choice still matters.

- Tap once to start and again to stop. Allow natural pauses. Preserve the opening and trailing words, negation, prices, names and intent. Transcribe questions without answering them. Keep Urdu in Urdu script, English names in Latin script and digits in 0–9 form. Use natural punctuation and avoid aggressive rewriting.
- Show the bubble with the keyboard and hide it when the keyboard closes. Keep the compact waveform, free dragging including near the keyboard, and optional larger size, position presets, lock, accidental tap filter and ready vibration. No enforced left or right side. Test alongside Wispr Flow. The user reported both bubbles eventually appeared together after earlier disappearing or flickering.
- Keep routine controls visible. In 1.21 the dark purple home groups Voice, Bubble settings and Compare & test into collapsible sections. Dictionary is a separate editor behind a folder button. Through 1.21 it used the original preferences entry, with one replacement per line. Save commits changes, Cancel discards them. Avoid exposing the whole list on the home screen.
- Keep beginner instructions short and bilingual. Show the real UI. The README images predate 1.21. Replace them when clean, non-personal device captures are available.

## Decisions and limits

| Question | Decision and evidence |
| --- | --- |
| Can the bubble write at the cursor? | On Samsung with purple 1.23 the user confirmed direct insertion while Advanced Protection was paused. After re-enabling protection the next dictation required Paste. Keep protection on and retain clipboard fallback. See the [device test](dictation-tests.md). |
| Should we replace the keyboard? | No. The user rejected a Bolo Voice input method after concerns about Google Voice Typing. Keep the standard keyboard. The selection-based Append action requires extra steps. The user prefers Paste when direct typing is blocked. |
| Does overlay permission grant insertion? | It only enables displaying the bubble. Keep the explicit consent flow. The Android System overlay notice and Bolo’s foreground service notification are separate. Avoid promising either will disappear. |
| Is the app an approved accessibility tool? | The audience is general Urdu and English dictation. No approval or confirmed exemption is recorded. A support inquiry was requested. Check for an actual response before relying on one. See the [accessibility review](accessibility-review.md). |
| Why two installs? | The original green signer was unavailable for this update path. Purple 1.20 started a separate package and signer so the older app and its data could remain. Purple 1.21 updates purple 1.20. Preferences and credentials are separate across packages. Use one Bolo bubble at a time. |
| Why split downloads? | The user reported slow downloads. From 1.23 model weights are optional. The installed native libraries remain inside the signed app. |

## Code map

All Java links refer to the shared source package. The purple build rewrites the manifest application ID.

| Entry point | Responsibility |
| --- | --- |
| [Main](../src/Main.java) | Programmatic settings, consent, engine selection, temporary comparisons and dictionary. Shared preferences file `words` stores `list`, `local`, `groq`, `tiny`, `polish` and bubble choices. Preserve existing installs. |
| [Panel](../src/Panel.java) and [Dictation](../src/Dictation.java) | Shared recording lifecycle, draft merging, manual Stop, stale callback checks, recognition routing and output. |
| [Bubble](../src/Bubble.java) and [TouchGuide](../src/TouchGuide.java) | Foreground overlay, keyboard visibility, gestures, target editor capture and sensitive clipboard fallback. Keyboard history may retain text. |
| [CursorService](../src/CursorService.java), [service XML](../res/xml/cursor.xml) and [Append](../src/Append.java) | Service requires Android 13+, active connection and consent. It checks the original editor and skips recognised password fields. Window content retrieval is off. Append uses Android selected-text processing separately. |
| [LocalSpeech](../src/LocalSpeech.java) | Captures mono 16 kHz PCM for the offline and Groq paths. Offline Whisper Small uses sherpa-onnx. Groq and TinyASR use buffered audio with a 10-minute cap. The phone provider is a separate path and may use a network. |
| [Tiny](../src/Tiny.java) and [native bridge](../native/tiny.c) | Rust TinyASR via JNI, Urdu language code, hi-mr-ur model and Silero VAD. The native decoder drains UTF-8 word arrays while feeding chunks and after finish. |
| [Groq](../src/Groq.java) and [Vault](../src/Vault.java) | Online Whisper Large V3 with an Urdu prompt. Audio goes to Groq after Stop. The user enters their own key in the app. Android Keystore protects the encrypted preference. |
| [Polish](../src/Polish.java), [Review](../src/Review.java), [Mix](../src/Mix.java) and [Examples](../src/Examples.java) | Optional Groq GPT-OSS 120B text correction, preservation checks, local replacements and sample tests. The AI checkbox saves immediately. |

## Next session

1. Purple 1.23 was installed and the bubble tested. Keep Advanced Protection and Auto Blocker enabled. With protection restored, the Direct typing entry was greyed out in Android settings. Do not repeat the permission setup by default.
2. Check dictionary persistence, bubble behaviour and offline output, then run [the same-recording comparison](dictation-tests.md). Check unfamiliar English names before recommending a default.
3. Investigate remaining word losses at the stage where they occur. Keep the fallback until a supported insertion path is demonstrated on a protected device. No silent send or secret collection.
4. Record the device result, version and remaining questions here. Keep personal samples local. Follow [delivery instructions](../AGENTS.md).
