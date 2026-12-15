# Independent Research Revalidation — Quran App Blocker / Quran Wall

**Tanggal pemeriksaan:** 15 Desember 2026  
**Repository:** https://github.com/fsoeltonicode/quran_wall  
**Branch perubahan:** `codex/research-revalidation`  
**Baseline yang diperiksa:** `main` pada commit `ce31f71d13b910f49e47648e54851f2dc24ec417`  
**Hasil:** Conditional GO untuk M1 scaffold dan PoC; belum GO untuk blocker, offline reward spending, AI, atau social production.

## 1. Tujuan dan cara kerja

Pemeriksaan ini mengulang verifikasi temuan sebelumnya, mencari bukti primer terbaru, dan menguji silang sumber dari delapan disiplin teknis/kebijakan:

1. Android platform / accessibility / package visibility.
2. Google Play permissions, disclosures, UGC, and distribution policy.
3. Flutter–Kotlin architecture and native lifecycle.
4. Android persistence, timers, background jobs, and device recovery.
5. PostgreSQL ledger, idempotency, concurrency, and offline settlement.
6. Supabase grants, RLS, database functions, and secrets.
7. Quran ASR/recitation models, benchmarks, runtime, and licensing.
8. Indonesia child-safety / age assurance / social-feature risk.

Exa digunakan untuk pencarian sumber dan pembandingan kandidat; Firecrawl digunakan untuk pencarian developer/policy, pengambilan dokumen primer, dan pembacaan teks resmi Permenkomdigi No. 9 Tahun 2026 serta Kepmen Komdigi No. 140 Tahun 2026. Riset menekankan dokumentasi resmi Android, Google Play, Flutter, Supabase, JDIH Komdigi, model cards, repository, LICENSE, dan NOTICE.

**Batas penting:** ini adalah review berbasis sumber dengan lensa keahlian, bukan klaim bahwa delapan ahli manusia eksternal telah dihubungi. Tidak ada Google Play pre-approval, legal opinion dari advokat Indonesia, penilaian agama dari lembaga resmi, pengujian fisik perangkat Android, pengulangan benchmark AI independen, atau pemeriksaan pada project Supabase produksi.

## 2. Kondisi repository saat audit

- Default branch: `main`.
- Baseline terakhir pada saat pemeriksaan: `ce31f71d13b910f49e47648e54851f2dc24ec417`.
- Hanya ada baseline dokumentasi M0; Flutter/Android source belum dibuat.
- Belum ada Supabase migrations/schema/function, blocker PoC, AI integration, Billing integration, CI/CD, atau APK.
- Tidak ada perubahan pada `main`; seluruh revisi dilakukan pada task branch.

Dengan demikian, semua rekomendasi berikut adalah pembaruan dokumen dan keputusan untuk pekerjaan mendatang, bukan laporan fitur yang sudah diimplementasikan.

## 3. Temuan lintas disiplin dan keputusan

### 3.1 Android platform dan Google Play

**Temuan yang dikonfirmasi**
- Google Play membedakan aplikasi accessibility tool dari aplikasi lain yang menggunakan AccessibilityService. Quran Wall tidak memenuhi alasan untuk menyebut dirinya sebagai disability accessibility tool.
- App non-accessibility tool yang menggunakan AccessibilityService perlu prominent in-app disclosure, affirmative consent, declaration dan demo/bukti sesuai Play Console. Kebijakan membatasi autonomous initiation/planning/execution; otomasi deterministik berbasis aturan sempit yang ditetapkan manusia dibedakan, tetapi tidak otomatis berarti listing akan disetujui.
- Panduan Android menyebut AccessibilityService sebagai alat khusus, bukan pola umum untuk membuat aplikasi accessible.
- UsageStatsManager menyediakan statistik penggunaan dengan Usage Access; ia bukan API suspend/block real-time.
- Package visibility Android difilter. `QUERY_ALL_PACKAGES` tetap tidak sesuai baseline. Deklarasi launcher intent yang sangat luas juga tidak diasumsikan otomatis aman; evaluasi setiap `<queries>` secara sempit.
- `TYPE_ACCESSIBILITY_OVERLAY` berbeda dari `SYSTEM_ALERT_WINDOW` / `TYPE_APPLICATION_OVERLAY`. Jangan menyamakan atau meminta special access overlay umum tanpa justifikasi.

