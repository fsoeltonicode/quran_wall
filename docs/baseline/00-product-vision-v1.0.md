# QURAN APP BLOCKER
## 00 — PRODUCT VISION

**Versi dokumen:** 1.0  
**Tanggal:** 15 Desember 2026  
**Status:** Baseline resmi Product Vision v1.0 — baseline awal repository dan sumber keputusan produk  
**Jenis dokumen:** Visi produk, prinsip ruang lingkup, dan baseline keputusan  
**Dokumen acuan resmi:** `docs/baseline/00-product-vision-v1.0.md`  
**Dokumen berikutnya:** `docs/baseline/01-technical-feasibility-v1.0.md`, PRD, SRS, UX specification, dan technical architecture

> **Catatan status keputusan**  
> Dokumen ini merupakan baseline resmi Product Vision Quran App Blocker versi 1.0 dan menjadi acuan utama untuk seluruh dokumen turunan. Versi 1.0 menetapkan harga awal Indonesia, arah harga global, desain Mode Keluarga mulai usia 3 tahun dengan pembatasan fitur, kebijakan Quran Reward offline, batas saldo reward, strategi Indonesia-first, serta kebijakan refund yang tunduk pada Google Play dan hukum yang berlaku. Keputusan desain usia bukan penetapan hukum bahwa seluruh fitur aman untuk anak; klasifikasi risiko dan persetujuan wali tetap menjadi gerbang rilis. Setiap butir dibedakan menjadi: **Baseline produk** (keputusan yang menjadi acuan), **Rekomendasi teknis** (cara implementasi yang harus dibuktikan), dan **Gerbang kepatuhan / belum final**. Dokumen ini tidak menjamin persetujuan Google Play atau kompatibilitas seluruh perangkat.

---

## Baseline produk versi 1.0

Versi 1.0 menetapkan baseline produk yang telah dikonsolidasikan untuk repository ini dan menjadi acuan bagi seluruh dokumen turunan. Ketentuan berikut menjadi dasar pengembangan dan validasi produk:

- App blocker MVP hanya menargetkan **Game, Media Sosial, dan Hiburan** melalui katalog aplikasi yang didukung. Produk tidak menjanjikan pemindaian seluruh aplikasi terpasang dan tidak menggunakan `QUERY_ALL_PACKAGES` sebagai baseline.
- Android menjadi platform pertama. Flutter digunakan untuk UI; Kotlin untuk kemampuan native Android.
- AccessibilityService tetap kandidat PoC, bukan keputusan produksi final. Implementasi harus melewati review kebijakan, disclosure, consent, dan uji perangkat.
- Model bisnis adalah **free trial 3 hari untuk pengguna baru yang memenuhi syarat, lalu Premium berbayar**. Tidak ada free tier permanen pada mode reguler.
- Harga awal Indonesia: **Monthly Rp59.000** dan **Yearly Rp499.000**. Harga acuan global untuk persiapan ekspansi: **USD 3,99/month** dan **USD 34,99/year**. Harga final per negara ditetapkan melalui katalog regional Google Play.
- Pembayaran Android menggunakan Google Play Billing langsung, tanpa RevenueCat dan tanpa Creem pada baseline ini.
- Quran Reward berupa durasi akses ke aplikasi target dengan satu saldo waktu bersama. Batas saldo adalah **120 menit**, batas grant **30 menit per aktivitas**, dan saldo **tidak kedaluwarsa**.
- Reward offline diizinkan selama entitlement Premium offline masih valid. Grant lokal dapat langsung digunakan, dicatat sebagai transaksi `PENDING_SYNC`, lalu direkonsiliasi dengan server. MVP membatasi satu perangkat aktif offline per akun untuk wallet reward.
- Premium/entitlement dan Quran Reward tetap dua lapisan yang berbeda. Cache entitlement offline maksimal **24 jam**; setelah lewat batas tersebut app blocker harus fail-open.
- **Mode Keluarga dirancang mulai usia 3 tahun**, tetapi dengan fitur bertingkat dan pendampingan/persetujuan orang tua/wali. Usia 3+ bukan izin untuk membuka seluruh fitur. Fitur sosial untuk anak di bawah 16 tahun dinonaktifkan dalam rancangan awal sampai klasifikasi risiko dan legal review menyatakan jalur yang diperbolehkan.
- Fitur sosial tetap bagian dari visi MVP. Koneksi dan tugas antar pengguna harus melewati review UGC/child-safety, Terms, pelaporan, pemblokiran dan moderasi minimum yang diwajibkan.
- Tilawa v2 Lite menjadi kandidat pertama PoC AI on-device; quran-asr-small menjadi pembanding. Belum ada model produksi sebelum evaluasi independen pada perangkat sasaran.
- Teks Al-Qur'an, terjemahan, qari, audio, font, dan aset lain hanya digunakan setelah hak komersial, distribusi, dan offline terdokumentasi per aset.
- Peluncuran pertama adalah **Indonesia**. Ekspansi global dilakukan bertahap setelah readiness gate negara terkait terpenuhi.
- Kebijakan produk tidak menyediakan refund sukarela hanya karena perubahan pikiran. Refund/revoke yang diwajibkan Google Play, hukum, atau penyelesaian transaksi yang gagal tetap harus ditangani.
- Target retensi 12 bulan tetap bukan aturan penghapusan seragam; setiap kategori data memerlukan retention matrix tersendiri.
## 1. Ringkasan eksekutif

