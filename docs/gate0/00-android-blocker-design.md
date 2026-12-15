# Gate 0 — Android App Blocker design and proof plan

**Status:** Detection-only PoC prepared; physical-device validation and policy assessment pending.  
**Scope:** Android foreground-event feasibility, not production enforcement.

## 1. Gate objective

Prove whether Android can deliver a sufficiently reliable foreground signal for a narrow, user-selected target package using AccessibilityService, while collecting only the minimum information and leaving all operating-system controls available.

The PoC answers one question first: can Quran Wall identify a selected target package when it enters the foreground, under explicit user consent, without reading the target app's content?

A successful detection test does not prove that a blocking/intervention UI is permitted, stable, or accepted by Google Play.

## 2. Non-negotiable safety boundaries

- No blocking, forced close, gesture, simulated click, or settings manipulation.
- No stealth, anti-uninstall, persistence tricks, or resistance to permission revocation.
- Home, Back, system Settings, and uninstall remain available.
- No overlay or background Activity launch in this first PoC.
- No QUERY_ALL_PACKAGES, broad app inventory, notification access, screen capture, or UsageStatsManager.
- No collection of event text, view hierarchy, accessibility nodes, keyboard data, audio, or notification content.
- No server upload, analytics, or remote logging. Only a local observation counter and monotonic timestamp are stored.
- Any uncertain, revoked, or unsupported state means the PoC stops observing; no restriction is applied.

## 3. Detection-only architecture

The project is isolated under poc/android-blocker and does not modify the product application, because the main Flutter/Android scaffold does not yet exist.

| Component | Responsibility | Explicit boundary |
|---|---|---|
| MainActivity | Presents disclosure, consent checkbox, service status, local counter, and a user-clicked link to Accessibility Settings | Does not enable the service automatically or block any app |
| TargetForegroundAccessibilityService | Receives TYPE_WINDOW_STATE_CHANGED events filtered to com.android.chrome | Reads only eventType and packageName |
| TargetPackagePolicy | Accepts only the one hard-coded test package and expected event type | No category scanning or dynamic broad target discovery |
| PocObservationStore | Stores a local count and SystemClock.elapsedRealtime timestamp | No event payload, history, or network sync |
| Android manifest/service XML | Declares one package query and minimal event configuration | canRetrieveWindowContent=false; no QUERY_ALL_PACKAGES or overlay permission |

## 4. User disclosure and consent

Before the user can open Android Accessibility Settings from the PoC, the screen explains:

- the only test target is com.android.chrome;
- only window-state-change events and the package name are inspected;
- screen text, hierarchy, notifications, screenshots, audio, and keyboard data are not read;
- observations stay on-device and are not sent to a server;
- this test does not block or interfere with apps;
- the user may decline, leave the app, disable the service, or uninstall at any time.

The checkbox is an affirmative user action. Declining does not open Settings. The Settings screen is opened only from a separate explicit button press after consent. This in-app PoC disclosure is not a substitute for final policy/legal review or the Play Console declaration.

## 5. State model and fail-open

The PoC uses observation-only state:

- CONSENT_NOT_GIVEN — user has not accepted the disclosure; the PoC does not navigate to Accessibility Settings.
- SERVICE_OFF — service is not enabled in Android Settings.
- OBSERVING_TEST_PACKAGE — service is enabled and only the Chrome test package is eligible to be counted.
- TARGET_UNAVAILABLE — Chrome is not installed or is not visible to the declared package query.

There is no BLOCKING state in this PoC. If the service is disabled, interrupted, revoked, crashes, or the target is unavailable, no restriction is applied. A future blocker state machine must separately preserve OFF, DEGRADED, UNSUPPORTED, Emergency Access, and fail-open semantics.

## 6. Test matrix

| Test | Expected result | Evidence to capture |
|---|---|---|
| Fresh install, consent unchecked | Settings button stays disabled; no service starts | Screenshot and interaction notes |
| User declines | No Settings navigation and no observations | Manual test record |
| Consent accepted | Settings button becomes available; no automatic service activation | Screenshot and interaction notes |
| Service enabled manually | PoC status reports service active | Device/OS version and screenshot |
| Chrome enters foreground | Local counter increments after refresh | Counter before/after and device info |
| Different app enters foreground | Counter does not increment | Counter before/after |
| Chrome absent | Target displays unavailable; no substitute package scan | Device/OS version |
| Service disabled/revoked | Status becomes inactive; no further observations | Settings and PoC screenshots |
| Home/Back/Settings/uninstall | All controls work normally; nothing is intercepted | Manual test notes |
| Reboot / battery saver / force-stop / update | Behavior is recorded; no fallback enforcement | Device matrix, notes/screenshots |

Test across a small but representative matrix (e.g. Pixel/AOSP-like, Samsung, and one additional OEM) and the oldest/newest Android versions the product intends to support. Do not claim coverage until the tests have actually been run.

## 7. Gate 0 exit criteria

The detection sub-gate is successful only when:

1. The service observes the explicit test package reliably on the physical-device matrix.
2. Only the declared event type and package name are used.
3. No screen content or unrelated package is collected.
4. Disable/revoke/force-stop/reboot produce a safe observation-only state.
5. The disclosure/consent flow and user-control paths are demonstrated.

The full blocker Gate 0 remains CONDITIONAL until the proposed intervention mechanism and Google Play policy pathway are separately assessed. The current PoC does not attempt an intervention and therefore cannot justify production implementation.

## 8. Intervention remains a separate decision

Do not add an overlay, modal surface, background-launched Activity, or target-app restriction based only on a successful event-detection test.

The separate [intervention design options](04-intervention-design-options.md) document compares a service-owned `TYPE_ACCESSIBILITY_OVERLAY`, a notification/reminder fallback, and a background-launched Activity (rejected as the primary path). It specifies the candidate state machine, escape paths, policy/legal review, and Stage 2 acceptance criteria.

**Current decision:** no intervention UI has been selected or implemented. Detection-only remains the only implemented PoC. If the policy path or physical-device behavior does not support an intervention, use the reminder/commitment fallback only after Product Owner approval; do not silently redefine it as blocking.

## 9. Official references

- Android AccessibilityService: https://developer.android.com/guide/topics/ui/accessibility/service
- Android AccessibilityServiceInfo: https://developer.android.com/reference/android/accessibilityservice/AccessibilityServiceInfo
- Google Play AccessibilityService policy: https://support.google.com/googleplay/android-developer/answer/10964491
- Google Play sensitive API policy: https://support.google.com/googleplay/android-developer/answer/16558241
- Android background activity launch restrictions: https://developer.android.com/guide/components/activities/secure-bal
