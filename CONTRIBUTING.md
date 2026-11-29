# Contributing to kOS-PhoneOS

- Do not promise support for devices that have not been built and tested.
- Keep upstream AOSP changes clearly separated from kOS-specific components.
- Preserve upstream copyright and license notices.
- Document device-specific proprietary blobs and redistribution constraints.
- Test boot, recovery, update, radio, camera, audio, sensors, and power behavior on the declared target.
- Do not collect diagnostics or personal data without clear disclosure and user control.
- Integrate shared contracts from kOS-Core and kOS-Connect rather than creating incompatible local formats.

Pull requests should identify the exact device target, build instructions, affected partitions, recovery path, and known hardware limitations.

By contributing, you agree that contributions are provided under Apache-2.0 where applicable. Upstream components retain their own licenses.
