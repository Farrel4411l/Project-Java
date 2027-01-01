# Software Design Document (SDD) — Version 2.1

**Aplikasi:** Aplikasi Pencatatan Prospek B2B & Jadwal Follow-Up Proyek IT PT Teknotama Prakarsa Mulia (`TCRM`)  
**Milestone:** P11 — Versi 2.1 (4 Tabel 3NF PostgreSQL + Supabase Object Storage + `GeminiAiService` 2 Fitur AI)  
**Mahasiswa:** Muhammad Farrel Haidar (NIM: 54240178) — S1 Teknik Informatika, IBIKKG  
**Dosen Pengampu:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.

---

## Section 1 — Project Description
Teknotama B2B CRM (`TCRM`) Versi 2.1 adalah aplikasi desktop Java 17+ Swing (`FlatLaf`, `0` `setLayout(null)`) lintas OS (**Windows**, **Linux/Ubuntu**, **macOS**) yang menerapkan arsitektur **Two-Tier Storage** standar industri di Supabase: (1) **Supabase Object Storage** (*private bucket* `lead-docs`) untuk menyimpan biner foto bukti instalasi, dan (2) **Supabase PostgreSQL** (4 tabel relasional 3NF via JDBC SSL) untuk metadata prospek, akun tim, riwayat log, dan pointer `storage_path`, dilengkapi 2 fitur **Google Gemini API**.

### 1.3 Revision History
| Date | Comment | Author |
| :--- | :--- | :--- |
| 29 Nov 2026 | Draf awal arsitektur berlapis 4-tier dan skema tabel awal | Muhammad Farrel Haidar |
| 6 Des 2026 | Sinkronisasi Traceability Matrix ke kode `SRS.TCRM` dan peran Marketing | Muhammad Farrel Haidar |
| 18 Des 2026 | Upgrade v2.0: Supabase PostgreSQL 3 tabel, `LoginDialog` multi-user & 2 Fitur Gemini AI | Muhammad Farrel Haidar |
| 18 Des 2026 | **Upgrade v2.1:** Penambahan Two-Tier Object Storage (`SupabaseStorageService`, `AttachmentDialog`, `AttachmentDao`, tabel ke-4 `lead_attachments`, `BR-07`) & pembaruan 8 diagram UML/ERD | Muhammad Farrel Haidar |

---

## Section 2 — Overview & Traceability Matrix (`SRS-001` s.d. `025`)
SDD v2.1 menerjemahkan seluruh `SRS.TCRM.01-001` s.d. `SRS.TCRM.01-025` menjadi desain 4-tier, 4 tabel PostgreSQL 3NF, protokol JDBC SSL, Supabase Storage REST API, dan Google Gemini REST API dalam satu fat JAR `target/teknotama-crm.jar` (estimasi total 56 jam).

