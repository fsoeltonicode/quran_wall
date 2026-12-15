# Quran Wall — Privacy Architecture, Data Inventory and Lifecycle Controls

**Document ID:** SEC-11  
**Status:** Proposed privacy baseline; DPIA, legal basis, retention and processor contracts require review  
**Date:** 15 December 2026  
**Scope:** Adult and child accounts, Family Mode, Reader/audio, recitation, AI, blocker, Reward, billing, social features and operations.

## 1. Privacy commitments

1. Purpose limitation: each field has a declared purpose, lawful basis, access role and retention rule before collection.
2. Data minimization: never collect “just in case”; prefer a coarse status or proof reference over raw documents.
3. Child-first defaults: high privacy by default; no public child profile, stranger discovery, targeted advertising, precise location or unnecessary device identifiers.
4. Local-first voice: raw audio and full transcript stay on-device; no cloud inference or model-training reuse by default.
5. Transparency/control: in-context notice, separate purpose controls, access/export, correction, consent withdrawal and deletion.
6. Security by design: account isolation, least privilege, encryption, redaction, audit and tested deletion.
7. Processor accountability: no SDK, model provider, analytics service or cloud vendor is assumed safe simply because it is bundled.
8. No dark patterns: no coercive consent, child-directed upsell, privacy downgrade or deceptive permission flow.

## 2. Legal basis and classification guardrails

This document uses UU No. 27 Tahun 2022 as the legal baseline, subject to counsel confirming current implementing requirements and the actual processing context.

- Data pribadi anak is classified as specific personal data under the law. Religion is separately listed as general personal data. Quran reading/recitation patterns are internally designated **Restricted** because they can reveal religious practice and create material harm if disclosed; this is a conservative engineering classification, not a claim that each Quran activity is a separate statutory specific-data category.
- Article 25 requires specific parental/guardian consent for processing children's personal data.
- Consent must be recorded, clear, specific, informed and distinguishable; never bundle optional processing into general Terms acceptance.
- Purpose limitation, transparency, security, processing records, data-subject rights and impact assessment obligations must be mapped for each feature.
- High-risk processing (including profiling, automated decisions, specific data, large-scale/systematic monitoring, dataset combination or new technology) requires DPIA assessment. Child voice/AI, app-use monitoring and any profiling must be reviewed before enablement.
- Define access, correction, withdrawal, restriction and erasure request procedures. UU PDP includes 3 x 24 hour obligations in specified circumstances, including access, consent withdrawal and breach notification; counsel must map each precise trigger, recipient, content and deadline.
- Narrow legal retention exceptions may exist after account deletion; segregate such records and restrict access; do not reuse them for analytics or personalization.

Do not use one generic “legitimate interest” statement as a blanket basis. A child's click does not replace guardian consent.

### Child protection framework

PP 17/2025, Permenkomdigi 9/2026, Kepmen 142/2026 and its amendment Kepmen 219/2026 require a separate child-access and risk assessment for products/services/features designed for or possibly accessed by children. Risk factors include stranger contact, inappropriate content, child consumer exploitation, child-data security, addiction, psychological harm and physiological harm. The self-assessment must be documented before child access, reported with supporting evidence for verification, and the risk profile is determined by the competent authority. A checkbox or ADR alone is not sufficient.

## 3. Data inventory

“Required?” means required for the described function, not blanket approval to collect.

