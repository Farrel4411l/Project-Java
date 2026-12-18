# Software Design Document (SDD) — Version 2.0

**Aplikasi:** Aplikasi Pencatatan Prospek B2B & Jadwal Follow-Up Proyek IT PT Teknotama Prakarsa Mulia (`TCRM`)  
**Milestone:** P11 — Versi 2.0 (Supabase PostgreSQL 3NF 3 Tabel + `GeminiAiService` 2 Fitur AI + Full UML/ERD)  
**Mahasiswa:** Muhammad Farrel Haidar (NIM: 54240178) — S1 Teknik Informatika, IBIKKG  
**Dosen Pengampu:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.

---

## Section 1 — Project Description
Teknotama B2B CRM (`TCRM`) Versi 2.0 adalah aplikasi desktop lintas platform (**Windows**, **Linux/Ubuntu**, **macOS**) berbasis Java 17+ Swing Layout Manager (`FlatLaf`) yang terhubung ke basis data relasional cloud **Supabase PostgreSQL** (JDBC SSL) agar data prospek tersinkronisasi antaranggota Tim Marketing (**Pengguna A & Pengguna B**), serta dilengkapi dua layanan kecerdasan buatan berbasis **Google Gemini API** (AI Follow-Up Assistant dan AI Blocker & Closing Insight).

### 1.3 Revision History
| Date | Comment | Author |
| :--- | :--- | :--- |
| 29 Nov 2026 | Draf awal arsitektur berlapis 4-tier dan skema tabel awal | Muhammad Farrel Haidar |
| 6 Des 2026 | Sinkronisasi Traceability Matrix ke kode `SRS.TCRM` dan peran Marketing | Muhammad Farrel Haidar |
| 17 Des 2026 | Penyematan seluruh diagram UML, Arsitektur, ERD, dan UI Mockup | Muhammad Farrel Haidar |
| 18 Des 2026 | **Upgrade v2.0:** Migrasi desain ke Supabase PostgreSQL (ERD 3 tabel 3NF: `users`, `leads`, `followup_logs`), `LoginDialog` & auto-sync multi-user, `GeminiAiService` (2 fitur AI Pola 1), serta Traceability Matrix monotonik `SRS-001..024` | Muhammad Farrel Haidar |

---

## Section 2 — Overview

### 2.1 Purpose & 2.2 Scope
Menerjemahkan seluruh kebutuhan `P11_SRS` v2.0 menjadi rancangan arsitektur 4-tier, desain paket/kelas Java, skema relasional PostgreSQL 3NF, tata letak Swing, serta protokol komunikasi cloud (JDBC SSL & HTTPS Gemini API). Seluruh aplikasi dipaketkan ke satu fat JAR (`target/teknotama-crm.jar`) dengan berkas konfigurasi eksternal `config.properties` di luar Git.

