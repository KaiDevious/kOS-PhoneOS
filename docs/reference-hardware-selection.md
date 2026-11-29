# PhoneOS Reference Hardware Selection

**Recommended target:** Google Pixel 9, factory-unlocked model purchased directly from Google, 256 GB preferred.
**Status:** Recommended engineering target; not yet physically acquired or qualified. This is not a device-support claim.

## Why this target

- Google publishes Pixel factory images and flashing instructions, including the Pixel 9 family, which gives the team a documented stock recovery route.
- Pixel bootloader unlocking and flashing are supported through Android platform tools on eligible devices.
- A factory-unlocked device avoids relying on a carrier's unlock policy. A carrier-unlocked phone is not necessarily bootloader-unlockable.
- The Pixel 9 is a mature enough AOSP-family target to start device bring-up while avoiding an unverified promise that every proprietary component is replaceable.

Sources:
- [Google Pixel factory images and supported devices](https://developer.android.com/about/versions/17/download)
- [Google factory-image flashing and bootloader instructions](https://developers.google.cn/android/images?hl=en)
- [Google Pixel community clarification on carrier-unlocked vs bootloader-unlockable models](https://support.google.com/pixelphone/thread/407693030/bootloader-unlocking?hl=en)

## Purchase and intake requirements

1. Buy the factory-unlocked model directly from Google or another seller that explicitly identifies the factory-unlocked SKU. Do not assume a carrier-unlocked SKU is sufficient.
2. Before accepting the device, confirm **OEM unlocking** is available in Developer options and that the exact model/SKU is eligible for bootloader unlocking.
3. Record model identifier, region, SoC, RAM/storage, bootloader state, build fingerprint, vendor image version, kernel source revision, and firmware provenance.
4. Keep the device dedicated to development. Bootloader unlocking and factory-image flashing erase user data and reduce the device's security while unlocked.
5. Keep the official factory image and a tested return-to-stock procedure available before any kOS image is attempted.

## Qualification gates

A Pixel factory image is not the same thing as a complete reproducible AOSP device build. Before claiming PhoneOS support, verify:
- A reproducible AOSP-compatible device tree and matching kernel source.
- Required vendor firmware/blobs and redistribution terms.
- Display, touch, storage, modem, Wi-Fi, Bluetooth, GPS, camera, audio, sensors, charging, and suspend/resume.
- Verified Boot/AVB integration, signing, OTA, rollback, and recovery.
- A maintained update path for the selected AOSP branch.

## Qualification sequence

1. Capture the exact SKU and stock baseline; verify OEM unlocking before modifying the device.
2. Build and boot the closest supported upstream AOSP baseline without kOS changes.
3. Validate every hardware subsystem and publish test logs and known limitations.
4. Integrate kOS system components, then test signed OTA, rollback, and recovery.
5. Only then add the exact SKU to the supported-device matrix.

**Fallback:** Pixel 8 or Pixel 9a factory-unlocked model, but only after a separate kernel/vendor/recovery qualification. Do not silently substitute a carrier model.

## Current status

No physical device has been acquired or tested, and no flashable PhoneOS image is claimed. The Pixel 9 is the proposed first target, not an existing support commitment.
