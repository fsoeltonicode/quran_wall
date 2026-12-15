# ADR-0007: Bounded offline Reward authority and atomic settlement

**Date:** 15 December 2026  
**Status:** Approved security architecture and offline policy parameters; implementation and production release remain gated  
**Decision owner:** Product Owner (policy parameters approved 15 December 2026)  
**Related:** Product Vision v1.1; Technical Feasibility v1.1 §§10.2, 13 Gate 4, 19.4–19.5; ADR-0003; ADR-0006; Findings F-04, F-05 and F-10

## Context

The product baseline permits immediate offline Reward grant and spend while Premium offline entitlement is valid. Existing constraints are a shared 7,200-second wallet cap, a maximum 1,800-second grant per eligible activity, no Reward expiry, a maximum 24-hour offline entitlement cache and one active offline device per account.

ADR-0003 correctly required a reserved spending authority, bounded liability and lost-device settlement, but left the numbers and behavior unresolved. A client-controlled device cannot cryptographically prove that Quran recitation occurred, that local logs are honest, or that an event was created before lease expiry. A signed event, Android Keystore key, monotonic clock and Play Integrity verdict are supporting signals, not proof of religious activity.

## Decision

### 1. Authority and ownership

- PostgreSQL server ledger is the sole authority for confirmed Reward balance.
- Kotlin is the sole local writer for native Reward state, local projection, lease, append-only journal and outbox. Flutter is reader/command client through Pigeon and must not maintain a second writable wallet.
- Pending events are provisional until the server settles them. Client balance, `balance_after`, client revision, wall clock and self-reported event timestamps are never accepted as the server balance.
- Premium entitlement and Reward wallet remain separate ledgers and state machines.

### 2. Offline liability limits (Product Owner-approved 15 December 2026)

The MVP lease applies these independent hard limits:

| Control | Ceiling |
|---|---:|
| Reward wallet balance at all times | 7,200 seconds |
| One eligible activity grant | 1,800 seconds |
| Cumulative provisional offline grants per lease | 7,200 seconds |
| Cumulative provisional offline spends per lease | Lease-start confirmed balance + 7,200 seconds; at most 14,400 seconds |
| Reward offline lease duration | 86,400 seconds maximum |
| Premium offline entitlement cache | 86,400 seconds maximum |
| Late settlement grace | 72 hours after lease expiry |

The offline grant budget is a gross cumulative quota of 7,200 seconds. The spend budget is fixed at lease issue as `lease_start_confirmed_balance + 7,200 seconds` (maximum 14,400 seconds). This lets a user spend the confirmed opening balance and then spend up to one additional wallet-cap worth of offline grants. If every provisional grant is later rejected, the maximum spend beyond the opening confirmed balance is still bounded at 7,200 seconds. These are security limits, not Reward expiry, cash value, or a global online earning limit. Unused minutes remain subject to the 7,200-second wallet cap and do not expire.

A single account may have only one active or unresolved offline Reward lease. All wallet writes from other devices are blocked while that lease is active or unresolved by a persistent active_lease_id guard on the wallet-control row. The guard is checked/set/cleared in short transactions; no database row lock is kept open for the offline lease. At most one lease issuance window is allowed per rolling 24 hours; early close or successful early sync does not reset the lease's offline budgets or issuance window.

### 3. Lease issue and time-bound authority

