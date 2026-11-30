# PhoneOS Mail and Cloud Integration

Status: initial kOS-Mail runtime integration is implemented on this feature branch. Cloud remains planning-only and is not required for mail.

## Implemented Mail integration

- PhoneOS home screen launches the native MailActivity supplied by the pinned kOS-Mail Android library submodule.
- PhoneOS Gradle includes the Mail library as a project dependency.
- The Mail screen supports provider account setup, connection testing, recent INBOX listing, local search over loaded messages, message reading, reply, compose/send, account settings, and disconnect.
- The host Mail UI stores provider credentials using Android Keystore-backed AES-GCM encryption.
- Provider network operations run off the UI thread.

## Provider limitations

The first adapter supports IMAP/IMAPS reads and SMTP STARTTLS sending for providers that explicitly permit password/app-password authentication. OAuth 2.0 is not implemented; OAuth-only providers cannot connect yet. Multiple accounts, folders, drafts, attachments, push notifications, and offline send queue are deferred. This does not create or host @kos.com mailboxes.

## Cloud boundary

- A kOS account is not an email account.
- Mail-provider authorization is separately granted and revocable.
- Cloud sync is optional and must not block mail access.
- No message bodies, attachments, or provider credentials are uploaded to Cloud.
- Optional settings/backup sync must wait for stable Cloud APIs, Core schemas, and reviewed encryption/key management.

## Build integration

The PhoneOS Android preview workflow checks out the Mail submodule recursively and builds both emulator and physical debug variants. Release signing and distribution remain separate.
