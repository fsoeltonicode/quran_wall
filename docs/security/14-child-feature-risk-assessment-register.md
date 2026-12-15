# Quran Wall — Child-Accessible Feature Risk Assessment Register

**Document ID:** SEC-14  
**Status:** Working register for mandatory PSE self-assessment; not submitted to the regulator and not an official risk classification  
**Date:** 15 December 2026  
**Jurisdiction:** Indonesia. Rebuild for each additional launch country.

## 1. Purpose and use

This register converts the current product scope into discrete child-accessible features for assessment under PP 17/2025, Permenkomdigi 9/2026, Kepmen 142/2026 as amended by Kepmen 219/2026, and UU PDP. It is a working assessment aid for Product, Engineering, Privacy, Legal and Child Safety owners.

**Important:** No Quran Wall service/feature risk profile has been determined by the Ministry. No formal self-assessment has been approved, reported or verified. The qualitative signals below are engineering screening observations, not the regulator's scoring method or a legal finding of low/high risk.

## 2. Regulatory factors to assess

For each product, service and feature accessible to a child, the PSE must document its assessment. At minimum, assess:

1. Contact with people not known to the child.
2. Exposure to inappropriate or harmful content.
3. Exploitation of the child as a consumer, including offers, paid features and subscriptions.
4. Security of the child's personal data.
5. Addiction/compulsive use.
6. Psychological harm.
7. Physiological harm.

Permenkomdigi 9/2026 treats a high rating on one or more dimensions as a high-risk indicator; low-risk profile requires low rating across all assessed dimensions and the competent authority's determination. Do not infer the official profile from this internal register.

## 3. Feature inventory and initial screening

| Feature / flow | Child data / interaction | Primary risk signals to assess | Current engineering posture | Official classification status |
|---|---|---|---|---|
| Reader text and offline playback | Age band, local reading state, bookmarks; no peer interaction | Content appropriateness/integrity, child privacy, payment/consumer exposure, overuse and well-being | Candidate child-first surface; no cloud sync by default until consent and privacy assessment | Not assessed |
| Reader progress sync / family profile | Child UUID, guardian relation, age band, selected progress | Child-data security, unauthorized guardian access, privacy defaults, parental oversight | Private-by-design; sync and child accounts remain blocked pending verification, consent and RLS tests | Not assessed |
| Quran audio playback | Audio playback selection and usage state; no microphone capture | Asset rights, age appropriateness, content safety, telemetry | Playback only; no voice collection | Not assessed |
| Microphone / recitation AI | Child voice, transient audio, AI result and possible automated evaluation | Sensitive voice context, profiling/automation, child-data security, false feedback, psychological harm, new technology | OFF for child cohorts pending DPIA, local-only proof, child benchmark and separate PO approval | Not assessed; elevated concern |
| App blocker | Selected target app, usage events, intervention state, device permissions | System monitoring, restriction/escape safety, addiction/psychological impact, device reliability | OFF for child profiles pending separate device, policy, DPIA and emergency-access gate | Not assessed |
| Quran Reward | Activity state, reward grant/spend, timer and usage | Incentive pressure, compulsion, fairness, child consumer treatment, offline fraud | OFF for child profiles pending child impact review and explicit UX approval; no cash value | Not assessed |
| Friend search / connections / invitations | Child profile and contact between accounts | Unknown-person contact and networking/social-service indicators | OFF for all child profiles in initial release proposal | Not assessed; potential social-networking classification |
| Shared tasks / cross-account task content | Two or more users interact; text/links may be uploaded | Contact with unknown people, user-uploaded material, harmful content, grooming, moderation | OFF for all child profiles in initial release proposal | Not assessed; potential social-networking classification |
| Chat / public feed / public profile | Direct contact, public uploads and searchable identity | High risk of stranger contact, harmful content, child-data disclosure and exploitation | Not in baseline child release; must stay OFF | Not assessed; high concern |
| Leaderboards / public progress | Child activity displayed to others | Public disclosure, comparison/shame, addictive design and profiling | OFF for child profiles | Not assessed |
| Billing / Gift / upsell | Purchase status, transaction and paid feature offers | Exploitation of children as consumers, payment security and unauthorized spend | Guardian-led purchases only; child checkout, upsell and purchase pressure prohibited by product proposal | Not assessed |
| Reports / moderation / support | Report category, limited evidence, case status; may concern a child | Retaliation, evidence exposure, moderator access, insufficient escalation | Design requirement only; no operational service/coverage exists | Not assessed |

## 4. Required per-feature assessment record

Complete one record per feature and age cohort, with explicit flow diagrams and evidence. A consolidated whole-app rating must not hide a high-risk sub-feature.

