# Sakura YouTube 1.2 — VPN engine integration

## Current state

The current Android app is a WebView wrapper around YouTube. It has no proxy engine and no Android `VpnService`, so it cannot make YouTube reachable when the network blocks it.

## Required implementation

Use sing-box `libbox` as the Android core (VLESS, TLS and REALITY support), integrated with an Android `VpnService`. Do not implement a fake Connect button or route traffic through an ordinary WebView proxy setting.

### User flow

1. User pastes a subscription URL in the app's settings.
2. App downloads and parses the subscription on-device; the URL and node credentials must never be committed to this public repository or printed in CI logs.
3. User taps Connect; Android's system VPN-consent dialog is shown.
4. sing-box starts a foreground VPN service and routes YouTube traffic through the selected node.
5. The app shows connection state and an actionable error if parsing, DNS, authentication, or the tunnel fails.

### Engineering requirements

- Integrate a maintained Android `libbox` build and its matching Java bindings/native libraries for supported ABIs.
- Implement the `VpnService`/libbox platform bridge, foreground notification, lifecycle, and Android 13+ notification permission.
- Parse subscription formats safely; support VLESS links including REALITY only when the node parameters are valid.
- Start with YouTube-domain routing; provide a full-tunnel option only if explicitly selected.
- Keep secrets in private app storage; never hardcode the user's subscription in source, resources, GitHub Actions, or logs.
- Test on a physical Android 13 device. A successful Gradle build alone does not prove that the VPN tunnel works.

## Release gate

Do not publish 1.2 as VPN-capable until a physical-device test confirms: VPN consent, successful node connection, YouTube page load, video playback, disconnect, and recovery after network changes.

## Licensing

The selected sing-box core is GPL-3.0-or-later. Before distributing an APK containing it, publish the complete corresponding source and required license notices in a GPL-compatible manner.