**Keputusan yang diterapkan**
- AccessibilityService tetap PoC bersyarat, bukan produksi.
- Service memfilter package target pilihan pengguna dan event minimum; tidak meminta screen text/window hierarchy jika tidak dibutuhkan.
- Tidak ada gesture/click/ubah setting sistem, anti-uninstall, stealth, atau penghalangan Emergency Access.
- UsageStatsManager hanya diagnostics/reconciliation.
- POC menguji overlay accessibility, target foreground, deeplink, recent apps, notification, split-screen, PiP, permission revocation, reboot, OEM/battery management, crash, dan fail-open.

### 3.2 Flutter–Kotlin dan lifecycle native

**Temuan yang dikonfirmasi**
- Pigeon menghasilkan typed API di atas platform channels standar dan cocok untuk kontrak Flutter–Kotlin yang perlu stabil.
- Komponen native yang harus beroperasi saat UI tidak aktif tidak boleh bergantung pada Flutter engine/widget lifecycle.
- Room 3.0 merupakan opsi Kotlin-first yang memakai KSP dan coroutines; versi dan driver harus dikunci melalui compatibility spike.
- WorkManager cocok untuk pekerjaan persistent yang dapat ditunda dan retry; bukan timer presisi detik.
- SystemClock.elapsedRealtime bersifat monotonic selama satu boot. Nilainya tidak dapat dibandingkan langsung melewati reboot.

**Keputusan yang diterapkan**
- Kotlin owns blocker/reward native state, local reward journal, timer, and boot recovery.
- Flutter menerima status/perintah melalui Pigeon; UI bukan source of truth untuk native enforcement.
- Kotlin-owned native state store menjadi satu-satunya writer untuk blocker/reward state, offline lease, timer, local reward journal, dan reward outbox; Flutter membaca projection melalui Pigeon.
- Flutter/Dart boleh memiliki reader-only store terpisah untuk cache/konten, bookmark, posisi baca, progres, dan preferensi. Tidak boleh ada wallet/timer/lease/reward-outbox writer kedua.
- Timer menggunakan monotonic clock + boot-session handling; state yang tidak dapat dipastikan setelah reboot harus conservative/fail-open.

### 3.3 Reward ledger dan offline settlement

**Temuan kritis**
- Tanda tangan dari Android Keystore/device-bound key tidak membuktikan bahwa bacaan benar-benar dilakukan, local log jujur, atau event terjadi sebelum lease expiry.
- Offline earning dan offline spending berarti server menghadapi kewajiban yang belum diketahui sampai sinkronisasi.
- Satu active offline device mengurangi risiko, tetapi tidak cukup tanpa reservasi spending, maximum liability, dan aturan ketika perangkat lama hilang/tidak pernah kembali.
- Menghitung balance dengan client read-modify-write rentan race/replay/double-spend.

**Keputusan yang diterapkan**
- Append-only server ledger dan local pending journal/outbox.
- Idempotency key, lease/device/session IDs, client sequence, unique constraints, atomic Postgres transaction/RPC, dan concurrency control.
- Reserved offline spending/max exposure dan unresolved lease policy harus disepakati sebelum offline spending production.
- Pending events tidak boleh dihapus diam-diam jika server menolak.
- Reward expiry tetap tidak ada; lease expiry 24 jam hanya mengatur entitlement offline dan fail-open.
- Jika perangkat reboot dan trusted lease time tidak dapat dibuktikan, state menjadi uncertain/degraded dan blocker fail-open.

