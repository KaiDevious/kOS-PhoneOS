# PhoneOS Mail and Cloud Integration Plan

Status: planning document. This branch does not yet add runtime email or cloud functionality.

## Current baseline

PhoneOS is an interactive Android preview. Its sync tile is local preview state; account login, pairing, remote sync, cloud APIs, and mail are not implemented.

## Target architecture

- PhoneOS owns native screens, navigation, lifecycle, and notifications.
- kOS-Mail owns mailbox logic and provider adapters.
- kOS-Cloud provides optional kOS account/device/sync services after API and security design are finalized.
- kOS-Core remains canonical for shared ecosystem schemas.

## Required separation

A kOS account is not automatically an email account. Mail-provider authorization must be separately granted and revocable. Cloud sync is opt-in and must not be required to read or send mail through an external provider.

## Integration stages

1. Establish and review the kOS-Mail client boundary.
2. Add a Mail screen shell and account-connection states to PhoneOS.
3. Connect a provider adapter using provider-approved authentication.
4. Store tokens using Android Keystore-backed storage; never log credentials or message content.
5. Test signed-out, connected, expired token, offline, provider errors, and disconnect.
6. Add optional settings sync through stable kOS-Cloud contracts.
7. Consider mailbox backup only after Cloud encryption, key recovery, retention, export, and deletion behavior are implemented and reviewed.

## Safety constraints

- Never put secrets in source code, CI logs, Android Intent extras, or crash reports.
- Do not upload mailbox contents or attachments to Cloud by default.
- Do not claim end-to-end encryption or live mail hosting until implemented and reviewed.
- Preserve existing PhoneOS behavior and keep changes on this feature branch.

## Dependencies

Cloud API is currently conceptual, not a stable endpoint/authentication contract. The mail provider and OAuth application are not selected. Resolve these before wiring live network calls.