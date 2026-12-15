# Gate 0 — Manual device test plan

**Status:** Test procedure drafted; no physical-device results recorded yet.  
**Build under test:** Quran Wall Gate 0 detection-only PoC debug APK.

## Preconditions

- Use a test Android device, not a production-managed or emergency-critical device.
- Chrome must be installed for the single fixed test target.
- The PoC APK must be installed from the reviewed branch/CI artifact.
- Record device model, Android version/build, security patch, and OEM software version.
- Record any other Accessibility services enabled during the test.

## Test cases

| ID | Steps | Expected result | Result |
|---|---|---|---|
| G0-01 | Fresh install; do not tick consent | Settings button disabled; no service navigation | Not run |
| G0-02 | Leave disclosure unchecked | No Accessibility Settings navigation | Not run |
| G0-03 | Tick affirmative consent | Settings button enabled; service remains off until manually enabled in Settings | Not run |
| G0-04 | Tap Settings button and manually enable the named service | PoC reports service active on return | Not run |
| G0-05 | Open Chrome, return to PoC, refresh | Local count increases | Not run |
| G0-06 | Open an unrelated app, return and refresh | Count does not increase for unrelated package | Not run |
| G0-07 | Disable the service in Android Settings | PoC reports inactive; subsequent events are not counted | Not run |
| G0-08 | Revoke service while PoC is backgrounded | No restriction; status becomes inactive when UI refreshes | Not run |
| G0-09 | Use Home, Back, notification shade, Settings, and recents | All controls work normally; PoC never covers or intercepts them | Not run |
| G0-10 | Reboot with service previously enabled | Record whether Android restores the service; if uncertain/off, PoC remains non-enforcing | Not run |
| G0-11 | Enable battery saver / OEM background restrictions | Record event delivery and service state; no attempt to bypass OS controls | Not run |
| G0-12 | Force stop the PoC from Android Settings | Service stops; no target restriction exists | Not run |
| G0-13 | Uninstall the PoC | Uninstall completes normally | Not run |
| G0-14 | Reset local observations | Counter resets; no server calls occur | Not run |

## Evidence template

For each device, capture:
- device/OEM/model;
- Android version and build fingerprint;
- test ID;
- steps performed;
- expected and actual outcome;
- screenshot or screen recording where helpful;
- whether the service had to be re-enabled manually;
- any unexpected OS dialog, delay, missed/duplicate event, or crash.

Never include private messages, screen text, notification content, or other app data in test evidence.

## Exit criteria

Detection is only considered technically repeatable after each required case has an observed result on the agreed device matrix. A passing unit test or CI build is not evidence of physical-device service behavior. Production blocker approval additionally requires a separate intervention design and policy/legal review.
