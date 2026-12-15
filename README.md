# Quran App Blocker

**Official repository:** https://github.com/fsoeltonicode/quran_wall  
**Product baseline:** Product Vision v1.1 (Product Vision v1.0 retained as history)  
**Technical baseline:** Technical Feasibility v1.1  
**Initial repository baseline:** 15 December 2026

Quran App Blocker is an Android-first product intended to help users build a more consistent relationship with the Qur'an by turning selected digital distractions into access earned through Qur'an activities.

## Project status

<details>
<summary>Current milestone: Gate 0 — Android foreground-detection PoC</summary>

- [x] Product Vision v1.1 and Technical Feasibility v1.1 established as current baselines.
- [x] Product Owner approved Tilawa v3 Lite as the primary AI PoC candidate.
- [x] ADR-0001 through ADR-0006 and Consolidated Findings Register merged to main.
- [x] Offline Reward security model (ADR-0007, threat model, lease/settlement contract and test plan) prepared and policy parameters approved by Product Owner on 15 December 2026; implementation/testing remains pending.
- [ ] Privacy and child-safety package SEC-10–SEC-15 + ADR-0008 drafted on review branch. Task sharing is limited to BELUM SELESAI / SELESAI; implementation, guardian/age gates and legal assessment remain pending.
- [x] Standalone Kotlin Gate 0 detection-only PoC added.
- [x] GitHub Actions workflow added for PoC unit tests and debug APK build.
- [x] PoC unit-test task and debug APK build completed in GitHub Actions.
- [x] Debug APK artifact uploaded.
- [ ] PoC installed and tested on physical Android/OEM devices.
- [ ] AccessibilityService policy/privacy assessment and Gate 0 decision completed.
- [ ] Flutter product application scaffold and its separate CI pipeline created.

**Important:** the repository contains a standalone Gate 0 Android detector PoC, not the integrated Quran Wall application. The PoC observes only one explicitly declared test package and does not block apps. The Flutter product application source and its own CI/APK pipeline have not yet been created.

</details>

## Authoritative product documents

The Markdown files in this repository are the canonical source for planning, product decisions, and AI-assisted implementation. Keeping one canonical text source prevents coding agents from reading a stale or conflicting copy.

| Document | Canonical baseline |
|---|---|
| 00 — Product Vision v1.1 | [Open](docs/baseline/00-product-vision-v1.1.md) |
| 00 — Product Vision v1.0 (history) | [Open](docs/baseline/00-product-vision-v1.0.md) |
| 01 — Technical Feasibility v1.1 | [Open](docs/baseline/01-technical-feasibility-v1.1.md) |

Start with [the documentation index](docs/README.md), [the independent research revalidation](docs/reviews/2026-12-15-independent-research-review.md), and [the AI coding instructions](AGENTS.md). Product Vision v1.0 and Technical Feasibility v1.0 are retained as historical baselines.

## Gate 0 — Android PoC

The [standalone PoC](poc/android-blocker/README.md) and [Gate 0 design](docs/gate0/00-android-blocker-design.md) are in progress. This is a detection-only test for one package; it does not block, close, overlay, or interfere with another app. Physical-device tests and policy assessment are still pending. See the [manual test plan](docs/gate0/01-manual-device-test-plan.md) and [Google Play preparation checklist](docs/gate0/02-google-play-policy-review-checklist.md).

