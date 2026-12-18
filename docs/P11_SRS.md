# Software Requirements Specification (SRS) — Version 2.0

**Aplikasi:** Aplikasi Pencatatan Prospek B2B & Jadwal Follow-Up Proyek IT PT Teknotama Prakarsa Mulia (`TCRM`)  
**Versi:** Version 2.0 approved  
**Disusun oleh:** Muhammad Farrel Haidar (NIM: 54240178) — S1 Teknik Informatika, IBIKKG  
**Dosen Pengampu:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.  
**Mitra / Kelompok Pengguna:** Tim Marketing PT Teknotama Prakarsa Mulia (Pengguna A: Pak Bram Bravo & Pengguna B: Tim Marketing)  
**Basis Data & Layanan AI:** Supabase PostgreSQL Cloud (JDBC SSL — 3 Tabel 3NF) & Google Gemini API (HTTPS 443 — Pola 1)  
**Repository Target:** https://github.com/Farrel4411l/Project-Java.git  
**Tanggal:** 18 Desember 2026

---

## Revision History
| Name | Date | Reason For Changes | Version |
| :--- | :--- | :--- | :--- |
| Muhammad Farrel Haidar | 29 Nov 2026 | Penyusunan draf awal spesifikasi kebutuhan berdasarkan rancangan P9 | 0.1 |
| Muhammad Farrel Haidar | 2 Des 2026 | Pembaruan kebutuhan hasil wawancara Pak Bram Bravo (1 Des 2026) | 0.9 |
| Muhammad Farrel Haidar | 6 Des 2026 | Penyeragaman kode `SRS.TCRM.01-001..021`, peran Marketing, dan 1.5 References | 1.1 approved |
| Muhammad Farrel Haidar | 17 Des 2026 | Penambahan diagram visual UML/ERD dan perluasan OS Linux (Ubuntu) | 1.2 approved |
| Muhammad Farrel Haidar | 18 Des 2026 | **Upgrade v2.0:** Migrasi ke Supabase PostgreSQL (multi-user sinkron Pengguna A <-> B, ERD 3 tabel), pengurutan kode & prioritas monotonik (Tinggi -> Sedang -> Rendah: `SRS-001..024`), serta integrasi 2 fitur Gemini AI (Follow-Up Assistant & Blocker Insight) | **2.0 approved** |

---

## 1. Introduction

### 1.1 Purpose
Dokumen *Software Requirements Specification* (SRS) versi 2.0 ini mendefinisikan secara rinci seluruh kebutuhan fungsional, antarmuka eksternal, model analisis visual, aturan bisnis, dan kebutuhan non-fungsional untuk aplikasi desktop Teknotama B2B CRM (`TCRM`) yang terhubung ke basis data online **Supabase PostgreSQL** untuk sinkronisasi multi-user (Pengguna A dan Pengguna B) serta terintegrasi dengan **Google Gemini API** untuk dua fitur bantu kecerdasan buatan.

### 1.2 Document Conventions & Monotonic Priority Rule
- **Penamaan Kode Berantai:** Setiap butir meneruskan kode `P10_URS` v2.0 dengan pola `SRS.TCRM.01-001` hingga `SRS.TCRM.01-024`. Kebutuhan non-fungsional menggunakan `NFR.TCRM.01-001` s.d. `NFR.TCRM.01-004`.
- **Aturan Prioritas Monotonik (Kecil = Lebih Penting):** Seluruh kode URS dan SRS diurutkan ketat berdasarkan prioritas: **Tinggi** (`UR-001..005` / `SRS-001..014`), **Sedang** (`UR-006..008` / `SRS-015..020`), dan **Rendah** (`UR-009..010` / `SRS-021..024`).
- **Pewarisan Prioritas & Penanda TBD:** Prioritas pada tingkat *System Feature* diwarisi penuh oleh butir `SRS.TCRM` di bawahnya; item tertunda dirangkum pada Appendix C.

### 1.3 Intended Audience and Reading Suggestions
- **Dosen Pengampu (Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.):** Bagian 1.5 (matriks prioritas monotonik), Bagian 2.1 (Arsitektur v2.0), Bagian 4 (`SRS-001..024`), Bagian 5.5 (`BR-01..06`), dan Appendix B (Diagram UML & ERD 3-tabel).
- **Pengembang & QA (Mahasiswa):** Bagian 3, 4, 5, dan Appendix B sebagai kontrak tunggal implementasi Java 17 + Supabase PostgreSQL + `GeminiAiService` serta pengujian JUnit 5.
- **Mitra Pengguna (Pak Bram Bravo & Tim Marketing):** Bagian 1.4, 2.2, 3.1, dan 4.

