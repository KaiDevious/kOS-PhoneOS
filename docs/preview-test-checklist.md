# PhoneOS Preview Test Checklist

Use the debug APK from the **Android preview build** workflow and install it in an Android emulator. This checklist is for the 0.1.0 app preview, not for an AOSP system image.

## Emulator profile

- Device profile: Pixel 8 or Pixel 9 class phone
- Orientation: portrait
- Display: 1080 × 2400 or a similar modern phone resolution
- Android: API 35 or newer
- Navigation: gesture navigation preferred; three-button navigation is also useful

## Manual acceptance checks

- [ ] App launches to the kOS home screen without crashing.
- [ ] Home screen scrolls to the bottom without content being clipped.
- [ ] Home, Devices, and Settings bottom navigation switches pages.
- [ ] Wi-Fi, Bluetooth, and Focus tiles visibly toggle on/off and can be toggled repeatedly.
- [ ] Local Sync can be toggled on/off.
- [ ] Change theme cycles through Dark, Light, Lamplight, and Liquid Glass.
- [ ] Settings lets the tester select each of the four themes directly.
- [ ] Selected theme is applied consistently to the status/navigation bars, page background, cards, text, and controls.
- [ ] Devices page displays the pairing-preview explanation.
- [ ] Pairing preview opens a clear message that no device is actually paired.
- [ ] Settings privacy copy makes clear that the preview does not use accounts, analytics, location, contacts, or cloud sync.
- [ ] Repeatedly switch pages and themes; verify the app remains responsive.

## Expected limitations

- Quick controls are local UI demonstrations; they do not change Android's real radios or system settings.
- Pairing, discovery, data transfer, accounts, cloud backup, and background sync are not implemented.
- The prototype does not replace the Android launcher or system UI.
- Preview selections are in-memory and reset when the app process is restarted.
- Cloud emulator behavior cannot validate physical radios, camera, NFC, modem, battery, or Pixel-specific firmware.

## Bug report template

Include:
- Emulator provider and device profile
- Android API level
- App build/run URL or workflow run
- Page and action immediately before the issue
- Expected result and actual result
- Screenshot or short recording, if available
