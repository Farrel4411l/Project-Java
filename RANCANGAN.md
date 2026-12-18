# Rancangan Aplikasi 1 Halaman (P9) — Pencatatan Prospek B2B & Follow-Up PT Teknotama Prakarsa Mulia (`TCRM` v2.1)

**Mahasiswa:** Muhammad Farrel Haidar (NIM: 54240178) | **Prodi:** S1 Teknik Informatika, IBIKKG | **Dosen:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.

## 1. Siapa & Di Mana
- **Kelompok Pengguna (Multi-User Tim Marketing):** **Pengguna A (Pak Bram Bravo)** dan **Pengguna B (Anggota Tim Marketing)** PT Teknotama Prakarsa Mulia (fokus layanan infrastruktur jaringan internet, instalasi hotspot/Wi-Fi, dan CCTV).
- **Lokasi Operasional & Pertemuan:** Perusahaan beroperasi secara **virtual** sehingga sinkronisasi basis data online dan akses foto bukti antarperangkat menjadi krusial. Wawancara kebutuhan telah dilaksanakan di **Kampus IBI Kwik Kian Gie (IBIKKG), Selasa, 1 Desember 2026**.

## 2. Masalah Saat Ini (Dalam Angka)
- **Sumber Prospek & Volume:** Masih mengandalkan referensi mulut ke mulut (*word-of-mouth*) tanpa kampanye digital; rata-rata klien *deal* hanya **5–6 klien per 2–3 bulan (±2–3 klien/bulan)**, sedangkan prospek gagal *closing* (*loss*) mencapai **20–30 prospek per semester (±4–5 prospek/bulan)**.
- **Empat Akar Kendala:** (a) riwayat *follow-up* manual membuat tim lupa progres & mengulang pertanyaan ke klien; (b) catatan terpisah antaranggota tim virtual; (c) alasan kendala tiap kunjungan tidak terdokumentasi untuk evaluasi bulanan; (d) foto bukti & status dokumentasi lapangan tercecer di WhatsApp sehingga menghambat penagihan.

## 3. Fitur Utama, Two-Tier Storage & Kecerdasan Buatan (Prioritas Monotonik)
| Prioritas | Fitur (Kegiatan Pengguna) | Milestone |
| :--- | :--- | :--- |
| **Tinggi** | Login multi-user (`Pengguna A` & `B`), sinkronisasi online Supabase PostgreSQL, tampil prospek terurut *follow-up* terdekat, CRUD + validasi ketat (`BR-01..04`) + cleanup storage, 6 tahapan Trello/Redmine, timeline `followup_logs`, & catat kendala. | P10–P12 |
| **Sedang** | Status dokumentasi penagihan + **Two-Tier Foto Bukti** (.jpg/.jpeg/.png/.webp maks. 5 MB ke *private bucket* Supabase Storage + Signed URL, `BR-07`), cari *real-time* (`ILIKE`) & filter status, 4 kartu KPI + sorotan jatuh tempo, serta **AI #1 Follow-Up Assistant** (`BR-06`). | P12 |
| **Rendah** | Urutkan kolom tabel (`TableRowSorter`), Evaluasi Closing deterministik (`Closing Rate %`, `BR-05`), **AI #2 Blocker & Closing Insight** (klaster semantik kendala + 3 rekomendasi aksi), dan ekspor CSV UTF-8 BOM. | P12 |

## 4. Rancangan Basis Data Two-Tier (`data/schema_postgres.sql` + Object Storage)
Terpusat di **Supabase PostgreSQL** (JDBC SSL — 4 tabel relasional 3NF) & **Supabase Storage** (*private bucket* `lead-docs`):
- **`users`** (`id`, `username`, `full_name`, `email`, `password_hash`, `role`, `created_at`).
- **`leads`** (17 kolom termasuk `doc_status`, `assigned_to -> users`, `updated_by -> users`) + 3 indeks.
- **`followup_logs`** (`id`, `lead_id -> leads CASCADE`, `author_id -> users`, `log_date`, `note_content`, `created_at`) + `idx_logs_lead_id`.
- **`lead_attachments`** (`id`, `lead_id -> leads CASCADE`, `uploaded_by -> users`, `file_name`, `mime_type`, `file_size_bytes <= 5242880`, `storage_bucket`, `storage_path`, `caption`, `uploaded_at`) — pointer metadata, 0 `BYTEA` (`BR-07`).

## 5. Sketsa Antarmuka Desktop (`sketsa.jpg`)
![Wireframe Desktop Java Swing Aplikasi Prospek B2B PT Teknotama Prakarsa Mulia](sketsa.jpg)

## 6. Batasan Tegas (Di Luar Lingkup)
Aplikasi desktop Java ini **tidak mencakup**: (1) modul Digital Marketing, *web scraping*, SEO, maupun AI *auto-prospecting*; (2) pengiriman pesan SMTP/WhatsApp otomatis tanpa tinjauan manusia (**AI bersifat *human-in-the-loop* sesuai `BR-06`**); (3) akses berbasis mobile/web serta unggah/streaming video berdurasi panjang (media fokus pada foto bukti `.jpg/.jpeg/.png/.webp` maks. 5 MB); dan (4) generator laporan presentasi PowerPoint (PPT) atau PDF manajemen eksternal.
