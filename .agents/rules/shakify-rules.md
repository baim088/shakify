# Shakify Project Rules (Android Jetpack Compose)

## 1. Source of Truth
Sebelum menulis atau mengubah kode, selalu baca dan patuhi dokumen berikut:
- `docs/PRD.md`: Fitur, aturan bisnis operasional Rumah Sehat, navigasi 4 tab, dan skema 8 tabel Room.
- `docs/DESIGN.md`: Token warna, tipografi (Poppins & Inter), spacing, radius, dan spesifikasi komponen.
- `docs/katalog_herbalife.md`: Master produk untuk pre-populated `assets/seed_catalog.json`.

Jangan pernah mengarang fitur, metrik, atau halaman di luar `docs/PRD.md`.

## 2. Arsitektur & Teknologi
- **Bahasa & UI:** Native Kotlin, Jetpack Compose, Material 3.
- **Arsitektur:** MVVM + Repository dengan *Manual Dependency Injection* (`AppContainer` di `ShakifyApp.kt`). Jangan tambahkan Hilt/Dagger kecuali diminta.
- **Offline-First 100%:** Semua data disimpan lokal di Room SQLite (8 entitas). Tidak ada integrasi cloud, login/auth, atau network call (kecuali `Intent` untuk membuka WhatsApp tagihan dan *Storage Access Framework* untuk backup/restore lokal).
- **Seed Data:** Katalog awal Herbalife dimuat otomatis saat instalasi pertama dari `app/src/main/assets/seed_catalog.json` melalui `RoomDatabase.Callback`.
- **Inventory Rule:** Pelacakan stok kaleng utuh 1:1 (tanpa hitung gram/scoop).

## 3. Aturan UI/UX Ramah Pengguna Senior (Mother-Friendly)
- **Light Mode Terkunci:** Jangan buat Dark Mode toggle. Gunakan palet *Playful & Calm* dari `docs/DESIGN.md`.
- **Bahasa Indonesia 100%:** Seluruh label tombol, navigasi, pesan error, empty state, dan format tanggal wajib memakai Bahasa Indonesia yang natural dan singkat.
- **Target Sentuh Lega:** Minimal `48.dp` untuk semua tombol, input, dan item interaktif (`56.dp` untuk CTA utama dan baris list). Checkbox tahapan penyajian (`Aloe` -> `Teh` -> `Shake`) berukuran `28.dp`.
- **Tanpa Ikon Polos:** Semua tombol aksi penting dan 4 tab Bottom Navigation (*Hari Ini*, *Belum Bayar*, *Pelanggan*, *Rekap*) wajib menampilkan **ikon + label teks**.
- **Keterbacaan Angka:** Semua nominal Rupiah, stok kaleng, dan berat badan wajib memakai `fontFeatureSettings = "tnum"` (tabular numerals) agar sejajar lurus.
- **Tahan Font Besar:** Hindari hardcode tinggi kartu (`Modifier.height()`). Gunakan `heightIn(min = ...)` dan pastikan layout tidak terpotong pada `fontScale = 1.3f` dan lebar layar `360.dp`.
- **Safe Area & Keyboard:** Selalu gunakan `innerPadding` dari `Scaffold`, `navigationBarsPadding()`, dan `imePadding()` pada form/Bottom Sheet.

## 4. Antislop Override untuk Android Compose
Skill di `.agents/skills/` (`antislop`, `antislop-ui`, `antislop-code`, `antislop-human`) berlaku aktif dengan penyesuaian berikut:
- **Mode Default:** Jalankan `antislop` dalam mode `during` secara otomatis di setiap sesi. Jangan berhenti untuk bertanya pilihan mode 1/2.
- **Adaptasi Aturan Web ke Native Android:** Aturan Delivery Gate khusus web (R-32, R-39, R-40 seperti `cursor: pointer`, `<html lang>`, `<title>`, `fetchpriority`, dan `Tab/Escape` browser) diadaptasikan menjadi standar Jetpack Compose:
    - Gunakan `Modifier.semantics` dan `contentDescription` untuk aksesibilitas.
    - Pastikan tidak ada tombol mati, data dummy palsu, atau KPI dekoratif.
    - Setiap layar data wajib memiliki *Empty State* yang jelas + 1 aksi utama, *Loading State*, dan *Error State*.
    - Jangan gunakan warna default template Android Studio (`Purple80`, `Purple40`, `Pink80`) atau emoji dekoratif di UI/komentar kode.

## 5. Verifikasi & Hygiene
- Tulis komentar kode hanya untuk menjelaskan *mengapa* (aturan bisnis/edge case), bukan mengulang kode atau menulis banner dekoratif (`antislop-code`).
- Setelah menyelesaikan setiap fase atau perubahan fitur, wajib jalankan kompilasi di terminal Windows:
  `.\gradlew.bat assembleDebug`
- Pastikan hasil build `BUILD SUCCESSFUL` tanpa error sebelum melaporkan tugas selesai.

## Antislop Override untuk Android Jetpack Compose
- Gunakan antislop dalam mode `during` secara default (tidak perlu bertanya mode 1/2 di setiap sesi).
- Untuk aturan web di Delivery Gate (R-32, R-39, R-40 seperti `cursor: pointer`, `<html lang>`, `fetchpriority`, `Tab/Escape` browser), adaptasikan ke standar native Android Jetpack Compose (`Modifier.semantics`, `contentDescription`, `imePadding()`, `navigationBarsPadding()`, dan `@Preview(fontScale = 1.3f)`).
- Sumber kebenaran utama tetap `docs/PRD.md`, `docs/DESIGN.md`, dan `docs/katalog_herbalife.md`.