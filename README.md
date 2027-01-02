# UltimateAlarm

An Android alarm clock that **knows public holidays**, asks you the evening before and lets you decide; with flexible
schedules (days of the week, shift patterns, per-day exceptions, vacations), self-deleting one-time alarms, "skip tomorrow",
a backup alarm, challenges to dismiss, timer, stopwatch and local + Nextcloud backup.

[![CI](https://github.com/alforjadigital/UltimateAlarm/actions/workflows/ci.yml/badge.svg)](https://github.com/alforjadigital/UltimateAlarm/actions/workflows/ci.yml)
[![Latest release](https://img.shields.io/github/v/release/alforjadigital/UltimateAlarm?sort=semver)](https://github.com/alforjadigital/UltimateAlarm/releases/latest)

<p align="center">
  <a href="https://github.com/alforjadigital/UltimateAlarm/releases/latest"><img src="https://raw.githubusercontent.com/rubenpgrady/get-it-on-github/refs/heads/main/get-it-on-github.png" alt="Get it on GitHub" height="80"></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/alforjadigital/UltimateAlarm"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="80"></a>
</p>

- Android 12+ (API 31), any manufacturer, with or without Google services. No Play Services, Firebase or ML Kit.
- Everything local: alarms are scheduled on the device. The network is only used to download holidays and for your Nextcloud backup.
- Kotlin, Jetpack Compose, Material 3 Expressive. App in English and Spanish.
- GPL-3.0-or-later.

**Status:** 1.0.0, every phase of the spec done (alarms, shifts, vacations, challenges, holidays incl. local, sounds, clock, backup, onboarding). The specification lives in [`docs/spec/`](docs/spec/README.md) (in Spanish),
deviations from it in [`docs/spec/DECISIONS.md`](docs/spec/DECISIONS.md).

Download: [GitHub Releases](https://github.com/alforjadigital/UltimateAlarm/releases/latest). How releases are made: [RELEASING.md](RELEASING.md).

## Build

```sh
./gradlew check assembleDebug
```

JDK 21 and the Android SDK (compileSdk 37) are needed.
