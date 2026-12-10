# Software Design Document (SDD) — Teknotama B2B CRM (TCRM)

**Aplikasi:** Aplikasi Pencatatan Prospek B2B & Jadwal Follow-Up Proyek IT PT Teknotama Prakarsa Mulia (`TCRM`)  
**Mahasiswa:** Muhammad Farrel Haidar (NIM: 54240178) — S1 Teknik Informatika, IBIKKG  
**Dosen Pengampu:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.  

---

## Section 1 — Project Description
Teknotama B2B CRM (`TCRM`) adalah aplikasi desktop lintas platform (Windows dan macOS) menggunakan Java 17+, Java Swing berbasis Layout Manager (`FlatLaf`), dan basis data relasional lokal SQLite (`data/teknotama_crm.db`). Aplikasi ini dirancang khusus untuk pengguna tunggal (**Pak Bram Bravo — Marketing PT Teknotama Prakarsa Mulia**).

### 1.3 Revision History
| Date | Comment | Author |
| :--- | :--- | :--- |
| 29 Nov 2026 | Draf awal desain arsitektur berlapis dan skema tabel SQLite `leads` (P9–P11) | Muhammad Farrel Haidar |
| 2 Des 2026 | Pembaruan desain menambah kolom `blocker_reason`, `doc_status`, panel pratinjau `JSplitPane`, dan modul `ClosingEvaluator` hasil wawancara Pak Bram Bravo | Muhammad Farrel Haidar |
| 4 Des 2026 | Penyusunan final SDD mengikuti struktur 11 Section template dosen dan pemetaan penuh Traceability Matrix ke `P11_SRS` | Muhammad Farrel Haidar |
| 6 Des 2026 | Sinkronisasi Traceability Matrix dan referensi ke format kode baru `SRS.TCRM.01-001` s.d. `SRS.TCRM.01-021` pada `P11_SRS` Versi 1.1 | Muhammad Farrel Haidar |

---

## Section 2 — Overview
### 2.1 Purpose & 2.2 Scope
Menerjemahkan seluruh kebutuhan `P11_SRS` v1.1 ke dalam 4 domain perangkat lunak (`UI`, `Service`, `DAO & Model`, `Config & SQLite`) dalam satu `target/teknotama-crm.jar`. Di luar lingkup: login multi-user web/mobile, pemasaran digital/SEO/AI prospecting, SMTP/WhatsApp API, unggah foto/video ke cloud, serta generator PPT/PDF.