- The server issues the lease only after authenticated ownership, active Premium offline entitlement, device registration and no active/unresolved lease are verified.
- Lease expiry is the earliest of server issue time + 24 hours and Premium offline entitlement expiry.
- The lease is signed by the server and bound to account ID, installation/device ID, device public-key ID, starting wallet revision/balance, budgets, policy/model allowlist, sequence start, nonce and fixed settlement deadline. The reservation is a persistent wallet-control guard (for example, active_lease_id), not an upfront deduction from confirmed Reward balance. It is set and cleared in short database transactions; no database row lock remains open while the device is offline.
- The device verifies the server signature locally; the server verifies the same lease during settlement.
- Lease revocation is recorded server-side. The server must not pretend a disconnected device can be remotely stopped. Its cached offline authority remains a bounded residual risk until the lease expires.
- The client captures elapsedRealtime and a boot marker before requesting a lease. The signed server envelope contains server_issued_at and expires_at; local expiry is calculated conservatively from the request-start anchor so network latency shortens, never extends, the offline window. Lease expiry ends offline grant/spend authority. The 72-hour grace only permits synchronization/review of events whose local monotonic metadata claims they occurred inside the original lease window; it never permits new grants or spends. Because the device is user-controlled, the server cannot cryptographically prove offline event time and treats it as a bounded-risk signal. Lease expiry does not expire already-confirmed Reward minutes.

### 4. Event and transaction integrity

- Each event has a unique event ID, stable idempotency key, lease ID, device ID, contiguous sequence number, type, integer duration, source activity/session, policy/model version, boot marker, elapsed-realtime value, canonical payload hash, previous event hash and device signature.
- Same ID/key + same payload is idempotent. Same ID/key + changed payload, same sequence + different event, invalid signature or broken hash chain is a conflict/security incident.
- The local journal is append-only. It cannot use last-write-wins. Local event append, local projection update and outbox insert occur in one local database transaction.
- The server authenticates and verifies the device envelope, then applies the ordered batch in one PostgreSQL transaction. It locks the wallet-control row first and the lease row second, checks active_lease_id, uniqueness and budgets, replays each event against the server balance, inserts the ledger entry and updates its projection/revision atomically. Every wallet mutation, including online writes and admin adjustments, checks the persistent guard; no row lock is held open while the device is offline.
- A spend is accepted only if the replayed server balance can cover it. A local spend funded only by a later-rejected provisional grant is recorded as `UNBACKED_SPEND`; it never drives the server balance negative and does not silently debit unrelated/future confirmed Reward minutes.
- Server ledger rows are append-only. A correction is a new adjustment/reversal linked to the original, with actor, reason, timestamp and audit record.

### 5. Activity evidence and grant eligibility

- `SELF_CONFIRMED` is a separate user-attested manual/silent-reading route. It is never labelled AI verified.
- `UNCERTAIN`, `RETRY`, technical error, unsupported policy/model version and unfinished activity do not grant Reward.
- AI grants are disabled in production until an explicit production model/policy version is approved after the independent benchmark gate. Tilawa v3 Lite is currently a PoC candidate only.
- Device signatures, Keystore attestation, Play Integrity, monotonic timestamps and event hash chains are risk/consistency signals. None proves that recitation occurred.
- Reward sync includes minimal metadata only; no raw recitation audio or transcript.

### 6. Reboot, lost device and late settlement (approved recovery policy)

- Use `SystemClock.elapsedRealtime()` for within-boot interval measurement. Wall clock is display metadata, not a security timer.
- A changed or unavailable boot marker, inconsistent elapsed time or uncertain lease status terminates further offline Reward operations and triggers fail-open. Pre-reboot pending events remain available for sync within the settlement grace.
- When a device is reported lost/compromised, mark its lease `REVOKED_PENDING`, revoke account sessions, and move it to `HELD_REVIEW`; hold all not-yet-settled events from that lease rather than automatically accepting them. The server cannot independently prove whether they were created before or after the loss/compromise report. Keep the reservation and block a second lease until the original expiry + 72-hour grace. This explicitly accounts for the fact that offline revocation is not instantaneous.
- A journal received within the grace undergoes normal signature, sequence, hash-chain and policy validation; because the lease was reported lost/compromised, no event is automatically accepted and an authorized reviewer must explicitly resolve held outcomes. If no complete valid journal or required review decision is received by the fixed deadline, mark the lease `ORPHANED_CLOSED`, close unresolved events without credit while preserving audit/appeal references, release the reservation, preserve the last confirmed wallet balance, and reject all later events from that lease.
- Unsynced events lost with the device/key cannot be reconstructed. The app must disclose this before uninstall/device transfer and show pending state until settlement.

