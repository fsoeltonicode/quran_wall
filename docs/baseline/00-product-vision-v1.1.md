# QURAN APP BLOCKER
## 00 — PRODUCT VISION

**Versi dokumen:** 1.1  
**Tanggal:** 15 Desember 2026  
**Status:** Baseline resmi Product Vision v1.1 — sumber keputusan produk terkini dengan persetujuan Product Owner untuk prioritas PoC Tilawa v3 Lite  
**Jenis dokumen:** Visi produk, prinsip ruang lingkup, dan baseline keputusan  
**Dokumen acuan resmi:** `docs/baseline/00-product-vision-v1.1.md`  
**Dokumen berikutnya:** `docs/baseline/01-technical-feasibility-v1.1.md`, PRD, SRS, UX specification, dan technical architecture

> **Catatan status keputusan**  
> Dokumen ini merupakan baseline resmi Product Vision Quran App Blocker versi 1.1 dan menjadi acuan utama untuk dokumen turunan. Versi 1.1 mempertahankan keputusan produk v1.0 terkait harga, ruang lingkup, Mode Keluarga, Quran Reward, strategi Indonesia-first, dan refund; perubahan produk yang disetujui dalam revisi ini adalah prioritas kandidat PoC AI on-device menjadi Tilawa v3 Lite. Golden Quran Tasmee Engine dipertahankan sebagai pembanding Android-native dan quran-asr-small sebagai baseline ASR/transkripsi. Tilawa v2 Lite tidak lagi menjadi kandidat utama aktif. Tidak ada model yang dinyatakan siap produksi. Keputusan desain usia bukan penetapan hukum bahwa seluruh fitur aman untuk anak; klasifikasi risiko dan persetujuan wali tetap menjadi gerbang rilis. Setiap butir dibedakan menjadi: **Baseline produk** (keputusan yang menjadi acuan), **Rekomendasi teknis** (cara implementasi yang harus dibuktikan), dan **Gerbang kepatuhan / belum final**. Dokumen ini tidak menjamin persetujuan Google Play atau kompatibilitas seluruh perangkat.

---

## Baseline produk versi 1.1

Versi 1.1 mempertahankan seluruh baseline produk versi 1.0 kecuali perubahan prioritas PoC AI yang dicatat secara eksplisit di bawah. Ketentuan berikut menjadi dasar pengembangan dan validasi produk:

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
- Tilawa v3 Lite menjadi kandidat utama PoC AI on-device untuk recitation tracking/mismatch hafalan dasar. Golden Quran Tasmee Engine menjadi pembanding Android-native; Abdou quran-asr-small menjadi baseline ASR/transkripsi saja. Tilawa v2 Lite tidak lagi menjadi kandidat utama aktif. Belum ada model produksi sebelum evaluasi independen pada perangkat sasaran.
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

### 7.5 Rekomendasi model AI dan keputusan PoC

**Keputusan Product Owner untuk Product Vision v1.1:** Tilawa v3 Lite menjadi kandidat utama PoC on-device. Keputusan ini menetapkan prioritas pengujian, bukan persetujuan model produksi. Golden Quran Tasmee Engine menjadi comparator Android-native. Abdou quran-asr-small hanya menjadi ASR/transcription baseline, bukan penilai tajwid. Tilawa v2 Lite adalah kandidat dari versi 1.0 yang telah digantikan untuk prioritas PoC aktif.

| Kandidat | Temuan publik (klaim pengembang/model card) | Peran dan batas |
|---|---|---|
| **Tilawa v3 Lite** | Model card menyebut Lite sekitar 24,87 MB (Full 68,11 MB), 388 held-out learner clips, precision 98,3%, recall 82,9%, phone PER 16,06%, dan qdat-bench PER 2,68%. Kode SDK MIT; weights CC BY 4.0 dengan atribusi. [R23][R24] | **Kandidat utama PoC.** Scope yang dilaporkan adalah Hafs; suara anak belum dievaluasi dan hadr cepat di luar cakupan yang dilaporkan. Harus diuji pada perangkat Android sasaran. Tidak menilai keseluruhan tajwid dan tidak menjadi otoritas agama. |
| **Golden Quran Tasmee Engine** | Repository melaporkan weights sekitar 24,6 MB, engine sekitar 0,1 MB, PER 0,92% studio, 1,04% noisy three-ayah, 3,31% ordinary-user recordings; 78,3% planted mistakes caught dan 2,0% correct recitations memiliki minimal satu marked word. Kode Unlicense; weights CC BY-SA 4.0; token/span turunan Tanzil memiliki kewajiban CC BY 3.0 terpisah. [R25] | **Pembanding Android-native.** Uji integrasi C11/JNI, ABI, maintenance, memory/performance, provenance, atribusi/training-data credits, serta konsekuensi share-alike untuk weights yang dimodifikasi/retrained. Cakupan Hafs; dukungan tajwid rinci dan suara anak terbatas/tidak setara. |
| **Abdou quran-asr-small** | Model card menyebut 33M parameter, sekitar 36 MB int8 ONNX, overall WER/CER 4,49/2,17 dan phone-subset WER/CER 10,45/2,84. Model card mencantumkan MIT; dataset pelatihan memiliki terms terpisah. [R12] | **ASR/transcription baseline saja.** Bukan standalone tajweed grader, bukan full recitation scorer, dan bukan bukti final aktivitas yang berhak atas reward. |

Semua angka adalah laporan pengembang/model card dan belum direproduksi secara independen oleh Quran Wall. Angka PER/WER/CER dari dataset dan tugas berbeda tidak boleh dibandingkan sebagai satu ranking.

**Kriteria keputusan lanjutan:**
- Tilawa v3 Lite diuji pertama sebagai kandidat utama sesuai keputusan Product Owner.
- Golden Quran diuji sebagai comparator yang terpisah, khususnya integrasi Android-native dan lisensi CC BY-SA.
- quran-asr-small dipakai untuk mengukur baseline recognition/transcription, bukan dipakai untuk menyimpulkan tajwid.
- Lakukan blind speaker-disjoint benchmark dengan label yang ditinjau reviewer Quran yang kompeten, data leakage check, false-positive/false-negative, confidence calibration, dan profiling perangkat fisik termasuk low-end.
- Suara anak memerlukan dataset, izin, privacy basis, dan evaluasi tersendiri. Jangan mengasumsikan performa dewasa berlaku untuk anak.
- Tidak ada model produksi yang dipilih sampai quality benchmark, domain review, lisensi seluruh komponen, dan uji perangkat lulus.

Pilihan ini tidak mengubah ruang lingkup AI: bantuan pemeriksaan kecocokan ayat/urutan dan kesalahan hafalan dasar sesuai kemampuan teruji; bukan penilaian menyeluruh tajwid, makhraj, kualitas suara, atau otoritas agama.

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

