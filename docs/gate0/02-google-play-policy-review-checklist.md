# Gate 0 — AccessibilityService policy review checklist

**Status:** Preparation checklist only. Not submitted to Google Play and not an approval.

## PoC implementation facts to verify

- [ ] The service is not declared or marketed as an accessibility tool.
- [ ] isAccessibilityTool is not set to true.
- [ ] The PoC processes only TYPE_WINDOW_STATE_CHANGED.
- [ ] The service configuration is limited to the one declared test package.
- [ ] canRetrieveWindowContent is false.
- [ ] The implementation does not read event text, window source, hierarchy, screenshots, notifications, audio, or keyboard data.
- [ ] The implementation does not perform gestures, clicks, autonomous actions, or settings changes.
- [ ] No overlay or background Activity launch is used in the detection-only PoC.
- [ ] The service can be declined, disabled, revoked, and uninstalled normally.
- [ ] No target app is blocked in this PoC.
- [ ] No sensitive observation is uploaded to a backend.

## Final product review still required

- [ ] Reassess the exact production use case and whether it meets Android intended-use expectations.
- [ ] Determine whether the proposed intervention type is allowed and technically reliable.
- [ ] Finalize prominent in-app disclosure that is separate from normal permission prompts and explains data accessed and purpose.
- [ ] Record affirmative consent and a clear decline path.
- [ ] Prepare the Play Console AccessibilityService declaration and demo materials.
- [ ] Prepare accurate privacy policy and Data Safety disclosures for the complete product.
- [ ] Obtain legal/privacy review of the final event collection and retention model.
- [ ] Re-check current Play policy at the time of submission.

## Decision rule

A completed checklist is preparation evidence, not approval. If Google Play policy review or the physical-device tests do not support the chosen design, do not ship AccessibilityService blocking. Reassess the product and use a lower-risk reminder/commitment fallback rather than bypassing platform controls.

## Official references

- Google Play AccessibilityService policy: https://support.google.com/googleplay/android-developer/answer/10964491
- Google Play sensitive API policy: https://support.google.com/googleplay/android-developer/answer/16558241
- Android AccessibilityService guide: https://developer.android.com/guide/topics/ui/accessibility/service
