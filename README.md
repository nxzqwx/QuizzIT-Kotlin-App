# QuizIT 🧩📱

**QuizIT** is a native Android application built with **Jetpack Compose** that gamifies the process of learning Computer Science fundamentals. The app challenges users through a series of quizzes across different domains (Programming, DevOps, Networking, etc.), rewarding progress with "Wisdom Quotes" and custom-generated QR codes.

## 🚀 Features

- **Gamified Learning Path:** 4 distinct chapters covering the full software development lifecycle.
- **Unlockable Progression:** Complete all 6 parts of a chapter to unlock "Key Letters" that form a final chapter password.
- **AI-Powered Scanning:** Integrated **Google ML Kit** for high-speed QR code scanning via live camera or gallery.
- **Local Persistence:** Robust offline architecture using **Room Database** to track progress, collected keys, and leaderboards.
- **Dynamic QR Generation:** On-the-fly generation of QR codes using the **ZXing** library to share unlocked wisdom rewards.
- **Reactive UI:** Modern Material 3 interface that reacts instantly to database changes using **Kotlin Flow**.

## 🛠 Technical Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose (Material 3)
- **Architecture:** MVVM (Model-View-ViewModel)
- **Database:** Room (SQLite) with custom TypeConverters for complex data types.
- **Asynchronous Work:** Kotlin Coroutines & Flow for non-blocking database and hardware operations.
- **Hardware Integration:** - **CameraX:** For seamless camera lifecycle management.
  - **Google ML Kit:** For barcode and QR detection.
- **Navigation:** Navigation Compose with type-safe argument passing.
- **Dependency Management:** Gradle Kotlin DSL (KTS) with Version Catalogs (`libs.versions.toml`).

## 🏗 Architecture & Patterns

- **Clean Architecture Principles:** Separation of concerns between the data layer (Room), business logic (ViewModels), and UI (Compose).
- **Reactive Data Streams:** Utilizes `StateFlow` and `combine` operators to merge multiple database sources into a single UI state.
- **Permission Management:** Implements **Accompanist Permissions** to handle Android's sensitive hardware requests (Camera) gracefully.
- **Database Callbacks:** Implements `RoomDatabase.Callback` for automated database population and initialization on first launch.

## 📖 How it Works

1. **The Challenge:** Select a Chapter (e.g., Programming Fundamentals).
2. **The Quiz:** Complete a Part by answering all questions correctly.
3. **Unlock the Key:** Each successful Part provides a "Key Letter".
4. **Final Reward:** Once all 6 parts are finished, the app reveals a "Final Key" and generates a unique QR code containing a motivational quote.
5. **Leaderboard:** Track your achievements and timestamps locally.

## 🔧 Setup & Installation

- **IDE:** Android Studio Ladybug (or newer)
- **SDK:** Target SDK 35 (Android 15), Min SDK 24.
- **Build:** Open the project and let Gradle sync. The project uses Version Catalogs for centralized dependency management.

---
*Developed by **Antonio Gredičak Iviček** – Focusing on modern Android development, reactive UI, and hardware-software integration.*