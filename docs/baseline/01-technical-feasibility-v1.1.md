# QURAN APP BLOCKER
## 01 — TECHNICAL FEASIBILITY

**Versi dokumen:** 1.1  
**Tanggal:** 15 Desember 2026  
**Status:** Revisi Technical Feasibility v1.1 — revalidasi riset dan pembaruan gerbang teknis  
**Dokumen induk:** `docs/baseline/00-product-vision-v1.1.md`  
**Pemilik keputusan:** Product Owner Quran App Blocker  
**Sifat dokumen:** Analisis kelayakan, rekomendasi teknis, risiko, dan rencana pembuktian

> **Penting — cara membaca keputusan**  
> Dokumen ini menurunkan Product Vision v1.1 menjadi kelayakan teknis, kontrak domain, risiko, dan bukti implementasi. Status **Baseline** berarti keputusan produk yang tidak diubah oleh revisi ini; **Rekomendasi** berarti pendekatan yang disarankan; **Perlu PoC** berarti harus dibuktikan; dan **Gerbang kebijakan** berarti wajib ditinjau terhadap ketentuan platform/regulasi. Revisi v1.1 mengintegrasikan revalidasi sumber primer per 15 Desember 2026. Keputusan Product Vision v1.0 yang masih berlaku telah dibawa ke v1.1; v1.0 tetap menjadi riwayat. Jika ada pertentangan teknis, ketentuan v1.1 dan ADR terkait yang berlaku. Revisi ini tidak mengubah product scope, pricing, atau reward limits.

---

## 1. Tujuan dokumen

Dokumen ini menilai apakah ruang lingkup Quran App Blocker pada Product Vision v1.1 dapat diwujudkan dengan teknologi yang tersedia, batasan sistem operasi Android, layanan backend, sumber konten, model AI, serta ketentuan distribusi aplikasi.

Kajian ini menjawab pertanyaan berikut:

1. Bagian mana yang dapat dibangun dengan teknologi yang sudah tersedia?
2. Bagian mana yang berisiko tinggi karena bergantung pada perilaku Android, kebijakan Google Play, perangkat OEM, atau lisensi pihak ketiga?
3. Pilihan teknologi apa yang paling masuk akal untuk prototipe awal?
4. Bukti apa yang harus dikumpulkan sebelum fitur dinyatakan layak masuk implementasi penuh?
5. Apa syarat teknis minimum untuk melanjutkan ke PRD, SRS, dan arsitektur sistem?

Dokumen ini bukan desain sistem final, bukan spesifikasi implementasi rinci, dan bukan jaminan bahwa Google Play akan menyetujui seluruh penggunaan API.

## 2. Acuan dan batas analisis

### 2.1 Acuan utama

Seluruh analisis harus konsisten dengan `00 — Product Vision v1.1`, terutama:

- Android sebagai platform rilis pertama.
- Flutter untuk UI dan alur aplikasi; Kotlin untuk kemampuan native Android.
- Katalog aplikasi target MVP hanya mencakup tiga kategori: **Game, Media Sosial, dan Hiburan**. Tidak ada kategori keempat dalam MVP; kategori tambahan memerlukan change control. Pemilihan target memakai katalog aplikasi yang didukung dan tidak bergantung pada `QUERY_ALL_PACKAGES`.
- AccessibilityService sebagai kandidat yang harus diuji, bukan keputusan produksi final; UsageStatsManager sebagai pendukung/diagnostik.
- Fail-open dan Emergency Access sebagai prinsip keselamatan wajib.
- AI tilawah/tasmi' berjalan on-device/offline. Product Vision v1.1 menetapkan Tilawa v3 Lite sebagai kandidat utama PoC; Golden Quran Tasmee Engine menjadi comparator Android-native dan Abdou quran-asr-small menjadi ASR/transcription baseline saja. Tilawa v2 Lite dari Product Vision v1.0 tidak lagi menjadi kandidat aktif. Tidak ada model yang dipilih untuk produksi. Peran dan batas kandidat dijelaskan di §6.2 dan §19.6.
- Quran Reader, progres, bookmark, audio, dan konten offline.
- Google Play Billing langsung untuk trial/Premium/Gift pada Android.
- Supabase sebagai backend; Google Sign-In; sinkronisasi sejak awal.
- Fitur sosial termasuk MVP. Untuk perencanaan kepatuhan, tugas yang dibuat pengguna dan terlihat oleh koneksi diperlakukan sebagai UGC sampai review kebijakan menyatakan lain; kontrol report/block dan moderasi minimum menjadi gate rilis.
- Konten Al-Qur'an, terjemahan, font, dan audio hanya boleh digunakan setelah lisensi diverifikasi.

### 2.2 Batas kajian

Kajian berfokus pada Android dan backend yang diperlukan untuk mendukung peluncuran pertama di Indonesia. Product Vision v1.1 menetapkan strategi **Indonesia-first**: Indonesia menjadi pasar peluncuran awal, sedangkan negara lain diaktifkan bertahap setelah country readiness gate masing-masing terpenuhi. Arsitektur tetap disiapkan untuk multi-country sejak awal, termasuk konfigurasi bahasa, mata uang, harga regional, zona waktu, lisensi konten, privasi, dukungan pengguna, dan ketentuan platform. Kajian teknis ini tidak menyatakan bahwa kesiapan multi-country berarti semua negara siap diluncurkan bersamaan. iOS, desktop, dan platform lain tidak dinyatakan layak hanya karena Flutter mendukung multi-platform. Fitur sosial, pembayaran, Gift Premium, reader, dan AI tetap dinilai karena semuanya termasuk ruang lingkup baseline produk.

### 2.3 Asumsi yang tidak boleh dianggap sebagai fakta

- Tidak diasumsikan seluruh aplikasi terpasang dapat ditemukan atau diblokir.
- Tidak diasumsikan AccessibilityService pasti disetujui Google Play untuk use case Quran App Blocker.
- Tidak diasumsikan blocker selalu aktif pada semua OEM, kondisi hemat baterai, atau perangkat yang dimodifikasi.
- Tidak diasumsikan angka benchmark AI dari pengembang akan terulang pada perangkat low-end dan pengguna nyata.
- Tidak diasumsikan API audio/terjemahan yang gratis memberi hak komersial, caching, dan distribusi offline.
- Tidak diasumsikan Supabase menyediakan sinkronisasi offline-first otomatis untuk seluruh model data aplikasi.
- Reward offline telah diputuskan boleh dilakukan selama offline entitlement/lease valid; teknis local ledger, device binding, anti-replay, dan rekonsiliasi masih harus dibuktikan.
- Tidak diasumsikan plugin Flutter sudah mendukung rilis terbaru Google Play Billing Library pada saat implementasi.

### 2.4 Aturan konsistensi dan prioritas keputusan

1. Product Vision v1.1 adalah sumber keputusan produk. Dokumen ini hanya menurunkan keputusan tersebut menjadi kelayakan, pilihan implementasi, risiko, dan bukti yang diperlukan.
2. Status **Baseline** tidak boleh diubah oleh rekomendasi teknis tanpa persetujuan Product Owner.
3. **Rekomendasi** dan **Perlu PoC** bukan fitur/kontrak produksi sampai disetujui atau dibuktikan.
4. **Gerbang kebijakan** harus lulus sebelum fitur terkait dirilis. Bila persyaratan toko aplikasi bertentangan dengan preferensi UX, fitur harus disederhanakan, dibatasi, atau ditahan; kebijakan tidak boleh diakali.
5. Hal yang belum diputuskan harus tercatat dalam daftar keputusan terbuka dan tidak boleh diputuskan diam-diam di kode atau desain.

### 2.5 Cakupan pemeriksaan multi-disiplin

Pemeriksaan konsistensi dan kelayakan dilakukan menggunakan sudut pandang disiplin berikut. Ini adalah kerangka review dokumen berbasis sumber dan dokumentasi teknis, bukan klaim konsultasi langsung dengan individu eksternal.

| Disiplin pemeriksaan | Fokus pemeriksaan | Hasil yang harus dijaga |
|---|---|---|
| Product Management | Visi, scope, decision status, MVP boundary, priority | Tidak mengubah keputusan pemilik produk secara diam-diam. |
| Android Platform Engineering | Package visibility, service lifecycle, background execution, OEM | Semua kemampuan blocker diberi status PoC/gate sampai terbukti. |
| Google Play Policy & App Distribution | QUERY_ALL_PACKAGES, AccessibilityService, UGC, account deletion, target API | Tidak menjanjikan approval; semua disclosure dan compliance menjadi release gate. |
| Mobile Architecture & QA | Flutter/Kotlin boundary, offline-first, device matrix, failure handling | Pemisahan tanggung jawab dan pengujian lintas perangkat jelas. |
| Billing & Entitlement | Billing Library, purchase verification, gift SKU, refund, lifecycle | Status finansial bersumber dari Play/backend; gift model tidak diasumsikan dapat dibundel. |
| Backend, Security & Privacy | Supabase, RLS, idempotency, retention, account deletion | Server-authoritative untuk transaksi/entitlement dan minimisasi data ibadah. |
| Quran AI / ASR | Model, riwayat, offline runtime, evaluation corpus, uncertainty | Model kandidat bukan model produksi; hasil tidak pasti tidak dihukum otomatis. |
| Quran Content & Licensing | Teks, mushaf/font, terjemahan, qari/audio, offline rights | Tidak ada aset yang dirilis tanpa hak distribusi yang terdokumentasi. |

## 3. Kesimpulan eksekutif

### 3.1 Putusan kelayakan keseluruhan

**PUTUSAN: FEASIBLE WITH CONDITIONS — layak dilanjutkan ke prototipe dan validasi bertahap; belum layak dinyatakan siap dibangun penuh atau dirilis.**

Sebagian besar komponen dapat dibangun dengan teknologi yang tersedia. Tantangan utama tetap Android App Blocker, kepatuhan fitur sosial/anak, kualitas AI pada perangkat nyata, entitlement/billing, dan konsistensi offline reward lintas perangkat.

**Gate paling kritis tetap Gate 0 — Android blocker feasibility dan policy review.** Gate berikutnya yang penting adalah Gate 4 reward ledger/offline lease serta Gate 5/6 untuk klasifikasi risiko anak dan fitur sosial di Indonesia. Penetapan usia desain 3+ tidak menghapus kewajiban penilaian risiko, persetujuan wali, dan deklarasi Google Play Families.

### 3.2 Ringkasan per domain

| Domain | Penilaian awal | Risiko | Kesimpulan |
|---|---|---:|---|
| Flutter app shell + Kotlin integration | Layak | Rendah | Arsitektur sesuai kebutuhan; gunakan batas modul yang jelas. |
| Android app blocker | Bersyarat | **Kritis** | Detection, intervensi UI, lifecycle OEM, fail-open, dan jalur kebijakan harus dibuktikan. |
| App catalog / package visibility | Bersyarat | Sedang | Katalog tiga kategori; gunakan visibilitas paket terbatas dan terdeklarasi. |
| AI tilawah/tasmi' on-device | Layak untuk PoC | Tinggi | Kandidat tersedia; kualitas/performa ponsel dan dataset anak memerlukan evaluasi terpisah. |
| Quran Reader / teks Uthmani | Layak | Sedang | Dapat dibangun; sumber/edisi/checksum/atribusi wajib dikontrol. |
| Terjemahan / font / audio | Bersyarat | Tinggi | Hak komersial, offline, wilayah, dan distribusi harus dibuktikan per aset. |
| Google Play Billing / Premium | Layak | Sedang | Verifikasi backend, entitlement lifecycle, regional pricing, cancel/refund wajib. |
| Gift Premium | Bersyarat | Sedang–tinggi | Ledger/kode dapat dibangun; klasifikasi one-time service entitlement dan SKU perlu validasi. |
| Reward offline | Bersyarat | Tinggi | Local ledger + signed device-bound lease layak diuji; double-spend dan reboot recovery harus dibuktikan. |
| Social MVP | Bersyarat | Tinggi | State machine dapat dibangun; UGC, risk classification, moderation, age gating menjadi release gate. |
| Family Mode / child profiles | Bersyarat | Tinggi | Reader/audio terbatas dapat dirancang; akun, consent, age assurance, Families policy perlu validasi. |
| Supabase / backend security | Layak | Sedang | RLS, server-authoritative ledger, idempotency, audit, dan data minimization wajib. |
| Peluncuran Indonesia | Layak bersyarat | Tinggi | Launch hanya setelah policy, content, billing, child safety, support, dan store gates. |
| Ekspansi global | Layak bertahap | Sedang–tinggi | Per-country enablement dengan localized pricing, legal, content, and support gates. |
## 4. Arsitektur teknis kandidat

### 4.1 Rekomendasi arsitektur tingkat tinggi

Rekomendasi awal adalah **Flutter-first dengan Android native module berbasis Kotlin**, serta Supabase sebagai backend utama. Pilihan ini menjaga sebagian besar pengalaman pengguna tetap dalam satu codebase, tetapi tidak memaksa fitur yang terikat OS dikerjakan di Flutter.

**Alur komponen secara logis:**

- **Flutter application:** login, home, Quran Reader, Reward, Social, Premium, dan UI Mode Keluarga dengan feature gating per kelompok usia.
- **Guardian / child profile layer:** profil anak yang terhubung ke akun wali, consent record, age band, feature flags, dan parental controls; detail verifikasi harus ditetapkan setelah legal/privacy review.
- **Android native layer (Kotlin):** permission, blocker adapter/service status, package checks, audio/background integration, serta billing adapter bila dibutuhkan.
- **Kotlin-owned native state store:** satu database lokal yang menjadi satu-satunya writer untuk state blocker, sesi/foreground timer, offline lease, provisional reward state, append-only reward journal, dan reward outbox. Room 3.0 adalah kandidat, belum pilihan final sampai compatibility spike lulus.
- **Flutter-owned reader store:** store terpisah hanya bila diperlukan untuk cache teks/konten reader, bookmark, posisi baca, dan preferensi reader. Drift/SQLite dapat dievaluasi untuk domain reader ini; tidak boleh menulis state blocker, timer, lease, atau reward wallet.
- **Cross-layer contract:** Flutter membaca projection/status dan mengirim command melalui Pigeon; tidak mengakses tabel native secara langsung atau membuat salinan wallet yang dapat ditulis.
- **On-device AI runtime:** model ONNX dan adapter inference; audio bacaan tetap diproses di perangkat.
- **Supabase backend:** Auth, PostgreSQL, RLS, Edge Functions, Storage, profil, subscription, gift ledger, task, dan sinkronisasi.
- **External platform services:** Google Play Billing untuk purchase/RTDN serta Google Sign-In untuk autentikasi.

`*` Billing implementation may use Flutter plugin or Kotlin-native wrapper. The final choice depends on compatibility with the current Billing Library version at implementation time.

### 4.2 Batas tanggung jawab komponen

| Komponen / store | Tanggung jawab dan hak tulis | Batas yang dilarang |
|---|---|---|
| Flutter UI | Screen, navigation, user flows, settings, reader interface, task/gift experience; menampilkan projection dari state native | Tidak menghitung timer blocker, tidak mengubah reward balance/lease/journal, dan tidak menjadi sumber kebenaran entitlement. |
| Flutter-owned reader store | Cache reader, metadata konten, bookmark, posisi baca, progres reader, dan preferensi UI bila store terpisah dibutuhkan | Tidak menyimpan salinan writable dari blocker state, reward wallet, offline lease, atau native timer. |
| Kotlin native layer | Permission, service lifecycle, package checks, foreground target state, blocker timer, native state transitions, boot recovery | Tidak mengandalkan lifecycle Flutter/Dart untuk menjaga state native. |
| Kotlin-owned native state store | Satu-satunya writer lokal untuk blocker/reward native state, lease, sesi, provisional wallet state, append-only reward journal, dan transactional reward outbox | Tidak menjadi otoritas final purchase/Premium atau accepted server ledger; Flutter tidak boleh menulis domain ini. |
| Pigeon API | Typed command/query dan projection antara Flutter dengan Kotlin | Bukan storage kedua dan bukan kanal untuk arbitrary SQL/direct database access. |
| On-device AI | Memproses audio lokal dan menghasilkan output advisory/confidence sesuai scope model yang diuji | Tidak mengirim audio mentah ke backend, menilai seluruh tajwid, atau bertindak sebagai otoritas agama. |
| Supabase | Auth, database, RLS, Edge Functions, server-side business rules, accepted reward ledger, purchase/gift entitlement, audit | Tidak mempercayai status purchase atau reward hanya dari klaim client. |
| Google Play | Checkout Android, product catalog, subscription status, purchase state | Tidak menyediakan aturan sosial, reward time wallet, atau gift queue milik aplikasi. |

