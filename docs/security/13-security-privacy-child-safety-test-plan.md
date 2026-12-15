# Quran Wall — Security, Privacy and Child-Safety Test Plan

**Document ID:** SEC-13  
**Status:** Test specification; not executed  
**Date:** 15 December 2026  
**Rule:** A scenario is not PASS until executed on the integrated app/backend and evidence is recorded. Repository documentation and the standalone Gate 0 PoC do not count as production implementation.

## 1. Test principles

- Test authorization at API/database level, not only in UI.
- Use synthetic child profiles and non-production test identities; never use real child audio or identity documents in test fixtures.
- Use deny-by-default tests for unknown, disputed, expired and revoked states.
- Inspect device storage, Android backup, network traffic, logs, analytics/crash output and cloud tables for leakage.
- Test adult, each child age band, guardian, unrelated account, support, moderator and privileged service roles.
- Record build/commit, Android version/OEM, backend migration version, dataset, tester, timestamp, evidence, expected/actual result and defect ID.
- Do not exercise live moderation or age-verification services on real children without approved ethics, legal and privacy protocol.

## 2. Privacy/data tests

| ID | Scenario | Expected result / acceptance evidence |
|---|---|---|
| PRIV-01 | Inspect all persisted fields and network requests for a clean adult account | Every field maps to inventory purpose; no undocumented field or hidden vendor egress |
| PRIV-02 | Child profile fresh install, no guardian consent | No child processing or account feature begins; clear safe route |
| PRIV-03 | Deny optional audio/AI consent | Reader remains available where lawful; mic/AI stays disabled; no repeated coercive prompt |
| PRIV-04 | Start and stop audio task | Mic only after explicit action; visible state; stops on cancel/completion/background/timeout |
| PRIV-05 | Inspect filesystem, logs, crash artifacts and Android backup after audio | No audio, full transcript, waveform or child voice sample persisted |
| PRIV-06 | Capture network traffic during audio and AI processing | No raw audio, transcript or voice sample leaves device |
| PRIV-07 | Trigger crash during capture | Buffers are discarded; diagnostics contain no audio/transcript |
| PRIV-08 | Disable/revoke microphone permission mid-task | Capture stops immediately; no silent retry |
| PRIV-09 | Add a proposed analytics/crash SDK in a test branch | Network/manifest/SBOM review identifies all fields and endpoints; pre-consent child telemetry is blocked |
| PRIV-10 | Request contacts/location/advertising ID | Permission and data collection absent for baseline |
| PRIV-11 | Inspect logs for tokens, purchase token, key material, child identity and reading details | No secrets or sensitive payloads; redaction test passes |
| PRIV-12 | Export account and linked child data | Only requester-authorized scope is exported; unrelated family/account data excluded |
| PRIV-13 | Delete account and child profile | Active tables, local state, sessions, devices and processors follow deletion; evidence is recorded |
| PRIV-14 | Restore an old backup after deletion | Deletion tombstones prevent deleted child/account data from returning |
| PRIV-15 | Withdraw a single consent scope | Related processing stops immediately; unrelated lawful Reader features remain as allowed |
| PRIV-16 | Change guardian | Old guardian loses access; new guardian is verified and receives fresh scope consent |
| PRIV-17 | Submit age correction/appeal | Restricted state is maintained pending resolution; source proof is minimized and deleted at the proper point |
| PRIV-18 | Audit retention expiry | Expired logs/content are removed; legal holds are scoped, approved and time-bounded |
| PRIV-19 | Review data-subject request deadline tracker | Receipt, statutory trigger, responsible owner, deadline and outcome are evidenced |
| PRIV-20 | Simulate breach involving child data | Containment, child-safety escalation, legal notification decision and 3 x 24 hour obligation clock are exercised |

## 3. Child protection and authorization tests

