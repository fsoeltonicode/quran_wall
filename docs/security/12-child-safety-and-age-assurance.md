# SEC-12 — Child Safety and Task Status Privacy

**Status:** Minimal task-sharing design recorded from Product Owner direction on 15 December 2026; implementation and official/legal assessment pending  
**Scope:** Indonesia launch, Family Mode and Quran task status sharing.

## 1. Product behavior

The shared task feature is deliberately simple:

- A user assigns a task selected from the built-in Quran Wall task catalogue to a known/selected account.
- The only result shared back is **BELUM SELESAI** or **SELESAI**.
- The task sender and participant can see that status. A verified guardian may see a linked child's status where Family Mode permissions allow it.
- Other users cannot search for the child, see a public profile, view a feed, leaderboard or activity history, or contact the child through chat.
- No voice, audio/video recording, transcript, recitation score, verse-by-verse progress, detailed reading history, attachment or free-form comment is part of task sharing.

See [SEC-15 — Task Status Sharing](15-task-status-sharing-minimal-data-contract.md) for the exact data contract.

**Important:** Task status is still personal data when linked to an identifiable child account. The goal is to process only the minimum needed, not to pretend no data is processed.

## 2. Minimum child safeguards

1. Show the minimum age and a short, understandable explanation to the child and guardian.
2. Use an age-appropriate account/feature gate. Do not infer adult status from missing or invalid age information.
3. Obtain the parent/guardian consent required for processing a child's personal data; record which purpose was approved.
4. Link a child profile only to its verified guardian relationship. A guardian can see only the child's permitted task status, not unrelated accounts.
5. Make task status private to the assigned parties and authorized guardian. No public visibility.
6. Provide a simple way to report an unwanted task/user and to block further task invitations.
7. When a profile is deleted or the guardian relationship is removed, revoke access to the task status.
8. Do not collect an identity document, face/voice biometric, contact list, location or audio recording just to show a two-state task result.

## 3. Age and account rules to apply

Permenkomdigi 9/2026 sets child age bands and account conditions. For account-required products/features, the practical rule to implement and validate is:

| Age | Minimum condition |
|---|---|
| Under 3 | Not a target age under this product baseline |
| Under 13 | Account only for a feature specially designed for children and with a low-risk profile, plus guardian consent |
| 13–15 | Account only for a low-risk feature, plus guardian consent |
| 16–17 | Guardian consent and effective parental oversight |
| 18+ | Adult rules |

The official risk profile is not assigned by this document or by an app checkbox. Keep the task feature restricted until the applicable assessment and required determination are clear.

## 4. Proportionate risk view of task status sharing

The bounded design removes major exposure paths:
- no media or voice shared;
- no free-text UGC, comments or attachments;
- no public user search or stranger recommendations;
- no chat, public feed, profile or leaderboard;
- only a fixed task label and two-state status, visible to participants.

Assess the feature against the seven child-safety dimensions in PP 17/2025: unknown-person contact, harmful content, consumer exploitation, child-data security, addictive use, psychological harm and physiological harm. Record a short rationale for each; do not invent a numerical legal score.

### Social-networking clarification

Permenkomdigi 9/2026 describes social/networking service characteristics broadly. Keputusan Menteri 140/2026 currently names Instagram, Facebook, Threads, TikTok, YouTube, Bigo Live, Roblox and X as high-risk services. Quran Wall is not named in that current list. This does not amount to a formal exemption or an official legal classification of Quran Wall.

The bounded task-status feature should be assessed on its actual flows. Do not impose a blanket under-18 ban solely because a task status is shared. If counsel or the competent authority determines the service/feature falls under the regulated social-networking category or other higher-risk profile, apply the corresponding account-age rules and restrictions.

## 5. What is deliberately out of scope

The task-sharing feature does not include:
- voice or audio sharing;
- transcript or AI result sharing;
- chat, comments or custom messages;
- open friend search or stranger discovery;
- public profile, public activity feed or leaderboard;
- uploaded photos, video, links or attachments;
- advertising, targeted offers or child checkout.

A future addition of any item above requires a new feature review before it is enabled.

## 6. Release checklist

- [ ] Task UI exposes only fixed task label and BELUM SELESAI / SELESAI.
- [ ] Only task participants and permitted guardian can read the status through UI and direct API/RPC calls.
- [ ] No audio, transcript, score, detailed Quran progress or attachment exists in task data, notifications, logs or analytics.
- [ ] No public search, stranger recommendation, chat, comments, feed or leaderboard.
- [ ] Age/guardian requirements and child-data consent are applied.
- [ ] Simple report/block and task unlink/deletion behavior works.
- [ ] The actual flow is included in the PSE's child-risk assessment and any required privacy impact assessment.
- [ ] Legal/profile questions are resolved for Indonesia before child access.

## 7. Sources

- PP No. 17 Tahun 2025: https://jdih.komdigi.go.id/produk_hukum/view/id/965/t/peraturan%2Bpemerintah%2Bnomor%2B17%2Btahun%2B2025
- Permenkomdigi No. 9 Tahun 2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026
- Kepmen Komdigi No. 140 Tahun 2026: https://jdih.komdigi.go.id/produk_hukum/view/id/1008/t/keputusan-menteri-komunikasi-dan-digital-nomor-140-tahun-2026
- UU No. 27 Tahun 2022: https://peraturan.bpk.go.id/Download/224884/UU_Nomor_27_Tahun_2022.pdf
