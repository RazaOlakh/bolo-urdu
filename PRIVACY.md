# Bolo 1.28 data guide

Optional model downloads contact GitHub (TinyASR and Whisper Small) or Hugging Face (other Whisper models) and their file hosting services. The request identifies the model and exposes normal network information such as the IP address. No speech or Groq key is needed for this download. Model files stay in private app storage. Use **Offline models → Remove** to delete downloaded or partial files.

When you open Settings, the purple APK may contact GitHub to check the latest release. Downloading an update contacts GitHub and its file hosting service. These requests carry normal network information and contain no dictation, dictionary, language preference or account credentials. Android confirms and controls the installation.

Choose **Voice** before recording. Use **TinyASR** or any **Whisper** option marked **Offline** for on-device speech recognition. You can use any of them without a Groq account. The phone’s own speech provider may use a network.

## When data leaves the phone

- **Groq** sends recorded speech for transcription after Stop. Optional AI correction sends text to Groq as well. The Urdu and sample correction tests send test text. Your own provider account and its terms apply.
- **Compare & test → Record once** sends that recording to Groq after confirmation and Stop, including when you normally use offline dictation. It also runs TinyASR locally.
- Review [Groq’s data controls](https://console.groq.com/docs/your-data) before sending sensitive content. Do not dictate credentials or personal secrets.

## What stays on the device

- Bolo keeps the dictionary and optional text history in app-private SQLite storage. No list is synced or sent to GitHub or Groq. A new installation starts empty. On upgrade, exact matches to old public defaults move to a local archive under **Dictionary → Previous words**. Restore missing entries or delete the archive. The legacy list preference is removed after import.
- **History → Save on this phone** is off by default. When enabled it keeps up to 50 completed dictations with dates for new entries, including bubble drafts that need pasting. It excludes earlier editor text, recordings and comparison tests. Turning it off stops saving. Use **History → Clear → Delete** to remove all entries. People with access to the same unlocked app can see these lists.
- A comparison report is available in app memory for up to 5 minutes. Use **Last result → Clear** to discard it sooner. Close any open result dialog. The draft on the main screen has a separate **Clear** button.
- The Groq key is stored encrypted with Android Keystore protection. Use **Voice → Manage Groq API key → Remove** to remove it locally. Revoke a compromised key with Groq.
- The floating bubble uses overlay permission. Optional direct typing uses the active editor with consent. If unavailable, the bubble copies the draft. The keyboard or clipboard can keep a separate copy. Clear clipboard history separately if needed. Bolo does not press Send.
- Clearing Bolo app storage removes its settings, legacy preferences, dictionary, archive, history and saved key from that installation. This is destructive. It cannot retract text pasted into other apps or data already sent to a provider.

## اردو میں مختصر رہنمائی

آف لائن ماڈل پہلے **Offline models** سے ڈاؤن لوڈ کریں۔ یہ فائلیں GitHub یا Hugging Face سے آتی ہیں۔ آواز فون پر رکھنے کے لیے **Voice** میں کسی بھی ماڈل کے ساتھ **Offline** دیکھ کر اسے منتخب کریں۔ آن لائن موڈ اور دونوں ماڈلز کے موازنے میں آواز Groq کو جاتی ہے۔ خودکار تصحیح کے لیے تحریر بھی بھیجی جاتی ہے۔ لغت میں صرف الفاظ اور ان کی درست شکل محفوظ ہوتی ہے۔ پرانی فہرست کے الفاظ اسی فون پر الگ رکھے جاتے ہیں۔ ہسٹری شروع میں بند ہے۔ اسے آن کرنے سے آخری 50 تحریریں اسی فون پر محفوظ ہوں گی۔ کلپ بورڈ الگ سے صاف کریں۔

For sensitive reports use the [security guide](SECURITY.md).