| Kode SRS (`P11_SRS` v2.1) | Prioritas | Modul & Bagian Desain SDD v2.1 |
| :--- | :---: | :--- |
| `SRS.TCRM.01-001..004` (Config, Supabase DB, Login, Tabel Sync & Urutan; `UR-001`) | Tinggi | 5.2.4 (`App`, `ConfigLoader`, `DatabaseManager`), 5.2.1 (`LoginDialog`, `MainFrame`), 5.2.3 (`PostgresUserDao`, `PostgresLeadDao`) |
| `SRS.TCRM.01-005..010` (CRUD, `assigned_to`/`updated_by`, `BR-01..04`, Konfirmasi Hapus & Cleanup; `UR-002`) | Tinggi | 5.2.1 (`LeadFormDialog`), 5.2.2 (`LeadValidator`, `SupabaseStorageService.deleteObject`), 5.2.3 (`Lead`, `PostgresLeadDao.saveWithLogs`) |
| `SRS.TCRM.01-011..012` (6 Status Pipeline & Tanggal Ketat; `UR-003`) | Tinggi | 5.2.3 (`LeadStatus`), 5.2.2 (`LeadValidator`), Section 6.1 |
| `SRS.TCRM.01-013` (Log Multi-User `followup_logs` & Pratinjau `JSplitPane`; `UR-004`) | Tinggi | 5.2.3 (`FollowupLog`, `PostgresFollowupLogDao`), 5.2.1 (`MainFrame`, `LeadFormDialog`) |
| `SRS.TCRM.01-014` (Kendala Kunjungan / `blocker_reason`; `UR-005`) | Tinggi | Section 4.2 (`leads.blocker_reason`), 5.2.1, 5.2.3 |
| `SRS.TCRM.01-015..016` (`DocStatus` & **Two-Tier Photo Storage `BR-07`**; `UR-006`) | Sedang | 5.2.1 (`AttachmentDialog`), 5.2.2 (`SupabaseStorageService`), 5.2.3 (`LeadAttachment`, `PostgresAttachmentDao`), Section 4.4 & 8.2 |
| `SRS.TCRM.01-017..018` (Cari `ILIKE` & Filter Status + Reset; `UR-007`) | Sedang | 5.2.1 (`MainFrame.applySearchAndFilter`), 5.2.3 (`PostgresLeadDao.searchAndFilter`) |
| `SRS.TCRM.01-019..020` (4 Kartu KPI, Badge 6 Warna & Sorotan Jatuh Tempo; `UR-008`) | Sedang | 5.2.1 (`MainFrame.refreshKpiCards`, `StatusCellRenderer`) |
| `SRS.TCRM.01-021` (**AI #1** Follow-Up Assistant — Handover & Draf WA/Email; `UR-008`) | Sedang | 5.2.1 (`AiAssistantDialog`), 5.2.2 (`GeminiAiService.generateFollowupDraft`), Section 8.3 |
| `SRS.TCRM.01-022..023` (`TableRowSorter` & Evaluasi Closing Deterministik; `UR-009`) | Rendah | 5.2.1 (`TableRowSorter`, `ClosingEvaluationDialog`), 5.2.2 (`ClosingEvaluator`) |
| `SRS.TCRM.01-024` (**AI #2** Blocker & Closing Insight Semantik; `UR-009`) | Rendah | 5.2.1 (`ClosingEvaluationDialog`), 5.2.2 (`GeminiAiService.analyzeBlockers`), Section 8.3 |
| `SRS.TCRM.01-025` (Ekspor CSV UTF-8 BOM RFC 4180; `UR-010`) | Rendah | 5.2.2 (`CsvExporter`), Section 6.3 & 8.4 |
| `NFR.TCRM.01-001..004` (Keamanan SSL/Private Bucket, Lintas OS, Graceful Fallback, Testability) | Tinggi / Sedang / Rendah | Section 3, 5.2.2 (`PasswordHasher`), 5.2.4 (`ConfigLoader`), 5.2.3 (4 DAO Interfaces + H2 Test Harness) |

---

## Section 3 — System Architecture (Two-Tier Storage & 4-Tier Clean Layered)
1. **Layer 1 — Presentation / UI (`com.teknotama.crm.ui`):** `LoginDialog`, `MainFrame` (4 KPI, auto-sync 30 dtk, `JSplitPane`), `LeadTableModel`, `LeadFormDialog`, `AttachmentDialog` (daftar lampiran per prospek, unggah foto <= 5 MB, pratinjau Signed URL & hapus anti-*orphan*), `AiAssistantDialog`, `ClosingEvaluationDialog`, `StatusCellRenderer`. Seluruh operasi jaringan berjalan non-blocking via `SwingWorker`.
2. **Layer 2 — Service, Object Storage & AI (`com.teknotama.crm.service`):** `PasswordHasher` (`PBKDF2WithHmacSHA256`), `LeadValidator`, `ClosingEvaluator` (deterministik `BR-05`), `CsvExporter`, `SupabaseStorageService` (validasi `BR-07`, upload biner HTTPS POST, Signed URL 300 dtk, download pratinjau, & delete objek bucket), serta `GeminiAiService`.
3. **Layer 3 — Data Access & Model (`com.teknotama.crm.dao` & `.model`):** 4 antarmuka DAO (`UserDao`, `LeadDao`, `FollowupLogDao`, `AttachmentDao`) + 4 implementasi PostgreSQL (`PostgresUserDao`, `PostgresLeadDao`, `PostgresFollowupLogDao`, `PostgresAttachmentDao`) dengan 100% `PreparedStatement`, memetakan 4 POJO (`User`, `Lead`, `FollowupLog`, `LeadAttachment`), 2 DTO AI (`FollowupSuggestion`, `BlockerInsight`), dan 3 enumerasi (`ServiceCategory`, `LeadStatus`, `DocBillingStatus`).
4. **Layer 4 — Configuration & Bootstrap (`com.teknotama.crm` & `.config`):** `App`, `ConfigLoader` (memuat DB, `supabase.url`, `supabase.key`, `supabase.storage.bucket`, `GEMINI_API_KEY` dari `config.properties`), `DatabaseManager` (JDBC SSL, auto-inject `prepareThreshold=0` & `data/schema_postgres.sql`).

---

## Section 4 — Data Dictionary (4 Tabel Relasional 3NF — `data/schema_postgres.sql`)
1. **4.1 Tabel `users` (7 Kolom):** `id` (`SERIAL PRIMARY KEY`), `username`, `full_name`, `email`, `password_hash`, `role` (`'Marketing'`), `created_at`.
2. **4.2 Tabel `leads` (17 Kolom + 2 FK + 3 Indeks):** `id`, `company_name`, `pic_name`, `email`, `whatsapp`, `location`, `service_category`, `status`, `followup_date`, `boq_summary`, `blocker_reason`, `doc_status`, `sales_notes`, `assigned_to -> users(id) ON DELETE SET NULL`, `updated_by -> users(id) ON DELETE SET NULL`, `created_at`, `updated_at`; indeks `idx_leads_status`, `idx_leads_followup_date`, `idx_leads_assigned_to`.
3. **4.3 Tabel `followup_logs` (6 Kolom):** `id`, `lead_id -> leads(id) ON DELETE CASCADE`, `author_id -> users(id) ON DELETE RESTRICT`, `log_date`, `note_content`, `created_at`; indeks `idx_logs_lead_id(lead_id, log_date DESC)`.
4. **4.4 Tabel `lead_attachments` (10 Kolom — Metadata Foto Bukti v2.1):**
   - `id` (`SERIAL PRIMARY KEY`)
   - `lead_id` (`INTEGER NOT NULL REFERENCES leads(id) ON DELETE CASCADE`)
   - `uploaded_by` (`INTEGER NOT NULL REFERENCES users(id) ON DELETE RESTRICT`)
   - `file_name` (`VARCHAR(255) NOT NULL`)
   - `mime_type` (`VARCHAR(100) NOT NULL` — `image/jpeg`, `image/png`, `image/webp`)
   - `file_size_bytes` (`BIGINT NOT NULL CHECK (file_size_bytes > 0 AND file_size_bytes <= 5242880)`)
   - `storage_bucket` (`VARCHAR(80) NOT NULL DEFAULT 'lead-docs'`)
   - `storage_path` (`VARCHAR(500) UNIQUE NOT NULL` — `leads/{lead_id}/{uuid}_{filename}`, 0 `BYTEA`)
   - `caption` (`VARCHAR(255)`)
   - `uploaded_at` (`TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()`)
   - **Indeks:** `idx_attachments_lead_id ON lead_attachments(lead_id, uploaded_at DESC)`.

---

## Section 6 — Data Design (`PDM` PostgreSQL 15+ 3NF & Penanganan Two-Tier Storage)
- **Physical Data Model (`PDM` — Section 6.1):** Menerjemahkan `LDM` pada `P11_SRS` Bab B.3 menjadi **4 tabel relasional fisik PostgreSQL 15+ (`public.users`, `public.leads`, `public.followup_logs`, `public.lead_attachments`)** dalam bentuk normal ketiga (`3NF`) lengkap dengan tipe data fisik (`SERIAL`, `VARCHAR`, `TIMESTAMPTZ`, `BIGINT`), `CHECK constraint`, 5 indeks performa, kebijakan RLS, serta aksi integritas referensial (`ON DELETE CASCADE`, `RESTRICT`, dan `SET NULL`).
- **Justifikasi Two-Tier Storage (Section 6.1.1):** Memisahkan biner foto (`Supabase Storage`) dari metadata relasional (`PostgreSQL`) mencegah pembengkakan tabel/backup, menjaga RAM `shared_buffers` DB tetap ringan untuk query CRM, dan mengamankan gambar lewat *Signed URL* berbatas waktu.
- **Penanganan Orphan File (Section 6.1.2):** Penghapusan lampiran tunggal (`AttachmentDialog`) maupun penghapusan satu prospek (`MainFrame.deleteSelectedLead`) mengambil daftar `storage_path` dari `lead_attachments`, memanggil `SupabaseStorageService.deleteObject()` ke bucket terlebih dahulu, baru mengeksekusi `DELETE` di PostgreSQL.

## Section 7 & Section 8 — Antarmuka Pengguna & Antarmuka Eksternal
- **Section 7.2 Navigation Flow (`UC-01` s.d. `UC-09`):** `LoginDialog` -> `MainFrame` -> 7 dialog modal (`LeadFormDialog`, `AttachmentDialog` [`UC-05`], `JOptionPane` Konfirmasi Hapus, `AiAssistantDialog`, `ClosingEvaluationDialog`, `JFileChooser` Export CSV).
- **8.1 Supabase PostgreSQL JDBC SSL (`42.7.4`):** Parameter `sslmode=require&prepareThreshold=0` untuk kompatibilitas PgBouncer Pooler port `6543`.
- **8.2 Supabase Storage REST API (HTTPS Port 443):** Java 17 `HttpClient` dengan header `apikey` & `Authorization: Bearer`: `POST /storage/v1/object/{bucket}/{path}` (upload), `POST /storage/v1/object/sign/{bucket}/{path}` (Signed URL 300 detik), `GET` download pratinjau, dan `DELETE /storage/v1/object/{bucket}/{path}` (cleanup).
- **8.3 Google Gemini REST API (HTTPS Port 443):** Endpoint `generateContent` (`application/json`, timeout 15 detik, filter `"thought": true`) dengan *graceful fallback*.
- **8.4 Export CSV File System:** Penulisan UTF-8 BOM RFC 4180 melalui `java.nio.file.Files` dengan pesan ramah bila file terkunci Excel.
