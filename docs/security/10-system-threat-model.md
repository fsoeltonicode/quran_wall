# Quran Wall — System Threat Model

**Document ID:** SEC-10  
**Status:** Proposed architecture. Product Owner, Indonesian counsel, privacy lead and independent security review remain pending.  
**Date:** 15 December 2026  
**Scope:** Android app, Family Mode, Reader/audio, optional microphone/AI, blocker, Reward, Supabase, Billing, social/task features, support and CI/CD.

## 1. Security position

Quran Wall combines identity, child profiles, guardian relationships, Quran activity, possible voice capture, device/app-use signals, purchases and potentially user-to-user interaction. A compromise can expose a child's identity and routines, reveal religious practice, misuse guardian authority, fabricate Reward claims or create unsafe contact.

The design must: (1) collect only data required for an enabled purpose; (2) keep raw voice and full transcripts on-device; (3) enforce child and guardian authorization on the server; (4) keep child social features disabled until classification, design and staffed moderation gates pass; (5) keep server-side account, entitlement and Reward state authoritative; (6) preserve Android user control, Emergency Access and fail-open behavior; and (7) make access, deletion, incidents and privileged operations auditable.

This is a bounded-risk architecture, not a fraud-proof, abuse-proof or penetration-test-certified system. No external human expert or legal counsel has signed off this repo work.

## 2. Scope and system components

| Component | Security responsibility | Evidence/status |
|---|---|---|
| Android app (future Flutter + Kotlin) | UI, consent surfaces, local Reader data and native blocker/Reward authority | Integrated product app not yet present |
| Gate 0 Android PoC | Narrow foreground detection for one explicitly declared package | Standalone detection-only; no blocking |
| Microphone/on-device AI | User-started capture and advisory result | No production model selected or integrated |
| Local storage | Cache, minimal settings and pending Reward journal | Production data store not implemented |
| Supabase Auth | Account session identity | Intended; Quran Wall production project not verified |
| PostgreSQL / private schemas | Server authorization, child/guardian relations, wallet, ledger, consent, audit | No production migrations/RPC/RLS yet |
| Edge Functions | Server orchestration, purchase verification | Not implemented |
| Google Play Billing | Purchase/subscription source | Not integrated |
| Quran text/audio/models | Rights-cleared and integrity-checked content | Per-asset clearance remains open |
| Social/tasks/UGC | Connections, invites, shared tasks, report and moderation | Product vision only; child exposure must remain off |
| Support/admin | Privacy requests, reports and operational intervention | No operational workflow evidenced |
| CI/CD and supply chain | Source, dependencies, build artifacts and signing | Isolated PoC workflow only |

### Exclusions

This document does not approve the blocker for production, select a production AI model, approve Quran asset rights, certify Google Play compliance, approve a Supabase deployment, or amend the approved Product Vision. The existing Android PoC is detection-only. The Reward offline authority remains governed separately by ADR-0007; its mobile/backend implementation is not complete.

## 3. Assets and classification

| Asset | Internal classification | Required property |
|---|---|---|
| Child identity, age band and child profile | Restricted — child personal data | Confidentiality, accuracy, guardian safeguards and deletion |
| Guardian relationship and consent evidence | Restricted | Authentic relationship, scoped permission and revocation |
| Raw microphone audio, transcript and AI result | Restricted — voice/recitation context | On-device, short-lived, not repurposed |
| Quran reading, memorization and recitation history | Restricted — sensitive product context | Minimize, isolate, explain and provide user control |
| Session, tokens, device credentials, signing keys | Secret | Never expose; rotate and revoke |
| Reward wallet, ledger and offline lease | Restricted transaction state | Atomicity, authorization, idempotency and audit |
| Purchases and entitlement evidence | Secret / Restricted | Verify server-side; no raw token in client/logs |
| Selected blocker targets and foreground signals | Restricted device-use data | Explicit user selection; no broad inventory or content inspection |
| Social graph, tasks, safety reports and moderation evidence | Restricted, may include child data | Disabled by default for children; least privilege |
| Quran assets/model weights | Integrity- and license-controlled | Provenance, checksum, validation and rights |
| Production secrets and CI credentials | Secret | Protected secret store and no repository/client exposure |