| Domain | Examples / internal class | Purpose and lawful-basis review | Storage / access | Retention principle |
|---|---|---|---|---|
| Account/auth | Internal UUID, provider subject, email if needed; Restricted credentials | Account security and service; contract/security duties | Auth provider; account user and restricted security role | While active; provider retention separately documented |
| Age assurance | Age band, verification status/method, timestamp, appeal state; child data | Age/feature gating and safety obligation | Minimal outcome only in backend | Delete source proof after verification purpose unless specific lawful retention applies |
| Identity proof | ID scan, face image or external proof; very high risk | Do not collect/store by default; necessity must be justified | Prefer provider-side; no raw image in Quran Wall by default | Erase source after verification purpose where law requires |
| Child profile | Pseudonym, age band, profile UUID, guardian relation; child data | Family profile and age-appropriate Reader | Private schema; linked guardian only | Until profile/account closure or valid deletion |
| Guardian consent | Guardian ID reference, purpose scope, notice version, timestamp, action, expiry/revocation; Restricted | Prove specific permission | Private consent ledger; restricted privacy/admin access | While needed to prove active processing/dispute; counsel sets final period |
| Quran progress | Surah/ayah, bookmarks and reading settings; Restricted | Reader functionality/sync | Prefer local; sync only as user enables | While enabled/account active; export/delete on request |
| Raw audio | Volatile audio buffer; Restricted | User-requested recitation task | RAM/on-device inference only; never server by default | Delete at task end/cancel/timeout/process restart; no backup |
| Transcript | Speech-derived text; Restricted | Not needed for Reward sync; not retained by default | Transient memory only if model needs it | Discard after inference; no persistence/upload |
| AI output | Coarse status, model/policy version and confidence bucket if essential; Restricted | Advisory feedback | On-device; minimal eligibility metadata only if required for a user-approved Reward transaction | Minimal result until user deletion/account closure |
| Blocker config | User-selected target package IDs, timer and service state; Restricted device-use | User-configured blocker | Local by default; sync preferences only if requested | Keep while enabled; remove on disable/account deletion |
| Foreground events | Event type, selected package and monotonic duration; Restricted | Timer for selected target app | Local domain layer; server only if essential and disclosed | Avoid history; aggregate/minimize and keep short |
| Reward | Wallet, grants/spends, lease and minimal eligibility status; Restricted transaction data | Auditable Reward access | Private server schema, no client direct write | Legal/contract/dispute period; append-only ledger |
| Billing | Purchase token, product, status and transaction ID; Secret/Restricted | Verify purchase/entitlement | Server-only token handling; safe status to app | Counsel sets statutory/platform retention; never log raw token |
| Task status | Task ID, assigner/participant refs, fixed task code, BELUM SELESAI/SELESAI; child data if linked | Deliver the assigned task and show completion state | Private schema; assigned parties and permitted guardian only | While task is active; delete/unlink on closure or request, subject to lawful retention |
| Reports/moderation | Category, target ref, minimal evidence, reviewer action; high sensitivity | Protect users and investigate abuse | Restricted moderation role | Defined severity and lawful hold; no indefinite retention |
| Security logs | Actor/account pseudonym, event ID, status and coarse build metadata; Restricted | Abuse detection and accountability | Restricted security sink; redact payloads | Proposed general TTL 30 days; incident evidence only for documented case |
| Support | User-submitted issue and status; Restricted | Resolve support request or rights request | Least-privilege support; audio not accepted by default | Proposed 90 days after closure, subject to legal duty |
| Location/contact/advertising ID | GPS, address book, AAID, SIM/hardware IDs | Not needed in baseline | Do not collect | None |
| Analytics/diagnostics | Aggregate feature-health data only if approved | Reliability measurement; purpose/legal basis reviewed | No child profiling or third-party behavioral analytics by default | Short TTL and aggregation; SDK-specific approval |

## 4. Data-flow and processor architecture

~~~mermaid
flowchart LR
 CHILD[Child / Guardian] --> NOTICE[Age-appropriate notice + scoped consent]
 NOTICE --> APP[Android app]
 APP --> LOCAL[(Minimal local store)]
 APP --> MIC[Foreground user-started audio]
 MIC --> MODEL[On-device model]
 MODEL --> RESULT[Transient advisory result]
 RESULT --> APP
 APP -->|Minimum metadata; no audio/transcript| API[Authenticated backend]
 API --> DB[(Private Supabase schemas)]
 PLAY[Google Play Billing] -->|Server verification| API
 ASSET[Rights-cleared Quran assets] --> APP
 DB --> RIGHTS[Access / correction / deletion]
~~~

### 4.1 Processor register (intended, not yet approved)

| Provider/component | Intended role | Data potentially involved | Required review |
|---|---|---|---|
| Google Sign-In | Adult account authentication | Provider subject and basic sign-in fields | Terms/scopes, deletion/revocation, child-account handling |
| Google Play Billing/Developer API | Purchase verification | Purchase token and transaction metadata | Server-only handling, retention, refund/revoke and account mapping |
| Supabase | Auth, Postgres, Edge Functions; Storage only if justified | Account, profile, consent, ledger, progress or user content | Select project/region; DPA, subprocessors, backup, access, encryption, logs and deletion |
| Android OS/Keystore | Permissions and protected local keys | Permission state and key material | Permission minimization, key invalidation/recovery, backup behavior |
| Play Integrity (optional) | Device/app integrity risk signal | Verdict/request metadata | Not proof of recitation; purpose and retention review |
| Quran model/runtime | On-device inference candidate | Local audio and temporary model state | License, hidden telemetry, local data path, benchmark and child DPIA if child use |
| Analytics/crash SDK | No provider approved | Could access app/device/event metadata | No integration before SDK-specific privacy/child review; no audio/transcript |

No Quran Wall production Supabase project, residency region, DPA, analytics provider or cloud AI provider is confirmed. Do not claim one is approved and do not send voice to remote inference.

## 5. Data access matrix