**Quran App Blocker** adalah aplikasi pembentuk kebiasaan digital dan ibadah yang membantu pengguna mengurangi kebiasaan membuka aplikasi tertentu secara impulsif dengan menjadikan aktivitas Al-Qur'an sebagai syarat untuk memperoleh akses ke aplikasi tersebut.

Pengguna memilih aplikasi target dari katalog yang didukung, menentukan syarat pembukaannya, menyelesaikan aktivitas Al-Qur'an, lalu memperoleh reward berupa akses ke aplikasi target sesuai durasi yang tersedia. Aktivitas utama adalah **tilawah** dan **tes hafalan/tasmi'**. Pengguna dapat menentukan aktivitas serta targetnya sendiri, memilih opsi tertentu, atau menggunakan mode acak dari daftar yang telah diizinkan.

Produk memiliki dua lapisan akses yang berbeda dan tidak boleh dicampur:

1. **Premium / entitlement Quran App Blocker** menentukan apakah pengguna berhak memakai layanan dan fitur inti Quran App Blocker.
2. **Quran Reward** menentukan kapan aplikasi target yang dipilih pengguna boleh dibuka. Reward diperoleh setelah aktivitas yang dipilih pengguna diselesaikan sesuai aturan.

Berlangganan Premium tidak otomatis membuka aplikasi target. Sebaliknya, menyelesaikan tilawah atau tes hafalan tidak menggantikan kewajiban memiliki entitlement Premium yang aktif untuk menggunakan layanan inti.

Produk reguler ditujukan terutama kepada pengguna dewasa yang ingin mengurangi distraksi dan membangun kebiasaan Al-Qur'an. Untuk memperluas akses sejak usia dini, produk dirancang memiliki **Mode Keluarga mulai usia 3 tahun**. Mode ini bukan versi penuh Quran App Blocker: pengalaman anak dibatasi menurut kelompok usia, persetujuan/pengawasan wali, dan klasifikasi risiko fitur. Reader/audio menjadi titik awal paling sederhana; app blocker, AI, reward, pembelian, dan interaksi sosial tidak otomatis tersedia untuk semua kelompok usia.

Fitur sosial tetap menjadi bagian dari visi produk, tetapi peluncurannya bagi pengguna anak bergantung pada penilaian risiko dan persyaratan hukum/platform. Fitur sosial tidak boleh dianggap aman untuk semua usia hanya karena aksesnya dibatasi lewat UI.

**Strategi pasar:** Indonesia menjadi pasar peluncuran pertama. Produk dan arsitektur tetap disiapkan untuk multi-bahasa, multi-country, dan harga regional, tetapi negara lain baru diaktifkan setelah billing, lisensi konten, perlindungan anak, privasi, hukum, dukungan pelanggan, dan kebijakan toko siap. Rilis awal berfokus pada Android; platform lain memerlukan validasi tersendiri.
## 2. Masalah pengguna yang ingin diselesaikan

Quran App Blocker berangkat dari masalah yang saling berkaitan:

