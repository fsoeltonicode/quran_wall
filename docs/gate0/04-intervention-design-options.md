# Gate 0 — Intervention design options and decision gates

**Status:** Design proposal only. No intervention code is implemented or approved.  
**Scope:** How Quran Wall may respond after a selected target package is detected.  
**Current implementation:** Detection-only PoC; all target applications remain usable.

## 1. Decision context

The current PoC proves only a narrow observation path: an opted-in user enables the AccessibilityService, and the service records a window-state-change event for one explicitly declared package. It does not establish that a blocker intervention is technically reliable, suitable for Android's intended use, or acceptable to Google Play.

Android's AccessibilityService documentation describes the service as a facility for helping users with disabilities and explains that its lifecycle is controlled by the system and explicitly enabled by the user in Settings. Google Play separately requires non-accessibility-tool uses to provide prominent in-app disclosure and affirmative consent, and to complete the required declaration/review. These requirements are not a promise that this product's proposed blocking use will be accepted.

**Do not set `isAccessibilityTool=true`** unless Quran Wall genuinely qualifies as an accessibility tool designed to assist users with disabilities. A general productivity/discipline feature does not become an accessibility tool merely because it uses the API.

## 2. Options

| Option | User experience | Technical feasibility | Policy / safety risk | Gate recommendation |
|---|---|---|---|---|
| **A. Reminder notification / user-initiated return flow** | A notification invites the user to return to Quran Wall; the target app is not covered or disabled. The user decides whether to open Quran Wall. | High as a general Android pattern; notification permission/channel and lifecycle still need testing. | Lowest of the options listed, but it is a soft reminder, not an App Blocker. | Keep as the fallback if an intervention cannot pass policy or device tests. It changes the product promise and requires Product Owner approval before replacing the blocker. |
| **B. Service-owned accessibility overlay** | A compact, clearly branded, user-dismissible panel appears over the selected target app. It presents explicit choices such as “Buka Quran Wall”, “Akses darurat”, or “Tutup panel”. It must not cover system navigation or prevent Home, Back, Settings, emergency calls, or uninstall. | Technically plausible using `TYPE_ACCESSIBILITY_OVERLAY` from a connected AccessibilityService. Must be tested on physical devices, Android versions, screen sizes, multi-window, PiP, and OEM variants. | High. This window type is specifically an accessibility-service overlay for intercepting user interactions. Its intended use, user impact, event collection, disclosure, and Google Play declaration need a specific review. It must not be a deceptive full-screen trap or block OS controls. | Candidate for a separate intervention PoC only after written Android/Play policy assessment and Gate 0 detection results. |
| **C. Background-launched Activity over the target app** | Quran Wall attempts to start its own Activity while another app is foregrounded. | Unreliable by design because Android restricts background Activity launches and changes the applicable rules across releases. | High risk of unexpected interruption and attempts to work around platform controls. | **Reject as the primary intervention approach.** Do not use `SYSTEM_ALERT_WINDOW` or other special access as a shortcut around the background-launch restrictions. |
| **D. UsageStatsManager polling** | The app periodically checks usage history and infers the foreground package. | Useful for usage reports/diagnostics; not a guaranteed real-time event stream or synchronous enforcement mechanism. | Requires additional user-granted access and creates a broader usage-data question. | Not a substitute for the event-detection PoC. Retain only for a separately justified diagnostic use after privacy review. |

## 3. Recommended design direction

1. Complete and review the detection-only PoC first. Do not add an intervention until the event signal is measured on physical devices.
2. Obtain a written policy/privacy assessment of the exact AccessibilityService use case and proposed overlay behavior. Prepare the Play Console declaration and demo description; do not represent a completed checklist as approval.
3. If the policy path is acceptable, implement **Option B as a separate, limited, user-dismissible intervention PoC**. It must be a small branded panel with a visible escape path, not a fullscreen interaction trap.
4. If the overlay is not acceptable or proves unreliable, present **Option A** to the Product Owner as the lower-risk fallback. Do not silently relabel a reminder as a blocker or change the Product Vision without approval.

## 4. Candidate overlay behavior — only if Stage 2 is approved

### Entry conditions

- User has explicitly enabled the feature and accepted a separate, prominent disclosure describing the AccessibilityService/overlay behavior.
- Native service state is `ARMED`, target package is on the user's approved target list, and service capability is `SUPPORTED`.
- No emergency bypass is active.
- Current boot/session and entitlement state are sufficiently certain.
- The target event is confirmed by the narrowly filtered foreground event; uncertain/repeated transitions are debounced.

### Panel content

- Clear identity: “Quran Wall”, not a system warning or imitation of Android/target-app UI.
- Short explanation that this target is currently under the user's chosen focus rule.
- Primary user action: “Buka Quran Wall” (opened only through an explicit user action).
- Escape action: “Akses darurat” with a clearly explained, limited and auditable bypass policy. The exact duration/impact is a Product Owner decision; do not invent or change existing Reward rules.
- Recovery action: “Tutup panel / nonaktifkan sementara” with transparent consequences.
- No content from the target app, no screen text, no app hierarchy, no screenshots, no keylogging, no simulated taps.

