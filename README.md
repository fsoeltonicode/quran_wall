# Quran App Blocker

**Official repository:** https://github.com/fsoeltonicode/quran_wall  
**Product baseline:** Product Vision v1.1 (Product Vision v1.0 retained as history)  
**Technical baseline:** Technical Feasibility v1.1  
**Initial repository baseline:** 15 December 2026

Quran App Blocker is an Android-first product intended to help users build a more consistent relationship with the Qur'an by turning selected digital distractions into access earned through Qur'an activities.

## Project status

<details>
<summary>Current milestone: M0 — Baseline, research revalidation, and working agreement</summary>

- [x] Product Vision v1.0 documented.
- [x] Technical Feasibility v1.0 retained as historical baseline; v1.1 research revalidation documented.
- [x] Product/technical baseline aligned and version labels reset for this repository.
- [x] AI coding-agent instructions and collaboration workflow documented.
- [ ] Flutter application scaffold created.
- [ ] Android CI checks enabled.
- [ ] APK build and downloadable GitHub Actions artifacts enabled.
- [ ] Android blocker and AI proof-of-concept gates completed.

**Important:** this repository currently contains the approved project baseline and working agreements. It does not yet contain the Flutter application source. CI/CD APK workflows will be added with the application scaffold so that every workflow is executable and testable.

</details>

## Authoritative product documents

The Markdown files in this repository are the canonical source for planning, product decisions, and AI-assisted implementation. Keeping one canonical text source prevents coding agents from reading a stale or conflicting copy.

| Document | Canonical baseline |
|---|---|
| 00 — Product Vision v1.1 | [Open](docs/baseline/00-product-vision-v1.1.md) |
| 00 — Product Vision v1.0 (history) | [Open](docs/baseline/00-product-vision-v1.0.md) |
| 01 — Technical Feasibility v1.1 | [Open](docs/baseline/01-technical-feasibility-v1.1.md) |

Start with [the documentation index](docs/README.md), [the independent research revalidation](docs/reviews/2026-12-15-independent-research-review.md), and [the AI coding instructions](AGENTS.md). Product Vision v1.0 and Technical Feasibility v1.0 are retained as historical baselines.

## Product direction at a glance

- **Launch strategy:** Indonesia first; global rollout by country readiness.
- **Platform:** Android first, Flutter UI with Kotlin for Android-specific capabilities.
- **Business model:** 3-day eligible trial, then Premium; initial Indonesia reference prices are Rp59.000/month and Rp499.000/year.
- **Family experience:** designed from age 3 with age-appropriate feature restrictions and guardian involvement; this is not approval to expose every feature to every age group.
- **Quran Reward:** shared 120-minute balance, maximum 30-minute grant per activity, no expiry; offline grant/use is supported through a local pending ledger and server reconciliation, subject to the 24-hour entitlement lease and one active offline device per account in the MVP.
- **AI:** on-device/offline remains PoC-only. Product Vision v1.1 records the Product Owner decision: Tilawa v3 Lite is the primary PoC candidate, Golden Quran Tasmee Engine is the Android-native comparator, and Abdou quran-asr-small is the ASR baseline. No production model is selected.
- **Safety:** fail-open and Emergency Access remain core principles. AccessibilityService is not considered production-approved until the relevant proof-of-concept and policy gates pass.

The detailed requirements, exceptions, and release gates are defined in the two baseline documents; this summary does not override them.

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

The workflow is intentionally not installed yet because the Flutter project scaffold does not exist. The next engineering milestone is to create the Flutter/Android project structure and then add a working CI workflow against real build targets.

## Repository conventions

- `docs/baseline/` — approved product and technical baselines.
- `docs/workflow/` — collaboration and CI/CD process.
- `docs/decisions/` — Architecture Decision Records (ADRs) for approved technical/product-impacting decisions.
- `AGENTS.md` — mandatory instructions for AI coding agents.
- `PROJECT_STATUS.md` — current milestone and delivery status.

All changes that affect approved product scope, monetization, age groups, reward rules, privacy, or launch strategy must be surfaced to the Product Owner and recorded in the appropriate document/ADR before implementation is treated as authoritative.


## Research revalidation

The technical baseline was revalidated on 15 December 2026 against current Android/Google Play, Flutter, Supabase, Indonesian child-protection regulations, and Quran AI model/license sources. See [Technical Feasibility v1.1](docs/baseline/01-technical-feasibility-v1.1.md) and the [full review report](docs/reviews/2026-12-15-independent-research-review.md). Product Vision v1.1 preserves the Product Vision v1.0 product scope and approved reward limits; the approved change is the AI PoC candidate priority.
