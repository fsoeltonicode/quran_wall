# ADR-0003: Quran Reward ledger and bounded offline spending

**Date:** 15 December 2026  
**Status:** Proposed design constraints; offline-spending implementation blocked pending settlement decision

## Context

Product baseline permits offline grant and spend while an account has a server-issued offline entitlement lease of up to 24 hours and one active offline device per account. Wallet cap is 120 minutes; each activity can grant up to 30 minutes; reward does not expire.

A device-bound key does not prove that Quran recitation occurred, the client log is honest, or an event occurred before lease expiry. Offline spending also creates server liability before synchronization.

## Decision

- Keep an append-only server ledger and append-only local pending journal/outbox.
- Use event IDs/idempotency keys, account/device/lease IDs, client sequence, session ID, model/policy version, unique constraints, and replay detection.
- Apply grant/spend atomically in PostgreSQL RPC/database function with row locking or equivalent concurrency protection.
- Do not implement client read-balance → calculate → write-balance.
- Define reserved offline spend authority and a hard maximum offline exposure before enabling offline spending.
- Do not issue another device lease while the previous lease is active or has unresolved pending transactions.
- Define orphaned/lost-device recovery, lease expiration, boot/reboot recovery, late events, out-of-order events, server rejection, and user correction policy.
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

Option 2 is the candidate needed to preserve the Product Vision offline behavior, but it is not approved for production until liability and recovery behavior are defined and tested. Option 3 is rejected as insufficient.

## Consequences

- Wallet correctness is a server transaction property, not a trusted client calculation.
- The maximum outstanding offline exposure must be bounded.
- A missing/never-returning device requires an explicit recovery policy before issuing another lease.
- Offline grant/spend remains a release gate.

## Validation / acceptance criteria

- Tests for duplicate/replayed event, concurrent spend, grant cap, wallet cap, lease expiry, lost device, second-device attempt, clock rollback, reboot, late sync, out-of-order sync, rejected event, and network interruption.
- Property/invariant tests verify all ledger transitions.
- No device signature is treated as proof of valid recitation.

## References

- [Android SystemClock](https://developer.android.com/reference/android/os/SystemClock)
- [Supabase database functions](https://supabase.com/docs/guides/database/functions)
- [Supabase RLS](https://supabase.com/docs/guides/database/postgres/row-level-security)