### 2.3.2 Traceability Matrix
| SRS Requirement | SDD Module |
| :--- | :--- |
| `SRS.TCRM.01-001` (Inisialisasi DB & skema otomatis; Ref: `UR.TCRM.01-001`) | 5.2.4.1 (`App` & `DatabaseManager`), Section 6.1.3 & 8.1 |
| `SRS.TCRM.01-002`, `SRS.TCRM.01-003` (Tampil tabel & urutan prioritas; Ref: `UR.TCRM.01-001`) | 5.2.1.1 (`MainFrame` & `LeadTableModel`), 5.2.3.2.1 (`SqliteLeadDao.findAll`) |
| `SRS.TCRM.01-004`, `SRS.TCRM.01-008` (Form CRUD & `updated_at`; Ref: `UR.TCRM.01-002`) | 5.2.1.2 (`LeadFormDialog`), 5.2.3.1 (`Lead` & Enum), 5.2.3.2.2 (`insert` & `update`) |
| `SRS.TCRM.01-005`, `006`, `007` (Validasi ketat input; Ref: `UR.TCRM.01-002`) | 5.2.2.1 (`LeadValidator.validate`), 5.2.1.2.1 (`LeadFormDialog.onSave`) |
| `SRS.TCRM.01-009` (Hapus dengan konfirmasi eksplisit; Ref: `UR.TCRM.01-002`) | 5.2.1.1 (`MainFrame` hapus via `JOptionPane`), 5.2.3.2.2 (`SqliteLeadDao.delete`) |
| `SRS.TCRM.01-010`, `SRS.TCRM.01-011` (6 Status Pipeline & aturan tanggal; Ref: `UR.TCRM.01-003`) | 5.2.3.1 (`LeadStatus`), 5.2.2.1.1 (`LeadValidator`), Section 6.1.2 |
| `SRS.TCRM.01-012` (Pewarnaan status & sorotan jatuh tempo; Ref: `UR.TCRM.01-008`) | 5.2.1.3 (`StatusCellRenderer`) |
| `SRS.TCRM.01-013` (Log follow-up bertanggal & pratinjau; Ref: `UR.TCRM.01-004`) | 5.2.1.2.1 (`appendTimestampedLog`), 5.2.1.1.1 (`JSplitPane` detail preview) |
| `SRS.TCRM.01-014`, `SRS.TCRM.01-015` (Kendala & status dokumentasi; Ref: `UR.TCRM.01-005`, `006`) | Section 4 (`blocker_reason`, `doc_status`), 5.2.3.1 (`DocBillingStatus`), 5.2.1.2 |
| `SRS.TCRM.01-016`, `017`, `018` (Cari, filter & sorting; Ref: `UR.TCRM.01-007`, `009`) | 5.2.1.1.2 (`applySearchAndFilter` & `TableRowSorter`), 5.2.3.2.1 (`searchAndFilter`) |
| `SRS.TCRM.01-019` (4 Kartu Ringkasan KPI; Ref: `UR.TCRM.01-008`) | 5.2.1.1.1 (`MainFrame.refreshKpiCards`), 5.2.1.3.1 (`isFollowupDueOrOverdue`) |
| `SRS.TCRM.01-020` (Evaluasi Closing bulanan/tahunan; Ref: `UR.TCRM.01-009`) | 5.2.2.3 (`ClosingEvaluator`), 5.2.1.3 (`ClosingEvaluationDialog`) |
| `SRS.TCRM.01-021` (Ekspor CSV UTF-8 BOM; Ref: `UR.TCRM.01-010`) | 5.2.2.2 (`CsvExporter`), Section 6.3 & 8.2 |
| `NFR.TCRM.01-001`, `002` (Lintas OS & Fat JAR) | Section 3, 5.2.4.1 (`App` & `FlatLaf`), Section 7.1 |
| `NFR.TCRM.01-003`, `004` (Performa & `PreparedStatement`) | Section 4 (Indeks SQLite), 5.2.3.2 (`SqliteLeadDao`) |

---

## Section 3 — System Architecture (Clean Layered 4-Tier)
1. **Layer 1 — Presentation / UI (`com.teknotama.crm.ui`):** `MainFrame`, `LeadTableModel`, `LeadFormDialog`, `ClosingEvaluationDialog`, `StatusCellRenderer`.
2. **Layer 2 — Service / Business Logic (`com.teknotama.crm.service`):** `LeadValidator`, `ClosingEvaluator`, `CsvExporter`.
3. **Layer 3 — Data Access & Model (`com.teknotama.crm.dao` & `model`):** `LeadDao`, `SqliteLeadDao`, `Lead`, `LeadStatus`, `ServiceCategory`, `DocBillingStatus`.
4. **Layer 4 — Config & Local Storage (`com.teknotama.crm` & `config`):** `App`, `DatabaseManager`, `data/teknotama_crm.db` (`data/schema.sql`).

---

