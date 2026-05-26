# NeuroFit 🧠💪

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](#)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)](#)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](#)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=white)](#)
[![Material 3](https://img.shields.io/badge/Design-Material%203-6750A4?logo=materialdesign&logoColor=white)](#)
[![AI Powered](https://img.shields.io/badge/AI-Gemini%20Powered-blue?logo=google-gemini&logoColor=white)](#)

### Train Smarter. Track Better.

NeuroFit is a modern, AI-powered fitness application designed to provide users with personalized workout and nutrition guidance. Built with an offline-first architecture, it ensures your fitness journey never stops, even without an internet connection, while leveraging Google's Gemini AI for deep progress analysis and personalized coaching.

---

## ✨ Features

- **✅ Personalized Workout Planning**: Local engines generate customized workout splits (PPL, Upper/Lower, Full Body) based on your goal, equipment, and fitness level.
- **✅ Nutrition Tracking**: Comprehensive meal plans tailored to your caloric and macronutrient needs, supporting various diet types (Veg, Vegan, Jain, Non-Veg).
- **✅ AI Progress Analysis**: Powered by Gemini AI, receive concise, actionable insights and trend analysis based on your real-world performance.
- **✅ Offline-First Design**: core features like workout/nutrition generation and tracking work fully offline.
- **✅ Cloud Sync**: Seamlessly synchronize your progress, weight history, and achievements across devices using Firebase Firestore.
- **✅ Achievement System**: Gamified experience with unlockable badges to keep you motivated.
- **✅ Weight Tracking**: Visualized weight trends to help you stay on top of your body composition goals.
- **✅ User Authentication**: Secure login and sign-up powered by Firebase Auth.

---

## 🛠 Tech Stack

- **Language**: [Kotlin](https://kotlinlang.org/)
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose)
- **Design System**: [Material 3](https://m3.material.io/)
- **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern
- **Dependency Injection**: [Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
- **Local Persistence**: [DataStore Preferences](https://developer.android.com/topic/libraries/architecture/datastore)
- **Backend/Cloud**: [Firebase Auth](https://firebase.google.com/docs/auth), [Cloud Firestore](https://firebase.google.com/docs/firestore)
- **AI Integration**: [Google Gemini API](https://ai.google.dev/)
- **Networking**: [Ktor](https://ktor.io/) (for AI services)
- **Asynchronous Flow**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & [StateFlow](https://kotlinlang.org/docs/flow.html)

---

## 🏗 Architecture

NeuroFit follows modern Android development principles for scalability and maintainability.

```mermaid
graph TD
    UI[Jetpack Compose UI] --> VM[ViewModels]
    VM --> Repo[Repositories]
    Repo --> DS[DataStore - Local Cache]
    Repo --> FS[Firestore - Cloud Sync]
    Repo --> AI[Gemini AI Services]
    Repo --> Engines[Local Generation Engines]
```

### Key Components:
- **UI Layer**: Built entirely with Jetpack Compose for a reactive and modern user experience.
- **ViewModel Layer**: Manages UI state using `StateFlow` and handles business logic.
- **Repository Layer**: Acts as the single source of truth, orchestrating data between local storage, cloud, and AI services.
- **Local Engines**: Custom `WorkoutEngine` and `NutritionEngine` for instant, offline plan generation.

---

## 📂 Project Structure

```text
app/src/main/java/com/sujay/fitness/
├── data/           # Data models, local Managers, and Repositories
├── ui/             # UI Layer: Screens, ViewModels, Components, and Theme
│   ├── auth/       # Authentication flow
│   ├── home/       # Main dashboard
│   ├── workouts/   # Workout planning and tracking
│   ├── nutrition/  # Meal planning and macro tracking
│   ├── progress/   # Charts and AI analysis
│   └── profile/    # Account and settings
├── network/        # AI Service implementations (Gemini)
├── utils/          # Databases, local Engines, and helper classes
├── di/             # Hilt Dependency Injection modules
└── navigation/     # Compose Navigation setup
```

---

## 🚀 Installation & Setup

### 1. Clone the Repository
```bash
git clone https://github.com/Sujaykharat/NeuroFit.git
```

### 2. Add Firebase Configuration
1. Create a new project in the [Firebase Console](https://console.firebase.google.com/).
2. Add an Android app with the package name `com.sujay.fitness`.
3. Download the `google-services.json` and place it in the `app/` directory.
4. Enable **Email/Password** Authentication and **Cloud Firestore**.

### 3. Setup Gemini API Key
1. Get an API key from the [Google AI Studio](https://aistudio.google.com/).
2. In your project's `local.properties` file, add the following line:
```properties
GEMINI_API_KEY=your_api_key_here
```

### 4. Build and Run
Open the project in **Android Studio (Hedgehog or newer)** and run it on an emulator or physical device.

---

## 📈 Future Improvements

- [ ] **Food Scanner**: Integrate ML Kit for calorie tracking via image recognition.
- [ ] **WearOS Support**: Track workouts and heart rate directly from your wrist.
- [ ] **Social Features**: Share progress and achievements with friends.
- [ ] **Barcode Scanner**: Quick nutrition logging for packaged foods.

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---
Built with ❤️ by [Sujay Kharat](https://github.com/Sujaykharat)