| Role | Permitted | Prohibited |
|---|---|---|
| Adult account | Own data, consent settings, Reward and purchases | Other account or child profile without verified guardian link |
| Child | Age-appropriate Reader and explicitly enabled features | Adult settings, purchases, social discovery or unrelated family data |
| Verified guardian | Linked child's data/settings necessary for family supervision and rights | Other guardian's account or unrelated child's data |
| Support | Minimal account/case metadata | Routine browsing of reading history, audio, ledger or unrelated reports |
| Moderator | Case-specific evidence and actions | Full child profile, purchases or broad reading history |
| Finance | Purchase status and required transaction audit | Audio, child content, messages or unnecessary identity proof |
| Security | Security events and scoped diagnostics | General access to child content/audio |
| Backend service | Rows/columns/functions needed for its task | Broad browsing or user-facing service-role key |
| External processor | Contractually authorized data for stated purpose | Secondary use, sale, model training or unrelated profiling |

## 6. Retention, deletion and backup

The periods below are **proposed engineering defaults**, not statutory retention periods. Privacy owner and Indonesian counsel must approve the final schedule against tax, consumer, electronic-system, dispute, PDP and regulator requirements.

| Data | Proposed target | Deletion / exception |
|---|---|---|
| Raw audio | RAM only; delete immediately after task/cancel/timeout/restart | No disk, crash attachment, analytics, cloud or backup |
| Transcript | No persistence | Discard after local inference; Reward API rejects it |
| Temporary model input/output | Task lifetime only | Clear memory/temp files; test crash/restart |
| Age-proof source | Do not store in Quran Wall; if exceptionally approved, delete when verification purpose is met | Retain only age band, method, timestamp, status and a narrow proof reference where lawful |
| Guardian consent receipt | While consent is active and minimum proof period is needed | Versioned scope; retain only legal/dispute evidence after closure |
| Child profile/Reader sync | Until valid deletion/profile closure | Cascade delete/de-identify unless legally required; propagate to backup lifecycle |
| Blocker settings | While enabled | Delete on disable/account deletion; never upload app inventory |
| General logs | Proposed 30 days | Redact identifiers/payloads; security hold has case ID, owner and expiry |
| Security incident audit | Proposed case-based period; up to 180 days only if justified | Only necessary incident facts and access records |
| Reward ledger | Applicable contractual/dispute/legal period; exact duration unresolved | Compensating entries, not destructive edits; pseudonymize only where lawful |
| Purchase/tax records | Statutory retention to be determined by counsel | Separate from product profile; raw tokens never in logs |
| Ordinary moderation case | Proposed 90 days after closure | Minimum evidence and expiry; extend only for appeal/legal/safety hold |
| Support ticket | Proposed 90 days after resolution | Remove unnecessary attachments |
| Backups | Proposed rolling expiry target of 35 days, subject to provider capability | Deletion tombstone blocks deleted data reappearing after restore |

### 6.1 Deletion protocol

1. Authenticate the request and verify authority over the account/profile; step-up re-authenticate for sensitive actions.
2. Resolve linked child profiles, guardians, local stores, sync tables, Rewards, purchases, support cases, processors and backups.
3. Create a pseudonymous deletion job record with request time, scope, lawful exceptions and owner.
4. Revoke sessions/device leases and stop new processing first. Consent withdrawal disables the affected feature immediately while request is processed.
5. Delete active product data and user-controlled local stores. For offline devices, app removes local data on next start/sync; server authorization denies further processing.
6. Send deletion to processors and retain completion evidence or a documented exception.
7. Segregate the minimum legal/audit records that must be retained from ordinary product use.
8. Let backups expire under the documented TTL; after restore, replay deletion tombstones before accepting traffic.
9. Provide completion status, categories affected and a precise lawful-retention exception where applicable.
10. Sample-test deletion periodically without keeping the deleted payload.

### 6.2 Child profile and guardian changes

- Child deletion invalidates sessions, device bindings, consent scopes, cached permissions and social links.
- Guardian change never transfers old access automatically; re-verify the new guardian and obtain fresh scope consent.
- Withdrawal/refusal blocks affected processing and access, and child personal data is deleted as required; preserve only narrow lawful evidence of the consent event.
- Age-band transitions trigger a fresh eligibility review, notice and any required consent/oversight change. Do not auto-unlock features based only on birthday.

## 7. Platform controls

### Android
- Ask microphone permission only at a user-entered microphone activity, with just-in-time explanation.
- Capture only while foreground and a visible capture state is shown; stop on background/cancel/completion/timeout.
- No contacts, precise location, notification listener, screen capture, broad package inventory or ad ID for baseline.
- Gate 0 service remains exact package/event allowlist; canRetrieveWindowContent=false; no text, hierarchy, gestures, screenshots or notification content.
- Exclude tokens/secrets/sensitive pending records from Auto Backup; encrypt local sensitive data where practical and protect keys with Android Keystore.
- Home, Back, Settings, permission revocation and uninstall remain available.