The [Gate 0 GitHub Actions workflow](.github/workflows/android-blocker-poc.yml) is separate from the future Flutter application build pipeline. The latest successful [debug APK build](https://github.com/fsoeltonicode/quran_wall/actions/runs/49533185372) includes passing unit-test and assemble tasks; physical-device validation is still pending.

## Product direction at a glance

- **Launch strategy:** Indonesia first; global rollout by country readiness.
- **Platform:** Android first, Flutter UI with Kotlin for Android-specific capabilities.
- **Business model:** 3-day eligible trial, then Premium; initial Indonesia reference prices are Rp59.000/month and Rp499.000/year.
- **Family experience:** designed from age 3 with age-appropriate feature restrictions and guardian involvement; this is not approval to expose every feature to every age group.
- **Quran Reward:** shared 120-minute balance, maximum 30-minute grant per activity, no expiry; offline grant/use is supported through a local pending ledger and server reconciliation, subject to the 24-hour entitlement lease and one active offline device per account in the MVP.
- **AI:** on-device/offline remains PoC-only. Product Vision v1.1 records the Product Owner decision: Tilawa v3 Lite is the primary PoC candidate, Golden Quran Tasmee Engine is the Android-native comparator, and Abdou quran-asr-small is the ASR baseline. No production model is selected.
- **Safety:** fail-open and Emergency Access remain core principles. AccessibilityService is not considered production-approved until the relevant proof-of-concept and policy gates pass.

The detailed requirements, exceptions, and release gates are defined in the two baseline documents; this summary does not override them. The proposed Gate 4 security model is indexed in [docs/security](docs/README.md#gate-4--quran-reward-offline-security-and-transactions). Policy parameters are approved, but the mobile wallet, Supabase schema/RPCs, and offline spending have not been implemented or approved for production.

## Privacy and task-status sharing

Task sharing is intentionally minimal: participants see only a fixed task label and **BELUM SELESAI / SELESAI**. No voice, audio, transcript, score, detailed reading history, chat, attachments, public feed or leaderboard is shared. Only the task participant, assigner and permitted guardian can view the status. The task record remains private personal data, so age/guardian requirements and server-side authorization still apply. See [SEC-15](docs/security/15-task-status-sharing-minimal-data-contract.md) and [ADR-0008](docs/decisions/ADR-0008-privacy-and-child-safety-architecture.md). This limited feature is not subject to a blanket under-18 shutdown by this product proposal; its exact legal profile remains to be validated.

## Collaboration model

The Product Owner gives product direction, reviews the working app, tests downloadable builds, and decides whether a change meets expectations. The AI coding agent performs the engineering work, writes and runs tests, maintains documentation, and prepares reviewable changes.

Read [AGENTS.md](AGENTS.md) and [the Vibe Coding Protocol](docs/workflow/VIBE_CODING_PROTOCOL.md) before implementation work. The intended delivery loop is:

1. Clarify the user-visible outcome and acceptance criteria in plain language.
2. Implement on a task branch, not directly on `main`.
3. Run automated checks and produce a downloadable APK when the app scaffold/build pipeline exists.
4. Provide a plain-language summary, test instructions, known limitations, and the APK artifact.
5. Product Owner reviews the app/build and gives direction; approved work is merged to `main`.

## CI/CD and APK delivery

The planned GitHub Actions pipeline will run formatting, static analysis, tests, and Android builds on pull requests and mainline updates. Test APKs will be published as downloadable workflow artifacts. Release builds will use protected GitHub Actions secrets for signing; signing keys and service-role credentials must never be committed to this repository.

A dedicated workflow now builds/tests the isolated Gate 0 PoC. The Flutter product application workflow is still pending because the integrated Flutter/Android project scaffold does not exist yet.

## Repository conventions

- `docs/baseline/` — approved product and technical baselines.
- `docs/workflow/` — collaboration and CI/CD process.
- `docs/decisions/` — Architecture Decision Records (ADRs) for approved technical/product-impacting decisions.
- `AGENTS.md` — mandatory instructions for AI coding agents.
- `PROJECT_STATUS.md` — current milestone and delivery status.

All changes that affect approved product scope, monetization, age groups, reward rules, privacy, or launch strategy must be surfaced to the Product Owner and recorded in the appropriate document/ADR before implementation is treated as authoritative.


## Research revalidation

The technical baseline was revalidated on 15 December 2026 against current Android/Google Play, Flutter, Supabase, Indonesian child-protection regulations, and Quran AI model/license sources. See [Technical Feasibility v1.1](docs/baseline/01-technical-feasibility-v1.1.md) and the [full review report](docs/reviews/2026-12-15-independent-research-review.md). Product Vision v1.1 preserves the Product Vision v1.0 product scope and approved reward limits; the approved change is the AI PoC candidate priority.
