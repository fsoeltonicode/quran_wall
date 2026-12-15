# Quran Reward — Offline Lease, Ledger and Settlement Contract

**Status:** Product Owner-approved security/transaction policy baseline; not an implementation or production authorization  
**Date:** 15 December 2026  
**Normative:** Product Vision v1.1, ADR-0003, ADR-0006 and ADR-0007

## 1. Product rules preserved

| Rule | Canonical value | Meaning |
|---|---:|---|
| Shared reward wallet cap | 7,200 seconds (120 minutes) | One shared wallet across all configured target apps |
| Grant per eligible activity | 1,800 seconds (30 minutes) maximum | Applied to each accepted completion |
| Reward expiry | None | Accepted reward minutes do not expire |
| Premium offline entitlement cache | 86,400 seconds maximum | Separate from reward balance |
| Reward offline lease | 86,400 seconds maximum | Device-bound spending/grant authority; never lengthens Premium |
| Offline grant budget | 7,200 seconds per lease window | Security ceiling on cumulative provisional grants within one lease |
| Offline spend budget | Lease-start confirmed balance + 7,200 seconds (maximum 14,400 seconds) | Covers opening confirmed minutes plus one wallet-cap worth of offline grants; unbacked exposure is at most 7,200 seconds |
| Lease settlement grace | 72 hours after lease expiry | Late upload period; does not extend authority to grant or spend |
| Active/unresolved reward lease | One per account | No second device authority until settlement or orphan closure |

The 120-minute per-lease grant budget is a **security quota**, not Reward balance, reward expiry or a global online earning rule. The spend budget is set once to opening confirmed balance + 120 minutes (maximum 240 minutes), so the user can spend opening minutes and then spend newly earned offline minutes. If every provisional grant is rejected, the maximum unbacked spend remains 120 minutes. A lease cannot be renewed or replaced to reset these budgets inside its 24-hour window.

## 2. Authority model

- **Server confirmed balance:** only accepted rows in the PostgreSQL reward ledger.
- **Local projected balance:** server snapshot plus/minus the device's ordered pending journal. It is a convenience projection for the one leased device, not a server fact.
- **Pending event:** a client claim awaiting settlement. It must be visibly labelled pending and must not be shown as server-confirmed.
- **Lease:** a temporary, server-issued permission to attempt offline grant/spend within specified bounds. A lease is not money, reward balance, Premium, or proof of activity.
- **Premium entitlement:** verified through the separate billing/entitlement system. Reward lease expiry can never extend it.

The server computes the confirmed balance from its ledger. It never accepts a client-calculated wallet balance as an input to a write.

### 2.1 Core equations

For server-confirmed state:

`confirmed_balance = accepted_grants - accepted_spends + approved_adjustments`

For every committed server state:

`0 <= confirmed_balance <= 7200`

For the local leased-device projection:

`local_projected_balance = lease_start_balance + locally_recorded_eligible_grants - locally_recorded_spends`

The client must enforce `0 <= local_projected_balance <= 7200`, but the server independently replays the event sequence and decides what is accepted.

For each lease:

`sum(offline_grants) <= 7200` and `sum(offline_spends) <= lease_start_confirmed_balance + 7200` (maximum 14,400 seconds)

Each individual grant also satisfies `1 <= duration_seconds <= 1800`. The grant budget is a cumulative gross quota. The spend budget is fixed at lease issue as opening confirmed balance plus the 7,200-second provisional grant budget; this allows the user to spend opening minutes and then spend earned offline minutes. The maximum spend not backed by opening confirmed balance is still capped at 7,200 seconds. Both budgets are fixed and cannot be reset by event retries or early sync.

## 3. Lease issuance contract

The authenticated client requests a lease. The lease reservation is a persistent account-level write guard (for example, active_lease_id on the wallet-control row), not an upfront deduction from the user's confirmed Reward balance. It is set/cleared inside short database transactions; **no PostgreSQL row lock is held open for the 24-hour lease**. The server must derive `account_id` from the verified Auth subject, never from a request-body field. The server performs one transaction:

1. Lock the account's wallet-control row with `SELECT ... FOR UPDATE` or equivalent (short transaction only).
2. Verify the account, current Premium status and offline entitlement window.
3. Verify the registered installation is active and the device public key is bound to this account.
4. Ensure there is no other active or unresolved lease.
5. Enforce at most one lease issuance window per rolling 24 hours. An early close/settlement does not reset the 24-hour grant/spend quotas.
6. Snapshot the server-confirmed wallet revision and balance.
7. Allocate a 7,200-second gross provisional grant budget and a spend budget equal to the lease-start confirmed balance plus 7,200 seconds (maximum 14,400 seconds); the server stores these as reserved authority and does not debit the actual reward wallet at issuance.
8. Set expiry to the earliest of server issue time + 24 hours and verified Premium offline entitlement expiry. Never extend entitlement.
9. Persist the lease, device/key binding, policy version and set wallet-control.active_lease_id to this lease in the same database transaction. Commit and release the database row lock; subsequent wallet writes must re-check the persistent lease guard.
10. Return a signed, device-bound lease envelope and the minimum wallet snapshot.

The lease envelope contains:
- `lease_id`, `account_id`, `device_id`, installation/key identifier;
- issue time, expiry, fixed settlement deadline and lease version;
- wallet revision and starting confirmed balance;
- maximum cumulative grant and spend budgets and their consumed counters; the spend ceiling equals opening confirmed balance + 7,200 seconds;
- approved activity-policy/model versions and allowed activity-status values;
- server nonce and signature algorithm/key version.

The server verifies its own lease signature during settlement. The client verifies the signature locally using a pinned public key. The client must not mint, widen, extend or transfer a lease.

**No other device may mutate the account wallet while the lease is active or unresolved.** This is enforced by checking the persistent active_lease_id guard inside every wallet-mutating transaction, not by keeping a database transaction/row lock open for the lease lifetime. Online reads may show the last confirmed server balance plus the status that a lease is outstanding. Reward grant/spend requests from another device are rejected with a stable `LEASE_CONFLICT` response. The leased device sends all reward writes through its lease journal until the lease is closed and settled.

## 4. Lease state machine

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: issue
    ACTIVE --> SYNCING: first sync / close request
    ACTIVE --> EXPIRED_PENDING: server expiry
    ACTIVE --> REVOKED_PENDING: lost device / account risk
    SYNCING --> ACTIVE: partial batch, lease still valid
    SYNCING --> SETTLED: final contiguous journal accepted or resolved
    SYNCING --> HELD_REVIEW: structural conflict / signature failure
    EXPIRED_PENDING --> SETTLED: sync within grace
    EXPIRED_PENDING --> HELD_REVIEW: structural conflict
    REVOKED_PENDING --> HELD_REVIEW: loss/compromise report
    HELD_REVIEW --> SETTLED: authorized review and settlement
    EXPIRED_PENDING --> ORPHANED_CLOSED: deadline passed without complete journal
    HELD_REVIEW --> ORPHANED_CLOSED: deadline passed without resolution
    SETTLED --> [*]
    ORPHANED_CLOSED --> [*]
