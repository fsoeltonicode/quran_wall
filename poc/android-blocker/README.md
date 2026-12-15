# Gate 0 — Android foreground-detection PoC

This is a standalone, detection-only Android PoC. It is deliberately not a production blocker.

## What it proves

- A user can read an in-app disclosure and affirmatively opt in before opening Android Accessibility Settings.
- The service requests only window-state-change events for one explicitly selected test package: com.android.chrome.
- Kotlin checks only the event type and package name.
- The app shows a local observation counter and does not upload telemetry.

## What it does not do

- It does not block, close, pause, or otherwise interfere with Chrome or any other app.
- It does not display an overlay or launch an Activity over another app.
- It does not read screen text, window hierarchy, notifications, screenshots, audio, or keyboard input.
- It does not use gestures, clicks, SYSTEM_ALERT_WINDOW, QUERY_ALL_PACKAGES, UsageStatsManager, or network permissions.
- It is not evidence of Google Play policy acceptance or production blocker feasibility.

## Build

The project uses Android Gradle Plugin 8.11.1, Kotlin Gradle Plugin 2.2.21, Gradle 8.13, JDK 17, compile/target SDK 36, and min SDK 24.

From this directory, run:

    gradle :app:testDebugUnitTest :app:assembleDebug

The debug APK is written to:

    app/build/outputs/apk/debug/app-debug.apk

## Manual device test

1. Install the debug APK on a test Android device that has Chrome installed.
2. Open the app and read the full disclosure.
3. Leave the consent checkbox unchecked and confirm that the app does not open Accessibility Settings.
4. Check the consent box and tap “Buka Pengaturan Aksesibilitas”.
5. In Android Settings, enable “Gate 0 package observer (test only)”.
6. Return to the PoC app and confirm the service shows as active.
7. Open Chrome, then return to the PoC app and tap “Perbarui status”.
8. Confirm the local event count increases. Open a different app and confirm its package is not counted.
9. Disable the service in Android Settings. Confirm the service becomes inactive and no further observations are recorded.
10. Use Home, Back, Android Settings, and uninstall paths normally. Nothing should intercept or obstruct them.

If Chrome is not installed, the test target is unavailable on that device. Do not replace it with a broad package query. Any new test package must be explicitly reviewed and added to both the manifest query and service allowlist.

## Evidence still required

- Physical-device and OEM lifecycle test results.
- Reboot, force-stop, app-update, battery-saver, service-revocation, and app-switching results.
- Written AccessibilityService/Google Play policy assessment against the actual product flow.
- A separate design decision for any future intervention UI. This PoC intentionally has none.
