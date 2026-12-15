# ADR-0008: Privacy-by-Design and Child-Safety Architecture

**Date:** 15 December 2026  
**Status:** Proposed — Product Owner decision and Indonesian counsel review required  
**Decision owner:** Product Owner  
**Related:** Product Vision v1.1; Technical Feasibility v1.1; ADR-0005, ADR-0006, ADR-0007; SEC-10 through SEC-13

## Context

Quran Wall is intended to include Family Mode from age 3 and may process child personal data, guardian consent, Quran activity, optional microphone audio/AI outputs, device signals, Reward transactions and (in a later gate) social tasks/UGC. Existing baseline principles are distributed across documents; a field-level inventory, end-to-end threat model, retention/deletion model and executable child-safety gates were missing.

The legal baseline now includes PP No. 17/2025, Permenkomdigi No. 9/2026, Kepmen Komdigi No. 142/2026 as amended by Kepmen No. 219/2026, and UU No. 27/2022. The exact classification of Quran Wall's service and feature flows, including whether specific social functions meet the regulated social-networking definition, requires Indonesian legal review and the applicable PSE self-assessment/verification process.

## Proposed decision

1. Adopt SEC-10 through SEC-14 as the proposed cross-product security, privacy, child-safety and verification package.
2. Treat child personal data, guardian evidence, voice/recitation context, Quran reading history, blocker signals, Reward records and social safety cases as Restricted internally; secrets and authentication material remain Secret.
3. Keep raw audio and full transcript on-device and short-lived. No cloud upload, third-party telemetry, voice identity, biometric matching or model-training reuse by default.
4. Require purpose-specific, versioned guardian consent for child personal-data processing. Guardian consent is not a substitute for age/risk eligibility, a lawful feature profile, platform policy or child-safe design. A child's understandable assent is an additional safeguard for sensitive optional activity, not a replacement for guardian consent.
5. Require server-side age-band, guardian relationship, current consent-scope and feature-release checks for every child-accessible endpoint, RPC, realtime channel, background job and export. Unknown/disputed/expired age assurance or missing consent must not default to adult access.
6. Keep child social discovery, friend search, invitations, cross-account tasks, messaging, public profiles, public leaderboards and UGC disabled for the initial Indonesia child experience until counsel classifies the exact flows, the required official risk-profile determination exists, and safety/report/moderation operations are staffed and tested.
7. Apply the regulatory under-16 account disabling rule if Quran Wall's service/feature is determined to fall within the regulated high-risk social/networking category. Do not claim either that all peer interaction is automatically covered or that Quran Wall is exempt without counsel review.
8. Keep child microphone/AI and blocker/Reward features disabled by default until their own DPIA, child-specific UX/accuracy/device tests and Product Owner approval pass.
9. Do not show child checkout, upsell, advertising or commercial targeting. Purchases tied to a child profile remain guardian-led.
10. Use a purpose/field/role/retention/deletion inventory and data-subject request workflow. Proposed retention targets in SEC-11 are engineering defaults only; counsel must approve statutory and contractual periods.
11. Require an SBOM and SDK-by-SDK review before any analytics/crash SDK is integrated. No behavioral analytics, session replay, ad SDK or child profiling is approved in the baseline.
12. Preserve fail-open, Emergency Access, user permission revocation, Home/Back/Settings and uninstall. No stealth, anti-uninstall or coercive intervention.
13. Reassess the child risk profile when functionality, technology, parental control, data processing, monetization, content recommendation or moderation changes.

## Consequences

- Initial child release is Reader/audio-playback-first, not a full adult feature set. Exact cohorts and eligibility remain conditional on the official service/feature assessment and counsel review.
- Social and UGC scope remains in Product Vision, but is not an implementation authorization.
- Voice/AI, app blocker and Reward each require separate gates; no broad family toggle unlocks them.
- The privacy inventory and retention/deletion procedures are a design baseline, not evidence of implementation or legal sign-off.
- Product Owner review is required for the proposed stricter feature restrictions, including child social OFF under 18 for the initial release and audio/AI/blocker/Reward OFF by default for all child cohorts until separate approval.
- The app/backend may not collect or process child account data in production until age assurance, consent, server enforcement, the required assessment/reporting process and operational controls exist.

## Acceptance criteria before production child access

- Product Owner accepts or revises the feature-by-age matrix.
- Indonesian counsel documents the PSE/feature classification, account eligibility, child-consent, age assurance, social rule and reporting obligations.
- Self-assessment is documented and internally approved before child access; report and evidence are submitted and the applicable verification/profile determination is obtained.
- Privacy/DPIA and processor/region/retention registers are reviewed.
- Age assurance, guardian workflow, scoped consent and withdrawal are implemented and negative-tested at API/database layer.
- Child privacy defaults and moderation/reporting operations pass end-to-end tests.
- The release owner, privacy owner, child-safety owner and incident escalation contacts are named.
- Test plan SEC-13 passes for all applicable scenarios; unresolved critical findings keep the feature OFF.

## References

- SEC-10 System Threat Model
- SEC-11 Privacy Architecture, Data Inventory and Lifecycle Controls
- SEC-12 Child Safety, Age Assurance and Family Controls
- SEC-13 Security, Privacy and Child-Safety Test Plan\n- SEC-14 Child-Accessible Feature Risk Assessment Register
- PP No. 17 Tahun 2025: https://jdih.komdigi.go.id/produk_hukum/view/id/965/t/peraturan%2Bpemerintah%2Bnomor%2B17%2Btahun%2B2025
- Permenkomdigi No. 9 Tahun 2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026
- Kepmen 142/2026 and Kepmen 219/2026: https://jdih.komdigi.go.id/index.php/produk_hukum/view/id/1009/t/keputusan%2Bmenteri%2Bkomunikasi%2Bdan%2Bdigital%2Bnomor%2B142%2Btahun%2B2026 ; https://jdih.komdigi.go.id/index.php/produk_hukum/view/id/1011/t/keputusan%2Bmenteri%2Bkomunikasi%2Bdan%2Bdigital%2Bnomor%2B219%2Btahun%2B2026
- UU No. 27 Tahun 2022: https://peraturan.bpk.go.id/Download/224884/UU_Nomor_27_Tahun_2022.pdf
