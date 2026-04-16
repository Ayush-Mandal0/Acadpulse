# AcadPulse — Smart Academic Load Tracker

An Android app that helps students manage their academic workload by calculating an **Academic Load Index (ALI)**, forecasting stress, and suggesting study strategies.

## Features

- 🔐 **Firebase Auth** — Email/password login & signup
- 📊 **Dashboard** — Real-time Academic Load Index with color-coded progress
- ➕ **Add Tasks** — Subject, type (Assignment/Exam/Lab), deadline, effort level
- 📈 **Stress Forecast** — Weekly day-by-day load visualization
- 📋 **Weekly Summary** — Average load, high-load days, burnout risk
- 📤 **Share with Mentor** — Export weekly report via any share intent

## Setup Instructions

### 1. Open in Android Studio
1. Open **Android Studio** (Arctic Fox or later recommended)
2. Go to **File → Open** and select the `AcadPulse` folder
3. Wait for Gradle sync to complete

### 2. Add Firebase Configuration
This app uses **Firebase Authentication** and **Cloud Firestore**.

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project (or use an existing one)
3. Add an Android app with package name: `com.acadpulse`
4. Download the `google-services.json` file
5. Place it in:  `AcadPulse/app/google-services.json`
6. In Firebase Console, enable:
   - **Authentication → Email/Password** sign-in method
   - **Cloud Firestore** database (start in test mode)

### 3. Build & Run
1. Connect an Android device or start an emulator (API 24+)
2. Click **Run ▶** in Android Studio
3. Sign up with an email and password
4. Start adding academic tasks!

## Project Structure

```
AcadPulse/
├── app/
│   ├── build.gradle                          # Dependencies & build config
│   └── src/main/
│       ├── AndroidManifest.xml               # Activity declarations
│       ├── java/com/acadpulse/
│       │   ├── model/TaskModel.kt            # Data models & enums
│       │   ├── repository/TaskRepository.kt  # Firestore CRUD
│       │   ├── utils/ALICalculator.kt        # ALI formula & burnout risk
│       │   ├── viewmodel/
│       │   │   ├── DashboardViewModel.kt     # Dashboard state
│       │   │   └── TaskViewModel.kt          # Add task form state
│       │   └── ui/
│       │       ├── LoginActivity.kt
│       │       ├── DashboardActivity.kt
│       │       ├── AddTaskActivity.kt
│       │       ├── StressForecastActivity.kt
│       │       ├── WeeklySummaryActivity.kt
│       │       └── adapter/Adapters.kt       # RecyclerView adapters
│       └── res/
│           ├── layout/                       # XML layouts
│           ├── values/                       # Colors, strings, themes
│           ├── drawable/                     # Icons & backgrounds
│           └── menu/                         # Dashboard overflow menu
├── build.gradle                              # Project-level plugins
├── settings.gradle
└── gradle.properties
```

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Kotlin |
| UI | Material Design 3, ViewBinding |
| Architecture | MVVM (ViewModel + StateFlow) |
| Backend | Firebase Auth + Firestore |
| Async | Kotlin Coroutines + Flow |
| Min SDK | 24 (Android 7.0) |
