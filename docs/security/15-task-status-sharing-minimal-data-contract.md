# SEC-15 — Quran Wall Task Status Sharing (Minimal Data Contract)

**Status:** Product Owner direction recorded 15 December 2026; engineering implementation and legal feature assessment pending  
**Scope:** Sharing the outcome of a Quran task between assigned participants, not sharing the underlying recitation.

## Product rule

Other people see only whether the task is **BELUM SELESAI** or **SELESAI**. They do not receive the child's voice, recording, transcript, recitation score, detailed reading history, selected verse, or other performance data.

A task is not a chat room, public profile, social feed or media-sharing feature.

## What the feature may show

- The fixed task label selected from Quran Wall's own task catalogue.
- The status: **BELUM SELESAI** or **SELESAI**.
- No other recitation detail.

Only the task participant and the account that assigned the task may see the task status. A verified guardian may see a linked child's status where Family Mode permission allows it. The status is not searchable, public, included in a leaderboard, or visible to unrelated users.

## Data allowed in the task record

| Field | Purpose | Visibility |
|---|---|---|
| Internal task ID | Identify one assigned task | Never shown as a public identifier |
| Assigner account ID | Authorization and routing | Private to service |
| Participant account ID | Authorization and routing | Private to service |
| Fixed task catalogue code | Identify the selected task | Show only the short task label to participants |
| Status enum | Track task state | Show only BELUM SELESAI / SELESAI to authorized participants |
| Minimal created/updated metadata | Reliable ordering and support | Not displayed as a performance history |

Do not add audio, video, image, transcript, voiceprint, detailed score, verse-by-verse progress, time spent, precise location, device inventory or free-form attachment fields to this record.

## Interaction limits

For the minimal version:
- Pick a task from the built-in catalogue; do not accept free-text task descriptions, audio/video/image uploads or attachments.
- Assign only to a known/selected account; do not provide public user search or stranger recommendations.
- No chat, comments, public feed, public profile, group broadcast or leaderboard.
- Provide a simple report/block path for an unwanted task or user.
- The receiver can see the task and its binary status. No private voice or detailed Quran activity is exposed.
- If the product later adds free-text tasks, attachments, chat, discovery, group sharing or public progress, this contract no longer applies; re-assess the feature before implementation.

## Audio and recitation separation

A user's recitation is not part of task sharing. No audio or transcript is attached to a task, sent to the task sender, included in notifications, or placed in task synchronization. If an independent, user-started on-device recitation/AI feature exists, its data path and consent are assessed separately; it does not change the task-status contract.

## Child privacy minimum

A task status linked to a child account is still personal data even though it contains only two possible values. Keep it private to the task relationship and verified guardian scope. Do not create public child activity or use task status for advertising, profiling, rankings or behavioral targeting.

Use proportionate age/guardian controls required for the relevant child account and feature. The child's task status is not a reason to collect identity documents, voice biometrics, contacts, precise location or other high-risk data by default.

## Legal assessment boundary

This minimal design materially reduces exposure: no user media, no free-form UGC, no public discovery and no messaging. It does not automatically remove child-protection duties where a product/feature is designed for or may be accessed by children.

PP 17/2025 and Permenkomdigi 9/2026 still require an assessment of child-accessible features and relevant child-data safeguards. Permenkomdigi 9/2026 describes social/networking services broadly; Keputusan Menteri 140/2026 currently names eight services as high-risk social/networking services and does not name Quran Wall. This is not a formal exemption or a legal classification of Quran Wall. Assess the exact task flow and apply the official age/profile rules determined for the service.

## Acceptance checklist

- [ ] Task UI shows only fixed task label and binary status.
- [ ] API/database authorization limits status to assigned parties and verified guardian scope.
- [ ] No task field, notification, log, analytics event or export contains audio, transcript, score or detailed reading data.
- [ ] No public search, public feed, group broadcast, chat, comment or user attachment exists in this flow.
- [ ] Guardian consent and age/feature gate are handled in proportion to applicable legal requirements.
- [ ] User can report or block an unwanted task/user.
- [ ] Deletion and account unlink remove task visibility and access.
- [ ] The actual feature flow is included in the PSE child-risk self-assessment before child access.

## Sources

- PP No. 17 Tahun 2025: https://jdih.komdigi.go.id/produk_hukum/view/id/965/t/peraturan%2Bpemerintah%2Bnomor%2B17%2Btahun%2B2025
- Permenkomdigi No. 9 Tahun 2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026
- Kepmen Komdigi No. 140 Tahun 2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1008/t/keputusan-menteri-komunikasi-dan-digital-nomor-140-tahun-2026
- UU No. 27 Tahun 2022: https://peraturan.bpk.go.id/Download/224884/UU_Nomor_27_Tahun_2022.pdf