### 4.3 Prinsip arsitektur

1. **Trust the server for entitlements.** Status Premium, redemption Gift, dan transaksi sosial penting harus diverifikasi backend.
2. **Local-first for reading.** Quran Reader, posisi terakhir, bookmark, dan progres harus tetap usable tanpa internet.
3. **Fail-open for device enforcement.** Jika blocker tidak dapat memastikan statusnya, akses aplikasi target tidak boleh ditahan tanpa batas.
4. **Privacy by minimization.** Audio bacaan, transkrip, dan data yang tidak diperlukan tidak dikirim atau disimpan server.
5. **Idempotent operations.** Purchase, grant reward, redeem gift, dan sinkronisasi harus mempunyai event/key unik agar retry tidak menggandakan hak.
6. **Platform-specific code stays isolated.** Semua akses AccessibilityService, package visibility, billing, dan audio native berada di adapter/service Kotlin yang dapat diuji terpisah.
7. **Age and feature gating are server-enforced.** Age band, guardian consent, and region rules must be checked in backend authorization; UI hiding alone is not a security boundary.

Flutter mendukung interoperabilitas dengan kode native dan platform channels; dokumentasi Flutter terbaru juga menganjurkan pemisahan UI/data layer serta repository pattern. [R08][R09]

## 5. Android platform feasibility

### 5.1 Minimum SDK dan target API

| Parameter | Rekomendasi awal | Status dan catatan |
|---|---|---|
| `minSdkVersion` | API 24 (Android 7.0) | Baseline sementara karena Flutter `in_app_purchase` yang diperiksa mendukung Android SDK 24+; tetap harus dikunci setelah dependency matrix dan PoC blocker/AI. |
| `targetSdkVersion` | API 36 atau lebih tinggi | Persyaratan Google Play untuk aplikasi baru dan update sejak 31 Agustus 2026. [R01] |
| `compileSdk` | Versi stabil yang kompatibel dengan target API dan toolchain saat coding | Tidak dikunci dalam dokumen ini; tetapkan pada setup engineering. |
| Arsitektur CPU | Prioritaskan ARM64; dukungan ABI lain sesuai kebutuhan distribusi | Uji model AI dan paket native untuk ABI yang akan didistribusikan. |

Minimum SDK dan target API adalah dua hal berbeda. Min SDK menentukan Android tertua yang dapat memasang aplikasi; target API menentukan perilaku kompatibilitas serta persyaratan distribusi Google Play.

### 5.2 Katalog aplikasi target dan package visibility

**Baseline Product Vision v1.1:** katalog blocker MVP hanya menargetkan tiga kategori berikut:

- **Game**
- **Media Sosial**
- **Hiburan** (misalnya layanan streaming video atau musik dan aplikasi konsumsi hiburan lain yang dimasukkan ke katalog resmi produk)

Aplikasi di luar tiga kategori tersebut bukan target pemblokiran MVP. Produk tidak menjanjikan kemampuan untuk memilih semua aplikasi yang terpasang di perangkat.

**Temuan teknis dan kebijakan:**

- Android menyediakan package visibility filtering. Aplikasi dapat mendeklarasikan package tertentu melalui `<queries>` di manifest, atau mendeklarasikan intent signature untuk kebutuhan yang sesuai. [R03]
- `QUERY_ALL_PACKAGES` memberi akses luas terhadap inventaris seluruh aplikasi terpasang, bukan hanya aplikasi Game, Media Sosial, atau Hiburan. Google Play menganggap inventaris tersebut sebagai data personal/sensitif dan membatasi izin luas itu pada fungsi inti tertentu. Developer harus dapat membuktikan mengapa metode yang lebih sempit tidak cukup. [R02][R03]
- Membatasi produk pada tiga kategori **tidak otomatis membuat `QUERY_ALL_PACKAGES` dapat diterima**. Karena kebutuhan MVP hanya mencakup katalog terpilih, pendekatan yang disarankan adalah menghindari izin tersebut dan melakukan query hanya pada package yang sudah ditentukan.
- Android tidak menyediakan filter package visibility yang secara otomatis berarti “semua game”, “semua media sosial”, atau “semua hiburan”. Kategori merupakan metadata katalog produk; pemeriksaan installed/not-installed dilakukan terhadap daftar `package_name` spesifik yang disediakan aplikasi.
- Daftar package yang dapat diperiksa harus dibatasi dan diverifikasi. Ketersediaan aplikasi dan package identifier dapat berbeda menurut negara, versi aplikasi, distribusi, serta perangkat. [R03]

**Rekomendasi implementasi:**

1. Buat registry aplikasi target berisi `package_name`, nama tampilan, kategori (`GAME`, `SOCIAL`, atau `ENTERTAINMENT`), icon reference, negara, versi dukungan, dan status verifikasi.
2. Isi katalog MVP hanya dengan aplikasi yang telah disetujui masuk ke salah satu dari tiga kategori tersebut. Jangan memasukkan kategori lain sebagai target blocker.
3. Deklarasikan package yang diperlukan secara spesifik di `<queries>` pada Android manifest. Jangan menambahkan `QUERY_ALL_PACKAGES` sebagai jalan pintas untuk mengambil inventaris perangkat.
4. Pemeriksaan lokal hanya dilakukan terhadap package yang telah dideklarasikan dan tercantum dalam katalog. UI menampilkan status `supported`, `installed`, `not_installed`, atau `not_supported` hanya jika status tersebut benar-benar dapat diketahui.
5. Aplikasi baru dapat ditambahkan ke katalog melalui proses kurasi, perubahan manifest, release aplikasi, dan regression test. Jangan mengasumsikan daftar package yang diubah di backend saja otomatis membuat aplikasi tersebut terlihat oleh Android.
6. Jangan menyimpan atau mengirim daftar inventaris aplikasi pengguna ke backend. Kirim hanya data yang benar-benar diperlukan untuk preferensi target yang dipilih pengguna, sesuai privacy notice.

**Risiko dan konsekuensi UX:** pendekatan allowlist membuat cakupan target MVP lebih terkendali dan mengurangi kebutuhan melihat inventaris aplikasi secara luas, tetapi katalog tidak mencakup semua aplikasi di Play Store. Kategori adalah hasil kurasi manusia, bukan filter Android otomatis. Hanya Game, Media Sosial, dan Hiburan yang boleh ditampilkan sebagai target MVP. Aplikasi yang belum masuk katalog atau tidak dapat diperiksa harus ditampilkan sebagai tidak didukung/tidak tersedia. Pembaruan metadata yang telah dideklarasikan dapat dilakukan dari backend; package baru membutuhkan update aplikasi.

### 5.3 Kandidat metode deteksi dan enforcement

| Pendekatan | Potensi penggunaan | Kelebihan | Batasan/risiko | Penilaian |
|---|---|---|---|---|
| AccessibilityService | Mengamati perubahan UI/foreground event untuk mendeteksi target yang dibuka; kandidat PoC blocker | Event berbasis sistem, dapat merespons perubahan UI tanpa polling agresif | Akses sensitif, perlu disclosure/consent, layanan dapat dimatikan pengguna, ada risiko kesesuaian kebijakan dan ekspektasi Android | **PoC kritis; belum disetujui produksi** |
| UsageStatsManager | Diagnostik atau indikasi penggunaan aplikasi | API resmi untuk data statistik penggunaan | Memerlukan Usage Access khusus; statistik berbasis interval/riwayat bukan mekanisme enforcement real-time yang dapat diandalkan | Pendukung saja |
| `QUERY_ALL_PACKAGES` | Mengetahui seluruh inventory aplikasi | Discovery luas | Kebijakan Google Play sangat ketat; tidak sesuai baseline produk | **Tidak digunakan sebagai baseline** |
| Overlay `SYSTEM_ALERT_WINDOW` | Alternatif tampilan intervensi di atas aplikasi lain | Dapat menampilkan UI di atas app dalam kondisi yang diizinkan | Special access sensitif, potensi penolakan/ketidaknyamanan, tidak boleh menjadi jalan pintas untuk menguasai perangkat | Eksperimen terbatas saja, policy review wajib |
| DevicePolicyManager / Lock Task | Pengelolaan perangkat milik organisasi/kiosk | Kontrol perangkat lebih kuat pada skenario terkelola | Umumnya memerlukan Device Owner/Profile Owner atau managed device; bukan model instalasi consumer umum | Tidak cocok untuk baseline consumer |
| Notification / in-app reminder | Mengingatkan atau mengarahkan pengguna kembali | Lebih rendah risiko | Tidak mencegah aplikasi target dibuka | Fallback UX, bukan blocker |

AccessibilityService memiliki lifecycle yang dikelola Android dan hanya diaktifkan melalui tindakan eksplisit pengguna di Settings. Quran App Blocker tidak dirancang untuk membantu pengguna dengan disabilitas dan tidak boleh mendeklarasikan `isAccessibilityTool=true`. Kebijakan Google Play mengizinkan penggunaan Accessibility API oleh aplikasi non-aksesibilitas hanya di bawah batas tertentu, termasuk disclosure terpisah di dalam aplikasi, persetujuan afirmatif, deklarasi/approval Play Console yang berlaku, dan otomasi yang sempit, deterministik, serta dipahami pengguna. Ketentuan itu **bukan jaminan** bahwa model blocker ini akan disetujui atau cocok dengan intended use Android. Karena itu AccessibilityService tetap menjadi kandidat PoC dengan risiko tinggi dan memerlukan policy review tertulis sebelum keputusan produksi. [R04][R05][R06]

UsageStatsManager memerlukan akses Usage Access khusus yang diberikan pengguna melalui Settings; ia menyediakan statistik penggunaan dan bukan API yang dengan sendirinya mencegah aplikasi dibuka. [R07]

### 5.4 Risiko tampilan intervensi

Android membatasi peluncuran Activity dari background untuk mencegah UI yang mengganggu dan serangan task hijacking. Karena itu, arsitektur tidak boleh mengasumsikan aplikasi dapat selalu membuka halaman blocker secara paksa setiap kali target dibuka. [R10]

**Hal yang wajib diuji dalam PoC:**

- apakah event dari target package dapat dikenali konsisten;
- apakah intervensi yang dipilih dapat ditampilkan secara sah dan stabil;
- perilaku ketika target dibuka melalui launcher, recent apps, deep link, notification, split-screen, picture-in-picture, atau app clone;
- apakah ada jalur yang membuat target lolos tanpa intervensi;
- apakah Emergency Access selalu dapat digunakan;
- apakah mekanisme tidak menghalangi sistem operasi, tombol Home/Back, pengaturan izin, uninstall, panggilan darurat, atau fungsi penting perangkat.

### 5.5 Lifecycle, background dan variasi OEM

AccessibilityService dikelola sistem, tetapi dapat dihentikan/dimatikan oleh pengguna dan perilaku perangkat dapat berbeda karena OEM, battery optimization, memory pressure, versi Android, dan konfigurasi keamanan.

PoC harus memeriksa sekurang-kurangnya:

- service disconnect/reconnect;
- layar mati/menyala dan device idle;
- reboot perangkat;
- force stop dan app update;
- battery saver dan adaptive battery;
- OEM battery manager pada beberapa vendor;
- perubahan permission ketika aplikasi berjalan;
- update aplikasi target;
- kehilangan network;
- perubahan waktu sistem/time zone.

Jangan menyelesaikan ketidakstabilan dengan meminta pengguna menonaktifkan seluruh fitur keamanan atau membuat service persisten secara tersembunyi. Penjelasan tentang pengaturan baterai harus opsional, transparan, dan tidak meniadakan kontrol pengguna.

### 5.6 Status blocker dan aturan fail-open

Status layanan perlu dipisahkan dari status Premium dan status Reward. Rekomendasi enum internal:

- `BLOCKING` — service, permission, package support, dan konfigurasi terverifikasi aktif;
- `OFF` — pengguna mematikan blocker;
- `DEGRADED` — service/permission terganggu atau status target tidak dapat dipastikan;
- `UNSUPPORTED` — target/perangkat tidak didukung;
- `RECOVERY_REQUIRED` — perlu tindakan pengguna untuk mengaktifkan kembali komponen yang hilang.

**Fail-open wajib diterapkan** pada keadaan berikut: service berhenti, permission dicabut, package target tidak lagi dikenali, status layanan tidak pasti, aplikasi mengalami kerusakan, atau entitlement Premium dianggap tidak aktif menurut aturan Product Vision. App target kembali dapat digunakan secara normal. Emergency Access tersedia tanpa Premium dan tidak boleh terkunci oleh reward timer.

Catatan: fail-open adalah keputusan keselamatan produk. Hal ini berarti aplikasi tidak dapat memasarkan dirinya sebagai pengunci yang tidak bisa ditembus atau kontrol parental/device-management tingkat sistem.

### 5.7 Gate kelayakan Android blocker

Blocker hanya dapat naik dari PoC ke implementasi MVP jika seluruh poin berikut lulus:

1. Policy review tertulis dan dokumentasi deklarasi AccessibilityService menunjukkan jalur distribusi yang dapat dipertanggungjawabkan.
2. Detection dan intervensi berhasil pada katalog target yang disepakati di device matrix.
3. Permission revocation, service crash, reboot, battery saver, dan OEM lifecycle menghasilkan status yang benar serta pulih secara aman.
4. Tidak ada mekanisme yang menghalangi uninstall, menonaktifkan keamanan Android, atau menutup Emergency Access.
5. Fail-open benar-benar teruji dan tidak menahan pengguna dalam kondisi terkunci.
6. Disclosure, consent, privacy notice, dan Play Console declaration selesai sebelum rilis.
7. Klaim pemasaran sesuai dengan kemampuan aktual dan daftar target yang diuji.

**Jika poin 1 tidak lulus, jangan lanjutkan blocker berbasis AccessibilityService ke produksi.** Evaluasi ulang pendekatan produk sebelum investasi lanjutan.

## 6. Kelayakan AI tilawah/tasmi' on-device

### 6.1 Kebutuhan produk

AI pada baseline Product Vision v1.1 hanya membantu memeriksa kecocokan ayat/urutan dan kesalahan hafalan dasar dalam kemampuan model yang telah divalidasi. AI bukan penilai menyeluruh tajwid, makhraj, kualitas suara, atau otoritas agama.

Jalur manual/senyap tetap tersedia dengan status `SELF_CONFIRMED`. AI `UNCERTAIN` harus memberi kesempatan untuk mencoba lagi atau menggunakan jalur manual bila diaktifkan.

### 6.2 Kandidat model dan status shortlist evaluasi

**Keputusan Product Owner pada Product Vision v1.1:** Tilawa v3 Lite menjadi kandidat utama PoC. Golden Quran Tasmee Engine menjadi comparator Android-native dan Abdou quran-asr-small menjadi ASR/transcription baseline saja. Tilawa v2 Lite adalah kandidat pada Product Vision v1.0 yang telah digantikan untuk prioritas PoC aktif. Keputusan ini menetapkan prioritas pengujian, bukan persetujuan model produksi.

