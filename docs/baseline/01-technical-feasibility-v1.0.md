# QURAN APP BLOCKER
## 01 — TECHNICAL FEASIBILITY

**Versi dokumen:** 1.0  
**Tanggal:** 15 Desember 2026  
**Status:** Baseline resmi Technical Feasibility v1.0 — turunan teknis dari Product Vision v1.0  
**Dokumen induk:** `docs/baseline/00-product-vision-v1.0.md`  
**Pemilik keputusan:** Product Owner Quran App Blocker  
**Sifat dokumen:** Analisis kelayakan, rekomendasi teknis, risiko, dan rencana pembuktian

> **Penting — cara membaca keputusan**  
> Dokumen ini menurunkan Product Vision v1.0 menjadi kelayakan teknis, kontrak domain, risiko, dan bukti implementasi. Status **Baseline** berarti telah ditetapkan di Product Vision; **Rekomendasi** berarti pendekatan implementasi yang disarankan; **Perlu PoC** berarti harus dibuktikan; dan **Gerbang kebijakan** berarti wajib ditinjau terhadap ketentuan platform/regulasi. Rekomendasi teknis tidak menggantikan penilaian hukum atau jaminan persetujuan Google Play.

---

## 1. Tujuan dokumen

Dokumen ini menilai apakah ruang lingkup Quran App Blocker pada Product Vision v1.0 dapat diwujudkan dengan teknologi yang tersedia, batasan sistem operasi Android, layanan backend, sumber konten, model AI, serta ketentuan distribusi aplikasi.

Kajian ini menjawab pertanyaan berikut:

1. Bagian mana yang dapat dibangun dengan teknologi yang sudah tersedia?
2. Bagian mana yang berisiko tinggi karena bergantung pada perilaku Android, kebijakan Google Play, perangkat OEM, atau lisensi pihak ketiga?
3. Pilihan teknologi apa yang paling masuk akal untuk prototipe awal?
4. Bukti apa yang harus dikumpulkan sebelum fitur dinyatakan layak masuk implementasi penuh?
5. Apa syarat teknis minimum untuk melanjutkan ke PRD, SRS, dan arsitektur sistem?

Dokumen ini bukan desain sistem final, bukan spesifikasi implementasi rinci, dan bukan jaminan bahwa Google Play akan menyetujui seluruh penggunaan API.

## 2. Acuan dan batas analisis

### 2.1 Acuan utama

Seluruh analisis harus konsisten dengan `00 — Product Vision v1.0`, terutama:

- Android sebagai platform rilis pertama.
- Flutter untuk UI dan alur aplikasi; Kotlin untuk kemampuan native Android.
- Katalog aplikasi target MVP hanya mencakup tiga kategori: **Game, Media Sosial, dan Hiburan**. Tidak ada kategori keempat dalam MVP; kategori tambahan memerlukan change control. Pemilihan target memakai katalog aplikasi yang didukung dan tidak bergantung pada `QUERY_ALL_PACKAGES`.
- AccessibilityService sebagai kandidat yang harus diuji, bukan keputusan produksi final; UsageStatsManager sebagai pendukung/diagnostik.
- Fail-open dan Emergency Access sebagai prinsip keselamatan wajib.
- AI tilawah/tasmi' berjalan on-device/offline, dengan Tilawa v2 Lite dan quran-asr-small sebagai kandidat PoC.
- Quran Reader, progres, bookmark, audio, dan konten offline.
- Google Play Billing langsung untuk trial/Premium/Gift pada Android.
- Supabase sebagai backend; Google Sign-In; sinkronisasi sejak awal.
- Fitur sosial termasuk MVP. Untuk perencanaan kepatuhan, tugas yang dibuat pengguna dan terlihat oleh koneksi diperlakukan sebagai UGC sampai review kebijakan menyatakan lain; kontrol report/block dan moderasi minimum menjadi gate rilis.
- Konten Al-Qur'an, terjemahan, font, dan audio hanya boleh digunakan setelah lisensi diverifikasi.

### 2.2 Batas kajian

