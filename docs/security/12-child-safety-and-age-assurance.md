# Quran Wall — Child Safety, Age Assurance and Family Controls

**Document ID:** SEC-12  
**Status:** Proposed product/security restrictions; Product Owner and Indonesian legal review required  
**Date:** 15 December 2026  
**Scope:** Indonesia launch; child users are persons under 18. International launch requires a separate country/legal matrix.

## 1. Purpose and non-negotiable rule

Family Mode is a child-safety product surface, not an adult account with smaller text. The product must assess each child-accessible product, service and feature separately, apply appropriate age assurance and guardian consent, minimize child data, and operate meaningful report/response paths.

**Age 3+ is not blanket permission to offer all Quran Wall capabilities.** Product Vision remains the product authority. This document proposes a conservative release configuration and does not silently amend the baseline; the Product Owner must review any stricter product scope.

## 2. Indonesian regulatory basis — verified as of 15 December 2026

Primary instruments checked against official JDIH sources:

- PP No. 17 Tahun 2025 on governance of electronic systems for child protection — status shown as BERLAKU.
- Permenkomdigi No. 9 Tahun 2026 implementing PP 17/2025 — status shown as BERLAKU.
- Kepmen Komdigi No. 142 Tahun 2026 and amendment Kepmen No. 219 Tahun 2026 — both current risk-assessment instruments; Kepmen 219/2026 is listed as BERLAKU.
- UU No. 27 Tahun 2022 on Personal Data Protection (PDP).

The following are engineering interpretations for product planning, not legal advice. Counsel must confirm the current consolidated text, transitional rules, implementation process and actual classification of Quran Wall's service/features.

### 2.1 Age groups and account eligibility

Permenkomdigi 9/2026 recognizes age bands 3–5, 6–9, 10–12, 13–15 and 16–17, and says services are not to target children under 3.

For account-required services, the regulation distinguishes:
- **Under 13:** an account may be provided only on a service/feature specially designed for children and determined low risk, with parent/guardian consent.
- **13–15:** account only for a low-risk service/feature, with parent/guardian consent.
- **16–17:** account for a service/feature with parent/guardian consent.
- The PSE must provide effective parent/guardian oversight of the child's account.

The risk profile is not self-declared as final by the app. The PSE conducts a documented self-assessment, reports it with supporting information for verification, and the competent authority determines the risk profile.

### 2.2 Risk and social-networking classification

Risk assessment must consider at least:
1. contact with unknown persons;
2. exposure to inappropriate or harmful content;
3. exploitation of children as consumers;
4. child personal-data security;
5. addictive design/use;
6. psychological harm; and
7. physiological harm.

A high score on one or more dimensions can result in a high-risk profile. Changes to features, design, technology, parental controls, moderation, payment, age assurance or data processing can require reassessment.

Permenkomdigi 9/2026 treats networking/social-media services as high risk unless determined otherwise through the applicable assessment and determination. The stated indicators include:
- social interaction online between two or more users;
- the ability for users to connect or interact with some/all other users; and/or
- users uploading material to the service.

A service meeting the regulatory definition must disable accounts of children under 16 unless the applicable official determination provides otherwise. **Do not assume Quran Wall is automatically inside or outside this category.** Friend connections, cross-account tasks, user uploads and any messaging may trigger the analysis. Obtain a written legal classification of the actual flows before enabling them.

### 2.3 Required assessment process

Before a child can access an in-scope product/feature:
1. Document the child's developmental need and the feature's exact flows.
2. Assess the required age band and risk dimensions, involving appropriate internal and external expertise.
3. Record and approve the self-assessment before child access.
4. Report the self-assessment and supporting evidence through the required channel; respond to requests for clarification and verification.
5. Obtain and apply the authority's risk-profile determination and any feature/age restrictions.
6. Implement age-appropriate safety-by-design, privacy, guardian oversight, moderation and reporting.
7. Reassess and report when changes could alter risk.
8. Keep the assessment, evidence, owner, version and change history.

An in-app age checkbox, this document, or an internal feature flag alone is not regulatory clearance.