### 7. Supabase privilege model

- Wallet, ledger, lease, device, event-inbox and risk tables live in a non-exposed schema.
- Client roles receive no direct write access to these tables. Reads are owner-scoped.
- The authenticated Edge Function validates the Supabase user session, derives account ID from the verified subject, verifies device/lease proof, and invokes an internal atomic database operation.
- The client never contains a service-role/secret key. Internal write functions are not executable by `anon` or `authenticated`.
- Prefer `SECURITY INVOKER`. If `SECURITY DEFINER` is necessary, use an empty search path, schema-qualified names, restricted EXECUTE grants, explicit ownership checks and tests. RLS and SQL GRANT are audited independently.
- Every database transaction serializes on the wallet row with row-level lock or equivalent; unique constraints backstop idempotency and replay defense.

## Alternatives considered

1. **Online-only Reward grant/spend:** safest and easiest to prove, but does not satisfy the approved offline user experience.
2. **Client-signed events without a server-reserved lease/budget:** rejected; signatures do not prevent double-spend or bound the account's liability.
3. **Unlimited or renewable offline lease per device:** rejected; a lost/modified device can accumulate or spend unbounded provisional value and a second device can duplicate authority.
4. **Debit confirmed wallet at lease issue:** rejected for this baseline because it would require a complex refund/restore protocol and could conflict with the accepted user-facing shared balance. The lease reserves bounded authority and freezes concurrent wallet writes instead.
5. **Trust client balance/time and reconcile with last-write-wins:** rejected; client state is untrusted and can overwrite newer server state.

## Consequences

Positive:
- Offline spend/grant remains available within explicit, auditable limits; spend authority covers the opening confirmed balance plus one wallet-cap worth of provisional offline grants.
- The provisional grant budget and spend budget are explicit and cannot reset by event retries or early sync; maximum unbacked exposure above the opening confirmed balance is one wallet-cap worth (7,200 seconds).
- Cross-device double-spend is addressed by one lease and a wallet write lock.
- Server settlement has deterministic, testable ordering and compensating corrections.
- Lost-device exposure is finite and the recovery rule is predictable.

Trade-offs:
- An unresolved/lost device temporarily blocks wallet writes and a second offline lease.
- Early sync does not create a fresh 24-hour offline allowance.
- Reboot or uncertain time continuity causes offline Reward to stop and the blocker to fail open.
- Unsynced local events may be lost if the device/key is permanently lost.
- A modified client can still fabricate provisional activity claims; the per-lease quota bounds but does not eliminate this risk.

## Approval and acceptance gates before production

- [x] Product Owner approved the offline grant quota of 7,200 seconds per lease, spend ceiling of opening confirmed balance + 7,200 seconds (maximum 14,400 seconds), and 72-hour settlement grace on 15 December 2026.
- [ ] Product Owner acceptance of the final in-app pending/rejected/review wording and interaction before implementation release.
- Supabase migrations, table/function grants, RLS and server-only write path are reviewed.
- Unit/property, replay, idempotency, concurrency, rejection, reboot, late sync and lost-device tests pass.
- Real Android device/OEM offline, process-death, reboot and storage tests pass.
- Support recovery and audit runbooks are exercised.
- Feature flag remains disabled until Gate 4 exit criteria are signed off.

## References

- [Android SystemClock](https://developer.android.com/reference/android/os/SystemClock)
- [Android Keystore](https://developer.android.com/privacy-and-security/keystore)
- [Google Play Integrity verdicts](https://developer.android.com/google/play/integrity/verdicts)
- [Supabase database functions](https://supabase.com/docs/guides/database/functions)
- [Supabase RLS](https://supabase.com/docs/guides/database/postgres/row-level-security)
- [PostgreSQL explicit locking](https://www.postgresql.org/docs/current/explicit-locking.html)
