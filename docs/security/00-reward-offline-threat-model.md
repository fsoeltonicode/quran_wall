# Quran Reward — Offline Security Threat Model

**Status:** Completed threat-model proposal for Product Owner review; implementation remains gated  
**Date:** 15 December 2026  
**Scope:** Quran Reward grant, spend, offline lease, local journal/outbox, server settlement and wallet authorization  
**Normative decisions:** ADR-0003 and ADR-0007; Product Vision v1.1 remains the product authority

## 1. Security objective and boundaries

The system must preserve a single, auditable Reward Time Balance while allowing a bounded amount of grant and spend activity during temporary disconnection. It must prevent ordinary retries, concurrent devices, and transaction races from creating duplicate value. It must also make the residual risk of a modified or lost offline device explicit and bounded.

This is a **bounded-risk offline system**, not a fraud-proof system. The mobile device is controlled by the user and must be treated as untrusted for authorization and settlement. No client-side signature, model output, monotonic clock, device attestation, or hash chain proves that Quran recitation actually occurred.

In scope:
- Reward wallet balance and immutable server ledger.
- Reward grant eligibility metadata and per-activity grant limit.
- Offline lease issuance, device binding, time window, reservation, revocation and orphan recovery.
- Offline grant/spend journal, replay protection, synchronization, settlement and disputes.
- Online reward transactions that share the same wallet.

Out of scope:
- Google Play purchase token verification and Premium subscription lifecycle. These remain separate server-authoritative billing flows under the billing baseline.
- Enforcement capability of Android AccessibilityService. It is independently gated and must fail open.
- AI model accuracy or religious judgement. Model selection is still a separate PoC/validation gate.
- Cash transfer, cash-out, gift-card value, or transferability. Quran Reward is only target-app access time.

## 2. Assets to protect

| Asset | Security property |
|---|---|
| Confirmed wallet balance | No negative balance, no duplicate grant, no duplicate debit, cap never exceeded |
| Append-only reward ledger | Traceable history; corrections are compensating entries, not destructive edits |
| Offline lease and spend authority | Account/device/lease binding, finite expiry, single active authority, bounded exposure |
| Pending local journal | Durable, ordered, tamper-evident enough to detect common corruption/replay; visibly provisional |
| Device registration/key | Bound to one installation; private key not exported by the app |
| Premium offline entitlement | Separate from Reward; never extend beyond its own validity |
| Activity decision metadata | Minimum data only; AI and self-attestation remain distinguishable |
| User trust and support record | Clear pending/accepted/rejected state, fair recovery and appeal path |

## 3. Trust boundaries

1. **Mobile app boundary:** Flutter UI is not authoritative. Kotlin is the sole local writer for native reward/blocker state. The local database, process, clock, activity outcome, package observations and user-supplied event payloads are untrusted inputs to the server.
2. **Network boundary:** all requests may be delayed, duplicated, reordered, interrupted or replayed. TLS protects transport; it does not establish the truth of a client event.
3. **API boundary:** the server authenticates the account, resolves the user ID from the verified session, verifies the device signature and lease binding, validates payload shape and rate limits, then calls the transactional database operation.
4. **Database boundary:** PostgreSQL is authoritative for accepted reward transactions, reservations, wallet projections and lease state. Row locks and uniqueness constraints serialize writes.
5. **Operator boundary:** privileged corrections and risk holds require a reason, actor identity and audit event. Support tooling must not edit ledger history.

## 4. Trust classification

| Signal or state | Trust level | Permitted use |
|---|---|---|
| Server ledger row committed in PostgreSQL | Authoritative | Balance and transaction history |
| Server-issued, signed lease verified by server | Authoritative for bounded permission | What this account/device may attempt during the lease |
| Verified Supabase Auth subject | Authoritative identity for this request | Resolve account owner; never accept client `user_id` as authority |
| Device public-key signature | Supporting evidence | Bind payloads to a registered installation; detect copied/replayed payloads |
| Android Keystore hardware backing / key attestation | Risk signal | Increase confidence that a key is device-bound; not proof of app behavior or activity |
| Play Integrity verdict | Risk signal | Risk scoring, throttling or review; do not infer recitation truth |
| `SystemClock.elapsedRealtime()` and boot marker | Local interval / consistency signal | Measure foreground duration within one boot; detect obvious reset/rollback |
| Hash chain and monotonic sequence | Tamper/replay detection signal | Detect missing, reordered or modified journal entries |
| On-device AI status `PASSED` | Device assertion under a versioned policy | Eligible input only when that model/policy version is explicitly allowed |
| `SELF_CONFIRMED` | Explicit user attestation | Allowed only for the manual/silent-reading path disclosed by product |
| Wall clock, local wallet projection, local `balance_after` | Untrusted | Display/diagnostic hints only; never settle from these values |

## 5. Threat register