1. Setiap penyelesaian yang sah menambahkan durasi ke saldo, dengan maksimum saldo **120 menit**.
2. Saldo tidak kedaluwarsa. Waktu reward yang sudah diperoleh tidak hangus hanya karena tidak digunakan.
3. Semua aplikasi target menggunakan saldo yang sama.
4. Timer hanya mengurangi saldo ketika salah satu aplikasi target sedang aktif di foreground. Saat lebih dari satu target aktif dalam multi-window, saldo hanya dikurangi satu kali.
5. Ketika pengguna keluar dari aplikasi target, saldo tidak berkurang.
6. Ketika saldo habis, pembatasan diterapkan kembali sejauh mekanisme Android mendukungnya.
7. Jika saldo mendekati maksimum, pengguna diberi tahu sebelum aktivitas. Jika kapasitas tersisa kurang dari grant yang dipilih, sistem hanya memberi sisa kapasitas yang tersedia setelah menampilkan jumlah tersebut; tidak boleh menghilangkan reward secara diam-diam.
8. Ketika saldo mencapai 120 menit, pengguna tetap dapat membaca/berlatih, tetapi grant tambahan ditahan sampai saldo terpakai dan ruang tersedia.

### 8.4 Reward offline dan sinkronisasi

Reward offline **diizinkan** dengan syarat entitlement Premium offline masih valid.

- Aktivitas yang memenuhi syarat dapat menghasilkan grant secara lokal; grant langsung dapat digunakan tanpa menunggu koneksi.
- Setiap grant/penggunaan lokal dicatat pada ledger lokal dengan ID unik dan status `PENDING_SYNC`.
- Satu akun hanya boleh memiliki satu perangkat aktif offline untuk wallet reward pada MVP. Perpindahan perangkat untuk penggunaan offline memerlukan sinkronisasi/pelepasan lease sebelumnya atau menunggu lease berakhir.
- Offline lease diterbitkan server, terikat pada akun dan instalasi/perangkat, memiliki masa berlaku maksimum **24 jam**, dan memuat konteks saldo/revision yang diperlukan untuk mencegah replay dan double-spend.
- Setelah online, client mengirim outbox secara idempotent. Server merekonsiliasi event, menolak duplikasi, dan memperbarui ledger resmi. Server tetap menjadi sumber kebenaran akhir untuk transaksi lintas perangkat.
- Jika offline lease/entitlement melewati 24 jam tanpa verifikasi ulang, app blocker wajib fail-open. Saldo dan transaksi pending dipertahankan; pembatasan tidak boleh tetap aktif dengan status Premium yang tidak dapat diverifikasi.
- Jam dinding perangkat tidak boleh menjadi satu-satunya sumber pengukuran durasi. Timer menggunakan waktu monotonic dan penanganan reboot yang konservatif.
- Audio mentah dan transkrip bacaan tidak disertakan dalam event sinkronisasi reward. Backend hanya menerima metadata minimal yang diperlukan untuk ledger, audit, dan anti-abuse.

### 8.5 Keabsahan reward

- Reward diberikan satu kali untuk satu penyelesaian yang sah; event teknis berulang tidak boleh menggandakan reward.
- `AI_VERIFIED` dan `SELF_CONFIRMED` dibedakan pada catatan internal.
- Hasil `UNCERTAIN` tidak otomatis memberikan atau menggagalkan reward; pengguna dapat mengulang atau memilih jalur konfirmasi mandiri bila diaktifkan.
- Status aktivitas dan status ledger adalah dua hal berbeda. Contoh status aktivitas: `PASSED`, `RETRY`, `UNCERTAIN`, `SELF_CONFIRMED`. Contoh status ledger: `PENDING_SYNC`, `CONFIRMED`, `REJECTED`.
- Tidak ada reward karena error engine atau sesi yang belum difinalisasi.
- Saldo, aplikasi yang memperoleh akses, grant pending, dan sisa durasi harus dapat dilihat pengguna.
## 9. Pengalaman membaca Al-Qur'an, konten, dan audio

### 9.1 Teks dan sumber mushaf

Rekomendasi sumber awal untuk dievaluasi adalah **Tanzil Quran Text – Uthmani**. Lisensi Tanzil menyatakan teks dapat digunakan dalam website atau aplikasi apabila sumber dinyatakan dan tautan ke Tanzil disediakan; teks harus disalin verbatim dan tidak boleh diubah. Pemberitahuan hak cipta/lisensi harus disertakan. [R13]

Pemilik produk menginginkan pilihan jenis tulisan Arab yang luas. Implementasinya harus membedakan jenis font/tampilan dari perbedaan edisi/riwayat teks. Setiap varian harus mempunyai sumber, identitas edisi, validasi, dan hak penggunaan yang jelas. Tidak boleh mengubah teks kanonik demi menyesuaikan font.

### 9.2 Terjemahan

- Bahasa terjemahan terpisah dari bahasa UI.
- Pengguna dapat memilih satu atau beberapa terjemahan yang tersedia.
- Pengguna dapat menampilkan Arab saja, terjemahan saja, atau keduanya.
- Susunan terjemahan dapat vertikal atau berdampingan sesuai ukuran layar.
- Terjemahan hanya ditambahkan setelah penerbit/penerjemah, edisi, hak penggunaan komersial, hak distribusi offline, dan atribusi diverifikasi.
- API gratis tidak otomatis berarti terjemahan boleh dimasukkan ke aplikasi berlangganan. Hak setiap terjemahan harus diperiksa secara terpisah.

### 9.3 Bahasa antarmuka

- Pada penggunaan pertama, aplikasi mengikuti bahasa perangkat bila tersedia.
- Pengguna dapat mengganti bahasa secara manual kapan saja dan pilihan disimpan.
- Jika bahasa perangkat belum tersedia, pengguna memilih bahasa fallback.
- Tidak ada batas maksimum tetap untuk jumlah bahasa.
- Bahasa yang dirilis harus melewati pemeriksaan kualitas UI, lokalisasi, format tanggal/angka, dan pengalaman RTL bila relevan.

### 9.4 Jenis tulisan dan tampilan

- Menyediakan beberapa jenis tulisan/font Arab yang telah diuji dan dilisensikan.
- Pilihan awal ditampilkan saat pengguna pertama kali membuka Quran Reader dan dapat diubah kapan saja.
- Ukuran teks Arab dan terjemahan dapat diatur terpisah.
- Jarak antarbaris tersedia dalam pilihan rapat, sedang, dan renggang.
- Mode terang/gelap mengikuti pengaturan perangkat secara default, dengan pilihan manual yang disimpan.

### 9.5 Progres, bookmark, dan offline

- Posisi terakhir membaca (surah dan ayat) disimpan otomatis.
- Pengguna dapat membuat beberapa bookmark.
- Progres dan bookmark disinkronkan antarperangkat dengan akun yang sama sejak awal.
- Pengguna tetap dapat membaca, membuat bookmark, dan menyimpan progres tanpa koneksi; perubahan disinkronkan ketika online kembali.
- Konflik sinkronisasi harus ditangani dengan aturan per jenis data: bookmark digabung berdasarkan ID unik; preferensi menggunakan revisi/timestamp; progres bacaan menyimpan posisi terakhir yang dipilih; transaksi, gift, dan tugas sosial mengikuti status backend.

### 9.6 Audio murottal

