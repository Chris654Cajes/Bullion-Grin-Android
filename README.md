# Bullion Grin 🪙

A modern personal savings tracker Android app with gamification elements designed to help you build lasting wealth through consistent habits.

## 🚀 Features

- **🆕 New User Tutorial** — Interactive introduction flow to get you started with wealth building.
- **✅ Smart Tracking** — Log savings with amount, frequency (Daily, Weekly, Monthly, Quarterly, Annually), and optional notes.
- **📊 Detailed Records & Filtering** — Browse all your contributions with built-in frequency filtering and advanced date range selection.
- **🌍 Global Support** — Multi-currency support using system locales and persistent preferences.
- **🌙 Permanent Dark Theme** — Sleek "Game HUD" design for a focused, premium experience.
- **🔔 Daily Reminders & Summaries** — Automated notifications via WorkManager for both daily nudges and periodic progress reports.
- **📈 PDF Report Export** — Generate and share professional PDF reports of your vault activity for any selected period.
- **🎮 Gamification Engine**
  - **Streaks:** Maintain your saving momentum (resets after 48h of inactivity).
  - **XP System:** Earn XP for every save and level up your rank.
  - **Quests:** Complete Daily, Weekly, and Monthly quests to boost your progress.
  - **Achievements:** Unlock badges for reaching major milestones like `Diamond Hoarder` and `Legendary Grinmaster`.

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin 1.9.22 |
| **UI Framework** | Material Components, View Binding, ViewPager2 |
| **Architecture** | MVVM (ViewModel + LiveData) |
| **Database** | Room Persistence Library |
| **Concurrency** | Kotlin Coroutines |
| **Background** | WorkManager |
| **Reports** | PDF Document generation |
| **Build System** | Gradle 8.6 |

## 📁 Project Structure

```text
app/src/main/java/com/bulliongrin/app/
├── data/
│   ├── dao/           # Room Data Access Objects
│   ├── database/      # Database configuration & migrations
│   ├── entity/        # Data models (SavingsRecord, UserStats)
│   └── repository/    # Business logic & repository pattern
├── gamification/      # Leveling logic, Quests, and Achievements
├── ui/
│   ├── activities/    # Activity controllers (Main, Records, Intro, etc.)
│   ├── adapters/      # RecyclerView and ViewPager adapters
│   └── dialogs/       # Custom game-styled dialogs (LevelUp, ReportOptions)
├── utils/             # Helper classes (Currency, Notifications, Reminders)
├── viewmodel/         # UI state management
└── worker/            # Background tasks for reminders and reports
```

## ⚙️ Requirements

- **Android Studio** Hedgehog (2023.1.1) or newer.
- **JDK 17**
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 34 (Android 14)

## 🏗 Build Instructions

1. Clone the repository.
2. Open the project in Android Studio.
3. Sync Gradle and run the `:app` module.

```bash
# Build via CLI
./gradlew assembleDebug
```

## 📜 License

This project is for educational purposes and personal use.

---
*Developed with ❤️ for better financial habits.*
