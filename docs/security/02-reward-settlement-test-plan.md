# Quran Reward — Security Verification and Settlement Test Plan

**Status:** Acceptance plan; tests not yet executed against a product app or Supabase schema  
**Date:** 15 December 2026  
**Companion:** `docs/security/00-reward-offline-threat-model.md` and `01-offline-reward-transaction-contract.md`

## 1. Release rule

Offline Reward spending remains **NO-GO for production** until the mobile implementation, Supabase migration/RPC/RLS tests, API signature verification, and real-device offline/reboot/lost-device tests all pass. This document is a test specification, not evidence that those tests have run.

A test suite is acceptable only when it proves both positive and negative behavior. A UI showing the correct balance is not evidence that the database prevents replay, concurrency or cross-account access.

## 2. Domain invariants to assert after every transition

- Server balance is an integer and always satisfies `0 <= balance_seconds <= 7200`.
- A single accepted grant satisfies `0 < amount_seconds <= 1800`.
- For one lease, gross accepted grants never exceed 7,200 seconds; gross accepted spends never exceed the signed spend budget (lease-start confirmed balance + 7,200 seconds, maximum 14,400 seconds). Spend beyond the opening confirmed balance is never more than 7,200 seconds.
- The server-replayed balance at each event sequence is sufficient for each accepted spend and never becomes negative.
- One eligible activity creates at most one accepted grant.
- One event/idempotency key changes the ledger at most once.
- At most one active/unresolved lease exists per account.
- Lease authority never exceeds 24 hours and never exceeds verified Premium offline expiry.
- Lease expiry is not reward expiry; confirmed unused reward minutes remain.
- Pending events do not alter the server-confirmed balance.
- A structural journal failure prevents later sequences from committing.
- A rejection or correction never deletes historical event/ledger records.

## 3. Unit/property test matrix

| ID | Scenario | Expected result |
|---|---|---|
| U-01 | Grant 1,800 seconds with capacity available | One pending local grant; server accepts once after valid settlement |
| U-02 | Grant 1,801 seconds or negative/fractional seconds | Reject; no wallet mutation |
| U-03 | Grant that would make balance 7,201 seconds | Cap applied transparently or reject according to disclosed remainder rule; invariant preserved |
| U-04 | Wallet exactly 7,200 seconds | Additional grant is held; user may continue activity |
| U-05 | Two events for one `activity_id` | One grant maximum; second is duplicate/conflict |
| U-06 | `UNCERTAIN`, `RETRY`, `ERROR`, unsupported model version | No grant |
| U-07 | Explicit `SELF_CONFIRMED` manual path | Recorded as self-attested; never labelled AI-verified |
| U-08 | AI result from non-approved production model version | No production grant |
| U-09 | Cumulative offline grant budget reaches 7,200 seconds | Next offline grant is held/rejected; spend does not reset grant budget |
| U-10 | Cumulative offline spend reaches opening confirmed balance + 7,200 seconds | No additional offline spend; unbacked spend exposure never exceeds 7,200 seconds |
| U-11 | Spend exceeds local/server available balance | No negative balance; `INSUFFICIENT_BALANCE` or `UNBACKED_SPEND` |
| U-12 | Two target apps visible in multi-window simultaneously | Shared timer decrements once, not once per app |
| U-13 | Target goes background / session stops | Spend clock stops; unmeasured time is not guessed |
| U-14 | Same event ID and same canonical payload retried | Same prior result; no second ledger row |
| U-15 | Same idempotency key with changed payload | `IDEMPOTENCY_CONFLICT`; hold/review; no second mutation |
| U-16 | Same lease sequence with a different event ID | `SEQUENCE_CONFLICT`; no later sequence committed |
| U-17 | Batch contains a sequence gap or wrong previous hash | Batch not advanced beyond last contiguous accepted sequence |
| U-18 | Event arrives out of order | Buffer/retry or reject the gap; never settle later event first |
| U-19 | Network fails after database commit but before client receives response | Retry returns original commit result; no duplicate balance mutation |
| U-20 | Lease replay from another account/device | Reject binding; record risk incident |
| U-21 | Lease expiry changed in client payload | Signature mismatch / server expiry controls; reject |
| U-22 | Wall clock moved backward or forward | Does not extend or accelerate lease; monotonic interval rule applies |
| U-23 | Reboot while offline | New offline grants/spends stop; fail-open; pre-reboot journal preserved for sync |
| U-24 | App process killed without OS reboot | Journal remains durable; no duplicate spend on restart |
| U-25 | Offline Premium expiry is earlier than reward lease expiry | Reward lease ends at Premium expiry |
| U-26 | Lease is revoked after loss/compromise report while device offline | Server marks REVOKED_PENDING then HELD_REVIEW; un-settled events held for manual review; reservation retained through expiry + grace; no second lease |
| U-27 | Lost device does not return by deadline | Orphan closed; confirmed balance preserved; later upload rejected |
| U-28 | Lost/compromised device returns within settlement grace | Original events undergo signature/order/policy validation and remain held until reviewer explicitly resolves them |
| U-29 | New device requests lease while old lease unresolved | `ACCOUNT_LEASE_CONFLICT`; no second reservation |
| U-30 | New lease requested before original 24h issuance window ends | Denied; early sync does not reset budgets |
| U-31 | Structurally valid grant rejected, followed by spend funded by confirmed balance | Replay continues; confirmed funds can still cover spend |
| U-32 | Spend funded only by a rejected provisional grant | `UNBACKED_SPEND`; wallet never negative; review incident created |
| U-33 | Manual correction approved | New adjustment/reversal row; prior ledger row unchanged |
| U-34 | Reward lease expires | Offline blocker fails open; confirmed reward balance does not expire |
| U-35 | Audio/transcript fields accidentally added to outbox | Schema/API allowlist rejects; privacy test fails |
| U-36 | Multiple concurrent spends racing against one balance | Wallet-control row lock serializes; no overspend or lost update |
| U-37 | HELD_REVIEW reaches settlement deadline without reviewer decision | Close as ORPHANED_CLOSED; unresolved events receive no credit and remain auditable; release guard; reject later lease uploads |
| U-38 | Client uploads an event created after local lease deadline but within the 72-hour sync grace | Reject/hold; grace permits sync only and never extends grant/spend authority |

