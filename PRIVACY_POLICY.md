# Privacy Policy — LovGPT2

**Effective Date:** 2026  
**Application Name:** LovGPT2 (`com.aistudio.lovgpt.xkmqzp`)  
**Developer:** Love-GepT-2 Project Owner

## 1. Information We Collect & Process
LovGPT2 is designed with privacy-by-default:
- **User Prompts (Chat, 4K Image, Video Storyboard & Gemini Live):** Text or voice-transcribed prompts you enter are transmitted over encrypted HTTPS to Google Gemini AI services (either via Firebase AI Logic + Firebase App Check or via your optional user-entered Gemini API Key) solely to generate your requested responses, scripts, images, and storyboards.
- **Local Device Storage (DataStore):** Recent chat messages, selected persona, voice narration preference, and your optional Gemini API Key (if you choose to enter one in Settings) are stored **exclusively on your device** in Android Jetpack DataStore. We do not operate a separate remote server that collects your personal profile or API keys.
- **No Account Required:** LovGPT2 does not require user registration, passwords, phone numbers, or contact lists.

## 2. Permissions Used
- `INTERNET` and `ACCESS_NETWORK_STATE`: Required to communicate with Gemini AI services and detect offline state.
- `RECORD_AUDIO` (Optional, Runtime Requested): Only requested if you tap the Microphone button inside Gemini Live to speak your prompt aloud. Voice input is optional — you can always type prompts without granting microphone permission.
- **Zero Broad Storage Permissions:** Generated 4K images are saved to your device gallery using Android's scoped `MediaStore` API and shared via `FileProvider` only when you tap Download or Share.

## 3. Data Deletion
You can permanently erase all locally stored chats, preferences, and any saved Gemini API Key at any time with one tap using **"सारा सेव डेटा मिटाएं"** inside the **Settings** tab or the **Info (`i`)** dialog.

## 4. Children's Privacy
LovGPT2 is a general-audience creative AI studio and does not knowingly collect personal data from children under 13.

## 5. Contact
For privacy questions or Play Store compliance inquiries, please open an issue in the `Love-GepT-2` repository.