### 3.4 Supabase security

**Temuan yang dikonfirmasi**
- Sejak rollout 2026, tabel baru dalam schema public tidak otomatis diekspos oleh Supabase Data API secara default pada proyek yang mengikuti setting baru; explicit Postgres GRANT diperlukan.
- GRANT dan RLS adalah dua lapisan yang berbeda.
- Database functions/RPC dijalankan dalam PostgreSQL; Edge Functions lebih sesuai untuk orchestration/integrasi eksternal.
- SECURITY DEFINER perlu perlakuan ketat; prefer SECURITY INVOKER untuk operasi normal.

**Keputusan yang diterapkan**
- Private schema untuk internal ledger jika tidak perlu diekspos.
- Exposed tables wajib RLS dan explicit least-privilege grants.
- Atomic wallet operation via SQL RPC, bukan update balance dari client.
- SECURITY DEFINER hanya jika alasan teknis terbukti, di private schema, empty search_path, schema-qualified, restricted EXECUTE, and explicit auth/ownership checks.
- service_role/secret never in mobile app.

### 3.5 AI tilawah/tasmi' dan lisensi

| Kandidat | Kegunaan PoC | Bukti self-reported | Lisensi / batas |
|---|---|---|---|
| Tilawa v2 Lite | Initial Product Vision v1.0 PoC candidate; baseline candidate to screen for current availability/maintenance | Developer overview reports ~24.7–25 MB and evaluation on 191 recitation clips; describes recitation tracking/basic memorization mismatch. | Code MIT; weights CC BY 4.0 with attribution. Hafs; not a Tajweed grader; Android phone performance must be re-established. |
| Tilawa v3 Lite | Additional alternative/successor candidate for recitation tracking and memorization mismatch | 24.87 MB; 388 held-out learner clips; reported precision 98.3%, recall 82.9%; phone PER 16.06%; qdat PER 2.68% | SDK code MIT; weights CC BY 4.0. Hafs; child voices not evaluated; hadr fast outside tested scope. |
| Golden Quran Tasmee Engine | Additional Android-native comparison candidate | 24.6 MB model; repo reports 0.92% studio PER, 1.04% noisy 3-ayah, 3.31% ordinary user recordings; 78.3% of planted word mistakes caught; 2% correct recitations had any marked word | Code Unlicense; weights CC BY-SA 4.0. The model license permits free/paid app use with attribution and training-data credits; adapted/retrained weights must remain CC BY-SA 4.0. Tanzil-derived token/span data has separate CC BY 3.0 obligations. Hafs only; child voices harder; detailed Tajweed coverage incomplete; require maturity review. |
| Abdou quran-asr-small | ASR comparator from Product Vision v1.0; transcription baseline, not complete recitation scorer | 33M parameters; ~36 MB int8 ONNX; overall WER/CER 4.49/2.17; phone subset WER/CER 10.45/2.84 | Model card lists MIT; training dataset terms must be reviewed separately. ASR is not Tajweed grading. |

No production model selected. Product Vision v1.0 continues to name Tilawa v2 Lite as the initial PoC candidate and quran-asr-small as comparator; v1.1 revalidation adds Tilawa v3 Lite and Golden Quran Tasmee Engine as candidates for comparative evaluation. A change to the initial v2 priority requires Product Owner approval. All metrics originate from model/developer claims and must not be presented as independently reproduced. Use a single speaker-disjoint blind benchmark, identical normalisation, same target passages, labelled error types, child/adult strata, phone/studio/noise/tempo, confidence calibration, FP/FN, memory, latency, battery, thermal, and licensing provenance. Do not treat model output as religious authority or automatic final proof of worship activity.

Models with non-commercial/paywall/advertising restrictions are not eligible for the paid app without written permission. Code license, weights, training audio, text reference, vocabulary, runtime, and SDK are separate licensing surfaces.

### 3.6 Indonesia child safety and social features