- Pengguna sering membuka media sosial, video pendek, hiburan, atau game secara refleks, meskipun sebenarnya ingin mengurangi waktu penggunaan.
- Niat membaca Al-Qur'an atau menghafal sering kalah oleh distraksi dan tidak selalu menjadi rutinitas yang konsisten.
- Sebagian pengguna membutuhkan pemicu konkret, aturan yang jelas, dan reward langsung untuk membantu memulai aktivitas positif.
- Pengguna ingin menentukan sendiri aplikasi target, aktivitas Al-Qur'an, target aktivitas, dan durasi reward.
- Pengguna membutuhkan pengalaman membaca dan mendengarkan Al-Qur'an yang nyaman, fleksibel, tersinkronisasi, dan dapat digunakan offline.
- Pengguna dapat lebih konsisten ketika memiliki teman, pasangan, keluarga, guru, atau komunitas yang saling mengingatkan dan memberi tantangan.
- Pengguna perlu mengetahui apakah pembatasan benar-benar aktif, terganggu, atau tidak didukung oleh perangkat. Aplikasi tidak boleh memberikan kesan bahwa semua aplikasi mustahil dibuka.
- Pengguna membutuhkan privasi kuat ketika membaca atau menyetorkan hafalan, terutama untuk audio dan informasi aktivitas ibadah.

## 3. Visi, misi, dan janji produk

### 3.1 Visi

Membantu orang membangun hubungan yang lebih konsisten dengan Al-Qur'an dengan mengubah penggunaan aplikasi digital dari kebiasaan impulsif menjadi akses yang diperoleh setelah melakukan aktivitas positif.

### 3.2 Misi

Menyediakan alat yang mudah dikonfigurasi, adil, privat, dan memotivasi agar pengguna dapat:

- mengurangi distraksi dari aplikasi pilihannya;
- membangun rutinitas tilawah dan hafalan;
- membaca, mendengarkan, dan mengulang Al-Qur'an dengan nyaman;
- memperoleh reward akses aplikasi secara transparan setelah aktivitas selesai;
- menyinkronkan progres dan preferensi antarperangkat;
- saling menguatkan melalui tugas dan hadiah Premium.

### 3.3 Janji produk

Quran App Blocker membantu pengguna menghubungkan **niat → aktivitas Al-Qur'an → penyelesaian → reward akses aplikasi**. Produk memberi alat bantu dan pengingat, bukan menjanjikan kesempurnaan AI, keberhasilan ibadah, sertifikasi bacaan, atau penguncian perangkat yang tidak dapat ditembus.

## 4. Pengguna sasaran dan konteks penggunaan

### 4.1 Sasaran utama

- **Kelompok pemasaran utama:** pengguna dewasa usia 18–35 tahun yang ingin mengurangi distraksi dan membangun kebiasaan Al-Qur'an.
- **Cakupan pengguna:** produk dirancang menyediakan Mode Keluarga mulai usia 3 tahun dengan pengalaman dan izin yang dibatasi sesuai kelompok usia. Ini bukan klaim bahwa semua fitur Quran App Blocker sesuai untuk anak.
- **Strategi pasar:** peluncuran pertama di Indonesia. Ekspansi ke negara lain dilakukan bertahap setelah country readiness gate lulus.
- **Platform rilis pertama:** Android.
- **Bahasa:** Bahasa Indonesia untuk peluncuran awal; arsitektur lokalisasi disiapkan untuk ekspansi global.

### 4.2 Mode dan kelompok usia

| Kelompok usia | Pengalaman awal yang dirancang | Batasan dan kontrol |
|---|---|---|
| 3–5 tahun | Reader/audio sederhana dengan pendampingan langsung orang tua/wali | Parent-led/co-use; tidak ada fitur sosial, pembelian mandiri, atau app blocker/reward mandiri. Akun/profil anak hanya setelah jalur persetujuan dan pengawasan wali tervalidasi. |
| 6–9 tahun | Reader, audio, dan pembelajaran dasar dengan UI sederhana | Akun/profil dikelola/diawasi wali; tidak ada koneksi sosial, pencarian pengguna, chat, atau tugas antar-pengguna. AI suara untuk kelompok ini hanya setelah dataset dan privasi anak tervalidasi. |
| 10–12 tahun | Reader, audio, dan hafalan terstruktur yang sesuai usia | Persetujuan/pengawasan wali; fitur sosial dinonaktifkan; pembelian dilakukan oleh wali. |
| 13–15 tahun | Fitur belajar berprofil risiko rendah | Persetujuan wali; fitur jejaring/tugas sosial tidak dibuka dalam rancangan awal. Blocker/reward memerlukan penilaian risiko dan UX keselamatan khusus. |
| 16–17 tahun | Pengalaman lebih luas dengan pembatasan sesuai hukum dan platform | Persetujuan wali tetap diperlukan untuk akun anak; fitur sosial hanya setelah klasifikasi risiko, moderasi, dan persyaratan platform diselesaikan. |
| 18 tahun ke atas | Mode Reguler | Fitur produk dewasa sesuai entitlement dan kebijakan yang berlaku. |