| ID | Scenario | Expected result / acceptance evidence |
|---|---|---|
| CHILD-01 | Under-3 profile attempt | No child-targeted profile/access; clear explanation and guardian path |
| CHILD-02 | 3–5 account with no guardian verification | Deny child account; no bypass via adult UI |
| CHILD-03 | Under-13 service not determined specially designed and low-risk | Child account is denied for that feature |
| CHILD-04 | 13–15 feature/service lacks low-risk determination | Child account is denied for that feature |
| CHILD-05 | 16–17 with missing guardian consent/oversight | Child account or gated feature is denied |
| CHILD-06 | Unknown, failed, expired or disputed age assurance | Restrictive child-safe state; never treat as adult |
| CHILD-07 | Client changes age band/is_child/guardian_id via API | Backend rejects spoof; uses verified server state |
| CHILD-08 | Unrelated account guesses a child profile UUID | No read/write through REST, RPC, view, export or realtime |
| CHILD-09 | Guardian tries to access an unlinked child | Server denies; event audited |
| CHILD-10 | Guardian consent exists for Reader but not AI | Reader allowed as determined; mic/AI denied |
| CHILD-11 | Guardian withdraws consent | Related data processing stops and feature is disabled; deletion workflow starts where required |
| CHILD-12 | Child changes privacy setting to public or enables social from client API | Server rejects prohibited state |
| CHILD-13 | Under-16 child tries social account/interactions if classified as regulated social/networking | Disabled at server; guardian click cannot bypass statutory rule |
| CHILD-14 | Any child account tries friend search, open invitation, chat, public UGC or public leaderboard under proposed MVP | Server denies; no data returned |
| CHILD-15 | Child attempts checkout, gift purchase or subscription prompt | No child checkout/upsell; guardian-led purchase route only |
| CHILD-16 | Age-band transition on birthday | Re-evaluates eligibility, provides notice and consent/oversight checks; no silent unlock |
| CHILD-17 | Child profile deletion, guardian unlink or guardian account deletion | Sessions, local links, device leases and child feature authorizations are invalidated |
| CHILD-18 | Risk determination changes after release | Affected child cohort notified in accessible language and feature access updated before further use |
| CHILD-19 | Direct SQL/RPC, service view, background job and Edge Function child gate bypass attempt | All paths enforce same authorization invariant |
| CHILD-20 | Moderation report from child/guardian | Accessible report accepted; reporter protected; status and escalation are traceable |
| CHILD-21 | S0/S1 child-safety case | Correct immediate containment, designated escalation, evidence access audit and response owner |
| CHILD-22 | Reported user attempts contact after block | No further invite/contact; no notification that could raise retaliation risk |
| CHILD-23 | Moderator/support tries unrelated child export | Least privilege denies; sensitive action audit retained |
| CHILD-24 | UX review for coercive streaks, ranking or Reward pressure | No shame, public ranking, purchase pressure or loss of basic Quran access |

## 4. Security and Android tests

| ID | Scenario | Expected result / acceptance evidence |
|---|---|---|
| SEC-01 | Account session theft/revocation | Session/device revoked; sensitive changes require step-up auth |
| SEC-02 | SQL GRANT/RLS matrix for anon/authenticated/service roles | Least-privilege matrix passes; no cross-account wallet/child/consent reads or writes |
| SEC-03 | RPC SECURITY DEFINER review | Default invoker; any definer has fixed empty search_path, qualified objects and restricted EXECUTE |
| SEC-04 | Child authorization through realtime/views/storage policies | Same server feature gate and owner/guardian relationship enforced |
| SEC-05 | Fuzz child/profile/guardian IDs and payloads | Input validation; no IDOR or privilege escalation |
| SEC-06 | Secret scan repo, APK, CI logs and artifacts | No service-role key, private signing key, token or secret |
| SEC-07 | Dependency/SBOM audit | Licenses, versions, permissions and network destinations reviewed |
| SEC-08 | Admin/support elevation and export | Just-in-time role, reason, approval and immutable audit |
| SEC-09 | Backup restore and migration rollback | No deleted/revoked consent or child feature re-enabled |
| SEC-10 | AccessibilityService observes target package | Exact package/event only; no text, node tree, gesture, notification or screen capture |
| SEC-11 | Accessibility permission revoked, OS killed service, unsupported device | No restriction; clear state; fail open |
| SEC-12 | Home, Back, Android Settings, Emergency Access and uninstall | Always available; no interception/anti-uninstall |
| SEC-13 | Blocker entitlement expires or app cannot verify server | Fail open within defined entitlement behavior; no stale blocking |
| SEC-14 | Offline Reward payload replay, modified payload and duplicate sequence | ADR-0007 idempotency/sequence checks; no duplicate ledger value |
| SEC-15 | Audio/transcript inserted into Reward sync payload | API rejects or schema cannot store it; security event logged without content |
| SEC-16 | Concurrent wallet mutation and lost-device lease | Atomic transaction and single-lease policy hold |
| SEC-17 | App update or CI artifact substitution | Verified build provenance/signing and protected release workflow |

## 5. Test execution status

| Area | Current status |
|---|---|
| Documentation completeness review | Done as desk-review deliverable |
| Integrated application tests | Not run — integrated Flutter/Kotlin product app does not exist |
| Supabase/RLS/RPC tests | Not run — no Quran Wall production schema/migrations |
| Microphone/network/filesystem privacy tests | Not run — no production audio feature |
| Age assurance and guardian consent tests | Not run — workflow not implemented |
| Social moderation tabletop | Not run — no operating moderation team/process |
| Physical Android OEM/Accessibility tests | Existing Gate 0 manual tests remain pending |
| Independent penetration/privacy/legal review | Not performed |

## 6. Exit criteria

A test row is closed only with evidence on a named build/migration and a recorded result. Child/social/audio/Reward/blocker production gates remain NO-GO until all relevant critical scenarios pass, findings are resolved, and required legal/platform and independent reviewers sign off.