**Temuan dari naskah resmi**
- Permenkomdigi No. 9 Tahun 2026 menetapkan age bands 3–5, 6–9, 10–12, 13–15, dan 16–17; requires child age verification and self-assessment for products/features that children may access.
- Pasal 29 requires parental consent and low-risk constraints for child accounts depending on age; 16–17 also requires parental consent.
- Pasal 30 uses broad criteria for online social/networking services: social interaction, connecting/interacting with other users, and/or user material uploads. Services in scope are high-risk by default unless determined otherwise; under-16 accounts on services within that category must be deactivated.
- Kepmen No. 140 Tahun 2026 lists Instagram, Facebook, Threads, TikTok, YouTube, Bigo Live, Roblox, and X as the services designated high risk. Quran Wall is not in that list at the time of review; this does not settle the classification of its own interaction features.
- Google Play UGC policy requires terms before contribution, effective ongoing moderation, in-app report and block features, and safeguards against harmful monetization.

**Keputusan yang diterapkan**
- Social tasks/connections stay behind feature flags until legal self-assessment, age assurance, guardian consent, Terms, moderation, report/block, retention, and store policy gates pass.
- Do not assert a final legal classification based solely on the product feature label. Counsel must assess actual interactions and deployment structure per region.
- Child accounts do not have social graph/tasks in initial design; purchases are guardian-led. Paid features/subscriptions to children must be included in risk assessment.

### 3.7 Billing and Play target API

- Google Play requires API 36+ for new app submissions and updates from 31 August 2026.
- Current Billing integration documentation examined during review displayed Play Billing Library 9.2.1.
- Purchase tokens must be verified server-side; pending purchases do not grant Premium; RTDN triggers a fresh Developer API status query. Re-run compatibility spike immediately before implementation.

## 4. Risk and release gate summary

| Area | Current decision | Gate before production |
|---|---|---|
| Flutter/Kotlin shell | Conditional GO | M1 scaffold, Pigeon API, local tests, Android build/CI. |
| Accessibility blocker | PoC only | Play policy review, disclosure/consent/declaration, real-device/OEM proof, fail-open. |
| Package catalog | Allowlist only | Confirmed narrow manifest visibility and package test matrix. |
| Reward offline spending | Blocked pending design | Reserved liability, old-device recovery, replay/double-spend/reboot tests. |
| AI | PoC bake-off only | Independent speaker-disjoint corpus, real phones, license clearance, child-data decision. |
| Supabase | Architecture ready for design | Explicit grants/RLS/function security tests and migrations. |
| Billing | Compatibility spike | Server verification, RTDN, pending/grace/hold/refund/revoke tests. |
| Social / Family | Behind release gate | Indonesian self-assessment/legal review, age verification, guardian consent, UGC operations and Play review. |
| Quran content | Asset-by-asset | Rights register for text, translation, font, audio, model and offline caching. |

## 5. Change set in this review

The repository update creates:
- Technical Feasibility v1.1, retaining v1.0 as historical baseline.
- Six ADRs for Flutter/Kotlin boundary, blocker PoC, offline reward ledger, AI evaluation, child/social release gates, and Supabase security.
- This research review report.
- README, docs index, and project status updates.

No product pricing, product scope, reward caps/expiry, or launch country was changed. No application code, Supabase schema, CI workflow, APK, model, or release binary was created.

## 6. Source register