Property-based testing must generate random event sequences, retries, duplicated IDs, out-of-order batches, grants, spends, and lease transitions. After every accepted/rejected operation, assert every invariant in section 2. Include a deterministic seed for every failing generated case.

## 4. Database, API and authorization tests

| ID | Principal / attack | Expected result |
|---|---|---|
| DB-01 | `anon` selects wallet/ledger/lease tables | Permission denied / no rows |
| DB-02 | `authenticated` directly INSERTs/UPDATEs/DELETEs ledger or wallet | Permission denied |
| DB-03 | User A requests User B wallet summary | No access; owner derived from Auth subject |
| DB-04 | User A supplies User B `account_id` in JSON | Ignored or rejected; never changes tenant context |
| DB-05 | Direct execution of internal settlement RPC by anon/authenticated | Permission denied |
| DB-06 | Edge Function uses server credential but receives invalid/missing user JWT | Reject before privileged database call |
| DB-07 | `user_metadata` forged with Premium/owner/device flags | No authorization effect |
| DB-08 | `SECURITY DEFINER` function with unqualified table name / mutable search path | Static migration review rejects |
| DB-09 | Function EXECUTE accidentally granted to `PUBLIC` | CI privilege audit fails |
| DB-10 | View exposes rows without owner predicate or security_invoker | CI RLS/view audit fails |
| DB-11 | service-role key searched in app source, assets, build logs or APK | Secret scan fails |
| DB-12 | User changes ledger row after insert | Immutable ledger privilege/trigger blocks update/delete |
| DB-13 | Transaction throws between ledger insert and wallet projection update | Whole transaction rolls back |
| DB-14 | Duplicate event arrives concurrently on two requests | Unique constraint and wallet-control row lock yield one mutation |
| DB-15 | Lease active/unresolved while another device attempts online grant/spend | Persistent active_lease_id guard rejects the other write; no long-lived DB lock is held |
| DB-16 | Lease settles and clears active_lease_id | Normal online wallet writes resume only after the settlement transaction commits |

Migrations must explicitly declare schema/table/function grants and RLS. Run Supabase database tests (pgTAP / `supabase test db`) and inspect function owner, security mode, search_path and EXECUTE grants. RLS and GRANT are tested separately.

## 5. Android/local-store tests

- Reward database is written only by Kotlin; Flutter receives read projections and typed commands through Pigeon.
- Database transaction writes event, local projection and outbox atomically; forced process kill at every boundary must not leave a partial state.
- Device private key is non-exportable from Android Keystore; public key registration is bound to the installation.
- Key rotation/reinstall produces a new device identity and does not resurrect a revoked lease.
- Reward database, lease secrets and private keys are excluded from device/cloud backup.
- Tampered database, missing event, duplicate event, invalid signature, and hash-chain corruption enter a clear degraded/held path; app does not invent a balance.
- Boot marker changes stop further offline reward operations. The app fails open and retains pre-reboot pending records.
- Battery saver, doze, process death, target foreground transitions, multi-window, force stop, permission revocation and OEM-specific lifecycle behavior are recorded separately.

## 6. Manual scenario tests

1. Issue one offline lease on Device A. Confirm Device B cannot obtain a lease or mutate the wallet.
2. On Device A, perform an eligible manual activity while offline and confirm the grant is labelled pending, then spend part of it on a target app.
3. Reconnect and sync. Confirm the server balance and activity history reconcile exactly once.
4. Simulate retry after lost response. Confirm no duplicate grant/spend.
5. Make an event structurally invalid in a debug/test build. Confirm the lease is held, no later sequence settles, and history is retained.
6. Let the lease expire while offline. Confirm no new reward write and the blocker fails open; existing confirmed reward is not deleted.
7. Reboot while the lease is active. Confirm no further offline grant/spend, fail-open, and preservation of pre-reboot pending events.
8. Simulate lost device. Confirm the second device sees unresolved status and cannot obtain offline authority; after the 72-hour test clock deadline, orphan closure preserves confirmed balance and rejects late events.
9. Verify the user can always use Emergency Access / disable blocker irrespective of pending settlement.

Use a controlled test clock in unit/integration tests. Do not change a production clock or rely on waiting 72 real hours to test state transitions.

## 7. CI and rollout gates

Before implementation can be marked complete:
- [ ] Reviewed Supabase migration and exact schema/grant/RLS matrix.
- [ ] All DB/API authorization tests pass.
- [ ] All unit/property and idempotency/concurrency tests pass.
- [ ] Signature, hash-chain and lease-time validation tests pass.
- [ ] Android local persistence/reboot/process-death tests pass on supported API levels.
- [ ] Physical-device test matrix covers at least one Pixel/AOSP-like device and two materially different OEM families before expansion.
- [ ] Lost-device, orphan, late-sync and manual-review runbooks are rehearsed.
- [ ] Privacy scan confirms no audio/transcript in reward sync/logs.
- [ ] Product Owner approves the visible pending/rejected/review experience and offline quotas.
- [ ] Feature flag remains OFF until the complete Gate 4 exit review is recorded.

Current repository evidence: none of the app, schema, SQL RPC, Edge Function, or database test implementation exists yet. Do not mark the Gate 4 code/test items complete based on this design.
