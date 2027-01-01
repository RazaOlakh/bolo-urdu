# Bolo 1.23 data guide

Optional model downloads contact GitHub and its file hosting service. The request identifies the model and exposes normal network information such as the IP address. No speech or Groq key is needed for this download. Model files stay in private app storage. Use **Offline models → Remove** to delete downloaded or partial files.

Choose **Voice** before recording. Use **TinyASR** or **Whisper Small** for on-device speech recognition. You can use either without a Groq account. The phone’s own speech provider may use a network.

## When data leaves the phone

- **Groq** sends recorded speech for transcription after Stop. Optional AI correction sends text to Groq as well. The Urdu and sample correction tests send test text. Your own provider account and its terms apply.
- **Compare & test → Record once** sends that recording to Groq after confirmation and Stop, including when you normally use offline dictation. It also runs TinyASR locally.
- Review [Groq’s data controls](https://console.groq.com/docs/your-data) before sending sensitive content. Do not dictate credentials or personal secrets.

## What stays on the device

- The SQLite dictionary holds spelling pairs. It does not store audio or a transcript history. The first import keeps the original preferences text locally as a fallback. Deleting a migrated entry removes it from the active dictionary. A copy may remain in the legacy preference.
- A comparison report is available in app memory for up to 5 minutes. Use **Last result → Clear** to discard it sooner. Close any open result dialog. The draft on the main screen has a separate **Clear** button.
- The Groq key is stored encrypted with Android Keystore protection. Use **Voice → Manage Groq API key → Remove** to remove it locally. Revoke a compromised key with Groq.
- The floating bubble uses overlay permission. Optional direct typing uses the active editor with consent. If unavailable, the bubble copies the draft. The keyboard or clipboard can keep a separate copy. Clear clipboard history separately if needed. Bolo does not press Send.
- Clearing Bolo app storage removes its settings, legacy preferences, dictionary and saved key from that installation. This is destructive. It cannot retract text pasted into other apps or data already sent to a provider.

## اردو میں مختصر رہنمائی

آف لائن ماڈل پہلے **Offline models** سے ڈاؤن لوڈ کریں۔ یہ فائلیں GitHub سے آتی ہیں۔ آواز فون پر رکھنے کے لیے **Voice** میں **TinyASR** یا **Whisper Small** منتخب کریں۔ آن لائن موڈ اور دونوں ماڈلز کے موازنے میں آواز Groq کو جاتی ہے۔ خودکار تصحیح کے لیے تحریر بھی بھیجی جاتی ہے۔ لغت میں صرف الفاظ اور ان کی درست شکل محفوظ ہوتی ہے۔ پرانی لغت کی نقل فون پر باقی رہ سکتی ہے۔ کلپ بورڈ الگ سے صاف کریں۔

For sensitive reports use the [security guide](SECURITY.md).
