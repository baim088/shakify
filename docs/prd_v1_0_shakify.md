# PRD v1.0 — Shakify (Aplikasi Operasional Rumah Sehat Herbalife)

**Nama Aplikasi:** Shakify  
**Platform:** Android Native (Kotlin + Jetpack Compose)  
**Arsitektur Data:** Offline-First (Room / SQLite Lokal) + Backup Manual  
**Peran Pengguna:** Single Role (Owner / Coach, tanpa login)  
**Referensi Katalog:** `docs/katalog_herbalife.md`  
**Referensi Desain:** `docs/DESIGN.md`

---

## 1. Latar Belakang
Operasional Rumah Sehat Herbalife memiliki pola kerja yang berbeda dari kafe atau toko retail biasa. Pemilik (*Coach*) merangkap seluruh peran sekaligus—menerima pelanggan, menyeduh minuman secara bertahap (Aloe → Teh → Shake + *booster*), melayani pembelian produk kaleng utuh, hingga melakukan penimbangan komposisi tubuh rutin. Selama ini pencatatan masih dilakukan secara manual di buku tulis, sementara aplikasi POS umum terlalu rumit, butuh internet stabil, dan tidak mendukung alur penyajian bertahap maupun pencatatan progres timbang pelanggan. **Shakify** hadir sebagai aplikasi pendamping operasional harian yang ringkas, cepat, dan ramah digunakan.

## 2. Masalah
* **Kasbon rawan tercecer & sungkan menagih:** Pelanggan adalah komunitas/tetangga akrab yang sering membayar belakangan atau mencicil. Catatan buku tulis mudah tertimbun sehingga tanggal kunjungan dan sisa tunggakan tidak jelas.
* **Antrean seduh sering terlewat saat jam sibuk:** Pada jam ramai pagi/sore, banyak pelanggan datang bersamaan dengan *request* berbeda (*dine-in*, *take away*, tambahan PPP/Mixed Fiber), sehingga rawan lupa menyajikan tahap tertentu (misalnya Shake belum dibuatkan).
* **Stok kaleng tidak terpantau:** Sulit membedakan sisa kaleng segel untuk kebutuhan seduhan harian dengan stok yang terjual sebagai produk utuh.
* **Rekap uang laci sering selisih:** Uang tunai harian tercampur antara transaksi hari ini, pembayaran transfer, dan pelunasan kasbon dari hari-hari sebelumnya.
* **Catatan timbang badan tidak terstruktur:** Hasil timbang rutin sulit dibandingkan dari minggu ke minggu karena hanya dicatat lepas di kertas atau chat.

## 3. Tujuan
* Mempercepat pencatatan order harian (*minimal ketik*, dominan tap) agar tidak menghambat aktivitas menyeduh.
* Memberikan visibilitas 100% atas daftar kasbon, riwayat cicilan, dan mempermudah penagihan sopan via WhatsApp dalam 1 klik.
* Mengurangi risiko kelupaan penyajian saat jam sibuk lewat tracker antrean sederhana.
* Menyediakan rekap kas harian yang akurat (memisahkan kas tunai, transfer, kasbon baru, dan pelunasan kasbon lama) serta pemantauan stok kaleng segel.
* Meningkatkan retensi pelanggan lewat pencatatan progres timbang badan beserta grafik dan fitur kirim hasil ke WhatsApp.

## 4. Non-Goals (Di Luar Cakupan V1)
* **Sistem Paket / Kartu Kuota:** Tidak ada potongan kuota paket 10x/30x; semua transaksi murni bayar harian per kunjungan atau beli produk utuh.
* **Sinkronisasi Cloud Real-Time & Multi-Device:** Tidak ada backend server, login akun, atau sinkronisasi antar-HP.
* **Multi-Role (Owner vs Asisten):** Tidak ada sistem login atau pemisahan hak akses di v1.
* **Foto Produk di Layar Kasir:** Kasir tidak menggunakan gambar kemasan produk agar layar tetap ringkas dan cepat dipindai.
* **Estimasi Sisa Takaran per Scoop:** Stok tidak menghitung sisa gram/scoop di kaleng yang sedang dibuka, melainkan fokus pada jumlah kaleng segel.
* **Integrasi Payment Gateway / Printer Thermal:** Pembayaran dicatat manual (Cash/Transfer) dan bukti dikirim via WhatsApp, bukan cetak struk fisik.

