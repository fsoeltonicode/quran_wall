# Documentation Index

## Approved baselines

- [00 — Product Vision v1.1](baseline/00-product-vision-v1.1.md) — current canonical product baseline, including the Product Owner-approved Tilawa v3 Lite PoC priority.
- [00 — Product Vision v1.0](baseline/00-product-vision-v1.0.md) — historical product baseline, retained for decision history.
- [01 — Technical Feasibility v1.1](baseline/01-technical-feasibility-v1.1.md) — current technical baseline aligned to Product Vision v1.1. The [Technical Feasibility v1.0 document](baseline/01-technical-feasibility-v1.0.md) is retained as historical baseline.

**Source-of-truth rule:** the Markdown baseline files are authoritative. Update them first whenever the Product Owner approves a change. Keep any external reading/print copy synchronized, but do not maintain a conflicting copy in this repository.

## Consolidated findings register

- [External review findings register — 15 December 2026](reviews/2026-12-15-consolidated-findings-register.md) — 20 prioritized findings, impacts, corrective actions, closure criteria, and release gates.

## Research review

- [Independent research revalidation — 15 December 2026](reviews/2026-12-15-independent-research-review.md) — source-based review across Android, Google Play, Flutter/Kotlin, Supabase/PostgreSQL, Quran AI, and Indonesian child-safety requirements.

## Gate 0 — Android App Blocker

- [Android blocker design and proof plan](gate0/00-android-blocker-design.md) — detection-only first sub-gate, safety boundaries, architecture and exit criteria.
- [Manual device test plan](gate0/01-manual-device-test-plan.md) — physical-device test cases; results remain Not run until observed.
- [Google Play policy review checklist](gate0/02-google-play-policy-review-checklist.md) — preparation checklist, not a submission or approval.
- [CI build result](gate0/03-ci-build-result.md) — successful unit-test and debug APK assembly tasks; physical-device tests remain pending.
- [Intervention design options](gate0/04-intervention-design-options.md) — overlay vs reminder/background launch, safety invariants, state machine and separate Stage 2 gates.
- [Standalone Kotlin PoC](../poc/android-blocker/README.md) — one-package foreground detection test, no blocking or overlay.

## Gate 4 — Quran Reward offline security and transactions

- [Offline Reward threat model](security/00-reward-offline-threat-model.md) — assets, trust boundaries, abuse cases, risk controls and residual risks.
- [Offline lease, ledger and settlement contract](security/01-offline-reward-transaction-contract.md) — lease quotas, idempotency, ordered settlement, lost-device recovery, server authority and API/data contracts.
- [Reward settlement security test plan](security/02-reward-settlement-test-plan.md) — unit/property, concurrency, RLS, replay, reboot, late-sync and device acceptance scenarios; tests are not yet run.

## Privacy, security and child safety — proposed Gate 6 package

- [System threat model](security/10-system-threat-model.md) — 25 end-to-end threats, trust boundaries, STRIDE coverage, mandatory invariants and feature release gates.
- [Privacy data inventory and lifecycle controls](security/11-privacy-data-inventory-and-controls.md) — purpose and data classification, data flow, processor register, access matrix, provisional retention/deletion, DSR and incident response.
- [Child safety and age assurance](security/12-child-safety-and-age-assurance.md) — current Indonesian legal framework, age/account rules, feature-by-age proposal, guardian verification and safeguarding operations.
- [Security, privacy and child-safety test plan](security/13-security-privacy-child-safety-test-plan.md) — 45 planned privacy, task-status, backend and Android security scenarios; not yet executed.
- [Child feature risk-assessment register](security/14-child-feature-risk-assessment-register.md) — lean seven-dimension assessment for the limited status-only task feature; not submitted or approved.
- [Task status sharing contract](security/15-task-status-sharing-minimal-data-contract.md) — fixed task label and BELUM SELESAI / SELESAI only; no audio, transcript, score, chat or public profile.

## Architecture Decision Records

- [ADR-0001 — Flutter–Kotlin boundary](decisions/ADR-0001-flutter-kotlin-boundary.md)
- [ADR-0002 — AccessibilityService PoC gate](decisions/ADR-0002-accessibilityservice-poc-gate.md)
- [ADR-0003 — Offline Reward ledger](decisions/ADR-0003-offline-reward-ledger.md)
- [ADR-0004 — Quran AI model evaluation](decisions/ADR-0004-quran-ai-model-evaluation.md)
- [ADR-0005 — Child and social release gates](decisions/ADR-0005-child-social-release-gates.md)
- [ADR-0006 — Supabase security baseline](decisions/ADR-0006-supabase-security-baseline.md)
- [ADR-0007 — Bounded offline Reward authority and atomic settlement](decisions/ADR-0007-offline-reward-security-settlement.md) — approved policy parameters; implementation remains gated.
- [ADR-0008 — Privacy-by-design and minimal child task status](decisions/ADR-0008-privacy-and-child-safety-architecture.md) — records the Product Owner's status-only sharing direction; implementation and legal review pending.

## Working method

- [Vibe Coding Protocol](workflow/VIBE_CODING_PROTOCOL.md)
- [ADR Template](decisions/ADR-TEMPLATE.md)

## Future documents

As the project advances, add PRD, SRS, System Architecture, database/ERD, API contracts, threat model, test strategy, release checklist, and operational runbooks. These must trace back to the approved baselines and Product Owner decisions.
