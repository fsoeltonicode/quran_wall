# ADR-0003: Quran Reward ledger and bounded offline spending

**Date:** 15 December 2026  
**Status:** Foundational constraints retained; detailed security model proposed in ADR-0007

## Context

Product baseline permits offline grant and spend while an account has a server-issued offline entitlement lease of up to 24 hours and one active offline device per account. Wallet cap is 120 minutes; each activity can grant up to 30 minutes; reward does not expire.

A device-bound key does not prove that Quran recitation occurred, the client log is honest, or an event occurred before lease expiry. Offline spending also creates server liability before synchronization.

## Decision

- Keep an append-only server ledger and append-only local pending journal/outbox.
- Use event IDs/idempotency keys, account/device/lease IDs, client sequence, session ID, model/policy version, unique constraints, and replay detection.
- Apply grant/spend atomically in PostgreSQL RPC/database function with row locking or equivalent concurrency protection.
- Do not implement client read-balance → calculate → write-balance.
- Do not issue another device lease while the previous lease is active or has unresolved pending transactions.
- The previously open questions—offline budgets, lease issuance/expiry, concurrent wallet writes, late sync, ordering, rejection, lost-device recovery and orphan closure—are specified in [ADR-0007](ADR-0007-offline-reward-security-settlement.md) and the supporting [threat model](../security/00-reward-offline-threat-model.md), [transaction contract](../security/01-offline-reward-transaction-contract.md), and [security test plan](../security/02-reward-settlement-test-plan.md).
- ADR-0007 proposes a 7,200-second gross offline grant budget and a spend budget equal to lease-start confirmed balance + 7,200 seconds (maximum 14,400 seconds), thereby limiting spend beyond the opening balance to 7,200 seconds; it also defines a maximum 24-hour lease, one active/unresolved lease per account, and a 72-hour settlement grace. These technical risk controls were approved by the Product Owner on 15 December 2026. Runtime implementation and verification remain required before production.
- Preserve pending events and audit history if the server rejects a transaction; never silently erase.
- Use elapsedRealtime for interval tracking within a boot. If boot changes and lease validity cannot be established conservatively, enter uncertain/degraded state and fail-open.
- Keystore signatures and Play Integrity/attestation may be risk signals, not proof that a recitation happened or that a local event is truthful.

## Domain invariants

- 0 ≤ wallet balance ≤ 7,200 seconds.
- Each grant ≤ 1,800 seconds.
- Accepted balance = accepted grants − accepted spends + approved adjustments.
- Premium entitlement and Quran Reward balance are separate.
- Lease expiry (maximum 24 hours) is not reward expiry.
- Pending local entries are not server-confirmed entries.

## Options considered

1. Server-authoritative wallet with no offline spending.
2. Offline pending ledger with exclusive lease and explicit reserved exposure.
3. Client-signed events without reserved spending or orphaned-device recovery.

Option 2 remains the proposed direction to preserve Product Vision offline behavior, subject to Product Owner approval and technical verification. Option 3 is rejected as insufficient.

## Consequences

- Wallet correctness is a server transaction property, not a trusted client calculation.
- The offline grant/spend authority and recovery window are bounded by the proposal in ADR-0007.
- A missing/never-returning device can leave local unsynced events unrecoverable; the confirmed server balance remains preserved.
- An unresolved lease temporarily blocks wallet writes and a second offline lease.
- Offline grant/spend remains a production release gate.

## Validation / acceptance criteria

- See the detailed scenario matrix in [Reward settlement security test plan](../security/02-reward-settlement-test-plan.md): duplicate/replay, concurrent spend, grant/wallet/lease budgets, lease expiry, lost device, second-device attempt, clock rollback, reboot, late/out-of-order sync, rejected/unbacked spend, account isolation and interrupted transaction.
- Property/invariant tests verify all ledger transitions.
- No device signature is treated as proof of valid recitation.

## References

- [Android SystemClock](https://developer.android.com/reference/android/os/SystemClock)
- [Supabase database functions](https://supabase.com/docs/guides/database/functions)
- [Supabase RLS](https://supabase.com/docs/guides/database/postgres/row-level-security)