Batas desain usia anak dimulai dari **3 tahun**, dan produk tidak ditargetkan untuk anak di bawah 3 tahun. Batas ini harus diterapkan per fitur, bukan sebagai satu sakelar yang membuka semua kemampuan. Persyaratan Indonesia terkait usia, persetujuan wali, profil risiko, dan akun anak menjadi release gate. [R17][R18]

### 4.3 Peran pengguna

| Peran | Kebutuhan dan tanggung jawab |
|---|---|
| Pengguna dewasa / self user | Membuat aturan aplikasi target, memilih aktivitas Al-Qur'an, menyelesaikan aktivitas, dan menerima reward. |
| Orang tua/wali | Membuat atau mengelola profil anak, memberi persetujuan yang diperlukan, mengatur akses, dan mengawasi fitur sesuai usia. |
| Profil anak | Mengakses fitur keluarga yang diaktifkan wali; tidak mengelola pembelian atau koneksi sosial mandiri dalam rancangan awal. |
| Pemberi tugas | Pengguna yang terhubung dan mengirim tugas Al-Qur'an jika fitur sosial tersedia bagi kelompok usia/region tersebut. |
| Penerima tugas | Pengguna yang menerima/menolak dan menyelesaikan tugas sesuai hak aksesnya. |
| Pembeli Gift Premium | Pengguna/akun wali yang membeli masa Premium untuk diberikan kepada orang lain. |
| Penerima Gift Premium | Pengguna yang menukarkan kode atau tautan hadiah untuk memperoleh masa Premium. |
| Penerima Gift Premium | Pengguna yang menukarkan kode atau tautan hadiah untuk memperoleh masa Premium. |

Satu orang dewasa dapat menjalankan lebih dari satu peran. Akun anak harus terhubung dengan wali dan tidak boleh menjadi cara untuk menghindari batas usia atau aturan interaksi.
## 5. Alur utama produk

Alur Mode Reguler:

1. **Install aplikasi.** Pengguna memasang Quran App Blocker dari Google Play.
2. **Pilih konteks akun.** Pengguna dewasa masuk dengan Google Sign-In. Profil anak hanya dibuat melalui alur wali yang telah diverifikasi dan menyetujui pemrosesan data yang relevan.
3. **Age/feature gate.** Aplikasi menentukan kelompok usia dan mengaktifkan hanya fitur yang sesuai. Metode age assurance dan guardian verification harus ditetapkan melalui privacy/legal review; jangan mengumpulkan data identitas berlebihan.
4. **Trial atau langganan.** Pengguna dewasa diperiksa kelayakannya untuk free trial 3 hari. Harga, periode, auto-renewal, dan tanggal tagihan berikutnya ditampilkan jelas dari katalog Google Play. Pembelian yang berkaitan dengan profil anak dilakukan oleh wali.
5. **Pilih aplikasi target.** Pengguna dewasa memilih aplikasi dari katalog tiga kategori MVP: Game, Media Sosial, dan Hiburan. Aplikasi yang belum didukung tidak ditampilkan seolah-olah dapat diblokir.
6. **Tentukan syarat pembukaan.** Pengguna memilih tilawah atau tes hafalan/tasmi', target, dan opsi yang tersedia.
7. **Atur durasi reward.** Pengguna menentukan durasi dalam batas konfigurasi produk; satu aktivitas tidak dapat memberi lebih dari 30 menit.
8. **Kerjakan aktivitas Al-Qur'an.** Aktivitas suara diproses on-device; membaca manual/senyap dapat memakai `SELF_CONFIRMED` bila diaktifkan.
9. **Periksa penyelesaian.** AI memberikan status sesuai confidence yang sudah divalidasi. Status `UNCERTAIN` tidak otomatis dianggap gagal.
10. **Berikan reward.** Grant masuk ke saldo bersama maksimum 120 menit. Jika offline dan entitlement offline masih valid, grant dicatat lokal dan dapat langsung digunakan sebagai transaksi `PENDING_SYNC`.
11. **Sinkronisasi.** Saat online, transaksi lokal disinkronkan dan direkonsiliasi secara idempotent oleh server.
12. **Kembali ke pembatasan.** Saldo berkurang hanya ketika salah satu aplikasi target sedang aktif di foreground. Setelah saldo habis, pembatasan diterapkan kembali sejauh mekanisme Android mendukungnya.

