# ADR-0002: AccessibilityService remains a gated best-effort blocker PoC

**Date:** 15 December 2026  
**Status:** Accepted for Gate 0 detection-only PoC; intervention and production approval remain pending

## Context

The consumer blocker requires detecting when selected target apps become foregrounded. AccessibilityService can emit UI events, but it is a sensitive capability intended primarily for assistive tooling. Google Play imposes disclosure, affirmative-consent, declaration, and automation restrictions for apps that are not accessibility tools.

## Decision

- Keep AccessibilityService as the primary PoC candidate, not a production-approved mechanism.
- The first implemented increment is detection-only: one explicitly declared test package (com.android.chrome), TYPE_WINDOW_STATE_CHANGED only, and packageName only. No overlay, background Activity launch, target-app restriction, or intervention is included.
- Quran Wall must not declare itself as an accessibility tool or set isAccessibilityTool=true.
- Request only the minimum event types and only selected package targets through packageNames where supported.
- Do not retrieve window hierarchy/text if package foreground detection is sufficient.
- Evaluate TYPE_ACCESSIBILITY_OVERLAY for service-owned intervention UI. Do not equate it with SYSTEM_ALERT_WINDOW or request TYPE_APPLICATION_OVERLAY access without separate evidence and policy review.
- UsageStatsManager is for diagnostic/statistical reconciliation only; not a real-time blocking fallback.
- Do not use gestures/click automation, change Android settings, evade OS controls, hide the service, resist uninstall, or obstruct Emergency Access.
- Provide prominent disclosure, affirmative consent, Play Console declaration/demo materials, accurate privacy disclosures, and a graceful decline/revoke flow.

## Options considered

1. AccessibilityService with narrow user-defined event rules.
2. UsageStatsManager-only blocking.
3. Broad package inventory plus overlay access.
4. Managed-device DevicePolicyManager/Lock Task.
5. Reminder-only fallback.

Only option 1 is a viable PoC candidate for the consumer use case. Option 5 remains a lower-risk product fallback if policy/technical gates fail.

## Consequences

- This detection-only increment does not block or interfere with the target app.
- Any future intervention is a separate Gate 0 sub-gate and must be assessed for Android behavior, user-dismissible controls, policy acceptance, and fail-open before implementation.
- Blocking, if ever approved, is best effort and cannot be advertised as bypass-proof.
- Play policy acceptance is not guaranteed by this ADR.
- If the policy declaration/review fails or OEM tests are unacceptable, the app must not ship AccessibilityService blocking in production.
- Fail-open and Emergency Access remain mandatory.

## Validation / acceptance criteria

- Detection sub-gate: unit tests verify exact package/event filtering; the service requests only TYPE_WINDOW_STATE_CHANGED for the single test package; canRetrieveWindowContent remains false; no screen contents are collected.
- Physical-device tests still required for foreground events, recents, deep links, notifications, split screen, PiP, service restart, reboot, force stop, permission revocation, and OEM battery controls.
- User can decline consent, disable/revoke the service in Android Settings, use Home/Back/Settings, and uninstall. The current PoC never blocks, so fail-open is inherent.
- Separate intervention sub-gate: written policy assessment, proposed UI type, Play Console declaration/demo, device tests, and verified user escape paths before any intervention is considered.

## References

- [Android accessibility service](https://developer.android.com/guide/topics/ui/accessibility/service)
- [Google Play AccessibilityService policy](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en)
- [Google Play sensitive API policy](https://support.google.com/googleplay/android-developer/answer/16558241?hl=en)
- [AccessibilityWindowInfo](https://developer.android.com/reference/android/view/accessibility/AccessibilityWindowInfo)
- [UsageStatsManager](https://developer.android.com/reference/android/app/usage/UsageStatsManager)
