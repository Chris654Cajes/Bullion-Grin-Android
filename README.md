# Bullion Grin

A modern, game-style personal savings tracker for Android that turns building wealth into a rewarding habit. Track deposits, earn XP, level up, complete quests, unlock achievements, and stay consistent with smart reminders and professional PDF reports -- all wrapped in a polished dark "game HUD" interface.

---

## Features

### First-Run Tutorial
- A **7-page interactive onboarding tour** shown the first time the app opens.
- Walks the user through every screen and function: the dashboard, depositing bullion, quests & leveling, vault records and filters, achievements, and settings & reports.
- Skip any time -- the tour never blocks returning users.

### Vault Dashboard (Home)
- **Vault Balance** with a live, currency-aware total that auto-fits and re-formats when you change currency.
- **Current Streak** -- keeps your saving momentum alive.
- **Wealth XP**, **Level** and **Rank** progress bar.
- **Daily Quests** panel rendered live from your records.
- Quick-action buttons: **DEPOSIT BULLION**, **VIEW VAULT RECORDS**, plus **Achievements (trophy)** and **Settings (gear)** shortcuts.

### Deposit Bullion (Add Contribution)
- Log a contribution with:
  - **Amount** -- number input with the selected currency symbol as prefix.
  - **Frequency** -- Daily, Weekly, Monthly, Quarterly, Annually.
  - **Optional note**.
- Every deposit earns **Wealth XP** and counts toward quests and streaks.

### Gamification Engine
- **XP & Levels:** every 100 XP advances a level.
- **Ranks:** from *Copper Novice* -> *Silver Saver* -> *Gold Guardian* -> *Platinum Vaultkeeper* -> *Diamond Hoarder* -> *Bullion Baron* -> *Legendary Grinmaster*.
- **Level-Up dialog** with a badge animation, shown when you rank up or unlock badges.
- **Quests:** Daily, Weekly and Monthly goals evaluated live from your records.
- **Streaks:** resets after 48h of inactivity.

### Achievements
- A **badge gallery** (3-column grid) of 12 unlockable achievements.
- Milestones include: first deposit, 3/7/30-day streaks, 10/50 deposits, $100/$500/$1,000/$5,000 saved, and level 5/10.
- Locked vs. unlocked badges are clearly visually distinguished.

### Vault Records
- Browse every deposit with amount, frequency chip, date and optional note.
- **Frequency filtering** via chips (All, Daily, Weekly, Monthly).
- **Advanced date filtering** with a custom game-styled calendar modal supporting:
  - A single specific date, **or**
  - A full start/end date range.
- Active date filter shown as a tappable badge (tap to clear).

### Settings
- **Currency selection** -- pick from every ISO-4217 currency available on the device; all amounts reformat instantly.
- **Deposit reminders** -- daily nudge to keep your streak alive (Android 13+ notification permission handled).
- **Progress reports** -- opt in to Daily, Weekly, Monthly and/or Yearly savings summaries.
- **Configurable notification time** (default 8:00 PM).
- **PDF & CSV export** -- download a printable report for any period (Daily/Weekly/Monthly/Yearly) directly to your Downloads folder.

### Reports (Two File Types, Two Design Styles)
Download professional reports of your vault activity directly to your device's Downloads folder. Works fully offline.

**File Types:**
- **PDF** -- A printable document, perfect for sharing or printing.
- **CSV (Excel)** -- A spreadsheet-compatible file that opens in Excel, Google Sheets, or any data tool.

**PDF Design Styles** (when exporting as PDF):
- **Game HUD** -- The default dark, gold/orange accented design that matches the app's game aesthetic. Features a deep black background, orange-to-gold gradient panels, and bright white/gold text.
- **Classic** -- An elegant, traditional financial-stationery style. Features a clean ivory background, navy text, subtle gold highlights, serif typefaces, and thin rule lines -- reminiscent of a premium bank statement or certificate.

### Notifications & Background Work
- Powered by **WorkManager** for exact, battery-friendly scheduling.
- Separate notification channel for reminders and one for summaries.

---

## UI & Design

- **Permanent dark theme** -- a focused "game HUD" aesthetic (no day/night switching).
- **Gold/orange accent palette** with `sans-serif-condensed` type and bold all-caps labels.
- **System-bar safe:** every screen uses `fitsSystemWindows` and custom dialogs apply system-bar insets so content never overlaps the status bar or gesture/navigation bar.
- Fully spaced layouts with consistent margins and paddings -- no element collisions on any screen size.
- Custom styled components: gold-gradient action buttons, outlined secondary buttons, game chips, rounded input fields, and modal panels.

### Screens

| Screen | Description |
|---|---|
| **IntroActivity** | 7-page onboarding tour (ViewPager2 + TabLayoutMediator) |
| **MainActivity** | Vault dashboard -- balance, streak, XP/level/rank, daily quests, quick actions |
| **AddContributionActivity** | Deposit bullion -- amount, frequency dropdown, optional note |
| **RecordsActivity** | Vault records -- frequency chips + advanced date filter |
| **AchievementsActivity** | Achievements -- 3-column grid badge gallery |
| **SettingsActivity** | Settings -- currency, reminders, progress reports, PDF export |

### Custom Dialogs

| Dialog | Description |
|---|---|
| **ReportOptionsDialog** | Period picker + design style selector + file type selector (PDF/CSV) for report download |
| **LevelUpDialog** | Level-up / badge unlock celebration with animated badge |
| **GameCalendarDialog** | Game-styled calendar for single date or date-range filtering |

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin |
| **UI** | Material Components, View Binding, ViewPager2, ConstraintLayout |
| **Architecture** | MVVM (ViewModel + LiveData) |
| **Database** | Room Persistence Library |
| **Concurrency** | Kotlin Coroutines |
| **Background** | WorkManager |
| **Reports** | Android PDF generation (android.graphics.pdf.PdfDocument) -- Game HUD & Classic styles; CSV export |
| **Build** | Gradle (AGP 8.4.0, Kotlin 1.9.22) |

---

## Project Structure

```text
app/src/main/java/com/bulliongrin/app/
├── BullionGrinApp.kt           # Application class (notification channels)
├── data/
│   ├── dao/                    # Room Data Access Objects
│   ├── database/               # Database configuration
│   ├── entity/                 # Data models (SavingsRecord, UserStats)
│   └── repository/             # Business logic & repository pattern
├── gamification/               # Levels, Ranks, Quests, Achievements
├── ui/
│   ├── activities/             # Main, Intro, AddContribution, Records, Settings, Achievements
│   ├── adapters/               # RecyclerView & ViewPager adapters
│   └── dialogs/                # Game-styled custom dialogs (Calendar, LevelUp, ReportOptions)
├── utils/                      # Currency, Insets, Notifications, PDF generators, Prefs, Reminders
├── viewmodel/                  # SavingsViewModel (UI state)
└── worker/                     # Background tasks (Reminder, SummaryReport, Savings)
```

---

## Requirements

- **Android Studio** -- recent stable (Hedgehog 2023.1.1 or newer recommended)
- **JDK 17**
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 36 (Android 16)
- **Compile SDK:** 36

---

## Build & Run

1. Open the project in Android Studio.
2. Let Gradle sync.
3. Run the `:app` module on a device or emulator.

```bash
# CLI debug build
./gradlew assembleDebug

# Install on a connected device
./gradlew installDebug
```

On first launch you will see the onboarding tour. Install the app, log a deposit, watch your XP grow, and explore the records, achievements, and settings screens.

---

## License

This project is for educational purposes and personal use.
