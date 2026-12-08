# NEUROVERSE – Train Your Brain. Master Your English.

A native Android application (Kotlin + Jetpack Compose + Material 3) built specifically for a **GitHub-based Automatic APK Build workflow** — zero PC, zero Android Studio, and zero Termux/Python required on your phone.

## What NEUROVERSE Includes

### Part 1: Brain Arena (Independent Progress System)
- **10 Cognitive Categories**: Working Memory, Logical Thinking, Critical Thinking, Attention & Concentration, Processing Speed, Mathematical Reasoning, Visual-Spatial Intelligence, Verbal Intelligence, Creativity, and Planning & Executive Functions.
- **20 Fully Playable Procedural Games** across all 10 categories (extensible architecture for 50+ games).
- **1,000 Progressive Levels per Game** across 7 stages: Beginner (1–100), Basic (101–250), Intermediate (251–400), Advanced (401–550), Expert (551–700), Master (701–850), and Grandmaster (851–1000).
- **Independent Practice Mode**: Easy, Moderate, Hard, Expert, and **God Mode** + Timed, Accuracy, and Relaxed modes.
- **Complete 10-Point Interactive Tutorial** built into every game.

### Part 2: English Mastery (Independent Progress System)
- **8 CEFR-Aligned Levels** (Level 0 Foundation to Level 7 Fluent Communication, A1–C2 reference points).
- **Complete 180-Day Daily Course**, each day featuring:
  - **Section A**: 15 Vocabulary words (Hindi meaning, English definition, pronunciation, audio playback, examples, synonyms/antonyms + spaced revision).
  - **Section B**: Step-by-step Grammar (20 core topics explained in simple Hindi with English examples + practice check).
  - **Section C**: Daily Reading passage + vocabulary extraction + comprehension check.
  - **Section D**: Daily Writing prompt + live local Grammar, Clarity, and Vocabulary Evaluator.
  - **Section E**: Listening audio exercises (Android Text-to-Speech with Slow/Natural/Fast speeds, US/UK accents, and dictation).
  - **Section F**: Speaking practice (Android native Speech Recognition with graceful text fallback and encouraging feedback).
- **17 Playable English Learning Games** (Vocabulary Challenge, Word Matching, Missing Word, Sentence Formation, Grammar Battle, Listening Challenge, Pronunciation Practice, Spell Master, Reading Speed, Sentence Correction, Synonym & Antonym, Idiom Explorer, Story Completion, Translation Challenge, Word Association, Context Vocabulary, English Quiz Arena).
- **Interactive English Conversation Partner**: 10 real-life scenarios, 5 modes (English-Only, Hindi+English, Slow English, Natural Speed, Beginner-Friendly), and gentle post-conversation feedback.

### Part 3: NEURO AI – Persistent Personal Assistant
- Accessible via a floating button on **every screen**, including active games (with optional automatic game-timer pause).
- **3 Game Assistance Modes**: Learning Mode, Hint Mode (never reveals answers automatically), and Challenge Mode (assistance locked during live challenges).
- **Zero API Keys in APK**: Uses an optional secure server-side Node.js Gemini proxy (`backend/server.js`) and transparently labels offline fallback as **Demo Tutor Mode** when no backend URL is configured.

---

## Technology Stack
- **Language**: Kotlin `2.0.20`
- **UI**: Jetpack Compose (BOM `2024.09.02`) + Material 3
- **Build System**: Gradle `8.7` + Android Gradle Plugin `8.5.2` + JDK `17`
- **Android SDK**: `compileSdk = 34`, `targetSdk = 34`, `minSdk = 26`
- **Binary Files Required**: **ZERO** (all app icons use pure XML Adaptive Vector Drawables, and GitHub Actions provisions Gradle 8.7 directly—no `gradle-wrapper.jar` needed!).

---

## Step-by-Step Guide (From Your Android Phone)