## 5. User Stories
* **Kasir & Antrean:** Sebagai *Coach*, saya ingin mencatat order pelanggan (minum di tempat, bawa pulang per porsi, atau beli kaleng utuh) beserta *additional* (PPP/Mixed Fiber) dalam beberapa tap saja agar tidak antre lama.
* **Antrean Saji:** Sebagai *Coach*, saya ingin mencentang progres penyajian `Aloe` → `Teh` → `Shake` pada pelanggan yang sedang duduk agar tidak ada gelas yang terlewat saat ramai.
* **Kasbon & Cicilan:** Sebagai *Coach*, saya ingin melihat total tunggakan yang dikelompokkan per nama pelanggan, mencatat pembayaran nyicil, dan mengirim rincian tagihan ke WhatsApp dengan 1 klik.
* **Stok Kaleng:** Sebagai *Coach*, saya ingin menekan tombol "Buka Kaleng Baru" saat kaleng di meja habis, serta membiarkan sistem memotong stok otomatis 1:1 saat ada pelanggan membeli kaleng utuh.
* **Timbang Badan:** Sebagai *Coach*, saya ingin menginput berat badan (dan metrik komposisi tubuh opsional), melihat selisih turun/naiknya otomatis, menampilkan grafik ke pelanggan, lalu membagikan hasilnya ke WhatsApp.
* **Tutup Buku & Backup:** Sebagai *Coach*, saya ingin melihat total uang tunai yang harus ada di laci di akhir hari (terpisah dari transfer dan pelunasan kasbon lama), serta mem-backup data ke Google Drive/WA lewat Share Sheet.

## 6. Kebutuhan (Requirements)

### A. Kebutuhan Fungsional (Functional Requirements)

| Modul | Fitur Utama | Detail Perilaku |
|---|---|---|
| **1. Kasir & Order** | Input Order Cepat | Pilih pelanggan (atau tambah instan) → pilih tab **Minuman** (*Dine-in* / *Take Away*) dan/atau **Produk Utuh** dalam 1 transaksi. |
| | Katalog Awal (*Seed*) | Memuat otomatis seluruh katalog resmi Herbalife Indonesia (Aloe, Teh, semua rasa Shake, *booster*, dan produk utuh) sesuai `docs/katalog_herbalife.md`. *Coach* bebas mengedit harga dan toggle `is_active`. |
| | Menu Favorit | Otomatis menampilkan catatan rasa/tambahan favorit pelanggan untuk 1-tap *repeat order*. |
| | Kustomisasi & Add-on | Pilihan rasa Shake (kode warna), suhu (Es/Hangat), dan chip *additional* (PPP, Mixed Fiber, Collagen, dll) dengan dukungan `qty > 1`. |
| | Tracker Antrean | *Dine-in*: checklist `Aloe`, `Teh`, `Shake`. *Take Away*: badge `Bungkus` + 1 tombol `Selesai`. *Retail Only*: tidak masuk antrean seduh. |
| **2. Kasbon & Bayar** | Status Bayar | Pilihan `Lunas (Cash / Transfer)` atau `Belum Bayar (Kasbon)` langsung dari kartu transaksi. |
| | Daftar Belum Bayar | Dikelompokkan per pelanggan (menampilkan total tunggakan & jumlah kunjungan yang belum lunas). |
| | Cicilan (*Partial*) | Input nominal bayar sebagian; sistem mencatat di histori pembayaran dan memotong sisa tagihan secara FIFO (transaksi terlama dilunasi lebih dulu). |
| | Reminder WA | 1-klik membuka `https://wa.me/{nomor}` dengan template pesan sopan berisi daftar tanggal kunjungan dan total sisa tagihan. |
| **3. Stok Kaleng** | Tracking Kaleng Segel | Mencatat `sealed_qty` per item stok + batas peringatan stok menipis (`low_stock_threshold`). |
| | Buka Kaleng Baru | Aksi manual 1-tap (`sealed_qty - 1`) saat kaleng seduhan di meja habis; tercatat di `stock_logs`. |
| | Potong Otomatis Retail | Penjualan produk kategori `RETAIL_UNIT` otomatis mengurangi `sealed_qty` sesuai `qty` pembelian. |
| | Toggle Ketersediaan | Toggle `is_active` pada rasa/produk agar tombolnya redup/tersembunyi di kasir jika benar-benar habis. |
| **4. Pelanggan & Timbang** | Profil Pelanggan | Nama, nomor WA, catatan menu favorit, tinggi badan (cm), dan target berat badan (kg). |
| | Input Timbang | Wajib: `Berat Badan (kg)`. Opsional: *Body Fat (%)*, *Visceral Fat*, *Kadar Air (%)*, *Massa Otot (kg)*, *Usia Sel*, *Lingkar Perut / Catatan*. |
| | Progres & Grafik | Hitung otomatis BMI, selisih dari timbang terakhir, selisih sejak timbang pertama, dan grafik garis tren berat badan. |
| | Share WA | 1-klik kirim ringkasan hasil timbang & progres ke WhatsApp pelanggan. |
| **5. Rekap & Backup** | Tutup Buku Harian | Menampilkan: total porsi keluar, uang tunai di laci, uang masuk transfer, kasbon baru hari ini, **pelunasan kasbon lama**, dan pemisahan omzet Seduhan vs Produk Utuh. |
| | Backup & Restore | Ekspor database (`.db` / `.json`) via Android Share Sheet (*Save to Drive* / kirim WA) dan impor file untuk *restore*. |
| | PIN Pengaman *(Opsional)* | PIN 4–6 digit opsional khusus untuk aksi sensitif (hapus transaksi/kasbon, ubah harga master, restore data). |

