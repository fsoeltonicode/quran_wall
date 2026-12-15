# Project Status

**As of:** 15 December 2026  
**Current milestone:** Gate 0 — Android foreground-detection PoC  
**Overall state:** A standalone Kotlin detection-only PoC is implemented. GitHub Actions run 49533185372 passed unit-test and debug APK assembly tasks and uploaded an APK artifact. Physical-device/OEM testing and policy assessment remain pending. Product Vision v1.1 and Technical Feasibility v1.1 are merged to main; Tilawa v3 Lite is the approved primary AI PoC candidate. The offline Reward security model and its parameters (7,200-second provisional grant budget, spend ceiling of lease-start confirmed balance + 7,200 seconds, and 72-hour settlement grace) were approved by the Product Owner on 15 December 2026. PR #4 records the model; Gate 4 implementation and verification remain pending.

## Completed

- Product Vision v1.0 retained as historical baseline; Product Vision v1.1 is the current canonical product baseline.
- Technical Feasibility v1.1 aligned with Product Vision v1.1, including approved Tilawa v3 Lite PoC priority and Kotlin single-writer native state ownership.
- PR #1 merged to main: documentation, ADRs, and consolidated findings register.
- ADR-0002 updated to accept a detection-only Gate 0 PoC while keeping intervention and production approval pending.
- Offline Reward security proposal prepared on `codex/offline-reward-security`: ADR-0007, threat model, lease/transaction contract and detailed security test plan. It defines bounded provisional offline grant/spend quotas, exclusive account lease, atomic settlement, idempotency, lost-device/orphan recovery and unbacked-spend review. Quotas and recovery window approved by Product Owner on 15 December 2026; final pending/rejected/review UX and runtime implementation remain pending.
- Standalone Kotlin Android PoC added for one explicitly selected test package (com.android.chrome).
- PoC disclosure/consent screen, local observation counter, exact package/event filter, and four unit test cases added.
- GitHub Actions workflow ran successfully: :app:testDebugUnitTest and :app:assembleDebug completed; debug APK artifact uploaded (workflow run 49533185372).

## Not yet verified or implemented

- APK installation and manual test on a physical Android device.
- Foreground detection reliability across Android versions and OEM families.
- Service lifecycle behavior across reboot, force stop, battery restrictions, app updates, and permission revocation.
- Written AccessibilityService policy assessment and final Play Console declaration/demo.
- Any intervention UI or actual application blocking. The current PoC deliberately has none.
- Flutter application source and integrated product Android scaffold.
- Pigeon-generated Flutter–Kotlin bridge and production native service modules.
- Supabase schema/migrations and backend functions.
- Offline Reward mobile ledger, Supabase migrations/RPCs/RLS/grants, transactional outbox, device key/lease verification and settlement runtime.
- Execution of the Reward security test plan (property, replay, concurrency, RLS, reboot, lost-device, late-sync and device/OEM cases).
- Tilawa v3 model integration and independent device benchmark.
- Google Play Billing integration.
- Child age assurance / guardian workflow and operational Social moderation.

## Privacy, threat model and child safety — review branch

- SEC-10 system threat model, SEC-11 privacy/data inventory, SEC-12 simplified child safety/task status rules, SEC-13 45-scenario test plan, SEC-14 lean feature assessment, SEC-15 minimal task data contract, and ADR-0008 have been drafted on `codex/privacy-child-safety`.
- The package is a source-based engineering design review. It is not an external security audit, legal opinion, DPIA sign-off, or evidence of regulator risk-profile determination.
- Product Owner direction recorded: task sharing exposes only fixed task label plus BELUM SELESAI/SELESAI to authorized participants; audio, transcript, score, detailed reading history, chat and public activity are excluded. No blanket under-18 ban is proposed for this limited feature.
- Indonesian counsel must validate the limited task flow, age/guardian conditions and the applicable child-risk self-assessment/reporting process before child access.
- No production age assurance, guardian workflow, consent record, privacy center, deletion process or task report/block implementation exists yet. The limited task feature does not require a chat/content-moderation stack unless its scope expands.
- The 45 SEC-13 scenarios have not been executed: the integrated app/backend and production schemas do not exist. Existing Gate 0 device tests remain pending separately.

## Gate 0 — next actions

1. Download the debug APK artifact from [GitHub Actions run 49533185372](https://github.com/fsoeltonicode/quran_wall/actions/runs/49533185372).
2. Install it on physical devices with Chrome present and execute the manual test plan in docs/gate0/01-manual-device-test-plan.md.
3. Record device/OEM/version evidence for detection, disable/revoke, Home/Back/Settings, reboot, force stop, and battery behavior.
4. Complete a written policy/privacy assessment of the actual service configuration and disclosure. The checklist is preparation only, not Google Play approval.
5. Decide whether the detection result is reliable enough to justify a separate intervention design. Any overlay/intervention is a new sub-gate; do not add it by assumption.
6. Record Gate 0 as GO / CONDITIONAL GO / NO-GO. If the policy or technical pathway is unacceptable, use the reminder/commitment fallback.
7. Proceed to M1 Flutter/Kotlin product scaffold only after the relevant Gate 0 decision.

No production blocker, offline wallet spending, subscription, AI scoring, social, or child-account feature should be presented as complete until its defined proof/policy gates pass. The Reward design proposal does not itself close Gate 4: offline spending remains NO-GO for production until the backend/mobile implementation is completed, the final pending/rejected/review UX is approved, and the security/device test plan passes.