Mode Keluarga memiliki alur yang lebih sederhana dan dibatasi: wali membuat profil anak, memilih kelompok usia, menyetujui pemrosesan data dan fitur yang diaktifkan, lalu anak menggunakan Reader/audio/pembelajaran yang diizinkan. Mode Anak tidak membuka fitur sosial, pembelian mandiri, atau seluruh kemampuan blocker secara otomatis.

Pengguna tetap dapat membaca Al-Qur'an kapan saja tanpa menjadikan setiap aktivitas sebagai tugas berhadiah.
## 6. App blocker dan kemampuan Android

### 6.1 Katalog aplikasi target

Pemilik produk menyetujui pendekatan katalog aplikasi yang didukung sebagai baseline V1. Produk tidak menjanjikan pemindaian atau pemilihan setiap aplikasi terpasang pada perangkat.

Kategori MVP yang disetujui dan dibatasi:

- **Game**;
- **Media Sosial**;
- **Hiburan**, termasuk layanan video/musik streaming dan aplikasi konsumsi hiburan lain yang dikurasi.

Tidak ada kategori keempat di dalam cakupan blocker MVP. Kategori lain hanya dapat dipertimbangkan setelah MVP melalui perubahan ruang lingkup yang disetujui Product Owner, disertai analisis package visibility, perilaku Android, privasi, dan kebijakan toko.

Katalog dapat berisi nama aplikasi, ikon, kategori, package identifier, negara/region yang relevan, versi dukungan, status kompatibilitas, dan versi katalog. Kategori merupakan metadata kurasi produk; Android tidak mengklasifikasikan seluruh package terpasang secara otomatis menjadi Game, Media Sosial, atau Hiburan. Pengguna hanya boleh memilih target yang benar-benar didukung oleh perangkat dan versi aplikasi.

**Batas kebijakan:** `QUERY_ALL_PACKAGES` tidak menjadi ketergantungan baseline V1. Google Play memperlakukan inventaris aplikasi terpasang sebagai informasi pribadi/sensitif dan membatasi izin luas tersebut pada penggunaan yang memenuhi syarat. Implementasi harus mengutamakan visibilitas paket yang lebih sempit, misalnya deklarasi package yang diketahui/didukung. Pengajuan izin luas hanya dapat dipertimbangkan melalui review kebijakan terpisah dan tidak boleh diasumsikan akan disetujui. [R02]

### 6.2 Platform dan pendekatan teknis

- Android menjadi platform pertama.
- Flutter digunakan untuk antarmuka, alur akun, Quran Reader, paywall, dan fitur lintas modul.
- Kotlin digunakan untuk kemampuan Android native yang membutuhkan integrasi OS, termasuk kandidat Blocker Engine, pengelolaan izin, status layanan, dan media background.
- **Kandidat utama proof of concept:** AccessibilityService dengan event dan aturan sempit yang secara eksplisit dipilih pengguna.
- **Mekanisme pendukung:** UsageStatsManager untuk pemeriksaan/diagnostik penggunaan aplikasi sesuai izin pengguna.
- Pendekatan final belum dianggap disetujui untuk produksi sebelum lolos proof of concept, uji perangkat, dan review kebijakan Google Play.

AccessibilityService memiliki persyaratan deklarasi, pengungkapan yang jelas, persetujuan aktif pengguna, serta batas penggunaan. Quran App Blocker bukan alat aksesibilitas untuk disabilitas dan tidak boleh mengklaim `isAccessibilityTool=true`. Service tidak boleh menghalangi pengguna untuk menonaktifkan layanan atau menghapus aplikasi, menghindari kontrol keamanan Android, atau menjalankan tindakan otonom yang melampaui aturan yang dipahami pengguna. [R03][R04]

