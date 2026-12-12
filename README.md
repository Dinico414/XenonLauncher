<p align="center">
  <img src="banner.png" width="1000" alt="Xenon Launcher Banner">
</p>

# Xenon Launcher 🚀
  <img src="https://img.shields.io/github/v/release/Dinico414/XenonLauncher?style=for-the-badge&color=orange&logo=github" alt="Latest Version">   <img src="https://img.shields.io/github/downloads/Dinico414/XenonLauncher/total?style=for-the-badge&color=blue&logo=github" alt="Total Downloads">

[![Android](https://img.shields.io/badge/Platform-Android%2013%2B-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg)](https://developer.android.com)


**Xenon Launcher** is a high-performance, minimalist home screen replacement built from the ground up with Jetpack Compose. It bridges the gap between deep customization and clean aesthetics, offering a fluid experience that adapts to your phone, tablet, foldable, or desktop-style hardware keyboard setup in real time.

---

## 📸 Screenshots
|                                                  App Drawer                                                   | Media Player |             At a Glance / Notifications             |
|:-------------------------------------------------------------------------------------------------------------:| :---: |:---------------------------------------------------:|
| <img src="Screenshot/app_drawer_grid.png" width="160"> <img src="Screenshot/app_drawer_list.png" width="160"> | <img src="Screenshot/media_player.png" width="200"> | <img src="Screenshot/notification.png" width="200"> |
|                                             **Global Icon Pack**                                              | **Docks** | **Settings** |
|                            <img src="Screenshot/global_iconpack.png" width="200">                             | <img src="Screenshot/dock_status.png" width="250"><br><img src="Screenshot/dock_pinned_apps.png" width="250"><br><img src="Screenshot/dock_media.png" width="250"> | <img src="Screenshot/settings.png" width="200"> |
|                                                  **Widgets**                                                  | **Edit Dialog** | **Icon Selection** |
|                                <img src="Screenshot/widgets.png" width="200">                                 | <img src="Screenshot/edit_dialog.png" width="200"> | <img src="Screenshot/icon_seelctor.png" width="200"> |

---

## 🚀 Key Features

### 1. Visual Icon Management, Grid Sizing & Split-Screen
Stop guessing resource names. Xenon features a **native visual grid browser** for icon packs, flexible grid controls, and built-in multitasking.
*   **Live Preview:** See every icon in a pack before you apply it.
*   **App Drawer Scaling:** Customize grid column counts (including portrait-only overrides) and scale app icons, focus rings, and notification badges from `75%` to `125%`.
*   **Split-Screen Multitasking:** Launch apps directly into split-screen mode from the app drawer with a dedicated app picker for the second slot.
*   **Manual Overrides:** Long-press any app to swap its icon, adjust zoom levels, or add custom borders.

### 2. Customization Hub & Variable Fonts
Xenon gives you layered aesthetic control through a dedicated **Customization** suite to dial in your exact look.
*   **Typography Tweaks:** Full support for **Variable Fonts** (Roboto Flex & Google Sans Flex). Adjust weight, width, and slant with precision sliders.
*   **Global Packs & Adaptive Shapes:** Apply an entire icon pack to every app in one tap and pick Material adaptive shapes including `Squircle`, `Circle`, and `Teardrop`.
*   **Flexible Dock:** Scale the dock and action button (`75%`–`125%`), cap the maximum dock width, or automatically hide the dock in the app drawer until you drag and drop.

### 3. Glassmorphism, Immersive Media & Real-Time Visualizer
A dedicated media space that transforms into a responsive, full-screen playback controller.
*   **Haze Glass Effects:** High-performance frosted glass blur across the UI, powered by the Haze library.
*   **Real-Time Music Visualizer:** Customizable audio spectrum and waveform effects featuring multiple styles (`Glow`, `Bars`, `Mirrored Bars`, `Spectrum`, `Oscilloscope`), reactivity modes (`Spectrum`, `Amplitude`, `Bass`, `Beat`, `Melody`), geometric layers (`Floating`, `Grid`, `Diamonds`), and blurred color waves.
*   **Dynamic Color & Blur:** Adapts to your track's album artwork or Material You palette using real-time blurring and color extraction (`material-kolor`).

### 4. Intelligent "At a Glance" & Notifications
Stay organized with a sophisticated dashboard that monitors your schedule, notifications, and weather.
*   **Scalable Clock & Pinned Events:** Customize the At a Glance clock font (`Primary` / `Secondary`) and scale it up to `300%`, or pin the event list so your upcoming schedule stays expanded directly on the notification page.
*   **Live Chronometrics & Weather:** Real-time monitoring of active timers, stopwatches, upcoming alarms, and current/daily weather conditions.
*   **Proactive Sync Fixer & Smart Ranking:** Automatically detects if Google Calendar is syncing, pairs with one tap, and prioritizes current, upcoming, and all-day events across multiple accounts.

### 5. Fluid Navigation, Unified Search & Hardware Input
Built to feel effortless whether you navigate by touch or physical peripherals.
*   **Infinite Scrolling:** Optional seamless page wrapping from the last home screen page back to the first.
*   **Unified Search:** Search Apps, Contacts, Web, and local Files with expanded file-type icon previews and search history management.
*   **Hardware Keyboard & HID Support:** Navigate the app drawer (grid or list) with arrow keys or a D-Pad, press `Enter` to search or open the selected app, and automatically adapt keyboard behavior when a physical keyboard is connected.

### 6. Cloud Continuity & Identity
Never lose your setup again. Xenon includes an optional, secure **Backup & Restore** system.
*   **Credential Manager:** Seamlessly sign in and sync settings using the latest Android Identity and Google ID APIs.
*   **Instant Migration:** Restore your home screen layout, icon overrides, and hidden apps in seconds on a new device.

---

## 🛠 Feature Library
<details>
<summary><b>Click to expand full feature list</b></summary>

| Category | Features |
| :--- | :--- |
| **Customization** | Dedicated Customization Suite, Variable Fonts (Flex), Adaptive Shapes, Icon Shadows & Zoom, App Icon Size (`75%`–`125%`), Grid Column Count, Haze Glass Blur |
| **Theming** | Global Icon Packs, Manual Overrides, "Blacked Out" AMOLED Mode, Dynamic Material 3 & Album Artwork Colors |
| **Media & Visualizer** | Real-Time Music Visualizer (5 styles, 5 reactivity modes, 3 geometric layers, waves, 3 color profiles), Dynamic Album Art Blur |
| **At a Glance** | Scalable Clock (up to `300%` + Font Picker), Pinned Event List, Live Timers & Alarms, Dynamic Weather (`Now` / `Today`), Calendar Sync Fixer, Multi-Account Events |
| **Navigation & Dock** | Infinite Page Scrolling, Dock Size (`75%`–`125%`) & Max Width, Hide Dock in App Drawer / Widgets / Media, Pinned Apps with Undo, FAB Shortcuts (Swipe/Double Tap/Long Press) |
| **Search & Input** | Unified Search (Apps, Contacts, Files with Extended File-Type Icons, Web), Search History, Full HID / Arrow-Key / D-Pad Navigation, Enter-to-Launch |
| **Widgets & Multitasking** | App Widgets & Shortcuts, Separate Portrait/Landscape Layouts, Experimental Full-Width Widget Adjustments, Native Split-Screen Launcher |
| **Privacy** | Hidden Apps (Hide from Drawer & Search), Local-First Processing, In-Memory Audio Visualization (No Recording), Credential Manager Identity |

</details>

---

## 🏗 Technical Overview

### How it Works
1.  **Jetpack Compose:** The entire UI is declarative and state-driven, ensuring zero jank and fluid animations.
2.  **Modern Core:** Built on **Kotlin 2.4**, **Java 21**, supporting **Android 13+ (minSdk 33)** and targeting **API 38**.
3.  **Accessibility Service:** Utilizes a lightweight Accessibility Service solely to enable "Tap to Lock" and Split-Screen gestures.
4.  **Scoped Storage & In-Memory Audio:** Efficiently manages icon caching and file thumbnails under modern Android privacy standards, and processes visualizer audio strictly in memory without saving or transmitting recordings.

---

## 🛡 Privacy & Security
*   **Local First:** Your app usage data, hidden apps, and search history never leave your device unless you manually trigger a cloud backup.
*   **No Audio Recording:** Audio permissions are used solely for real-time visualizer FFT analysis in temporary memory—nothing is ever recorded or stored.
*   **No Tracking:** Xenon Launcher contains no analytics or tracking SDKs.
*   **Transparent Permissions:** Each permission (Calendar, Contacts, Storage, Audio) is optional and only used to power the specific feature you enable.

### [Read our Privacy Policy](PRIVACY_POLICY.md)

---

## 📄 License
This project is licensed under the **MIT License** - see the [LICENSE](LICENSE) file for details.

---

## 👨‍💻 Developer
*   **Company:** Xenonware
*   **Lead:** Nico (Dinico414)

---
*Disclaimer: This app uses Accessibility Services for screen-locking and multitasking functionality. It is not affiliated with Google LLC, Nova Launcher, or any other home screen provider.*
