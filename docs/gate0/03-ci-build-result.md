# Gate 0 — CI build result

**Workflow:** Gate 0 Android blocker PoC  
**Result:** SUCCESS  
**Run:** [GitHub Actions run 49533185372](https://github.com/fsoeltonicode/quran_wall/actions/runs/49533185372)  
**Branch:** codex/gate0-android-blocker-poc  
**Head commit tested:** 526b1fa8757167b2755a0c502e495aa9729bb2f4

## Completed by CI

- JDK 17 setup — success.
- Android SDK command-line tools setup — success.
- Android SDK packages platform-tools, android-36, and build-tools 36.0.0 — success.
- Gradle 8.13 setup — success.
- Gradle task :app:testDebugUnitTest — success.
- Gradle task :app:assembleDebug — success.
- Debug APK artifact upload — success.

Gradle reported **BUILD SUCCESSFUL** for the unit-test and debug-assembly tasks. This is CI build evidence only; it is not physical-device, OEM, AccessibilityService policy, or production-blocker evidence.

## Debug APK artifact

- Artifact name: quran-wall-gate0-poc-debug-apk
- Artifact ID: 16877410945
- Artifact archive size: 855,581 bytes
- SHA-256 digest reported for the artifact archive: 8b349ac301aff3628ca964c5ce7f1787be1772ab0e0b1dbe19d65c4d5199b528
- Expires: 22 December 2026 at 11:51 UTC

Download it from the **Artifacts** section of the linked GitHub Actions run. The APK is generated at poc/android-blocker/app/build/outputs/apk/debug/app-debug.apk inside the uploaded artifact.

## What remains unverified

- Installation and execution on a physical Android device.
- Chrome foreground event delivery and event filtering on target devices.
- Disable/revoke, reboot, force-stop, battery saver, OEM service lifecycle, and update behavior.
- AccessibilityService policy suitability and final Google Play declaration/review.
- Any intervention UI or real application blocking. The current PoC intentionally does not block anything.