### B. Kebutuhan Non-Fungsional (Non-Functional Requirements)
* **Offline-First:** 100% fitur inti berjalan tanpa koneksi internet (kecuali saat membuka WhatsApp atau upload backup manual).
* **Kecepatan Input:** Pencatatan 1 order pelanggan tetap maksimal membutuhkan **≤ 4 kali tap** dan waktu **< 15 detik**.
* **Aksesibilitas UI:** Ukuran teks dan tombol besar (minimal touch target `48dp`), kontras tinggi, kode warna per rasa, minim input keyboard.
* **Performa & Kompatibilitas:** Berjalan lancar di Android 8.0 (API 26) ke atas dengan ukuran APK ringan.

## 7. Metrik Keberhasilan
* **Adopsi Harian:** 100% transaksi harian (seduhan & produk utuh) tercatat di Shakify selama 2 minggu berturut-turut tanpa kembali ke buku tulis.
* **Akurasi Kasbon:** 0 kasus selisih atau lupa tanggal kasbon pelanggan dalam 1 bulan operasional.
* **Kecepatan Operasional:** Rata-rata input order pelanggan tetap di bawah 15 detik saat jam sibuk.
* **Akurasi Tutup Buku:** Selisih antara uang tunai fisik di laci dan angka "Tunai Hari Ini + Pelunasan Kasbon Tunai" di aplikasi = Rp0.
* **Disiplin Backup:** Minimal 1x backup berhasil dilakukan setiap minggu.

## 8. Timeline Pengembangan (Estimasi 6 Minggu — Solo Dev)

| Minggu | Fase | Deliverable Utama |
|---|---|---|
| **Minggu 1** | Setup & Fondasi Data | Setup project Android **Shakify** (Kotlin, Compose, Material 3, Room, Hilt/Koin), skema 8 tabel DB, DAO, dan *pre-populated seed* dari `katalog_herbalife.md`. |
| **Minggu 2** | Modul Pelanggan & Kasir | CRUD Pelanggan, layar `+ Order Baru` (Minuman + Add-on + Produk Utuh), dan Tab **Hari Ini** (antrean saji 3 tahap & *Take Away*). |
| **Minggu 3** | Modul Kasbon & WA | Tab **Belum Bayar** (grouping per customer), logika bayar lunas & cicilan FIFO, serta integrasi 1-klik Reminder WA. |
| **Minggu 4** | Modul Stok & Timbang | Manajemen stok kaleng segel ("Buka Kaleng Baru" + auto-deduct retail), input timbang badan, grafik garis (Vico/MPAndroidChart), dan Share hasil timbang WA. |
| **Minggu 5** | Modul Rekap & Backup | Tab **Rekap** harian/bulanan (pemisahan tunai, transfer, kasbon lama, seduhan vs retail), fitur Backup/Restore via Share Sheet, dan PIN opsional. |
| **Minggu 6** | Uji Coba Lapangan & Polish | *Dogfooding* langsung bersama *Coach* di Rumah Sehat selama 3–5 hari, perbaikan UX tombol/warna berdasarkan feedback, rilis APK Shakify v1.0. |

---