Kajian berfokus pada Android dan backend yang diperlukan untuk mendukung peluncuran pertama di Indonesia. Product Vision v1.0 menetapkan strategi **Indonesia-first**: Indonesia menjadi pasar peluncuran awal, sedangkan negara lain diaktifkan bertahap setelah country readiness gate masing-masing terpenuhi. Arsitektur tetap disiapkan untuk multi-country sejak awal, termasuk konfigurasi bahasa, mata uang, harga regional, zona waktu, lisensi konten, privasi, dukungan pengguna, dan ketentuan platform. Kajian teknis ini tidak menyatakan bahwa kesiapan multi-country berarti semua negara siap diluncurkan bersamaan. iOS, desktop, dan platform lain tidak dinyatakan layak hanya karena Flutter mendukung multi-platform. Fitur sosial, pembayaran, Gift Premium, reader, dan AI tetap dinilai karena semuanya termasuk ruang lingkup baseline produk.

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

1. Product Vision v1.0 adalah sumber keputusan produk. Dokumen ini hanya menurunkan keputusan tersebut menjadi kelayakan, pilihan implementasi, risiko, dan bukti yang diperlukan.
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
- **Local data layer:** SQLite, cache reader, bookmark/progres, dan transactional outbox untuk sinkronisasi.
- **On-device AI runtime:** model ONNX dan adapter inference; audio bacaan tetap diproses di perangkat.
- **Supabase backend:** Auth, PostgreSQL, RLS, Edge Functions, Storage, profil, subscription, gift ledger, task, dan sinkronisasi.
- **External platform services:** Google Play Billing untuk purchase/RTDN serta Google Sign-In untuk autentikasi.

`*` Billing implementation may use Flutter plugin or Kotlin-native wrapper. The final choice depends on compatibility with the current Billing Library version at implementation time.

### 4.2 Batas tanggung jawab komponen

| Komponen | Tanggung jawab | Tidak boleh menjadi tanggung jawab |
|---|---|---|
| Flutter UI | Screen, navigation, user flows, settings, reader interface, task/gift experience | Directly deciding trusted Premium entitlement or bypassing native OS permissions. |
| Kotlin native layer | Android permissions, service lifecycle, package checks, native audio/billing integration where required | Menyimpan aturan produk yang berbeda dari domain layer tanpa kontrak yang jelas. |
| Blocker engine | Memantau kondisi target dan menerapkan aturan intervensi yang disetujui | Menjamin kontrol absolut atas perangkat atau menghalangi emergency/uninstall. |
| Local database | Offline reader state, bookmarks, progress, pending sync events, local preferences | Menjadi sumber tunggal untuk purchase validation. |
| On-device AI | Memproses bacaan lokal dan memberi status berbasis confidence yang diuji | Mengirim audio ke backend, menilai seluruh tajwid, atau bertindak sebagai otoritas agama. |
| Supabase | Auth, database, RLS, Edge Functions, server-side business rules, audit | Mempercayai status purchase atau reward hanya dari klaim client. |
| Google Play | Checkout Android, product catalog, subscription status, purchase state | Menyediakan aturan sosial, reward time wallet, atau gift queue milik aplikasi. |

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

**Baseline Product Vision v1.0:** katalog blocker MVP hanya menargetkan tiga kategori berikut:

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

AI pada baseline Product Vision v1.0 hanya membantu memeriksa kecocokan ayat/urutan dan kesalahan hafalan dasar dalam kemampuan model yang telah divalidasi. AI bukan penilai menyeluruh tajwid, makhraj, kualitas suara, atau otoritas agama.

Jalur manual/senyap tetap tersedia dengan status `SELF_CONFIRMED`. AI `UNCERTAIN` harus memberi kesempatan untuk mencoba lagi atau menggunakan jalur manual bila diaktifkan.

### 6.2 Kandidat model

| Kandidat | Informasi yang dapat diverifikasi | Potensi | Batas/ketidakpastian | Keputusan |
|---|---|---|---|---|
| **Tilawa v2 Lite** | Halaman pengembang menyebut model Lite sekitar 24,7 MB, berjalan on-device, kode MIT, weights CC BY 4.0 dengan atribusi. Pengembang melaporkan evaluasi 191 rekaman recitation dan kemampuan mendeteksi kata salah/terlewat/berlebih serta lompatan bagian. Model tidak menilai tajwid. [R11] | Kandidat PoC pertama karena ukuran relatif kecil dan output fokus ke posisi bacaan/kesalahan hafalan. | Hasil merupakan klaim pengembang; halaman menyebut pengukuran speed dilakukan pada laptop dan pengujian ponsel masih menjadi pekerjaan berikutnya. Performa pada Android low-end belum terbukti. | **PoC utama, bukan model produksi final** |
| **quran-asr-small** | Model card menyebut 33M parameter, file int8 ONNX sekitar 36 MB, mode offline pada ponsel, Hafs dan Warsh; lisensi model dicantumkan MIT. Benchmark Quran-Lab 600 klip melaporkan 4,49% WER dan 2,17% CER. [R12] | Kandidat pembanding teknis dan alternatif untuk menguji dukungan riwayat Hafs/Warsh. | Benchmark tidak sama dengan kinerja pengguna Quran App Blocker; lisensi dataset pelatihan dan seluruh dependencies harus diperiksa terpisah. RAM/runtime nyata belum diukur. | PoC pembanding |

