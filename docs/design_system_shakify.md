# Design System — Shakify (v1.0)

**Nama Aplikasi:** Shakify (Aplikasi Operasional Rumah Sehat Herbalife)  
**Basis Referensi:** Playful & Calm Mobile UI (diadaptasi untuk POS & Wellness)  
**Target Platform:** Android Native (Kotlin + Jetpack Compose + Material 3)  
**Target Pengguna:** Pemilik Rumah Sehat (*Coach* / Emak-emak) — prioritas kecepatan input, keterbacaan tinggi, dan kenyamanan satu tangan.  
**Dokumen Terkait:** `docs/PRD.md`, `docs/katalog_herbalife.md`

## 1. Design Direction

* **Personality:** Hangat, tenang (*calm*), ramah, modern, dan mudah dipahami tanpa perlu belajar lama.
* **Visual:** *Light Mode* bersih, sudut membulat (*rounded*), kontras tinggi, dan *whitespace* lega agar tidak terasa sesak saat jam sibuk.
* **Prioritas Operasional:**
  * Dominan **tap**, minim mengetik.
  * Satu aksi utama yang jelas di setiap layar.
  * Semua tombol penting wajib memiliki **label teks eksplisit** (tidak mengandalkan ikon saja).
  * Seluruh teks antarmuka menggunakan **Bahasa Indonesia** yang natural dan singkat.

## 2. Color System (Material 3 Mapping)

Palet mempertahankan karakter terang dan hangat dari referensi, dengan pembagian semantik yang tegas agar status uang (Lunas vs Kasbon) dan stok langsung terbaca dalam sekilas pandang.

| Token | Hex | Penggunaan | 
| ----- | ----- | ----- | 
| **Primary** | `#F47F32` | Aksen utama, *selected state*, highlight aktif | 
| **Primary Strong** | `#C14C12` | Tombol CTA utama dengan teks putih (`#FFFFFF`) | 
| **Primary Soft** | `#FFF0E4` | Latar item terpilih, *active tab indicator* | 
| **Background** | `#FAFAF9` | Latar utama layar (*off-white* hangat, tidak menyilaukan) | 
| **Surface** | `#FFFFFF` | Kartu antrean, bottom sheet, dialog, bottom nav | 
| **Text Primary** | `#191919` | Nama pelanggan, nominal Rupiah, heading | 
| **Text Secondary** | `#525252` | Deskripsi menu, rincian tambahan, tanggal | 
| **Text Muted** | `#707070` | Placeholder input, metadata sekunder | 
| **Border / Divider** | `#EAE8E5` | Garis pemisah tipis dan outline kartu putih | 
| **Success (Lunas)** | `#18794E` | Status `LUNAS`, progres turun berat badan, tombol WhatsApp | 
| **Success Soft** | `#E6F4EA` | Latar *Status Chip* `LUNAS` | 
| **Warning (Stok)** | `#925600` | Peringatan stok kaleng segel menipis / `Segel 0` | 
| **Warning Soft** | `#FFF4C2` | Latar badge stok menipis & *Featured Card* | 
| **Error (Kasbon)** | `#B42318` | Status `BELUM BAYAR / KASBON`, aksi hapus, validasi error | 
| **Error Soft** | `#FEECEB` | Latar *Status Chip* `KASBON` | 

### Pastel Kategori & Warna Rasa

* **Pastel Pengelompokan:** Yellow (`#FFF4C2`), Lavender (`#EFEEFB`), Peach (`#FDF1EA`), Mint (`#E6FAF8`) — digunakan untuk kartu ringkasan di Tab *Rekap* dan kategori menu.
* **Kode Warna Rasa (Kasir):** Mengacu pada kolom `color_hex` di `docs/katalog_herbalife.md` yang ditampilkan sebagai aksen tepi (*left accent bar*) atau titik warna di tombol rasa agar kontras teks tetap terjaga (WCAG AA minimal 4.5:1).

## 3. Typography (Emak-Emak Friendly)