## 9. Aturan Bisnis & Edge Cases
1. **No Hard-Block untuk Seduhan:** Jika `sealed_qty == 0`, tombol rasa di kasir tetap bisa diklik (hanya tampil badge peringatan kuning `"Segel 0"`) karena kaleng di meja mungkin masih ada isinya.
2. **Soft Warning untuk Produk Utuh:** Jika `sealed_qty < qty` saat jual `RETAIL_UNIT`, tampilkan dialog konfirmasi (*"Stok tercatat 0, tetap lanjutkan?"*) agar tetap tidak memblokir transaksi jika *Coach* lupa input restock.
3. **Snapshot Harga:** `unit_price` di `transaction_items` menyalin harga saat transaksi dibuat. Perubahan harga di tabel `products` tidak boleh mengubah nominal kasbon lama.
4. **Alokasi Cicilan (FIFO):** Saat pelanggan membayar cicilan di Tab *Belum Bayar*, nominal dialokasikan otomatis ke transaksi `UNPAID`/`PARTIAL` dengan tanggal paling lama terlebih dahulu.
5. **Format Nomor WA:** Normalisasi otomatis nomor lokal (`08xxx` → `628xxx`) sebelum memanggil intent `https://wa.me/`.

## 10. Skema Database Room (8 Tabel)

| Tabel | Kolom Utama | Relasi / Catatan |
|---|---|---|
| **`customers`** | `id`, `name`, `phone`, `favorite_note`, `height_cm`, `target_weight_kg`, `created_at` | Master pelanggan. |
| **`inventory_items`** | `id`, `name`, `sealed_qty`, `low_stock_threshold`, `is_active` | Master stok fisik kaleng/botol segel. |
| **`products`** | `id`, `name`, `category` (`SERVING_MAIN` / `SERVING_ADDON` / `RETAIL_UNIT`), `default_price`, `color_hex`, `inventory_item_id` *(nullable)*, `is_active` | Master menu kasir. `inventory_item_id` diisi untuk `RETAIL_UNIT` (auto-deduct) atau rasa Shake (indikator stok). |
| **`transactions`** | `id`, `customer_id`, `order_type` (`DINE_IN` / `TAKE_AWAY` / `RETAIL_ONLY`), `date`, `total_amount`, `paid_amount`, `payment_status` (`PAID` / `PARTIAL` / `UNPAID`), `serve_aloe`, `serve_tea`, `serve_shake`, `is_serving_done` | Header kunjungan/order. |
| **`transaction_items`** | `id`, `transaction_id`, `product_id`, `product_name_snapshot`, `qty`, `unit_price`, `variant_note` | Detail menu utama, *additional*, dan kaleng utuh dalam 1 transaksi. |
| **`payments`** | `id`, `transaction_id`, `paid_at`, `amount`, `method` (`CASH` / `TRANSFER`) | Sumber kebenaran untuk rekap uang masuk harian & histori cicilan. |
| **`stock_logs`** | `id`, `inventory_item_id`, `type` (`RESTOCK` / `OPEN_CAN` / `RETAIL_SALE` / `ADJUST`), `qty_delta`, `created_at`, `note` | Audit trail keluar-masuk kaleng segel. |
| **`body_measurements`** | `id`, `customer_id`, `measured_at`, `weight_kg`, `body_fat_pct`, `visceral_fat`, `water_pct`, `muscle_mass_kg`, `metabolic_age`, `note` | Riwayat timbang badan per pelanggan. |

## 11. Struktur Navigasi UI (4 Tab Utama)
1. **Tab Hari Ini:** Daftar antrean aktif (checklist `Aloe`/`Teh`/`Shake` atau `Selesai`), aksi cepat `Bayar` / `Kasbon` / `Timbang`, + FAB gede `+ Order Baru`.
2. **Tab Belum Bayar:** Daftar pelanggan yang punya tunggakan (dikelompokkan per nama) → detail rincian, tombol `Bayar / Cicil`, dan tombol `Tagih WA`.
3. **Tab Pelanggan:** Pencarian cepat nama pelanggan → Detail Pelanggan dengan 2 sub-tab: *Riwayat Order* dan *Progres Timbang* (grafik + tombol `+ Timbang` & `Share WA`).
4. **Tab Rekap:** Ringkasan tutup buku harian/bulanan, menu **Manajemen Stok Kaleng**, pengaturan **Master Menu & Harga**, serta **Backup / Restore & PIN**.