### Flutter/Kotlin
- Kotlin remains the sole writer for native blocker/Reward authority; no second mutable wallet/timer copy in Flutter.
- Typed commands for deletion and consent revocation; no audio/transcript in navigation, debug state or analytics.
- Crash diagnostics must scrub payloads and child content.

### Supabase
- Private/non-exposed schemas for child, guardian, consent, wallet, ledger, billing and security records.
- Explicit GRANT plus RLS; verify ownership and guardian-child link on every endpoint/RPC.
- Do not use client flags or user-editable metadata to authorize child features.
- Prefer SECURITY INVOKER; any SECURITY DEFINER requires narrow EXECUTE, empty search_path, qualified objects and tests.
- Secrets stay server-side; log access and privileged actions without sensitive payload.

### SDK and network
- No analytics/ad SDK is approved. Behavior analytics, ad attribution and session replay remain disabled until SDK-by-SDK review.
- Keep an SBOM register: vendor, SDK version, permission, network destinations, data fields, purpose, legal basis, retention, subprocessor and removal procedure.
- Test pre-consent network behavior and unexpected telemetry.

## 8. Data rights and incident response

Privacy Center must expose plain-language purposes, guardian scopes/version, access/export, correction, age dispute, withdrawal, deletion, complaint/report and request status.

Maintain a rights-request register: request ID, requester authority, scope, legal exception, received/deadline/completed timestamps, processor confirmation and reviewer. Map each law deadline to its precise trigger; an internal target does not replace a legal deadline.

Incident response:
1. Contain: revoke session/keys, disable feature flag, stop capture/sync and isolate the compromised path.
2. Triage: identify child involvement, fields, people, processors, access path, exposure and whether data remains accessible.
3. Preserve minimum evidence in a restricted case; do not duplicate child audio/reading history.
4. Privacy/legal owner determines user, guardian, regulator and processor notification. UU PDP includes a 3 x 24 hour written notification requirement for personal-data protection failure; counsel must confirm trigger, recipients and content in each incident.
5. Protect children: disable unsafe contacts, communicate appropriately, escalate credible exploitation or imminent danger through approved safety/legal channels.
6. Recover: rotate secrets, restore clean build, test deletion tombstones and permissions.
7. Record root cause, controls, owners, deadlines and lessons learned.

A named privacy/security incident owner and real escalation route are required before child accounts or UGC are stored/enabled. No 24/7 response capability is assumed today.

## 9. Proposed privacy acceptance criteria

- Field-level inventory maps each stored field to purpose, lawful basis, owner, role, location, vendor, retention and deletion behavior.
- DPIA completed for child data, voice/AI, app-use monitoring, profiling/automation and other high-risk processing.
- Data flow/vendor register matches actual deployed services, regions and contracts.
- Tests prove audio/transcript absent from disk, network, logs, analytics, crash artifacts and backup.
- Child privacy defaults and server authorization withstand direct API/RPC calls.
- Access/export/correction/withdrawal/deletion, guardian change and backup restore have end-to-end evidence.
- Secret scanning, SBOM and network egress tests pass.
- Incident tabletop and deletion exercise completed.
- Counsel approves final legal-basis, privacy notice and retention matrix.

## 10. References

- UU No. 27 Tahun 2022: https://peraturan.bpk.go.id/Download/224884/UU_Nomor_27_Tahun_2022.pdf
- PP No. 17 Tahun 2025: https://jdih.komdigi.go.id/produk_hukum/view/id/965/t/peraturan%2Bpemerintah%2Bnomor%2B17%2Btahun%2B2025
- Permenkomdigi No. 9 Tahun 2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026
- Kepmen 142/2026: https://jdih.komdigi.go.id/index.php/produk_hukum/view/id/1009/t/keputusan%2Bmenteri%2Bkomunikasi%2Bdan%2Bdigital%2Bnomor%2B142%2Btahun%2B2026
- Kepmen 219/2026: https://jdih.komdigi.go.id/index.php/produk_hukum/view/id/1011/t/keputusan%2Bmenteri%2Bkomunikasi%2Bdan%2Bdigital%2Bnomor%2B219%2Btahun%2B2026
- Google Play Families: https://support.google.com/googleplay/android-developer/answer/9893335
- Android privacy guidance: https://developer.android.com/privacy-and-security/about
- OWASP MASVS Privacy: https://mas.owasp.org/MASVS/12-MASVS-PRIVACY/


## Task-status minimization addendum (Product Owner direction, 15 December 2026)

The task-sharing feature displays only a fixed task catalogue label and BELUM SELESAI/SELESAI to assigned participants and permitted guardians. No audio, voice, transcript, score, verse-level progress, free text or attachment is included. The exact data contract is SEC-15. A separate local recitation/AI feature, if used, is not part of task sharing and must not attach its output to task records, notifications or task sync.
