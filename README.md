# Refinery OTS — Heat Exchanger Start-up Simulator

An industrial-grade native Android (Kotlin & Jetpack Compose) Operator Training Simulator (OTS) designed for Associate Chemical Engineering (ACET) students to practice Distributed Control System (DCS) startup operations safely offline.

## Mission 01: Crude Oil Preheating — Heat Exchanger Start-up
- **Objective:** Preheat cold crude oil from `30°C` to `120°C` through Shell-and-Tube Heat Exchanger `E-101` upstream of Atmospheric Distillation Column `C-101`.
- **Interactive Controls:** Charge Pump `P-101` (`ON/OFF`), Hot Fluid Control Valve `FCV-101` (`0–100%` slider + `±5%` step buttons), `Start Mission`, `Reset`, and an optional `SOP Guide` toggle.
- **Safety Interlocks & Alarms:**
  - `Thermal shock risk`: Heating rate `> 15°C/step`
  - `Overpressure alarm`: Shell pressure `> 12.0 bar`
  - `Dry running / pump damage`: `FCV-101` opened while `P-101` is `OFF`
  - Unmitigated alarms trigger an Emergency Shutdown (ESD) trip after a 7-second warning countdown with an engineering debrief.

## Running & Building on Android

1. **Run on an Android phone or emulator (Android Studio / Gradle):**
   - Enable USB Debugging on your Android phone (Android 7.0 / API 24+).
   - Connect via USB and run:
     ```bash
     ./gradlew installDebug
     ```
2. **Build a release APK:**
   ```bash
   ./gradlew assembleRelease
   ```
   The generated APK will be located under `app/build/outputs/apk/release/`.