### 2.3.2 Traceability Matrix (Monotonik: Tinggi -> Sedang -> Rendah)
| Kode SRS (`P11_SRS` v2.0) | Prioritas | Modul & Bagian Desain SDD v2.0 |
| :--- | :---: | :--- |
| `SRS.TCRM.01-001..004` (Config, Supabase DB, Login, Tabel Sync & Urutan; Ref: `UR-001`) | Tinggi | 5.2.4.1 (`App`, `ConfigLoader`, `DatabaseManager`), 5.2.1.1 (`LoginDialog`, `MainFrame`), 5.2.3.2 (`PostgresUserDao`, `PostgresLeadDao.findAll`) |
| `SRS.TCRM.01-005..010` (CRUD, `assigned_to`/`updated_by`, Validasi `BR-01..04`, Konfirmasi Hapus; Ref: `UR-002`) | Tinggi | 5.2.1.2 (`LeadFormDialog`), 5.2.2.1 (`LeadValidator`), 5.2.3.1 (`Lead`, `User`), 5.2.3.2 (`insert`, `update`, `delete`) |
| `SRS.TCRM.01-011..012` (6 Status Pipeline & Tanggal Ketat; Ref: `UR-003`) | Tinggi | 5.2.3.1 (`LeadStatus`), 5.2.2.1 (`LeadValidator`), Section 6.1.2 |
| `SRS.TCRM.01-013` (Log Multi-User `followup_logs` & Pratinjau `JSplitPane`; Ref: `UR-004`) | Tinggi | 5.2.3.1 (`FollowupLog`), 5.2.3.2 (`PostgresFollowupLogDao`), 5.2.1.1 & 5.2.1.2 |
| `SRS.TCRM.01-014` (Kendala Kunjungan / `blocker_reason`; Ref: `UR-005`) | Tinggi | Section 4 (`leads.blocker_reason`), 5.2.1.2, 5.2.3.2 |
| `SRS.TCRM.01-015` (Status Dokumentasi Penagihan; Ref: `UR-006`) | Sedang | Section 4 (`leads.doc_status`), 5.2.3.1 (`DocBillingStatus`), 5.2.1.2 |
| `SRS.TCRM.01-016..017` (Cari `ILIKE` & Filter Status + Reset; Ref: `UR-007`) | Sedang | 5.2.1.1 (`applySearchAndFilter`), 5.2.3.2 (`PostgresLeadDao.searchAndFilter`) |
| `SRS.TCRM.01-018..019` (4 Kartu KPI, Badge 6 Status & Sorotan Jatuh Tempo; Ref: `UR-008`) | Sedang | 5.2.1.1 (`refreshKpiCards`), 5.2.1.3 (`StatusCellRenderer.isFollowupDueOrOverdue`) |
| `SRS.TCRM.01-020` (**AI #1** Follow-Up Assistant — Handover & Draf WA/Email; Ref: `UR-008`) | Sedang | 5.2.1.3 (`AiAssistantDialog`), 5.2.2.4 (`GeminiAiService.generateFollowupDraft`), Section 8.2 |
| `SRS.TCRM.01-021..022` (`TableRowSorter` & Evaluasi Closing Deterministik; Ref: `UR-009`) | Rendah | 5.2.1.1 (`TableRowSorter`), 5.2.2.3 (`ClosingEvaluator`), 5.2.1.3 (`ClosingEvaluationDialog`) |
| `SRS.TCRM.01-023` (**AI #2** Blocker & Closing Insight Semantik; Ref: `UR-009`) | Rendah | 5.2.1.3 (`ClosingEvaluationDialog`), 5.2.2.4 (`GeminiAiService.analyzeBlockers`), Section 8.2 |
| `SRS.TCRM.01-024` (Ekspor CSV UTF-8 BOM RFC 4180; Ref: `UR-010`) | Rendah | 5.2.2.2 (`CsvExporter`), Section 6.3 & 8.3 |
| `NFR.TCRM.01-001..004` (SSL, Config, Lintas OS, Graceful Fallback, Testability) | Tinggi / Sedang / Rendah | Section 3, 5.2.4.1, 5.2.2.4, 5.2.3.2 |

---

## Section 3 — System Architecture (4-Tier Clean Layered — Pola 1)
1. **Layer 1 — Presentation / UI (`com.teknotama.crm.ui`):** `LoginDialog`, `MainFrame`, `LeadTableModel`, `LeadFormDialog`, `AiAssistantDialog`, `ClosingEvaluationDialog`, `StatusCellRenderer`. Seluruh operasi jaringan berjalan non-blocking di `SwingWorker`.
2. **Layer 2 — Service & AI Orchestration (`com.teknotama.crm.service`):** `PasswordHasher`, `LeadValidator`, `ClosingEvaluator`, `CsvExporter`, `GeminiAiService`.
3. **Layer 3 — Data Access & Model (`com.teknotama.crm.dao` & `.model`):** `UserDao`, `LeadDao`, `FollowupLogDao`, `PostgresUserDao`, `PostgresLeadDao`, `PostgresFollowupLogDao`, POJO (`User`, `Lead`, `FollowupLog`, `FollowupSuggestion`, `BlockerInsight`), Enum (`ServiceCategory`, `LeadStatus`, `DocBillingStatus`).
4. **Layer 4 — Configuration & Supabase Cloud (`com.teknotama.crm` & `.config`):** `App`, `ConfigLoader` (`config.properties` di luar Git), `DatabaseManager` (JDBC SSL & `data/schema_postgres.sql`).

---

## Section 4 — Data Dictionary (3 Tabel Relasional 3NF — `data/schema_postgres.sql`)

### 4.1 Tabel `users` (Akun Tim Marketing — Pengguna A & B)
- `id` (`SERIAL PRIMARY KEY`), `username` (`VARCHAR(50) UNIQUE NOT NULL`), `full_name` (`VARCHAR(100) NOT NULL`), `email` (`VARCHAR(120) UNIQUE NOT NULL`), `password_hash` (`VARCHAR(255) NOT NULL` — `PBKDF2WithHmacSHA256`), `role` (`VARCHAR(30) DEFAULT 'Marketing'`), `created_at` (`TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()`).

### 4.2 Tabel `leads` (Entitas Inti Prospek B2B — 17 Kolom + 2 FK + 3 Indeks)
- `id` (`SERIAL PRIMARY KEY`), `company_name` (`VARCHAR(150) NOT NULL`), `pic_name` (`VARCHAR(100)`), `email` (`VARCHAR(120)`), `whatsapp` (`VARCHAR(30)`), `location` (`VARCHAR(150)`), `service_category` (`VARCHAR(80) NOT NULL`), `status` (`VARCHAR(30) NOT NULL DEFAULT 'New Lead'`), `followup_date` (`DATE`), `boq_summary` (`TEXT`), `blocker_reason` (`TEXT`), `doc_status` (`VARCHAR(60) NOT NULL DEFAULT 'Belum Ada Pekerjaan Lapangan'`), `sales_notes` (`TEXT`), `assigned_to` (`INTEGER REFERENCES users(id) ON DELETE SET NULL`), `updated_by` (`INTEGER REFERENCES users(id) ON DELETE SET NULL`), `created_at` (`TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()`), `updated_at` (`TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()`).
- **Indeks:** `idx_leads_status`, `idx_leads_followup_date`, `idx_leads_assigned_to`.

### 4.3 Tabel `followup_logs` (Riwayat Interaksi Kronologis Multi-User)
- `id` (`SERIAL PRIMARY KEY`), `lead_id` (`INTEGER NOT NULL REFERENCES leads(id) ON DELETE CASCADE`), `author_id` (`INTEGER NOT NULL REFERENCES users(id) ON DELETE RESTRICT`), `log_date` (`DATE NOT NULL DEFAULT CURRENT_DATE`), `note_content` (`TEXT NOT NULL`), `created_at` (`TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()`).
- **Indeks:** `idx_logs_lead_id ON followup_logs(lead_id, log_date DESC)`.

---

## Section 5 — Software Domain Design & Section 6 — Data Design (3NF)
- **Normalisasi 3NF:** Kardinalitas `users (1) — (0..*) leads` (`assigned_to`, `updated_by`), `users (1) — (0..*) followup_logs` (`author_id`), dan `leads (1) — (0..*) followup_logs` (`lead_id ON DELETE CASCADE`).
- **Jaminan Lintas Testability:** Seluruh DAO memakai JDBC standar dengan `PreparedStatement` dan `RETURN_GENERATED_KEYS` (`new String[]{"id"}`) serta SQL kompatibel PostgreSQL 15+ dan H2 `MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE` agar integrasi diuji penuh secara *offline* melalui JUnit 5.

## Section 7 & Section 8 — Antarmuka Pengguna & Antarmuka Eksternal
- **Swing Layout Managers:** `BorderLayout`, `GridLayout(1, 4, 12, 0)`, `JSplitPane (VERTICAL_SPLIT)`, `FlowLayout`, `BoxLayout`, `GridBagLayout` (bebas *absolute positioning*).
- **8.1 Supabase PostgreSQL JDBC SSL (`42.7.4`):** Parameter `sslmode=require` & `prepareThreshold=0` dari `config.properties`, dengan dialog ramah bila koneksi terhalang firewall.
- **8.2 Google Gemini REST API (HTTPS 443):** Endpoint `generateContent` via `java.net.http.HttpClient`, *timeout* 15 detik, `responseMimeType: application/json`, serta *graceful fallback* penuh (`BR-06` HITL).
- **8.3 Export CSV UTF-8 BOM (`0xEF 0xBB 0xBF`):** 17 kolom berstandar RFC 4180 melalui `CsvExporter` dengan penanganan error bila file terkunci Microsoft Excel.