### 1. Create a GitHub Repository
1. Open [github.com](https://github.com) in Chrome on your Android phone and sign in.
2. Tap **+** (top-right) -> **New repository**.
3. Name it `NEUROVERSE`, choose **Public** or **Private**, and tap **Create repository**.

### 2. Upload All Project Files
Because this project contains **zero binary files**, you can upload it easily from your phone:
- **Option A (Fastest — via GitHub Mobile / Web Upload)**:
  1. Extract `NEUROVERSE-Android-GitHub-Repo.zip` on your phone.
  2. In your new GitHub repo, tap **uploading an existing file**.
  3. Select all files and folders inside `NEUROVERSE/` (make sure the hidden `.github/workflows/` folder is included!).
  4. Commit directly to the `main` branch.
- **Option B (If your phone browser hides `.github` folders)**:
  1. Upload everything else first, then tap **Add file -> Create new file**.
  2. Type `.github/workflows/android-build.yml` as the filename (GitHub automatically creates nested folders when you type `/`).
  3. Paste the exact contents of `android-build.yml` and commit to `main`.

### 3. Run Automatic APK Build on GitHub Actions
1. Open the **Actions** tab in your GitHub repository.
2. You will see **NEUROVERSE Android Debug APK Build** running automatically after your push (or tap it -> **Run workflow** -> **Run workflow**).
3. Wait ~3–5 minutes for GitHub's cloud runner to:
   - Set up JDK 17, Android SDK 34, and Gradle 8.7
   - Run all 5 automated JUnit test suites (`gradle testDebugUnitTest`)
   - Compile the APK (`gradle assembleDebug`)
   - Verify the APK is non-empty and upload it.

### 4. Download & Install the APK on Your Android Phone
1. Tap the completed green workflow run in the **Actions** tab.
2. Scroll down to **Artifacts**.
3. Tap **NEUROVERSE-Android-APK** to download the zip containing `app-debug.apk`.
4. Unzip it on your phone, tap `app-debug.apk`, allow **Install unknown apps** for your file manager/browser if prompted, and install!

---

## Optional: Signed Release APK Setup
To build a signed production APK via `.github/workflows/android-release.yml`:
1. Generate a release keystore (`.jks`) once using `keytool` and convert it to Base64 (`base64 -w 0 release-keystore.jks`).
2. In your GitHub repo, go to **Settings -> Secrets and variables -> Actions -> New repository secret** and add:
   - `ANDROID_KEYSTORE_BASE64`
   - `ANDROID_KEYSTORE_PASSWORD`
   - `ANDROID_KEY_ALIAS`
   - `ANDROID_KEY_PASSWORD`
3. Push a version tag like `v1.0.0` (or trigger **NEUROVERSE Signed Release APK Build** manually in Actions).
4. **Never commit `.jks` or `.keystore` files to your repository.**

---

## Optional: Connect Cloud Gemini AI Backend
NEUROVERSE works completely offline out-of-the-box (with Neuro AI clearly labeled as **Offline Demo Tutor Mode**). To enable full cloud Gemini AI:
1. Deploy the `backend/` folder (`server.js` + `package.json`, Node.js 18+, zero `npm install` needed!) to any free HTTPS host (e.g., Render, Railway, or Fly.io).
2. Set environment variables on your server:
   - `GEMINI_API_KEY=<your_private_gemini_api_key>`
   - `APP_AUTH_TOKEN=<optional_shared_secret>`
3. Open **NEUROVERSE -> Settings -> Secure Cloud Backend**, paste your server's `https://...` URL (and optional token), and tap **Save**.

---

## Troubleshooting Common GitHub Actions Issues
- **Workflow didn't appear in Actions tab**: Verify `.github/workflows/android-build.yml` is at the exact path `.github/workflows/` (with the leading dot).
- **App won't install on Android**: Ensure your phone runs Android 8.0 (API 26) or higher and enable *Install unknown apps* for your browser/file manager.
- **Voice Speaking mic says unavailable**: Install or enable Google Speech Services on your phone, or use the built-in text fallback box.
