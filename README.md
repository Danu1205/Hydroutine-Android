# Hydroutine (Java + XML)

Minimal, smart water tracker built with Activities, Fragments, SharedPreferences (no DB), and AlarmManager notifications.

Features:
- Login → `LoginActivity` stores username in SharedPreferences
- Bottom navigation with Fragments: Dashboard, History, Settings
- AddDrinkActivity updates Dashboard via `onActivityResult`
- Water-level fill animation (`WaterLevelView`) and optional sound (`res/raw/water_fill.mp3`)
- Reminder notifications every N minutes (`ReminderScheduler` + `ReminderReceiver`)
- Blue gradient + glass-like cards

How to run:
1. Open in Android Studio (Giraffe or newer).
2. Sync Gradle.
3. Run on device or emulator.

Usage:
- Login with any username/password.
- Dashboard shows today’s intake and animated water level.
- Tap Add Drink to add milliliters.
- Settings: change reminder interval, daily target, toggle sound, logout.

Notes:
- No database, adapters, or models. All data kept in `SharedPreferences` as simple keys and a demo CSV for history.
- Auto-adjust can be extended (e.g., fetch weather) but here remains a simple configurable interval.