- Pengguna dapat memilih qari dan surah dari katalog yang hak komersialnya telah diverifikasi.
- Audio dapat di-streaming dan diunduh untuk pemutaran offline.
- Pengguna dapat mengunduh per surah atau seluruh koleksi yang tersedia.
- Pemutar mendukung pengulangan satu ayat atau rentang ayat, pengaturan jumlah pengulangan, kecepatan 0,5× sampai 2×, playlist bawaan dan playlist sendiri, serta pemutaran background dengan kontrol layar kunci/notifikasi.
- Kualitas audio dapat dipilih rendah, sedang, atau tinggi.
- Pengguna mengatur batas penyimpanan dan penghapusan otomatis. Unduhan dapat dibatasi ke Wi-Fi atau menggunakan data seluler.
- Pengguna boleh menggunakan audio lokal miliknya untuk pemutaran pribadi, tetapi tidak boleh mengunggah atau mendistribusikan ulang audio tersebut melalui layanan tanpa hak yang sesuai.

### 9.7 Kebijakan lisensi konten

Sumber teks, terjemahan, font, audio qari, metadata, dan model AI mempunyai hak penggunaan yang berbeda. Catatan lisensi harus disimpan per aset: sumber/pemegang hak, versi, wilayah, tujuan komersial, izin offline/caching, atribusi, masa berlaku, batas distribusi, dan mekanisme takedown.

Tanzil adalah kandidat teks awal karena terms-nya eksplisit memperbolehkan penggunaan aplikasi dengan atribusi dan tanpa perubahan teks. AlQuran.cloud dapat menjadi sumber/aggregator untuk evaluasi konten; namun terms menyatakan hak cipta terjemahan dan recitation tetap pada pemegang hak, dan reciter dapat meminta penghapusan dari produk komersial. Karena itu, audio qari tidak dianggap cleared hanya karena URL tersedia secara gratis. [R13][R14]

## 10. Fitur sosial: saling menguatkan

Fitur sosial tetap bagian dari visi MVP, bukan dihapus. Namun, aksesnya bergantung pada kelompok usia, klasifikasi risiko, kebijakan toko, dan ketersediaan moderasi. Rilis fitur sosial kepada pengguna anak tidak otomatis diizinkan hanya karena pengguna telah memiliki akun.

### 10.1 Koneksi antar pengguna

- Pengguna dewasa harus terhubung sebelum saling mengirim tugas.
- Koneksi dapat dimulai melalui pencarian username, tautan undangan, atau QR code.
- Jumlah koneksi tidak dibatasi di tingkat produk, tetapi tunduk pada rate limit dan perlindungan anti-spam.
- Pencarian dan koneksi sosial tidak tersedia di Mode Anak dan dinonaktifkan untuk pengguna di bawah 16 tahun dalam rancangan awal.

### 10.2 Pengiriman dan penerimaan tugas

- Pemberi tugas menentukan aktivitas, target, tenggat, dan mengusulkan reward akses aplikasi.
- Penerima dapat menerima atau menolak; isi tugas tidak dapat diubah penerima.
- Tenggat mulai dihitung setelah penerima menerima tugas.
- Reward yang diusulkan tidak berlaku tanpa persetujuan penerima.
- Pengguna dapat memiliki beberapa tugas aktif.
- Tugas dapat dibatalkan oleh pemberi sebelum selesai.
- Tugas yang melewati tenggat tetap dapat diselesaikan; penyelesaian terlambat memperoleh reward sesuai kesepakatan.
- Status yang ditampilkan meliputi menunggu, diterima, sedang dikerjakan, selesai, ditolak, terlambat, selesai terlambat, dan dibatalkan.

### 10.3 Batas pengiriman dan pengingat

- Rekomendasi batas awal: maksimal **10 tugas keluar per pengguna per hari**. Nilai ini dapat diubah melalui konfigurasi produk.
- Pengingat tugas dapat diatur pengguna agar tidak menjadi paksaan.
- Pengguna dapat menjeda permintaan tugas masuk.
- Saat koneksi diputus, pengguna memilih apakah tugas berjalan dilanjutkan atau dihentikan.

### 10.4 Privasi aktivitas sosial

Pemberi tugas hanya melihat status tugas, bukan detail bacaan, isi audio, transkrip, persentase progres, kesalahan AI, atau bukti pribadi penerima.

### 10.5 Moderasi, keselamatan, dan batas usia

Tugas yang dibuat pengguna dan ditampilkan kepada pengguna lain diperlakukan secara konservatif sebagai UGC sampai review kebijakan menyatakan lain. Product Vision tidak menganggap fitur koneksi teman/tugas otomatis bebas dari klasifikasi layanan jejaring/media sosial. Permenkomdigi No. 9 Tahun 2026 mengatur profil risiko layanan jejaring/media sosial dan batasan usia; penilaian mandiri dan review hukum wajib dilakukan terhadap bentuk interaksi aktual Quran App Blocker. [R17][R19]

Rancangan awal:

- Tidak ada chat bebas atau feed publik.
- Fitur sosial dinonaktifkan untuk anak di bawah 16 tahun.
- Pengguna usia 16–17 hanya dapat mengakses fungsi sosial apabila persetujuan wali, klasifikasi risiko, kontrol moderasi, serta kebijakan toko/hukum mengizinkan.
- Mode Anak tidak memiliki pencarian pengguna, undangan, koneksi, tugas lintas akun, atau konten buatan pengguna.
- Terms/user policy, definisi perilaku terlarang, moderasi, pelaporan tugas/pengguna, dan pemblokiran pengguna untuk pola interaksi 1:1 menjadi gerbang rilis sesuai kewajiban platform.
- Jika penilaian hukum/platform menyatakan fitur sosial tidak boleh dijalankan pada usia atau wilayah tertentu, fitur tersebut harus dinonaktifkan atau negara/kelompok usia tidak diaktifkan. Kebijakan tidak boleh diakali melalui sekadar perubahan label.

### 10.6 Status rilis sosial

Fitur sosial tetap masuk arah MVP, tetapi **tidak boleh dirilis sebelum** legal/policy assessment, Terms, moderation workflow, report/block, rate limit, audit, dan child-safety gating lulus. Jika belum siap, rilis awal Indonesia dapat menahan fitur sosial tanpa mengubah keberadaan fitur tersebut dalam visi produk.
## 11. Model bisnis, trial, Premium, dan langganan

### 11.1 Model bisnis

Model bisnis utama adalah **free trial 3 hari untuk pengguna baru yang memenuhi syarat, lalu langganan Premium berbayar**. Tidak ada free tier permanen untuk Mode Reguler pada baseline produk.

- Login akun wajib untuk layanan inti.
- Trial 3 hari ditujukan untuk pengguna baru yang memenuhi syarat penawaran Google Play; kelayakan bergantung pada akun, produk, dan offer yang tersedia.
- Paket awal: **Premium Monthly** dan **Premium Yearly**.
- **Harga awal Indonesia:** Monthly **Rp59.000**; Yearly **Rp499.000**.
- **Referensi harga global untuk perencanaan ekspansi:** Monthly **USD 3,99**; Yearly **USD 34,99**. Ini bukan harga hardcoded untuk semua negara. Harga setiap negara dikonfigurasi dan dibaca dari katalog Google Play.
- Harga Yearly Rp499.000 setara sekitar Rp41.583 per bulan dan sekitar 29,5% lebih rendah dibanding 12 pembayaran Monthly Rp59.000. Angka ini adalah positioning awal dan akan dievaluasi berdasarkan data konversi, renewal, churn, biaya, dan hasil pasar.
- Harga lokal dapat disesuaikan per negara mengikuti konfigurasi Google Play, pajak, perilaku pasar, dan daya beli. Harga yang ditampilkan harus sama dengan offer toko; jangan meng-hardcode nominal transaksi.
- Semua fitur inti Mode Reguler termasuk Premium. Jalur keselamatan, bantuan, pengelolaan akun/privasi, restore purchase, dan pengelolaan langganan tetap dapat diakses tanpa Premium.
- Pembelian untuk profil anak dilakukan oleh akun wali; profil anak tidak melakukan pembelian mandiri.
- Tidak ada iklan atau pembelian lifetime pada baseline.

