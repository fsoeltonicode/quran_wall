# ADR-0005: Child and social features remain behind Indonesia compliance gates

**Date:** 15 December 2026  
**Status:** Proposed release gate; not a final legal classification

## Context

Quran Wall is designed for adults and has a restricted Family Mode beginning at age 3. Product Vision includes user connections and Quran tasks. Permenkomdigi No. 9 Tahun 2026 and Kepmen Komdigi No. 140 Tahun 2026 introduce child age assurance, account limits, risk self-assessment, and high-risk social-network provisions. Google Play also imposes UGC moderation rules.

## Decision

- Keep Product Vision social feature scope unchanged, but do not release social interactions by default.
- Put social graph, friend search, invite/connection, cross-account tasks, and user-generated material behind feature flags.
- Do not expose those functions to accounts under 16 in the initial implementation.
- Do not infer that Quran Wall is either automatically a social-network service or automatically exempt. Legal review must classify actual user flows and deployment.
- Complete a documented self-assessment per child-accessible product/feature, including contact with strangers, harmful content, child data, commercial targeting/payment, addiction, and psychological/physiological risks.
- Implement age assurance, age-band feature gate, guardian consent/supervision, child-safe defaults, account correction/dispute, and data minimization.
- For any UGC feature, require Terms acceptance before contribution, continuing moderation, report-content/user, blocking where interaction requires it, abuse escalation, and safeguards against monetization incentives.
- Purchases and subscriptions relating to child accounts are guardian-led; do not prompt children to buy or target them commercially.
- If legal/platform gates are not complete, ship reader-first child experience and keep social features disabled for that region/age cohort.

## Age bands captured for design

- 3–5
- 6–9
- 10–12
- 13–15
- 16–17

The exact permission/account rules must be applied from the official regulation and counsel review. The bands are not by themselves proof that every feature is permitted for each cohort.

## Consequences

- Social remains in product vision but may be deferred from initial release.
- Moderation requires an operational owner and escalation procedure, not only a database table.
- User-generated task content must be assessed under both Indonesian and Google Play rules.
- Child data retention, audio privacy, consent records, and deletion requests need separate requirements.

## Validation / acceptance criteria

- Counsel-reviewed feature-by-feature self-assessment.
- Documented age assurance and guardian-consent evidence flow.
- Backend authorization and RLS tests for all child feature gates.
- Terms, in-app report/block, moderation workflow, escalation/on-call, abuse logging, and retention implemented and tested.
- Store listing, Families/target audience, Data Safety and relevant declarations reviewed.

## References

- [Permenkomdigi No. 9 Tahun 2026](https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026)
- [Kepmen Komdigi No. 140 Tahun 2026](https://jdih.komdigi.go.id/produk_hukum/view/id/1008/t/keputusan-menteri-komunikasi-dan-digital-nomor-140-tahun-2026)
- [Google Play UGC policy](https://support.google.com/googleplay/android-developer/answer/9876937?hl=en)