| Kandidat | Status terhadap baseline dan peran evaluasi | Hasil publik yang dilaporkan (klaim pengembang/model card) | Lisensi dan batas utama |
|---|---|---|---|
| **Tilawa v3 Lite** | Kandidat utama PoC yang disetujui Product Owner untuk recitation tracking dan mismatch hafalan dasar. | Model card menyebut ukuran Lite sekitar 24,87 MB (Full 68,11 MB), 388 held-out learner clips, precision 98,3%, recall 82,9%, phone PER 16,06%, dan qdat-bench PER 2,68%. | Kode SDK MIT; weights v3 CC BY 4.0 dengan atribusi. Scope Hafs; suara anak belum dievaluasi; hadr cepat di luar cakupan yang dilaporkan. Package, runtime, dan performa pada perangkat Android target harus diuji. [R41][R42] |
| **Golden Quran Tasmee Engine** | Comparator Android-native untuk pencocokan bacaan; evaluasi C11/JNI, ABI, maintenance, dan integrasi menjadi bagian PoC. | Repository melaporkan weights sekitar 24,6 MB dan engine sekitar 0,1 MB; PER 0,92% studio, 1,04% pada noisy three-ayah, 3,31% ordinary-user recordings; 78,3% planted word mistakes caught dan 2,0% correct recitations memiliki minimal satu marked word. | Kode Unlicense; weights CC BY-SA 4.0. MODEL_LICENSE menyatakan penggunaan app gratis/berbayar diperbolehkan dengan attribution dan training-data credits; weights yang diubah/retrained tetap CC BY-SA 4.0. Aset token/span turunan Tanzil memiliki kewajiban CC BY 3.0 terpisah. Scope Hafs; keterbatasan tajwid dan suara anak masih perlu dievaluasi; periksa NOTICE dan provenance. [R43] |
| **Abdou quran-asr-small** | ASR/transcription baseline saja; bukan tajwid grader, full recitation scorer, atau reward verifier. | Model card menyebut 33M parameter, sekitar 36 MB int8 ONNX, overall WER/CER 4,49/2,17 dan phone-subset WER/CER 10,45/2,84. | Model card mencantumkan MIT; dataset pelatihan, reference text, dan dependencies memiliki ketentuan tersendiri yang harus diperiksa. ASR transcription/ayah matching bukan penilaian tajwid atau bukti reward. [R12][R44] |

Seluruh angka di atas adalah laporan pengembang dan **belum direproduksi secara independen oleh Quran Wall**. Dataset, label, normalisasi, tugas, dan skema scoring berbeda; angka PER/WER/CER tidak dapat dibandingkan langsung sebagai satu ranking. Candidate role hanya menentukan apa yang diuji, bukan keputusan adopsi.

**Aturan keputusan:**
1. Uji Tilawa v3 Lite terlebih dahulu sebagai kandidat utama PoC sesuai persetujuan Product Owner, termasuk status release, hashes, license, runtime, dan compatibility.
2. Uji Golden Quran Tasmee Engine sebagai comparator Android-native; evaluasi integrasi C11/JNI, ABI, maintenance, provenance, dan kewajiban CC BY-SA.
3. Uji Abdou quran-asr-small sebagai ASR/transcription baseline saja; jangan menyimpulkan kemampuan tajwid atau reward verification dari WER/CER.
4. Gunakan satu protokol benchmark buta yang sama sejauh tugas memungkinkan; metrik recognition dan mismatch harus dianalisis terpisah dan tidak digabung menjadi satu ranking lintas tugas.
5. Tidak ada kandidat yang boleh ditetapkan sebagai model produksi sebelum benchmark independen bersama, pemeriksaan lisensi seluruh komponen, validasi domain, dan profiling perangkat lulus.
6. Anak, qira'at/riwayah yang tidak tercakup, serta tempo/kondisi di luar evaluasi harus ditandai unsupported/uncertain; jangan mengekstrapolasi hasil model.

### 6.3 Rekomendasi pipeline AI

1. Pengguna memilih mode tilawah atau tasmi' dan memilih rentang surah/ayat.
2. Aplikasi memeriksa izin mikrofon dan menjelaskan bahwa audio diproses secara lokal.
3. Audio diproses dalam buffer di perangkat; jangan unggah audio mentah ke backend.
4. Model melakukan speech/recitation recognition dan menghasilkan urutan token/kata/posisi sesuai kemampuan model.
5. Adapter membandingkan hasil terhadap referensi teks dan aturan validasi untuk mendeteksi mismatch dasar.
6. Confidence dan jenis mismatch dipetakan menjadi `PASSED`, `RETRY`, atau `UNCERTAIN`.
7. Hasil sesi difinalisasi satu kali sebagai activity result dengan provenance/model version dan status confidence. Reward Engine menerapkan aturan eligibility, cap, lease, dan ledger yang disetujui; output model mentah bukan bukti final aktivitas dan tidak otomatis memberi reward.
8. Jalur membaca manual/senyap ditandai `SELF_CONFIRMED`, tidak boleh dilabel ulang menjadi `AI_VERIFIED`.

### 6.4 Kriteria PoC AI

Pengujian wajib memakai satu protokol benchmark bersama, rekaman evaluasi yang hak penggunaannya jelas, blind speaker-disjoint holdout, split train/validation/test yang terdokumentasi, dan pemeriksaan data leakage/contamination. Gunakan perangkat Android fisik, termasuk low-end. Ukur:
- metrik yang sesuai tugas masing-masing model: WER/CER/PER untuk recognition dan precision/recall per jenis mismatch; jangan gabungkan menjadi satu skor lintas tugas;
- kemampuan mendeteksi kata salah, terlewat, berlebih, dan skipped passages sesuai kemampuan kandidat;
- false positive pada bacaan benar, false negative pada kesalahan yang sengaja diberi label, serta jumlah hasil `UNCERTAIN`;
- kalibrasi confidence dan perilaku pada ambang keputusan;
- waktu load/cold start, latency per segmen, dan waktu total sesi;
- RAM puncak, ukuran model terpasang, CPU, baterai, suhu/thermal throttling, crash, dan storage;
- strata dewasa secara terpisah; suara anak hanya jika ada dataset yang sesuai, persetujuan dan privacy basis yang sah, serta review khusus;
- phone/studio, near/far microphone, hening/noise, tempo, jeda, napas, dialek, kemampuan pembaca, dan variasi yang memang berada dalam scope;
- batas riwayat/qira'at yang didukung. Jangan menganggap model mendukung riwayat lain hanya karena model berbeda menyebut dukungan tersebut.

**Threshold produksi belum ditetapkan dalam Product Vision.** Product Owner bersama reviewer Al-Qur'an yang kompeten dan engineering harus menyetujui threshold setelah hasil uji tersedia. Jangan memilih angka threshold hanya dari benchmark publik.

### 6.5 Perangkat dan mode dukungan

- V1.0 memprioritaskan riwayat yang benar-benar didukung dan divalidasi oleh model. Baseline awal yang direkomendasikan adalah Hafs.
- Riwayat lain, termasuk Warsh, tidak boleh dianggap didukung untuk seluruh fitur hanya karena salah satu model mengklaim dukungan.
- Perangkat yang tidak memenuhi performa minimum harus tetap dapat memakai reader dan jalur `SELF_CONFIRMED`.
- Jika AI crash atau hasil tidak pasti, aplikasi tidak boleh menyebut bacaan salah secara otomatis.

### 6.6 Lisensi dan tata kelola AI

Sebelum memasukkan model ke aplikasi berbayar, buat Software/Model Bill of Materials yang mencakup repository, commit/tag, weights, tokenizer, reference corpus, dataset, runtime, dependency, license file, atribusi, dan batas penggunaan. Lisensi code/weights tidak otomatis memberi hak atas data pelatihan atau teks referensi.

Model produksi hanya boleh diaktifkan setelah validasi kualitas korpus dengan reviewer yang kompeten. Reviewer mengevaluasi model dan dataset produk, bukan setiap sesi bacaan pengguna.

## 7. Quran Reader, konten, dan audio

### 7.1 Teks Arab dan edisi mushaf

Tanzil Uthmani merupakan kandidat awal yang layak dievaluasi. Ketentuan Tanzil memperbolehkan penggunaan teks di aplikasi dengan syarat sumber ditampilkan, tautan ke Tanzil tersedia, copyright notice disertakan, dan teks tidak diubah. [R13]

Rekomendasi kontrol teknis:

- simpan versi sumber dan tanggal download;
- simpan file asli dan checksum;
- validasi jumlah surah/ayat, urutan, karakter diakritik, tanda waqaf, dan encoding;
- jangan melakukan normalisasi yang mengubah teks kanonik;
- pisahkan layer teks, font, transliterasi, dan terjemahan;
- setiap edisi/riwayat harus memiliki identitas dan proses validasi tersendiri.

**Penilaian:** layak secara teknis, dengan gerbang akurasi teks dan lisensi.

### 7.2 Terjemahan dan font

Dapat diimplementasikan melalui registry konten dan paket aset per bahasa. Namun setiap terjemahan memiliki pemegang hak sendiri. Font juga harus diperiksa lisensi embedding/distribusinya, bukan hanya apakah dapat diunduh gratis.

Status untuk masing-masing aset minimal:

- `DISCOVERED` — ditemukan, belum diverifikasi;
- `LICENSE_REVIEW` — sedang diperiksa;
- `CLEARED` — hak aplikasi komersial dan distribusi jelas;
- `CLEARED_OFFLINE` — termasuk hak download/cache offline;
- `RESTRICTED` — hanya wilayah/tujuan tertentu;
- `REJECTED` — tidak boleh digunakan.

### 7.3 Audio murottal

Pemutar audio, background playback, pengulangan ayat, kecepatan 0,5x–2x, playlist, download per surah/seluruh koleksi, dan import audio pribadi dapat dikembangkan dengan komponen audio native/Flutter yang sesuai. Tantangan terbesar bukan player, melainkan hak distribusi dan offline untuk penggunaan komersial.

Ketentuan AlQuran.cloud yang diperiksa menyebut audio dan terjemahan tetap memiliki hak cipta reciter/penerjemah; streaming, embedding, dan download dinyatakan untuk penggunaan personal/edukasi, sedangkan produk komersial dapat diminta menghapus recitation oleh reciter. Karena itu, endpoint yang tersedia secara gratis bukan bukti hak komersial. [R14]

**Gerbang rilis audio:** setiap qari/rekaman memiliki izin tertulis atau lisensi yang mencakup komersial, wilayah, streaming, caching/download offline, pengulangan, format, atribusi, jangka waktu, dan prosedur takedown.

### 7.4 Penyimpanan dan offline

Audio besar harus diunduh berdasarkan pilihan pengguna, dengan batas kapasitas lokal, penghapusan otomatis, Wi-Fi-only option, dan status unduhan. Konten inti reader tetap dapat dibaca offline. Audio milik pengguna hanya diputar secara lokal dan tidak masuk katalog publik/redistribusi.

## 8. Billing, Premium, dan Gift Premium

### 8.1 Google Play Billing dan katalog harga

Baseline memakai Google Play Billing langsung. Harga awal Product Vision v1.1 untuk Indonesia adalah Monthly Rp59.000 dan Yearly Rp499.000. Referensi harga untuk ekspansi global adalah USD 3,99 per bulan dan USD 34,99 per tahun. Harga final per negara harus dibuat sebagai regional price di Play Console dan dibaca dari `ProductDetails`/offer; angka tersebut tidak boleh di-hardcode ke client.

Harga Yearly Rp499.000 memberikan diskon efektif sekitar 29,5% terhadap 12 pembayaran Monthly Rp59.000. Ini keputusan positioning awal yang harus diukur kembali terhadap conversion, churn, renewal, fees, tax, and net proceeds.

Dokumentasi Google Play menyediakan mekanisme harga lokal per negara dan memungkinkan pengembang menyesuaikan harga lokal secara manual. [R27]

### 8.2 Kompatibilitas Billing Library

Dokumentasi yang diperiksa pada 15 Desember 2026 menunjukkan Play Billing Library 9.2.1 tersedia sejak 8 Desember 2026. Changelog Flutter `in_app_purchase_android` 0.5.5 yang menjadi baseline audit mengintegrasikan PBL 9.1.0; compatibility spike harus menguji kebutuhan fitur, minSdk, acknowledgement, RTDN, offer, dan restore. Jika plugin belum cukup, gunakan adapter Kotlin dengan typed bridge.

### 8.3 Verifikasi purchase dan entitlement

Alur yang direkomendasikan:

1. Aplikasi memulai purchase dengan product/offer yang dibaca dari Google Play.
2. Client meneruskan purchase token ke backend terautentikasi.
3. Backend memvalidasi token melalui Google Play Developer API dan memastikan status pembelian sah.
4. Backend mencegah token duplikat, memeriksa akun, product/offer, expiry, dan acknowledgement.
5. Backend menerbitkan atau menyesuaikan entitlement secara idempotent.
6. Backend melakukan acknowledge/consume sesuai ketentuan Play.
7. RTDN memicu pemeriksaan ulang status terbaru melalui Developer API.
8. Client menerima status entitlement hasil backend.

Purchase `PENDING` tidak boleh memberikan Premium. Backend dan Play adalah sumber kebenaran entitlement.

### 8.4 Subscription lifecycle, cancellation, refund, dan offline cache

Backend harus memetakan minimal: trial/active, grace period, canceled-but-active, account hold, expired, paused bila digunakan, refunded/revoked, pending, dan unknown.

- Pembatalan auto-renew menghentikan perpanjangan berikutnya; umumnya akses tetap tersedia sampai akhir periode yang dibayar.
- Pembatalan bukan refund. Kebijakan Play dapat berbeda pada negara tertentu atau kondisi khusus; jangan menyatakan tidak ada refund dalam seluruh keadaan.
- Baseline bisnis tidak menawarkan refund sukarela hanya karena perubahan pikiran. Refund/revoke yang dilakukan Play, chargeback, transaksi ganda, kegagalan pemenuhan, dan kewajiban hukum harus ditangani.
- Refund/revoke harus memperbarui entitlement dan ledger secara idempotent. Uji status gift sebelum/ sesudah redemption dan saat grant aktif.
- Aplikasi harus menyediakan jalur pengelolaan/pembatalan subscription yang mudah ditemukan.
- Cache entitlement offline maksimal 24 jam sesuai Product Vision v1.1. Setelah 24 jam tanpa verifikasi ulang, blocker fail-open.

Google Play menyatakan pembatalan normal bukan refund dan akses umumnya berlangsung sampai akhir periode berbayar; pengecualian hukum per negara perlu dihormati. [R28]

### 8.5 Gift Premium dan kode redemption

Model Gift memerlukan dua ledger terpisah:

1. `gift_purchase` — bukti purchase yang diverifikasi dari Google Play.
2. `gift_grant` — hak masa Premium yang diterbitkan aplikasi setelah kode berhasil ditebus.

Rekomendasi teknis dan batasan:

- Gift Premium dimodelkan sebagai one-time prepaid gift grant; klasifikasi produk layanan digital dan eligibility Google Play wajib ditinjau sebelum checkout produksi.
- SKU one-time product ditetapkan per durasi/denominasi. Jangan menganggap bundle multi-product mendukung subscription atau layanan secara otomatis.
- Kode acak berentropi tinggi; simpan hash kode, batasi percobaan, dan gunakan redemption transaction atomik.
- Satu kode hanya dapat ditebus satu kali; kode yang tidak ditebus hangus setelah 30 hari.
- Grant dicatat di ledger FIFO. Auto-renewal yang dibayar setelah gift masuk antrean masih memerlukan aturan final; jangan diasumsikan.
- Tidak ada refund sukarela hanya karena perubahan pikiran. Refund/revoke resmi, chargeback, gagal memenuhi transaksi, dan hukum tetap ditangani.
- Pembelian untuk profil anak dilakukan wali; profil anak tidak memiliki alur purchase mandiri.

**Gerbang validasi:** Product Owner, billing engineer, dan legal/policy reviewer harus memverifikasi klasifikasi digital service entitlement, SKU, pajak, batas kuantitas, refund, dan negara target. Kode buatan aplikasi bukan kode promo resmi Google Play kecuali diterbitkan melalui mekanisme Google Play.
## 9. Fitur sosial, moderasi, dan anti-abuse

### 9.1 Kelayakan teknis

Koneksi, QR/tautan undangan, tugas, persetujuan/penolakan, deadline, reminder, status tugas, dan beberapa tugas aktif dapat dibangun menggunakan Supabase Postgres, RLS, Edge Functions, dan notification service. Social state transitions harus server-authoritative.