### 11.2 Pembayaran dan verifikasi

- Jalur pembayaran Android: Google Play Billing langsung.
- RevenueCat dan Creem tidak digunakan pada baseline untuk pembelian dalam aplikasi Android.
- Aplikasi mengambil harga/offer langsung dari Google Play.
- Backend memverifikasi purchase token melalui Google Play Developer API dan menerima perubahan status melalui RTDN.
- Backend menyimpan purchase, subscription state, masa aktif, acknowledgement, event, dan audit secara idempotent.
- Pembelian `PENDING` tidak memberikan Premium.
- Versi Billing Library/Flutter plugin dikunci setelah compatibility spike pada saat coding; versi yang ditemukan dalam audit 15 Desember 2026 perlu diverifikasi ulang sebelum implementasi.

### 11.3 Status entitlement dan pembayaran

| Kondisi Google Play | Akses Premium yang diharapkan |
|---|---|
| Trial masih aktif dan terverifikasi | Aktif |
| Pembelian awal berstatus pending | Belum aktif |
| Subscription aktif dan dibayar | Aktif |
| Pengguna membatalkan auto-renew tetapi periode masih dibayar | Aktif sampai akhir periode |
| Grace period yang diakui Play | Aktif selama status tersebut berlaku |
| Account hold | Tidak aktif |
| Expired | Tidak aktif |
| Refund/revoke terverifikasi | Dicabut sesuai status transaksi dan kebijakan Play |

Server/backend dan Google Play menjadi sumber kebenaran entitlement; client hanya menampilkan status yang telah diverifikasi.

### 11.4 Akses offline

Status entitlement terakhir yang telah diverifikasi dapat digunakan offline maksimal **24 jam**. Offline lease terikat pada akun dan instalasi/perangkat. Setelah 24 jam tanpa verifikasi baru, app blocker masuk fail-open dan seluruh aplikasi target dilepas. Reader/audio offline dapat tetap mengikuti hak konten dan cache yang sah, tetapi blocker tidak boleh terus menahan aplikasi target ketika entitlement tidak dapat diverifikasi. Emergency Access selalu tersedia.

### 11.5 Trial berakhir atau Premium tidak aktif

Jika trial berakhir tanpa pembayaran, subscription expired, atau akses dicabut melalui refund/revoke yang terverifikasi, fitur Premium terkunci sampai entitlement aktif kembali. Pembatasan aplikasi target harus dilepas agar pengguna tidak terjebak. Pembatalan auto-renew tidak langsung menghilangkan akses selama periode yang sudah dibayar.

### 11.6 Pembatalan dan kebijakan refund

- Quran App Blocker tidak menawarkan **refund sukarela/discretionary refund** hanya karena pengguna berubah pikiran setelah pembelian.
- Pengguna tetap dapat membatalkan perpanjangan otomatis kapan saja melalui mekanisme Google Play. Pembatalan menghentikan tagihan berikutnya; umumnya akses tetap berjalan hingga akhir periode berbayar.
- Kebijakan refund, partial refund, atau revoke yang diproses Google Play, chargeback, transaksi ganda, transaksi gagal dipenuhi, dan kewajiban hukum/consumer protection tetap harus ditangani.
- Refund/revoke yang sah harus memperbarui entitlement dan gift ledger secara idempotent serta menyimpan audit.
- Teks kebijakan di aplikasi dan toko harus menjelaskan pembatalan tidak sama dengan refund serta tidak boleh mengurangi hak yang diwajibkan hukum/negara.
- Kebijakan yang sama berlaku untuk Gift Premium dengan pengecualian yang diwajibkan platform atau hukum. Kode yang sudah ditebus tidak dapat dijanjikan sebagai “tidak pernah bisa direfund” dalam keadaan apa pun.
## 12. Gift Premium dan Bulk Gift

### 12.1 Model hadiah

Pengguna terdaftar dapat membeli masa Premium untuk diberikan kepada orang lain melalui kode atau tautan. Gift Premium adalah pembelian masa akses prabayar satu kali, bukan akun bersama. Pembelian hadiah untuk pengguna anak dilakukan oleh wali.

### 12.2 Aturan yang disetujui

- Pembeli memilih durasi hadiah dari katalog durasi yang tersedia.
- Harga per durasi memakai katalog harga regional Google Play dan harus transparan.
- Kode/tautan berlaku **30 hari sejak diterbitkan**; masa berlaku harus terlihat sebelum checkout.
- Kode dibuat dan dikirim setelah pembayaran diverifikasi.
- Masa Premium mulai dihitung ketika hadiah ditukarkan.
- Jika penerima sudah memiliki Premium aktif, hadiah masuk antrean FIFO setelah entitlement aktif/berbayar sesuai aturan ledger.
- Auto-renewal yang dibayar setelah gift masuk antrean memerlukan aturan yang eksplisit di PRD/SRS; backend tidak boleh mengasumsikan prioritas tanpa keputusan.
- Bulk Gift dapat berisi beberapa durasi/item sebagai satu order internal. Checkout multi-product harus lulus validasi Google Play; jika tidak, transaksi dapat diorkestrasi terpisah dan dikorelasikan oleh order internal.
- Kode yang tidak ditebus dalam 30 hari hangus dan tidak otomatis diterbitkan ulang.

### 12.3 Refund dan sengketa

Tidak ada refund sukarela untuk gift hanya karena perubahan pikiran. Namun refund/revoke Google Play, chargeback, transaksi yang gagal dipenuhi, dan hukum konsumen yang berlaku tetap harus ditangani. Efek refund terhadap gift belum ditebus, sudah ditebus tetapi belum aktif, dan sedang aktif harus ditetapkan di PRD/SRS dan diuji.

### 12.4 Pengelolaan gift

Bulk Gift menghasilkan kode/QR unik yang dapat diunduh, dicetak, atau dibagikan. Dashboard admin internal diperlukan sebelum volume gift dan operasi moderasi/dukungan mencapai skala produksi; tahap minimum harus dapat memeriksa order, kode, penukaran, refund/revoke, dan audit.
## 13. Identitas, backend, dan sinkronisasi

### 13.1 Identitas

- Google Sign-In menjadi metode login awal untuk Android.
- UUID akun Quran App Blocker menjadi identitas utama pada backend.
- Saat platform iOS ditambahkan, metode login harus ditinjau terhadap persyaratan Apple; Sign in with Apple dapat diperlukan apabila login pihak ketiga tetap ditawarkan.

### 13.2 Backend

Supabase menjadi backend utama untuk:

- autentikasi dan profil;
- sinkronisasi progres, bookmark, preferensi, dan pengaturan;
- verifikasi pembelian, subscription, dan Premium entitlement;
- Gift Premium dan redemption ledger;
- koneksi sosial, tugas, status, dan notifikasi;
- keamanan, audit, dan operasi.

### 13.3 Sinkronisasi

Sinkronisasi diaktifkan sejak awal. Strategi konflik mengikuti jenis data:

- Bookmark digabung berdasarkan ID unik.
- Preferensi menggunakan versi/timestamp yang eksplisit.
- Progres bacaan menyimpan posisi terakhir dengan metadata perangkat/waktu.
- Tugas sosial mengikuti state machine dan backend sebagai sumber kebenaran.
- Subscription, pembayaran, gift, dan redemption hanya dapat diubah oleh backend yang memverifikasi transaksi.
- Audio yang diunduh dikelola lokal pada setiap perangkat dan tidak disinkronkan sebagai file.

### 13.4 Sumber kebenaran

Backend adalah sumber kebenaran untuk identitas, Premium entitlement, gift, tugas sosial, dan transaksi. Perangkat menjadi sumber penyimpanan lokal untuk cache, audio download, serta hasil pemrosesan suara on-device. Data lokal tidak boleh digunakan untuk memalsukan transaksi atau mengubah entitlement.

## 14. Privasi, retensi data, dan pengguna di bawah umur

### 14.1 Prinsip privasi

- Audio bacaan diproses di perangkat.
- Audio mentah, transkrip, aliran fonem, dan rekaman bacaan tidak dikirim ke backend atau disimpan secara default.
- Inventaris aplikasi terpasang tidak dikirim ke backend untuk analitik atau iklan.
- Pemberi tugas tidak dapat melihat detail bacaan atau bukti pribadi penerima.
- Analitik bisnis tidak mengumpulkan isi ayat, audio, transkrip, daftar aplikasi terpasang, timeline penggunaan aplikasi, atau status blocker sebagai metrik pemasaran.
- Sinkronisasi dijelaskan kepada pengguna dengan persetujuan dan kontrol privasi yang transparan.
- Data anak diminimalkan, dipisahkan menurut kebutuhan, tidak digunakan untuk iklan perilaku, dan diproses dengan persetujuan wali yang dapat dibuktikan.

### 14.2 Target retensi

Target retensi **12 bulan** bukan aturan penghapusan blanket. PRD/Privacy Specification harus menentukan jadwal, dasar hukum, dan titik awal per kategori: log teknis/audit/keamanan; profil/preferensi/progres/bookmark; data sosial; catatan transaksi/gift/refund; backup; dan data yang wajib disimpan berdasarkan hukum.

Rekomendasi awal: log operasional dapat memakai target 12 bulan; data akun/progres/bookmark dipertahankan selama akun aktif sampai diminta dihapus; catatan transaksi dan fraud/security mengikuti kewajiban hukum/otoritas; audio mentah dan transkrip tidak disimpan server-side pada alur normal. Backup dan processor/vendor harus masuk jadwal purge.

### 14.3 Penghapusan akun

Penghapusan akun tersedia dari aplikasi dan melalui web resource publik. Permintaan diteruskan ke sistem utama dan processor/vendor yang relevan. Data yang dipertahankan karena kewajiban hukum, keamanan, fraud, atau catatan finansial harus memiliki dasar, batas waktu, serta penjelasan dalam privacy policy. Penghapusan akun tidak otomatis membatalkan subscription Google Play.

### 14.4 Pengguna anak, persetujuan wali, dan age gating

Batas desain awal untuk fitur anak adalah **3 tahun**, dengan kelompok usia 3–5, 6–9, 10–12, 13–15, dan 16–17. Tidak ada target penggunaan untuk anak di bawah 3 tahun. Pengalaman dan data anak harus dirancang khusus sesuai kelompok usia.

- Anak di bawah 13 tahun hanya diarahkan ke fitur yang khusus dirancang untuk anak dan berprofil risiko rendah, dengan persetujuan orang tua/wali dan pengawasan yang efektif.
- Usia 13–15 hanya dapat memakai fitur berprofil risiko rendah dengan persetujuan wali.
- Usia 16–17 tetap diperlakukan sebagai anak dan memerlukan persetujuan wali untuk akun sesuai ketentuan yang berlaku.
- Mode Anak awal berfokus pada Reader, audio, dan pembelajaran dasar. Tidak ada koneksi sosial, pencarian pengguna, chat, tugas lintas akun, atau pembelian mandiri.
- Fitur AI suara untuk anak hanya diaktifkan setelah model diuji pada dataset anak yang sah, disclosure/consent khusus tersedia, dan pemrosesan lokal terbukti.
- App blocker dan Quran Reward bagi anak memerlukan penilaian risiko dan kontrol wali tambahan; tidak otomatis aktif hanya karena profil anak tersedia.
- Fitur jejaring/tugas sosial untuk anak di bawah 16 tahun dinonaktifkan dalam rancangan awal. Untuk usia 16–17, akses hanya setelah risk assessment, legal review, persetujuan wali, moderasi, serta kebijakan Google Play lulus.
- Metode age assurance, bukti persetujuan, kontrol wali, dan proses sengketa/peninjauan usia ditetapkan melalui PRD, privacy design, dan legal review. Jangan mengumpulkan KTP, biometrik, atau data sensitif lain tanpa kebutuhan hukum/teknis yang jelas.

Permenkomdigi No. 9 Tahun 2026 dan UU PDP menjadi rujukan utama Indonesia. Klasifikasi akhir Quran App Blocker sebagai produk/fitur berisiko tertentu harus didasarkan pada penilaian mandiri dan nasihat hukum, bukan disimpulkan dari nama fitur semata. [R17][R18][R19]
## 15. Pengalaman Indonesia-first, aksesibilitas, dan ekspansi global

- **Pasar peluncuran pertama: Indonesia.** Bahasa UI utama Bahasa Indonesia; pembayaran, dukungan pengguna, Terms, privacy, pajak, lisensi konten, perlindungan anak, dan kebijakan toko disiapkan untuk Indonesia.
- **Ekspansi global: bertahap.** Negara/region tambahan diaktifkan hanya setelah country readiness gate mencakup billing, harga/mata uang, pajak, bahasa, RTL/Arabic QA, hak komersial dan offline konten, hukum/privasi, perlindungan anak, UGC moderation, dukungan pelanggan, dan Play policy.
- Arsitektur sejak awal tetap mendukung locale, currency, time zone, region config, content license region, dan feature availability per negara.
- UI mengikuti bahasa perangkat pada penggunaan pertama jika tersedia; pengguna dapat memilih bahasa lain.
- Bahasa UI dan bahasa terjemahan Al-Qur'an terpisah.
- Layout mendukung teks Arab RTL, ukuran teks yang dapat diatur, tema terang/gelap, dan aksesibilitas.
- Harga subscription dan Gift dibaca dari katalog Google Play per negara/mata uang, tidak di-hardcode.
- Dukungan perangkat ditentukan melalui matriks uji, bukan klaim kompatibilitas universal.
## 16. Batas teknis, kebijakan platform, dan kepercayaan