| ID | Threat / abuse case | Primary control | Residual risk / expected response |
|---|---|---|---|
| RW-01 | Re-send a grant or spend request | Event UUID, idempotency key, unique event ID and lease sequence; same payload returns the original result | Same ID with different payload is a conflict and security incident |
| RW-02 | Spend the same balance on two devices | One active or unresolved lease per account; freeze all other wallet writes until settlement | Lost device can retain bounded offline authority until expiry; do not issue replacement authority early |
| RW-03 | Race two concurrent spends | One wallet row lock; transactional balance check and ledger insert | Losing transaction receives insufficient-balance/conflict response |
| RW-04 | Change local balance or edit a pending event | Never trust client balance; signed canonical event, hash chain, server replay | Rooted/modified client can still use the device key; anomaly is held or rejected |
| RW-05 | Roll back wall clock to extend lease or timer | Monotonic elapsed clock within the same boot; signed server expiry; reboot terminates offline authority | Root-level manipulation cannot be eliminated; expiry uncertainty means fail-open |
| RW-06 | Reboot and continue a stale lease | Bind events to the lease boot marker; after boot change no new offline grant/spend; preserve prior journal for sync | Previous-boot records can settle only within normal grace and validation |
| RW-07 | Clone database or copy lease to another device | Non-exportable per-install key, server-bound public key and device ID | A rooted device may invoke the original key; key binding raises cost but is not absolute proof |
| RW-08 | Submit false recitation evidence | Explicit trust labels, versioned activity policy, per-lease grant budget, no claim that attestation proves recitation | The product deliberately accepts self-attestation for configured manual reading; offline false claims remain bounded |
| RW-09 | Submit invalid/unsupported AI result | Only allowed model/policy versions and eligible states; `UNCERTAIN`/error never grant | No production AI model is approved yet; AI-grant feature remains disabled until a separate Gate 1 decision |
| RW-10 | Upload out-of-order or incomplete journal | Strict contiguous sequence and previous-hash check; buffer/retry gaps; no later sequence committed first | Structural break holds the lease for review |
| RW-11 | Upload after lease or settlement deadline | Server time, lease state and fixed settlement deadline; reject late lease events | Device event time is not independently provable offline; timestamp is a risk signal |
| RW-12 | Lose device or never return to network | 72-hour settlement grace, orphan closure, no early second lease, confirmed balance preserved | Unsynced local events cannot be recovered after device/key loss and remain unconfirmed |
| RW-13 | Abuse a public RPC / cross-account access | Private tables, explicit GRANTs, RLS defense-in-depth, owner checks, server-only write path | A privileged server function remains a high-value attack surface and requires audit/tests |
| RW-14 | Operator silently changes balance | Append-only ledger; compensating adjustment with reason, actor, reference and audit trail | Privileged operator access must be tightly controlled and monitored |
| RW-15 | Leak audio or transcripts during reconciliation | Data-minimized metadata only; no raw audio/transcript in reward outbox or logs | Separate AI/privacy review still governs on-device processing |

## 6. Required security properties

The following are release invariants, not best-effort UI behavior:

1. `0 <= confirmed_balance_seconds <= 7200` at every committed transaction.
2. Every individual grant is an integer number of seconds in `1..1800`.
3. Offline cumulative grants stay within 7,200 seconds per lease. Cumulative spends stay within `lease_start_confirmed_balance + 7,200 seconds` (maximum 14,400 seconds). Thus the maximum unbacked spend above the opening confirmed balance is bounded at 7,200 seconds per lease.
4. A spend is accepted only when the server-replayed ledger has enough balance at that point in the ordered event stream.
5. No transaction is applied twice. Same idempotency key + same canonical payload is a no-op returning the original result; same key + different payload is a conflict.
6. One account cannot hold two active or unresolved reward offline leases; all wallet writes check the persistent active_lease_id guard in a short transaction (no row lock stays open during offline time).
7. Pending local rows never count as server-confirmed balance.
8. No server balance is calculated from a client-supplied `balance`, `balance_after`, `wallet_revision`, or local clock.
9. Premium entitlement and Reward balance are separate authorities and separate ledgers.
10. Reward has no time expiry. A lease/entitlement expiry ends offline authority; it does not delete or expire accepted reward balance.
11. A rejection never deletes the originating local/server event. Corrections are traceable compensating transactions.
12. Uncertainty in blocker state or lease validity must fail open; it must not trap the user in another app.

## 7. Data minimization

Reward sync may contain only:
- event, activity, session, device and lease identifiers;
- integer duration and event type;
- sequence, previous hash, current hash, signature and policy/model version;
- eligibility status (`PASSED`, `SELF_CONFIRMED`, `UNCERTAIN`, `RETRY`, `ERROR`);
- coarse timing metadata needed for lease and spend validation;
- target package identifier needed to validate the configured app catalog.

Never include raw recitation audio, full transcript, microphone buffers, contact data, or unrelated installed-app inventory in the reward outbox. Do not log lease secrets, access tokens, private keys, full signatures, or audio/transcript payloads.

## 8. Risk statement

A motivated attacker who controls/root-compromises the device may fabricate a locally eligible activity, use a device-bound key through a modified client, manipulate the local journal, or falsify event timestamps before synchronization. Offline processing cannot independently prove that an act of recitation happened. The design therefore limits provisional grants to 7,200 seconds and spend authority to the opening confirmed balance plus that quota (maximum 14,400 seconds, with at most 7,200 seconds potentially unbacked), serializes all account wallet writes, preserves the original events, and makes suspicious settlement reviewable. It does not promise fraud-proof or tamper-proof offline rewards.

## 9. References

- [Android SystemClock](https://developer.android.com/reference/android/os/SystemClock) — `elapsedRealtime()` is monotonic and includes deep sleep; wall clock can be changed.
- [Android Keystore](https://developer.android.com/privacy-and-security/keystore) and [OWASP MASTG cryptographic key storage](https://mas.owasp.org/MASTG/knowledge/android/MASVS-STORAGE/MASTG-KNOW-0047/) — protect installation keys at rest; hardware backing is not universal.
- [Play Integrity verdicts](https://developer.android.com/google/play/integrity/verdicts) — integrity labels describe app/device integrity signals, not user activity.
- [Supabase database functions](https://supabase.com/docs/guides/database/functions) — prefer invoker; harden definer functions and restrict execute privileges.
- [Supabase RLS](https://supabase.com/docs/guides/database/postgres/row-level-security) — combine RLS with GRANTs and explicit tests.
- [PostgreSQL row locks](https://www.postgresql.org/docs/current/explicit-locking.html) — serialize wallet mutation with row-level locks.
