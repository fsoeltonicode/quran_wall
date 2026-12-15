# ADR-0005: Child Access, Task Status and Social Feature Gates

**Date:** 15 December 2026  
**Status:** Proposed release gate; not a final legal classification

## Context

Quran Wall includes Family Mode and Quran tasks. The Product Owner has clarified that the minimal task feature shares only a binary completion status: **BELUM SELESAI** / **SELESAI**. It does not share audio, voice, transcript, score, detailed recitation history, attachments or free-form comments.

## Decision

- Keep the minimal task flow constrained to a fixed in-app task catalogue and known/selected account.
- Show task status only to the task participant, the task assigner and a verified guardian where Family Mode permits.
- Do not add chat, comments, open friend search, stranger discovery, public feed/profile/leaderboard, group broadcast, uploads or attachments to this flow.
- Do not impose a blanket under-18 social shutdown for the minimal task-status feature solely because task status is shared.
- Apply the age, account and guardian-consent requirements to the actual service/feature profile under PP 17/2025, Permenkomdigi 9/2026 and UU PDP.
- Do not conclude Quran Wall is legally a high-risk social-networking service or exempt without considering the actual flows and official instruments. Keputusan Menteri 140/2026 currently names Instagram, Facebook, Threads, TikTok, YouTube, Bigo Live, Roblox and X; Quran Wall is not on that list as of this ADR date. This is not a formal exemption.
- Keep task status private and enforce participant/guardian scope on the server.
- Purchases related to child profiles remain guardian-led. No child-targeted upsell or ads.
- If chat, public search, UGC/media upload, group sharing, public profile or leaderboard is later proposed, treat it as a new feature requiring a fresh risk assessment, controls and release approval.

## Age/account conditions to validate

| Age | Baseline condition |
|---|---|
| Under 3 | Not targeted by this product |
| Under 13 | Child-designed feature with low-risk profile and guardian consent |
| 13–15 | Low-risk feature and guardian consent |
| 16–17 | Guardian consent and effective oversight |
| 18+ | Adult rules |

The competent authority determines the applicable risk profile; an internal app flag or this ADR is not an official determination.

## Minimum validation

- Record the actual task flow in the child-risk self-assessment.
- Validate age/guardian state and consent scope at server/API/database level.
- Verify no task media, audio, transcript, score or detailed Quran progress is sent or exposed.
- Verify only authorized parties can see the binary status.
- Provide report/block and task unlink/deletion behavior.
- Reassess if the feature expands.

## References

- PP No. 17 Tahun 2025: https://jdih.komdigi.go.id/produk_hukum/view/id/965/t/peraturan%2Bpemerintah%2Bnomor%2B17%2Btahun%2B2025
- Permenkomdigi No. 9 Tahun 2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026
- Kepmen 140 Tahun 2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1008/t/keputusan-menteri-komunikasi-dan-digital-nomor-140-tahun-2026
- UU No. 27 Tahun 2022: https://peraturan.bpk.go.id/Download/224884/UU_Nomor_27_Tahun_2022.pdf