- App blocker bergantung pada versi OS, OEM, izin, kebijakan Play, dan metode teknis yang lolos uji.
- Tidak ada klaim 100% anti-bypass.
- Tidak ada stealth, anti-uninstall, privilege escalation, atau upaya mengakali kebijakan platform.
- Panggilan darurat, fungsi sistem penting, pengaturan, dan jalur pemulihan tidak boleh dikunci.
- Status `OFF`, `DEGRADED`, dan `UNSUPPORTED` harus terlihat jelas.
- AccessibilityService hanya dapat digunakan setelah review kebijakan, disclosure, dan consent yang sesuai.
- `QUERY_ALL_PACKAGES` tidak menjadi baseline V1.
- Audio bacaan tidak diunggah ke backend untuk alur normal.
- Semua model AI, konten, font, qari, terjemahan, dan aset harus mempunyai sumber, versi, checksum, lisensi, serta catatan atribusi.
- Kapabilitas yang belum terbukti dicatat sebagai risiko/gate, bukan dijanjikan dalam pemasaran.

## 17. Definisi keberhasilan produk

### 17.1 Nilai dan kebiasaan pengguna

- Pengguna dapat menyelesaikan onboarding, login, setup katalog aplikasi target, dan aturan reward tanpa kebingungan.
- Pengguna kembali menjalankan tilawah atau tes hafalan secara konsisten.
- Pengguna dapat melanjutkan target yang telah dipilih.
- Pengguna memahami mengapa dan kapan aplikasi target dibuka atau kembali dibatasi.
- Pengguna dapat membaca, mendengarkan, dan mengelola progres secara online maupun offline.
- Fitur sosial mendukung kebiasaan tanpa membocorkan detail ibadah pribadi.

### 17.2 Kualitas dan keselamatan

- Blocker stabil pada perangkat yang didukung dan fail-open ketika status tidak dapat dipastikan.
- Emergency Access selalu dapat digunakan.
- Reward hanya diberikan satu kali untuk penyelesaian yang sah atau konfirmasi mandiri yang secara eksplisit diizinkan.
- AI berjalan hanya pada perangkat/kondisi yang divalidasi; hasil tidak pasti ditangani secara adil.
- Tidak ada audio bacaan yang dikirim ke backend.
- Perubahan entitlement, pembatalan, masa tenggang, refund, expiry, dan restore diproses konsisten.
- Katalog aplikasi hanya menampilkan target yang benar-benar didukung.

### 17.3 Kesehatan bisnis

- Trial start dan konversi trial ke paid.
- Pelanggan Premium aktif, renewal, retention, cancellation, dan churn.
- Mix Monthly vs Yearly.
- Penukaran Gift Premium dan kinerja Bulk Gift.
- Refund, pembelian pending, kegagalan restore, dan kegagalan verifikasi.
- Gross revenue, pajak, biaya toko, refund, dan net proceeds dilaporkan terpisah; omzet tidak disebut laba.

## 18. Non-goals dan hal yang tidak boleh dijanjikan

Quran App Blocker bukan:

- pengganti guru Al-Qur'an, ustaz, qari, lembaga tahfiz, atau otoritas keagamaan;
- sertifikasi hafalan, tajwid, makhraj, atau seluruh ragam qira'at;
- sistem AI yang selalu benar atau dapat menilai seluruh aspek kualitas bacaan;
- alat pemantauan tersembunyi;
- blocker yang menjamin aplikasi target tidak dapat dibuka dalam segala keadaan;
- sistem yang mengukur bacaan dalam hati;
- alat yang menghalangi panggilan darurat, fungsi sistem penting, pengaturan, atau jalur pemulihan;
- sistem yang mengirimkan rekaman bacaan ke cloud untuk evaluasi;
- katalog universal yang menjamin semua aplikasi di seluruh perangkat dapat diblokir.

Model bisnis baseline tidak mencakup iklan, lifetime purchase, atau pembayaran alternatif di luar Google Play untuk pembelian dalam aplikasi Android.

## 19. Keputusan produk yang telah dikonsolidasikan

| Area | Keputusan yang menjadi acuan | Status |
|---|---|---|
| Platform & cakupan | Android sebagai platform pertama; Indonesia sebagai pasar peluncuran awal; ekspansi global bertahap | Baseline produk |
| Login | Google Sign-In untuk layanan inti Mode Reguler; profil anak melalui alur wali yang disetujui | Baseline + compliance gate |
| Monetisasi | Trial 3 hari untuk pengguna baru yang memenuhi syarat; lalu subscription | Disetujui |
| Paket | Premium Monthly dan Premium Yearly | Disetujui |
| Harga Indonesia | Monthly Rp59.000; Yearly Rp499.000 | Baseline harga awal; dievaluasi setelah data pasar |
| Harga global | Referensi Monthly USD 3,99; Yearly USD 34,99; harga lokal ditetapkan di Google Play per negara | Referensi ekspansi; bukan hardcode |
| Billing | Google Play Billing langsung; tanpa RevenueCat/Creem pada baseline | Disetujui |
| Premium | Fitur inti Mode Reguler Premium; keselamatan/pemulihan/pengelolaan akun tetap dapat diakses | Disetujui |
| Aplikasi target | Katalog blocker MVP hanya Game, Media Sosial, Hiburan | Disetujui |
| `QUERY_ALL_PACKAGES` | Tidak menjadi ketergantungan baseline | Disetujui |
| Blocker engine | AccessibilityService kandidat PoC; UsageStatsManager pendukung; wajib policy review | Perlu PoC/policy gate |
| Fail-open | Lepas pembatasan ketika service/izin/status entitlement gagal dipastikan | Disetujui |
| Offline entitlement | Cache/lease maksimal 24 jam; setelah itu blocker fail-open | Disetujui |
| Emergency | Selalu tersedia tanpa Premium | Disetujui |
| AI | On-device/offline; Tilawa v3 Lite kandidat utama PoC, Golden Quran Tasmee Engine comparator Android-native, quran-asr-small ASR baseline | Keputusan Product Owner untuk prioritas PoC; produksi tetap menunggu benchmark, lisensi, dan uji perangkat |
| AI review | Status hasil tidak pasti ditangani secara adil; `SELF_CONFIRMED` dibedakan | Disetujui |
| Reward | Hanya durasi akses aplikasi target; satu saldo waktu bersama | Disetujui |
| Reward maksimum | Saldo 120 menit; maksimum grant 30 menit per aktivitas; tidak kedaluwarsa | Baseline produk |
| Reward offline | Diizinkan selama offline entitlement/lease valid; local ledger `PENDING_SYNC`; satu perangkat offline aktif per akun pada MVP | Baseline + technical validation |
| Quran text | Tanzil Uthmani sebagai kandidat, dengan atribusi dan teks tidak diubah | Rekomendasi |
| Translation/audio | Hak komersial/distribusi/offline harus jelas per aset | Disetujui |
| Social MVP | Koneksi dan tugas tetap arah MVP; 10 tugas keluar per hari sebagai nilai awal | Disetujui + compliance gate |
| Social untuk anak | Dinonaktifkan di bawah 16 dalam rancangan awal; usia 16–17 menunggu risk/legal/policy review dan persetujuan wali | Gerbang kepatuhan |
| Gift | Katalog durasi, kode 30 hari, masa gift mulai saat redeem, FIFO queue | Disetujui; detail SKU/renewal masih terbuka |
| Refund | Tidak ada refund sukarela karena berubah pikiran; platform/hukum/chargeback/transaksi gagal tetap ditangani | Baseline kebijakan dengan pengecualian wajib |
| Backend | Supabase; sync sejak awal; server authoritative untuk ledger dan entitlement | Disetujui |
| Retensi | Target 12 bulan bukan blanket; retention matrix per kategori | Disetujui sebagai prinsip |
| Admin | Moderation/support console minimum harus tersedia sebelum fitur sosial produksi | Release gate |
| Usia minimum | Mode Keluarga dirancang mulai 3 tahun; fitur per kelompok usia, persetujuan/pengawasan wali, dan low-risk design | Baseline desain + legal gate |

