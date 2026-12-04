# JARVIS Android

A starter Android app with a JARVIS-style interface, speech input, spoken replies, English/Urdu text handling, basic phone commands, web search, and optional OpenAI chat.

## Build an APK in GitHub Actions
1. Create a new GitHub repository.
2. Upload the contents of this folder to the repository root.
3. Open the **Actions** tab and run **Build JARVIS APK** (or push to `main`).
4. Open the completed workflow run and download the `JARVIS-Android-APK` artifact.
5. Extract the ZIP and install `app-debug.apk` on your Android phone. Allow installation from your browser/file manager if Android asks.

## AI setup
Open JARVIS > **AI SETTINGS** and paste your own OpenAI API key. API calls are sent directly to OpenAI; API usage may incur charges. Do not share your key. For a production app, move API calls behind a secure backend rather than storing a key on-device.

## Notes
- Minimum Android version: Android 8.0 (API 26).
- Speech recognition depends on the phone's speech services and internet/language-pack support. Urdu recognition availability varies by device.
- Voice replies depend on installed Android text-to-speech language data. If Urdu voice data is unavailable, Android may fall back to English.
- Android limits background microphone access. This starter listens when you tap **TALK**; it does not secretly or continuously listen for a wake word.
- This is a starter build, not a system-level assistant replacement. It opens selected apps through Android intents; it cannot control every app or phone setting.