## Section 4 — Data Dictionary (`leads` — 15 Kolom & 2 Indeks)
| Field | Type | Notes |
| :--- | :--- | :--- |
| `id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` |
| `company_name` | `TEXT` | Nama perusahaan calon klien B2B (`NOT NULL`) |
| `pic_name` | `TEXT` | Nama lengkap Person in Charge |
| `email` | `TEXT` | Alamat email bisnis PIC |
| `whatsapp` | `TEXT` | Nomor WhatsApp aktif PIC (`+`, `08`, atau `62`, 10–15 digit) |
| `location` | `TEXT` | Alamat atau kota lokasi proyek/site |
| `service_category` | `TEXT` | Salah satu dari 6 kategori layanan standar Teknotama (`NOT NULL`) |
| `status` | `TEXT` | Tahapan pipeline (`NOT NULL DEFAULT 'New Lead'`) |
| `followup_date` | `TEXT` | Tanggal tindak lanjut format `YYYY-MM-DD` |
| `boq_summary` | `TEXT` | Ringkasan kebutuhan teknis / BOQ |
| `blocker_reason` | `TEXT` | Alasan kendala kunjungan/tahapan penyebab stuck atau loss |
| `doc_status` | `TEXT` | Status dokumentasi penagihan (`NOT NULL DEFAULT 'Belum Ada Pekerjaan Lapangan'`) |
| `sales_notes` | `TEXT` | Riwayat log komunikasi dan progres follow-up bertanggal |
| `created_at` | `TEXT` | `NOT NULL DEFAULT (datetime('now', 'localtime'))` |
| `updated_at` | `TEXT` | `NOT NULL DEFAULT (datetime('now', 'localtime'))` |

Indeks: `idx_leads_status ON leads(status)` dan `idx_leads_followup_date ON leads(followup_date)`.

---

## Section 5 — Software Domain Design
- **5.2.1 UI (`com.teknotama.crm.ui`):** `MainFrame` (`BorderLayout` + `JSplitPane` + `TableRowSorter`), `LeadTableModel`, `LeadFormDialog` (`GridBagLayout`, `appendTimestampedLog()`), `ClosingEvaluationDialog`, `StatusCellRenderer` (`isFollowupDueOrOverdue`).
- **5.2.2 Service (`com.teknotama.crm.service`):** `LeadValidator.validate()`, `CsvExporter.exportToCsv()`, `ClosingEvaluator.evaluateByPeriod()`.
- **5.2.3 DAO & Model (`com.teknotama.crm.dao` & `model`):** `Lead`, `LeadStatus`, `ServiceCategory`, `DocBillingStatus`, `LeadDao`, `SqliteLeadDao` (`PreparedStatement` + `try-with-resources`).
- **5.2.4 Config & Bootstrap (`com.teknotama.crm` & `config`):** `App.main()`, `DatabaseManager.initialize()`.

---

## Section 6 — Data Design & Section 7 — User Interface Design
- **6.1.2 Static Data:**
  - `ServiceCategory`: `Fiber Optic & LAN Cat6/Cat6A`, `Server, Rack & Data Center`, `Firewall Security & VPN`, `IP CCTV & Access Control`, `Enterprise Wi-Fi & Heatmap`, `Managed IT & NOC 24/7`.
  - `LeadStatus`: `New Lead`, `Contacted`, `Site Survey`, `Quotation`, `Won`, `Lost`.
  - `DocBillingStatus`: `Belum Ada Pekerjaan Lapangan`, `Menunggu Dokumentasi`, `Dokumentasi Lengkap / Siap Tagih`, `Sudah Ditagih / Lunas`.
- **7.1 Layout Managers:** `BorderLayout(10, 10)`, `GridLayout(1, 4, 12, 0)`, `JSplitPane (VERTICAL_SPLIT)`, `FlowLayout` / `BoxLayout`, `GridBagLayout` (zero `setLayout(null)`).
- **7.3 Use Cases:** `UC-01` s.d. `UC-07`.

---

## Section 8 — Other Interfaces & Section 9 — Extra Features / Outstanding Issues
- **8.1 SQLite JDBC (`3.46.1.3`)** dan **8.2 Export CSV UTF-8 BOM (`0xEF 0xBB 0xBF`, RFC 4180)** dengan pesan error ramah bila berkas dikunci Excel atau direktori read-only.
- **Outstanding Issues:** Pengujian visual di macOS fisik dan pelaksanaan UAT/SUS bersama Pak Bram Bravo pada P13.