## 20. Parameter yang masih harus diputuskan

1. Persetujuan akhir metode blocker setelah PoC dan policy review AccessibilityService.
2. Metode enforcement final serta perilaku yang stabil pada Android/OEM tanpa mengganggu kontrol dasar Android.
3. Daftar package aplikasi target MVP untuk Game, Media Sosial, dan Hiburan per negara/perangkat.
4. Hasil uji minimum SDK gabungan blocker, AI, reader, audio, dan dependency.
5. Ambang numerik AI untuk `PASSED`, `RETRY`, dan `UNCERTAIN`, model produksi, versi model, qira'at, dan kelayakan dataset anak.
6. Daftar terjemahan, qari, audio, font, dan lisensi komersial/offline yang disetujui.
7. Metode age assurance, verifikasi wali, parental control, dan bukti consent yang proporsional serta sesuai hukum Indonesia.
8. Penilaian mandiri/legal classification untuk Mode Keluarga, profil risiko layanan, dan Social MVP; penetapan kelompok usia yang boleh memakai setiap fitur.
9. Apakah Mode Keluarga dapat berada dalam satu listing/aplikasi dengan Mode Reguler atau perlu edisi/package terpisah setelah review Google Play Families dan hukum.
10. Struktur SKU Gift Premium, klasifikasi one-time product/service entitlement, eligibility multi-product bundle, dan auto-renew queue rule.
11. Efek refund/revoke terhadap gift belum ditebus, sudah ditebus tetapi belum aktif, dan sedang aktif.
12. Retention matrix per kategori data, termasuk data anak, log keamanan, backup, vendor, dan legal hold.
13. Country readiness untuk ekspansi global setelah Indonesia; daftar negara diaktifkan hanya setelah seluruh gate selesai.
14. Platform setelah Android, termasuk kelayakan iOS dan sistem login/billing yang sesuai.
15. Parameter operasional reward offline yang perlu dibuktikan: offline lease, satu perangkat aktif, reboot recovery, replay protection, dan rekonsiliasi lintas perangkat.

## 21. Quality gates dan urutan pengembangan

### Gate 0 — Android feasibility dan kebijakan

Buat prototipe Kotlin yang membuktikan deteksi aplikasi target pada katalog terbatas, status izin, intervensi UI yang diperbolehkan, kestabilan service, fail-open, dan Emergency Access. Lakukan review AccessibilityService, app visibility, disclosure, consent, dan Google Play policy sebelum membangun blocker secara penuh.

### Gate 1 — AI feasibility

Uji Tilawa v3 Lite sebagai kandidat utama PoC pada ponsel nyata, termasuk perangkat low-end. Bandingkan dengan Golden Quran Tasmee Engine sebagai comparator Android-native dan gunakan quran-asr-small sebagai ASR baseline. Ukur akurasi sesuai tugas, latency, RAM, baterai, suhu, false positives/negatives, confidence, lisensi, dan representasi suara pengguna. Penggunaan untuk anak memerlukan corpus yang sah, consent khusus, dan evaluasi terpisah.

### Gate 2 — Quran content foundation

Kunci teks Arab, edisi/font, terjemahan, qari/audio, dan hak distribusinya. Buat Content Registry berisi sumber, versi, checksum, lisensi, atribusi, wilayah, hak offline, dan status validasi.

### Gate 3 — Identity, billing, dan entitlement

Implementasikan Google Sign-In, guardian/child profile bila legal gate lulus, Supabase Auth, Google Play Billing, backend purchase verification, RTDN, subscription lifecycle, trial, Monthly/Yearly, cancellation, refund/revoke, restore, dan offline entitlement 24 jam.

### Gate 4 — Blocker dan Reward

Implementasikan Reward Time Balance 120 menit, maksimum grant 30 menit, tanpa expiry, local ledger, pending sync, offline lease 24 jam, satu perangkat offline aktif per akun, idempotency, anti-replay, foreground timer, reboot recovery, rekonsiliasi server, fail-open, dan Emergency Access. Gate ini harus lulus uji online/offline dan multi-device sebelum rilis.

### Gate 5 — Social MVP dan Gift Premium

Bangun koneksi, QR/undangan, tugas, status, deadline, reminder, Gift Premium, redemption, FIFO ledger, Terms, moderation, report/block, dan anti-abuse. Social tidak dirilis untuk kelompok usia/region yang belum lulus klasifikasi risiko, persetujuan wali, dan policy review.

### Gate 6 — Reader, audio, Mode Keluarga, dan country readiness

Selesaikan reader, progres, bookmark, offline sync, audio, lokalisasi, aksesibilitas, privasi, account deletion, retention matrix, child-safety, Google Play target audience/Families policy, serta readiness Indonesia. Negara global berikutnya baru diaktifkan setelah semua readiness gate lokal terpenuhi.
## 22. Prinsip keputusan akhir

Jika ada konflik antara enforcement dengan keselamatan, keselamatan menang. Jika ada konflik antara kenyamanan bisnis dengan transparansi pembayaran, transparansi menang. Jika AI tidak yakin, sistem harus menyatakan ketidakpastian dan menyediakan langkah pemulihan yang adil. Jika kemampuan platform, model, atau lisensi belum terbukti, produk harus menyebutnya sebagai hal yang masih divalidasi, bukan kemampuan yang telah dijamin.

**Prinsip akhirnya: Quran App Blocker harus membantu orang membangun kebiasaan Al-Qur'an dengan sadar, konsisten, aman, privat, dan saling menguatkan.**

---

## Lampiran A — Catatan riset teknis dan referensi

Referensi berikut menjadi dasar rekomendasi dan gerbang kepatuhan. Tanggal pemeriksaan: **15 Desember 2026**; kebijakan dan lisensi harus diperiksa kembali sebelum setiap rilis.