* **Heading Font:** `Poppins` (SemiBold `600`)
* **Body & UI Font:** `Inter` (Regular `400`, Medium `500`, SemiBold `600`, Bold `700`)
* **Angka Rupiah & Timbangan:** Wajib menggunakan **`fontFeatureSettings = "tnum"`** (*tabular numerals*) di Compose agar angka sejajar lurus ke bawah pada daftar kasbon dan rekap.

| Style | Size (`sp`) | Weight | Line Height | Penggunaan | 
| ----- | ----- | ----- | ----- | ----- | 
| **Page Title** | `24sp` | `600` (Poppins) | `1.3` | Judul layar (*Hari Ini*, *Belum Bayar*, dll) | 
| **Section Title** | `18sp` | `600` (Poppins) | `1.4` | Sub-judul bagian, nama pelanggan di detail | 
| **Card Title** | `16sp` | `600` (Inter) | `1.4` | Nama pelanggan di antrean, nama menu | 
| **Nominal / KPI** | `18–22sp` | `700` (Inter `tnum`) | `1.3` | Total tagihan, uang laci, berat badan (kg) | 
| **Body** | `16sp` | `400` (Inter) | `1.5` | Rincian order, catatan favorit, isi dialog | 
| **Supporting Text** | `14sp` | `400` (Inter) | `1.45` | Tanggal kunjungan, label tambahan *(min. 14sp)* | 
| **Button & Chip** | `15sp` | `600` (Inter) | `1.3` | Label tombol aksi, filter chip, status chip | 
| **Nav Label** | `13sp` | `500` (Inter) | `1.2` | Label 4 tab di Bottom Navigation *(min. 13sp)* | 

*Aturan:* Hindari huruf kapital semua (`ALL CAPS`) pada judul/tombol dan jangan memotong nominal Rupiah atau nama pelanggan dengan ellipsis (`...`) jika masih bisa dibungkus ke baris berikutnya.

## 4. Spacing, Shape & Elevation

Menggunakan grid dasar **`4dp`**.

| Token | Nilai | Penggunaan | 
| ----- | ----- | ----- | 
| `space-1` | `4dp` | Jarak mikro (ikon kecil ke teks) | 
| `space-2` | `8dp` | Jarak antar chip / antar tombol sejajar | 
| `space-3` | `12dp` | Jarak antar kartu (`Card Gap`), gap grid 2 kolom | 
| `space-4` | `16dp` | Padding dalam kartu (`Card Padding`), jarak form | 
| `space-5` | `20dp` | Padding kiri-kanan layar (`Screen Padding`) | 
| `space-6` | `24dp` | Jarak antar section besar | 
| `radius-sm` | `12dp` | Input field, tombol kecil, badge | 
| `radius-card` | `20dp` | Kartu antrean, kartu kasbon, kartu rekap | 
| `radius-modal` | `24dp` | Bottom sheet (`+ Order Baru`, `Bayar/Cicil`), dialog | 
| `radius-pill` | `999dp` | Tombol CTA utama, Filter Chips, Status Chips | 

* **Elevation:** Kartu putih menggunakan border `1dp` (`#EAE8E5`) dengan *shadow* sangat tipis (`1–2dp`). Hindari *glassmorphism* dan *shadow* pekat.

## 5. Komponen Utama (Jetpack Compose)

### 5.1 Buttons

* **Primary CTA:** Bentuk *pill*, tinggi minimal **`52dp`** (`minTouchTarget 48dp`), latar `Primary Strong` (`#C14C12`), teks `#FFFFFF`. Contoh: `"Simpan Order"`, `"Catat Bayar"`.
* **Secondary:** Bentuk *pill*, tinggi minimal `48dp`, latar `Surface` (`#FFFFFF`), border `1.5dp` (`#EAE8E5`), teks `Text Primary`. Contoh: `"Catat Kasbon"`, `"Batal"`.
* **WhatsApp Action:** Bentuk *pill*, tinggi `48dp`, latar `Success` (`#18794E`), ikon WA + teks `"Tagih WA"` / `"Kirim WA"`.
* **Destructive:** Latar `Error` (`#B42318`), teks `#FFFFFF` (hanya di dalam dialog konfirmasi hapus).

