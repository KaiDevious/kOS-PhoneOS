# kOS-PhoneOS

The mobile operating-system product in the kOS Everywhere ecosystem.

## Product direction

kOS-PhoneOS is planned around an AOSP-based mobile platform, with a recognizable kOS experience layered on top: launcher, system-facing settings experience, privacy and device controls, kOS Connect integration, and the shared kOS visual identity.

AOSP is a starting point, not a guarantee of support for every phone. Google Mobile Services are not included automatically and require separate licensing and compatibility decisions.

## Initial scope

- Establish one supported reference device and reproducible build environment.
- Build a kOS launcher and core home experience.
- Define mobile settings and privacy dashboard integration.
- Integrate local device pairing through kOS-Connect.
- Map the four official themes from kOS-Design.
- Document update, recovery, bootloader, and security assumptions.

## Current status

**Pre-alpha / hardware qualification phase.** The proposed first reference target is a factory-unlocked Google Pixel 9 (256 GB preferred). It has not been acquired or qualified; no flashable image or production mobile build is currently claimed.

## Shared foundations

- [kOS-Core](https://github.com/KaiDevious/kOS-Core) — shared contracts and schemas.
- [kOS-Connect](https://github.com/KaiDevious/kOS-Connect) — pairing and sync client.
- [kOS-Design](https://github.com/KaiDevious/kOS-Design) — themes and visual language.
- [kOS-Cloud](https://github.com/KaiDevious/kOS-Cloud) — optional cloud service.

## Open decisions

The Pixel 9 exact SKU, AOSP branch, kernel/device-tree and vendor source availability, update/recovery strategy, hardware feature support, and Google service strategy must pass qualification before a device image is promised.

## License

Apache-2.0. See LICENSE. Upstream AOSP and third-party components retain their own licenses and notices.
