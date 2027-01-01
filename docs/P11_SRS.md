# Software Requirements Specification (SRS) — Version 2.1

**Aplikasi:** Aplikasi Pencatatan Prospek B2B & Jadwal Follow-Up Proyek IT PT Teknotama Prakarsa Mulia (`TCRM`)  
**Versi:** Version 2.1 approved  
**Disusun oleh:** Muhammad Farrel Haidar (NIM: 54240178) — S1 Teknik Informatika, IBIKKG  
**Dosen Pengampu:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.  
**Mitra / Kelompok Pengguna:** Tim Marketing PT Teknotama Prakarsa Mulia (Pengguna A: Pak Bram Bravo & Pengguna B: Tim Marketing)  
**Penyimpanan Two-Tier & AI:** Storage #1: Supabase Storage (*Private Bucket* `lead-docs`) | Storage #2: Supabase PostgreSQL (4 Tabel 3NF) | Google Gemini API  
**Repository Target:** https://github.com/Farrel4411l/Project-Java.git  
**Tanggal:** 18 Desember 2026

---

## Revision History
| Name | Date | Reason For Changes | Version |
| :--- | :--- | :--- | :--- |
| Muhammad Farrel Haidar | 29 Nov 2026 | Draf awal spesifikasi kebutuhan berdasarkan rancangan P9 | 0.1 |
| Muhammad Farrel Haidar | 6 Des 2026 | Penyeragaman kode `SRS.TCRM`, peran Marketing, dan 1.5 References | 1.1 approved |
| Muhammad Farrel Haidar | 18 Des 2026 | Upgrade v2.0: Supabase PostgreSQL multi-user, prioritas monotonik & 2 Fitur Gemini AI | 2.0 approved |
| Muhammad Farrel Haidar | 18 Des 2026 | **Upgrade v2.1:** Penambahan Two-Tier Object Storage foto bukti lapangan (Supabase Storage + tabel metadata `lead_attachments`, `BR-07`, `SRS-016` -> total `SRS-001..025`) & pembaruan seluruh diagram | **2.1 approved** |

---

## 1. Introduction

