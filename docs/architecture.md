# kOS-PhoneOS Architecture

**Status:** Draft, pre-alpha.

## Product layers

1. **Upstream platform:** selected AOSP release and device/vendor integration.
2. **kOS system experience:** launcher, system apps, settings entry points, privacy and device management.
3. **Ecosystem integration:** kOS-Core contracts and kOS-Connect client.
4. **Visual identity:** native Android theme mapping based on kOS-Design.
5. **Device maintenance:** signed updates, recovery, rollback strategy where supported, and documented flashing process.

## Platform constraints

AOSP does not imply Google Mobile Services availability. Device support depends on kernel, vendor components, firmware, bootloader unlock policy, hardware enablement, and redistribution rights. Each target must have a published support matrix.

## Security

Define a threat model for boot integrity, OTA updates, application permissions, local pairing, device loss, and recovery. Do not weaken platform security controls for cosmetic customization.

## Initial milestone

Choose one reference device, pin an AOSP branch, reproduce a clean upstream build, document required vendor components, and produce a bootable engineering build before expanding device support.