**Legal classification nuance:** UU No. 27/2022 classifies children's personal data as specific personal data; religion is separately enumerated as general personal data. Quran Wall internally treats recitation/reading patterns as Restricted because they can reveal religious practice and cause material privacy harm. That internal classification is not a claim that each Quran activity is a separate statutory specific-data category.

## 4. Actors and trust boundaries

Actors include adult account holders, child profile users, guardians, other users (if social features later exist), support/moderation/finance/security operators, external identity/billing/cloud/content providers, compromised devices and network/build attackers.

Trust boundaries:
1. Human ↔ app: age can be misstated; consent may be misunderstood, coerced or withdrawn.
2. Flutter UI ↔ Kotlin domain: UI hiding is never authorization. Kotlin owns native blocker/Reward writes.
3. App ↔ Android OS: permissions, mic, accessibility and package visibility are revocable.
4. Device ↔ network: client data may be delayed, duplicated, replayed or fabricated.
5. Client ↔ backend: client user ID, role, age, guardian state, entitlement, Reward balance and AI verdict are untrusted.
6. API ↔ database: GRANT and RLS are distinct controls; functions/service-role may bypass ordinary client boundaries.
7. Operator ↔ production data: privileged use requires scope, purpose, audit and review.
8. Build ↔ distribution: dependencies, CI workflow, signing and artifacts are attack surfaces.

High-risk entry points: login/session recovery; child profile creation; age assurance/guardian consent; microphone start/stop; local database/backup; AccessibilityService; Reward grant/spend/sync; REST/RPC/Edge Functions; Billing/RTDN; social invitation/task/UGC; report/block; support impersonation/export/deletion; CI secrets and APK signing.

## 5. Data flow and forbidden flows

~~~mermaid
flowchart TD
  PEOPLE[Adult / Guardian / Child] --> AGE[Age assurance + scoped consent]
  AGE --> APP[Android app: Flutter UI]
  APP --> LOCAL[(Minimal local store)]
  APP --> MIC[User-started foreground audio]
  MIC --> MODEL[On-device AI]
  MODEL --> RESULT[Transient advisory result]
  RESULT --> APP
  APP -->|Minimal metadata only| API[Authenticated backend]
  API --> DB[(Private Supabase/PostgreSQL schemas)]
  DB --> WALLET[Reward ledger and entitlement]
  DB --> AUDIT[Restricted security/audit records]
  PLAY[Google Play Billing] -->|Server verification| API
  ASSETS[Rights-cleared Quran assets] --> APP
  OPS[Restricted support/moderation] --> DB
~~~

Forbidden by default:
- Raw audio, waveforms, full transcripts or child voice samples to cloud, analytics, support, crash reports or model training.
- Child full date of birth, identity-document image or biometric source where a verified age band and narrow proof reference suffice.
- Full installed-app inventory, unrelated foreground activity, screen contents, accessibility node tree, notifications, contacts, ad ID or precise location.
- Audio/transcript in Reward sync. Follow ADR-0007's minimum metadata only.

## 6. Threat register

Severity is an initial design assessment, not a measured incident probability. Critical items keep the relevant feature disabled until controls are implemented and verified.