### 6.3 Rekomendasi pipeline AI

1. Pengguna memilih mode tilawah atau tasmi' dan memilih rentang surah/ayat.
2. Aplikasi memeriksa izin mikrofon dan menjelaskan bahwa audio diproses secara lokal.
3. Audio diproses dalam buffer di perangkat; jangan unggah audio mentah ke backend.
4. Model melakukan speech/recitation recognition dan menghasilkan urutan token/kata/posisi sesuai kemampuan model.
5. Adapter membandingkan hasil terhadap referensi teks dan aturan validasi untuk mendeteksi mismatch dasar.
6. Confidence dan jenis mismatch dipetakan menjadi `PASSED`, `RETRY`, atau `UNCERTAIN`.
7. Hasil sesi difinalisasi satu kali; event idempotent dikirim ke Reward Engine.
8. Jalur membaca manual/senyap ditandai `SELF_CONFIRMED`, tidak boleh dilabel ulang menjadi `AI_VERIFIED`.

### 6.4 Kriteria PoC AI

Pengujian wajib dilakukan menggunakan rekaman evaluasi independen dan perangkat Android nyata, termasuk low-end. Ukur:

- word error rate / character error rate pada set uji yang representatif;
- kemampuan mendeteksi kata salah, terlewat, berlebih, dan skipped passages;
- false positive dan false negative per jenis kesalahan;
- kualitas confidence score dan jumlah hasil `UNCERTAIN`;
- waktu mulai model, latency per segmen, dan waktu total sesi;
- RAM puncak, ukuran model terpasang, CPU, baterai, suhu, dan crash;
- perilaku pada suara pelan/keras, dialek, tempo, jeda, napas, noise, gema, dan mikrofon berbeda;
- ketahanan terhadap perubahan qira'at/riwayat yang belum dinyatakan didukung.

**Threshold produksi belum ditetapkan dalam Product Vision.** Product Owner bersama reviewer Al-Qur'an dan engineering harus menyetujui threshold setelah hasil uji tersedia. Jangan memilih angka threshold hanya dari benchmark publik.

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

Baseline memakai Google Play Billing langsung. Harga awal Product Vision v1.0 untuk Indonesia adalah Monthly Rp59.000 dan Yearly Rp499.000. Referensi harga untuk ekspansi global adalah USD 3,99 per bulan dan USD 34,99 per tahun. Harga final per negara harus dibuat sebagai regional price di Play Console dan dibaca dari `ProductDetails`/offer; angka tersebut tidak boleh di-hardcode ke client.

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
- Cache entitlement offline maksimal 24 jam sesuai Product Vision v1.0. Setelah 24 jam tanpa verifikasi ulang, blocker fail-open.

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

Product Vision v1.0 memutuskan reward offline boleh diberikan dan dipakai selama entitlement Premium offline masih valid. Implementasi menggunakan **local SQLite + transactional outbox + server-authoritative ledger**.

**Arsitektur transaksi:**

1. Server menerbitkan offline lease bertanda tangan yang terikat pada akun dan satu instalasi/perangkat. Lease berlaku maksimum 24 jam, memuat batas/revision wallet dan identifier unik.
2. Client memverifikasi lease secara lokal sebelum menjalankan blocker/reward offline.
3. Grant dan pemakaian reward dicatat sebagai event append-only pada local ledger; setiap event memiliki `event_id`, `idempotency_key`, `device_id`, `wallet_revision`, `event_type`, `duration_seconds`, `created_monotonic`, `boot_session_id`, `lease_id`, dan metadata minimal.
4. Event lokal berstatus `PENDING_SYNC` sampai server menerima dan merekonsiliasinya. Event tidak boleh di-overwrite oleh last-write-wins.
5. Ketika online, client mengirim event melalui outbox. Server memvalidasi lease, device binding, urutan/revision, uniqueness, cap wallet 120 menit, max grant 30 menit/aktivitas, valid activity result reference, dan bukti entitlement.
6. Server mengembalikan ledger revision/status hasil rekonsiliasi. Event yang sama tidak boleh menambah/mengurangi saldo dua kali.
7. Satu akun hanya memiliki satu perangkat aktif offline untuk wallet pada MVP. Lease baru untuk perangkat kedua memerlukan sinkronisasi/pelepasan lease perangkat pertama atau lease lama berakhir. Ini pembatasan teknis MVP untuk menghindari double-spend.
8. Jika lease/entitlement melewati 24 jam, blocker wajib fail-open. Pending event dan saldo lokal dipertahankan untuk rekonsiliasi; jangan membuat perangkat terus menahan aplikasi target ketika entitlement tidak dapat diverifikasi.