### 9.2 UGC dan klasifikasi risiko Indonesia

Tugas yang dibuat pengguna dan ditampilkan kepada pengguna lain harus diperlakukan secara konservatif sebagai UGC. Bentuk koneksi teman dan tugas antar pengguna juga memerlukan penilaian apakah memenuhi definisi layanan jejaring/media sosial menurut Permenkomdigi No. 9 Tahun 2026. Aturan tersebut menetapkan layanan jejaring/media sosial berprofil risiko tinggi secara default kecuali ada penilaian/penetapan berbeda; untuk layanan dalam kategori tersebut, akun anak di bawah 16 tahun harus dinonaktifkan. Quran App Blocker tidak boleh mengasumsikan klasifikasi akhirnya sendiri; legal review dan self-assessment adalah gate rilis. [R29][R30]

### 9.3 Feature gating per kelompok usia

- Anak 3–12: social graph, user search, invites, QR connection, cross-account tasks, and user-generated content are disabled in the initial design.
- Anak 13–15: fitur jejaring/tugas sosial tetap disabled dalam rancangan awal; hanya fitur low-risk yang boleh dipertimbangkan setelah consent dan classification.
- Usia 16–17: fitur sosial hanya setelah persetujuan wali, risk/legal review, moderation, and store policy approval.
- 18+: akses sosial mengikuti Terms, rate limit, moderation, report/block, dan kontrol anti-abuse.
- Age/feature gate harus diterapkan di backend authorization dan RLS/Edge Functions, tidak cukup dengan menyembunyikan tombol di UI.

### 9.4 Moderasi dan kontrol platform

Persyaratan minimum sebelum rilis sosial:

- Terms/user policy acceptance sebelum pengguna membuat atau mengirim tugas;
- definisi perilaku terlarang dan mekanisme moderation queue;
- report content/task and user;
- block user for 1:1 interactions where required;
- abuse/rate-limit, audit, evidence retention yang proporsional, dan escalation process;
- moderation/admin console minimal serta owner/on-call.

Jika moderasi minimum belum berjalan, atau klasifikasi usia belum diselesaikan, social feature tidak dirilis di wilayah/kelompok usia terkait.

### 9.5 Anti-abuse

Rate limit 10 outgoing tasks/day menjadi konfigurasi awal yang dapat diubah server-side. Tambahkan throttling invitation, duplicate task detection, abuse reports, account restriction, and audit. Hindari profiling sensitif atas konten bacaan dan jangan menjadikan data ibadah/audio sebagai sinyal marketing.
## 10. Backend, identitas, sinkronisasi, dan keamanan

### 10.1 Supabase dan Google Sign-In

Supabase mendukung integrasi Flutter, PostgreSQL, Auth, dan RLS. Dokumentasi Supabase menyediakan alur Google Sign-In untuk aplikasi native Flutter Android/iOS melalui Google ID token dan `google_sign_in`; deep link diperlukan pada alur redirect tertentu. [R21][R22]

**Rekomendasi:**

- Supabase Auth untuk identity/session;
- PostgreSQL sebagai sumber kebenaran data server;
- RLS untuk seluruh tabel yang dapat diakses client;
- Edge Functions untuk logic server-side seperti gift redemption, task state transition, reward grant validation, dan billing events;
- secrets/service role hanya pada server-side environment;
- logging dan audit untuk operasi sensitif.

RLS harus dibuat berdasarkan ownership dan relasi data, bukan berdasarkan filter UI. `service_role` tidak boleh disimpan di aplikasi mobile.

### 10.2 Sinkronisasi offline-first dan Quran Reward ledger

Product Vision v1.1 tetap menjadi otoritas aturan produk: satu saldo bersama maksimum 7.200 detik, grant maksimum 1.800 detik per aktivitas, reward tidak kedaluwarsa, Premium offline cache maksimum 24 jam, dan satu perangkat aktif offline per akun.

Untuk Android, **Kotlin-owned native state store** menjadi satu-satunya writer lokal untuk blocker/reward state, offline lease, provisional reward projection, append-only journal, dan transactional outbox. **Room 3.0 masih kandidat implementasi**, pending compatibility spike. Flutter tidak boleh mempunyai wallet/timer/lease table kedua; Flutter hanya mengirim command dan membaca projection melalui Pigeon. Store Flutter terpisah hanya untuk domain reader.

**Sumber kebenaran dan status:**
- PostgreSQL server ledger adalah satu-satunya otoritas saldo `CONFIRMED`. Client balance, balance_after, revision, dan timestamp lokal tidak pernah menjadi dasar mutasi server.
- Saldo lokal hasil perhitungan event pending hanya projection untuk perangkat yang memegang lease. Event `PENDING_SYNC` belum menjadi saldo server dan harus ditampilkan sebagai pending.
- Premium entitlement dan Quran Reward adalah ledger/state machine terpisah. Lease Reward tidak memperpanjang Premium dan kedaluwarsa lease tidak menghapus reward yang sudah confirmed.

**Batas lease dan liability yang disetujui Product Owner pada 15 Desember 2026:**
1. Lease ditandatangani server, terikat ke account, instalasi/device, device public-key ID, wallet revision/balance saat diterbitkan, nonce, policy/model allowlist, dan settlement deadline.
2. Lease berlaku maksimum 86.400 detik dan berakhir lebih awal jika Premium offline entitlement berakhir. Tidak ada perpanjangan oleh client.
3. Setiap lease membatasi gross grant offline maksimum 7.200 detik. Batas spend ditetapkan saat issue sebesar saldo confirmed awal + 7.200 detik (maksimum 14.400 detik). Dengan demikian pengguna dapat memakai saldo awal lalu memakai reward offline yang baru diperoleh; jika semua provisional grant kemudian ditolak, potensi spend di atas saldo confirmed awal tetap maksimum 7.200 detik. Tiap grant tetap maksimum 1.800 detik; wallet tetap maksimum 7.200 detik.
4. Quota tersebut adalah batas otoritas provisional per lease, bukan saldo baru, bukan reward expiry, dan bukan perubahan aturan earning online. Reservation adalah persistent account-level wallet-write guard (misalnya active_lease_id), **bukan** debit awal dari saldo pengguna. Guard disimpan/dihapus dalam transaksi DB singkat; jangan menahan row lock PostgreSQL selama 24 jam lease.
5. Hanya boleh ada satu lease aktif atau belum diselesaikan per akun. Selama lease active/unresolved, mutasi wallet online/perangkat lain ditolak agar snapshot awal tidak berubah. Lease issuance dibatasi satu jendela rolling 24 jam; early close/settlement tidak mereset jendela/quota.
6. Lease yang berakhir memiliki settlement grace 72 jam. Grace hanya untuk mengirim dan menyelesaikan jurnal lama; tidak memberi hak grant/spend baru. Angka quota dan grace adalah rekomendasi teknis yang harus disetujui Product Owner sebelum coding.

**Event, integritas, dan transaksi:**
- Local append, projection update, dan outbox insert dilakukan dalam satu transaksi DB Kotlin. Jurnal append-only; tidak ada last-write-wins.
- Event memuat event_id, idempotency_key, lease_id, device_id, sequence kontigu, GRANT/SPEND, durasi integer, activity/session ID, policy/model version, boot marker, elapsedRealtime, previous hash, canonical event hash dan device signature.
- Sama key + payload sama menghasilkan hasil lama tanpa mutasi ulang; key sama dengan payload berbeda, sequence bentrok, signature salah, atau hash chain rusak menjadi conflict/security incident.
- Server derives account ID dari Auth subject, memverifikasi lease/device/signature, lalu mengunci wallet-control row lebih dahulu lalu lease row dengan urutan yang selalu sama, memeriksa active_lease_id, dan mengandalkan persistent guard untuk menolak wallet writes lain. Row lock hanya hidup selama transaksi DB singkat. Dalam satu PostgreSQL transaction server memeriksa uniqueness, urutan, budget, eligibility, dan saldo replay; menyisipkan ledger event; memperbarui projection/revision; dan memajukan sequence cursor.
- Server tidak menerima client-calculated balance dan tidak melakukan pola client read → calculate → write. Unique constraints + row lock menjadi backstop idempotency dan concurrency.
- Spend hanya diterima bila saldo hasil replay pada sequence itu mencukupi. Jika spend lokal bergantung pada grant provisional yang kemudian ditolak, catat `UNBACKED_SPEND`; jangan membuat saldo negatif atau diam-diam mengambil reward confirmed di masa mendatang. Buat risk/support review.
- Ledger server immutable. Koreksi saldo memakai adjustment/reversal baru yang merujuk event asal, dengan actor, reason, timestamp dan audit record; jangan UPDATE/DELETE sejarah.

**Grant eligibility dan trust boundary:**
- `SELF_CONFIRMED` adalah user-attestation untuk jalur manual/senyap yang diaktifkan secara eksplisit; tidak boleh disebut AI_VERIFIED.
- `UNCERTAIN`, `RETRY`, technical error, unfinished session, unsupported policy/model/qira'at tidak memberi grant.
- Belum ada model AI yang approved untuk produksi. Grant berbasis AI tetap disabled sampai Gate AI menyetujui model, version, kalibrasi, scope qira'at, dan device benchmark yang tepat.
- Android Keystore, device signature, Play Integrity, monotonic clock dan hash chain adalah sinyal binding/integritas/risiko, bukan bukti tilawah terjadi atau log lokal jujur.
- Reward sync hanya mengirim metadata minimal; raw audio dan transcript tidak disertakan.

**Reboot, lost device, dan settlement:**
- Ukur interval foreground dengan SystemClock.elapsedRealtime() dalam boot yang sama; jangan gunakan wall clock sebagai security timer.
- Jika boot marker berubah/hilang atau continuity waktu tidak pasti, hentikan offline grant/spend, fail-open, dan pertahankan event pra-reboot untuk sync dalam grace.
- Report lost/compromised menandai lease REVOKED_PENDING dan menahan event yang belum diselesaikan untuk review; server tidak dapat mengklaim revocation langsung menghentikan device offline. Reservation dan blokir second lease berlangsung sampai lease expiry + grace.
- Jika jurnal lengkap tidak tiba pada settlement deadline, tandai ORPHANED_CLOSED; pertahankan confirmed balance, lepaskan lock, dan tolak upload berikutnya dari lease itu. Event lokal yang hilang bersama perangkat tidak dapat dipulihkan atau dikreditkan.

**Rincian normatif:** [ADR-0007](../decisions/ADR-0007-offline-reward-security-settlement.md), [threat model](../security/00-reward-offline-threat-model.md), [transaction contract](../security/01-offline-reward-transaction-contract.md), dan [security test plan](../security/02-reward-settlement-test-plan.md). Design proposal masih menunggu sign-off Product Owner; implementation/production tetap NO-GO sampai test gate lulus.

| Domain/data | Pemilik store lokal | Aturan sinkronisasi awal |
|---|---|---|
| Bookmark dan progres reader | Flutter-owned reader store (bila dipakai) | Merge berdasarkan ID/event unik; perubahan dicatat dan disinkronkan per domain. |
| Reader preference dan last reading position | Flutter-owned reader store (bila dipakai) | Simpan revision/time dan hindari overwrite oleh sesi lama; konflik bermakna dapat ditampilkan. |
| Offline Quran content/audio | File/cache reader; metadata dikelola reader store | Cache lokal terverifikasi; konten berlisensi dapat ditarik bila lisensi berakhir. |
| Blocker status, target foreground session, native timer | Kotlin-owned native state store | Ditulis hanya oleh Kotlin owner; Flutter membaca projection/status melalui Pigeon. |
| Offline lease, provisional reward state, pending reward events/outbox | Kotlin-owned native state store | Append-only local journal dan idempotent outbox; tidak boleh last-write-wins. |
| Accepted reward balance/ledger | Supabase/PostgreSQL | Server-authoritative; transaksi atomik, idempotency, dan rekonsiliasi. |
| Purchase/Premium/Gift | Google Play state + server entitlement ledger | Server-authoritative; tidak boleh digabung dengan last-write-wins client. |
| Social tasks | Supabase state machine | Server-authoritative; client hanya mengirim command yang valid. |

Jangan memakai satu strategi konflik global untuk semua domain. Local DB, outbox, retry, idempotency, dan conflict rules harus dirancang dan diuji per domain. [R23]
### 10.6 Age assurance, child account, dan parental controls

Product Vision v1.1 menetapkan desain Mode Keluarga mulai usia 3 tahun, tetapi bukan akses penuh ke semua fitur. Implementasi memerlukan:

- age band (`3-5`, `6-9`, `10-12`, `13-15`, `16-17`, `18+`) dan regional rule set;
- guardian link, recorded consent with timestamp/version/purpose, revocation handling, and audit;
- parent-controlled child profile with least-privilege access;
- server-side feature entitlements for Reader, audio, AI, blocker/reward, social, and purchase flows;
- no social graph or user-generated tasks for child profiles in the initial design;
- purchases initiated by the guardian/account owner, not the child profile;
- privacy minimization: store the age band and consent evidence required for compliance, not raw identity documents unless a separately approved verification method requires it;
- guardian controls, account recovery, and a process to dispute/correct age.

The method of age assurance and guardian verification is a legal/privacy/product decision still to be specified. It must be proportionate and cannot rely on an arbitrary date-of-birth field as the only control. Google Play Families Policy and Indonesian child protection rules must be reviewed for the actual listing, SDKs, and feature design. [R17][R18][R20]

A single application listing that includes adult social features and child-targeted family features may trigger broader Families-policy obligations. Before release, decide whether one listing with strict feature gating is acceptable or a separately distributed Family edition/package is needed. This is a release gate, not an assumption.

### 10.3 Retensi dan privasi data

Retensi 12 bulan pada Product Vision v1.1 adalah target dan **bukan retensi blanket**. Cakupan per kategori, trigger, dasar hukum, dan pengecualian belum diputuskan. Sebelum SRS, buat data inventory dan retention matrix yang membedakan:

- operational logs;
- akun/profil;
- progres Quran/bookmark;
- tugas sosial;
- transaction/gift/audit records;
- diagnostic/crash logs;
- content cache;
- audio/transkrip.

Rekomendasi awal yang belum menjadi keputusan final: operational logs dapat menggunakan target 12 bulan; profil/progres/bookmark dipertahankan selama akun aktif sampai dihapus; catatan transaksi mengikuti hukum dan kebutuhan anti-fraud/security. Jangan menghapus progres atau catatan transaksi otomatis pada hari ke-365 tanpa retention matrix yang disetujui. Audio bacaan mentah dan transkrip tidak disimpan server-side pada alur normal. Penghapusan akun harus dipisahkan dari pembatalan subscription Google Play dan harus menjelaskan data yang sah dipertahankan karena kewajiban finansial/anti-fraud.

### 10.4 Pengamanan teknis wajib

- RLS dan least privilege untuk semua tabel;
- validasi server-side untuk transisi tugas, reward, gift, dan entitlement;
- token purchase tidak dicatat dalam plain text log;
- kode gift disimpan dalam bentuk hash, bukan plaintext;
- rate limit dan abuse detection;
- enkripsi komunikasi HTTPS/TLS;
- secret rotation dan pemisahan dev/staging/production;
- audit untuk perubahan role, entitlement, gift, dan moderation;
- backup dan uji pemulihan;
- in-app account deletion flow **dan** web account deletion resource yang berfungsi, mudah ditemukan, dan tidak mengharuskan pengguna memasang ulang aplikasi;
- deletion orchestration untuk Supabase, storage, analytics/notification processor, vendor, dan backup sesuai retention/deletion policy; pengecualian retensi wajib didokumentasikan;
- pembatalan Google Play subscription dijelaskan sebagai tindakan terpisah dari penghapusan akun;
- minimisasi data yang dikumpulkan dari AccessibilityService dan UsageStats.

### 10.5 Penghapusan akun: in-app + web resource

Penghapusan akun adalah persyaratan produk dan gerbang kepatuhan Google Play. Implementasi harus menyediakan:

1. Jalur penghapusan yang mudah ditemukan pada pengaturan akun di aplikasi.
2. Web resource publik yang memuat instruksi dan mekanisme untuk meminta penghapusan tanpa meminta pengguna mengunduh ulang aplikasi. Tautan ini harus dicantumkan pada field URL penghapusan akun di Play Console.
3. Proses server-side yang menonaktifkan sesi/token, menghapus atau menganonimkan data akun dan data terkait dari sistem utama, serta meneruskan permintaan penghapusan ke processor/vendor relevan.
4. Catatan audit minimum atas permintaan dan hasil penghapusan tanpa mempertahankan data pribadi berlebihan.
5. Retensi pengecualian yang sah (misalnya keamanan, fraud, pajak, atau kewajiban finansial) harus dibatasi, punya dasar dan durasi, dan diungkapkan kepada pengguna.
6. Penjelasan bahwa menghapus akun Quran App Blocker tidak otomatis membatalkan subscription Google Play; pengguna harus menggunakan alur pengelolaan subscription Play secara terpisah.

Persyaratan ini tidak berarti semua data harus hilang dari backup secara instan; backup harus mengikuti jadwal expiry/purge yang ditentukan retention matrix dan dijelaskan secara transparan. [R24][R25]

## 11. Kompatibilitas perangkat dan kualitas operasional

### 11.1 Device matrix

PoC dan QA harus mencakup variasi berikut, bukan hanya emulator:

| Dimensi | Cakupan uji |
|---|---|
| Android version | Minimum API yang diusulkan, versi Android modern, dan target API yang berlaku saat submission. |
| OEM | Beberapa keluarga OEM utama dengan kebijakan battery manager dan background service yang berbeda. |
| RAM | Low-end, mid-range, dan high-end. |
| CPU/ABI | Perangkat ARM64 serta runtime AI yang benar-benar didukung. |
| Display | Resolusi/rasio layar berbeda, font scaling, dan ukuran layar kecil. |
| Network | Online stabil, lambat, putus-sambung, offline, dan reconnect. |
| Power | Battery saver, adaptive battery, low battery, dan device idle. |
| Audio | Mikrofon berbeda, wired/Bluetooth headset, speaker, ruangan hening dan bising. |
| State | Fresh install, upgrade, reboot, force stop, permission revoke, storage penuh, dan perubahan waktu sistem. |
| Wallet/offline | Lease aktif/kedaluwarsa, pending events, device handover, reboot recovery, serta percobaan replay/double-spend. |
| Family/child | Feature gating, guardian consent, profile switching, dan pembelian yang hanya dapat diprakarsai wali. |

API 24 tetap menjadi minimum sementara sampai seluruh dependency, AI runtime, Blocker Engine, dan device test mengonfirmasi kompatibilitas.

### 11.2 Kualitas yang wajib diukur

- blocker state transition reliability, recovery, fail-open, and Emergency Access;
- AI accuracy/latency/RAM/battery/thermal and confidence handling;
- reward timer accuracy under foreground, multi-window, background, suspend, reboot, and clock changes;
- local ledger durability, outbox retries, idempotency, lease expiration, device handover, and double-spend protection;
- sync error rate and conflict resolution;
- crash-free sessions, cold start, reader startup, audio playback, and offline availability;
- billing purchase verification, restore, pending, cancel, refund/revoke, grace, and account hold;
- child mode age gating, guardian-consent audit, feature gating, and data minimization.

### 11.3 Indonesia-first launch dan global readiness

**Peluncuran pertama: Indonesia.** Country enablement untuk Indonesia memerlukan:

- Google Play Billing, harga IDR, pajak, subscription offer, Gift SKU, dan pengelolaan pembatalan;
- UI Bahasa Indonesia, teks Arab/RTL, konten dan audio berlisensi untuk Indonesia;
- review hukum/privasi termasuk UU PDP dan PP/Permenkomdigi terkait pelindungan anak;
- age assurance, consent/guardian controls, target audience declaration, and Google Play Families policy decision;
- UGC/social classification, report/block, moderation and support workflow;
- account deletion in-app + web, retention matrix, data safety disclosure;
- customer support, dispute handling, incident response, security, backup/restore, and release operations.

**Ekspansi global dilakukan bertahap.** Arsitektur perlu menyiapkan localization, country config, currency, timezone, per-country content rights, privacy/age rules, support, and store availability from the beginning. Country rollout requires a checklist and explicit PO approval per market. Harga global USD 3.99/month and USD 34.99/year is a planning reference only; actual local prices are configured via Google Play. [R27]

A country is not enabled until all mandatory legal, platform, billing, content, child safety, operations, and support gates are met.
## 12. Risiko dan mitigasi

| ID | Risiko | Probabilitas awal | Dampak | Mitigasi / respons | Owner utama |
|---|---|---:|---:|---|---|
| T-01 | AccessibilityService tidak lolos policy review atau dianggap tidak sesuai intended use | Tinggi | Kritis | Review kebijakan sebelum implementasi; prototipe sempit; rencana alternatif; jangan menyamarkan app sebagai accessibility tool. | Product + Android lead |
| T-02 | Deteksi target tidak konsisten karena package visibility atau perubahan package | Tinggi | Tinggi | Katalog terbatas, `<queries>` minimal, package verification dan regression test. | Android lead |
| T-03 | Background UI intervention tidak selalu dapat dibuka | Tinggi | Tinggi | Uji mekanisme tampilan yang patuh; jangan mengasumsikan BAL dapat dilewati; sediakan UX fail-open. | Android lead |
| T-04 | OEM mematikan service / battery restrictions | Tinggi | Tinggi | Device matrix, status DEGRADED, instruksi transparan, fail-open. | Android QA |
| T-05 | AI punya false positive/false negative pada pengguna nyata | Sedang–tinggi | Tinggi | Evaluation corpus independen, expert validation, confidence thresholds, RETRY/UNCERTAIN. | AI lead + reviewer |
| T-06 | AI runtime terlalu berat untuk low-end | Sedang–tinggi | Tinggi | Profiling perangkat fisik, model fallback, manual mode. | AI lead |
| T-07 | Lisensi audio/terjemahan tidak mencakup commercial/offline distribution | Tinggi | Tinggi | Rights register, per-asset written permission, takedown process. | Content/legal |
| T-08 | Billing wrapper Flutter tidak mengikuti Billing Library terbaru | Sedang | Sedang | Compatibility spike; `BillingGateway`; native Kotlin adapter bila dibutuhkan. | Android/backend lead |
| T-09 | Billing event terlambat/duplikat atau purchase token disalahgunakan | Sedang | Tinggi | Backend verification, RTDN re-query, idempotency, audit. | Backend lead |
| T-10 | Gift code dibagikan/diterka/ditebus ganda | Sedang | Tinggi | Entropy tinggi, hash, atomic redemption, rate limit, audit. | Backend lead |
| T-11 | Model Gift melanggar batas produk/ketentuan billing di negara tertentu | Sedang | Tinggi | SKU pilot, policy/legal review, region gating. | Product + legal |
| T-12 | Social abuse/spam atau UGC non-compliance | Sedang | Tinggi | Terms, moderation, block/report sesuai kategori, rate limit, reporting. | Product + backend |
| T-13 | Sync overwrite data atau menggandakan reward/task | Sedang | Tinggi | Domain-specific conflict strategy, outbox, idempotency, server-authoritative ledger. | Backend/mobile |
| T-14 | Data ibadah/audio bocor ke backend atau log | Rendah–sedang | Kritis | Data minimization, local AI, privacy review, log redaction, security test. | Security/privacy |
| T-15 | Account deletion tidak menghapus data di seluruh sistem/vendor atau web resource tidak memenuhi Play | Sedang | Tinggi | In-app + web path, deletion orchestration, processor requests, auditable completion, exception retention. | Backend + privacy/legal |
| T-16 | Retensi 12 bulan diterapkan keliru sebagai blanket atau menghapus transaksi/progres yang harus dipertahankan | Sedang | Tinggi | Data inventory, category retention matrix, legal basis, separate purge schedule. | Privacy/legal + backend |
| T-17 | Region diaktifkan sebelum age, content, billing, privacy, dan support siap | Sedang | Tinggi | Region readiness gate and market-by-market enablement. | Product + legal + ops |
| T-18 | Reward offline menyebabkan ketidaksesuaian saldo, replay, atau target terbuka tanpa grant sah | Sedang | Tinggi | Signed device-bound lease 24 jam, local pending ledger, idempotency, anti-replay, one active offline device, server reconciliation, fail-open after expiry. | Product + mobile/backend |
| T-19 | Dua perangkat memakai saldo reward offline yang sama dan menyebabkan double-spend | Sedang | Tinggi | MVP membatasi satu perangkat offline aktif per akun; lease dan device binding; sync sebelum pindah perangkat; test device handover/reboot. | Backend + mobile |
| T-20 | Mode Anak/fitur sosial salah diklasifikasikan atau tidak memenuhi consent/age gating | Sedang | Kritis | Self-assessment dan legal review Indonesia, child feature matrix, guardian consent, server-side gates, Google Play Families review; tahan fitur/negara jika belum lulus. | Product + legal/privacy |
| T-21 | Anak melakukan pembelian atau profil anak mengakses fitur sosial melalui API/UI bypass | Sedang | Tinggi | Purchase owner adalah wali; backend feature authorization berdasarkan age band, consent, region, and risk classification; penetration test. | Backend + security |
| T-22 | Harga/offer/auto-renewal tidak ditampilkan transparan atau harga hardcoded tidak sesuai Play | Sedang | Tinggi | Read catalog from Play; regional pricing; clear trial conversion/renewal/cancel terms; billing QA per country. | Product + billing |

## 13. Rencana proof of concept dan quality gates

### Gate 0 — Android blocker and policy feasibility

**Tujuan:** membuktikan kelayakan foreground detection pada Android melalui jalur yang sempit dan transparan, lalu menilai secara terpisah apakah intervensi/blocking memiliki jalur teknis, UX, dan kebijakan yang dapat diterima.

**Tahap A — detection-only PoC (implementasi awal):**
- Kotlin-only standalone prototype di `poc/android-blocker/`; bukan bagian dari Flutter product scaffold.
- Satu test package eksplisit (`com.android.chrome`) yang dideklarasikan di manifest dan AccessibilityService `packageNames`; bukan katalog produksi.
- Hanya event `TYPE_WINDOW_STATE_CHANGED`; kode hanya membaca `eventType` dan `packageName`.
- `canRetrieveWindowContent=false`; tidak mengambil text, node hierarchy, screenshot, notification, audio, keyboard, atau data konten.
- Disclosure dan affirmative consent ditampilkan di app; pengguna sendiri menekan tombol untuk membuka Android Accessibility Settings dan mengaktifkan layanan.
- Hanya counter dan monotonic timestamp lokal; tidak ada backend, telemetry, overlay, background Activity launch, gesture, click, atau app blocking.
- Unit test menguji exact package/event filter. Physical-device, OEM, lifecycle, dan policy review belum dianggap lulus sampai hasil aktual dicatat.

**Tahap B — intervention feasibility (belum diimplementasikan):**
- Baru dirancang setelah Tahap A membuktikan deteksi konsisten.
- Pilihan UI, misalnya service-owned accessibility overlay atau alur reminder, harus dibandingkan dengan pembatasan background activity launch, user-dismissible controls, Home/Back/Settings, Emergency Access, dan fail-open.
- Tidak boleh menganggap keberhasilan event detection otomatis mengizinkan overlay atau pemblokiran.
- Jika jalur intervensi tidak dapat dibuktikan secara teknis/kebijakan, gunakan reminder/commitment fallback.

**Output Gate 0:** CI/unit-test report, debug APK, manual physical-device matrix, evidence disclosure/consent, service revoke/disable behavior, policy assessment, daftar batasan, dan keputusan Product Owner `GO / CONDITIONAL GO / NO-GO`.

**Gate:** jika policy pathway tidak dapat dipertanggungjawabkan, deteksi tidak stabil, atau intervensi mengganggu kontrol dasar Android, jangan lanjutkan AccessibilityService blocker ke produksi. Tidak boleh menyiasati gate dengan `QUERY_ALL_PACKAGES`, klaim `isAccessibilityTool=true`, stealth, gestures, atau mekanisme tersembunyi.

### Gate 1 — AI feasibility

**Tujuan:** mengevaluasi kandidat utama yang telah disetujui Product Owner dan pembandingnya, tanpa mengandalkan benchmark vendor semata atau membandingkan metrik dari tugas/korpus berbeda.

**Pool dan peran PoC:**
- Tilawa v3 Lite: kandidat utama PoC untuk recitation tracking/mismatch hafalan dasar.
- Golden Quran Tasmee Engine: comparator Android-native, termasuk uji integrasi C11/JNI, ABI, maintenance, dan kewajiban lisensi.
- Abdou quran-asr-small: ASR/transcription baseline saja; bukan tajweed grader atau reward verifier.

Tilawa v2 Lite dari Product Vision v1.0 tidak lagi menjadi kandidat aktif setelah keputusan Product Owner pada Product Vision v1.1.

**Aktivitas:** tetapkan benchmark blind speaker-disjoint dengan label yang ditinjau reviewer Quran yang kompeten; lakukan split dan contamination check; ukur quality, false-positive/false-negative, uncertainty/calibration, performa perangkat Android, dan lisensi per komponen. Pisahkan hasil dewasa dan anak; jangan memakai suara anak tanpa data, persetujuan, dan review khusus.

**Output:** laporan screening dan benchmark per kandidat/per tugas, per-device performance, error analysis, batas dukungan yang eksplisit, SBOM/license register, dan rekomendasi apakah kandidat dilanjutkan atau dihentikan.

**Gate:** tidak ada model produksi yang dipilih dari hasil benchmark publik saja. Hasil AI tetap advisory dan tidak otomatis membuktikan aktivitas/reward.

### Gate 2 — Quran content foundation

**Tujuan:** memastikan teks dan metadata akurat serta konten memiliki hak distribusi yang sesuai.

**Aktivitas:** import Tanzil candidate, checksum, ayah/surah validation, content registry, font/translation/audio rights review.

**Output:** Quran content package tervalidasi, attribution display, daftar aset `CLEARED`, `CLEARED_OFFLINE`, dan aset yang dilarang digunakan.

### Gate 3 — Identity, billing, and entitlement

**Tujuan:** membuktikan akun, trial, pembayaran, server validation, restore, dan cache entitlement.

**Aktivitas:** Google Sign-In + Supabase Auth, BillingGateway, purchase verification, RTDN, idempotency, ID monthly/yearly prices, trial transparency, cancel, refund/revoke, restore, and offline entitlement validation 24 hours.

**Output:** billing lifecycle test report dan backend entitlement contract.

### Gate 4 — Reward and blocker integration

**Tujuan:** memastikan satu aktivitas yang sah dapat memberi reward dengan benar dan timer hanya berkurang ketika target app sedang digunakan.

**Aktivitas:** implementasikan model bounded lease/ledger sesuai ADR-0007 yang telah disetujui PO: grant offline maksimum 120 menit per lease dan spend budget sebesar saldo confirmed saat lease issue + grant quota (maksimum 240 menit), lease maksimum 24 jam dan tidak melewati Premium expiry, satu lease aktif/unresolved per akun, wallet write lock, settlement grace 72 jam, ordered append-only event journal/outbox, canonical signature/hash chain, idempotency, row-lock concurrency, unbacked-spend handling, lost-device/orphan recovery, reboot fail-open, foreground timer, multi-window single decrement, Emergency Access dan server reconciliation. Uji seluruh kasus pada security test plan; quota/grace disetujui PO; final wording/interaksi pending/rejected/review tetap harus disepakati sebelum UI release. Data audio/transcript tidak boleh masuk reward outbox.

**Output:** reward ledger specification dan security test plan (disiapkan dalam dokumen Gate 4), implementasi backend/mobile, laporan property/RLS/replay/concurrency/lost-device test, physical-device report, serta sign-off PO. Dokumen desain saja tidak menutup Gate 4.

### Gate 5 — Social and Gift

**Tujuan:** membuktikan tugas sosial, moderation, anti-spam, payment gift, dan redemption. Fitur sosial tetap merupakan bagian MVP; Gate 5 adalah urutan validasi, bukan keputusan meniadakan fitur sosial.

