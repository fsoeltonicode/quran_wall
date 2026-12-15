# SEC-14 — Child Feature Risk Assessment (Lean Register)

**Status:** Working self-assessment note; not submitted and not an official risk-profile determination  
**Date:** 15 December 2026  
**Feature assessed:** Private Quran task status sharing only.

## 1. Exact feature

A task is selected from a fixed in-app catalogue and assigned to a known/selected account. The sender and participant see only **BELUM SELESAI** or **SELESAI**. An authorized guardian may see a linked child's status. No audio, transcript, score, detailed Quran progress, free text, attachment, public profile, chat, search or leaderboard is included.

The contract is defined in [SEC-15](15-task-status-sharing-minimal-data-contract.md).

## 2. Initial qualitative screening

This table is a design rationale only. It is not an official regulator score or a final low/high-risk decision.

| Required child-safety dimension | How the minimal feature reduces risk | Remaining point to check |
|---|---|---|
| Contact with unknown people | Assignment only to a known/selected account; no stranger discovery or open search | Confirm invitation/relationship flow cannot be used by unknown adults |
| Harmful content | Fixed task catalogue; no chat, free text or uploaded media | Review the catalogue labels and task content |
| Consumer exploitation | No checkout, upsell or advertising in the task flow | Keep child purchase activity guardian-led elsewhere |
| Child-data security | Only internal task IDs, participant IDs, fixed task code and two-state status | Enforce participant/guardian authorization server-side |
| Addictive use | No public rank, streak competition or variable reward in this feature | Avoid coercive notifications or excessive reminders |
| Psychological harm | No score, public comparison or detailed performance feedback | Use neutral “complete / incomplete” wording; no shaming |
| Physiological harm | No added capture, camera, audio or long-form screen session | Keep normal pause/exit and screen-use settings |

Do not mark the feature legally “low risk” based on this table. The PSE documents its self-assessment and follows the current reporting/verification process; the competent authority determines the profile.

## 3. Minimum data fields

| Field | Stored? | Visible to other task participant? |
|---|---|---|
| Internal task ID | Yes | No |
| Assigner / participant account references | Yes | No, except their own contextual identity |
| Fixed task catalogue code | Yes | Short task label only |
| Status BELUM SELESAI / SELESAI | Yes | Yes, to assigned parties only |
| Audio, transcript, voiceprint, score, detailed reading history | No, not in this feature | Never |
| Free text, attachments, comments, public profile/activity | No, not in this feature | Never |

## 4. Short assessment record to complete

1. Confirm the actual screens and recipients.
2. Confirm the task list is fixed and no hidden message/media fields exist.
3. Confirm age band and guardian consent conditions.
4. Confirm only assigned parties and permitted guardian can read the status.
5. Confirm report/block, unlink and deletion behavior.
6. Record the seven-dimension rationale above, owner and review date.
7. Submit the applicable self-assessment and supporting information through the current regulator process; record the response/determination.

A separate, broader DPIA may be needed for other product features or processing. Do not expand this task feature assessment into audio, AI, blocker or Reward unless those data flows are actually connected.

## 5. Change triggers

Reassess before adding free-text tasks, chat, comments, uploads, audio/video, public profile, searchable users, stranger recommendations, group broadcast, leaderboard, advertising or detailed reading/performance history.

## 6. Legal references

- PP No. 17 Tahun 2025: https://jdih.komdigi.go.id/produk_hukum/view/id/965/t/peraturan%2Bpemerintah%2Bnomor%2B17%2Btahun%2B2025
- Permenkomdigi No. 9 Tahun 2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026
- Kepmen 140 Tahun 2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1008/t/keputusan-menteri-komunikasi-dan-digital-nomor-140-tahun-2026
- UU No. 27 Tahun 2022: https://peraturan.bpk.go.id/Download/224884/UU_Nomor_27_Tahun_2022.pdf