### Android and Google Play
- [Android — Create an accessibility service](https://developer.android.com/guide/topics/ui/accessibility/service)
- [Google Play — Use of the AccessibilityService API](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en)
- [Google Play — Sensitive permissions/APIs](https://support.google.com/googleplay/android-developer/answer/16558241?hl=en)
- [Google Play — Prominent disclosure and consent](https://support.google.com/googleplay/android-developer/answer/11150561?hl=en)
- [Android — Package visibility](https://developer.android.com/training/package-visibility/declaring)
- [Google Play — QUERY_ALL_PACKAGES](https://support.google.com/googleplay/android-developer/answer/10158779?hl=en)
- [Android — UsageStatsManager](https://developer.android.com/reference/android/app/usage/UsageStatsManager)
- [Android — AccessibilityWindowInfo](https://developer.android.com/reference/android/view/accessibility/AccessibilityWindowInfo)
- [Android — WindowManager.LayoutParams](https://developer.android.com/reference/android/view/WindowManager.LayoutParams)
- [Android — Background activity starts](https://developer.android.com/guide/components/activities/background-starts)
- [Google Play — Target API requirements](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en)
- [Google Play — UGC policy](https://support.google.com/googleplay/android-developer/answer/9876937?hl=en)
- [Google Play Billing integration](https://developer.android.com/google/play/billing/integrate)

### Flutter and Android application architecture
- [Flutter — Pigeon](https://docs.flutter.dev/interop/pigeon)
- [Flutter — Platform channels](https://docs.flutter.dev/platform-integration/platform-channels)
- [Android — Room 3.0 migration](https://developer.android.com/training/data-storage/room/migration-2-to-3)
- [Android — Room async queries](https://developer.android.com/training/data-storage/room/async-queries)
- [Android — WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
- [Android — SystemClock](https://developer.android.com/reference/android/os/SystemClock)

### Supabase
- [Supabase — Public tables no longer auto-exposed](https://supabase.com/changelog/45329-breaking-change-tables-not-exposed-to-data-and-graphql-api-automatically)
- [Supabase — Database functions](https://supabase.com/docs/guides/database/functions)
- [Supabase — Row Level Security](https://supabase.com/docs/guides/database/postgres/row-level-security)

### Indonesia child protection
- [JDIH — Permenkomdigi No. 9 Tahun 2026 (metadata)](https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026)
- [JDIH — Permenkomdigi No. 9 Tahun 2026 (official Indonesian text)](https://jdih.komdigi.go.id/produk_hukum/unduh/id/1007/t/peraturan+menteri+komunikasi+dan+digital+nomor+9+tahun+2026)
- [JDIH — Kepmen Komdigi No. 140 Tahun 2026](https://jdih.komdigi.go.id/produk_hukum/view/id/1008/t/keputusan-menteri-komunikasi-dan-digital-nomor-140-tahun-2026)
- [JDIH — Kepmen Komdigi No. 140 Tahun 2026 (official decree)](https://jdih.komdigi.go.id/produk_hukum/unduh/id/1008/t/keputusan+menteri+komunikasi+dan+digital+nomor+140+tahun+2026)

### Quran models and Quran text
- [Tilawa v3 model card](https://github.com/yazinsai/tilawa/blob/main/docs/model-card.md)
- [Tilawa repository and Android/Flutter SDK](https://github.com/yazinsai/tilawa)
- [Tilawa v3 model release](https://github.com/yazinsai/tilawa/releases/tag/models-v3)
- [Golden Quran Tasmee Engine](https://github.com/Golden-Quran/tasmee-engine)
- [Golden Quran model license](https://github.com/Golden-Quran/tasmee-engine/blob/main/MODEL_LICENSE.md) — permits paid-app use with attribution; adapted/retrained weights remain CC BY-SA 4.0.
- [Golden Quran NOTICE](https://github.com/Golden-Quran/tasmee-engine/blob/main/NOTICE)
- [Abdou quran-asr-small model card](https://huggingface.co/Abdou/quran-asr-small)
- [Tanzil text license](https://tanzil.net/docs/text_license)

---

**Kesimpulan audit:** CONDITIONAL GO untuk membangun fondasi M1 dan PoC terpisah. Tidak ada dasar untuk menjanjikan blocker anti-bypass, fraud-proof offline validation, akurasi AI untuk semua suara/riwayat, atau persetujuan Google Play sebelum bukti dan gate di atas dipenuhi.
