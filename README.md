# AI Quiz App

Android quiz app that generates multiple-choice quizzes, tracks results, and lets users review answers with explanations.

## Features
- Firebase authentication (sign up, login, forgot password, logout)
- AI quiz generation with topic, difficulty, mode, and question count
- Resource-based generation using pasted notes or uploaded PDF content
- Practice and Test quiz modes
- Quiz result screen with score summary
- Full review screen showing:
  - all questions
  - selected answer
  - correct answer
  - explanation
- Dashboard with recent quizzes and quick stats
- Stats page with quiz history

## Tech Stack
- Java (Android)
- AndroidX + Material Components
- Room (local database)
- LiveData + ViewModel
- OkHttp (network calls)
- PDFBox Android (PDF text extraction)
- Firebase Auth + Firestore

## Requirements
- Android Studio (latest stable recommended)
- JDK 11+
- Android SDK with:
  - `compileSdk 36`
  - `minSdk 24`
  - `targetSdk 36`

## Project Structure
- `app/src/main/java/com/example/aiquizapp/` - activities, adapters, API, data, utils, viewmodel
- `app/src/main/res/` - layouts, drawables, values
- `app/google-services.json` - Firebase config

## Build and Run

### Windows (PowerShell)
```powershell
.\gradlew.bat :app:assembleDebug
```

### macOS/Linux
```bash
./gradlew :app:assembleDebug
```

Install and run from Android Studio on an emulator or device.

## Main Flow
1. Login/Signup
2. Dashboard
3. Create New Quiz
4. Add notes (paste or PDF upload)
5. Generate quiz and answer questions
6. View result and review answers
7. Open any recent quiz from dashboard to review all questions again

## Notes
- Quiz generation requires internet connection.
- Current code uses a hardcoded Gemini API key in `PreferenceManager`.
  For production, move this to a secure backend or encrypted secret handling.

