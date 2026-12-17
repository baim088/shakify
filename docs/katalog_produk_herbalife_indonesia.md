# Katalog Produk Herbalife Indonesia (Seed Data POS & Stok)

**Sumber Referensi:** Situs Resmi Herbalife Indonesia (`herbalife.com/id-id`)  
**Catatan Penggunaan:**  
* Seluruh produk di bawah ini dimuat sebagai *seed data* awal saat aplikasi pertama kali di-install.
* Nominal harga (`default_price`) bersifat **placeholder** dan wajib disesuaikan dengan harga jual aktual di Rumah Sehat melalui menu *Pengaturan Menu & Harga*.
* *Coach* dapat menonaktifkan varian yang tidak sedang dijual lewat toggle `is_active` agar layar kasir tetap ringkas.

---

## 1. Kategori `SERVING_MAIN` (Menu Seduhan Utama / Harian)

### A. Paket & Satuan Dasar
| Kode | Nama Menu | Keterangan | Kode Warna (`color_hex`) |
|---|---|---|---|
| `SRV-PKT-01` | Paket Harian Lengkap | 3 Tahap: Aloe + Teh + Shake | `#2E7D32` (Hijau Herbalife) |
| `SRV-SHK-00` | Shake Satuan | Hanya 1 gelas Formula 1 Shake | `#388E3C` (Hijau Muda) |
| `SRV-ALO-00` | Aloe Satuan | Hanya 1 gelas Herbal Aloe Concentrate | `#66BB6A` (Hijau Aloe) |
| `SRV-TEA-00` | Teh Satuan | Hanya 1 gelas Teh (Herbal / NRG / Green Tea) | `#8D6E63` (Cokelat Teh) |

### B. Varian Rasa Formula 1 Nutritional Shake Mix (550g)
*Digunakan sebagai pilihan varian rasa di layar kasir sekaligus terhubung ke indikator stok kaleng segel.*

| SKU Resmi | Nama Varian | Kode Warna (`color_hex`) |
|---|---|---|
| `0120` | Dutch Chocolate | `#5D4037` (Cokelat Tua) |
| `0120` | French Vanilla | `#FBC02D` (Kuning Krem) |
| `0120` | Wild Berry | `#C2185B` (Merah Berry) |
| `1029` | Cookies and Cream | `#616161` (Abu-abu Gelap) |
| `0120` | Mint Chocolate | `#00897B` (Hijau Mint) |
| `0120` | Cafe Latte | `#A1887F` (Cokelat Kopi) |

### C. Varian Herbal Aloe Concentrate (473ml)
| SKU Resmi | Nama Varian | Kode Warna (`color_hex`) |
|---|---|---|
| `0238` | Herbal Aloe Concentrate — Original | `#43A047` (Hijau Segar) |
| `2631` | Herbal Aloe Concentrate — Mandarin | `#FB8C00` (Oranye Mandarin) |
| `1065` | Herbal Aloe Concentrate — Mango | `#FFB300` (Kuning Mangga) |

### D. Varian Teh & Minuman Energi
| SKU Resmi | Nama Varian | Kode Warna (`color_hex`) |
|---|---|---|
| `2121` | Herbal Concentrate — Honey Ginger (102g) | `#D84315` (Oranye Jahe) |
| `0237` | N.R.G. Nature's Raw Guarana Instant Tea (60g) | `#6D4C41` (Cokelat Guarana) |
| `0084` | Green Tea Pomegranate (48g) | `#AD1457` (Merah Delima) |

---

## 2. Kategori `SERVING_ADDON` (Additional / Booster per Scoop)
*Ditampilkan sebagai tombol chip/toggle cepat di bawah pilihan Shake. Mendukung `qty > 1` (misal double scoop PPP).*

| SKU Resmi | Nama Additional | Kemasan Kaleng | Kode Warna (`color_hex`) |
|---|---|---|---|
| `0242` | Personalized Protein Powder (PPP) | 240g | `#1976D2` (Biru Protein) |
| `2864` | Herbalife Mixed Fiber (Rasa Apel) | 210g | `#689F38` (Hijau Apel) |
| `0056` | Collagen Plus Powder (Rasa Jeruk) | 300g | `#F57C00` (Oranye Collagen) |

---

## 3. Kategori `RETAIL_UNIT` (Produk Kaleng / Botol Utuh Bawa Pulang)
*Terhubung langsung (`inventory_item_id`) ke tabel `inventory_items`. Setiap penjualan produk ini otomatis mengurangi `sealed_qty` sebesar `qty` pembelian (1:1).*

| SKU Resmi | Nama Produk Utuh | Kemasan | Kategori Stok |
|---|---|---|---|
| `0120` | Formula 1 Shake Mix — Dutch Chocolate | Kaleng 550g | Shake |
| `0120` | Formula 1 Shake Mix — French Vanilla | Kaleng 550g | Shake |
| `0120` | Formula 1 Shake Mix — Wild Berry | Kaleng 550g | Shake |
| `1029` | Formula 1 Shake Mix — Cookies and Cream | Kaleng 550g | Shake |
| `0120` | Formula 1 Shake Mix — Mint Chocolate | Kaleng 550g | Shake |
| `0120` | Formula 1 Shake Mix — Cafe Latte | Kaleng 550g | Shake |
| `0238` | Herbal Aloe Concentrate — Original | Botol 473ml | Aloe |
| `2631` | Herbal Aloe Concentrate — Mandarin | Botol 473ml | Aloe |
| `1065` | Herbal Aloe Concentrate — Mango | Botol 473ml | Aloe |
| `2121` | Herbal Concentrate — Honey Ginger | Botol 102g | Teh |
| `0237` | N.R.G. Instant Tea Raw Guarana | Botol 60g | Teh |
| `0084` | Green Tea Pomegranate | Botol 48g | Teh |
| `0242` | Personalized Protein Powder (PPP) | Kaleng 240g | Booster |
| `2864` | Herbalife Mixed Fiber (Apple) | Kaleng 210g | Booster |
| `0056` | Collagen Plus Powder (Orange) | Kaleng 300g | Booster |