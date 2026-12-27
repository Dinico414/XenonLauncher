<p align="center">
  <img src="banner.png" width="1000" alt="Xenon Launcher Banner">
</p>

# Xenon Launcher 🚀
  <img src="https://img.shields.io/github/v/release/Dinico414/XenonLauncher?style=for-the-badge&color=orange&logo=github" alt="Latest Version">   <img src="https://img.shields.io/github/downloads/Dinico414/XenonLauncher/total?style=for-the-badge&color=blue&logo=github" alt="Total Downloads">

[![Android](https://img.shields.io/badge/Platform-Android%2012%2B-green.svg)](https://developer.android.com)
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

### 1. Visual Icon Management, Grid Sizing & Floating Windows
Stop guessing resource names. Xenon features a **native visual grid browser** for icon packs, flexible grid controls, and built-in multitasking.
*   **Live Preview:** See every icon in a pack before you apply it.
*   **App Drawer Scaling:** Customize grid column counts (including portrait-only overrides) and scale app icons, focus rings, and notification badges from `75%` to `125%`.
*   **Split-Screen Multitasking:** Launch apps directly into split-screen mode from the app drawer with a dedicated app picker for the second slot.
*   **Freeform Windows:** An optional "Open in freeform window" action in the app long-press menu launches an app in a floating window you can move, resize and close.
*   **Bubbles:** An optional "Open in bubble" action in the app long-press menu posts an app to a system bubble. Requires Android 17+ on a system that supports bubbles, and bubbles turned on in system settings.
*   **Opt-In Privileged Access:** Both freeform windows and bubbles are driven through a privileged shell obtained from **Shizuku** (no root needed) or root. They are off by default and never requested automatically — without Shizuku/root those two menu entries simply don't appear.
*   **Usage-Aware App Suggestions:** Rank suggested apps by how often and *when* you actually open them, using on-device usage statistics. Dismiss a suggestion for the current hour, the rest of the day, or permanently, and filter specific apps out of suggestions entirely.
*   **Manual Overrides:** Long-press any app to swap its icon, adjust zoom levels, or add custom borders.

### 2. Customization Hub & Variable Fonts
Xenon gives you layered aesthetic control through a dedicated **Customization** suite to dial in your exact look.
*   **Typography Tweaks:** Full support for **Variable Fonts** (Roboto Flex & Google Sans Flex). Adjust weight, width, and slant with precision sliders.
*   **Global Packs & Adaptive Shapes:** Apply an entire icon pack to every app in one tap and pick Material adaptive shapes including `Squircle`, `Circle`, and `Teardrop`.
*   **Per-Region Foreground Colours:** Force text and icon colours to `Dark`, `Light`, or `Auto` independently for the status bar, At a Glance, and notification/dock content — configured separately for portrait and landscape, and adaptive to foldable postures.
*   **Flexible, Swipeable Dock:** Scale the dock and action button (`75%`–`125%`), cap the maximum dock width, or automatically hide the dock in the app drawer until you drag and drop. Swipe sideways to move between dock pages: the pinned apps scroll first, and a further swipe changes the page once they reach the end.

### 3. Glassmorphism, Immersive Media & Real-Time Visualizer
A dedicated media space that transforms into a responsive, full-screen playback controller.
*   **Haze Glass Effects:** High-performance frosted glass blur across the UI, powered by the Haze library, including a per-region backdrop blur with stretch overscroll on the notification page.
*   **Glass Opacity:** Dial in how strongly the app drawer covers the wallpaper behind it, independent of the blur itself.
*   **Real-Time Music Visualizer:** Customizable audio spectrum and waveform effects featuring multiple styles (`Glow`, `Bars`, `Mirrored Bars`, `Spectrum`, `Oscilloscope`), reactivity modes (`Spectrum`, `Amplitude`, `Bass`, `Beat`, `Melody`), geometric layers (`Floating`, `Grid`, `Diamonds`), and blurred color waves.
*   **Dynamic Color & Blur:** Adapts to your track's album artwork or Material You palette using real-time blurring and color extraction (`material-kolor`).

### 4. Intelligent "At a Glance" & Notifications
Stay organized with a sophisticated dashboard that monitors your schedule, notifications, and weather.
*   **Scalable Clock & Pinned Events:** Customize the At a Glance clock font (`Primary` / `Secondary`) and scale it up to `300%`, or pin the event list so your upcoming schedule stays expanded directly on the notification page.
*   **Rewritten Weather Engine:** A full weather stack with current conditions, 24-hour hourly and 7-day daily forecasts. If **Overcast** is installed the launcher reads its weather automatically (and follows its units and icon style); otherwise it uses the built-in Open-Meteo source. Both keep everything on the device.
*   **Live Chronometrics:** Real-time monitoring of active timers, stopwatches, and upcoming alarms.
*   **Proactive Sync Fixer & Smart Ranking:** Automatically detects if Google Calendar is syncing, pairs with one tap, and prioritizes current, upcoming, and all-day events across multiple accounts.

### 5. Fluid Navigation, Unified Search & Hardware Input
Built to feel effortless whether you navigate by touch or physical peripherals.
*   **Page Order & Landing Page:** Reorder home pages, turn individual pages on or off, and choose which page home returns to.
*   **Infinite Scrolling:** Optional seamless page wrapping from the last home screen page back to the first.
*   **Pinned Shortcuts:** Pin a web shortcut (Web App Support / Web Shortcut) straight into your app drawer, and remove it again from the app list.
*   **Unified Search:** Search Apps, Contacts, Web, and local Files with expanded file-type icon previews and search history management.
*   **Hardware Keyboard & HID Support:** Navigate the app drawer (grid or list) with arrow keys or a D-Pad, press `Enter` to search or open the selected app, and automatically adapt keyboard behavior when a physical keyboard is connected.

### 6. Cloud Continuity, Identity & Device Support
Never lose your setup again, and run the same launcher on hardware that folds.
*   **Credential Manager:** Seamlessly sign in and sync settings using the latest Android Identity and Google ID APIs.
*   **Instant Migration:** Restore your home screen layout, icon overrides, and hidden apps in seconds on a new device.
*   **Foldables & Postures:** Window-size and posture tracking (closed/opened, portrait/landscape) via Jetpack WindowManager, plus a cover screen mode for folded devices.
*   **Android 12+:** Runs on **Android 12 (API 31)** and newer.

---

## 🛠 Feature Library
<details>
<summary><b>Click to expand full feature list</b></summary>

| Category | Features |
| :--- | :--- |
| **Customization** | Dedicated Customization Suite, Variable Fonts (Flex), Adaptive Shapes, Icon Shadows & Zoom, App Icon Size (`75%`–`125%`), Grid Column Count, Haze Glass Blur, Glass Opacity, Per-Region Foreground Colours (Status Bar / At a Glance / Content, portrait & landscape) |
| **Theming** | Global Icon Packs, Manual Overrides, "Blacked Out" AMOLED Mode, Dynamic Material 3 & Album Artwork Colors, Per-Region Backdrop Blur & Stretch Overscroll |
| **Media & Visualizer** | Real-Time Music Visualizer (5 styles, 5 reactivity modes, 3 geometric layers, waves, 3 color profiles), Dynamic Album Art Blur |
| **At a Glance** | Scalable Clock (up to `300%` + Font Picker), Pinned Event List, Live Timers & Alarms, Full Weather Stack (current + 24h hourly + 7d daily, Overcast-aware, Open-Meteo fallback), Calendar Sync Fixer, Multi-Account Events |
| **Navigation & Dock** | Page Order & Landing Page Selection, Infinite Page Scrolling, Dock Swipe Between Pages, Dock Size (`75%`–`125%`) & Max Width, Hide Dock in App Drawer / Widgets / Media, Pinned Apps with Undo, FAB Shortcuts (Swipe/Double Tap/Long Press) |
| **App Drawer** | Usage-Aware App Suggestions with Dismissals & Exclusions, Pinned Web Shortcuts, App Menu Ordering, Hidden Apps, Grid or List Layout |
| **Search & Input** | Unified Search (Apps, Contacts, Files with Extended File-Type Icons, Web), Search History, Full HID / Arrow-Key / D-Pad Navigation, Enter-to-Launch |
| **Widgets & Multitasking** | App Widgets & Shortcuts, Separate Portrait/Landscape Layouts, Experimental Full-Width Widget Adjustments, Native Split-Screen Launcher, Freeform Windows & Bubbles (via Shizuku / root) |
| **Devices** | Android 12+ (API 31), Foldable Posture & Window-Size Tracking, Cover Screen Mode, Keyboard / Mouse / D-Pad Input |
| **Privacy** | Hidden Apps (Hide from Drawer & Search), Local-First Processing, On-Device Usage Statistics, In-Memory Audio Visualization (No Recording), Credential Manager Identity, Opt-In Privileged Access |

</details>

---

## 🏗 Technical Overview

### How it Works
1.  **Jetpack Compose:** The entire UI is declarative and state-driven, ensuring zero jank and fluid animations.
2.  **Modern Core:** Built on **Kotlin 2.4**, **Java 21**, supporting **Android 12+ (minSdk 31)** and targeting **API 38**.
3.  **Accessibility Service:** Utilizes a lightweight Accessibility Service solely to enable "Tap to Lock" and Split-Screen gestures.
4.  **Scoped Storage & In-Memory Audio:** Efficiently manages icon caching and file thumbnails under modern Android privacy standards, and processes visualizer audio strictly in memory without saving or transmitting recordings.
5.  **Optional Privileged Shell:** Freeform windows and bubbles are driven through a Shizuku (or root) shell. This is entirely opt-in: without Shizuku installed and authorized, those shortcuts simply are not offered, and no other feature depends on it.
6.  **Foldable-Aware Windowing:** Jetpack WindowManager supplies folding features and window metrics so colours, layouts and blur respond to device posture.

---

## 🛡 Privacy & Security
*   **Local First:** Your app usage data, hidden apps, and search history never leave your device unless you manually trigger a cloud backup.
*   **On-Device Usage Statistics:** App suggestions read the system's usage history through `PACKAGE_USAGE_STATS` and rank apps locally. The aggregate is stored on your device and is never uploaded.
*   **No Audio Recording:** Audio permissions are used solely for real-time visualizer FFT analysis in temporary memory—nothing is ever recorded or stored.
*   **No Tracking:** Xenon Launcher contains no analytics or tracking SDKs.
*   **Weather Without Accounts:** Weather is fetched directly from Open-Meteo, or read from the **Overcast** app's weather provider — neither requires an account or a profile.
*   **Opt-In Privileged Access:** Shizuku or root is used *only* for the freeform-window and bubble shortcuts you explicitly enable. It is never requested automatically.
*   **Transparent Permissions:** Each permission (Calendar, Contacts, Storage, Audio, Usage Access, Location) is optional and only used to power the specific feature you enable.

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