**Aktivitas:** social state machine, 10-task/day configurable limit, Terms/user-policy acceptance, report task/user, block user, moderation queue, Gift SKU experiment, purchase verification, one-time redemption, 30-day expiration, FIFO grant queue, and auto-renew queue rule decision.

**Output:** moderation plan, Gift purchase model, ledger and redemption test report.

### Gate 6 — Reader, audio, localization, release readiness

**Tujuan:** memvalidasi reader, audio, offline use, UI accessibility, privacy, account deletion, retention, dan kelayakan aktivasi region.

**Aktivitas:** reader UI, bookmark/progress sync, audio background, licensed content integration, language QA, in-app + web account deletion, deletion vendor/backup plan, retention matrix, privacy/data safety declarations, Mode Keluarga 3+ design, guardian consent/age assurance, child profile security, target audience/Families policy review, social risk classification, store listing/policy review, and Indonesia launch readiness. Later countries require separate region gates.

**Output:** release readiness checklist, daftar negara/region yang telah lulus, daftar pengecualian/penundaan (bila ada), dan persetujuan eksplisit Product Owner atas cakupan aktual peluncuran.

## 14. Keputusan teknis yang direkomendasikan

| Area | Arah rekomendasi | Status |
|---|---|---|
| UI/application shell | Flutter | Baseline Product Vision |
| Android-specific services | Kotlin modules terpisah | Baseline Product Vision |
| Flutter/native contract | Typed bridge (Pigeon atau platform channel terkontrol) | Rekomendasi |
| Android min SDK | API 24 sementara | Perlu finalisasi pada dependency/device test |
| Android target API | API 36+ untuk Google Play submission saat dokumen dibuat | Ketentuan distribusi; cek ulang sebelum release |
| App catalog | MVP Game, Media Sosial, Hiburan; curated package catalog; package baru perlu manifest + release; no QUERY_ALL_PACKAGES | Baseline Product Vision v1.1 |
| Blocker detection | AccessibilityService candidate only after policy review; UsageStats for support/diagnostics | PoC kritis |
| AI candidate pool | Tilawa v3 Lite (primary PoC), Golden Quran Tasmee Engine (Android-native comparator), Abdou quran-asr-small (ASR/transcription baseline only) | Product Owner decision recorded in Product Vision v1.1; no production model selected |
| AI runtime | Runtime/ABI ditentukan melalui compatibility and device benchmark per candidate; model anak memerlukan evaluasi dan consent terpisah | Perlu benchmark |
| Reader text | Tanzil Uthmani candidate with exact attribution and immutable text | Rekomendasi |
| Native blocker/reward store | Kotlin-owned single-writer store; Room 3.0 candidate after compatibility spike; Flutter accesses projection/commands via Pigeon | Architecture recommendation; engine not yet selected |
| Flutter reader store | Separate Flutter/Dart-owned store only for reader cache/bookmark/progress/preferences; Drift/SQLite may be evaluated; no reward/blocker records | Recommendation; scope/library to be confirmed |
| Sync | Outbox + idempotent API + domain-specific conflict rules | Rekomendasi |
| Backend | Supabase Auth, PostgreSQL, RLS, Edge Functions | Baseline + rekomendasi implementasi |
| Billing | Google Play Billing direct, BillingGateway abstraction | Baseline + compatibility spike |
| Harga Indonesia | Monthly Rp59.000; Yearly Rp499.000 | Baseline awal; read from Play catalog |
| Harga global | USD 3.99/month; USD 34.99/year planning reference; local prices per country | Planning reference, not hardcoded |
| Billing lifecycle | Server verification, RTDN re-query, cancellation, refund/revoke handling, 24h offline entitlement | Baseline + mandatory tests |
| Gift | One-time prepaid grant, server ledger + hashed code; FIFO; SKU/eligibility/renewal rules still open | Rekomendasi; Play/legal/product gate |
| Reward wallet | Shared wallet, 120-minute cap, 30-minute max grant/session, no expiry | Baseline Product Vision v1.1 |
| Offline reward | Local append-only ledger, `PENDING_SYNC`, server-signed/device-bound lease max 24h, one offline device/account, idempotency/replay protection | Baseline + PoC/QA gate |
| Social | Server-side state machine, Terms, report/task/user, block 1:1, moderation | Baseline + UGC/risk gate |
| Child profiles | Age band, guardian link/consent, server feature gates, guardian purchase ownership | Baseline design + legal/privacy gate |
| Child social | Disabled under 16 in initial design; 16–17 conditional on risk classification and guardian consent | Compliance gate |
| Audio | Licensed sources only; user-owned imports local-only | Baseline |
| Account deletion | In-app + public web resource; vendor/processor deletion; lawful retention exceptions | Mandatory policy/compliance gate |
| Launch | Indonesia first; global expansion by country readiness | Baseline Product Vision v1.1 |
| Retention | 12-month target not blanket; retention matrix per category | Baseline |

## 15. Hal yang belum dapat diputuskan melalui kajian ini

Hal berikut masih memerlukan keputusan Product Owner atau bukti tambahan. Parameter harga awal, batas saldo, expiry reward, offline grant, dan urutan negara sudah diputuskan pada Product Vision v1.1; item di bawah berfokus pada validasi serta detail implementasi:

1. Apakah AccessibilityService dapat diterima untuk use case blocker ini oleh Google Play berdasarkan implementasi final.
2. Metode enforcement yang stabil dan tidak mengganggu kontrol dasar Android.
3. Daftar package target MVP per negara/perangkat dan proses pembaruan katalog.
4. Ambang numerik AI untuk `PASSED`, `RETRY`, dan `UNCERTAIN`, model produksi, qira'at, serta hasil corpus independen.
5. Dataset dan persetujuan penggunaan AI untuk suara anak; apakah AI voice review masuk rilis awal Mode Keluarga.
6. Metode age assurance, guardian verification, consent evidence, parental controls, dan process for age dispute/correction.
7. Klasifikasi risiko akhir Mode Keluarga dan Social MVP menurut self-assessment/legal review Indonesia; perlu atau tidaknya separate app/listing.
8. Target Audience declaration dan Google Play Families obligations untuk kombinasi adult/family experience.
9. SKU Gift, klasifikasi one-time service entitlement, multi-product checkout eligibility, auto-renew priority, dan refund/revoke behavior per gift state.
10. Koreksi wallet setelah server menolak event offline, operational alert, dan fraud thresholds.
11. Hasil compatibility spike dan pemilihan final native state store (Room 3.0 atau alternatif yang memenuhi minSdk/toolchain) serta reader store Flutter yang terpisah; ownership per domain tidak boleh berubah tanpa ADR/update baseline.
12. Retention matrix per kategori termasuk bukti consent anak, audit, backup, vendor, dan legal holds.
13. Negara ekspansi global pertama setelah Indonesia; harga, konten, privacy, age, support, and localization readiness per country.
14. Perangkat Android minimum setelah pengujian blocker + AI + reader + audio + billing; kompatibilitas OEM.
15. Platform setelah Android, termasuk kelayakan iOS dan model billing/login yang sesuai.
16. SLO/incident ownership untuk Social moderation, billing support, child safety incident, and security response.
## 16. Rekomendasi urutan kerja berikutnya

Urutan kerja setelah dokumen ini:

1. **Selesaikan validasi detection-only Gate 0.** Jalankan CI, unit tests, dan manual physical-device matrix. PoC saat ini tidak melakukan intervensi atau blocking.
2. Jalankan Gate 1 AI secara paralel dengan persiapan test corpus, karena AI tidak perlu menunggu UI lengkap.
3. Mulai Gate 2 content registry dan rights review sedini mungkin agar risiko lisensi tidak muncul di akhir.
4. Setelah model arsitektur backend disepakati, susun PRD/SRS untuk domain Billing, Social, Reward, dan Sync.
5. Rancang intervensi sebagai sub-gate terpisah hanya setelah deteksi lulus; jangan menambahkan overlay/background Activity tanpa design, policy, dan fail-open review.
6. Kunci keputusan perangkat minimum, daftar aplikasi target, model AI, dan lisensi sebelum release scope dibekukan.

## 17. Matriks keterlacakan Product Vision ↔ Technical Feasibility

Matriks ini menjadi kontrol konsistensi bagi penyusunan PRD/SRS. **Selaras** berarti keputusan diturunkan tanpa perubahan; **Diperjelas** berarti detail implementasi ditambahkan; **Gate/terbuka** berarti belum boleh dianggap siap rilis.

| Product Vision v1.1 | Persyaratan/keputusan utama | Lokasi dokumen 01 | Status |
|---|---|---|---|
| §1, §5 | Premium entitlement terpisah dari Quran Reward | §4, §8 | Selaras |
| §4 | Mode Keluarga 3+; feature gating per age band; guardian controls | §4, §10.6, Gate 6 | Baseline desain; legal/privacy gate |
| §6.1, §6.5 | Blocker MVP hanya Game, Media Sosial, Hiburan | §5.2, §14 | Selaras; scope terkunci |
| §6.1 | No QUERY_ALL_PACKAGES; targeted visibility | §5.2 | Selaras; package baru butuh manifest/release |
| §6.2–§6.4, §16 | AccessibilityService candidate PoC; fail-open; Emergency Access | §5.3–§5.7, Gate 0 | Detection-only PoC implemented; device/policy gates pending |
| §7 | AI on-device/offline; model kandidat belum produksi; SELF_CONFIRMED dibedakan | §6 | Selaras; Gate 1 |
| §8 | Shared reward wallet; cap 120m; max grant 30m; no expiry | §10.2, Gate 4 | Baseline; implementation tests |
| §8 | Offline grant/use, pending ledger, 24h lease, single offline device/account | §10.2, Gate 4, §12 | Baseline + PoC/QA gate |
| §9 | Content rights per text/translation/font/audio/model | §7, Gate 2 | Licensing gate |
| §10 | Social connection/tasks and 10 outgoing tasks/day | §9 | Baseline + moderation gate |
| §10.5 | Social age gating and legal risk classification | §9, §10.6, Gate 5/6 | Gerbang kepatuhan; under-16 disabled in initial design |
| §11 | 3-day trial, IDR 59k Monthly, IDR 499k Yearly; global reference prices; Play Billing direct | §8 | Baseline + pricing/Billing QA |
| §11.4 | Premium offline entitlement max 24h then fail-open | §8.4, §10.2 | Baseline |
| §11.6, §12.3 | No discretionary refund for change of mind; Google Play/legal exceptions | §8.4–§8.5 | Baseline policy + lifecycle tests |
| §12 | Gift 30-day unused expiry, FIFO grant, one-time product | §8.5 | Selaras; SKU/eligibility/auto-renew details open |
| §13 | Supabase, Google Sign-In, sync from start, server source of truth | §4, §10 | Selaras |
| §14.1–14.3 | Local audio/ASR, data minimization, retention matrix, account deletion | §6, §10.3–§10.5 | Compliance and security gate |
| §14.4 | Indonesia child age groups, guardian consent, feature-specific low-risk design | §10.6, §11.3, Gate 6 | Gerbang hukum/privacy/platform |
| §15 | Indonesia first; global expansion by country readiness | §11.3, Gate 6 | Baseline; country-by-country readiness |
| §16–§18 | No anti-bypass guarantee, system safety, AI/content limits | §4.3, §5, §6, §12 | Selaras |
| §20–§21 | Open decisions and quality gates | §13, §15–§16 | Selaras; status diperbarui |

Rekomendasi teknis tidak otomatis mengubah Product Vision. Jika PRD/SRS membutuhkan perubahan atas baseline atau gerbang terbuka, keputusan dicatat melalui persetujuan Product Owner dan revisi dokumen induk bila ruang lingkup produk berubah.
## 18. Pernyataan akhir

Quran App Blocker **dapat dilanjutkan sebagai proyek pengembangan**, dengan syarat pengembangan dilakukan berdasarkan bukti, bukan asumsi bahwa semua API, model, atau sumber konten akan bekerja sesuai harapan.

Keberhasilan teknis paling menentukan adalah membangun pengalaman app blocker yang jujur, aman, dapat dipulihkan, dan sesuai kebijakan. Reader, sinkronisasi, billing, Gift, dan sosial secara umum memiliki jalur implementasi yang jelas, tetapi tetap memerlukan pengamanan, validasi lisensi, dan pengujian integrasi.

**Keputusan rekomendasi:** `CONDITIONAL GO` untuk prototipe Gate 0 dan Gate 1. Belum ada persetujuan `GO` untuk implementasi blocker produksi sampai gate Android dan policy review terpenuhi.

---

## Lampiran A — Referensi teknis

Sumber resmi dan sumber pengembang diperiksa ulang untuk revisi ini pada **15 Desember 2026**. Riset ini merupakan kajian multi-disiplin berbasis dokumentasi dan bukti yang tersedia, bukan pernyataan bahwa delapan ahli eksternal telah dihubungi atau memberi persetujuan. Ketentuan, versi library, lisensi, dan ketersediaan model harus diperiksa ulang saat implementasi.