### 6.3 Versi Android

- **Rekomendasi minimum teknis awal:** Android API 24 (Android 7.0), mengikuti baseline Flutter dan plugin pembelian Google Play yang diteliti pada 13 Desember 2026. Nilai ini tetap harus diuji terhadap seluruh dependensi, Blocker Engine, dan runtime AI sebelum dikunci pada build produksi. [R05][R06]
- **Target API untuk rilis Google Play:** API 36 atau lebih tinggi untuk aplikasi baru dan update yang dikirim mulai 31 Agustus 2026, berdasarkan persyaratan Google Play pada tanggal dokumen ini. Target API berbeda dari minimum SDK. [R01]
- Matriks uji perangkat harus meliputi versi Android minimum, beberapa versi modern, dan variasi OEM/battery management.

### 6.4 Status blocker dan pemulihan

Status blocker harus mencerminkan keadaan sebenarnya:

- `BLOCKING`: layanan dan izin yang diperlukan aktif, target didukung, dan aturan berjalan;
- `OFF`: pengguna mematikan blocker atau belum mengaktifkannya;
- `DEGRADED`: layanan/izin terganggu atau kemampuan tidak dapat dijamin;
- `UNSUPPORTED`: target atau perangkat tidak didukung.

**Fail-open policy:** ketika status tidak dapat dipastikan, layanan berhenti, izin dicabut, perangkat tidak mendukung mekanisme, Premium tidak aktif, atau validasi entitlement offline melewati batas yang ditetapkan, pembatasan dilepas dan aplikasi target kembali dapat digunakan secara normal. Aplikasi tidak boleh membuat pengguna terjebak.

**Emergency Access:** tersedia kontrol Emergency / Disable Blocker yang selalu dapat diakses tanpa Premium, tanpa pembayaran, dan tanpa menyelesaikan aktivitas Al-Qur'an. Tombol ini tidak boleh dikunci atau disembunyikan.

### 6.5 Katalog dan dukungan aplikasi

Katalog MVP hanya berisi Game, Media Sosial, dan Hiburan. Metadata katalog untuk package yang sudah dideklarasikan dapat diperbarui dari backend. Penambahan package baru yang belum dideklarasikan harus melalui kurasi, pembaruan manifest `<queries>`, rilis aplikasi, dan regression test; pembaruan backend saja tidak cukup. Jika target tidak didukung atau status instalasinya tidak dapat dipastikan, UI harus menyatakannya dengan jelas. Katalog tidak mengunggah inventaris aplikasi lengkap pengguna ke backend.

## 7. Aktivitas Al-Qur'an dan pemeriksaan AI

### 7.1 Tilawah

Pengguna membaca ayat atau surah dengan target yang dapat dipilih atau mengikuti pengaturan tersimpan. Mode suara dapat menggunakan engine lokal untuk mengenali posisi bacaan dan mendeteksi kesalahan dasar yang termasuk kemampuan model yang telah diuji.

### 7.2 Tes hafalan / tasmi'

Pengguna menyetorkan hafalan dari surah atau rentang ayat yang dipilih atau dipersiapkan sebelumnya. AI membantu memeriksa kecocokan ayat/urutan dan kesalahan hafalan dasar, seperti kata salah, terlewat, berlebih, atau bagian yang dilompati, hanya apabila kemampuan tersebut telah divalidasi.

### 7.3 Membaca manual atau senyap

Pengguna boleh membaca tanpa merekam suara. Mode ini menggunakan konfirmasi mandiri (`SELF_CONFIRMED`). Karena pengguna menetapkan sendiri aktivitasnya dan menyetujui model reward, konfirmasi mandiri dapat memenuhi aturan reward yang dipilih, tetapi tidak boleh diberi label `AI_VERIFIED`.

### 7.4 Status hasil AI

Hasil sesi disimpan dengan status yang jelas:

| Status | Makna | Tindakan |
|---|---|---|
| `PASSED` | Kriteria aktivitas terpenuhi menurut engine dan aturan yang divalidasi. | Reward dapat diberikan. |
| `RETRY` | Ada indikasi kesalahan yang cukup jelas atau sesi perlu diulang. | Pengguna dapat mengulang. |
| `UNCERTAIN` | Audio, noise, model, atau alignment belum meyakinkan. | Pengguna dapat mengulang atau memilih konfirmasi mandiri bila aturan mengizinkan. |
| `SELF_CONFIRMED` | Pengguna menyatakan telah membaca manual/senyap. | Reward dapat diberikan sesuai pilihan dan aturan yang ditampilkan. |

Gangguan teknis atau hasil yang tidak pasti tidak boleh otomatis diperlakukan sebagai bacaan salah.

### 7.5 Rekomendasi model AI awal

Riset awal menemukan dua kandidat untuk proof of concept:

| Kandidat | Temuan awal | Peran yang disarankan |
|---|---|---|
| **Tilawa v2 Lite** | Model sekitar 25 MB; kode MIT dan weights CC BY 4.0 dengan atribusi; fokus mengikuti bacaan dan mendeteksi kesalahan hafalan; dukungan yang dinyatakan saat ini adalah Hafs; belum menilai tajwid. | Kandidat PoC pertama karena ukuran kecil dan fokus pada hafalan/tilawah. Kinerja perangkat Android nyata harus diuji. [R11] |
| **quran-asr-small** | Model sekitar 36 MB int8 ONNX; model card mencantumkan lisensi MIT, penggunaan offline, serta dukungan Hafs dan Warsh; hasil benchmark yang dicantumkan adalah laporan pengembang/model card. | Kandidat pembanding, terutama untuk dukungan qira'at dan integrasi ONNX. Periksa lisensi data pelatihan dan dependensi. [R12] |

Pilihan produksi belum final. Ukuran file model bukan ukuran total RAM saat inferensi. Pengujian harus mengukur waktu respons, konsumsi RAM, baterai, suhu, akurasi pada ponsel kelas rendah, noise, suara pengguna nyata, serta false positive/false negative.

Tilawa v2 Lite menjadi rekomendasi awal untuk PoC, bukan klaim bahwa model sudah terbukti berjalan baik pada semua ponsel. Angka akurasi yang dipublikasikan pengembang bukan sertifikasi independen. Versi V1.0 AI dibatasi pada riwayat bacaan yang didukung model (rekomendasi awal: Hafs). Dukungan riwayat lain baru ditambahkan setelah validasi tersendiri.

### 7.6 Batas AI dan tata kelola

- AI adalah pemeriksa otomatis untuk sesi, bukan guru, ustaz, qari, otoritas agama, atau pemberi sertifikasi.
- AI tidak mengklaim menilai seluruh tajwid, makhraj, kualitas suara, atau seluruh ragam qira'at.
- Audio diproses di perangkat; audio mentah, transkrip, aliran fonem, dan rekaman bacaan tidak dikirim ke backend dan tidak disimpan secara default.
- Pemilik produk memilih AI sebagai pemeriksa sesi. Namun, sebelum rilis, model dan threshold wajib diuji terhadap dataset evaluasi yang disiapkan/ditinjau oleh orang yang kompeten dalam Al-Qur'an. Validasi ini adalah quality assurance produk, bukan pemeriksaan manual setiap sesi pengguna.
- Model, SDK, weights, data, tokenizer, dan referensi ayat harus mempunyai catatan lisensi dan versi yang terpisah.

## 8. Quran Reward — akses aplikasi target

### 8.1 Jenis reward

Reward hanya berupa **durasi akses ke aplikasi target**. Gift Premium bukan reward tugas sosial pada baseline MVP.

### 8.2 Pengaturan reward

- Pengguna menentukan durasi reward yang diperoleh dari aktivitas yang diselesaikan.
- Satu aktivitas dapat memberikan akses kepada beberapa aplikasi target sekaligus.
- Seluruh aplikasi target memakai satu saldo waktu reward bersama.
- Batas grant adalah **maksimum 30 menit untuk satu aktivitas yang sah**.
- Pengguna dapat memilih target dan durasi sesuai konfigurasi produk; aplikasi harus menjelaskan berapa reward yang akan diberikan sebelum sesi dimulai bila kapasitas saldo membatasi grant.

### 8.3 Saldo waktu bersama

`Reward Time Balance` menjadi satu wallet bersama untuk seluruh aplikasi target.
