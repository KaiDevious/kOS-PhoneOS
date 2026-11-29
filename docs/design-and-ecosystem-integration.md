# Shared kOS Design and Ecosystem Integration

## Official appearance contract

Use the shared token registry in kOS-Design. The official theme set is exactly:

- Dark
- Light
- Lamplight
- Liquid Glass

Do not create platform-specific theme names or fork the canonical tokens. Map the shared semantic tokens to native Android system surfaces, controls, text, and status/navigation bars.

The supported accent families are amber, slate, blue, green, purple, and red. Accent selection must not be used as the only indicator of state.

Liquid Glass is an optional visual treatment. Always provide opaque surfaces and a reduced-transparency fallback when the platform, battery mode, accessibility settings, or performance budget requires it. Maintain readable contrast in every theme.

## Ecosystem integration

- Implement kOS-Core versioned schemas in a native Android adapter.
- Use kOS-Connect for local discovery and explicit device pairing.
- Keep cloud sync optional and preserve local operation when offline.
- Never sync credentials, private keys, access tokens, or privileged system configuration.
- Expose category-level sync grants and device revocation in privacy settings.

## Acceptance checks

- All four official themes render through native Android components.
- System bars, notifications, setup screens, and settings use consistent semantic tokens.
- Reduced-transparency and high-contrast modes remain usable.
- Pairing requires explicit approval and can be revoked.
- Core schema compatibility is tested independently of the UI.
