# Refinery OTS — Oil Refinery Heat Exchanger Simulator (Android APK)

[![Download Android APK](https://img.shields.io/badge/Download-Android%20APK%20v1.0-2dd4bf?style=for-the-badge&logo=android&logoColor=white)](https://github.com/digitalai670-debug/Oil-refinery-/releases/latest/download/Refinery-OTS-v1.0.apk)
[![Live Landing Page](https://img.shields.io/badge/Website-GitHub%20Pages-1f243a?style=for-the-badge)](https://digitalai670-debug.github.io/Oil-refinery-/)
[![Build & Release APK](https://github.com/digitalai670-debug/Oil-refinery-/actions/workflows/release-apk.yml/badge.svg)](https://github.com/digitalai670-debug/Oil-refinery-/actions/workflows/release-apk.yml)

An offline native **Android (Kotlin & Jetpack Compose)** **Operator Training Simulator (OTS)** built for Associate Chemical Engineering (**ACET**) students to practice Distributed Control System (**DCS**) startup operations on a crude oil preheating train.

---

## Direct APK Download (One-Click)

Anyone can download and install the Android app directly with one click — no Play Store account or internet connection required after installation:

- **[Download Refinery-OTS-v1.0.apk (Direct Download)](https://github.com/digitalai670-debug/Oil-refinery-/releases/latest/download/Refinery-OTS-v1.0.apk)**
- **[All GitHub Releases & Checksums](https://github.com/digitalai670-debug/Oil-refinery-/releases)**
- **[Project Website & Documentation](https://digitalai670-debug.github.io/Oil-refinery-/)**

### How to Install on Android
1. Tap **[Download Refinery-OTS-v1.0.apk](https://github.com/digitalai670-debug/Oil-refinery-/releases/latest/download/Refinery-OTS-v1.0.apk)** on your phone (Android 7.0 / API 24 or newer).
2. Open the downloaded `.apk` file from your notifications or **Downloads** folder.
3. If prompted, allow **Install unknown apps** for your browser or file manager, then tap **Install**.

---

## Mission 01: Crude Oil Preheating — Heat Exchanger Start-up

Simulates the startup of **Shell-and-Tube Heat Exchanger `E-101`** upstream of **Atmospheric Distillation Column `C-101`**.

| Process Parameter | Value / Operating Range |
|---|---|
| **Initial Crude Temperature** | `30°C` |
| **Target Outlet Temperature** | `120°C` |
| **Initial Shell Pressure** | `2.0 bar` (Warning: `10.5 bar`, Trip Limit: `12.0 bar`) |
| **Charge Pump `P-101` Flow** | `120 m³/h` nominal circulation |
| **Hot Fluid Control Valve `FCV-101`** | `0–100%` slider + `±5%` precision step controls |
| **Alarm Grace Timer** | `7.0 seconds` before Emergency Shutdown (ESD) trip |

### Interactive DCS / HMI Controls & Safety Interlocks
- **Live 2D P&ID Schematic:** Visualizes Charge Pump `P-101`, Exchanger `E-101`, Control Valve `FCV-101`, and Column `C-101`.
- **DCS Alarm Annunciator:**
  - `TAH-101` — **Thermal shock risk** (`dT/dt > 15°C/step`): Opening `FCV-101` too fast stresses tubesheets and risks internal leakage.
  - `PAH-101` — **Overpressure alarm** (`P > 12.0 bar`): Excessive hot fluid valve opening lifts PSVs to flare and risks gasket failure.
  - `PSL-101` — **Dry running / pump damage** (`FCV-101 > 5%` while `P-101` is `OFF`): Stagnant crude cokes inside tubes and damages pump seals.
- **Engineering Debrief & Scoring:** Tracks **Safety Score** (`0–100`), **Efficiency Score** (`35–100`), and **Time Taken**, with an optional **SOP Guide** toggle and real-world refinery consequence debriefs.

---

## Standard Operating Procedure (SOP)

1. Tap **Start Mission**, then switch Charge Pump **`P-101` ON** to establish `120 m³/h` crude circulation.
2. Gradually crack Hot Fluid Valve **`FCV-101`** in `15–20%` increments so heating rate stays below `15°C/step`.
3. Keep shell pressure `≤ 12.0 bar` and stabilize crude outlet temperature safely at **`120°C`**.

---

## Building from Source (Developers)

- **Requirements:** JDK 21, Android SDK (Compile/Target SDK 36, Min SDK 24), Gradle Wrapper (`9.3.1`).
- **Run Unit Tests:**
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **Install Debug Build on Connected Device:**
  ```bash
  ./gradlew installDebug
  ```
- **Build Signed Release APK:**
  ```bash
  KEYSTORE_PATH=/path/to/release.jks STORE_PASSWORD=... KEY_PASSWORD=... ./gradlew assembleRelease
  ```
  Output APK: `app/build/outputs/apk/release/app-release.apk`

---

## Frequently Asked Questions

- **Does the app work offline?** Yes, 100% offline with zero external API keys or login required.
- **Which Android devices are supported?** Any Android phone running Android 7.0 (API 24) or higher in portrait mode.
- **Where is the latest APK?** Always available at [`releases/latest`](https://github.com/digitalai670-debug/Oil-refinery-/releases/latest/download/Refinery-OTS-v1.0.apk).