| Field | Required entry |
|---|---|
| Assessment ID / version | Stable ID and version; previous approved version linked |
| Feature and exact scope | Screen, API, background job, SDK, notifications, external links and data pathways |
| Intended cohort | Under 3 (not targeted), 3–5, 6–9, 10–12, 13–15, 16–17, adults |
| Child access indicator | Designed for children / may be used or accessed by children / evidence |
| Product purpose and child need | Why this feature is useful and whether a less intrusive alternative exists |
| Data inventory | Every field, source, recipient, location, retention, deletion and processor |
| Contact assessment | Can users contact unknown people, connect, invite, receive content or discover others? |
| Content assessment | Who can create/upload/send content? What can be shown or recommended? How is it age-curated? |
| Consumer assessment | Price display, subscription, upsell, gifts, payment, purchase prompts and refund path |
| Data security assessment | Child-data volume/sensitivity, default privacy, access and isolation controls |
| Addiction assessment | Streaks, rewards, notifications, variable rewards, usage intensity and pause/exit options |
| Psychological assessment | Shame, comparison, coercion, harmful feedback, fear, social pressure and support path |
| Physiological assessment | Screen time, sleep interruption, sustained use, audio volume/headphone safety and accessibility |
| Inherent risk rationale | Evidence and reason for each dimension; do not just record “low” |
| Controls and owner | Product, engineering, privacy, operations and safeguarding control owners |
| Residual risk | Remaining scenarios after controls and why the risk is acceptable or feature stays off |
| Age/region limits | Allowed cohorts, prohibited cohorts, guardian rule and technical enforcement |
| Consultation | Child-safety practitioner, privacy/security practitioner, legal counsel and any domain expert |
| Internal approval | Named accountable approver, timestamp and decision |
| Regulatory report | Submission date, evidence package, reference/receipt and liaison owner |
| Verification/profile determination | Authority outcome, official profile and any condition/age limit |
| Change triggers | New feature, SDK, model, data type, payment, recommendation, UGC, moderation or risk incident |
| Release decision | GO / CONDITIONAL GO / NO-GO by cohort and country, with evidence links |

## 5. DPIA / child impact analysis minimum

For every high-risk or potentially high-risk child feature, record:
- controller/processor roles and purpose-specific lawful basis;
- necessity and proportionality, including a less intrusive design alternative;
- data subjects, data categories, special/specific child data and inferred data;
- collection/use/storage/sharing/deletion lifecycle and all processors/regions;
- foreseeable misuse, abuse, discrimination, security incidents and child-specific harms;
- likelihood and severity before and after controls;
- technical and organizational mitigations with a test/evidence link;
- guardian and child transparency/controls;
- residual risk, whether consultation is needed, accountable owner and approval;
- review date and re-assessment triggers.

Do not call a DPIA complete if architecture, actual data fields, SDK list, hosting region, processors, risk owner or residual-risk decision is unknown.

## 6. Assessment workflow and evidence package

1. Product Owner confirms the exact intended user flows and target cohorts.
2. Product/Engineering map every screen, API, SDK, permission, data store and operator workflow.
3. Privacy/Security and Child Safety review each factor and run a facilitated abuse-case review with synthetic child scenarios.
4. Legal counsel checks account eligibility, social-networking classification, guardian-consent form, age-assurance provider, PSE reporting and the latest legal instruments.
5. The PSE approves and versions the documented self-assessment before child access.
6. Submit the self-assessment and supporting evidence through the current Ministry process; name the official point of contact.
7. Respond to verification/clarification and record the authority's risk profile and conditions.
8. Implement the exact cohort limits and server-side enforcement; test every entry point.
9. Release only the approved feature/cohort/region, and monitor reports, incidents and changes.
10. Reassess and report again when a change may affect risk profile, child access, age restrictions or relevant controls.

## 7. Initial disposition for Quran Wall

Until the records above are completed and the authority process is resolved:

- Treat the child Reader/audio playback as a candidate child-first surface, not yet approved for release.
- Keep child account creation and data processing unavailable until age assurance, guardian consent, low-risk/special-design conditions where applicable, self-assessment and reporting requirements are satisfied.
- Keep child microphone/AI, blocker, Reward, social discovery, cross-account tasks, chat, public profiles, public UGC and child checkout OFF.
- Keep adult-only features behind adult authorization; do not let a child profile use a parent account session to bypass them.
- Do not claim the Quran Wall app/service is officially low-risk, high-risk, or exempt without the authority's determination.

## 8. Reference instruments

- PP No. 17 Tahun 2025: https://jdih.komdigi.go.id/produk_hukum/view/id/965/t/peraturan%2Bpemerintah%2Bnomor%2B17%2Btahun%2B2025
- Permenkomdigi No. 9 Tahun 2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026
- Kepmen 142/2026: https://jdih.komdigi.go.id/index.php/produk_hukum/view/id/1009/t/keputusan%2Bmenteri%2Bkomunikasi%2Bdan%2Bdigital%2Bnomor%2B142%2Btahun%2B2026
- Kepmen 219/2026 (amendment to Kepmen 142): https://jdih.komdigi.go.id/index.php/produk_hukum/view/id/1011/t/keputusan%2Bmenteri%2Bkomunikasi%2Bdan%2Bdigital%2Bnomor%2B219%2Btahun%2B2026
- UU No. 27 Tahun 2022: https://peraturan.bpk.go.id/Download/224884/UU_Nomor_27_Tahun_2022.pdf