### 2.4 Personal data and guardian consent

- Child personal data is specific personal data under UU PDP. Processing needs a valid basis and specific parent/guardian consent as required by Article 25.
- Consent must be clear, purpose-specific, informed, distinguishable and recorded. Optional voice/AI processing cannot be hidden in general Terms.
- Age verification must be proportionate to risk and privacy. Use verification information only for verification and erase source material when the verification purpose is fulfilled, subject to a specific legal retention basis.
- Give users a correction/appeal path when age assurance is wrong.
- Use high privacy by default; no covert prompt, dark pattern or default public child data.
- A guardian consent does not cure an otherwise prohibited feature, an unapproved high-risk profile or a missing platform/legal requirement.

## 3. Proposed feature-by-age matrix

This matrix is a **conservative proposed product configuration** pending Product Owner and legal approval. “Reader-only” still requires the overall child service assessment and required risk-profile process. OFF means the server must reject the operation, not merely hide a button.

| Age | Account / consent baseline | Proposed enabled surface | OFF by default until separate sign-off |
|---|---|---|---|
| Under 3 | Not a target age | None | Account, profile, all child-targeted access |
| 3–5 | Parent-led/co-use only; adult guardian account and verified relationship; no independent child purchasing | Simplified Reader and audio playback with guardian present, after low-risk determination and consent | Mic capture, AI, independent blocker/Reward, social, user content, purchasing, public profile |
| 6–9 | Guardian-managed child profile; specific guardian consent | Reader, audio playback, age-appropriate learning if assessed low risk | Mic capture/AI, social, cross-account task, messaging, public content, purchase, blocker/Reward |
| 10–12 | Guardian-managed profile; specific consent | Reader, playback and structured learning if assessed low risk | Social discovery, UGC, chat, cross-account tasks, AI voice, child purchases, blocker/Reward until separate child safety assessment |
| 13–15 | Account only where service/feature is officially low risk and guardian consent exists | Reader/learning within approved low-risk profile | Social/networking features that meet high-risk classification; public UGC/chat; AI voice; child checkout; blocker/Reward until separately assessed |
| 16–17 | Guardian consent and effective oversight | Reader/learning and lower-risk features allowed by determined profile | Social remains OFF for initial launch until counsel determines classification/age rule and operational safeguards pass; purchases remain guardian-led |
| 18+ | Adult account | Regular mode subject to normal product entitlement, privacy and platform rules | No child-specific rule; all normal product gates still apply |

### Important social rule

For the initial Indonesia release, propose keeping all child social surfaces OFF for under 18 until counsel's classification, official profile determination and moderation readiness are recorded. This is a conservative product release restriction; it is not a claim that the law imposes a universal under-18 ban. If the service is determined to be a regulated high-risk networking/social-media service, the statutory under-16 disabling rule must be applied. Do not ship under-16 social based solely on guardian consent.

## 4. Guardian and age-assurance design

### 4.1 Guardian relationship

- An adult must create/own the family container and complete the approved adult verification/step-up flow.
- Child profile creation must be initiated by the guardian. Do not allow a child to self-upgrade an adult account into a parent role.
- Verify the guardian's relationship/authority using a counsel-approved, proportionate method; do not assume an email address or a device's shared use proves guardianship.
- Re-authenticate for guardian change, consent changes, purchase, data export/deletion and social permissions.
- Notify the guardian of high-impact events: new child profile, new consent scope, age change/dispute, guardian unlink, purchase, report escalation and deletion.
- Guardian access is scoped to the linked child and purpose; it does not confer global access to other accounts or unrelated private records.
- Guardian change requires fresh verification and fresh consent; old access does not transfer automatically.

### 4.2 Age assurance

