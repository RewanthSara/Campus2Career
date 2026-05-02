# Campus2Career Android

Native Android app for Campus2Career built with **Kotlin + Jetpack Compose**.

## Setup

1. **Open in Android Studio**: Open the `android/` folder as an Android project
2. **Firebase**: Download `google-services.json` from [Firebase Console](https://console.firebase.google.com) → Project Settings → Add Android App (package: `com.campus2career`) and place it in `app/`
3. **API Keys**: The `local.properties` file contains Supabase and Gemini keys (already configured)
4. **Google Sign-In**: Run `./gradlew signingReport` and add the SHA-1 to Firebase Console
5. **Build & Run**: `./gradlew assembleDebug` or run directly from Android Studio

## Architecture

- **MVVM** with **Hilt** dependency injection
- **Jetpack Compose** for all UI
- **Firebase Auth** + **Supabase** (PostgreSQL) backend
- **Gemini AI** for career assistant and resume analysis

## Project Structure

```
app/src/main/java/com/campus2career/
├── data/         # Models, repositories, remote clients
├── di/           # Hilt dependency injection modules
├── ui/
│   ├── theme/        # Color, Type, Shape, Theme
│   ├── components/   # Reusable UI components
│   ├── navigation/   # NavRoutes, BottomNavBar, AppNavigation, MainScaffold
│   ├── screens/      # Auth, Landing, Student, Company, Faculty, AI, Common
│   └── viewmodel/    # ViewModels for each feature
└── util/         # Constants, Extensions
```
