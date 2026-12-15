# Quran Wall — Consolidated Findings Register

**Review date:** 15 December 2026  
**Repository:** fsoeltonicode/quran_wall  
**Review branch:** codex/research-revalidation  
**Related PR:** [#1 — Revalidate Quran Wall technical baseline and release gates](https://github.com/fsoeltonicode/quran_wall/pull/1)  
**Review basis:** Source-based desk review of the PR diff, Technical Feasibility v1.1, Product Vision v1.0, the research revalidation report, and ADR-0001 through ADR-0006.

> **Review status:** Conditional approval for M1 foundation work and isolated PoCs. This is not a formal audit opinion, legal opinion, Google Play pre-approval, religious ruling, device-test report, or independent AI benchmark. No external human reviewers were interviewed for this review.

## 1. Executive assessment

The documentation demonstrates good awareness of the hardest risks in Quran Wall. The strongest areas are the Kotlin ownership direction for native state, explicit fail-open principles, transactional reward-ledger thinking, Supabase privilege separation, and the decision not to select an AI model from vendor metrics alone.

The principal weaknesses remain unresolved feasibility and policy gates and the absence of implementation evidence. The most material issue is the Android App Blocker: it is central to the product promise but still depends on a sensitive API, Android lifecycle behavior, OEM variation, and Google Play review. The offline Reward liability/settlement design has now been specified in ADR-0007 and supporting security documents on the current review branch; Product Owner sign-off and all engineering/device validation remain outstanding.

**Recommendation:** continue M1 only as a limited foundation milestone. Prove or retire the blocker approach before committing to full product implementation. The Reward design is ready for Product Owner review, but offline spending, production AI scoring, and child/social release must remain behind their respective approval and test gates.

## 2. Priority definitions

- **P0 — Critical:** could invalidate the core product promise or create unacceptable safety/policy risk. Must be addressed before the relevant PoC or release decision.
- **P1 — High:** material architecture, financial, privacy, legal, or trust risk. Must be resolved before the affected feature enters production.
- **P2 — Medium:** important completeness, consistency, operational, or engineering-readiness issue. Resolve in the stated milestone.
- **P3 — Low:** quality improvement or documentation refinement that does not independently block M1.

## 3. Consolidated findings

### F-01 — Core App Blocker feasibility and Google Play acceptance are unproven

**Priority:** P0  
**Area:** Android platform, Google Play, product feasibility  
**Evidence/location:** Technical Feasibility §5.3–§5.7, §13 Gate 0, §19.3; ADR-0002.

**Finding:** AccessibilityService is the central candidate for foreground detection/intervention, but the repository contains no Kotlin PoC, physical-device evidence, OEM test matrix, or Google Play pre-review. Prominent disclosure, affirmative consent, Play Console declaration/demo, and narrow deterministic behavior do not guarantee approval. UsageStatsManager is not an equivalent real-time blocker fallback.

**Impact:** The primary product promise may not be technically reliable or distributable through Google Play as currently conceived.

**Required action:**
1. Build a Kotlin-only, isolated PoC with a minimal allowlist and minimum event collection.
2. Validate the proposed intervention UI without relying on broad overlay access or background-launch workarounds.
3. Test service disable/revoke, Home/Back, Settings, Emergency Access, uninstall, crash, reboot, force-stop, recents, deep links, notifications, split screen, PiP, and OEM battery restrictions.
4. Prepare the exact disclosure, consent, Play Console declaration, demo, privacy wording, and policy rationale for review.
5. Define a lower-risk product fallback (for example, reminder/commitment mode) if the blocker cannot pass.

**Closure criteria:** documented device matrix and repeatable test results; clear fail-open behavior; policy review record; Product Owner go/no-go decision. Do not claim bypass-proof or guaranteed blocking.

### F-02 — AI shortlist is inconsistent across the technical baseline

**Priority:** P1  
**Area:** AI architecture, documentation consistency  
**Evidence/location:** Technical Feasibility §2.1, §6.2, §13 Gate 1, §14 versus §19.6, §19.10 and ADR-0004.

**Finding:** The older normative sections still identify Tilawa v2 Lite as the first PoC and quran-asr-small as comparator. The revalidation section and ADR-0004 instead identify Tilawa v3 Lite, Golden Quran Tasmee Engine, and quran-asr-small. Gate 1 still says to integrate v2.

**Impact:** Engineering may implement an obsolete shortlist, compare different models inconsistently, or rely on conflicting documentation.

**Disposition in consistency update:** Resolved at documentation level and superseded by a Product Owner decision. Product Vision v1.1 selects Tilawa v3 Lite as the primary PoC candidate, Golden Quran Tasmee Engine as the Android-native comparator, and Abdou quran-asr-small as ASR/transcription baseline only. Tilawa v2 Lite is no longer the active PoC priority. Technical Feasibility v1.1, ADR-0004, README, and the research report are aligned.

**Remaining gate:** run the approved benchmark protocol, validate licensing, and complete Quran-domain/device review. The production model remains unselected.

### F-03 — Local data ownership between Flutter and Kotlin is not fully reconciled

**Priority:** P1  
**Area:** Mobile architecture, persistence  
**Evidence/location:** Technical Feasibility §4.1–§4.2 and §14; ADR-0001.

**Finding:** The technical baseline describes SQLite/Drift or equivalent as the local data layer, while ADR-0001 proposes Kotlin-owned native state and evaluates Room 3.0 as the reward/blocker database. The rule that there must be one writable owner is correct, but the concrete boundary between Flutter persistence and Kotlin persistence is not yet specified.

**Impact:** Two writable copies of wallet/timer state can drift, cause race conditions, or overwrite offline events. Cross-layer migrations and recovery may become ambiguous.

**Required action:** Define a local persistence ownership map. At minimum, make one native component the sole writer for blocker/reward authoritative state. Define how Flutter reads a projection and sends commands through Pigeon. Explicitly state whether reader cache/bookmarks use a separate store, and how migrations/backups interact. Run a Room/Drift compatibility spike before pinning the choice.

**Disposition in consistency update:** Documentation-level ownership is now explicit in Technical Feasibility §4.1–§4.2, §10.2, §14, §19.2 and ADR-0001: Kotlin is the sole local writer for native blocker/reward state; a separate Flutter reader store is permitted only for reader-domain data. Room 3.0 remains a candidate pending compatibility spike.

**Remaining gate:** implementation tests, migration/recovery strategy, and proof that no dual-writer path exists.

### F-04 — Offline Reward liability and settlement design specified; implementation gate remains open

**Priority:** P1  
**Area:** Reward economy, backend transactions, fraud controls  
**Evidence/location:** Technical Feasibility §10.2, §13 Gate 4, §19.4; ADR-0003/ADR-0007; docs/security/.

**Finding:** The earlier gap is addressed at design level on this branch. ADR-0007 and the transaction contract specify a 7,200-second gross offline grant budget and a spend budget of lease-start confirmed balance + 7,200 seconds (maximum 14,400 seconds, limiting unbacked exposure to 7,200 seconds), a maximum 24-hour device-bound lease, one active/unresolved lease per account, a wallet-write lock, a 72-hour settlement grace, ordered idempotent event settlement, unbacked-spend treatment, reboot fail-open, and lost-device/orphan closure. The Product Owner approved the offline grant quota, spend ceiling formula and 72-hour recovery window on 15 December 2026. Final user-visible pending/rejection/review wording and runtime implementation remain outstanding.

**Impact:** Without PO sign-off and implementation, a lost/modified/non-returning device can still hold provisional authority that the product does not enforce. No production database or mobile code currently executes these rules.

**Required action:** Finalize the pending/rejected/review UX with the Product Owner, then implement the private schema, transactional server path, Kotlin local journal/outbox, device/lease binding, support runbook and feature flag. Keep production offline spending disabled until all tests pass.

**Closure criteria:** approved Product Owner parameters (recorded); final UX sign-off; reviewed migrations/GRANT/RLS/functions; property and invariant tests; passing replay/concurrency/reboot/lost-device/late-sync/rejection tests; and physical-device validation. A documentation-only proposal does not close the production gate.

### F-05 — Activity truth has an explicit bounded-trust policy; model and runtime validation remain open

**Priority:** P1  
**Area:** Trust model, AI, reward integrity  
**Evidence/location:** Technical Feasibility §7, §10.2, §19.4–§19.6; ADR-0003/ADR-0007; docs/security/00-reward-offline-threat-model.md.

**Finding:** The branch now defines the trust boundary explicitly: server-authenticated identity and accepted server ledger are authoritative; device signatures, Keystore, Play Integrity, monotonic time and hash chains are supporting integrity/risk signals only; SELF_CONFIRMED is a separate user-attestation path; UNCERTAIN/RETRY/ERROR/unsupported model versions do not grant. Production AI-based grants remain disabled pending a separate approved model/policy benchmark.

**Impact:** Offline event claims cannot be proven to represent a real recitation. A modified device may still fabricate provisional activity claims; the lease quotas bound exposure but do not eliminate fraud or false positives.

**Required action:** Obtain PO acceptance of the activity trust policy and user disclosure; implement versioned eligibility rules, duplicate-session controls, rate/risk limits and review/appeal; benchmark and approve the actual production model before enabling AI grants. Do not describe any client-side mechanism as fraud-proof.

**Closure criteria:** PO-approved policy; implementation tests for all activity states and duplicate/replay handling; independent model benchmark and production version allowlist; support/appeal process. Design is specified, but runtime behavior is not yet verified.

### F-06 — Child/social classification and age rules need a feature-by-feature legal decision

**Priority:** P1  
**Area:** Indonesian child protection, privacy, social features  
**Evidence/location:** Technical Feasibility §9, §10.6, §19.7; ADR-0005; Product Vision §10 and §14.

**Finding:** The report appropriately avoids declaring Quran Wall automatically in or out of the social-network category. ADR-0005 proposes disabling social functions for users under 16 as an interim conservative control. That must not be mistaken for a final statement of law for every feature or age band. The regulations described in the research apply age and consent requirements according to the actual service risk/classification; the treatment of 16–17 and the risk status of the actual Quran Wall interactions also require formal interpretation.

**Impact:** The project could either expose children to prohibited/high-risk interactions or unnecessarily conflict with the approved family product scope.

**Required action:**
1. Create a feature-by-age-by-region matrix for friend search, invitations, connections, shared tasks, user uploads, messaging (if any), leaderboards, public profiles, and purchases.
2. Obtain Indonesian counsel's written classification against the actual interaction flows and current implementing rules.
3. Treat the under-16 social shutdown as an interim release restriction until counsel signs off, not as a universal legal conclusion.
4. Define age assurance, guardian consent, account correction/dispute, deletion, and audit evidence.

**Closure criteria:** counsel-reviewed feature matrix and Product Owner-approved release configuration per age cohort and region.

### F-07 — No consolidated privacy architecture and threat model is present

**Priority:** P1  
**Area:** Privacy, security, child safety, data governance  
**Evidence/location:** Technical Feasibility §10–§12 and §13 Gate 6; report scope limitations; ADR-0005/0006.

**Finding:** Privacy principles exist, but there is no single data inventory, end-to-end data-flow diagram, threat model, or retention/deletion matrix covering identity, child/guardian records, voice/audio, AI outputs, Quran progress, social activity, reward ledger, purchase events, and device signals.

**Impact:** The team may collect excessive data, retain information longer than intended, expose child/voice data, or omit deletion obligations across processors and backups.

**Required action:** Create a privacy and security package containing data classification, purpose/legal basis, data-flow map, data residency/vendor list, access matrix, retention and deletion schedule, consent records, encryption/key handling, log redaction, incident response, and abuse reporting. Default to on-device audio processing and avoid server upload unless a documented need and consent exist.

**Closure criteria:** reviewed data inventory and threat model, approved retention matrix, deletion test plan, and documented security/privacy owners.

### F-08 — AI benchmark figures are self-reported and not directly comparable

**Priority:** P1  
**Area:** AI quality, model selection, religious trust  
**Evidence/location:** Technical Feasibility §6.2, §19.6; report §3.5; ADR-0004.

**Finding:** All cited model metrics are developer/model-card claims. The candidates use different datasets, tasks, and evaluation conditions. Tilawa v3 and Golden Quran do not necessarily measure the same outcome; quran-asr-small is an ASR baseline, not a complete Tajweed or memorization scorer. Child voices and some recitation conditions are not covered.

**Impact:** Choosing a model from headline percentages could lead to false correction, missed mistakes, poor performance on ordinary phones, and unjustified reward decisions.

**Required action:** Use one blind speaker-disjoint benchmark with human-reviewed labels, contamination checks, standardized normalization, and separate strata for adult/child (only with appropriate consent), phone/studio, noise, tempo, pauses, reciter skill, and supported qira'at. Measure false positives/negatives, uncertainty, calibration, latency, RAM, CPU, battery, thermal behavior, and crash rate. Use qualified Quran reviewers for the error taxonomy and labelled samples.

**Closure criteria:** reproducible benchmark report, confidence intervals, device results, reviewer sign-off on labels, and an explicit supported-scope statement. No production model selection before this gate.

### F-09 — AI and third-party licensing require a complete asset-level rights register

**Priority:** P1  
**Area:** Intellectual property, model distribution  
**Evidence/location:** Technical Feasibility §6.6, §7, §19.6; ADR-0004.

**Finding:** The documentation has improved license notes, including distinct treatment of code, weights, and upstream Tanzil-derived assets. It still needs a complete bill of materials for every model dependency and Quran-related asset. A repository license alone does not establish rights for weights, tokenizer, training data, reference text, audio, SDK, runtime, and redistribution.

**Impact:** Paid distribution, modified weights, bundled assets, or offline downloads may breach upstream terms if obligations are missed.

**Required action:** Maintain an asset-level register with origin, version/hash, owner, code license, weight license, dataset terms, attribution text, share-alike obligations, redistribution rights, commercial permission, and country/offline restrictions. Have counsel review ambiguous terms before bundling.

**Closure criteria:** signed-off SBOM/rights register and attribution/notices included in the app and repository.

### F-10 — Supabase security design has not been tested against a real schema

**Priority:** P1  
**Area:** Backend security, authorization, financial integrity  
**Evidence/location:** Technical Feasibility §10.4, §19.5; ADR-0006.

**Finding:** The GRANT/RLS distinction, private schema approach, least privilege, and atomic SQL operations are sound recommendations. But there are no migrations, policies, RPCs, authorization tests, or live project inspection in this PR.

**Impact:** A documentation-only security baseline can still become insecure when translated into actual grants, policies, views, RPC functions, or Edge Functions.

**Required action:** Before backend production use, prepare a schema and privilege matrix. Test owner isolation for wallet, ledger, lease, gift, task, social, guardian and child-profile records. Audit function owner, SECURITY INVOKER/DEFINER, search_path, EXECUTE grants, views, service_role usage, and secret exposure. Never embed service_role or secrets in the mobile app.

**Closure criteria:** reviewed migrations and automated tests for anonymous/authenticated/service roles, cross-user access, privilege escalation, revoked entitlements, and child feature gating.

### F-11 — Billing and Gift Premium still need a finalized product/platform contract

**Priority:** P1  
**Area:** Billing, monetization, entitlements  
**Evidence/location:** Technical Feasibility §8, §13 Gate 3 and Gate 5; report §3.7.

**Finding:** Server-side purchase verification, pending-state handling, RTDN re-query, refund/revoke handling, and idempotency are identified. However, the exact Gift SKU/one-time product treatment, eligibility, redemption, expiry, FIFO grant behavior, subscription interaction, and queue behavior remain partly open. Billing Library 9.2.1 and target API 36+ are date-stamped research observations, not permanent pins.

**Impact:** Incorrect entitlement behavior, Play policy rejection, unexpected renewal or gift semantics, and user disputes.

**Required action:** Define a BillingGateway contract and entitlement state machine. Resolve Gift's Play product classification with current documentation/policy review. Test purchase pending, acknowledgement, duplicate tokens, cancellation, grace, account hold, refund/revoke, restore, RTDN delay, offline cache, and regional catalog behavior. Recheck toolchain/library versions at implementation time.

**Closure criteria:** approved product rules, compatibility spike, backend purchase verification, RTDN flow, and full lifecycle test results.

### F-12 — Quran text, translation, font, and audio rights need asset-by-asset clearance

**Priority:** P1  
**Area:** Quran content integrity, licensing, offline distribution  
**Evidence/location:** Technical Feasibility §7, §13 Gate 2, §19.10; Product Vision §9.

**Finding:** The baseline correctly recognizes that free-to-read does not automatically mean commercially redistributable or cacheable offline. However, each Qur'an text edition, translation, font, recitation audio, metadata and offline asset still needs explicit provenance and permitted use.

**Impact:** Content may be inaccurate, modified without authorization, or distributed outside its licensing/attribution terms.

**Required action:** Build a Quran content registry and rights matrix. Record exact edition/riwayah, source URL, checksum/version, transformation policy, attribution, commercial/offline/caching rights, territory, and update process. Validate text integrity and metadata with qualified reviewers. Keep content versions immutable after validation; correct through controlled releases.

**Closure criteria:** content package validation report and cleared/blocked asset register before any commercial or offline bundle ships.

### F-13 — Package visibility and target-app catalog require a controlled release workflow

**Priority:** P2  
**Area:** Android package visibility, privacy, catalog operations  
**Evidence/location:** Technical Feasibility §5.2, §19.3; ADR-0002.

**Finding:** The allowlist approach avoids broad package inventory and QUERY_ALL_PACKAGES, but Android package visibility does not automatically enumerate all apps in broad categories such as Games or Social. New package targets may require a manifest change and app update.

**Impact:** The UI may promise support for apps the installed build cannot actually query or detect; catalog updates may not take effect immediately.

**Required action:** Keep an approved package registry with package name, category, territory, verification status, supported app/build version, and manifest declaration state. Define a release/update process for additions and removals. Do not collect or upload a full installed-app inventory.

**Closure criteria:** package manifest test suite and user-visible supported/not-supported behavior verified on target Android versions.

### F-14 — OEM, lifecycle, reboot, and time behavior require a defined device support matrix

**Priority:** P2  
**Area:** Android reliability, QA  
**Evidence/location:** Technical Feasibility §5.5–§5.7, §11.1, §19.2–§19.4; ADR-0001/0002/0003.

**Finding:** The document lists important test cases, but there are no actual results or explicit minimum device support commitments. Foreground events, service survival, background activity launches, battery restrictions, multi-window, and reboot recovery vary across Android versions and OEM builds.

**Impact:** A feature may work on a developer device but fail for ordinary users, potentially leaving a blocker in a stale or unsafe state.

**Required action:** Define Android version/OEM/low-memory/low-end device matrix, supported vs best-effort states, diagnostic logs with privacy controls, upgrade/reboot scenarios, and explicit OFF, DEGRADED, UNSUPPORTED, and BLOCKING transitions. Fail-open whenever state is uncertain.

**Closure criteria:** tested device matrix, lifecycle regression suite, documented limitations, and support policy.

### F-15 — Technical Feasibility v1.1 is an additive patch, not yet a fully reconciled canonical specification

**Priority:** P1  
**Area:** Documentation and engineering governance  
**Evidence/location:** Technical Feasibility §2–§18 versus new §19 and ADRs.

**Finding:** The new §19 says it supersedes conflicting technical recommendations, but older active sections still contain operational instructions that contradict the updated decisions (most visibly the AI shortlist). Similar cross-section conflicts may remain for persistence ownership and feature gates.

**Impact:** Engineers and future agents may follow different parts of the same current baseline.

**Required action:** Reconcile each active section in place. Keep v1.0 as a separate historical document, but make v1.1 read consistently from beginning to end. Add a decision register with status (baseline, proposed, PoC required, blocked, superseded), owner, and approval date.

**Closure criteria:** no contradictory active instructions; historical recommendations clearly labelled as superseded; index and decision register point to one source of truth.

### F-16 — The independent review label needs to distinguish desk review from external human assurance

**Priority:** P2  
**Area:** Review governance, assurance  
**Evidence/location:** research review report, PR title/body, baseline metadata.

**Finding:** The report is transparent that no external human experts were contacted and no legal counsel, religious authority, device lab, independent benchmark team, Google Play pre-approval, or production Supabase review was performed. The title Independent Research Revalidation could still be read as a formal third-party audit by some readers.

**Impact:** Stakeholders may overestimate the degree of external assurance.

**Required action:** Prefer a title such as Source-Based Technical Research Revalidation and consistently state that this is a desk review using multiple disciplinary lenses. Keep a separate future sign-off column for Android/Play policy, Indonesian legal counsel, Quran content/religious review, privacy/security, and independent AI evaluation.

**Closure criteria:** report metadata, README and PR wording accurately describe the review type and remaining external sign-offs.

### F-17 — Social moderation needs an operating model, not only technical controls

**Priority:** P1  
**Area:** UGC safety, child safety, operations  
**Evidence/location:** Technical Feasibility §9, §13 Gate 5–6; ADR-0005; Product Vision §10.

**Finding:** Terms, report/block, moderation queue, and feature flags are identified, but there is no defined operating owner, moderation hours, severity taxonomy, escalation path, response target, appeal process, evidence retention, or emergency handling.

**Impact:** A report/block UI without a functioning moderation operation is insufficient for a live UGC/social feature, especially where children may be involved.

**Required action:** Design moderation workflows, severity tiers, escalation/on-call ownership, abuse reporting and appeals, block semantics, repeat-offender actions, evidence handling, retention limits, and child-safety escalation. Start with the smallest interaction surface possible.

**Closure criteria:** approved moderation SOP, named accountable owner, operational test, and feature-specific UGC policy review.

### F-18 — M1 and release engineering have no implementation evidence yet

**Priority:** P2  
**Area:** Engineering readiness, delivery  
**Evidence/location:** PROJECT_STATUS.md, README, research report §2 and §5.

**Finding:** The repository currently contains documentation only. Flutter/Android source, Pigeon generation, CI, test suites, Supabase migrations, device PoCs, Billing integration, AI integration, APK, and signed release artifacts do not exist in the reviewed change set.

**Impact:** The project remains at planning/baseline stage; a Conditional GO must not be confused with a validated working product.

**Required action:** Keep M1 narrowly scoped: Flutter shell, Kotlin module skeleton, Pigeon API, environment example, formatter/analyzer/unit-test setup, CI PR checks, debug APK, and an install smoke test on a physical device. Do not enable production blocker, wallet spend, AI scoring, billing, or social features in the scaffold.

**Closure criteria:** reproducible CI, passing tests, installable debug APK, device smoke-test record, and updated project status.

### F-19 — Product and technical decisions need a single open-decision register with owners

**Priority:** P2  
**Area:** Product governance, scope control  
**Evidence/location:** Technical Feasibility §15–§16, ADR-0001–0006, Product Vision §20–§21.

**Finding:** Multiple decisions remain open across AI thresholds/qira'at, child audio use, minSdk, persistence choice, blocker policy pathway, gift SKU/queue, offline lease recovery, social age matrix, and model license scope. They are distributed across sections and ADRs.

**Impact:** Decisions can be made implicitly during implementation, creating scope drift or unrecorded product changes.

**Required action:** Establish an open-decision register with ID, question, options, recommendation, decision owner, due milestone, dependency, status, and approval record. Preserve Product Vision v1.0 as the source of truth for already-approved product scope, pricing, wallet limits, and launch strategy.

**Closure criteria:** all open decisions are visible, assigned, and statused; no implementation silently changes an approved product rule.

### F-20 — No formal Quran content/domain validation protocol is defined for AI outputs

**Priority:** P1  
**Area:** Quran domain quality, AI trust  
**Evidence/location:** Technical Feasibility §6–§7, §19.6; ADR-0004.

**Finding:** The report calls for human-reviewed labels and qualified Quran reviewers, but does not yet specify the reviewer qualifications, adjudication process, handling of multiple riwayat/recitation styles, or how disagreements are resolved.

**Impact:** A model may label legitimate recitation variation as an error or present advisory feedback as a definitive religious judgement.

**Required action:** Define the review panel competency requirements (for example, qualified Quran/recitation educators for the chosen scope), label handbook, dual-review/adjudication process, supported riwayah/qira'at and pronunciation rules, and prohibited claims in UI. Keep AI guidance advisory and allow uncertainty/manual confirmation.

**Closure criteria:** approved label handbook, reviewer roster/qualifications, adjudication protocol, and user-facing limitation language.

## 4. Fix plan and exit gates

### Before PR #1 is treated as an approved technical baseline

1. **F-02:** execute the approved Tilawa v3 PoC benchmark and close any remaining model-evaluation evidence gaps.
2. **F-03:** resolve the local persistence ownership map.
3. **F-06:** clarify that under-16 social gating is an interim conservative control pending legal classification.
4. **F-15:** remove active-section contradictions and establish statuses.
5. **F-16:** accurately label the review as source-based desk research, not external human audit.
6. **F-19:** create the open-decision register.

### Before or during M1 and isolated PoCs

1. **F-01:** execute Gate 0 blocker feasibility PoC as a separate decision gate.
2. **F-13:** implement the package registry/manifest validation approach.
3. **F-14:** define and start the Android/OEM device matrix.
4. **F-18:** implement only the app shell, native skeleton, Pigeon, CI, tests, and debug APK.

### Before any production feature release

- **Blocker:** F-01, F-13, F-14.
- **Reward:** F-04 and F-05, plus F-10 security tests.
- **AI:** F-08, F-09, F-20.
- **Family/social:** F-06, F-07, F-17.
- **Billing/Gift:** F-11 and F-10.
- **Reader/audio/content:** F-12 and F-07.
- **Overall:** F-18 and F-19.

## 5. Reviewer decision

| Scope | Decision |
|---|---|
| Research/document quality | Acceptable with corrections |
| PR #1 as canonical final baseline | Request changes |
| M1 scaffold and CI foundation | Conditional GO |
| Isolated blocker PoC | GO to test, not GO to production |
| Offline reward spending | Design specified on review branch; PO sign-off, backend/mobile implementation and Gate 4 tests still required; NO-GO for production |
| Production AI scoring | NO-GO pending independent benchmark and content-domain review |
| Child/social release | NO-GO pending legal classification, age/guardian controls, and operating moderation |
| Production release | NO-GO |

**Overall assessment:** Quran Wall is technically plausible as a staged product, but its core blocker promise remains a major feasibility risk. The Reward offline security and settlement model is now documented as a proposal, not implemented or PO-approved. The next steps are to review that proposal, prove the blocker, implement/test the server-authoritative ledger and bounded lease, and establish privacy/child-safety controls before production commitments.

## 5A. Privacy and child-safety documentation update — 15 December 2026

A proposed remediation package has now been prepared on branch `codex/privacy-child-safety`:

- **F-06:** SEC-12 and the ADR-0005 clarification distinguish the exact account-age rules from the separate high-risk social-networking rule. Product Owner and Indonesian counsel must approve the actual service/feature classification and proposed interim child social restrictions.
- **F-07:** SEC-10 and SEC-11 provide the end-to-end threat model, field inventory, data flows, access matrix, processor register, proposed retention/deletion controls, rights-request process and incident response design. These are not an implemented DPIA, deployed control set or approved statutory retention schedule.
- **F-17:** SEC-12 and SEC-13 define a proposed severity taxonomy, minimum report/block expectations, escalation and evidence handling, plus tests. No staffed moderation owner, coverage schedule, operational SOP or live report service has been established; child UGC/social remains disabled.

**Disposition:** documentation design gap materially addressed, implementation/legal/operational findings remain OPEN. Do not mark F-06, F-07 or F-17 closed until the documented counsel/PO decisions, risk assessment and regulatory process, DPIA, technical tests and operating evidence are complete.

## 6. Review limitations

This register is based on repository documentation and cited public primary sources available in the current review. It does not establish that:
- Android code works on a physical device;
- Google Play will approve the final AccessibilityService use;
- Supabase production settings and policies are correct;
- any AI benchmark has been independently reproduced;
- legal classification under Indonesian law has been formally determined by counsel;
- Quran text, translations, fonts, audio, and model assets have all been legally cleared;
- the system has passed security, penetration, privacy, or operational testing.

These limitations should remain visible until the respective evidence is produced.