### System-control invariants

- The overlay must not cover or disable status/navigation bars, Home, Back, system Settings, emergency functions, permission controls, or uninstall flows.
- It must never create a loop that reopens itself after the user turns the service off or invokes Emergency Access.
- If the service disconnects, permission is revoked, the package cannot be identified, the state is uncertain, or overlay creation fails, it must not leave a stale panel or trap the user. Transition to `DEGRADED` / `OFF` and fail open.
- The user must be able to dismiss the panel without reading Qur'an, paying, or completing a task. Product rules may govern reward access, but must not govern access to Android's basic controls.
- No autonomous app launching, gestures, clicks, settings changes, anti-uninstall behavior, or attempts to restore revoked permissions.

## 5. State machine candidate

| State | Meaning | Allowed transition |
|---|---|---|
| `OFF` | User disabled feature or has not enabled service | User explicitly enables in settings → `ARMED` |
| `ARMED` | Service available, rules configured, no target currently detected | Approved target detected → `TARGET_DETECTED` |
| `TARGET_DETECTED` | Target event passed the package/event policy and debounce | Overlay approved/available → `INTERVENTION_VISIBLE`; otherwise → `DEGRADED` or reminder fallback |
| `INTERVENTION_VISIBLE` | User-dismissible panel is visible over target | User opens Quran Wall, uses emergency bypass, dismisses, or target leaves |
| `EMERGENCY_BYPASS` | Explicit user-selected bypass is active | Bypass expires or user returns to normal rules → `ARMED` |
| `DEGRADED` | Service, package visibility, timing, or overlay capability uncertain | User/system recovery and revalidation → `ARMED`; otherwise `OFF` |
| `UNSUPPORTED` | Device/OS path cannot safely support the approved behavior | Only a reviewed update/device capability change may re-evaluate |
| `OFF` | Terminal safe state after disable/revoke/uninstall | User may explicitly enable again |

The intervention state machine belongs to the Kotlin native layer. Flutter may display a projection and send typed user commands through Pigeon; it is not the owner of native timer/blocker state.

## 6. Intervention PoC acceptance criteria

A Stage 2 intervention PoC is not ready until all criteria pass:

- Written assessment of Android intended use and current Google Play AccessibilityService policy for the actual implementation.
- Exact disclosure, consent, permission declaration, and Play Console demo material approved for submission; submission/review result tracked separately.
- Overlay is visibly branded, limited, user-dismissible, and does not resemble system UI or the target app.
- Home, Back, Settings, notification shade, emergency access, permission revocation, and uninstall remain usable.
- No overlay remains after service disable/revoke, crash, force-stop, reboot recovery, or unsupported state.
- Tests cover target app switch, multi-window, PiP, deep links, notifications, screen rotation/resizing, lock/unlock, OEM battery restrictions, and accessibility-service restarts.
- No target content is collected or transmitted.
- Device matrix shows acceptable false activation/missed activation rates; the thresholds must be set before testing, not after observing results.
- User research confirms the panel is understandable and not perceived as a malicious lock screen.
- Product Owner explicitly accepts the measured limitations and any resulting change to the UX/product promise.

## 7. Decision gates and ownership

| Gate | Owner | Evidence | Decision |
|---|---|---|---|
| Detection reliability | Android engineering + QA | CI build, physical-device logs, OEM matrix, revoke/reboot behavior | Continue / stop detection approach |
| Intended use and platform policy | Product + legal/privacy reviewer | Written analysis of policy, disclosure, data collection, declaration and demo | Continue / request review / stop |
| Intervention UX and safety | Product Owner + UX + Android engineering | Overlay prototype, escape-path test, user comprehension testing | Accept / revise / reject |
| Release readiness | Product Owner + legal/privacy + QA | All above plus Data Safety, policy review outcome, support/incident plan | Release / hold |

## 8. Official references

- [Android AccessibilityService API](https://developer.android.com/reference/android/accessibilityservice/AccessibilityService) — system-managed lifecycle and accessibility-service intended use.
- [Android AccessibilityService policy for Google Play](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en) — declaration, prominent in-app disclosure, affirmative consent, and limits on automated use.
- [Android AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY](https://developer.android.com/reference/android/view/accessibility/AccessibilityWindowInfo) — accessibility-service overlay semantics.
- [Android WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY](https://developer.android.com/reference/kotlin/android/view/WindowManager.LayoutParams) — overlay window type.
- [Android background Activity launch restrictions](https://developer.android.com/guide/components/activities/secure-bal) — why background Activity launch is not a reliable intervention pattern.
- [Google Play User Data policy](https://support.google.com/googleplay/android-developer/answer/10144311) — prominent disclosure and affirmative consent requirements.
