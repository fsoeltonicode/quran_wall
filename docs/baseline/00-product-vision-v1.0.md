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