```

Definitions:
- `ACTIVE`: grant/spend may be recorded locally only while Premium offline entitlement and lease time are valid.
- `SYNCING`: server is receiving ordered batches. A batch is idempotent; gaps do not allow later sequence numbers to commit.
- `EXPIRED_PENDING`: authority to create new reward events has ended; a 72-hour settlement window remains.
- `REVOKED_PENDING`: user reports a lost device or account/session is revoked. The server cannot remotely erase authority already cached offline; keep the full exposure reservation until expiry + grace, and move all not-yet-settled events to `HELD_REVIEW`.
- `HELD_REVIEW`: a structural integrity conflict or loss/compromise report suspends automatic settlement. Events remain immutable and wallet writes stay guarded until an authorized review decision or deadline closure.
- `SETTLED`: all received events have a terminal accepted/rejected/review-resolved disposition; clear active_lease_id and release the reservation so normal wallet writes can resume.
- `ORPHANED_CLOSED`: the complete journal or a required review decision did not arrive by the settlement deadline. Already accepted ledger entries remain; received but unresolved events are closed without credit and retain an audit/dispute reference; unreceived local events remain unconfirmed and can never be credited later. Preserve confirmed wallet state and an audit record.
  
A closed early lease can clear active_lease_id after complete settlement, but the same account cannot receive another offline lease until the lease's original 24-hour issuance window has elapsed. This prevents quick close/reissue from resetting offline budgets.

## 5. Offline event contract

Each local event is appended in a single Kotlin-owned database transaction. Required envelope fields:

| Field | Rule |
|---|---|
| `event_id` | Random UUID; unique for the life of the account/lease |
| `idempotency_key` | Stable across retries; same payload returns same result |
| `account_id` | Context only; server derives account from lease/auth and verifies equality |
| `device_id`, `lease_id` | Must match the registered device and active lease |
| `sequence` | Strictly increasing integer per lease, starts at 1, never reused |
| `event_type` | `GRANT` or `SPEND`; corrections are server-only ledger entries |
| `duration_seconds` | Positive integer; no floats, negative values or client-supplied balance |
| `activity_id` / `session_id` | Stable source identifiers; one grant per eligible activity |
| `activity_status` / `verification_method` | `PASSED`/AI policy or `SELF_CONFIRMED`/self-attestation, never conflated |
| `policy_version` / `model_version` | Immutable versions used for the eligibility decision |
| `boot_session_id` / `elapsed_realtime_ms` | Local consistency/timing evidence; not trusted as cryptographic time |
| `previous_event_hash` / `event_hash` | SHA-256 hash chain over canonical serialized event bytes |
| `device_signature` | Signature over canonical event hash using installation key |
| `target_package` | Required only for SPEND and must belong to the supported allowlist |

Canonical serialization must be versioned and deterministic (field names, field order, UTF-8, integer encoding, null handling). Hash/signature inputs must never be produced by string concatenation with ambiguous delimiters.

Unique constraints required:
- `UNIQUE(event_id)`
- `UNIQUE(lease_id, sequence)`
- `UNIQUE(lease_id, idempotency_key)`
- `UNIQUE(account_id, activity_id, event_type)` for GRANT source uniqueness
- `UNIQUE(lease_id, event_hash)` where useful for duplicate detection

A replay using the same ID/key and identical canonical payload returns the original outcome. Reuse with different bytes, a duplicate sequence with a different ID, a foreign device, a broken signature, or a broken hash chain creates a security incident and holds the affected lease. Do not overwrite the first event.

## 6. Grant eligibility and activity trust

The server applies an explicit versioned activity policy. It validates:
- activity kind and selected target/duration were authorized by the user before the session;
- the activity is finalized, not still running or an engine error;
- the result is eligible under the server-allowed policy/model version;
- `UNCERTAIN`, `RETRY`, unsupported model/qira'at, and technical `ERROR` do not grant;
- `SELF_CONFIRMED` is a distinct, explicitly selected manual/silent-reading path and is recorded as user attestation, not AI verification;
- a session/activity produces at most one grant;
- each grant is at most 1,800 seconds and cumulative per-lease grants remain within 7,200 seconds;
- balance capacity is applied transparently; if less capacity remains, only the disclosed remainder may be granted; if full, the grant is held according to the Product Vision rule.

No production AI model is currently approved. Therefore `AI_VERIFIED` is not enabled for production reward authorization until a separate model/policy gate approves the exact model, version, confidence calibration, qira'at scope and device test evidence. Tilawa v3 Lite remains a PoC candidate, not an approved production grant authority.

The server's accepted activity status means "accepted under the configured product trust policy"; it is not a religious certification and does not independently prove the recitation occurred. No raw audio or transcript is uploaded for reward settlement.

## 7. Spend eligibility and timer contract

A SPEND event:
- has a positive integer duration;
- is bound to an active lease and a target app from the current supported allowlist;
- is measured using monotonic elapsed time within the lease boot session;
- is counted once across all target apps and multi-window surfaces;
- has start/end markers or deterministic chunks with no overlapping billed intervals;
- cannot exceed the remaining local projected balance or the remaining spend budget calculated at lease issue (opening confirmed balance + 7,200 seconds);
- is stopped when the target is no longer foreground, the lease expires, Premium offline entitlement expires, or boot continuity becomes uncertain.

An app lifecycle interruption that makes time unprovable is not guessed from the wall clock. The client stops/reduces the measured interval conservatively and fails open. This can under-charge time, but must not over-debit a user or trap them.

## 8. Synchronization and settlement algorithm

Each sync request submits a contiguous batch with:
- lease ID, first/last sequence and last accepted hash;
- canonical event envelopes and signatures;
- a batch idempotency key.

Server/API validation:
1. Validate TLS request, Supabase Auth token and current account session.
2. Derive account ID from verified `sub`; verify the lease belongs to that account.
3. Verify the persisted server-issued lease, lease state and fixed settlement deadline, device ID and public-key binding.
4. Verify each device signature and canonical event hash.
5. For every event, check boot_session_id and elapsed_realtime_ms against the conservative lease time window captured at issue. The app must stop creating events after its local monotonic deadline. This check is a consistency/risk signal only: the server cannot cryptographically prove offline event time on a user-controlled device.
6. Treat the 72-hour period as sync/settlement grace only. Event time must still fall within the original lease authority window; no grant/spend created during grace is accepted.
7. Apply rate/size limits; reject oversized batches before database work.
8. Verify strict sequence continuity from `last_settled_sequence + 1` and the previous hash. Never settle event N+1 before N.
9. Invoke one database transaction for the batch. Lock the wallet-control row first, then the lease row, in this fixed order everywhere to avoid deadlock; verify active_lease_id matches this lease.
10. For each event in sequence, re-check uniqueness, policy version, lease budgets and current replayed balance.
11. For GRANT, validate eligibility, amount, cumulative grant budget and 7,200-second wallet cap. Add a ledger credit only if all checks pass.
12. For SPEND, validate cumulative spend budget and that the replayed server balance is sufficient at that sequence. Add a ledger debit only if covered.
13. A spend made locally from a grant that is rejected during settlement is `UNBACKED_SPEND`: do not drive the server wallet negative, do not debit unrelated future rewards, preserve the event and open a review/risk incident. Do not silently confiscate previously confirmed rewards.
14. Persist per-event outcomes, accepted ledger entries, the updated wallet projection/revision, counters, last sequence/hash and audit metadata in the same transaction.
15. Return the authoritative server balance, revision, accepted/rejected/held events and stable reason codes. Local UI reconciles by event ID; no last-write-wins.

**Atomicity:** a structural failure (bad signature, hash-chain break, sequence conflict, wrong device/lease) moves the lease to `HELD_REVIEW` and commits no later sequence. A validly structured business rejection (e.g. unsupported model or grant over policy) is recorded as rejected and later sequence events can be replayed against the balance after that rejected event. Each accepted/rejected chunk and its cursor update commit atomically.

Stable reason codes include:
- `DUPLICATE_IDENTICAL`, `IDEMPOTENCY_CONFLICT`, `SEQUENCE_GAP`, `SEQUENCE_CONFLICT`;
- `LEASE_EXPIRED`, `LEASE_REVOKED`, `LEASE_ALREADY_SETTLED`, `DEVICE_BINDING_MISMATCH`;
- `SIGNATURE_INVALID`, `HASH_CHAIN_INVALID`, `BOOT_SESSION_CHANGED`;
- `GRANT_NOT_ELIGIBLE`, `MODEL_POLICY_NOT_ALLOWED`, `GRANT_CAP_EXCEEDED`, `WALLET_CAP_EXCEEDED`;
- `INSUFFICIENT_BALANCE`, `UNBACKED_SPEND`, `SPEND_BUDGET_EXCEEDED`;
- `ACCOUNT_LEASE_CONFLICT`, `SETTLEMENT_DEADLINE_PASSED`, `REVIEW_REQUIRED`.

## 9. Reconciliation, rejection and dispute

- Every pending event remains visible until it has a terminal server disposition.
- An accepted event is reflected in the server ledger exactly once.
- A rejected event receives a stable reason code and a user-readable explanation.
- Unbacked spend is an integrity incident, not a negative wallet. It does not automatically debit future earned reward or previously confirmed reward.
- A user can request review from the app with the lease/event IDs and a reason. The support record links to immutable source events.
- A support correction is a new `ADJUSTMENT` or `REVERSAL` ledger entry referencing the original event, with actor, reason, timestamp and approval metadata. No UPDATE/DELETE of ledger history.
- A held lease blocks new offline leases and wallet mutations until the case is resolved or a documented recovery path is applied.
- The UI must distinguish `Pending on this device`, `Confirmed by server`, `Rejected` and `Under review`. Do not silently erase minutes or claim the local value has synced before the server confirms it.

## 10. Lost device, revocation and orphan policy

1. User reports device lost or account compromise; server revokes account sessions and marks the lease `REVOKED_PENDING`. All not-yet-settled events from that lease are held for review rather than automatically accepted, because the server cannot independently prove whether they were created before or after the loss/compromise report.
2. Because the lost device may remain offline, revocation is not represented as an immediate remote kill switch. Keep its 7,200-second provisional grant reservation and spend authority (opening confirmed balance + 7,200 seconds, at most 14,400 seconds total) until the original lease expiry plus 72 hours. The maximum potential spend beyond the opening confirmed balance is 7,200 seconds.
3. No replacement offline lease and no other device wallet writes are allowed while the old lease is unresolved. Read-only status can still show the last confirmed balance.
4. If the original device returns within the settlement grace, it may upload the original lease journal for validation; every un-settled event stays held until an authorized reviewer records a resolution. Events cannot extend lease authority.
5. At the fixed settlement deadline, if no complete valid journal or required review decision is available, mark the lease `ORPHANED_CLOSED`, close all unresolved events without credit (preserving immutable event and appeal references), release the reservation, preserve the server-confirmed wallet balance, and permanently reject later events from that lease. A later support-approved adjustment is a new ledger row, never a reopening of the lease.
6. A reinstall/new device uses a new installation ID and key. It never inherits the old lease or pending local journal.
7. Inform users before device transfer/uninstall that pending local transactions are not server-confirmed and may be unrecoverable if the device/key is lost.

The 72-hour grace is a proposed operational settlement window requiring Product Owner approval; it is not a reward expiry and not an extension of offline spending authority. If a lost/compromised lease remains under review at the deadline, unresolved events close without credit; the user may pursue a separately audited support adjustment, but the lease itself never reopens.

## 11. Reboot and time rules

- Before requesting a lease, persist a local issue-attempt marker and capture `SystemClock.elapsedRealtime()` plus a boot marker. The signed server envelope includes `server_issued_at` and `expires_at`; calculate the local remaining allowance conservatively from server time relative to the request-start anchor, so network delay shortens rather than extends the lease. This local anchor is still a client-side risk signal, not proof against a rooted device.
- Record `SystemClock.elapsedRealtime()` for measured foreground intervals. It is monotonic and includes deep sleep; `System.currentTimeMillis()` is adjustable and is not a security timer.
- Bind the lease journal to a boot marker captured at issue. The marker is a continuity hint, not hardware proof.
- If boot marker differs, the marker is unavailable, or elapsed time becomes inconsistent, stop creating offline grants/spends and fail open. Preserve pre-reboot events for sync within the normal grace.
- Never infer post-reboot offline elapsed time by subtracting wall-clock timestamps.
- A rooted or modified device may falsify client-side timing; server policy must treat timing/attestation as evidence with residual risk, not as incontrovertible fact.

## 12. Database and API privilege contract

### 12.1 Logical private tables

| Table | Purpose | Client direct writes |
|---|---|---|
| `private.reward_wallets` | One account row: confirmed balance, ledger revision, active_lease_id and lease issuance-window control | None |
| `private.reward_ledger` | Append-only accepted GRANT/SPEND/ADJUSTMENT/REVERSAL | None |
| `private.reward_offline_leases` | Lease claims, signature, device, windows, budgets, cursor, state | None |
| `private.reward_offline_events` | Event inbox, payload hash, sequence, disposition, reason | None |
| `private.reward_devices` | Account/device binding, public key, status, attestation metadata | None |
| `private.reward_risk_incidents` | Replay, signature, clock, orphan and review records | None |

Names are logical contracts, not a migration. Actual naming and indexes must be confirmed during schema implementation.

### 12.2 Privileges and execution path

| Principal | Direct wallet/ledger/lease writes | Read path | Internal settlement function |
|---|---|---|---|
| `anon` | Denied | Denied | EXECUTE revoked |
| `authenticated` mobile user | Denied | Owner-scoped summary/projection only | EXECUTE revoked |
| Edge Function backend | Server-only, after validating caller session and deriving owner from verified Auth subject | Server-side | Allowed through a narrowly granted backend role/function privilege |
| Database operator | No routine edits | Audited support/admin path only | Restricted operational role; manual correction is a separate audited adjustment |

- Keep wallet, lease, event and ledger tables in a non-exposed schema; enable RLS on every table as defense-in-depth even where there are no client policies. Do not grant Data API access to `anon` or `authenticated`.
- Mobile client receives no SELECT/INSERT/UPDATE/DELETE on internal tables. A separate summary projection/read function exposes only the authenticated owner's minimal values and enforces `auth.uid() = owner_id` (or equivalent server-verified ownership predicate).
- Online and offline writes pass through the authenticated Edge Function/API. It validates the Supabase user session (not merely decoded JWT text), derives account ID from the verified subject, verifies device/lease proof, and calls one atomic database operation. Never trust a body-supplied `account_id` or editable `user_metadata` for authorization.
- Internal write RPC is not executable by `PUBLIC`, `anon` or `authenticated`; grant EXECUTE only to the intended server-side role. Do not expose a generic "adjust balance" RPC. The Edge Function secret/service credential must never be shipped to the mobile app.
- Prefer `SECURITY INVOKER`. If a narrowly scoped `SECURITY DEFINER` function is necessary, set `search_path = ''`, schema-qualify every object, validate all caller/owner arguments explicitly, revoke EXECUTE from `PUBLIC`, `anon` and `authenticated`, and grant only to the intended server role. Verify function owner and grants in migration tests.
- RLS and SQL GRANT are distinct and must be tested separately. A `TO authenticated` policy without `auth.uid() = owner_id` is not ownership authorization. Views must not accidentally bypass RLS; use owner-scoped, security-invoker semantics where supported.
- Store server-only credentials in Supabase Edge Function secrets; never in Flutter assets, APK, Git history or logs.

Supabase documentation: [Database Functions](https://supabase.com/docs/guides/database/functions), [RLS](https://supabase.com/docs/guides/database/postgres/row-level-security).

### 12.3 Atomic wallet write

All writes serialize on the wallet-control row. Use a short transaction and never hold a row lock across offline time. The active_lease_id guard applies to every wallet-mutating path, including online grant/spend and administrative adjustments (which must be queued or explicitly handled through the lease settlement policy):
1. Lock wallet-control row, then lease row when present; verify active_lease_id for every write path.
2. Check lease/device/account and idempotency keys.
3. Check ledger balance and remaining budgets.
4. Insert immutable ledger/event rows.
5. Update the cached wallet projection and revision.
6. Advance lease sequence/hash counters; when fully settled, clear active_lease_id in this same transaction.
7. Commit once.

Do not use client read → calculate → write. Use constraints as backstops for `balance BETWEEN 0 AND 7200`, positive integer amounts, per-activity grant cap and uniqueness. A trigger/privilege rule must prevent ledger UPDATE/DELETE; corrections are new rows.

## 13. Local storage and ownership

- Kotlin is the sole local writer for wallet, lease, event journal, target foreground timer and outbox. Flutter reads snapshots and sends typed commands through Pigeon.
- Use a transactional local database. Encrypt the lease secret/token and sensitive journal fields at rest using an Android Keystore-protected key; do not store exportable private keys in preferences.
- Use a fresh non-exportable P-256 signing key per installation, preferring hardware-backed/StrongBox where available and recording capability as a risk signal. Hardware backing is not a production requirement for every device.
- Exclude reward database, lease secrets and device keys from cloud/device backup. Reinstall creates a new device identity; confirmed wallet is fetched from server. Warn that unsynced events cannot be recovered after device/key loss.
- Keep the local journal append-only. A correction is a new local event referencing the prior event; never rewrite an existing event in place.
- Do not persist audio/transcript in the reward journal. The offline lease and Premium entitlement cache have separate fields, validity checks and state machines.

## 14. API surface (logical contract)

| Operation | Request | Server behavior |
|---|---|---|
| `issue_reward_offline_lease` | Auth session, device ID, public-key proof, boot marker | Atomic lease/reservation issue; server returns signed envelope |
| `sync_reward_offline_events` | Lease ID, contiguous events, batch idempotency key | Verify signatures and replay batch transactionally |
| `close_reward_offline_lease` | Lease ID, final sequence and hash | Close after complete journal sync; early close does not reset 24-hour budget |
| `get_reward_summary` | Auth session | Return confirmed balance, pending status, lease state and revision |
| `apply_online_reward_transaction` | Auth session, idempotency key and typed command | Server-authoritative atomic grant/spend using same wallet lock and ledger |

The client never chooses `account_id`, final status, accepted balance, ledger revision, remaining budget or settlement result.

## 15. Operational controls

- Per-account and per-device rate limits for lease issue, sync batch, invalid signatures, and repeated conflicts.
- Fixed maximum batch size and request-body size; pagination for event history.
- Structured logs record event IDs, lease IDs, reason codes and result; redact tokens, keys, audio and transcript.
- Alert on repeated idempotency conflicts, hash-chain breaks, cross-device attempts, unexplained balance cap hits, unusual grant velocity, orphan spikes and repeated device-key replacement.
- Admin balance corrections require least-privilege role, reason, original event reference and immutable audit trail. Consider dual approval for manual adjustments.
- Support runbook must cover lost device, account takeover, user dispute, held lease, orphan closure and data deletion/retention.
