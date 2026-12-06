# Rancangan Aplikasi 1 Halaman (P9) — Pencatatan Prospek B2B & Follow-Up PT Teknotama Prakarsa Mulia

**Mahasiswa:** Muhammad Farrel Haidar (NIM: 54240178) | **Prodi:** S1 Teknik Informatika, IBIKKG | **Dosen:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.

## 1. Siapa & Di Mana
- **Pengguna Tunggal (Single User):** **Pak Bram Bravo — Marketing PT Teknotama Prakarsa Mulia (fokus layanan infrastruktur jaringan internet, instalasi hotspot/Wi-Fi, dan CCTV)**, sekaligus mentor magang mahasiswa.
- **Lokasi Operasional & Pertemuan:** Perusahaan beroperasi secara **virtual** (tanpa kantor fisik tetap). Wawancara verifikasi kebutuhan telah dilaksanakan di **Kampus IBI Kwik Kian Gie (IBIKKG), Selasa, 1 Desember 2026**.

## 2. Masalah Saat Ini (Dalam Angka)
- **Sumber Prospek:** Seluruh prospek B2B saat ini masih mengandalkan referensi mulut ke mulut (*word-of-mouth*) tanpa kampanye digital terstruktur.
- **Volume Deal & Loss Terverifikasi:** Rata-rata klien yang berhasil *deal* hanya **5–6 klien per 2–3 bulan (±2–3 klien/bulan)**, sementara prospek potensial yang gagal *closing* (*loss*) mencapai **20–30 prospek per semester (±4–5 prospek/bulan)**.
- **Tiga Kendala Utama Proses Manual (Notes HP & WhatsApp):**
  - **(a)** Riwayat *follow-up* dan status komunikasi masih dicatat manual sehingga tim sering lupa progres terakhir dan mengulang pertanyaan yang sama ke klien.
  - **(b)** Tidak ada catatan alasan kendala pada tiap kunjungan/tahapan untuk bahan evaluasi *closing* bulanan maupun tahunan.
  - **(c)** Dokumentasi pekerjaan lapangan masih dikirim manual lewat WhatsApp sehingga memperlambat proses penagihan (*invoicing*).

## 3. Fitur Utama & Tambahan (Kegiatan Pengguna)
| Kategori | Fitur (Kegiatan Pengguna) | Milestone |
| :--- | :--- | :--- |
| **Inti 1** | Melihat seluruh daftar prospek B2B dalam tabel yang terurut dari jadwal *follow-up* terdekat / input terbaru di atas. | P10 |
| **Inti 2** | Mencatat prospek B2B baru dengan validasi ketat (nama perusahaan wajib, min. 1 kontak Email/WA valid, kategori, status, tanggal `YYYY-MM-DD`). | P11 |
| **Inti 3** | Mengubah rincian prospek, memperbarui tahapan status pipeline (`New Lead` s.d. `Won`/`Lost`), serta mencatat kendala tiap kunjungan dan status dokumentasi tagihan. | P12 |
| **Inti 4** | Menghapus prospek salah input dengan dialog konfirmasi eksplisit yang menampilkan nama perusahaan. | P12 |
| **Inti 5** | Mencari prospek berdasarkan nama perusahaan, PIC, atau lokasi serta menyaring menurut status pipeline. | P12 |
| **Pemanis** | Panel KPI atas, panel pratinjau riwayat komunikasi & evaluasi *closing* bulanan/tahunan, sorting kolom (`TableRowSorter`), ekspor CSV UTF-8 BOM, dan pewarnaan status + pengingat merah jatuh tempo. | P12 |

## 4. Rancangan Basis Data (`data/schema.sql`)
Disimpan lokal lintas platform pada jalur relatif `data/teknotama_crm.db` (SQLite) dengan tabel tunggal `leads`:
- `id` (`INTEGER PRIMARY KEY AUTOINCREMENT`), `company_name` (`TEXT NOT NULL`), `pic_name` (`TEXT`), `email` (`TEXT`), `whatsapp` (`TEXT`), `location` (`TEXT`), `service_category` (`TEXT NOT NULL`), `status` (`TEXT NOT NULL DEFAULT 'New Lead'`), `followup_date` (`TEXT`), `boq_summary` (`TEXT`), `blocker_reason` (`TEXT`), `doc_status` (`TEXT NOT NULL`), `sales_notes` (`TEXT`), `created_at` (`TEXT NOT NULL`), `updated_at` (`TEXT NOT NULL`).

## 5. Sketsa Antarmuka Desktop (`sketsa.jpg`)
![Wireframe Desktop Java Swing Aplikasi Prospek B2B PT Teknotama Prakarsa Mulia](sketsa.jpg)

## 6. Batasan Tegas (Di Luar Lingkup)
Aplikasi desktop Java *offline* ini **tidak mencakup**: (1) usulan pengembangan jangka panjang narasumber, yaitu **login multi-user berbasis web/mobile**, **AI auto-email *follow-up***, serta ***upload* file foto/video dokumentasi lapangan ke server/cloud**; (2) modul Digital Marketing & AI Prospecting / SEO / Outbound / Riset Website / Funnel / Case Study / Master Harga; (3) pengiriman WhatsApp atau Email otomatis (WA API / SMTP) serta AI Lead Scoring; (4) sinkronisasi Google Sheets, cloud database, atau server web; dan (5) generator laporan presentasi PowerPoint (PPT) maupun PDF manajemen eksternal.