**Aturan waktu:** durasi foreground diukur memakai monotonic clock, bukan wall clock. Setelah reboot, monotonic clock reset; client harus menutup sesi aktif secara konservatif berdasarkan `boot_session_id` dan status lease. Jangan menebak durasi dari jam perangkat yang dapat diubah.

**Multi-window:** saldo hanya dikonsumsi satu kali selama setidaknya satu target app aktif, bukan berulang per aplikasi atau per window.

**Status yang terpisah:** status AI/aktivitas (`PASSED`, `RETRY`, `UNCERTAIN`, `SELF_CONFIRMED`) tidak sama dengan status ledger (`PENDING_SYNC`, `CONFIRMED`, `REJECTED`).

**Konflik dan anomali:** jika server menolak event setelah rekonsiliasi, server memperbarui wallet revision dan mencatat anomali untuk ditinjau; aplikasi harus memberi status yang jelas dan tidak menghapus data lokal tanpa audit. Aturan koreksi saldo dan penanganan abuse ditentukan dalam SRS sebelum produksi.

| Data | Aturan sinkronisasi awal |
|---|---|
| Bookmark | Merge berdasarkan ID unik; hapus/tambah dicatat sebagai event. |
| Reader preference | Last-write-wins berbasis revision/timestamp server, dengan konflik dapat ditampilkan bila bermakna. |
| Last reading position | Simpan posisi terakhir yang dipilih pengguna; hindari overwrite oleh sesi lama. |
| Offline Quran content/audio | Cache lokal terverifikasi; konten berlisensi dapat ditarik bila lisensi berakhir. |
| Reward balance | Append-only event ledger; server authority, local provisional usage with valid lease; never last-write-wins. |
| Purchase/Premium/Gift | Server-authoritative; tidak boleh digabung dengan last-write-wins client. |
| Social tasks | Server-authoritative state machine; client hanya mengirim command yang valid. |

Jangan memakai satu strategi konflik global untuk semua domain. Local DB, outbox, retry, idempotency, dan conflict rules harus dirancang dan diuji per domain. [R23]
### 10.6 Age assurance, child account, dan parental controls

Product Vision v1.0 menetapkan desain Mode Keluarga mulai usia 3 tahun, tetapi bukan akses penuh ke semua fitur. Implementasi memerlukan:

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

Retensi 12 bulan pada Product Vision v1.0 adalah target dan **bukan retensi blanket**. Cakupan per kategori, trigger, dasar hukum, dan pengecualian belum diputuskan. Sebelum SRS, buat data inventory dan retention matrix yang membedakan:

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

**Tujuan:** membuktikan apakah blocker berbasis Android dapat berjalan pada target terbatas dengan pengalaman aman dan jalur kebijakan yang layak.

**Lingkup PoC:**

- Kotlin-only prototype;
- katalog kecil aplikasi target yang disepakati;
- package visibility minimal;
- AccessibilityService candidate dengan disclosure dan consent;
- deteksi target dan intervensi UI yang tidak melanggar kontrol OS;
- state machine `BLOCKING/OFF/DEGRADED/UNSUPPORTED`;
- fail-open dan Emergency Access;
- tes service restart, permission revoke, reboot, OEM power management;
- dokumentasi policy review dan risiko Google Play.

**Output:** demo pada perangkat nyata, log hasil uji, daftar package yang teruji, matriks perangkat, temuan policy review, keputusan `GO / CONDITIONAL GO / NO-GO`.

**Gate:** jika policy pathway tidak dapat dibuktikan atau emergency/fail-open tidak lulus, hentikan desain blocker saat ini dan kembalikan keputusan pendekatan ke Product Owner. Tidak boleh menyiasati gate dengan `QUERY_ALL_PACKAGES`, klaim `isAccessibilityTool=true`, atau mekanisme tersembunyi.