### 5.2 Bottom Navigation (4 Tab Standar)

* **Bukan ikon saja:** Menggunakan Material 3 `NavigationBar` berwarna `Surface` (`#FFFFFF`) dengan garis atas tipis (`#EAE8E5`) dan mengikuti *safe area* bawah.
* **4 Tab Tetap:**
  1. `Hari Ini` (Ikon cangkir/antrean)
  2. `Belum Bayar` (Ikon catatan/dompet + badge merah jumlah orang yang nunggak jika `> 0`)
  3. `Pelanggan` (Ikon orang/grup)
  4. `Rekap` (Ikon laporan/grafik)
* **Selected State:** Indikator kapsul `Primary Soft` (`#FFF0E4`), ikon & teks `Primary Strong` (`#C14C12`).

### 5.3 Antrean Saji & Checkbox Besar (POS Khusus)

* **Checkbox Saji (`Aloe`, `Teh`, `Shake`):** Ukuran visual **`28dp × 28dp`** dengan area sentuh minimal **`48dp × 48dp`**, sudut `8dp`.
  * *Unchecked:* Latar `#FFFFFF`, border `2dp` `#707070`.
  * *Checked:* Latar `Success` (`#18794E`), centang `#FFFFFF`, label di sampingnya ikut berubah warna hijau lembut.
* **Kartu *Take Away*:** Menampilkan *Status Chip* `"Bungkus"` + 1 tombol lebar `"Selesai Disiapkan"`.

### 5.4 Filter Chips & Status Chips

* **Filter Chips (Pilih Rasa & Additional PPP/Mixed Fiber):** Tinggi minimal **`40dp`** (touch target `48dp`), sudut *pill*, padding horizontal `16dp`.
  * *Default:* Latar `#FFFFFF`, border `1dp` `#EAE8E5`, teks `Text Primary`.
  * *Selected:* Latar `Primary Soft` (`#FFF0E4`), border `1.5dp` `Primary` (`#F47F32`), teks `Primary Strong` (`#C14C12`).
  * *Badge Qty (`qty > 1`):* Tampilkan kontrol `- 2 +` langsung di dalam/samping chip untuk *additional* seperti PPP.
* **Status Chips:**
  * `LUNAS`: Latar `Success Soft` (`#E6F4EA`), teks `Success` (`#18794E`) + ikon centang.
  * `KASBON` / `CICIL`: Latar `Error Soft` (`#FEECEB`), teks `Error` (`#B42318`).
  * `Segel 0` / `Stok Menipis`: Latar `Warning Soft` (`#FFF4C2`), teks `Warning` (`#925600`).

### 5.5 List Row & Inputs

* **List Row (Daftar Pelanggan / Kasbon / Stok):** Tinggi baris minimal **`60dp`**, padding horizontal `16dp`, divider `1dp` `#EAE8E5`.
* **Input Field:** Tinggi minimal **`52dp`**, sudut `12dp`, label selalu terlihat di atas/floating, keyboard otomatis menyesuaikan (`KeyboardType.Number` untuk Rupiah & berat badan, `KeyboardType.Phone` untuk nomor WA).

## 6. Motion, Accessibility & Aturan Implementasi

* **Motion Ringkas:** Gunakan *ripple* standar Material 3 dan transisi cepat (`180–220ms`). Hindari animasi *bounce* atau *confetti* yang memperlambat kasir.
* **Aksesibilitas:** Semua elemen interaktif minimal `48dp × 48dp`. Layout harus tetap rapi tanpa *clipping* saat pengaturan ukuran font sistem Android dibesarkan (*font scaling* hingga `1.3x`).
* **Pemisahan Token di Compose:** Buat package `ui/theme/` (`Color.kt`, `Type.kt`, `Shape.kt`, `Theme.kt`) dan komponen *reusable* di `ui/components/` (`AppButton`, `StatusChip`, `FlavorChip`, `ServingCheckbox`, `RupiahText`).