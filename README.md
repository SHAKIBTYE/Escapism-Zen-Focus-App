# Escapism - 24-Hour Zen Focus Clock & Solitude Shield ⏳🌿

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0%2B-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

**Escapism** is a production-grade, offline-first Android productivity and digital detox application built with **Modern Kotlin & Jetpack Compose (Material 3)**. It is designed to help you reclaim your time, protect your focus, and achieve deep work through uncompromising device boundaries, 24-hour visual time planning, and motivational reinforcement.

---

## 📦 Instant Download (Ready-to-Install APK)
An official, pre-compiled Android APK is included directly in this repository for immediate installation:
- **Direct Download (APK)**: [Download Escapism-Zen-Focus-App.apk (v1.0.0)](https://github.com/SHAKIBTYE/Escapism-Zen-Focus-App/releases/download/v1.0.0/Escapism-Zen-Focus-App.apk)
- **All Releases**: [GitHub Releases Page](https://github.com/SHAKIBTYE/Escapism-Zen-Focus-App/releases)
- **Compatibility**: Android 8.0 (API 26) and above, fully optimized for edge-to-edge Android 14+ displays.

---

## 📦 Packages & Dependencies Used
- **Jetpack Compose** (Material 3, UI, Tooling, Extended Icons)
- **AndroidX Navigation Compose** (Type-safe routing)
- **AndroidX Room** (Local Database Persistence)
- **AndroidX DataStore** (Preferences & Settings Management)
- **AndroidX WorkManager** (Background jobs & Notification Scheduling)
- **Kotlinx Coroutines** (Asynchronous flow & logic)
- **Retrofit & OkHttp** (Networking & API connections)
- **Moshi** (JSON Serialization)
- **Firebase AI & App Check** (Cloud services)

## 🔄 Recent Updates & Changelog
### v1.0.1
- **Do Not Disturb (DND) Integration**: Added permission requests and automated Do Not Disturb logic during active focus sessions to silence incoming calls and notifications.
- **Add Extra Time Feature**: Implemented functionality to seamlessly add extra time (+15m, +30m, +60m) upon completing a task directly from the completion screen.
- **Emergency Mode Timer Fixes**: Addressed issues with emergency timer overlaps and precise durations.
- **Onboarding Flow Fix**: Resolved a stale state bug on the splash screen that was causing the onboarding flow to repeat on app restart.
- **UI & Layout Enhancements**: Improved the home screen layout for better text truncation, visual alignment, and restored the missing Settings button.
- **Settings Enhancements**: Included status indicator and toggle option for the Do Not Disturb permission within the Settings screen.

---

## ✨ Key Features

### 1. 🕒 24-Hour Live Clock & Calendar Planner
- **Live 24-Hour Time Display**: Real-time `HH:mm:ss` 24-hour clock header with full day/date calendar indicator.
- **Hour-by-Hour Timeline Bar**: Interactive 24-hour visual planner bar (`00:00` to `23:00`).
- **Smart Task Filtering**: Tap any hour slot to instantly filter scheduled focus tasks for that exact time block, or select **"All Day"** to view your complete agenda.

### 2. 🛡️ Uncompromising Focus Lock & Distraction Shield
- **Accessibility Service Blockade**: Prevents opening distracting social media, messaging, and entertainment applications while a focus session is active.
- **Device Policy Admin Shield**: Can lock your physical device screen during scheduled task timings so you remain 100% focused on your real-world task.
- **Zero Notifications Policy**: Automatically suppresses incoming call banners and notification alerts during active focus blocks.

### 3. 🚨 2-Minute Emergency Window & PIN Override
- **2-Minute Emergency App Access**: Need urgent access to a blocked app? Request an emergency window that grants exactly **2 minutes** of access before automatically re-locking.
- **Emergency PIN Override**: Safe exit mechanism via your custom 4-digit security PIN if an unexpected life emergency occurs.

### 4. ⏰ 5-Minute Early Reminder Alarms & Task Ringtones
- **Pre-Task Warning Alert**: Automatically rings **5 minutes before** any scheduled task begins, giving you time to prepare your workspace.
- **Exact-Time Alarm & Lock**: Rings at the exact start time of your task and initiates the focus lock.
- **Customizable Ringtones**: Choose between serene acoustic bells, zen bowls, gentle wind chimes, or energizing focus tones.

### 5. 💬 Sequential Motivating Solitude Quotes (Every 5 Minutes)
- **12 Quotes per 60-Minute Session**: During an active focus session, a new motivational quote automatically cycles every **5 minutes** (12 quotes total per hour).
- **Time & Solitude Themes**: Curated wisdom emphasizing the value of your non-renewable time and reminding you that *it is 100% okay to go silent on people for a better future*.

---

## 🎨 Design System: Dark Zen Aesthetic
Escapism features a bespoke **Dark Zen Theme** designed to minimize eye strain and promote calm concentration:
- **Charcoal & Slate Canvases**: Deep `#0F1115` background paired with subtle surface layers.
- **Warm Amber Accents**: Restrained `#E5A93C` highlights for active timers and primary actions.
- **Serene Green Success Indicators**: Crisp visual feedback for completed tasks and active focus states.

---

## 🛠️ Architecture & Tech Stack
- **Language**: Kotlin (100%)
- **UI Framework**: Jetpack Compose (Material 3 Design System)
- **Asynchrony**: Kotlin Coroutines & `StateFlow`
- **Background Processing**: Android Foreground Services (`FocusService`, `AppBlockerService`)
- **System Integration**: 
  - `AccessibilityService` for application monitoring & shielding
  - `DevicePolicyManager` (`EscapismDeviceAdminReceiver`) for screen locking
  - `AlarmManager` (Exact alarms & 5-minute pre-alarms)
- **Data Persistence**: Lightweight local `SharedPreferences` & reactive state flows (Offline-first, no external servers required).

---

## 🚀 Building from Source
1. **Clone the Repository**:
   ```bash
   git clone https://github.com/SHAKIBTYE/Escapism-Zen-Focus-App.git
   cd Escapism-Zen-Focus-App
   ```
2. **Build APK with Gradle**:
   ```bash
   ./gradlew assembleDebug
   ```
3. **Install on Android Device**:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

---

## 🔐 Required Permissions Explained
To deliver its powerful focus features, Escapism requests:
- **Accessibility Service (`AppBlockerService`)**: Used exclusively locally on your device to detect when a blacklisted application is opened during an active focus session and display the focus overlay.
- **Device Admin (`EscapismDeviceAdminReceiver`)**: Used exclusively to turn off/lock the physical screen when a focus timer starts.
- **Exact Alarms (`SCHEDULE_EXACT_ALARM`)**: Required to trigger precise 5-minute reminder alerts and start-time alarms.

> **Privacy Guarantee**: All data, tasks, and settings remain strictly on your device. Zero telemetry, zero analytics, and zero external network calls.

---

## 📄 License
This project is open-source under the [MIT License](LICENSE).
