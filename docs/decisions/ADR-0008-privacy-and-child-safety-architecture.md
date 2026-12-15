# ADR-0008: Privacy-by-Design and Minimal Child Task Status

**Date:** 15 December 2026  
**Status:** Product Owner direction recorded; detailed implementation and Indonesian legal assessment pending  
**Decision owner:** Product Owner  
**Related:** Product Vision v1.1; Technical Feasibility v1.1; ADR-0005, ADR-0006, ADR-0007; SEC-10 through SEC-15

## Context

Quran Wall Family Mode may be used by children. The Product Owner has clarified the task-sharing behavior: other people see only whether an assigned Quran task is **BELUM SELESAI** or **SELESAI**. No voice, recording, transcript, recitation score or detailed reading history is shared with the task sender.

The previous proposal treated child social features too broadly and proposed a blanket under-18 shutdown. That is not the intended minimal task feature and is not adopted as a product rule.

## Decision

1. Adopt SEC-10 and SEC-11 as general system/privacy design references and SEC-12 through SEC-15 as the child/task implementation boundary.
2. A shared task contains a fixed task catalogue label and a two-state result only: **BELUM SELESAI** or **SELESAI**.
3. The task state is visible only to the assigned participant, the account that assigned it, and a verified guardian where permitted by Family Mode. No public feed, public profile, leaderboard or unrelated-user access.
4. The task flow has no audio/video/image uploads, voice recording, transcript, AI score, free-text comment, chat, public user search, stranger recommendation or group broadcast.
5. Task assignment is limited to known/selected accounts. Use the smallest relationship mechanism that supports the current product need; do not request access to contacts or device address books for this purpose.
6. Task status linked to a child account remains personal data. Keep it private, minimize stored fields, and obtain guardian consent required for the processing.
7. Implement age and guardian controls based on the actual service/feature profile and current Indonesian rules. Do not assume every feature is approved for all ages; do not impose a blanket under-18 social ban without a legal/product basis.
8. Permenkomdigi 9/2026 describes social/networking service characteristics broadly. Keputusan Menteri 140/2026 currently names eight services as high-risk social/networking services and does not name Quran Wall. This does not establish an exemption or final legal classification. Assess the actual bounded task flow; apply any official determination and account-age restriction that is found to apply.
9. Recitation audio/AI, if separately offered, is a separate feature/data flow. It is not part of a task record, not visible to task participants, and not included in task notifications or task sync. Its processing needs its own consent and privacy/quality review.
10. Keep child purchases guardian-led. Do not use task completion status for advertising, targeting, religiosity inference, ranking or behavioral profiling.
11. Add a simple report/block path for unwanted task invitations. If the product later adds chat, uploads, public profiles, open discovery, free-text content, group interaction or public progress, reassess before enabling it.
12. Apply least-privilege backend access, RLS/GRANT tests, deletion/unlink behavior and audit for child task records.

## Consequences

- No blanket under-18 shutdown is imposed for the limited status-only task flow.
- The task feature is materially narrower than a social network: known/selected parties, fixed task catalogue, binary result and no user-generated media or chat. The legal assessment remains required; this ADR does not declare an official low-risk profile.
- The app does not need to collect or share audio, transcript, score, verse-level detail or public performance history for task sharing.
- If the actual implementation expands beyond this contract, the risk assessment and release gate must be revisited.
- The task flow remains pending age/guardian requirements, official child-risk self-assessment where applicable, backend authorization and implementation tests.

## Acceptance criteria

- UI and API expose only the fixed task label and binary status to authorized participants.
- No task field, notification, analytics, log or export contains voice/audio/transcript/score/verse progress.
- No chat, public discovery, group broadcast, public activity, free-text content or attachment is implemented in this feature.
- Guardian consent and age gates are enforced server-side.
- Unauthorized users cannot read status via API/RPC/view/realtime.
- Report/block and task unlink/deletion behavior pass tests.
- The PSE records the feature in its child-risk assessment and follows applicable reporting/verification/profile determination.

## References

- SEC-10 — System Threat Model
- SEC-11 — Privacy Data Inventory and Lifecycle Controls
- SEC-12 — Child Safety and Task Status Privacy
- SEC-13 — Security, Privacy and Child-Safety Test Plan
- SEC-14 — Child Feature Risk Assessment (Lean Register)
- SEC-15 — Task Status Sharing (Minimal Data Contract)
- PP No. 17 Tahun 2025: https://jdih.komdigi.go.id/produk_hukum/view/id/965/t/peraturan%2Bpemerintah%2Bnomor%2B17%2Btahun%2B2025
- Permenkomdigi No. 9 Tahun 2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026
- Kepmen 140/2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1008/t/keputusan-menteri-komunikasi-dan-digital-nomor-140-tahun-2026
- UU No. 27 Tahun 2022: https://peraturan.bpk.go.id/Download/224884/UU_Nomor_27_Tahun_2022.pdf
