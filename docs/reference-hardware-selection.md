# Reference Device Selection Criteria

**Status:** No hardware target selected. Do not advertise device support until a reproducible build and recovery path exist.

## Required gates

A candidate phone must have:
- An officially unlockable bootloader for the exact regional/carrier SKU.
- A reproducible AOSP-compatible device tree and kernel source.
- Required vendor firmware/blobs with redistribution terms understood.
- A documented flashing and recovery path, including recovery from a failed OTA.
- Verified Boot/AVB integration or a documented engineering-build exception.
- Working modem, Wi-Fi, Bluetooth, GPS, camera, audio, sensors, and power management.
- A sustainable update path for the selected AOSP branch.

## Qualification sequence

1. Record exact model/SKU, SoC, RAM/storage, bootloader policy, kernel branch, vendor image version, and firmware source.
2. Build upstream AOSP for the candidate without kOS changes.
3. Boot and validate display, input, storage, radio, audio, sensors, suspend/resume, and charging.
4. Rebuild with kOS system components and verify signed OTA/recovery behavior.
5. Publish a support matrix and known limitations.

A candidate failing bootloader, kernel-source, vendor-rights, or recovery gates is rejected before feature development.