- Do not rely only on a self-declared birthdate where a stronger age gate is required.
- Use a risk-proportionate mechanism reviewed by counsel; provider not yet selected.
- Prefer storing an age band, verification status/method, timestamp, decision reference and dispute state, not raw identity document or face image.
- If a third-party verification provider is selected, review data location, sub-processors, retention, security, accuracy, deletion confirmation and contract terms.
- Do not introduce face/voice biometric age estimation or ID scanning without a DPIA, explicit necessity analysis and legal approval.
- Unknown, failed, disputed or expired age assurance must map to a restricted state. Never infer adult status from an error.
- Provide age correction and appeal with a safe temporary restricted experience.

### 4.3 Guardian consent and child notice

Consent must be separated by purpose/scope, for example:
- child account and Reader sync;
- optional audio recording for a specific recitation task;
- optional AI processing;
- cloud synchronization of selected progress;
- future social participation (not enabled at present);
- optional diagnostics, only if a separate review approves them.

Each consent receipt stores scope, notice version, guardian account reference, action, timestamp, source and withdrawal. Do not store a copy of ID unless strictly necessary and approved. Refusal does not punish the child or block basic lawful/offline Quran reading that does not require the refused processing.

Give the child a short, age-appropriate explanation and request assent for microphone/voice or other especially sensitive activity. Child assent is an additional ethical safeguard, not a replacement for legally required guardian consent.

## 5. Child-safe feature design

### Reader and audio playback
- Reader-first experience, simple navigation, age-appropriate presentation.
- Offline assets must have documented rights and integrity validation.
- Do not make reading history public or visible to other users.
- No advertising or commercial behavioral profiling in child context.

### Microphone and AI recitation
- Default OFF for all child cohorts until a separate child DPIA, privacy/legal assessment, child-specific benchmark and explicit guardian/child UX approval pass.
- Never capture in the background or outside a task started by the user.
- No raw audio/transcript upload, voice identity or model training reuse.
- Do not label a child's recitation with humiliating or punitive language. AI is advisory; uncertainty must not be described as failure.
- If enabled in a later gate, define age-specific accuracy/error tolerances, supported qira'at, correction UX, complaint path and human review standard.

### App blocker and Reward
- Default OFF for under-16 child profiles until specific child impact, consent, escape-path and device-safety reviews pass.
- For any future 16–17 feature, guardian oversight is required and the child must retain a clear, reliable Emergency Access path.
- No anti-uninstall, concealed restriction, punishment, forced app closure, or inability to reach help/Settings.
- Never use shame, fear or reward loss to pressure a child to recite. Quran access/reading must not be conditional on Reward.
- Child Reward cannot become cash, transferable value or a child-targeted purchase incentive.

### Social, tasks and UGC
- Initial child configuration: social graph, account discovery, friend search, invite/connection, cross-account tasks, chat, public feed, public leaderboard, child profile discovery and user uploads OFF.
- No contact import, exact location, open links from unknown people, disappearing messages or algorithmic suggestions of strangers.
- If any future restricted social function is proposed, require legal classification/profile, guardian controls, user block/report, safe invitation/acceptance, rate limits, repeat-offender controls, content moderation, appeal and an operational team.
- Do not expose children to direct adult-to-child messaging. Do not allow private channels that evade moderation.
- Treat task text or files created by another user as UGC until reviewed; a template system is safer than unrestricted user-generated text.

### Monetization
- Guardian-led purchase and subscription only. Child UI must not show checkout, price pressure, countdowns, upsell, gift purchase or commercial offers.
- No ads or ad SDKs in child profile context.
- Explicitly assess paid subscription/feature access as a consumer-exploitation risk under child assessment even if purchases are technically guardian-led.

## 6. Moderation, reporting and safeguarding operations

Do not activate a child-accessible UGC/social feature unless the operation is real and staffed. A report button without an accountable response route is not a safety system.

### Minimum case severity model

| Severity | Example | Immediate handling requirement |
|---|---|---|
| S0 — urgent safety threat | Credible imminent danger, immediate threat to a child | Preserve minimum evidence, suspend unsafe interaction, immediate escalation to designated safeguarding lead and lawful emergency route |
| S1 — child exploitation/grooming | Sexual solicitation, attempts to move off-platform, coercion, threat or exploitation | Restrict suspect interaction/account pending review; priority safeguarding review and legal escalation |
| S2 — serious abuse | Persistent harassment, bullying, doxxing, self-harm encouragement or harmful material | Contain exposure, review promptly, protect reporter and affected child, record decision |
| S3 — lower-level misuse | Spam, unwanted invite, inappropriate task or repeat nuisance | Apply standard review, rate limit, warning/action and appeal |