| ID | Sumber | Dipakai untuk |
|---|---|---|
| R01 | [Google Play — Target API level requirements](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en) | Persyaratan target API 36 untuk aplikasi baru/update sejak 31 Agustus 2026. |
| R02 | [Google Play — QUERY_ALL_PACKAGES policy](https://support.google.com/googleplay/android-developer/answer/10158779?hl=en) | Pembatasan permission visibilitas seluruh aplikasi dan kewajiban deklarasi. |
| R03 | [Android Developers — Package visibility filtering](https://developer.android.com/training/package-visibility/declaring) | Alternatif package visibility yang lebih sempit. |
| R04 | [Android Developers — Create an accessibility service](https://developer.android.com/guide/topics/ui/accessibility/service) | Intended use dan lifecycle AccessibilityService. |
| R05 | [Google Play — Use of AccessibilityService API](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en) | Disclosure, affirmative consent, declarations, dan batas automasi. |
| R06 | [Google Play — AccessibilityService policy (Bahasa Indonesia)](https://support.google.com/googleplay/android-developer/answer/10964491?hl=id) | Penjelasan kebijakan dalam Bahasa Indonesia. |
| R07 | [Android Developers — UsageStatsManager](https://developer.android.com/reference/android/app/usage/UsageStatsManager) | Fungsi statistik penggunaan dan kebutuhan Usage Access. |
| R08 | [Flutter — Architectural overview](https://docs.flutter.dev/resources/architectural-overview) | Integrasi Flutter dengan native Android. |
| R09 | [Flutter — Architecture recommendations](https://docs.flutter.dev/app-architecture/recommendations) | Pemisahan UI/data, repository pattern, dan struktur aplikasi. |
| R10 | [Android Developers — Background activity launch restrictions](https://developer.android.com/guide/components/activities/secure-bal) | Pembatasan meluncurkan Activity dari background. |
| R11 | [Tilawa — Tilawa v2 technical overview](https://tilawa.dev/blog/tilawa-v2) | Historical reference for the superseded Product Vision v1.0 PoC candidate; not an active implementation instruction under Product Vision v1.1. |
| R12 | [Hugging Face — quran-asr-small model card](https://huggingface.co/Abdou/quran-asr-small) | Comparator ASR yang ditetapkan Product Vision v1.0; detail revalidasi teknisnya dilengkapi pada R44. |
| R13 | [Tanzil — Text License](https://tanzil.net/docs/Text_License) | Ketentuan penggunaan teks, atribusi, tautan sumber, dan larangan perubahan teks. |
| R14 | [AlQuran.cloud — Terms & Conditions](https://alquran.cloud/terms-and-conditions) | Ketentuan teks/terjemahan/recitation dan hak reciter untuk penggunaan komersial. |
| R15 | [Google Play Billing Library — Release notes](https://developer.android.com/google/play/billing/release-notes) | Rilis Billing Library 9.2.1 pada 8 Desember 2026. |
| R16 | [Flutter packages — in_app_purchase_android changelog](https://github.com/flutter/packages/blob/main/packages/in_app_purchase/in_app_purchase_android/CHANGELOG.md) | Versi 0.5.5 mengintegrasikan Play Billing Library 9.1.0 dan menyebut minimum SDK 23; Flutter sendiri memiliki minimum Android SDK 24 pada dokumentasi yang diperiksa. |
| R17 | [Google Play Billing — One-time purchase lifecycle](https://developer.android.com/google/play/billing/lifecycle/one-time) | Verifikasi purchase token, status `PURCHASED`, RTDN dan pemrosesan backend. |
| R18 | [Google Play Billing — Fight fraud and abuse](https://developer.android.com/google/play/billing/security) | Server-side verification, pending purchase, acknowledge/consume dan proteksi fraud. |
| R19 | [Google Play Billing — Subscription lifecycle](https://developer.android.com/google/play/billing/lifecycle/subscriptions) | RTDN, status subscription, grace period dan account hold. |
| R20 | [Google Play — User Generated Content policy](https://support.google.com/googleplay/android-developer/answer/9876937?hl=en) | Moderasi UGC, report/block, serta 1:1 user interaction. |
| R21 | [Supabase — Use Supabase with Flutter](https://supabase.com/docs/guides/getting-started/quickstarts/flutter) | Koneksi Flutter, Postgres, RLS dan akses data. |
| R22 | [Supabase — Sign in with Google](https://supabase.com/docs/guides/auth/social-sign-in/auth-google) | Google Sign-In native Flutter dan pertukaran ID token. |
| R23 | [Flutter — Offline-first support](https://docs.flutter.dev/app-architecture/design-patterns/offline-first) | Local database, sync queue dan conflict resolution. |
| R24 | [Google Play — User Data / Account Deletion](https://support.google.com/googleplay/android-developer/answer/10144311) | Persyaratan penghapusan akun dari aplikasi dan web resource. |
| R25 | [Google Play — Understanding app account deletion requirements](https://support.google.com/googleplay/android-developer/answer/13327111) | Cakupan data, penghapusan processor/vendor, lawful retention, dan web resource. |
| R26 | [Android Developers — Multi-product for one-time products](https://developer.android.com/google/play/billing/multi-product-for-one-time-product) | Batas one-time product bundle; subscription tidak dapat digabung dalam bundle dan digital content tidak dapat dicampur dengan service. |
| R27 | [Google Play Console — Set up app prices](https://support.google.com/googleplay/android-developer/answer/6334373) | Harga lokal per negara; dapat memakai local price generation atau override manual. |
| R28 | [Google Play Console — Subscriptions](https://support.google.com/googleplay/android-developer/answer/9900533/) dan [Manage orders/refunds](https://support.google.com/googleplay/android-developer/answer/2741495) | Transparansi trial, auto-renewal, cancellation, access until billing-period end, refund/revoke exceptions. |
| R29 | [JDIH Komdigi — Permenkomdigi No. 9 Tahun 2026](https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026) | Child age bands, guardian consent, account age limits, and social-network high-risk criteria. |
| R30 | [JDIH Komdigi — Kepmen Komdigi No. 140 Tahun 2026](https://jdih.komdigi.go.id/produk_hukum/view/id/1008/t/keputusan-menteri-komunikasi-dan-digital-nomor-140-tahun-2026) | Current designation of social networking/media services as high risk; informs need for product-specific self-assessment. |
| R31 | [JDIH Komdigi — UU No. 27 Tahun 2022](https://jdih.komdigi.go.id/produk_hukum/view/id/832/t/undangundang-nomor-27-tahun-2022) | Article 25: child personal data processing and parent/guardian consent. |
| R32 | [Google Play — Target audience and app content](https://support.google.com/googleplay/android-developer/answer/9867159) | Accurate age-target declaration and Families Policy if children are in target audience. |


| R33 | [Google Play — Permissions and APIs that Access Sensitive Information](https://support.google.com/googleplay/android-developer/answer/16558241?hl=en) | Konfirmasi aturan deklarasi, disclosure, affirmative consent, dan pembatasan Accessibility API. |
| R34 | [Android Developers — AccessibilityWindowInfo](https://developer.android.com/reference/android/view/accessibility/AccessibilityWindowInfo) dan [WindowManager.LayoutParams](https://developer.android.com/reference/android/view/WindowManager.LayoutParams) | Membedakan TYPE_ACCESSIBILITY_OVERLAY dari SYSTEM_ALERT_WINDOW / TYPE_APPLICATION_OVERLAY. |
| R35 | [Flutter — Pigeon](https://docs.flutter.dev/interop/pigeon) dan [Platform Channels](https://docs.flutter.dev/platform-integration/platform-channels) | Kontrak Flutter–Kotlin bertipe melalui platform channels standar. |
| R36 | [Android Developers — Room 3 migration](https://developer.android.com/training/data-storage/room/migration-2-to-3) dan [Room asynchronous queries](https://developer.android.com/training/data-storage/room/async-queries) | Room 3.0 Kotlin-first, KSP, Coroutines, Flow, dan panduan migrasi database. |
| R37 | [Android Developers — WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager) | Pekerjaan sinkronisasi persisten yang dapat ditunda; bukan timer blocker real-time. |
| R38 | [Android Developers — SystemClock](https://developer.android.com/reference/android/os/SystemClock) | elapsedRealtime sebagai clock monotonic untuk interval dalam satu boot session. |
| R39 | [Supabase — Breaking change: new public tables not automatically exposed](https://supabase.com/changelog/45329-breaking-change-tables-not-exposed-to-data-and-graphql-api-automatically) | Perubahan default Data API, explicit GRANT, dan pemisahan GRANT dari RLS. |
| R40 | [Supabase — Database Functions](https://supabase.com/docs/guides/database/functions) dan [Row Level Security](https://supabase.com/docs/guides/database/postgres/row-level-security) | RPC untuk transaksi di PostgreSQL, RLS, dan model akses data. |
| R41 | [Tilawa — Model Card](https://github.com/yazinsai/tilawa/blob/main/docs/model-card.md), [Repository](https://github.com/yazinsai/tilawa), dan [NOTICE](https://github.com/yazinsai/tilawa/blob/main/NOTICE.md) | Tilawa v3 model architecture, benchmark self-reported, model limitations, dataset provenance, and split licenses. |
| R42 | [Tilawa — v3 model release](https://github.com/yazinsai/tilawa/releases/tag/models-v3) | Manifest, hashes, immutable model assets, and release timestamp for v3 weights. |
| R43 | [Golden Quran — Tasmee Engine](https://github.com/Golden-Quran/tasmee-engine), [LICENSE](https://github.com/Golden-Quran/tasmee-engine/blob/main/LICENSE), [MODEL_LICENSE](https://github.com/Golden-Quran/tasmee-engine/blob/main/MODEL_LICENSE.md), and [NOTICE](https://github.com/Golden-Quran/tasmee-engine/blob/main/NOTICE) | Android-native engine, self-reported results, code Unlicense, model CC BY-SA 4.0, and upstream training-data notices. |
| R44 | [Hugging Face — Abdou/quran-asr-small](https://huggingface.co/Abdou/quran-asr-small) | ASR model details, 33M parameters, ONNX size, reported WER/CER, phone subset results, and model card license. |
| R45 | [JDIH Komdigi — Permenkomdigi No. 9 Tahun 2026](https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026) and [official Indonesian text](https://jdih.komdigi.go.id/produk_hukum/unduh/id/1007/t/peraturan+menteri+komunikasi+dan+digital+nomor+9+tahun+2026) | Age bands, child age verification, self-assessment, account limits, parental consent, social-network criteria, and child-risk dimensions. |
| R46 | [JDIH Komdigi — Kepmen Komdigi No. 140 Tahun 2026](https://jdih.komdigi.go.id/produk_hukum/view/id/1008/t/keputusan-menteri-komunikasi-dan-digital-nomor-140-tahun-2026) and [official decree](https://jdih.komdigi.go.id/produk_hukum/unduh/id/1008/t/keputusan+menteri+komunikasi+dan+digital+nomor+140+tahun+2026) | Official list of social/network services designated high-risk under the implementing regulation. |
| R47 | [Google Play — User Generated Content policy](https://support.google.com/googleplay/android-developer/answer/9876937?hl=en) | UGC moderation, terms, reporting, blocking, and safeguards against harmful monetization. |
| R48 | [Google Play — Target API level requirements](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en) and [Billing integration](https://developer.android.com/google/play/billing/integrate) | API 36 submission requirement and current Billing Library / server-verification implementation guidance. |

### Catatan interpretasi

- Status API/policy di atas adalah hasil pembacaan dokumen resmi saat tanggal penyusunan; keputusan akhir tetap bergantung pada implementasi aktual dan review Google Play.
- Benchmark model AI dan kecepatan inferensi yang dipublikasikan merupakan laporan pengembang/model card; tidak menggantikan pengujian independen pada perangkat sasaran.
- Hak komersial harus diverifikasi untuk setiap aset dan setiap jenis distribusi. Lisensi teks tidak otomatis mencakup font, terjemahan, rekaman audio, atau metadata pihak lain.
- Status plugin Flutter Billing dapat berubah cepat. Lakukan spike versi dan regression test tepat sebelum implementasi.
- Integrasi Supabase tidak otomatis menyediakan aturan offline-first domain-specific; local database, outbox, idempotency, dan conflict strategy harus dirancang dalam proyek.
- Kelompok usia 3+ adalah target desain Mode Keluarga, bukan persetujuan otomatis untuk semua fitur. Klasifikasi risiko dan age assurance harus diperiksa dengan legal counsel dan Google Play sebelum listing/rollout.
- Social/task feature belum dinyatakan otomatis sebagai layanan jejaring sosial; klasifikasi ditentukan dari perilaku produk aktual dan penilaian hukum yang berlaku.

---


## 19. Hasil revalidasi riset dan pembaruan keputusan teknis — 15 Desember 2026

### 19.1 Ruang lingkup dan bobot bukti

Revalidasi dilakukan terhadap sumber primer Android Developers, Google Play policy/help, Flutter documentation, Supabase documentation/changelog, JDIH Komdigi, serta repository/model card/lisensi pengembang AI tilawah. Sumber dikumpulkan dan diuji silang menggunakan Exa dan Firecrawl. Pembacaan dokumen peraturan Indonesia dilakukan terhadap naskah bahasa Indonesia dari JDIH, termasuk Permenkomdigi No. 9 Tahun 2026 dan Kepmen Komdigi No. 140 Tahun 2026.

Telaah menggunakan delapan lensa disiplin: Android platform engineering; Google Play policy/privacy; Flutter–Kotlin architecture; native lifecycle and persistence; PostgreSQL wallet/ledger integrity; Supabase security; Quran ASR/model evaluation and licensing; serta child-safety/legal risk Indonesia. Ini adalah telaah multi-disiplin berbasis sumber, bukan klaim bahwa ahli manusia eksternal telah dihubungi atau memberikan persetujuan.

### 19.2 Pembaruan arsitektur Flutter–Kotlin

1. Flutter tetap mengelola UI, navigation, reader, account, reward presentation, billing presentation, dan UX family/social.
2. Kotlin menjadi pemilik state native yang harus tetap hidup saat Flutter engine/UI tidak aktif: blocker service coordination, permission state, foreground target state, reward timer, local reward journal, and boot recovery.
3. Gunakan Pigeon dengan platform channels standar untuk kontrak Flutter–Kotlin bertipe. Hindari stringly-typed method calls yang menyebar dan jangan menggunakan Pigeon FFI/JNI preview untuk kebutuhan blocker dasar.
4. Service native tidak boleh bergantung pada lifecycle widget, isolate Dart, atau callback UI untuk menghitung durasi dan menyimpan event. Persist event/session sebelum mengirim update ke Flutter.
5. **Pisahkan kepemilikan per domain dan larang dual-writer.** Kotlin-owned native state store adalah satu-satunya writer lokal untuk blocker status, target foreground/session state, native reward timer, offline lease, provisional reward state, append-only reward journal, dan reward outbox. Room 3.0 Kotlin-first adalah kandidat untuk store ini (KSP, Coroutines, Flow), tetapi belum dipilih sampai compatibility spike, migration/recovery test, dan minSdk check lulus. Flutter tidak boleh memiliki atau menulis wallet/timer/lease/journal/outbox kedua; Flutter membaca projection dan mengirim command melalui Pigeon. Flutter/Dart reader store boleh terpisah untuk cache teks/konten, bookmark, posisi baca, progres reader, dan preferensi UI; Drift/SQLite hanya boleh dipertimbangkan untuk domain reader tersebut, bukan native reward/blocker records.
6. WorkManager digunakan untuk outbox sync, retry, dan reconciliation yang dapat ditunda. WorkManager bukan scheduler presisi detik untuk menghentikan atau membuka aplikasi.
7. Timer yang berjalan pada satu boot menggunakan SystemClock.elapsedRealtime. Simpan identitas boot session. Nilai elapsedRealtime tidak dapat dibandingkan melewati reboot; bila validitas waktu/lease offline tidak dapat dipastikan setelah reboot, state menjadi UNCERTAIN/DEGRADED dan blocker fail-open.

### 19.3 AccessibilityService dan blocker — koreksi penting

**Kesimpulan tetap: PoC bersyarat, belum GO produksi.**

- Kebijakan Google Play tidak menyatakan bahwa setiap penggunaan AccessibilityService oleh app non-disabilitas otomatis dilarang. Namun aplikasi yang bukan accessibility tool harus menjelaskan alasan dan data yang diakses melalui prominent in-app disclosure, memperoleh affirmative consent, melengkapi declaration dan bukti/demo yang diminta Play Console, serta menunggu review. Kebijakan membatasi autonomous initiation/planning/execution; aturan deterministik yang sempit dan ditetapkan manusia dapat dibedakan, tetapi ini bukan jaminan persetujuan listing.
- Quran App Blocker tidak boleh memakai isAccessibilityTool=true atau memasarkan diri sebagai alat bantu disabilitas. Panduan Android sendiri menekankan bahwa AccessibilityService adalah alat khusus; pemakaian final harus diuji terhadap intended purpose Android dan kebijakan distribusi.
- Service hanya meminta event yang diperlukan dan memfilter package target yang dipilih pengguna melalui packageNames bila memungkinkan. Jangan meminta kemampuan membaca hierarchy/text layar jika deteksi package foreground sudah mencukupi; jangan menyimpan screen text atau konten aplikasi lain.
- Gunakan TYPE_ACCESSIBILITY_OVERLAY hanya sebagai kandidat UI yang dimiliki AccessibilityService dan diuji pada perangkat. Bedakan dari SYSTEM_ALERT_WINDOW/TYPE_APPLICATION_OVERLAY. Jangan otomatis meminta special access SYSTEM_ALERT_WINDOW sebagai jalur pintas.
- Jangan memanggil gesture, klik, atau mengubah setting sistem untuk mengalahkan kontrol pengguna. Tidak boleh menghalangi Home/Back, Settings, revoke permission, emergency access, atau uninstall.
- UsageStatsManager dipertahankan untuk diagnostik/statistik penggunaan dan reconciliation, bukan diklaim sebagai pengganti enforcement real-time.
- Package visibility tetap allowlist/katalog terkurasi. Hindari QUERY_ALL_PACKAGES. Jangan menganggap query intent MAIN/LAUNCHER sebagai jalan pintas yang pasti sesuai kebijakan untuk inventaris hampir seluruh launcher app; lakukan policy review terhadap setiap deklarasi <queries> yang luas.
- Status BLOCKING/OFF/DEGRADED/UNSUPPORTED dan fail-open tetap wajib. Uji foreground switch, recent apps, deep links, notifications, split screen, PiP, OEM lifecycle, permission revocation, crash, force-stop, reboot, dan overlay safety.

### 19.4 Quran Reward offline — rancangan keamanan lengkap (parameter disetujui Product Owner)

Keputusan produk tetap: saldo bersama maksimum 7.200 detik, grant maksimum 1.800 detik per aktivitas, reward tidak kedaluwarsa, lease/entitlement offline maksimum 24 jam, dan satu perangkat aktif offline per akun. Lease expiry bukan reward expiry.

**Model authority:** PostgreSQL server ledger adalah satu-satunya otoritas saldo confirmed. Kotlin adalah single local writer. Flutter hanya command/read projection melalui Pigeon. Pending local entries bukan saldo server. Premium entitlement terpisah dari Reward wallet.

**Batas liability proposal:** per lease maksimum 7.200 detik gross offline grant dan spend budget sebesar saldo confirmed awal + 7.200 detik (maksimum 14.400 detik); wallet cap tetap 7.200 detik dan setiap grant maksimum 1.800 detik. Lease <= 24 jam dan tidak boleh melewati Premium offline expiry; satu lease active/unresolved per account; tidak ada mutasi wallet dari device lain selama unresolved; satu lease issuance window per rolling 24 jam walaupun lease ditutup lebih awal; settlement grace 72 jam setelah expiry. Reservation adalah persistent active_lease_id pada wallet-control row, bukan row lock PostgreSQL yang ditahan selama 24 jam dan bukan debit saldo di muka. Setiap transaksi mutasi singkat (online/offline/admin) mengunci wallet-control row, memeriksa active_lease_id, lalu mengunci lease row dengan urutan konsisten; flag dihapus saat settlement/orphan closure. Quota grant, formula spend, dan settlement grace 72 jam telah disetujui Product Owner pada 15 Desember 2026.

**Transaksi:** append-only journal + outbox; event ID/idempotency key unik; sequence kontigu dan hash chain; canonical payload signature; server-side auth/device/lease validation; PostgreSQL transaction mengunci wallet-control row lalu lease row dalam transaksi singkat, memeriksa persistent active_lease_id, replay event berurutan, cek budget/eligibility/cap, tulis ledger immutable dan projection/revision sekaligus. Same key+payload returns original result; same key with changed payload is conflict. Jangan memakai client read-calculate-write atau last-write-wins.

**Grant dan spend:** activity status terpisah dari ledger status. SELF_CONFIRMED dicatat sebagai user attestation, bukan AI verification. UNCERTAIN/RETRY/ERROR/unsupported/unfinalized activity tidak memberi grant. AI grant production disabled sampai model/policy gate disetujui. Spend hanya diterima jika replay balance mencukupi. Spend yang tidak lagi ditopang grant provisional ditolak sebagai UNBACKED_SPEND dan ditinjau; saldo tidak boleh negatif dan confirmed reward tidak boleh diam-diam dikurangi.

**Recovery dan trust:** wall clock tidak dipercaya untuk lease/timer; gunakan elapsedRealtime within boot. Reboot/uncertain continuity menghentikan offline grant/spend dan fail-open sambil mempertahankan jurnal lama. Lost/compromised device menahan settlement, tidak memberi second lease sampai expiry + 72 jam; event yang belum settled di-hold untuk review. Tidak ada klaim signature/attestation/Play Integrity membuktikan tilawah terjadi. Audio dan transcript tidak ikut sync.

**Backend security:** simpan wallet/ledger/lease/event/device/risk tables dalam private schema. Client tidak mendapat direct INSERT/UPDATE/DELETE. Authenticated server path derives account from verified Auth subject; internal atomic DB write function tidak dapat dipanggil anon/authenticated. RLS dan GRANT diverifikasi terpisah; prefer SECURITY INVOKER; jika SECURITY DEFINER diperlukan gunakan empty search_path, schema-qualified objects, restricted EXECUTE, explicit owner checks. service_role/secret tidak pernah ada di app.

**Dokumen rinci:** [ADR-0007](../decisions/ADR-0007-offline-reward-security-settlement.md), [threat model](../security/00-reward-offline-threat-model.md), [transaction contract](../security/01-offline-reward-transaction-contract.md), [security test plan](../security/02-reward-settlement-test-plan.md).

**Gerbang:** parameter kebijakan quota/grace telah disetujui Product Owner; final wording/interaksi pending/rejected/review tetap perlu disepakati. Offline spending masih NO-GO production sampai migrations, server functions, RLS/grants, property/concurrency/replay tests, lost-device/reboot/late-sync tests dan physical-device verification lulus.

### 19.5 Supabase dan data security

- Fungsi PostgreSQL/RPC dipilih untuk operasi wallet yang memerlukan transaksi atomik; Edge Functions untuk orkestrasi eksternal, billing/RTDN integration, dan pekerjaan yang tidak perlu berada di transaksi SQL.
- RLS dan GRANT adalah lapisan berbeda. RLS membatasi baris setelah role memiliki hak mengakses tabel; GRANT menentukan apakah tabel/operasi terlihat melalui Data API.
- Setelah perubahan Supabase pada 2026, tabel public baru tidak otomatis diekspos ke Data API secara default pada proyek yang mengikuti rollout. Migration harus menetapkan GRANT eksplisit sesuai kebutuhan dan mengaktifkan RLS di setiap exposed schema.
- Gunakan schema private untuk ledger/internal tables bila tidak perlu diakses langsung oleh client. Client hanya memakai operasi RPC/API yang memang diizinkan.
- Utamakan SECURITY INVOKER. Jika SECURITY DEFINER benar-benar diperlukan, tempatkan di schema yang tidak diekspos, set search_path kosong, schema-qualify objek, batasi/revoke default EXECUTE untuk PUBLIC, cek auth.uid/ownership di function body, dan uji grants serta RLS.
- service_role/secret key tidak pernah berada di aplikasi Flutter, file config publik, atau log client.
- Jangan menggunakan user_metadata yang dapat diedit pengguna untuk klaim otorisasi. Autorisasi ownership, age/guardian, dan role harus menggunakan sumber server yang tepercaya dan strategi token-refresh yang jelas.

### 19.6 Pool evaluasi AI yang disetujui Product Owner

Product Vision v1.1 menetapkan **Tilawa v3 Lite sebagai kandidat utama PoC on-device**. Golden Quran Tasmee Engine menjadi comparator Android-native; Abdou quran-asr-small menjadi ASR/transcription baseline saja. Tilawa v2 Lite adalah kandidat pada Product Vision v1.0 yang telah digantikan dan tidak lagi menjadi instruksi PoC aktif. Tidak ada model yang dipilih untuk produksi.

| Kandidat | Peran PoC | Hasil publik yang dilaporkan | Lisensi/risiko utama |
|---|---|---|---|
| **Tilawa v3 Lite** | Kandidat utama untuk uji hafalan/recitation tracking | Model card menyebut 24,87 MB Lite, 68,11 MB Full; 388 held-out learner clips; Lite reported precision 98,3%, recall 82,9%; phone PER 16,06%; qdat-bench PER 2,68%. Angka ini adalah hasil pengembang/model card. | Code MIT; v3 weights CC BY 4.0 dengan atribusi. Hafs; suara anak belum dievaluasi; hadr cepat di luar cakupan; native/Flutter package perlu diuji pada Android target. Pronunciation mode bersifat opt-in dan tidak menggantikan penilaian guru. |
| **Golden Quran Tasmee Engine** | Comparator Android-native; benchmark bake-off terbatas | Repo menyebut model 24,6 MB, engine C11/JNI sekitar 0,1 MB, 0,92% studio PER, 1,04% pada noise/three-ayah, dan 3,31% ordinary user recordings. Test benchmark melaporkan 78,3% planted mistakes caught dan 2,0% correct recitations dengan minimal satu marked word. Seluruh angka merupakan laporan pengembang. | Code Unlicense; weights CC BY-SA 4.0. Model license menyatakan boleh digunakan pada app gratis/berbayar dengan attribution dan training-data credits; weights yang diubah/retrained tetap CC BY-SA 4.0. tokens.txt/word_spans berasal dari Tanzil CC BY 3.0. Tetap tinjau NOTICE dan maturity. Hafs only; anak lebih sulit; heavy/light ra/lam, qalqalah dan panjang madd tertentu belum dinilai. |
| **Abdou quran-asr-small** | ASR baseline pembanding, bukan standalone tajweed/memorization grader | Model card menyebut 33M parameter, ~36 MB int8 ONNX, overall WER/CER 4,49/2,17 dan phone subset WER/CER 10,45/2,84. | Model card mencantumkan MIT; training datasets memiliki terms tersendiri yang wajib diperiksa. ASR transcription/ayah matching tidak sama dengan penilaian tajwid atau bukti sahnya aktivitas. |

Model card dan benchmark adalah laporan pihak pengembang. Angka antar-model tidak comparable tanpa korpus, normalisasi, split, label, qira'at, dan scoring protocol yang sama. Lakukan blind speaker-disjoint evaluation, cek contamination/data leakage, stratifikasi adult/child/phone/studio/noise/tempo, kalibrasi confidence, false positive/false negative, latency, RAM, battery, thermal, crash, dan storage/download. Jangan memberi reward berdasarkan hasil model dengan confidence rendah atau di luar scope. SELF_CONFIRMED tetap dibedakan dari AI_VERIFIED.

Model/weight dari lisensi non-komersial atau lisensi khusus (misalnya model yang membatasi paywall/ads/komersial) tidak boleh dipilih untuk app Premium sebelum ada izin tertulis yang mencukupi. Code license tidak otomatis meliputi weights, training data, reference text, audio reciters, tokenizer, runtime, atau assets.

### 19.7 Indonesia child-safety dan fitur sosial

- Permenkomdigi No. 9 Tahun 2026 menetapkan kelompok usia 3–5, 6–9, 10–12, 13–15, dan 16 hingga belum 18 tahun; mewajibkan mekanisme verifikasi pengguna anak dan self-assessment risiko Produk/Layanan/Fitur yang dapat digunakan atau mungkin diakses anak.
- Pasal 29 mengatur usia akun dan persetujuan wali berdasarkan kelompok usia serta profil risiko: di bawah 13 hanya pada layanan yang dirancang untuk anak dan berprofil risiko rendah dengan persetujuan wali; 13–15 hanya pada layanan berprofil risiko rendah dengan persetujuan wali; 16–17 dengan persetujuan wali.
- Pasal 30 memberi kriteria layanan jejaring/media sosial yang luas, termasuk interaksi sosial antarpengguna, koneksi/interaksi dengan pengguna lain, dan/atau unggahan material. Layanan dalam kategori itu diperlakukan berisiko tinggi kecuali penilaian/penetapan yang berlaku menentukan lain; akun anak di bawah 16 tahun pada layanan yang dimaksud harus dinonaktifkan.
- Kepmen Komdigi No. 140 Tahun 2026 mencantumkan layanan tertentu (Instagram, Facebook, Threads, TikTok, YouTube, Bigo Live, Roblox, X). Quran App Blocker tidak tercantum di daftar tersebut saat diperiksa. Itu **tidak otomatis membebaskan** desain fitur internal dari kewajiban penilaian mandiri atau review klasifikasi hukum.
- Koneksi antar-akun dan tugas yang saling terlihat dapat memicu penilaian apakah fungsi aktual memenuhi kriteria layanan jejaring/UGC. Jangan membuat kesimpulan hukum final hanya dari nama fitur atau karena tidak ada public feed/chat.
- Google Play UGC policy mensyaratkan Terms sebelum upload/contribution, moderasi berkelanjutan, report content/users, block users untuk interaksi 1:1 yang relevan, dan safeguards monetisasi. Private/invite-only tidak otomatis menghapus kewajiban.
- Social MVP tetap menjadi visi produk, tetapi harus berada di balik feature flag dan tidak dirilis sampai self-assessment, age assurance, guardian consent, Terms, report/block, moderation operations, data retention, dan policy review selesai. Anak di bawah 16 tidak memperoleh social graph/tasks dalam rancangan awal. Penilaian akhir per fitur/wilayah oleh legal reviewer tetap diperlukan.
- Subscription/paid feature dan targeting komersial kepada anak merupakan bagian dari faktor risiko yang perlu dinilai. Billing untuk akun anak tetap melalui wali dan tidak boleh mendorong pembelian impulsif dari anak.

### 19.8 Google Play Billing dan target API

Dokumen resmi yang diperiksa pada 15 Desember 2026 menunjukkan Android API 36+ untuk pengajuan aplikasi baru dan update sejak 31 Agustus 2026. Dokumen integrasi Google Play Billing saat riset menampilkan Billing Library 9.2.1. Versi tersebut adalah baseline pemeriksaan, bukan hard-coded dependency; ulangi compatibility spike saat M1/M3 dan sebelum implementasi Billing. Verifikasi purchase selalu dilakukan server-side; pending purchase tidak memberi entitlement; RTDN memicu pengambilan ulang status lengkap dari Google Play Developer API.

### 19.9 Rekomendasi urutan dan keputusan Go/No-Go

**CONDITIONAL GO** untuk M1 scaffold Flutter/Kotlin, typed Pigeon bridge, test foundation, dan PoC terpisah.

**NO-GO untuk production** sampai gerbang berikut lulus:
1. blocker AccessibilityService: policy declaration/disclosure/consent + real-device/OEM PoC + emergency/fail-open;
2. offline reward spending: reserved-spend, unresolved lease, loss/reboot/replay/double-spend settlement;
3. AI: blind device-level model bake-off, data/license clearance, child voice decision, confidence/error gates;
4. child/social: age verification, guardian consent, product-feature self-assessment, UGC moderation/report/block, legal and Play policy review;
5. backend/billing: transactional ledger, grants/RLS security tests, purchase token verification, RTDN and refund/revoke tests.

Tidak ada aplikasi, migration, billing integration, model integration, atau device PoC yang dinyatakan selesai hanya dengan revisi dokumen ini.

### 19.10 Koreksi terhadap versi 1.0

- Product Vision v1.1 mencatat persetujuan Product Owner: Tilawa v3 Lite menjadi kandidat utama PoC; Golden Quran Tasmee Engine adalah comparator Android-native; Abdou quran-asr-small adalah ASR/transcription baseline saja. Tilawa v2 Lite dari Product Vision v1.0 adalah keputusan terdahulu yang telah digantikan dan tidak lagi menjadi instruksi PoC aktif.
- Kepemilikan persistence diperjelas: Kotlin memiliki satu-satunya writer untuk native blocker/reward state dan reward outbox; Flutter reader store, bila ada, hanya menyimpan data reader non-wallet. Room 3.0 adalah kandidat, bukan keputusan library final.
- SYSTEM_ALERT_WINDOW tidak disamakan dengan TYPE_ACCESSIBILITY_OVERLAY; gunakan mekanisme yang paling sempit dan uji di perangkat.
- Pigeon/platform channels standar ditambahkan sebagai rekomendasi typed Flutter–Kotlin boundary.
- UsageStatsManager dinyatakan sebagai diagnostik/statistik, bukan real-time blocking fallback.
- Device signature/Keystore dinyatakan bukan bukti bahwa aktivitas tilawah benar dan bukan bukti bahwa client log jujur.
- Offline reward settlement dipertegas dengan reserved-spend, max exposure, orphaned lease recovery, dan boot-session clock.
- Supabase explicit GRANT dipisahkan dari RLS karena perubahan Data API exposure 2026.
- Permenkomdigi dan Kepmen 140 dibaca bersama naskah resmi; klasifikasi fitur sosial Quran App Blocker tetap perlu dinilai, bukan disimpulkan otomatis.

## Riwayat revisi

**Versi 1.0 — 15 Desember 2026.** Baseline teknis awal repository.

**Versi 1.1 — 15 Desember 2026.** Revalidasi sumber primer dan pembaruan arsitektur Flutter–Kotlin, blocker AccessibilityService, reward offline settlement, Supabase security, shortlist AI, child-safety/UGC, dan release gates. Product Vision v1.1 menjadi acuan produk saat penerbitan revisi.

**Pemutakhiran v1.1 — 15 Desember 2026 (konsistensi reviewer).** Keputusan Product Owner pada Product Vision v1.1 menetapkan Tilawa v3 Lite sebagai kandidat utama PoC; Golden Quran menjadi comparator Android-native dan quran-asr-small menjadi ASR baseline. Kepemilikan database lokal dipisahkan per domain: Kotlin single-writer untuk native blocker/reward state; Flutter reader store terpisah hanya untuk data reader. Room 3.0 dan Drift/SQLite tetap kandidat teknis yang memerlukan compatibility spike, bukan keputusan dependency final.