### Gate 1 — AI feasibility

**Tujuan:** memilih model untuk V1.0 tanpa mengandalkan benchmark vendor semata.

**Aktivitas:** integrasi Tilawa v2 Lite dan quran-asr-small, profiling perangkat low-end, uji dataset independen, uji confidence, review lisensi, dan validasi ahli terhadap corpus.

**Output:** laporan model comparison, per-device performance, error analysis, license inventory, rekomendasi model dan batas dukungan.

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

**Aktivitas:** implementasi baseline Reward Time Balance bersama dengan cap 120 menit, maksimum grant 30 menit, tidak kedaluwarsa, offline grant/use, local append-only ledger, `PENDING_SYNC`, server-issued device-bound offline lease 24 jam, one active offline device/account, idempotent grant, anti-replay, foreground detection, pause/resume, multi-window single decrement, reboot recovery, Emergency Access, fail-open, and server reconciliation. Pengukuran waktu harus menggunakan sumber waktu monotonic untuk durasi sesi; perubahan jam perangkat tidak boleh menambah atau mengurangi reward. Pada multi-window, saldo hanya dikurangi satu kali selama sedikitnya satu target app aktif, bukan dikurangi ganda per target.

**Output:** reward ledger specification, test suite, dan blocker integration report.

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
| App catalog | MVP Game, Media Sosial, Hiburan; curated package catalog; package baru perlu manifest + release; no QUERY_ALL_PACKAGES | Baseline Product Vision v1.0 |
| Blocker detection | AccessibilityService candidate only after policy review; UsageStats for support/diagnostics | PoC kritis |
| AI | Tilawa v2 Lite first PoC; quran-asr-small comparator | Rekomendasi PoC |
| AI runtime | ONNX/runtime kompatibel; model anak memerlukan evaluasi terpisah | Perlu benchmark |
| Reader text | Tanzil Uthmani candidate with exact attribution and immutable text | Rekomendasi |
| Local database | SQLite (Drift atau equivalent) | Rekomendasi |
| Sync | Outbox + idempotent API + domain-specific conflict rules | Rekomendasi |
| Backend | Supabase Auth, PostgreSQL, RLS, Edge Functions | Baseline + rekomendasi implementasi |
| Billing | Google Play Billing direct, BillingGateway abstraction | Baseline + compatibility spike |
| Harga Indonesia | Monthly Rp59.000; Yearly Rp499.000 | Baseline awal; read from Play catalog |
| Harga global | USD 3.99/month; USD 34.99/year planning reference; local prices per country | Planning reference, not hardcoded |
| Billing lifecycle | Server verification, RTDN re-query, cancellation, refund/revoke handling, 24h offline entitlement | Baseline + mandatory tests |
| Gift | One-time prepaid grant, server ledger + hashed code; FIFO; SKU/eligibility/renewal rules still open | Rekomendasi; Play/legal/product gate |
| Reward wallet | Shared wallet, 120-minute cap, 30-minute max grant/session, no expiry | Baseline Product Vision v1.0 |
| Offline reward | Local append-only ledger, `PENDING_SYNC`, server-signed/device-bound lease max 24h, one offline device/account, idempotency/replay protection | Baseline + PoC/QA gate |
| Social | Server-side state machine, Terms, report/task/user, block 1:1, moderation | Baseline + UGC/risk gate |
| Child profiles | Age band, guardian link/consent, server feature gates, guardian purchase ownership | Baseline design + legal/privacy gate |
| Child social | Disabled under 16 in initial design; 16–17 conditional on risk classification and guardian consent | Compliance gate |
| Audio | Licensed sources only; user-owned imports local-only | Baseline |
| Account deletion | In-app + public web resource; vendor/processor deletion; lawful retention exceptions | Mandatory policy/compliance gate |
| Launch | Indonesia first; global expansion by country readiness | Baseline Product Vision v1.0 |
| Retention | 12-month target not blanket; retention matrix per category | Baseline |

## 15. Hal yang belum dapat diputuskan melalui kajian ini

Hal berikut masih memerlukan keputusan Product Owner atau bukti tambahan. Parameter harga awal, batas saldo, expiry reward, offline grant, dan urutan negara sudah diputuskan pada Product Vision v1.0; item di bawah berfokus pada validasi serta detail implementasi:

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
11. Retention matrix per kategori termasuk bukti consent anak, audit, backup, vendor, dan legal holds.
12. Negara ekspansi global pertama setelah Indonesia; harga, konten, privacy, age, support, and localization readiness per country.
13. Perangkat Android minimum setelah pengujian blocker + AI + reader + audio + billing; kompatibilitas OEM.
14. Platform setelah Android, termasuk kelayakan iOS dan model billing/login yang sesuai.
15. SLO/incident ownership untuk Social moderation, billing support, child safety incident, and security response.
## 16. Rekomendasi urutan kerja berikutnya