Response-time targets must be set only after a named team, coverage schedule and escalation pathway exist. Do not claim 24/7 moderation when it is not staffed. If the product cannot meet the required response for a cohort/feature, keep it disabled.

### Minimum user controls

- Accessible “report” for child and guardian; simple reasons and “I need help” route.
- Block/mute controls where interactions exist; block must prevent future contact/invites and not alert an abusive user in a way that increases risk.
- Acknowledgement and status update to reporter; avoid disclosing personal data about the reported user.
- Appeal path for account or content action; dual review for serious child-safety decisions when feasible.
- Restricted case access, immutable action log, minimum evidence and documented expiry/legal hold.
- Prohibit moderators/support agents from downloading child audio or broad reading history. Do not request a child to send voice/video as proof.

## 7. Safety against coercion, overuse and harmful incentives

- Do not show public streaks, rankings, comparative worship metrics or social pressure for children.
- No punishment, humiliation, anxiety-inducing countdowns or loss of basic Quran access for missing a target.
- Make it easy to pause and leave an activity; explain that reading without reward is always welcome.
- Do not make a child responsible for a guardian's subscription or billing choice.
- Provide a child-readable support/complaint route and a guardian route.
- Parent controls cannot secretly turn on microphone or social interaction. Changes to sensitive processing must be disclosed and consented.
- Do not use a child's reading history, confidence score or inferred religiosity for advertising, price optimization, profiling or recommendation.

## 8. Release checklist

A child feature is NO-GO until all applicable evidence exists:

- [ ] Per-feature/per-age self-assessment documented, internally approved and stored with version history.
- [ ] Report and supporting evidence submitted to the competent authority; current required verification and risk-profile determination obtained.
- [ ] Indonesian counsel signs off age bands, account eligibility, social classification and child-consent workflow.
- [ ] Age assurance, guardian relationship and scoped consent implemented and tested server-side.
- [ ] Privacy-by-default and child-facing notices reviewed by a child-safety practitioner.
- [ ] DPIA complete for child data, audio/AI, monitoring or other high-risk processing.
- [ ] Backend denies direct API/RPC bypass of child restrictions.
- [ ] Audio/AI off unless child-specific evidence and consent pass.
- [ ] Social/UGC has legal profile, moderation, report/block, staffed escalation and appeal; otherwise remains OFF.
- [ ] Purchase is guardian-only and no child upsell/ads are present.
- [ ] Emergency Access, fail-open, disable/uninstall and deletion tests pass for any blocker/reward function.
- [ ] Store listing, target audience, Data Safety and Families declarations are aligned and reviewed.

## 9. References

- PP No. 17 Tahun 2025: https://jdih.komdigi.go.id/produk_hukum/view/id/965/t/peraturan%2Bpemerintah%2Bnomor%2B17%2Btahun%2B2025
- Permenkomdigi No. 9 Tahun 2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026
- Kepmen Komdigi No. 142 Tahun 2026: https://jdih.komdigi.go.id/index.php/produk_hukum/view/id/1009/t/keputusan%2Bmenteri%2Bkomunikasi%2Bdan%2Bdigital%2Bnomor%2B142%2Btahun%2B2026
- Kepmen Komdigi No. 219 Tahun 2026: https://jdih.komdigi.go.id/index.php/produk_hukum/view/id/1011/t/keputusan%2Bmenteri%2Bkomunikasi%2Bdan%2Bdigital%2Bnomor%2B219%2Btahun%2B2026
- UU No. 27 Tahun 2022: https://peraturan.bpk.go.id/Download/224884/UU_Nomor_27_Tahun_2022.pdf
- Google Play Families policy: https://support.google.com/googleplay/android-developer/answer/9893335