| ID | Threat / abuse story | Impact | Required controls | Gate |
|---|---|---|---|---|
| SYS-01 | Spoofed age or age-band downgrade | Child reaches adult feature | Risk-proportionate assurance, server-issued state, dispute/correction, restrictive default | Child |
| SYS-02 | Stolen/forged guardian or session | Unauthorized consent or child control | Re-authentication, verified relationship, scope-bound consent, revocation and guardian alerts | Child |
| SYS-03 | Child-profile IDOR / guessed ID | Cross-family disclosure | Server relationship checks, private tables, RLS+GRANT, negative endpoint tests | Backend |
| SYS-04 | Bundled or deceptive consent | Processing without specific permission | Separate purpose scopes, plain-language notice, versioned receipt, opt-in/withdrawal | Privacy |
| SYS-05 | Unintended or background microphone capture | Child voice exposure | User-initiated, foreground-only, visible state, short-lived RAM, stop on cancel/background/timeout | Audio |
| SYS-06 | Audio/transcript leak via disk/log/SDK | Vendor or attacker exposure | No upload/persistence, crash/log redaction, backup exclusion, network/filesystem tests | Audio |
| SYS-07 | AI error or unsupported voice/qira'at | Distress or unfair reward | Advisory only, uncertainty, allowlisted version, benchmark; no production child scoring before DPIA | AI |
| SYS-08 | Accessibility reads target-app content | Surveillance and policy breach | Exact package/event allowlist, no node/text/screenshot/gesture/notification capture, visible disclosure and revoke | Blocker |
| SYS-09 | Blocker traps user or prevents uninstall | Safety and device-control harm | Fail-open, Emergency Access, Home/Back/Settings/uninstall always work, no anti-uninstall | Blocker |
| SYS-10 | Local store/backup theft or rollback | Data leak or forged pending events | Minimize, encrypt sensitive local state, exclude secrets from backup, server authoritative | Mobile |
| SYS-11 | RLS/RPC/view misconfiguration | Cross-account read/write | Private schemas, explicit grants, RLS, owner/guardian predicates, invoker functions, role tests | Backend |
| SYS-12 | Service-role/signing key leakage | Backend/release compromise | Secret store, scanning, rotation, protected release environment, no client embedding | Release |
| SYS-13 | Offline Reward replay or concurrent spend | Duplicate value or wallet corruption | ADR-0007 immutable ledger, sequence/hash, idempotency, lease, wallet lock, replay tests | Reward |
| SYS-14 | Unwanted task assignment or unknown-person contact | Harassment or unwanted contact | Assign only to known/selected accounts; no public search or stranger recommendations; report/block; server authorization | Task safety |
| SYS-15 | Task flow expands to free text, attachments or messages | Harmful content or grooming path | Minimal task supports fixed catalogue only; no chat/comments/uploads/links; reassess before scope expansion | Task safety |
| SYS-16 | Task status or child profile becomes public | Identity and activity exposed | Binary task status visible only to assigned parties and authorized guardian; no public feed/profile/leaderboard | Child privacy |
| SYS-17 | Report ignored or reveals reporter identity | Repeat abuse or retaliation | Child-friendly reporting, minimal evidence, access controls, severity response, appeal and staffed escalation | Operations |
| SYS-18 | Streak/reward guilt or pressure | Compulsive use or shame | No child-facing penalty, public rank or coercive copy; Quran access remains independent of Reward | Product safety |
| SYS-19 | Child targeted by purchase/gift prompt | Unauthorized spend | Guardian-led purchases, no child upsell/checkout, server-verified billing | Billing |
| SYS-20 | Contacts/location/ad IDs/inventory overcollection | Profiling and privacy harm | Do not collect by default; allowlist only; review every new permission/identifier | Privacy |
| SYS-21 | Support/admin insider misuse | Unnecessary disclosure or covert changes | Role least privilege, just-in-time access, dual approval for sensitive export, immutable audit | Operations |
| SYS-22 | Deletion misses backups/processors | Continued processing | Processor register, delete/tombstone propagation, backup expiry and restore suppression tests | Privacy |
| SYS-23 | Dependency/CI compromise | Malicious release | SBOM, dependency review/pinning, least privilege CI, protected signing and provenance | Release |
| SYS-24 | Wrong Quran asset/model/unsupported recitation | False religious feedback | Immutable checksum, provenance/license register, qualified content review, supported-scope statement | Content/AI |
| SYS-25 | Restore/migration reopens revoked child access | Old consent or feature returns | Versioned authorization, revocation tombstones, deny-by-default migration, restore regression tests | Backend |

### STRIDE coverage

| STRIDE | Examples | Controls |
|---|---|---|
| Spoofing | Fake age, guardian, device or purchase callback | Step-up verification, server-issued claims, verified server callbacks |
| Tampering | Local Reward journal, consent state, child flag or Quran asset | Server authority, append-only audit, checksums and controlled migrations |
| Repudiation | Disputed consent, purchase, Reward or moderation action | Versioned receipt, transaction IDs and append-only audit |
| Information disclosure | Child profile, voice, reading pattern, app-use signal | Minimization, private schemas, encryption, redaction and retention |
| Denial of service | Account lockout, abusive reports, sync storm | Rate limits, recovery/appeal, bounded queues and fail-open |
| Elevation of privilege | RLS/RPC bypass, admin or CI secret compromise | Grant/RLS tests, function hardening, MFA/step-up and protected secrets |

## 7. Mandatory invariants