| ID | Sumber | Relevansi |
|---|---|---|
| R01 | [Google Play — Target API level requirements](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en) | Target API 36 untuk aplikasi baru dan update yang dikirim sejak 31 Agustus 2026. |
| R02 | [Google Play — QUERY_ALL_PACKAGES policy](https://support.google.com/googleplay/android-developer/answer/10158779?hl=en) | Pembatasan visibilitas inventaris aplikasi; penggunaan luas memerlukan kelayakan dan deklarasi. |
| R03 | [Google Play — AccessibilityService API use](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en) | Deklarasi, disclosure, persetujuan, dan batas penggunaan Accessibility API. |
| R04 | [Google Play — Developer Program Policy](https://support.google.com/googleplay/android-developer/answer/18977446?hl=en) dan [Android AccessibilityEvent](https://developer.android.com/reference/android/view/accessibility/AccessibilityEvent) | Larangan penggunaan otonom/menyesatkan serta dokumentasi event Android. |
| R05 | [Flutter in_app_purchase_android changelog](https://github.com/flutter/packages/blob/main/packages/in_app_purchase/in_app_purchase_android/CHANGELOG.md) | Changelog menyebut Billing Library 9 dan minimum SDK 23 pada implementasi Android. |
| R06 | [Flutter in_app_purchase README](https://github.com/flutter/packages/blob/main/packages/in_app_purchase/in_app_purchase/README.md) | Matriks dukungan paket Flutter yang diperiksa menunjukkan Android SDK 24+. |
| R07 | [Google Play Billing Library release notes](https://developer.android.com/google/play/billing/release-notes) | Versi 9.2.1 dipublikasikan 8 Desember 2026; versi harus diperiksa kembali saat coding. |
| R08 | [Google Play — Subscription lifecycle](https://developer.android.com/google/play/billing/lifecycle/subscriptions) | Grace period, account hold, dan aturan entitlement. |
| R09 | [Google Play — User Generated Content policy](https://support.google.com/googleplay/android-developer/answer/9876937?hl=en) | Moderasi UGC dan persyaratan block/report sesuai jenis interaksi. |
| R10 | [Apple — App Review Guidelines, section 1.2](https://developer.apple.com/app-store/review/guidelines/) | Persyaratan keselamatan dan moderasi UGC jika iOS dirilis. |
| R11 | [Tilawa v2 technical report](https://tilawa.dev/blog/tilawa-v2) | Ukuran Lite, kemampuan, hasil uji yang dilaporkan pengembang, batas model, serta lisensi MIT/CC BY 4.0. |
| R12 | [Abdou/quran-asr-small model card](https://huggingface.co/Abdou/quran-asr-small) | Model ONNX offline, lisensi MIT yang dicantumkan, klaim dukungan Hafs/Warsh, dan benchmark yang dilaporkan. |
| R13 | [Tanzil — Text License](https://tanzil.net/docs/Text_License) | Penggunaan teks pada aplikasi dengan atribusi, tautan sumber, serta larangan mengubah teks. |
| R14 | [AlQuran.cloud — Terms & Conditions](https://alquran.cloud/terms-and-conditions) | Ketentuan teks, terjemahan, audio, hak reciter, dan kebutuhan memeriksa hak komersial. |
| R15 | [Google Play — User Data / Account Deletion](https://support.google.com/googleplay/android-developer/answer/10144311) | Permintaan penghapusan akun melalui aplikasi dan web resource serta penghapusan data terkait. |
| R16 | [Google Play — Understanding app account deletion requirements](https://support.google.com/googleplay/android-developer/answer/13327111) | Detail cakupan data, retensi sah, penghapusan pihak ketiga, dan persyaratan web resource. |

### Catatan interpretasi riset

- Hasil benchmark model AI di atas adalah hasil yang dinyatakan oleh pengembang/model card, bukan jaminan akurasi pada perangkat dan pengguna Quran App Blocker.
- Lisensi model tidak otomatis mencakup lisensi seluruh data pelatihan, tokenizer, referensi teks, atau dependency. Setiap komponen harus diperiksa.
- Sumber audio yang dapat diputar gratis belum tentu memberikan hak komersial tanpa batas untuk aplikasi subscription, penyimpanan offline, dan distribusi global.
- Penggunaan AccessibilityService dan paket aplikasi target tetap merupakan risiko kebijakan yang memerlukan evaluasi terhadap implementasi aktual dan persetujuan Google Play.
- Harga Quranly pada App Store hanya pembanding indikatif; harga Android, paket, value proposition, dan perilaku pelanggan Quran App Blocker harus diuji secara terpisah.

---

## Riwayat revisi

| Versi | Tanggal | Status dan dasar penetapan |
|---|---|---|
| 1.0 | 15 Desember 2026 | Baseline historis awal repository, mengonsolidasikan visi produk serta keputusan harga, Mode Keluarga dan age gating, reward offline, batas saldo, Indonesia-first, dan kebijakan refund. |

| 1.1 | 15 Desember 2026 | Revisi yang disetujui Product Owner: Tilawa v3 Lite ditetapkan sebagai kandidat utama PoC AI; Golden Quran Tasmee Engine menjadi comparator Android-native; quran-asr-small menjadi ASR baseline. Keputusan produk lain pada v1.0 tetap dipertahankan. Menjadi sumber keputusan produk terkini. |

### Referensi tambahan untuk baseline v1.0

| ID | Sumber | Relevansi |
|---|---|---|
| R17 | [JDIH Komdigi — Permenkomdigi No. 9 Tahun 2026](https://jdih.komdigi.go.id/produk_hukum/view/id/1007/t/peraturan-menteri-komunikasi-dan-digital-nomor-9-tahun-2026) | Kelompok usia anak, akun anak, persetujuan wali, dan profil risiko layanan. |
| R18 | [JDIH Komdigi — UU No. 27 Tahun 2022 tentang Pelindungan Data Pribadi](https://jdih.komdigi.go.id/produk_hukum/view/id/832/t/undangundang-nomor-27-tahun-2022) | Pemrosesan data pribadi anak dan persetujuan orang tua/wali (Pasal 25). |
| R19 | [JDIH Komdigi — Kepmen Komdigi No. 140 Tahun 2026](https://jdih.komdigi.go.id/produk_hukum/view/id/1008/t/keputusan-menteri-komunikasi-dan-digital-nomor-140-tahun-2026) | Penetapan layanan jejaring/media sosial berprofil risiko tinggi dan implikasi batas usia. |
| R20 | [Google Play — Target audience and Families Policy](https://support.google.com/googleplay/android-developer/answer/9867159) | Deklarasi target usia dan kewajiban Families Policy bila aplikasi menargetkan anak. |
| R21 | [Google Play — Subscription policy](https://support.google.com/googleplay/android-developer/answer/9900533/) | Transparansi harga, trial, auto-renewal, pembatalan, dan refund. |
| R22 | [App Store Indonesia — Quranly](https://apps.apple.com/id/app/quran-by-quranly/id1559233786) | Pembanding harga pasar indikatif; bukan bukti harga Android atau produk yang identik. |
| R23 | [Tilawa — v3 model card and repository](https://github.com/yazinsai/tilawa/blob/main/docs/model-card.md) dan [model release v3](https://github.com/yazinsai/tilawa/releases/tag/models-v3) | Model v3 metrics reported by the developer, scope, weights, release manifest and hashes. |
| R24 | [Tilawa — repository NOTICE](https://github.com/yazinsai/tilawa/blob/main/NOTICE.md) | SDK/model notices, provenance and attribution obligations. |
| R25 | [Golden Quran — Tasmee Engine](https://github.com/Golden-Quran/tasmee-engine), [MODEL_LICENSE](https://github.com/Golden-Quran/tasmee-engine/blob/main/MODEL_LICENSE.md), and [NOTICE](https://github.com/Golden-Quran/tasmee-engine/blob/main/NOTICE) | Android-native engine, developer-reported results, code/weights licenses and upstream data notices. |