### 1.4 Product Scope
`TCRM` v2.0 adalah aplikasi desktop Java Swing lintas OS (**Windows**, **Linux/Ubuntu**, **macOS**) yang terhubung ke basis data relasional cloud **Supabase PostgreSQL** agar Pengguna A dan Pengguna B di PT Teknotama Prakarsa Mulia selalu berbagi data prospek B2B, jadwal *follow-up*, kendala kunjungan, dan riwayat interaksi yang sama secara tersinkronisasi. Dua fitur Gemini AI ditambahkan secara terukur — **AI Follow-Up Assistant** (Prioritas Sedang) dan **AI Blocker & Closing Insight** (Prioritas Rendah) — dengan prinsip *human-in-the-loop* dan *graceful degradation*, sementara *web scraping*, *auto-blasting*, *mobile app*, dan unggah media biner tetap di luar lingkup.

### 1.5 References (Traceability Langsung ke `P10_URS` v2.0 — Monotonik)
| Kode URS | Prioritas | Ringkasan Kebutuhan (`P10_URS` v2.0) | Kode SRS Turunan |
| :--- | :---: | :--- | :--- |
| `UR.TCRM.01-001` | Tinggi | Login multi-user (Pengguna A & B), sinkronisasi online Supabase PostgreSQL, dan daftar prospek terurut prioritas. | `SRS.TCRM.01-001..004` |
| `UR.TCRM.01-002` | Tinggi | CRUD prospek B2B (beserta `assigned_to` & `updated_by`), validasi ketat, dan konfirmasi hapus eksplisit. | `SRS.TCRM.01-005..010` |
| `UR.TCRM.01-003` | Tinggi | Pelacakan 6 status pipeline ala Trello/Redmine & aturan tanggal *follow-up* aktif/tertutup. | `SRS.TCRM.01-011..012` |
| `UR.TCRM.01-004` | Tinggi | Riwayat log komunikasi bertanggal per pengguna (`followup_logs` + `author_id`) & panel pratinjau cepat. | `SRS.TCRM.01-013` |
| `UR.TCRM.01-005` | Tinggi | Pencatatan khusus alasan kendala kunjungan/tahapan (`blocker_reason`) untuk prospek *stuck*/*loss*. | `SRS.TCRM.01-014` |
| `UR.TCRM.01-006` | Sedang | Pencatatan 4 status administratif kelengkapan dokumentasi pekerjaan lapangan untuk penagihan. | `SRS.TCRM.01-015` |
| `UR.TCRM.01-007` | Sedang | Pencarian *real-time* *case-insensitive* (Perusahaan/PIC/Lokasi) & filter status pipeline. | `SRS.TCRM.01-016..017` |
| `UR.TCRM.01-008` | Sedang | 4 Kartu KPI, warna status, sorotan jatuh tempo & AI #1 Follow-Up Assistant (Handover + Draf WA/Email). | `SRS.TCRM.01-018..020` |
| `UR.TCRM.01-009` | Rendah | Sorting kolom tabel, Evaluasi Closing deterministik bulanan/tahunan & AI #2 Blocker & Closing Insight. | `SRS.TCRM.01-021..023` |
| `UR.TCRM.01-010` | Rendah | Ekspor daftar prospek ke berkas CSV berawalan UTF-8 BOM siap buka di Microsoft Excel. | `SRS.TCRM.01-024` |
| `NFR.TCRM.01-001` | Tinggi | Keamanan JDBC SSL, `PreparedStatement`, *password hash*, dan `config.properties` di luar Git. | Bagian 5.3 |
| `NFR.TCRM.01-002` | Tinggi | Portabilitas Windows, Linux/Ubuntu, macOS via Java 17 Swing Layout Manager & fat JAR. | Bagian 2.4, 2.5, 5.4 |
| `NFR.TCRM.01-003` | Sedang | Kinerja sinkronisasi cloud < 2 detik & *Graceful Degradation* saat Gemini API tidak tersedia. | Bagian 5.1, 5.4 |
| `NFR.TCRM.01-004` | Rendah | Keterujian 4-tier (antarmuka DAO terpisah) untuk JUnit 5 independen. | Bagian 5.4 |

---

## 2. Overall Description

### 2.1 Product Perspective
`TCRM` v2.0 menerapkan pola **Client-Cloud Thin-Integration (Pola 1)**: aplikasi desktop Java 17+ (`target/teknotama-crm.jar`) yang dijalankan pada laptop Pengguna A dan Pengguna B terhubung langsung ke satu basis data relasional **Supabase PostgreSQL** melalui JDBC SSL, dan memanggil layanan **Google Gemini API** melalui `java.net.http.HttpClient` (HTTPS port 443) hanya ketika pengguna menekan tombol fitur AI.

### 2.2 Product Functions
- **Prioritas Tinggi (Inti Operasional & Sync):** Login multi-user, sinkronisasi online Supabase PostgreSQL (auto-refresh 30 detik + tombol Sinkronkan), tabel prioritas, CRUD tervalidasi dengan jejak `assigned_to`/`updated_by`, 6 status pipeline, tabel riwayat `followup_logs` lintas pengguna, dan pencatatan `blocker_reason`.
- **Prioritas Sedang (Produktivitas & Handover):** Pelacakan status dokumentasi penagihan, pencarian *real-time* (PostgreSQL `ILIKE`) & filter status, 4 kartu KPI + sorotan merah jatuh tempo, serta **AI #1 Follow-Up Assistant** (ringkasan handover 2 kalimat + draf pesan WA/Email siap salin).
- **Prioritas Rendah (Analitik Periodik & Pelaporan):** Sorting kolom tabel, Evaluasi Closing deterministik bulanan/tahunan (`BR-05`), **AI #2 Blocker & Closing Insight** (klaster semantik kendala + 3 rekomendasi aksi), dan ekspor CSV UTF-8 BOM.

### 2.3 User Classes and Characteristics
Sistem melayani kelas pengguna kolaboratif **Tim Marketing PT Teknotama Prakarsa Mulia** (Kode Aktor: `01`) yang terdiri dari dua atau lebih akun paralel — **Pengguna A** (Pak Bram Bravo) dan **Pengguna B** (Anggota Tim Marketing) — masing-masing masuk menggunakan kredensial unik di tabel `users`. Seluruh anggota tim memiliki hak baca/tulis bersama terhadap prospek agar serah terima (*handover*) antaranggota berjalan mulus dengan jejak audit `author_id` dan `updated_by`.

### 2.4 Operating Environment & 2.5 Design Constraints
- Perangkat keras `x86_64`/`ARM64`, RAM min. 4 GB, layar min. 1280 x 720 px, koneksi internet.
- OS: Microsoft **Windows 10/11 (64-bit)**, **Linux / Ubuntu (`x86_64`/`ARM64`)**, dan **Apple macOS (Intel/Apple Silicon)**, JVM Java 17+.
- **Zero `setLayout(null)` & Non-Blocking EDT:** Seluruh tampilan Swing memakai Layout Manager; seluruh panggilan jaringan (Supabase JDBC & Gemini HTTP) wajib berjalan di luar *Event Dispatch Thread* via `SwingWorker`.
- **Keamanan Kredensial & Fat JAR:** Kredensial DB Supabase dan `GEMINI_API_KEY` dimuat dari `config.properties` (dikecualikan `.gitignore`; menyediakan `config.example.properties` di repo), dipaketkan menjadi satu `target/teknotama-crm.jar`.

---

## 3. External Interface Requirements

### 3.1 User Interfaces
1. `LoginDialog`: Autentikasi Pengguna A/B (`username` + `password` ter-hash PBKDF2).
2. `MainFrame`: Header sesi aktif, tombol `Sinkronkan` & `Logout`, 4 kartu KPI, toolbar aksi termasuk tombol `Bantu Follow-Up (AI)`, `JTable` 11 kolom, `JSplitPane` panel detail + timeline `followup_logs` beridentitas pencatat.
3. `LeadFormDialog`: Berbasis `GridBagLayout`, dropdown `assigned_to`, input kendala & `doc_status`, serta tombol `+ Catat Log Follow-Up Hari Ini`.
4. `AiAssistantDialog`: Menampilkan ringkasan handover 2 kalimat & tab draf WhatsApp/Email siap salin.
5. `ClosingEvaluationDialog`: Metrik deterministik (`BR-05`) + panel tab `AI Blocker & Closing Insight`.

### 3.3 Software Interfaces & 3.4 Communications Interfaces
| Komponen / Layanan | Versi / Protokol | Peran & Pertukaran Data |
| :--- | :--- | :--- |
| Supabase PostgreSQL Cloud | PostgreSQL 15+ / JDBC `42.7.4` (`sslmode=require`) | Penyimpanan relasional 3 tabel (`users`, `leads`, `followup_logs`) terpusat untuk sinkronisasi Pengguna A dan B (port 5432 Direct / 6543 Pooler). |
| Google Gemini API | REST JSON via HTTPS port 443 (`java.net.http.HttpClient`) | Prompt konteks terstruktur lead/logs (AI #1) atau `blocker_reason` (AI #2) dengan timeout 15 detik. |
| FormDev FlatLaf & Gson | FlatLaf `3.5.2` & Gson `2.11.0` | Tema UI lintas OS (fallback Nimbus) & serialisasi/deserialisasi aman payload JSON Gemini API. |
| Microsoft Excel / Calc | Berkas `.csv` UTF-8 BOM | Membaca berkas ekspor 17 kolom berstandar RFC 4180 hasil `CsvExporter`. |

---

## 4. System Features (Urutan Prioritas Monotonik: Tinggi -> Sedang -> Rendah)

### 4.1 Autentikasi Multi-User, Sinkronisasi Supabase & Daftar Prospek Prioritas [PRIORITAS: TINGGI]
Memenuhi `UR.TCRM.01-001` (`Benefit: 9, Penalty: 9, Cost: 4, Risk: 3`):
- `SRS.TCRM.01-001`: Membaca konfigurasi dari `config.properties`, terhubung ke Supabase PostgreSQL melalui JDBC SSL, dan memastikan skema 3 tabel (`users`, `leads`, `followup_logs`) siap secara idempoten.
- `SRS.TCRM.01-002`: `LoginDialog` memverifikasi *username* dan *password* ter-hash terhadap tabel `users` serta menyimpan sesi pengguna aktif (Pengguna A atau B).
- `SRS.TCRM.01-003`: Memuat seluruh entri `leads` (termasuk nama pemilik `assigned_to` & pengubah terakhir `updated_by` via `JOIN users`) ke `JTable`, mendukung sinkronisasi manual tombol `Sinkronkan` dan *auto-refresh polling* setiap 30 detik.
- `SRS.TCRM.01-004`: Mengurutkan prospek aktif bertanggal *follow-up* terdekat/lewat paling atas -> aktif tanpa tanggal -> `Won`/`Lost` berdasarkan `updated_at` terbaru.

### 4.2 Manajemen Data Prospek B2B dengan Validasi Ketat (CRUD Multi-User) [PRIORITAS: TINGGI]
Memenuhi `UR.TCRM.01-002` (`Benefit: 9, Penalty: 9, Cost: 4, Risk: 3`):
- `SRS.TCRM.01-005`: `LeadFormDialog` (`GridBagLayout`) mencatat & mengubah atribut lengkap termasuk dropdown penanggung jawab (`assigned_to`).
- `SRS.TCRM.01-006`: Menolak penyimpanan apabila *Nama Perusahaan* kosong/spasi saja.
- `SRS.TCRM.01-007`: Mewajibkan minimal satu kontak (Email valid `nama@domain.tld` atau WhatsApp awalan `+`, `08`, `62` panjang 10–15 digit).
- `SRS.TCRM.01-008`: Memvalidasi 6 kategori layanan standar Teknotama & 6 tahapan pipeline.
- `SRS.TCRM.01-009`: Memperbarui kolom `updated_at` dan `updated_by` (ID pengguna sesi aktif) secara otomatis setiap perubahan disimpan.
- `SRS.TCRM.01-010`: Dialog konfirmasi eksplisit menyebut nama perusahaan sebelum menghapus satu prospek berdasarkan ID (menghapus log terkait via `ON DELETE CASCADE`).

### 4.3 Pelacakan 6 Tahapan Pipeline & Aturan Tanggal Follow-Up [PRIORITAS: TINGGI]
Memenuhi `UR.TCRM.01-003` (`Benefit: 9, Penalty: 8, Cost: 3, Risk: 2`):
- `SRS.TCRM.01-011`: Mendukung tepat 6 status pipeline: `New Lead`, `Contacted`, `Site Survey`, `Quotation`, `Won`, dan `Lost`.
- `SRS.TCRM.01-012`: Mewajibkan Tanggal Follow-Up `YYYY-MM-DD` (`ResolverStyle.STRICT`) pada 4 status aktif; opsional/boleh kosong pada `Won`/`Lost`.

### 4.4 Riwayat Komunikasi Multi-User & Pencatatan Kendala Kunjungan [PRIORITAS: TINGGI]
Memenuhi `UR.TCRM.01-004` & `UR.TCRM.01-005` (`Benefit: 9, Penalty: 8, Cost: 3, Risk: 2`):
- `SRS.TCRM.01-013`: Menyimpan setiap entri riwayat baru ke tabel `followup_logs` (`lead_id`, `author_id`, `log_date`, `note_content`) tanpa menimpa catatan lama, serta menampilkannya kronologis dengan nama penulis pada panel `JSplitPane`.
- `SRS.TCRM.01-014`: Menyediakan field khusus *Kendala Kunjungan / Closing* (`blocker_reason`).

### 4.5 Status Dokumentasi Penagihan, Pencarian Real-Time & Filter Status [PRIORITAS: SEDANG]
Memenuhi `UR.TCRM.01-006` & `UR.TCRM.01-007` (`Benefit: 8, Penalty: 6, Cost: 2, Risk: 1`):
- `SRS.TCRM.01-015`: Menyediakan 4 `DocBillingStatus`: `Belum Ada Pekerjaan Lapangan`, `Menunggu Dokumentasi`, `Dokumentasi Lengkap / Siap Tagih`, `Sudah Ditagih / Lunas`.
- `SRS.TCRM.01-016`: Pencarian *case-insensitive* (PostgreSQL `ILIKE`) pada *Nama Perusahaan*, *Nama PIC*, dan *Lokasi Proyek/Site*.
- `SRS.TCRM.01-017`: Filter dropdown Status Pipeline dikombinasikan dengan pencarian kata kunci + tombol `Reset`.

### 4.6 Ringkasan KPI Harian, Sorotan Jatuh Tempo & AI #1 Follow-Up Assistant [PRIORITAS: SEDANG]
Memenuhi `UR.TCRM.01-008` (`Benefit: 8, Penalty: 5, Cost: 4, Risk: 3`):
- `SRS.TCRM.01-018`: Menampilkan 4 kartu KPI di atas `MainFrame` (`Total Prospek`, `Tahap Site Survey`, `Prospek Won`, `Jatuh Tempo Follow-Up`).
- `SRS.TCRM.01-019`: Merender 6 warna pembeda status serta sorotan merah jadwal jatuh tempo `(Hari Ini)`/`(Lewat)` khusus status aktif (`BR-03`).
- `SRS.TCRM.01-020` **(Fitur AI #1):** Tombol `Bantu Follow-Up (AI)` memanggil `GeminiAiService` secara asinkron (`SwingWorker`) dengan konteks prospek & seluruh `followup_logs` untuk menampilkan pada `AiAssistantDialog`: (a) ringkasan handover 2 kalimat lintas pengguna, dan (b) draf pesan WhatsApp/Email siap salin (`BR-06` *human-in-the-loop*), dengan *fallback* template ramah apabila API tidak tersedia.

### 4.7 Pengurutan Kolom, Evaluasi Closing, AI #2 Blocker Insight & Ekspor CSV [PRIORITAS: RENDAH]
Memenuhi `UR.TCRM.01-009` & `UR.TCRM.01-010` (`Benefit: 7, Penalty: 4, Cost: 4, Risk: 2`):
- `SRS.TCRM.01-021`: Pengurutan naik/turun seluruh kolom `JTable` via `TableRowSorter` dengan komparator numerik kolom `ID`.
- `SRS.TCRM.01-022`: `ClosingEvaluationDialog` (`ClosingEvaluator`) menghitung secara deterministik per bulan (`YYYY-MM`), per tahun (`YYYY`), atau semua periode: `Won`, `Lost`, `Closing Rate (%)` (`BR-05`), dan proyek `Won` menunggu dokumentasi.
- `SRS.TCRM.01-023` **(Fitur AI #2):** Tombol `Analisis Pola Kendala (AI)` pada `ClosingEvaluationDialog` mengirim teks `blocker_reason` periode terpilih ke `GeminiAiService` untuk mengelompokkan penyebab kendala secara semantik (kategori + jumlah + proporsi) dan merumuskan 3 rekomendasi aksi strategis, tanpa mengubah metrik angka deterministik dan tetap menampilkan rekap manual jika AI offline.
- `SRS.TCRM.01-024`: Mengekspor seluruh kolom prospek (17 kolom termasuk `PIC Sales (Pemilik)` & `Diperbarui Oleh`) ke berkas `.csv` berawalan 3 byte UTF-8 BOM (`0xEF 0xBB 0xBF`) dan *escaping* RFC 4180.

---

## 5. Other Nonfunctional Requirements & Business Rules (`BR-01` s.d. `BR-06`)
- **Performa (`NFR-P1..P3`):** Muat & sync Supabase < 2 detik pada koneksi normal; panggilan Gemini API asinkron (`SwingWorker`, *timeout* 15 detik); ekspor CSV < 1 detik.
- **Keamanan (`NFR.TCRM.01-001`):** JDBC SSL (`sslmode=require`), 100% `PreparedStatement`, password ter-hash (`PBKDF2WithHmacSHA256`), `config.properties` di `.gitignore`.

| Kode | Aturan Bisnis |
| :--- | :--- |
| `BR-01` | Setiap prospek B2B wajib memiliki Nama Perusahaan valid dan minimal satu saluran kontak aktif (Email atau WhatsApp). |
| `BR-02` | Prospek berstatus aktif (`New Lead`, `Contacted`, `Site Survey`, `Quotation`) wajib memiliki Tanggal Follow-Up valid `YYYY-MM-DD`. |
| `BR-03` | Prospek berstatus tertutup (`Won` atau `Lost`) tidak dihitung maupun disorot sebagai jatuh tempo *follow-up*. |
| `BR-04` | Kategori layanan wajib dipilih dari 6 kategori standar PT Teknotama Prakarsa Mulia. |
| `BR-05` | `Closing Rate (%)` = `Won / (Won + Lost) * 100` (`0%` bila penyebut 0), wajib dihitung deterministik oleh Java, bukan oleh LLM. |
| `BR-06` | **Human-in-the-Loop AI:** Seluruh keluaran Gemini API (ringkasan, draf pesan, klaster kendala) bersifat rekomendasi bantu; pengiriman pesan ke klien tetap dilakukan secara manual setelah ditinjau Marketing. |

---

## Appendix B & C: Use Cases (`UC-01` s.d. `UC-08`) & TBD List (`TBD-01` s.d. `TBD-03`)
| ID UC | Prioritas | Nama Use Case | Cakupan Kode SRS & URS |
| :---: | :---: | :--- | :--- |
| `UC-01` | Tinggi | Login & Sinkronisasi Daftar Prospek | `SRS.TCRM.01-001..004` (`UR.TCRM.01-001`) |
| `UC-02` | Tinggi | Tambah Prospek Baru & Validasi Ketat | `SRS.TCRM.01-005..008` (`UR.TCRM.01-002`) |
| `UC-03` | Tinggi | Ubah Prospek, Log Multi-User & Kendala | `SRS.TCRM.01-009`, `011..015` (`UR.TCRM.01-002..006`) |
| `UC-04` | Tinggi | Hapus Prospek dengan Konfirmasi | `SRS.TCRM.01-010` (`UR.TCRM.01-002`) |
| `UC-05` | Sedang | Cari Real-Time & Filter Status | `SRS.TCRM.01-016..017` (`UR.TCRM.01-007`) |
| `UC-06` | Sedang | Pantau KPI & AI #1 Follow-Up Assistant | `SRS.TCRM.01-018..020` (`UR.TCRM.01-008`) |
| `UC-07` | Rendah | Evaluasi Closing, Sort & AI #2 Blocker Insight | `SRS.TCRM.01-021..023` (`UR.TCRM.01-009`) |
| `UC-08` | Rendah | Ekspor Daftar Prospek ke CSV | `SRS.TCRM.01-024` (`UR.TCRM.01-010`) |

- `TBD-01`: Verifikasi eksekusi visual `target/teknotama-crm.jar` pada Linux (Ubuntu) atau macOS melengkapi Windows 11.
- `TBD-02`: Demonstrasi langsung sinkronisasi 2 jendela/perangkat (Pengguna A <-> B) dan Observational UAT bersama Pak Bram Bravo.
- `TBD-03`: Konfirmasi akhir saat demo apakah diperlukan opsi kategori layanan `Lainnya / Custom` di luar 6 kategori standar.