Urutan kerja setelah dokumen ini:

1. **Selesaikan Gate 0 terlebih dahulu.** Jangan membuat blocker penuh sebelum policy review dan PoC Android lulus.
2. Jalankan Gate 1 AI secara paralel dengan persiapan test corpus, karena AI tidak perlu menunggu UI lengkap.
3. Mulai Gate 2 content registry dan rights review sedini mungkin agar risiko lisensi tidak muncul di akhir.
4. Setelah model arsitektur backend disepakati, susun PRD/SRS untuk domain Billing, Social, Reward, dan Sync.
5. Kunci keputusan perangkat minimum, daftar aplikasi target, model AI, dan lisensi sebelum release scope dibekukan.

## 17. Matriks keterlacakan Product Vision ↔ Technical Feasibility

Matriks ini menjadi kontrol konsistensi bagi penyusunan PRD/SRS. **Selaras** berarti keputusan diturunkan tanpa perubahan; **Diperjelas** berarti detail implementasi ditambahkan; **Gate/terbuka** berarti belum boleh dianggap siap rilis.

| Product Vision v1.0 | Persyaratan/keputusan utama | Lokasi dokumen 01 | Status |
|---|---|---|---|
| §1, §5 | Premium entitlement terpisah dari Quran Reward | §4, §8 | Selaras |
| §4 | Mode Keluarga 3+; feature gating per age band; guardian controls | §4, §10.6, Gate 6 | Baseline desain; legal/privacy gate |
| §6.1, §6.5 | Blocker MVP hanya Game, Media Sosial, Hiburan | §5.2, §14 | Selaras; scope terkunci |
| §6.1 | No QUERY_ALL_PACKAGES; targeted visibility | §5.2 | Selaras; package baru butuh manifest/release |
| §6.2–§6.4, §16 | AccessibilityService candidate PoC; fail-open; Emergency Access | §5.3–§5.7, Gate 0 | Gate kebijakan/PoC |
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
| R11 | [Tilawa — Tilawa v2 technical overview](https://tilawa.dev/blog/tilawa-v2) | Ukuran Lite, kemampuan, laporan benchmark pengembang, status performa ponsel, dan lisensi code/weights. |
| R12 | [Hugging Face — quran-asr-small model card](https://huggingface.co/Abdou/quran-asr-small) | Ukuran model, ONNX, dukungan Hafs/Warsh yang dilaporkan, benchmark dan lisensi model. |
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

### Catatan interpretasi

- Status API/policy di atas adalah hasil pembacaan dokumen resmi saat tanggal penyusunan; keputusan akhir tetap bergantung pada implementasi aktual dan review Google Play.
- Benchmark model AI dan kecepatan inferensi yang dipublikasikan merupakan laporan pengembang/model card; tidak menggantikan pengujian independen pada perangkat sasaran.
- Hak komersial harus diverifikasi untuk setiap aset dan setiap jenis distribusi. Lisensi teks tidak otomatis mencakup font, terjemahan, rekaman audio, atau metadata pihak lain.
- Status plugin Flutter Billing dapat berubah cepat. Lakukan spike versi dan regression test tepat sebelum implementasi.
- Integrasi Supabase tidak otomatis menyediakan aturan offline-first domain-specific; local database, outbox, idempotency, dan conflict strategy harus dirancang dalam proyek.
- Kelompok usia 3+ adalah target desain Mode Keluarga, bukan persetujuan otomatis untuk semua fitur. Klasifikasi risiko dan age assurance harus diperiksa dengan legal counsel dan Google Play sebelum listing/rollout.
- Social/task feature belum dinyatakan otomatis sebagai layanan jejaring sosial; klasifikasi ditentukan dari perilaku produk aktual dan penilaian hukum yang berlaku.

---

## Riwayat revisi

**Versi 1.0 — 15 Desember 2026.** Baseline resmi awal repository. Dokumen ini menurunkan Product Vision v1.0 menjadi kajian kelayakan teknis, kontrak domain, rekomendasi implementasi, risiko, proof of concept, dan quality gates.
