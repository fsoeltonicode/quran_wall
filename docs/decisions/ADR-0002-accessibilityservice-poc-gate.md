# ADR-0002: AccessibilityService remains a gated best-effort blocker PoC

**Date:** 15 December 2026  
**Status:** Proposed; PoC only, not production approval

## Context

The consumer blocker requires detecting when selected target apps become foregrounded. AccessibilityService can emit UI events, but it is a sensitive capability intended primarily for assistive tooling. Google Play imposes disclosure, affirmative-consent, declaration, and automation restrictions for apps that are not accessibility tools.

## Decision

- Keep AccessibilityService as the primary PoC candidate, not a production-approved mechanism.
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

- Blocking is best effort and cannot be advertised as bypass-proof.
- Play policy acceptance is not guaranteed by this ADR.
- If the policy declaration/review fails or OEM tests are unacceptable, the app must not ship AccessibilityService blocking in production.
- Fail-open and Emergency Access remain mandatory.

## Validation / acceptance criteria

- Written policy review and completed Play Console declaration requirements.
- Physical-device tests covering foreground events, recents, deep links, notification launches, split screen, PiP, service restart, reboot, permission revocation, OEM battery controls, and app updates.
- User can always disable service, reach Android Settings, use emergency access, and uninstall.
- Failure or uncertainty produces OFF/DEGRADED/UNSUPPORTED and fail-open behavior.

## References

- [Android accessibility service](https://developer.android.com/guide/topics/ui/accessibility/service)
- [Google Play AccessibilityService policy](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en)
- [Google Play sensitive API policy](https://support.google.com/googleplay/android-developer/answer/16558241?hl=en)
- [AccessibilityWindowInfo](https://developer.android.com/reference/android/view/accessibility/AccessibilityWindowInfo)
- [UsageStatsManager](https://developer.android.com/reference/android/app/usage/UsageStatsManager)