1. Server derives account identity from verified Auth subject; client-supplied IDs/roles are not authority.
2. Every child action verifies account, age band, guardian relationship, consent scope and feature release policy on the server.
3. Unknown age, missing/expired consent, disputed age, uncertain risk profile or verification outage disables higher-risk child features; never silently classify as adult.
4. Mic capture is deliberate, visible, foreground-only, short-lived and on-device; stop on completion, cancel, background or timeout.
5. AI is advisory; UNCERTAIN/RETRY/error/unsupported policy never becomes a failure, punishment or Reward grant.
6. Reward/PostgreSQL authority follows ADR-0007; pending local values are provisional; no audio/transcript in sync.
7. Blocker observes only declared user-selected package/events. Home, Back, Settings, uninstall and Emergency Access remain available.
8. Task status sharing is limited to fixed task labels and BELUM SELESAI/SELESAI for assigned parties only. No chat, public discovery, UGC/media, public profile or leaderboard. Any expansion requires a new gate.
9. Child-related purchases are guardian-led; no child-targeted ads or upsell.
10. Privileged access/export/correction/hold/moderation action has actor, reason, timestamp, scope and audit.
11. Consent withdrawal/deletion stops new processing and propagates through active stores, processors and backup lifecycle, subject to narrow lawful retention.
12. No production claim without implementation, tests, independent review, physical-device evidence and legal/platform decisions.

## 8. Release gates and residual risks

| Gate | Exit evidence | Status |
|---|---|---|
| Privacy | Field inventory, DPIA, lawful-basis map, processor/region register, retention/deletion, DSR and incident runbook | Design only |
| Child access | Age assurance, guardian workflow, official self-assessment/report/profile, backend feature gates and correction/appeal | NO-GO |
| Audio/AI | No-network/no-persistence test, child DPIA if relevant, benchmark and Quran-domain validation | NO-GO |
| Blocker | Physical device/policy proof, Emergency Access, fail-open and user-control tests | Detection-only PoC; production NO-GO |
| Reward | ADR-0007 implementation, database/mobile tests and replay/concurrency/lost-device evidence | Design only; production NO-GO |
| Social | Legal classification/profile, child safeguards, functioning moderation/report/appeal operation | Disabled; NO-GO |
| Operations | Named owners, incident on-call, support/moderation SOP and tabletop tests | Not established |

Residual risk remains from rooted devices, stolen guardian credentials, incorrect age assurance, model error, external harm and operator mistake. A gate reduces risk; it does not eliminate it. Accept residual risk separately by feature, age band and country.

## 9. Independent review required

Before the relevant gates close, obtain documented sign-off from Indonesian privacy/child-protection counsel; a privacy/security practitioner; an independent mobile/backend security reviewer; a child-safety practitioner; and qualified Quran/recitation reviewers for AI claims. This is a source-based engineering desk review, not an external audit.

## 10. Primary references

- PP No. 17 Tahun 2025: https://jdih.komdigi.go.id/produk_hukum/view/id/965/t/peraturan%2Bpemerintah%2Bnomor%2B17%2Btahun%2B2025
- Permenkomdigi No. 9 Tahun 2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026
- Kepmen Komdigi No. 142 Tahun 2026: https://jdih.komdigi.go.id/index.php/produk_hukum/view/id/1009/t/keputusan%2Bmenteri%2Bkomunikasi%2Bdan%2Bdigital%2Bnomor%2B142%2Btahun%2B2026
- Kepmen Komdigi No. 219 Tahun 2026: https://jdih.komdigi.go.id/index.php/produk_hukum/view/id/1011/t/keputusan%2Bmenteri%2Bkomunikasi%2Bdan%2Bdigital%2Bnomor%2B219%2Btahun%2B2026
- UU No. 27 Tahun 2022: https://peraturan.bpk.go.id/Download/224884/UU_Nomor_27_Tahun_2022.pdf
- Google Play Families policy: https://support.google.com/googleplay/android-developer/answer/9893335
- Android privacy guidance: https://developer.android.com/privacy-and-security/about
- OWASP MASVS Privacy: https://mas.owasp.org/MASVS/12-MASVS-PRIVACY/
- Quran Wall ADR-0003 and ADR-0007.


## 11. Task-sharing scope note

The current task feature shares only a fixed task catalogue label and the binary status BELUM SELESAI/SELESAI with assigned participants and permitted guardians. It does not share voice/audio, transcript, score, detailed Quran history, free text or attachments. See SEC-15. This narrows the attack surface but does not remove the need to protect child account and task-status personal data.
