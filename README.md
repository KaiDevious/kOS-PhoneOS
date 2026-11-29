# kOS-PhoneOS

The mobile operating-system product in the kOS Everywhere ecosystem.

## Current build: interactive Android preview

The repository now contains the first native Android app prototype. It is an **app-level preview**, not a replacement Android operating system or a flashable Pixel image.

The preview includes:
- kOS home screen and quick-control tiles.
- Home, Devices, and Settings navigation.
- The four official themes: Dark, Light, Lamplight, and Liquid Glass.
- Local-only preview state for Wi-Fi, Bluetooth, Focus, and sync controls.
- A privacy-first placeholder for future kOS Connect pairing.

The quick-control tiles only change the preview's UI state. They do not change Android's actual Wi-Fi, Bluetooth, or Do Not Disturb settings. Device discovery, pairing, sync, accounts, cloud services, and system-level launcher replacement are not implemented.

## Try it online in a browser

You do not need an Android phone or Android Studio.

1. Open the [kOS-PhoneOS GitHub Actions page](https://github.com/KaiDevious/kOS-PhoneOS/actions).
2. Open the latest successful **Android preview build** workflow run.
3. Under **Artifacts**, download `kos-phoneos-debug-apk`. Extract `app-debug.apk` from the downloaded ZIP.
4. Open [Appetize's upload page](https://appetize.io/upload).
5. Upload `app-debug.apk`, select an Android emulator, and start the session in your browser.

Appetize's free plan currently advertises 30 emulator minutes per month; session limits and availability can change. Appetize runs virtual Android devices, not physical phones. Camera, Bluetooth, and NFC hardware are unavailable there, so this preview deliberately does not depend on them.

See [Appetize's Android APK upload instructions](https://docs.appetize.io/platform/app-management/uploading-apps/android) and [plan details](https://appetize.io/pricing). Use the [preview test checklist](docs/preview-test-checklist.md) to report what works and what needs fixing.

## Build locally

Requirements:
- JDK 17
- Gradle 8.11.1
- Android SDK Platform 35 and Build Tools 35.0.0

Then run:

```sh
gradle --no-daemon :app:assembleDebug
```

The APK is written to:

```
app/build/outputs/apk/debug/app-debug.apk
```

## App details

- Application ID: `dev.kos.phone.debug` for the debug build
- Minimum Android version: Android 8.0 (API 26)
- Compile/target SDK: Android 15 (API 35)
- Language: Java
- UI: native Android Views; no third-party runtime dependencies

## Product direction

The eventual mobile platform is planned around AOSP, with a recognizable kOS experience layered on top: launcher, system-facing settings experience, privacy and device controls, kOS Connect integration, and the shared kOS visual identity.

AOSP is a starting point, not a guarantee of support for every phone. Google Mobile Services are not included automatically and require separate licensing and compatibility decisions.

## Reference hardware

The proposed first physical reference is a factory-unlocked Google Pixel 9 (256 GB preferred). It has not been acquired or qualified. See [reference hardware selection](docs/reference-hardware-selection.md) for exact-SKU, bootloader, source, vendor firmware, and recovery gates.

## Shared foundations

- [kOS-Core](https://github.com/KaiDevious/kOS-Core) — shared contracts and schemas.
- [kOS-Connect](https://github.com/KaiDevious/kOS-Connect) — future pairing and sync client.
- [kOS-Design](https://github.com/KaiDevious/kOS-Design) — themes and visual language.
- [kOS-Cloud](https://github.com/KaiDevious/kOS-Cloud) — optional future cloud service.

## License

Apache-2.0. See LICENSE. Upstream Android/AOSP and third-party components retain their own licenses and notices.