### 1.1 Purpose & 1.2 Document Conventions (Monotonic Priority)
Dokumen SRS versi 2.1 ini menspesifikasikan seluruh kebutuhan fungsional, antarmuka eksternal, aturan bisnis, model analisis visual, dan kebutuhan non-fungsional untuk aplikasi desktop Teknotama B2B CRM (`TCRM`) berbasis Java 17+ Swing, Supabase Two-Tier Storage (PostgreSQL 4 tabel + Object Storage), serta integrasi 2 fitur Gemini AI.
- **Kode & Prioritas Monotonik (Kecil = Lebih Penting):** Seluruh kebutuhan diurutkan ketat dari Tinggi -> Sedang -> Rendah tanpa loncatan prioritas: **Tinggi** (`UR-001..005` / `SRS-001..014`), **Sedang** (`UR-006..008` / `SRS-015..021`, mencakup Foto Bukti Storage pada `SRS-016` dan AI #1 pada `SRS-021`), dan **Rendah** (`UR-009..010` / `SRS-022..025`, mencakup Sorting, Evaluasi Closing, AI #2 pada `SRS-024`, dan Ekspor CSV pada `SRS-025`).

### 1.3 Intended Audience & 1.4 Product Scope
Ditujukan bagi Dosen Pengampu (Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.), pengembang/QA (Muhammad Farrel Haidar), dan mitra pengguna (Pak Bram Bravo & Tim Marketing). Lingkup mencakup sinkronisasi multi-user, CRUD pipeline tervalidasi, riwayat interaksi lintas pengguna, dokumentasi foto bukti instalasi Two-Tier, 2 fitur bantu Gemini AI (*human-in-the-loop*), evaluasi *closing*, dan ekspor CSV UTF-8 BOM. *Web scraping*, *auto-blasting*, aplikasi mobile/web, streaming video, dan generator PPT/PDF berada di luar lingkup.

### 1.5 References (Matriks Traceability & Prioritas Monotonik ke `P10_URS` v2.1)
| Kode URS | Prioritas | Ringkasan Kebutuhan (`P10_URS` v2.1) | Kode SRS Turunan |
| :--- | :---: | :--- | :--- |
| `UR.TCRM.01-001` | Tinggi | Login multi-user (A & B), sinkronisasi online Supabase PostgreSQL, dan tabel prospek terurut prioritas. | `SRS.TCRM.01-001..004` |
| `UR.TCRM.01-002` | Tinggi | CRUD prospek B2B (`assigned_to` & `updated_by`), validasi ketat `BR-01..04`, dan konfirmasi hapus + cleanup. | `SRS.TCRM.01-005..010` |
| `UR.TCRM.01-003` | Tinggi | Pelacakan 6 status pipeline ala Trello/Redmine & aturan tanggal *follow-up* aktif/tertutup. | `SRS.TCRM.01-011..012` |
| `UR.TCRM.01-004` | Tinggi | Riwayat log komunikasi bertanggal lintas pengguna (`followup_logs` + `author_id`) & panel pratinjau. | `SRS.TCRM.01-013` |
| `UR.TCRM.01-005` | Tinggi | Pencatatan khusus alasan kendala kunjungan/tahapan (`blocker_reason`) untuk *stuck*/*loss*. | `SRS.TCRM.01-014` |
| `UR.TCRM.01-006` | Sedang | Status administratif dokumentasi penagihan & unggah/pratinjau/hapus foto bukti lapangan (Two-Tier Storage — `BR-07`). | `SRS.TCRM.01-015..016` |
| `UR.TCRM.01-007` | Sedang | Pencarian *real-time* *case-insensitive* (Perusahaan/PIC/Lokasi) & filter status pipeline. | `SRS.TCRM.01-017..018` |
| `UR.TCRM.01-008` | Sedang | 4 Kartu KPI, badge warna status, sorotan jatuh tempo & AI #1 Follow-Up Assistant (`BR-06`). | `SRS.TCRM.01-019..021` |
| `UR.TCRM.01-009` | Rendah | Sorting kolom tabel, Evaluasi Closing deterministik (`BR-05`) & AI #2 Blocker & Closing Insight. | `SRS.TCRM.01-022..024` |
| `UR.TCRM.01-010` | Rendah | Ekspor daftar prospek ke berkas CSV UTF-8 BOM siap buka di Microsoft Excel. | `SRS.TCRM.01-025` |
| `NFR.TCRM.01-001` | Tinggi | JDBC SSL, `PreparedStatement`, `PBKDF2`, *Private Bucket* + *Signed URL* (`0` `BYTEA`), `config.properties` gitignored. | Bagian 5.3 |
| `NFR.TCRM.01-002` | Tinggi | Portabilitas Windows, Linux/Ubuntu, macOS via Java 17 Swing Layout Manager & fat JAR. | Bagian 2.4, 2.5, 5.4 |
| `NFR.TCRM.01-003` | Sedang | Sync < 2 detik, `SwingWorker` non-blocking & *Graceful Degradation* bila Gemini/Storage tidak aktif. | Bagian 5.1, 5.4 |
| `NFR.TCRM.01-004` | Rendah | Keterujian 4-tier (4 kontrak DAO terpisah) untuk JUnit 5 offline independen. | Bagian 5.4 |

---

## 2. Overall Description

### 2.1 Product Perspective (Two-Tier Storage + Gemini AI)
`TCRM` v2.1 menerapkan **Client-Cloud Thin-Integration** dengan pemisahan penyimpanan dua lapis sesuai standar industri: berkas gambar biner diunggah langsung lewat HTTPS ke **Supabase Object Storage** (*private bucket* `lead-docs`), sedangkan PostgreSQL hanya menyimpan jalur (`storage_path`) dan metadata pada tabel `lead_attachments`. Seluruh operasi komunikasi data dan AI dipisahkan dari *Event Dispatch Thread* menggunakan `SwingWorker`.

### 2.2–2.5 Operating Environment & Design Constraints
- Melayani pengguna kolaboratif Tim Marketing (Pengguna A: Pak Bram Bravo & Pengguna B: Tim Marketing) di Windows 10/11, Linux (Ubuntu), dan macOS dengan Java 17+, RAM minimal 4 GB, layar minimal 1280 x 720 piksel, dan koneksi internet.
- `0` pemakaian `setLayout(null)`, eksekusi jaringan via `SwingWorker`, kredensial DB/Storage/AI disimpan di `config.properties` (dikecualikan `.gitignore`, template `config.example.properties`), dan dipaketkan ke `target/teknotama-crm.jar`.

---

## 3. External Interface Requirements

### 3.1 User Interfaces
1. `LoginDialog`: Autentikasi Pengguna A/B (`username` + `password` hash `PBKDF2WithHmacSHA256`).
2. `MainFrame`: Header sesi, tombol `Sinkronkan` & `Ganti Pengguna / Logout`, 4 kartu KPI, toolbar mencakup **`Foto Bukti`** & **`Bantu Follow-Up (AI)`**, `JTable` 11 kolom + `JSplitPane` panel detail & timeline `followup_logs`.
3. `LeadFormDialog`: Berbasis `GridBagLayout`, dropdown `assigned_to`, input kendala & `doc_status`, serta tombol `+ Catat Log Follow-Up Hari Ini`.
4. `AttachmentDialog` **(BARU v2.1):** `JSplitPane` horizontal berisi daftar lampiran (`Nama Berkas`, `Ukuran`, `Caption`, `Pengunggah`, `Waktu Unggah`), tombol `Unggah Foto Bukti` (<= 5 MB), pratinjau gambar *Signed URL* (300 detik), dan tombol `Hapus Lampiran` anti-*orphan*.
5. `AiAssistantDialog`: Ringkasan handover 2 kalimat & tab draf WA/Email siap salin (`BR-06`).
6. `ClosingEvaluationDialog`: Metrik deterministik (`BR-05`) + panel tab `AI Blocker & Closing Insight`.

### 3.3–3.4 Software & Communications Interfaces
| Komponen / Layanan | Protokol / Port | Peran & Pertukaran Data |
| :--- | :--- | :--- |
| Supabase PostgreSQL Cloud (Storage #2) | JDBC `42.7.4` over TLS/SSL (Port 5432 / 6543, `sslmode=require&prepareThreshold=0`) | Menyimpan 4 tabel relasional 3NF (`users`, `leads`, `followup_logs`, `lead_attachments`). Khusus lampiran, hanya menyimpan `storage_path` dan metadata (`0` `BYTEA`). |
| Supabase Storage REST API (Storage #1) | HTTPS REST (Port 443, Java 17 `HttpClient`) | *Private bucket* `lead-docs` menyimpan berkas biner foto bukti instalasi (`POST` upload, `POST` create signed URL sementara, `DELETE` cleanup objek). |
| Google Gemini API | HTTPS REST JSON (Port 443, Java 17 `HttpClient`, timeout 15s) | Menerima prompt terstruktur konteks lead/logs (AI #1) atau `blocker_reason` (AI #2) dan mengembalikan JSON terstruktur. |
| FlatLaf 3.5.2, Gson 2.11 & Excel/Calc | Lokal JVM & Berkas `.csv` (UTF-8 BOM) | Tema UI lintas OS, parsing JSON aman, dan ekspor CSV RFC 4180. |

---

## 4. System Features (Urutan Prioritas Monotonik: `SRS-001` s.d. `SRS-025`)

### 4.1 Autentikasi Multi-User, Sinkronisasi Supabase & Daftar Prioritas [PRIORITAS: TINGGI]
Memenuhi `UR.TCRM.01-001` (`Benefit: 9, Penalty: 9, Cost: 4, Risk: 3`):
- `SRS.TCRM.01-001`: Membaca `config.properties` eksternal, terhubung ke Supabase PostgreSQL (JDBC SSL), dan menginisialisasi skema 4 tabel (`users`, `leads`, `followup_logs`, `lead_attachments`) secara idempoten.
- `SRS.TCRM.01-002`: Menyediakan `LoginDialog` untuk memverifikasi `username` & `password` hash PBKDF2 terhadap tabel `users` dan menyimpan sesi Pengguna A/B.
- `SRS.TCRM.01-003`: Memuat seluruh prospek (JOIN nama `assigned_to` & `updated_by`) ke `JTable` dengan tombol `Sinkronkan` dan *auto-refresh polling* 30 detik (non-blocking `SwingWorker`).
- `SRS.TCRM.01-004`: Mengurutkan daftar awal agar prospek aktif dengan tanggal *follow-up* terdekat/lewat berada di baris paling atas, diikuti aktif tanpa tanggal, lalu `Won`/`Lost` terbaru.

### 4.2 Manajemen Data Prospek B2B Tervalidasi (CRUD Multi-User) [PRIORITAS: TINGGI]
Memenuhi `UR.TCRM.01-002` (`Benefit: 9, Penalty: 9, Cost: 4, Risk: 3`):
- `SRS.TCRM.01-005`: Menyediakan `LeadFormDialog` (`GridBagLayout`) untuk tambah/ubah atribut prospek lengkap termasuk dropdown penanggung jawab (`assigned_to`).
- `SRS.TCRM.01-006`: Menolak penyimpanan bila *Nama Perusahaan* kosong/spasi saja (`BR-01`).
- `SRS.TCRM.01-007`: Mewajibkan minimal 1 kontak valid (Email atau WhatsApp awalan `+`, `08`, `62` sepanjang 10–15 digit — `BR-01`).
- `SRS.TCRM.01-008`: Memvalidasi 6 kategori layanan standar Teknotama (`BR-04`) dan 6 tahapan pipeline.
- `SRS.TCRM.01-009`: Memperbarui otomatis `updated_at` dan `updated_by` (ID sesi aktif) pada setiap pembaruan prospek.
- `SRS.TCRM.01-010`: Menampilkan dialog konfirmasi eksplisit menyebut nama perusahaan sebelum menghapus prospek, membersihkan objek foto di Supabase Storage terlebih dahulu, lalu menghapus baris di PostgreSQL (`ON DELETE CASCADE` untuk logs & metadata attachments).

### 4.3 Pelacakan 6 Tahapan Pipeline & Aturan Tanggal [PRIORITAS: TINGGI]
Memenuhi `UR.TCRM.01-003` (`Benefit: 9, Penalty: 8, Cost: 3, Risk: 2`):
- `SRS.TCRM.01-011`: Mendukung tepat 6 status pipeline: `New Lead`, `Contacted`, `Site Survey`, `Quotation`, `Won`, `Lost`.
- `SRS.TCRM.01-012`: Mewajibkan Tanggal Follow-Up kalender valid `YYYY-MM-DD` (`ResolverStyle.STRICT`) untuk 4 status aktif dan mengizinkan kosong untuk `Won`/`Lost` (`BR-02`, `BR-03`).

### 4.4 Riwayat Komunikasi Multi-User & Kendala Kunjungan [PRIORITAS: TINGGI]
Memenuhi `UR.TCRM.01-004` & `UR.TCRM.01-005` (`Benefit: 9, Penalty: 8, Cost: 3, Risk: 2`):
- `SRS.TCRM.01-013`: Menyimpan setiap catatan komunikasi baru pada tabel `followup_logs` (`lead_id`, `author_id`, `log_date`, `note_content`) tanpa menimpa log lama serta menampilkannya kronologis dengan nama penulis pada panel pratinjau `JSplitPane`.
- `SRS.TCRM.01-014`: Menyediakan field khusus `blocker_reason` terpisah dari catatan umum untuk melacak akar kendala *stuck*/*loss*.

### 4.5 Dokumentasi Penagihan & Two-Tier Photo Evidence Storage [PRIORITAS: SEDANG]
Memenuhi `UR.TCRM.01-006` (`Benefit: 8, Penalty: 6, Cost: 4, Risk: 3` — Menjawab penuh `INT.01-008`):
- `SRS.TCRM.01-015`: Menyediakan 4 status administratif dokumentasi penagihan (`DocBillingStatus`).
- `SRS.TCRM.01-016` **(BARU v2.1 Two-Tier Storage):** Menyediakan `AttachmentDialog` (tombol `Foto Bukti`) untuk mengunggah, menampilkan pratinjau gambar, dan menghapus foto bukti pekerjaan lapangan. Sistem wajib memvalidasi ekstensi (`.jpg/.jpeg/.png/.webp`) dan ukuran <= 5 MB (`BR-07`), mengunggah berkas biner ke *private bucket* Supabase Storage, menyimpan metadata + `storage_path` (0 `BYTEA`) ke `lead_attachments`, menampilkan gambar melalui *Signed URL* (300 detik) via `SwingWorker`, serta menjalankan penghapusan bersih anti-*orphan* (hapus objek bucket dahulu sebelum hapus baris PostgreSQL).

### 4.6 Pencarian Real-Time & Penyaringan Status Pipeline [PRIORITAS: SEDANG]
Memenuhi `UR.TCRM.01-007` (`Benefit: 8, Penalty: 6, Cost: 2, Risk: 1`):
- `SRS.TCRM.01-017`: Menyediakan pencarian *real-time* *case-insensitive* (`ILIKE`) pada Nama Perusahaan, Nama PIC, dan Lokasi Site secara simultan.
- `SRS.TCRM.01-018`: Menyediakan dropdown filter Status Pipeline yang dapat dikombinasikan dengan pencarian serta tombol `Reset`.

### 4.7 Ringkasan KPI Harian, Sorotan Jatuh Tempo & AI #1 Follow-Up Assistant [PRIORITAS: SEDANG]
Memenuhi `UR.TCRM.01-008` (`Benefit: 8, Penalty: 5, Cost: 4, Risk: 3`):
- `SRS.TCRM.01-019`: Menampilkan 4 kartu KPI di atas `MainFrame`: `Total Prospek`, `Tahap Site Survey`, `Prospek Won`, dan `Jatuh Tempo Follow-Up`.
- `SRS.TCRM.01-020`: Merender 6 warna pembeda status dan sorotan merah jadwal jatuh tempo `(Hari Ini)`/`(Lewat)` khusus status aktif (`BR-03`).
- `SRS.TCRM.01-021` **(Fitur AI #1):** Menyediakan tombol `Bantu Follow-Up (AI)` yang memanggil `GeminiAiService` asinkron (`SwingWorker`) menggunakan konteks prospek & seluruh `followup_logs` untuk menampilkan di `AiAssistantDialog`: ringkasan handover 2 kalimat + draf pesan WA & Email siap salin (`BR-06` *human-in-the-loop*), dengan *fallback* template ramah bila API offline.

### 4.8 Pengurutan Kolom, Evaluasi Closing, AI #2 Blocker Insight & Ekspor CSV [PRIORITAS: RENDAH]
Memenuhi `UR.TCRM.01-009` & `UR.TCRM.01-010` (`Benefit: 7, Penalty: 4, Cost: 4, Risk: 2`):
- `SRS.TCRM.01-022`: Mendukung pengurutan naik/turun seluruh kolom `JTable` melalui `TableRowSorter` dengan komparator numerik pada kolom `ID`.
- `SRS.TCRM.01-023`: Menyediakan `ClosingEvaluationDialog` yang menghitung secara deterministik per bulan/tahun/semua periode: `Won`, `Lost`, `Closing Rate (%)` sesuai `BR-05`, dan proyek `Won` menunggu dokumentasi.
- `SRS.TCRM.01-024` **(Fitur AI #2):** Menyediakan tombol `Analisis Pola Kendala (AI)` pada `ClosingEvaluationDialog` untuk mengelompokkan teks `blocker_reason` secara semantik (kategori + jumlah + persentase) dan merumuskan 3 rekomendasi aksi strategis, dengan *fallback* ramah jika AI offline.
- `SRS.TCRM.01-025`: Mengekspor seluruh kolom data prospek (17 kolom termasuk penanggung jawab & pengubah terakhir) ke berkas `.csv` berawalan UTF-8 BOM (`0xEF 0xBB 0xBF`) dan *escaping* RFC 4180.

---

## 5. Nonfunctional Requirements & Business Rules (`BR-01` s.d. `BR-07`)
- **Performance (`NFR-003`):** Sync cloud < 2 detik; ekspor CSV < 1 detik; unggah/pratinjau foto dan panggilan Gemini API berjalan non-blocking via `SwingWorker` dengan batas timeout 15–30 detik.
- **Safety & Security (`NFR-001`):** JDBC SSL (`sslmode=require`), 100% `PreparedStatement`, password hash PBKDF2, *private bucket* Supabase Storage + *Signed URL* sementara (kedaluwarsa 300 detik), pembersihan objek bucket sebelum hapus baris DB (anti *orphan file*), serta `config.properties` dikecualikan di `.gitignore`.
- **Quality (`NFR-002..004`):** Portabel di Windows/Linux/macOS (`0` `setLayout(null)`), *Graceful Degradation* penuh bila Gemini/Storage belum dikonfigurasi, dan teruji otomatis JUnit 5.

| Kode | Aturan Bisnis |
| :--- | :--- |
| `BR-01` | Setiap prospek B2B wajib memiliki Nama Perusahaan valid dan minimal satu kontak aktif (Email atau WhatsApp). |
| `BR-02` | Prospek berstatus aktif (`New Lead`, `Contacted`, `Site Survey`, `Quotation`) wajib memiliki Tanggal Follow-Up valid `YYYY-MM-DD`. |
| `BR-03` | Prospek berstatus tertutup (`Won` atau `Lost`) tidak dihitung maupun disorot sebagai jatuh tempo *follow-up*. |
| `BR-04` | Kategori layanan wajib dipilih dari 6 kategori standar PT Teknotama Prakarsa Mulia. |
| `BR-05` | `Closing Rate (%)` = `Won / (Won + Lost) * 100` (`0%` bila penyebut 0), wajib dihitung deterministik oleh Java. |
| `BR-06` | **Human-in-the-Loop AI:** Seluruh keluaran Gemini API bersifat rekomendasi bantu; pengiriman pesan ke klien dilakukan manual oleh Marketing. |
| `BR-07` | **Two-Tier Object Storage & Metadata DB:** Berkas biner foto bukti instalasi dilarang disimpan di kolom `BYTEA`/`BLOB` PostgreSQL. Hanya ekstensi `.jpg/.jpeg/.png/.webp` berukuran `<= 5 MB` (`5.242.880` byte) yang diizinkan diunggah ke *private bucket* Supabase Storage, sementara PostgreSQL `lead_attachments` hanya menyimpan `storage_path` dan metadata. |

---

## Appendix B & C: Model Analisis Visual (1 Aktor UML Use Case & LDM 3NF), Use Cases (`UC-01` s.d. `UC-09`) & TBD List
- **Gambar B.1 — UML Use Case Diagram:** Merepresentasikan **1 Aktor Peran Fungsional `Tim Marketing` (`«Multi-User Role»`)** sesuai aturan UML 2.5 (peran setara untuk seluruh akun staf kolaboratif di tabel `users`) yang berinteraksi dengan 9 Use Case berprioritas monotonik.
- **Gambar B.2 — UML State-Transition Diagram:** Siklus hidup 6 status prospek B2B (`Zona Status Aktif` vs `Zona Status Tertutup`).
- **Gambar B.3 — Logical Data Model (`LDM` — 3NF Netral DBMS):** Memodelkan 4 entitas bisnis (`User`, `Lead`, `FollowupLog`, `LeadAttachment`) dengan tipe domain logis independen DBMS sebelum diturunkan ke `PDM` PostgreSQL pada dokumen `P11_SDD` Bab 6.
- **Gambar B.4 — UML Activity Diagram (4 Swimlane):** Alur lintas komponen antara `Tim Marketing`, `Sistem TCRM`, `Object Storage`, dan `PostgreSQL`.
| ID UC | Prioritas | Nama Use Case | Cakupan Kode SRS & URS |
| :---: | :---: | :--- | :--- |
| `UC-01` | Tinggi | Login & Sinkronisasi Daftar Prospek | `SRS.TCRM.01-001..004` (`UR.TCRM.01-001`) |
| `UC-02` | Tinggi | Tambah Prospek Baru & Validasi Ketat | `SRS.TCRM.01-005..008` (`UR.TCRM.01-002`) |
| `UC-03` | Tinggi | Ubah Prospek, Log Multi-User & Kendala | `SRS.TCRM.01-009`, `011..014` (`UR.TCRM.01-002..005`) |
| `UC-04` | Tinggi | Hapus Prospek (Konfirmasi & Cleanup) | `SRS.TCRM.01-010` (`UR.TCRM.01-002`) |
| `UC-05` | Sedang | Kelola Status Dok. & Foto Bukti Site (Two-Tier) | `SRS.TCRM.01-015..016` (`UR.TCRM.01-006`) |
| `UC-06` | Sedang | Cari Real-Time & Filter Status | `SRS.TCRM.01-017..018` (`UR.TCRM.01-007`) |
| `UC-07` | Sedang | Pantau KPI & AI #1 Follow-Up Assistant | `SRS.TCRM.01-019..021` (`UR.TCRM.01-008`) |
| `UC-08` | Rendah | Evaluasi Closing, Sort & AI #2 Blocker Insight | `SRS.TCRM.01-022..024` (`UR.TCRM.01-009`) |
| `UC-09` | Rendah | Ekspor Daftar Prospek ke CSV | `SRS.TCRM.01-025` (`UR.TCRM.01-010`) |

- `TBD-01`: Verifikasi eksekusi visual `target/teknotama-crm.jar` pada Linux (Ubuntu) atau macOS melengkapi Windows 11.
- `TBD-02`: Demonstrasi langsung sinkronisasi 2 pengguna (A <-> B), unggah/pratinjau foto bukti via Supabase Storage, dan Observational UAT bersama Pak Bram Bravo.
- `TBD-03`: Konfirmasi akhir saat demo apakah diperlukan opsi kategori layanan `Lainnya / Custom`.
