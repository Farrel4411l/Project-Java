# Rancangan Aplikasi 1 Halaman (P9) — Pencatatan Prospek B2B & Follow-Up PT Teknotama Prakarsa Mulia

**Mahasiswa:** Muhammad Farrel Haidar (NIM: 54240178) | **Prodi:** S1 Teknik Informatika, IBIKKG | **Dosen:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.

## 1. Siapa & Di Mana
- **Pengguna Tunggal (Single User):** **Pak Bram Bravo**, CEO **PT Teknotama Prakarsa Mulia** (sekaligus mentor magang).
- **Lokasi Operasional & Pertemuan:** Perusahaan beroperasi secara **virtual** (tanpa kantor fisik tetap); wawancara verifikasi kebutuhan dijadwalkan di **Kampus IBI Kwik Kian Gie (IBIKKG), Selasa, 1 Desember 2026**.

## 2. Masalah Saat Ini (Dalam Angka)
- Pencatatan prospek klien B2B saat ini masih dilakukan manual pada aplikasi **Notes HP** dengan jumlah rata-rata **±3 prospek B2B per bulan** *(Perkiraan awal — menunggu verifikasi wawancara Selasa, 1 Desember 2026, karena selama ini masih mengandalkan relasi CEO dan tim marketing tanpa kampanye daring)*.
- Catatan teks bebas menyulitkan pelacakan status tahapan (`New Lead` hingga `Won`/`Lost`), pencarian ringkasan kebutuhan teknis (BOQ/lokasi), dan pemantauan jadwal *follow-up* yang sudah jatuh tempo.

## 3. Fitur Utama & Tambahan (Kegiatan Pengguna)
| Kategori | Fitur (Kegiatan Pengguna) | Milestone |
| :--- | :--- | :--- |
| **Inti 1** | Melihat seluruh daftar prospek B2B dalam tabel yang terurut dari jadwal *follow-up* terdekat / input terbaru di atas. | P10 |
| **Inti 2** | Mencatat prospek B2B baru dengan validasi ketat (nama perusahaan wajib, min. 1 kontak Email/WA valid, kategori, status, tanggal `YYYY-MM-DD`). | P11 |
| **Inti 3** | Mengubah rincian prospek dan memperbarui tahapan status pipeline (`New Lead`, `Contacted`, `Site Survey`, `Quotation`, `Won`, `Lost`). | P12 |
| **Inti 4** | Menghapus prospek salah input dengan dialog konfirmasi eksplisit yang menampilkan nama perusahaan. | P12 |
| **Inti 5** | Mencari prospek berdasarkan nama perusahaan, PIC, atau lokasi serta menyaring menurut status pipeline. | P12 |
| **Pemanis** | Panel ringkasan KPI atas, pengurutan klik kepala kolom (`TableRowSorter`), ekspor CSV UTF-8 BOM, dan pewarnaan status + pengingat merah jatuh tempo. | P12 |

## 4. Rancangan Basis Data (`data/schema.sql`)
Disimpan lokal lintas platform pada jalur relatif `data/teknotama_crm.db` (SQLite) dengan tabel tunggal `leads`:
- `id` (`INTEGER PRIMARY KEY AUTOINCREMENT`), `company_name` (`TEXT NOT NULL`), `pic_name` (`TEXT`), `email` (`TEXT`), `whatsapp` (`TEXT`), `location` (`TEXT`), `service_category` (`TEXT NOT NULL`), `status` (`TEXT NOT NULL DEFAULT 'New Lead'`), `followup_date` (`TEXT`), `boq_summary` (`TEXT`), `sales_notes` (`TEXT`), `created_at` (`TEXT NOT NULL`), `updated_at` (`TEXT NOT NULL`).

## 5. Sketsa Antarmuka Desktop (`sketsa.jpg`)
![Wireframe Desktop Java Swing Aplikasi Prospek B2B PT Teknotama Prakarsa Mulia](sketsa.jpg)

## 6. Batasan Tegas (Di Luar Lingkup)
Aplikasi ini **tidak mencakup**: (1) fitur Login / autentikasi multi-user (khusus satu pengguna: Pak Bram Bravo); (2) AI Lead Scoring / LLM API; (3) pengiriman WhatsApp atau Email otomatis (WA API / SMTP); (4) sinkronisasi Google Sheets, cloud database, atau server web; dan (5) modul Marketing (Outbound, Riset Website/RSS, Marketing Funnel, AI Case Study, maupun Master Harga).
