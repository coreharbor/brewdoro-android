# Linux visual parity correction

[Поведение Linux и проверки для Android](LINUX_BEHAVIOR.md)

User feedback (2026-10-15): first Android preview has the wrong colors and is too cluttered. Match the Linux application, not a new Material dashboard. Linux project is read-only.

## Authoritative references

- `/home/theza/brewdoro/src/brewdoro/resources/style.css` — exact color tokens and typography.
- `/home/theza/brewdoro/src/brewdoro/window.py` — layout/order/spacing and labels.
- `/home/theza/brewdoro/src/brewdoro/widgets/coffee_cup.py` plus `coffee_geometry.py` — exact 136x86 cup paths.
- https://raw.githubusercontent.com/coreharbor/brewdoro/main/docs/images/brewdoro.png — overall minimal visual reference. Current CSS/source take precedence over potentially older screenshot colors.

## Main screen

Flat header with a small settings gear (and functional locale control if retained). No giant title, tagline, explanatory cards, permission banners, settings forms, reset explanations or vertically stacked mode cards.

Centered content max 296dp wide: small uppercase mode, four coffee beans when the cycle is enabled, 68sp light timer, 136x86dp cup, outlined/translucent 48dp primary action with 12dp corners, quiet reset text, then three horizontal duration presets. Portrait spacing in dp is 10/8/18/26/8/28 from the mode label down. In wide, short viewports use a dedicated two-column adaptation: original cup at left, mode/session/timer and primary/reset/presets at right. Ordinary landscape at normal font must fit without scrolling (including compact 640x360dp); retain scrolling fallback for very short windows/large fonts. Preserve Android minimum 48dp touch targets, safe screen insets and accessible labels. Rotation must not restart or pause a running session; paused time and open settings/drafts survive Activity recreation.

Use #24283b across the timer and its header, #1f2335 for the settings header, #9199bc for reset text, surface #292e42, primary text #c0caf5, secondary #a9b1d6, muted/cup outline #737aa2, accent #3d59a1 / light #7aa2f7, liquid rgba(0.878,0.686,0.408,1). Disable dynamic colors. No brown theme, saucer, foam or invented decorative shapes. Keep the original cup curves and rounded liquid. Android adds three subtle steam wisps above the rim during running focus only. They fade during the last fifth of focus and on pause. Respect reduced motion and leave the layout unchanged.

### Android session indicator

Each bean represents one of four focus sessions. Completed sessions are solid gold. The selected focus has a gold outline while idle, running or paused. Future sessions are slate. During a break there is no active focus, so only completed beans are gold. The long break ends with a fresh cycle. Color changes take 300 ms.

The indicator exposes a single localized description for screen readers. During focus it gives the session number. During breaks it gives the completed count, including zero after a reset. Turning the cycle off hides the row.

## Settings and behavior

Keep duration settings, permission state and Android-specific background limitations behind the gear, accessible even during a session; only duration editing is locked. Keep cycle-reset confirmation there or reproduce the contextual reset behavior without adding a second reset action to main. Keep the tested timer/repository/receivers untouched. No backend, extra analytics or permission changes.

## Automatic-cycle follow-up (0.1.3)

Subsequent explicit user request supersedes the visual-only scope above: repeat Linux window.py/cycle.py session switching, including automatic next-stage start. Domain/repository/notification changes are now in scope and covered by109 JVM tests and15 UI tests. Cycle and autostart default ON on Android by request (Linux defaults OFF); settings provide both switches and lock timer editing during running/paused phases. Real foreground and Activity-stopped receiver deadlines are tested. Original colors/portrait/landscape remain unchanged.

## Verification and delivery

Increment Android versionCode/versionName. Existing previews use ephemeral debug keys; if the signer differs, say a reinstall may be required instead of promising in-place upgrade.

CI must run unit tests, lint, assembly, APK signature verification. Add a hosted Android emulator smoke check and real screenshot of the installed app (not an authored mock) for visual inspection and reference side-by-side. Prefer a Compose UI/instrumentation test checking main/settings separation. No local SDK/JDK installation on the Pi.

Publish a clearly labeled second development preview with APK and checksum. Direct local .apk attachments are blocked by OpenClaw; use the verified GitHub release link, and a screenshot attachment if supported. Do not zip/relabel the APK to bypass the attachment restriction. Physical Android16 behavior remains unverified until user testing.
