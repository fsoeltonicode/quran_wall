# ADR-0006: Supabase grants, RLS, and transactional reward operations

**Date:** 15 December 2026  
**Status:** Proposed backend security baseline; applies before first migration

## Context

Quran Wall will use Supabase Auth/PostgreSQL/RLS/Edge Functions. Supabase changed Data API exposure defaults in 2026: new public schema tables are not automatically exposed by default for projects using the new behavior. RLS and Postgres GRANT govern different layers.

## Decision

- Keep internal wallet, lease, ledger, idempotency, and billing tables in a private/non-exposed schema unless the client has a clear direct access need.
- For every exposed table, explicitly declare least-privilege GRANTs and enable RLS. Do not assume RLS alone exposes or protects an API.
- Use owner-scoped predicates, not TO authenticated alone.
- Use database RPC for atomic grant/spend/reconciliation operations; Edge Functions for external orchestration such as Google Play purchase verification/RTDN processing.
- Prefer SECURITY INVOKER. If SECURITY DEFINER is genuinely required, use a non-exposed schema, empty search_path, schema-qualified objects, restricted EXECUTE grants, explicit auth/ownership validation, and security tests.
- Never embed service_role/secret keys in the mobile app.
- Never use user-editable user_metadata as the sole authorization source.
- Views exposed to clients must be evaluated for RLS semantics; use security_invoker views where supported or keep them private.

## Validation / acceptance criteria

- Migration review lists every table, schema, role grant, RLS policy, RPC function, function owner, SECURITY mode, search_path, and execute privilege.
- Tests prove a user cannot read/update another user's wallet, ledger, lease, gift, or task.
- Tests cover anonymous/authenticated/service roles, revoked and expired entitlements, child feature gates, and privilege escalation.
- No service_role or secret key appears in Flutter assets, APK, logs, or repository history.

## References

- [Supabase public table Data API exposure change](https://supabase.com/changelog/45329-breaking-change-tables-not-exposed-to-data-and-graphql-api-automatically)
- [Supabase database functions](https://supabase.com/docs/guides/database/functions)
- [Supabase RLS](https://supabase.com/docs/guides/database/postgres/row-level-security)
