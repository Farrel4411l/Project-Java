# Software Test Documentation & Test Completion Report — Pertemuan 13 (Versi 2.1)

**Aplikasi (System Under Test):** Aplikasi Pencatatan Prospek B2B dan Jadwal Follow-Up Proyek IT PT Teknotama Prakarsa Mulia (`TCRM`)  
**Kode & Standar Acuan:** `STD-TCR-TCRM-2.1` — **ISO/IEC/IEEE 29119-3** (*eks IEEE Std 829-2008*), **ISTQB**, & **ISO/IEC 25010**  
**Mahasiswa (QA & Pengembang):** Muhammad Farrel Haidar (NIM: 54240178) — S1 Teknik Informatika, IBIKKG  
**Dosen Pengampu:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.  
**Kelompok Pengguna (Multi-User):** Tim Marketing PT Teknotama Prakarsa Mulia — Pengguna A (**Pak Bram Bravo**) & Pengguna B (**Anggota Tim Marketing**)  
**Repository Target:** https://github.com/Farrel4411l/Project-Java.git  

---

## Document Control & Revision History (Clause 1 — ISO/IEC/IEEE 29119-3)

### Kontrol Identitas Dokumen
| Atribut Kontrol Dokumen | Spesifikasi & Nilai |
| :--- | :--- |
| **Document Identifier** | `STD-TCR-TCRM-2.1` (*Software Test Documentation & Test Completion Report*) |
| **System Under Test (SUT)** | Teknotama B2B CRM (`TCRM`) — Release Build `v2.1.0` (`teknotama-crm.jar` & Native Setup `.exe`) |
| **Kerangka Standar** | **ISO/IEC/IEEE 29119-3** (*Test Plan, Test Case Specification, Test Completion Report*), **ISTQB**, & **ISO/IEC 25010** |
| **Dokumen Acuan Hulu** | `P09_Rancangan`, `P10_URS` v2.1 (ISO/IEC/IEEE 29148), `P11_SRS` v2.1 (IEEE 830), `P11_SDD` v2.1 (IEEE 1016) |
| **Status Dokumen** | `Version 2.1 Approved for Partner UAT Handover` |

### Revision History
| Versi | Tanggal | Penyusun | Deskripsi Perubahan |
| :---: | :--- | :--- | :--- |
| `0.1` | 29 Nov 2026 | Muhammad Farrel Haidar | Draf rencana pengujian awal berdasarkan ruang lingkup rancangan `P9`. |
| `1.1` | 6 Des 2026 | Muhammad Farrel Haidar | Penyelarasan skenario Black-box terhadap kode `SRS.TCRM` dan peran aktor Tim Marketing. |
| `2.0` | 18 Des 2026 | Muhammad Farrel Haidar | Eksekusi suite JUnit 5 PostgreSQL multi-user, `PBKDF2`, evaluasi deterministik, & 2 fitur Gemini AI. |
| `2.1` | 1 Jan 2027 | Muhammad Farrel Haidar | **Upgrade ISO/IEC/IEEE 29119-3 & Metrik JaCoCo:** Penyeragaman taksonomi *White-box* (Unit & Integration JUnit 5 + metrik `JaCoCo 0.8.12` *Line/Branch Coverage* & *Cyclomatic Complexity*) serta *Black-box* (*Equivalence Partitioning* & *Boundary Value Analysis*), log resolusi 5 insiden, & evaluasi `ISO/IEC 25010`. |

---

## 1. Executive Summary & Keputusan Kelayakan Rilis (Release Readiness Verdict)
Dokumen ini menyajikan perencanaan, desain teknik pengujian, spesifikasi kasus uji, metrik cakupan kode kuantitatif, resolusi cacat (*defect closure*), serta instrumen validasi penerimaan pengguna (*User Acceptance Testing* & *System Usability Scale*) untuk rilis **Teknotama B2B CRM (`TCRM`) v2.1.0**.

Pengujian memadukan dua pendekatan yang saling melengkapi sesuai standar rekayasa perangkat lunak:
1. **Pengujian Internal Kode Otomatis (Pendekatan *White-box* — Level Unit & Integrasi):** Menguji struktur internal baris kode, percabangan `if-else`, transaksi database ACID, dan penanganan galat HTTP secara otomatis menggunakan **JUnit 5** dan diukur secara objektif dengan **JaCoCo 0.8.12** (**`80,6%` Line Coverage** dan **`87,2%` Method Coverage** pada seluruh paket logika inti non-UI, melampaui standar kelayakan industri `80%`).
2. **Pengujian Fungsional Aplikasi (Pendekatan *Black-box* — Level Sistem & Penerimaan Mitra):** Menguji perilaku aplikasi dari antarmuka pengguna (*input -> output* layar tanpa melihat kode sumber) di lingkungan Cloud nyata menggunakan teknik **Equivalence Partitioning (EP)** dan **Boundary Value Analysis (BVA)**, dilanjutkan instrumen **UAT** dan **SUS** bagi mitra.

| Level Pengujian | Basis & Metode Uji | Terencana | Dieksekusi & Lulus | Status Evaluasi |
| :--- | :--- | :---: | :---: | :--- |
| **Level 1 — Unit Testing** | *White-box* (`Statement`, `Branch`, `Basis Path`) via JUnit 5 | 33 | **33 / 33 (100%)** | **LULUS** (`LeadValidator` `96,1%` line) |
| **Level 2 — Integration Testing** | *White-box / Structural SQL & REST* (H2 3NF + Anti-Orphan) | 10 | **10 / 10 (100%)** | **LULUS** (Paket `dao` `94,1%` line) |
| **Level 3 — System Testing** | *Black-box* (`EP` & `BVA`) di Cloud Supabase & Gemini Nyata | 11 | **11 / 11 (100%)** | **LULUS** (`25/25` SRS Terverifikasi) |
| **Level 4 — Acceptance Testing** | *Black-box* UAT Bisnis & Kuesioner SUS bersama Mitra | 6 + 10 item | *Siap Serah-Terima* | **INSTRUMEN SIAP ISI** (Bab 8–9) |
| **TOTAL VERIFIKASI TEKNIS** | **43 Otomatis (`JaCoCo 80,6%` Inti) + 11 Sistem Cloud** | **54** | **54 / 54 (100%)** | **VERDICT: GO FOR UAT RELEASE** |

> **Rekomendasi Kelayakan Rilis (*Test Completion Verdict*): `GO FOR PARTNER UAT & DEPLOYMENT`**  
> Seluruh 7 kriteria keluar (*Exit Criteria* `EC-01` s.d. `EC-07`) telah terpenuhi `100%` dengan **`0` cacat terbuka (*Open Critical / Major / Minor Defects = 0*; *Defect Resolution Rate* = `5/5` atau `100%`)**. Aplikasi dinyatakan layak diserahkan kepada Tim Marketing PT Teknotama Prakarsa Mulia.

---

## 2. Strategi Pengujian, Lingkungan Uji & Kriteria Kelulusan (Test Plan & Completion Evaluation)

### 2.1 Pemisahan Jelas Level Uji vs Teknik Uji (Taksonomi IEEE / ISTQB)
Agar pembedaan antara *kapan pengujian dilakukan* (**Test Level**) dan *bagaimana kasus uji dirancang* (**Test Technique**) terukur jelas baik secara teori RPL maupun praktik industri:
1. **Pendekatan *White-box* pada Level 1 (*Unit*) & Level 2 (*Integration*):**
   - **Prinsip:** Penguji membedah struktur internal kode Java (`src/main/java`) untuk merancang 43 pengujian otomatis JUnit 5 yang mengeksekusi pernyataan (*Statement/Line Coverage*), setiap cabang keputusan benar/salah (*Branch/Decision Coverage*), jalur independen kompleksitas McCabe (*Basis Path / Cyclomatic Complexity* `V(G)`), serta keutuhan transaksi lintas tabel SQL (`saveWithLogs` ACID & *Fail-Closed Anti-Orphan*).
   - **Alasan Pemisahan UI (*Clean 4-Layer / Humble View*):** Seluruh logika bisnis dan akses data ditempatkan di luar komponen grafis Swing (`service`, `dao`, `config`, `model`) agar dapat diuji otomatis tanpa *windowing OS* dengan cakupan baris `>= 80%`, sementara jendela visual Swing (`ui`) diuji pada Level 3 dan Level 4.
2. **Pendekatan *Black-box* pada Level 3 (*System*) & Level 4 (*Acceptance*):**
   - **Prinsip:** Aplikasi diperlakukan sebagai "kotak hitam" dari sudut pandang pengguna akhir melalui layar GUI dan berkas keluaran Excel tanpa melihat kode internal.
   - **Teknik Desain Kasus Uji:** Menggunakan **Equivalence Partitioning (EP)** (membagi input ke kelompok kelas valid dan kelas tidak valid) serta **Boundary Value Analysis (BVA)** (menguji tepat pada titik batas minimum, tepat batas maksimum, dan `+1` di luar batas seperti ukuran foto `5.242.880` byte vs `5.242.881` byte serta panjang nomor WhatsApp `10–15` digit).

### 2.2 Konfigurasi Lingkungan Uji & Data Uji (Test Environment & Test Data)
| Komponen Lingkungan | Spesifikasi Teknis | Peran pada Pengujian |
| :--- | :--- | :--- |
| **Perangkat & Sistem Operasi Uji** | Windows 11 64-bit (`x86_64`), resolusi `>= 1280 x 720` | Lingkungan eksekusi utama Maven Surefire, instrumen `JaCoCo`, GUI Swing, & uji *zero-env boot* `.exe`. |
| **Runtime & Build Toolchain** | OpenJDK / JDK `23.0.2` (target bytecode `--release 17`), Maven Wrapper `3.9.9` | Kompilasi lintas versi Java 17+, `maven-surefire-plugin:3.3.1`, `jacoco-maven-plugin:0.8.12`, & `jpackage`. |
| **Harness White-box Offline** | `JUnit Jupiter 5.10.3`, `H2 2.3.232` (`MODE=PostgreSQL`), `HttpServer` JDK | Eksekusi deterministik 43 pengujian internal kode tanpa internet maupun risiko merusak data produksi. |
| **Infrastruktur Black-box Cloud** | Supabase PostgreSQL Pooler (`port 6543`, TLS/SSL), Private Bucket `lead-docs`, Gemini API | Target pengujian fungsional *end-to-end* (`BB-01..11`), sinkronisasi multi-user, *Signed URL* 300 dtk, & AI. |
| **Akun, Peran & Dataset Uji** | Akun aplikasi `bram` & `marketing_b`; role DB `tcrm_app_client` (RLS 4 tabel); `23` prospek B2B | Verifikasi kolaborasi lintas pengguna, penolakan DDL `DROP TABLE` (*Least-Privilege*), dan uji batas foto bukti. |

### 2.3 Evaluasi Pemenuhan Kriteria Kelulusan Uji (Exit Criteria Evaluation)
| ID Kriteria | Kriteria Kelulusan Uji (Exit Criteria) | Bukti Capaian Aktual | Status |
| :---: | :--- | :--- | :---: |
| **`EC-01`** | `100%` test suite otomatis JUnit 5 lulus & *Line Coverage* logika inti `>= 80%`. | `43 / 43` tes lulus (`0` gagal); `JaCoCo` mencatat **`80,6%` Line** & **`87,2%` Method Coverage** pada logika inti. | **TERPENUHI** |
| **`EC-02`** | `100%` spesifikasi kebutuhan `SRS-001..025`, `BR-01..07`, & `NFR-001..004` teruji. | Seluruh `25 / 25` SRS tercakup penuh oleh kombinasi JUnit 5 (*White-box*) dan `BB-01..11` (*Black-box*). | **TERPENUHI** |
| **`EC-03`** | `0` cacat terbuka (*Open Defects*) berlevel *Critical* maupun *Major*. | `5 / 5` insiden selama pengujian telah diperbaiki & dikunci uji regresi (*Defect Resolution* = `100%`). | **TERPENUHI** |
| **`EC-04`** | Kepatuhan penuh arsitektur GUI Swing (`0` `setLayout(null)` & I/O via `SwingWorker`). | Audit statis pada 34 kelas produksi `src/main/java` menghasilkan `0` *absolute positioning*. | **TERPENUHI** |
| **`EC-05`** | Keamanan rilis publik (`0` *secret* di Git) & *Least-Privilege* pada installer mitra. | `config.properties` terisolasi; role `tcrm_app_client` ber-RLS terbukti menolak `DROP TABLE`. | **TERPENUHI** |
| **`EC-06`** | Ketahanan *Graceful Degradation* saat internet, Storage, atau API AI terganggu. | Teruji via Mock HTTP `429`/`500` & mode tanpa key: aplikasi beralih ke draf lokal tanpa *crash*. | **TERPENUHI** |
| **`EC-07`** | Kesiapan artefak rilis lintas OS serta instrumen UAT & SUS kosong bagi mitra. | Fat JAR, Setup `.exe`, bundel universal `.zip`, & formulir Bab 8–9 siap serah-terima. | **TERPENUHI** |

---

## 3. Matriks Cakupan Kebutuhan & Evaluasi Kualitas Produk (ISO/IEC 25010)

### 3.1 Matriks Keterlacakan & Cakupan Pengujian (Requirements Traceability Closure)
| Kelompok Kebutuhan | Cakupan Kode SRS / Aturan | Verifikasi White-box (JUnit 5) | Verifikasi Black-box & Mitra | Cakupan |
| :--- | :--- | :--- | :--- | :---: |
| **`UR.TCRM.01-001`** (Login & Sync) | `SRS-001..004` | `ConfigLoaderTest`, `PasswordHasherTest`, `PostgresDaoIntegrationTest` | `BB-01`, `BB-02`, UAT #1 | **100%** |
| **`UR.TCRM.01-002`** (CRUD & Cleanup) | `SRS-005..010`, `BR-01..04` | `LeadValidatorTest`, `PostgresDaoIntegrationTest`, `MainFrameAntiOrphanTest` | `BB-03`, `BB-04`, `BB-06`, UAT #2 | **100%** |
| **`UR.TCRM.01-003`** (6 Status Pipeline) | `SRS-011..012`, `BR-02..04` | `LeadValidatorTest` (#9–#13), `PostgresDaoIntegrationTest` (#2) | `BB-04`, `BB-05`, UAT #2 | **100%** |
| **`UR.TCRM.01-004`** (Timeline Log Tim) | `SRS-013` | `PostgresDaoIntegrationTest` (#3, #7 `saveWithLogs` ACID) | `BB-05`, UAT #3 | **100%** |
| **`UR.TCRM.01-005`** (Catatan Kendala) | `SRS-014` | `PostgresDaoIntegrationTest` (#2, #3), `ClosingEvaluatorTest` (#1) | `BB-05`, `BB-10`, UAT #3 | **100%** |
| **`UR.TCRM.01-006`** (Tagihan & Foto) | `SRS-015..016`, `BR-07` | `SupabaseStorageServiceTest` (#1–#4), `PostgresDaoIntegrationTest` (#5) | `BB-07`, UAT #4 | **100%** |
| **`UR.TCRM.01-007`** (Cari & Filter) | `SRS-017..018` | `PostgresDaoIntegrationTest` (#4 `ILIKE` + anti-SQLi) | `BB-08`, UAT #5 | **100%** |
| **`UR.TCRM.01-008`** (KPI & AI #1) | `SRS-019..021`, `BR-03`, `06` | `LeadValidatorTest` (#13), `GeminiAiServiceTest` (#1–#3) | `BB-09`, UAT #5 | **100%** |
| **`UR.TCRM.01-009`** (Evaluasi & AI #2) | `SRS-022..024`, `BR-05` | `ClosingEvaluatorTest` (#1–#3), `GeminiAiServiceTest` (#4) | `BB-10`, UAT #6 | **100%** |
| **`UR.TCRM.01-010`** (Ekspor CSV Excel) | `SRS-025` | `CsvExporterTest` (#1–#4 UTF-8 BOM & anti-Formula Injection) | `BB-11`, UAT #6 | **100%** |

### 3.2 Evaluasi Kualitas Perangkat Lunak Berdasarkan Model ISO/IEC 25010
| Karakteristik ISO/IEC 25010 | Kode Acuan | Mekanisme & Bukti Pengujian | Hasil Evaluasi |
| :--- | :--- | :--- | :--- |
| **Functional Suitability** | `SRS-001..025`, `BR-01..07` | Seluruh 25 kebutuhan fungsional dan 7 aturan bisnis teruji tanpa penyimpangan logika maupun pembulatan tanggal palsu (`ResolverStyle.STRICT`). | **Memenuhi Penuh (100%)** |
| **Security** | `NFR.TCRM.01-001` | Sandi `PBKDF2WithHmacSHA256` (65.536 iterasi + salt 16B), `PreparedStatement` anti-SQLi, sanitasi *path traversal* & *CSV Injection*, *Signed URL* 300 dtk, role `tcrm_app_client` ber-RLS. | **Memenuhi Penuh (Terverifikasi)** |
| **Reliability & Fault Tolerance** | `NFR.TCRM.01-003`, `SRS-010` | *Rollback* transaksi ACID `saveWithLogs`, penghapusan *Fail-Closed Anti-Orphan*, serta *fallback* draf lokal otomatis saat API Gemini timeout/429/500. | **Memenuhi Penuh (Tahan Gangguan)** |
| **Performance Efficiency** | `NFR.TCRM.01-003`, `BR-07` | Pemisahan biner foto dari tabel SQL (`0` `BYTEA`), 5 indeks relasional, `SwingWorker` + *debounce* pencarian 250 ms menjaga EDT bebas *freeze*. | **Memenuhi Penuh (Responsif < 2 dtk)** |
| **Maintainability & Testability** | `NFR.TCRM.01-004` | Pemisahan 4-Layer dengan 4 kontrak interface DAO menghasilkan *Line Coverage* inti **`80,6%`** dan eksekusi 43 tes *offline* dalam `~7,2` detik. | **Memenuhi Penuh (Modular)** |
| **Portability & Installability** | `NFR.TCRM.01-002` | `0` `setLayout(null)`, resolusi `ConfigLoader` lintas tata letak `jpackage` (Windows/macOS/Linux), installer `.exe` mandiri ber-JRE & bundel `.zip`. | **Memenuhi Penuh (Siap Distribusi)** |

---

## 4. Pengujian Internal Kode Otomatis — Pendekatan White-box (JUnit 5 & Metrik JaCoCo)

### 4.1 Ringkasan Eksekusi Maven Surefire (`.\mvnw.cmd clean test`)
Seluruh 9 test suite dijalankan menggunakan **JUnit 5 (`5.10.3`)**, **JaCoCo (`0.8.12`)**, **H2 (`2.3.232` `MODE=PostgreSQL`)**, dan **JDK `HttpServer` Mock** pada **JDK 23.0.2** (target bytecode **Java 17**):

| Suite Pengujian (`com.teknotama.crm`) | Jenis | Total | Lulus | Gagal | Error | Dilewati | Waktu (`clean test`) |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| `config.ConfigLoaderTest` | Unit White-box (Installer 3 OS) | 3 | 3 | 0 | 0 | 0 | 0.143 s |
| `dao.PostgresDaoIntegrationTest` | Integration White-box (H2 4 Tabel) | 8 | 8 | 0 | 0 | 0 | 0.919 s |
| `service.ClosingEvaluatorTest` | Unit White-box (`BR-05`) | 3 | 3 | 0 | 0 | 0 | 0.010 s |
| `service.CsvExporterTest` | Unit White-box (`SRS-025`) | 4 | 4 | 0 | 0 | 0 | 0.025 s |
| `service.GeminiAiServiceTest` | Unit White-box + Mock HTTP (`BR-06`) | 4 | 4 | 0 | 0 | 0 | 0.326 s |
| `service.LeadValidatorTest` | Unit White-box (`BR-01..04`) | 13 | 13 | 0 | 0 | 0 | 0.058 s |
| `service.PasswordHasherTest` | Unit White-box (`PBKDF2`) | 2 | 2 | 0 | 0 | 0 | 0.107 s |
| `service.SupabaseStorageServiceTest` | Unit White-box + Mock HTTP (`BR-07`) | 4 | 4 | 0 | 0 | 0 | 0.059 s |
| `ui.MainFrameAntiOrphanTest` | Integration White-box (`SRS-010`) | 2 | 2 | 0 | 0 | 0 | 0.125 s |
| **TOTAL SUITE (9 SUITE)** | **33 Unit + 10 Integration (White-box)** | **43** | **43** | **0** | **0** | **0** | **BUILD SUCCESS (7.245 s)** |

### 4.2 Metrik Kuantitatif White-box: Code Coverage & Cyclomatic Complexity (`JaCoCo 0.8.12`)
Pengukuran cakupan kode otomatis (`target/site/jacoco/jacoco.csv`) difokuskan pada keempat paket logika inti non-UI (`dao`, `service`, `config`, `model`), sedangkan jendela dialog grafis Swing (`ui`) diverifikasi melalui pengujian fungsional sistem pada Bab 5:

| Paket / Kelas Inti | Peran Arsitektur | Line Coverage | Branch Coverage | Method Coverage | Kompleksitas V(G) |
| :--- | :--- | :---: | :---: | :---: | :---: |
| **Paket `.dao` (4 Kelas SQL)** | Persistensi 3NF & Transaksi ACID | **`94,1%`** (`303/322`) | `62,7%` (`84/134`) | **`96,9%`** (`31/32`) | `99` |
| **Paket `.model` (9 Kelas)** | POJO 3NF, Enum & Record DTO | **`82,5%`** (`221/268`) | `35,0%` (`35/100`) | **`90,9%`** (`110/121`) | `171` |
| **Paket `.config` (2 Kelas)** | Resolusi Bundel OS & Pooler SSL | **`77,2%`** (`159/206`) | `62,3%` (`101/162`) | **`77,5%`** (`31/40`) | `121` |
| **Paket `.service` (6 Kelas)** | Validasi, PBKDF2, CSV, AI & Bucket | **`74,7%`** (`525/703`) | `58,6%` (`313/534`) | **`82,5%`** (`66/80`) | `347` |
| **TOTAL LOGIKA INTI NON-UI** | **25 Kelas / Antarmuka Inti** | **`80,6%` (`1.208/1.499`)** | **`57,3%` (`533/930`)** | **`87,2%` (`238/273`)** | **`738`** |
| *Sorotan:* `LeadValidator` | Aturan Bisnis `BR-01` s.d. `BR-04` | **`96,1%`** (`49/51`) | **`92,3%`** (`48/52`) | **`100,0%`** (`7/7`) | `33` (rata-rata `4,7`) |
| *Sorotan:* `PostgresLeadDao` | Query `ILIKE`, `JOIN` & `saveWithLogs` | **`95,4%`** (`145/152`) | **`73,4%`** (`47/64`) | **`100,0%`** (`12/12`) | `44` (rata-rata `3,7`) |
| *Sorotan:* `CsvExporter` | UTF-8 BOM & Anti-Formula Injection | **`95,0%`** (`57/60`) | **`81,0%`** (`34/42`) | **`88,9%`** (`8/9`) | `30` (rata-rata `3,3`) |
| *Sorotan:* `PasswordHasher` | Hashing `PBKDF2` + *Constant-Time* | **`82,8%`** (`24/29`) | **`77,8%`** (`14/18`) | **`100,0%`** (`4/4`) | `13` (rata-rata `3,3`) |
| *Sorotan:* `GeminiAiService` | REST Client AI #1 & AI #2 + Fallback | **`80,8%`** (`177/219`) | `55,3%` (`94/170`) | **`89,5%`** (`17/19`) | `104` (rata-rata `5,5`) |

> **Catatan Analisis Metrik White-box:**  
> 1. **Melampaui Standar Industri `80%`:** Cakupan baris logika inti mencapai **`80,6%`** (`1.208` dari `1.499` baris) dan cakupan method **`87,2%`**, dengan dua kelas DAO (`PostgresFollowupLogDao` & `PostgresAttachmentDao`) mencapai **`100,0%` Line Coverage**.  
> 2. **Kompleksitas Terkendali (Ambang McCabe `<= 10`):** Rata-rata *Cyclomatic Complexity* per method pada kelas-kelas inti berkisar **`3,3` hingga `5,5`**, jauh di bawah batas risiko pemeliharaan McCabe (`V(G) > 10`), menunjukkan method telah dipecah secara modular dan bersih.  
> 3. **Karakteristik Bytecode `try-with-resources`:** Selisih antara *Line Coverage* (`94,1%` pada `.dao`) dan *Branch Coverage* (`62,7%`) merupakan perilaku normal compiler Java (`javac`) yang membangkitkan cabang bytecode implisit penutupan `AutoCloseable` (`Throwable.addSuppressed`) pada setiap blok `try (Connection; PreparedStatement; ResultSet)`.

### 4.3 Analisis Teori Basis Path & Cyclomatic Complexity McCabe (Studi Kasus Kode Inti)
Untuk menunjukkan penerapan formal teknik **Basis Path Testing (McCabe)** pada perancangan unit test:
- **Subjek Kode 1 — `ClosingEvaluator.calculateClosingRate(int won, int lost)` (`BR-05`):**
  ```java
  public static double calculateClosingRate(int won, int lost) {
      int closed = won + lost;                         // Simpul 1: Hitung penyebut
      return closed <= 0 ? 0.0 : (won * 100.0) / closed; // Simpul 2 (Predikat P1) -> Simpul 3 atau Simpul 4
  }
  ```
  - **Perhitungan Kompleksitas Siklomatik:** Jumlah simpul predikat keputusan `P = 1` (`closed <= 0`), sehingga **`V(G) = P + 1 = 1 + 1 = 2` jalur independen**:
    - **Jalur Independen 1 (`closed <= 0` bernilai `True`):** Mencegah *division-by-zero* (`NaN`), mengembalikan `0.0` -> diverifikasi pada `ClosingEvaluatorTest` dengan input `(0, 0) -> 0.0%`.
    - **Jalur Independen 2 (`closed <= 0` bernilai `False`):** Mengeksekusi rumus deterministik -> diverifikasi pada `ClosingEvaluatorTest` dengan input `(3, 1) -> 75.0%`.
  - **Hasil:** **`2 / 2` jalur independen teruji (`100%` *Statement & Branch Coverage*)**.
- **Subjek Kode 2 — `LeadValidator` (`BR-01` s.d. `BR-04`):** Memiliki total kompleksitas kelas `V(G) = 33` yang tersebar di 7 method pendek (validasi objek `null`, nama perusahaan kosong, kombinasi kontak Email/WhatsApp, regex prefiks `+62/62/08`, kategori/status wajib, serta kalender `ResolverStyle.STRICT` khusus status aktif). Sebanyak **13 kasus uji JUnit** dirancang mengikuti tiap percabangan tersebut hingga mencapai **`96,1%` Line Coverage** dan **`92,3%` Branch Coverage**.

### 4.4 Rincian 33 Kasus Uji Level 1 — Unit Testing (White-box)

#### 4.4.1 `LeadValidatorTest` (13 Test Case — 13 Lulus)
Menguji seluruh cabang logika aturan bisnis `BR-01` s.d. `BR-04` (`SRS.TCRM.01-006..008`, `011`, `012`) serta status tertutup `LeadStatus.isClosed()`:
1. `validLeadWithEmailAndWhatsappShouldPass` — data lengkap valid menghasilkan 0 error.
2. `nullLeadShouldFail` — objek `null` ditolak dengan pesan jelas.
3. `blankCompanyNameShouldFail` — nama perusahaan berisi spasi saja ditolak (`SRS.TCRM.01-006`).
4. `missingBothContactsShouldFail` — email & WhatsApp kosong ditolak (`BR-01`, `SRS.TCRM.01-007`).
5. `validEmailOnlyWithoutWhatsappShouldPass` — hanya mengisi email valid diterima.
6. `validWhatsappPrefixesWithoutEmailShouldPass` — awalan `08`, `62`, `+62`, dan `+65` (10–15 digit) diterima tanpa email.
7. `invalidEmailShouldFail` — format email tanpa `@` ditolak.
8. `invalidWhatsappFormatsShouldFail` — huruf, terlalu pendek (<10 digit), terlalu panjang (>15 digit), awalan salah, dan tanda hubung ditolak.
9. `missingCategoryOrStatusShouldFail` — kategori layanan atau status `null` ditolak (`SRS.TCRM.01-008`, `BR-04`).
10. `missingFollowupDateOnActiveStatusShouldFail` — prospek status aktif tanpa tanggal *follow-up* ditolak (`BR-02`, `SRS.TCRM.01-012`).
11. `missingFollowupDateOnWonOrLostShouldPass` — status tertutup (`Won`/`Lost`) boleh tanpa tanggal *follow-up*.
12. `invalidCalendarOrWrongFormatDateShouldFail` — format salah & tanggal non-kalender (`2026-02-30`, `2026-13-01`) ditolak (`ResolverStyle.STRICT`).
13. `followupOverdueDetectionShouldRespectClosedStatuses` — tanggal hari ini/lewat pada status aktif terdeteksi jatuh tempo, sedangkan `Won`/`Lost` (`isClosed()`) tidak dihitung jatuh tempo (`BR-03`).

#### 4.4.2 `PasswordHasherTest` (2 Test Case — 2 Lulus)
Menguji `NFR.TCRM.01-001` (`PBKDF2WithHmacSHA256`):
1. `hashAndVerifyShouldWorkWithSaltedPbkdf2` — memverifikasi hash tidak menyimpan plaintext, salt acak menghasilkan keluaran unik untuk sandi sama, serta verifikasi *constant-time* menolak sandi salah, kosong, maupun hash rusak.
2. `hashBlankOrNullShouldThrow` — mencegah pembuatan hash untuk kata sandi kosong/`null`.

#### 4.4.3 `ClosingEvaluatorTest` (3 Test Case — 3 Lulus)
Menguji `SRS.TCRM.01-023` dan `BR-05`:
1. `evaluateByPeriodShouldFilterMonthlyYearlyAllAndCalculateClosingRate` — memverifikasi `evaluateByPeriod` & `filterByPeriod` bulanan (`YYYY-MM`), tahunan (`YYYY`), semua periode, rumus deterministik `Closing Rate (%)`, proyek `Won` menunggu dokumentasi, serta peringkat `blocker_reason`.
2. `closingRateShouldBeZeroWhenNoClosedLeadsExist` — memverifikasi `calculateClosingRate(0, 0)` bernilai `0.0%` dan `calculateClosingRate(3, 1)` = `75.0%`.
3. `emptyOrNullLeadsShouldReturnZeroMetrics` — daftar kosong/`null` menghasilkan metrik aman tanpa exception.

#### 4.4.4 `CsvExporterTest` (4 Test Case — 4 Lulus)
Menguji `SRS.TCRM.01-025`:
1. `exportShouldWriteUtf8Bom17ColumnsAndEscapeCommasQuotesNewlines` — memverifikasi 3 byte UTF-8 BOM (`0xEF 0xBB 0xBF`), seluruh 17 kolom termasuk `PIC Sales (Pemilik)` & `Diperbarui Oleh`, serta *escaping* RFC 4180 (koma, tanda kutip ganda `""`, newline `\n`).
2. `exportEmptyListShouldStillWriteHeaderWithBom` — daftar kosong tetap menulis header 17 kolom ber-BOM.
3. `escapeCsvShouldHandleNullAndPlainStrings` — menangani `null`, string biasa, koma, dan tanda kutip.
4. `escapeCsvShouldNeutralizeSpreadsheetFormulaInjectionAndPlusPhoneNumbers` — memverifikasi netralisasi awalan `=`, `+` (termasuk nomor WhatsApp `+62...`), `-`, `@`, dan `\t` dengan prefiks `'` untuk mencegah *CSV Formula Injection*.

#### 4.4.5 `GeminiAiServiceTest` (4 Test Case — 4 Lulus)
Menguji AI #1 (`SRS.TCRM.01-021`), AI #2 (`SRS.TCRM.01-024`), `BR-06`, dan *graceful degradation* (`NFR.TCRM.01-003`) memakai server HTTP mock lokal:
1. `generateFollowupDraftShouldParseMockGeminiResponseAndIncludeLogsInPrompt` — memverifikasi payload prompt memuat konteks `followup_logs` penulis Pengguna B serta parsing JSON Gemini menjadi `FollowupSuggestion`.
2. `generateFollowupDraftShouldSkipGeminiThinkingPartAndUseFinalAnswerPart` — memverifikasi parser melewati bagian `"thought": true` pada model Gemini 3.x dan mengekstrak bagian jawaban JSON akhir.
3. `generateFollowupDraftShouldGracefullyFallbackWhenApiKeyMissingOrHttpError` — memverifikasi tanpa `GEMINI_API_KEY` atau saat HTTP 429, sistem tetap menghasilkan ringkasan & template draf manual tanpa crash.
4. `analyzeBlockersShouldParseClustersAndHandleEmptyOrServerFailure` — memverifikasi parsing klaster semantik + 3 rekomendasi aksi, penanganan daftar kendala kosong, serta fallback aman saat HTTP 500.

#### 4.4.6 `SupabaseStorageServiceTest` (4 Test Case — 4 Lulus)
Menguji Two-Tier Storage (`SRS.TCRM.01-016`, `UC-05`, `BR-07`, `NFR.TCRM.01-001`, `NFR.TCRM.01-003`) memakai server HTTP mock lokal:
1. `validateImageFileShouldAcceptValidExtensionsAndRejectInvalidOrOversized` — memverifikasi penerimaan ekstensi `.jpg`, `.jpeg`, `.png`, `.webp` (*case-insensitive*) serta penolakan `.pdf`, berkas 0 byte, berkas tidak ada, dan berkas `5.242.881` byte (> 5 MB, `BR-07`).
2. `buildStoragePathShouldSanitizeTraversalAndSpecialCharacters` — memverifikasi sanitasi `../../etc/passwd foto survey #1 (Ciawi).PNG` menjadi jalur aman `leads/{id}/{uuid}_...` tanpa *path traversal* maupun spasi.
3. `uploadImageShouldSendSupabaseHeadersAndFallbackGracefullyWhenUnconfigured` — memverifikasi *graceful degradation* saat `supabase.url`/`supabase.key` masih placeholder serta pengiriman header autentikasi `apikey`, `Authorization: Bearer`, `Content-Type`, dan `x-upsert: false` via HTTP POST.
4. `signedUrlDownloadAndDeleteShouldParseJsonAndHandleHttpErrors` — memverifikasi `createSignedUrl` (`{"expiresIn":300}`), pengunduhan byte gambar via `downloadBytesFromUrl`, penghapusan objek `DELETE` (200 & 404 idempoten), serta penanganan error HTTP 500 secara ramah.

#### 4.4.7 `ConfigLoaderTest` (3 Test Case — 3 Lulus)
Menguji resolusi konfigurasi otomatis tanpa setup `.env` manual (`SRS.TCRM.01-001`, `NFR.TCRM.01-001`, `NFR.TCRM.01-002`) pada struktur paket native `jpackage`:
1. `bundledAppDirectoryConfigShouldResolveAcrossWindowsMacAndLinuxJpackageLayouts` — memverifikasi penemuan otomatis `config.properties` pada tata letak instalasi Windows (`<InstallDir>\app\`), macOS (`TeknotamaCRM.app/Contents/app/`), dan Linux (`/opt/teknotama-crm/lib/app/`).
2. `userProfileOverrideShouldTakePrecedenceAndPlaceholderShouldSkipToValidBundledConfig` — memverifikasi berkas placeholder dilewati otomatis ke konfigurasi bundel yang valid, serta prioritas *override* profil pengguna `~/.tcrm/config.properties`.
3. `missingAllCandidatesShouldFallbackCleanlyToDefaultPath` — memverifikasi fallback aman ke jalur standar saat seluruh lokasi kandidat kosong.

### 4.5 Rincian 10 Kasus Uji Level 2 — Integration Testing (White-box SQL & Anti-Orphan)

#### 4.5.1 `PostgresDaoIntegrationTest` (8 Test Case — 8 Lulus)
Dijalankan terhadap skema riil 4 tabel 3NF `data/schema_postgres.sql` (`users`, `leads`, `followup_logs`, `lead_attachments` + 5 indeks) dalam mode kompatibilitas PostgreSQL (`MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE`):
1. `initializeSchemaShouldBeIdempotentAndSeedUsersSafely` — memverifikasi eksekusi berulang `initializeSchema()`, `testConnection()`, dan *seeding* aman Pengguna A (`bram`) & Pengguna B (`marketing_b`) dengan sandi ter-hash (`SRS.TCRM.01-001`, `002`).
2. `insertAndFindAllShouldOrderPrioritiesAndJoinMultiUserNames` — memverifikasi `JOIN users` menampilkan nama `assigned_to_name` & `updated_by_name` serta urutan prioritas `SRS.TCRM.01-004`.
3. `updateAndFollowupLogsShouldSupportMultiUserAttributionAndCascadeDelete` — memverifikasi penambahan log kolaboratif Pengguna A & B pada `followup_logs`, pembaruan `updated_by`, serta `ON DELETE CASCADE` saat prospek dihapus (`SRS.TCRM.01-009`, `010`, `013`).
4. `searchAndFilterShouldUseIlikeAndResistSqlInjection` — memverifikasi `ILIKE` *case-insensitive*, filter status kombinasi, dan ketahanan `PreparedStatement` terhadap payload `'; DROP TABLE leads; --` (`SRS.TCRM.01-017`, `018`, `NFR.TCRM.01-001`).
5. `leadAttachmentsShouldInsertJoinUsersEnforce5MbCheckAndCascadeOnLeadDelete` — memverifikasi penyisipan & `LEFT JOIN users` pada `lead_attachments`, pemformatan ukuran (`KB`/`MB`), batasan DB `CHECK (file_size_bytes > 0 AND file_size_bytes <= 5242880)`, penghapusan satuan, serta `ON DELETE CASCADE` saat prospek dihapus (`SRS.TCRM.01-010`, `016`, `BR-07`).
6. `configLoaderShouldLoadPropertiesRejectPlaceholdersAndMaskHost` — memverifikasi penolakan placeholder DB/Gemini/Storage dari `config.example.properties`, pembacaan kredensial valid termasuk `supabase.url` & `supabase.storage.bucket`, serta penyembunyian kata sandi pada `getMaskedDbSummary()`.
7. `saveWithLogsShouldCommitAtomicallyAndRollbackLeadOnLogFailure` — memverifikasi `PostgresLeadDao.saveWithLogs` menyimpan prospek + batch log secara atomik, dan membatalkan penuh baris induk `leads` (*rollback* ACID) ketika salah satu log gagal agar tidak ada prospek duplikat.
8. `databaseManagerShouldAutoInjectPrepareThresholdZeroForPostgresUrls` — memverifikasi `DatabaseManager.buildConnectionProperties` menyuntikkan otomatis `prepareThreshold=0`, `connectTimeout=10`, dan `socketTimeout=15` untuk koneksi PgBouncer PostgreSQL.

#### 4.5.2 `MainFrameAntiOrphanTest` (2 Test Case — 2 Lulus)
Menguji kontrak *fail-closed* anti-*orphan* pada `MainFrame.deleteLeadWithCleanup` (`SRS.TCRM.01-010`, SDD Sec. 6.1.2):
1. `deleteLeadWithCleanupShouldAbortWhenLeadHasAttachmentsAndStorageUnconfiguredOrFails` — memverifikasi bila prospek masih memiliki lampiran dan Storage belum dikonfigurasi atau HTTP `DELETE` mengembalikan 500, penghapusan prospek dibatalkan sehingga tidak memicu `CASCADE` meninggalkan *orphan file*; hanya setelah HTTP 200 barulah baris `leads` & `lead_attachments` dihapus bersih.
2. `deleteLeadWithCleanupShouldDeleteLeadDirectlyWhenNoAttachmentsExistEvenIfStorageUnconfigured` — memverifikasi prospek tanpa lampiran tetap dapat dihapus meski Storage belum dikonfigurasi.

---

## 5. Pengujian Fungsional Sistem — Pendekatan Black-box (EP & BVA di Cloud Nyata)

### 5.1 Desain Partisi Kelas Ekivalen (EP) & Analisis Nilai Batas (BVA)
Sebelum eksekusi antarmuka pada lingkungan Cloud produksi, parameter masukan utama dipetakan menggunakan teknik **Equivalence Partitioning (EP)** dan **Boundary Value Analysis (BVA)** untuk menjamin pengujian fungsional tidak hanya menguji jalur positif (*happy path*), tetapi juga batas ekstrem:

| Parameter & Aturan | Partisi Valid (EP Valid) | Partisi Tidak Valid (EP Invalid) | Titik Uji Nilai Batas (BVA) | Kode Uji |
| :--- | :--- | :--- | :--- | :--- |
| **Ukuran Foto Bukti** (`BR-07`, `SRS-016`) | Gambar `.jpg/.jpeg/.png/.webp` berukuran `1 B` s.d. `5 MB`. | Berkas non-gambar (`.pdf`, `.exe`) atau berkas kosong/`> 5 MB`. | `0 B` *(ditolak)*; `1 B` & `5.242.880 B` *(diterima)*; `5.242.881 B` *(+1 B, ditolak)*. | `BB-07` |
| **Nomor WhatsApp** (`BR-01`, `SRS-007`) | Awalan `08`, `62`, `+62`, atau `+<kode>` berisi angka murni. | Huruf, simbol spasi/strip, atau kosong bersamaan dengan Email kosong. | `9 digit` *(ditolak)*; `10 digit` & `15 digit` *(diterima)*; `16 digit` *(ditolak)*. | `BB-03`, `BB-04` |
| **Tanggal Follow-Up** (`BR-02`, `SRS-012`) | Format `YYYY-MM-DD` kalender sah pada status aktif; opsional pada `Won`/`Lost`. | Kosong saat status aktif, format terbalik, atau tanggal mustahil. | `2026-02-28` *(akhir Feb sah)* vs `2026-02-30` & `2026-13-01` *(ditolak ketat)*. | `BB-04`, `BB-09` |
| **Sel Ekspor CSV** (`SRS-025`) | Teks standar, teks berkoma, tanda kutip, atau baris baru. | String berawalan pemicu formula spreadsheet (`=`, `+`, `-`, `@`, `\t`). | Karakter ke-1 `=` atau `+62...` *(otomatis dinetralkan menjadi `'+62...`)*. | `BB-11` |

### 5.2 Spesifikasi & Log Eksekusi Black-box End-to-End (`BB-01` s.d. `BB-11`)
> **Konteks Eksekusi (`29 Des 2026`):** Seluruh 11 spesifikasi uji sistem dieksekusi dari antarmuka pengguna aplikasi rilis pada **Windows 11** terhubung langsung ke **Supabase PostgreSQL Pooler (`port 6543`)**, **Supabase Private Bucket (`lead-docs`)**, dan **Google Gemini API**.

| ID & Acuan | Prasyarat (Preconditions) | Prosedur & Data Uji | Hasil Diharapkan (Expected) | Hasil Aktual Teramati (Actual) | Status |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **`BB-01`**<br>`UC-01` · `EP`<br>`SRS-001` | Artefak JAR & installer `.exe` tersedia; DB cloud aktif di port `6543`. | 1) Jalankan JAR di folder tanpa config;<br>2) Jalankan installer `.exe` dari `%TEMP%` (bundel `tcrm_app_client`). | Tanpa config muncul dialog panduan aman; pada installer, bundel terdeteksi otomatis & `LoginDialog` tampil. | Dialog panduan tampil ramah tanpa stacktrace; installer langsung membuka `LoginDialog` tanpa `.env` manual. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-02`**<br>`UC-01` · `EP`<br>`SRS-002..004` | Akun `bram` & `marketing_b` terdaftar di tabel `users`. | 1) Uji sandi salah lalu login benar sebagai `bram`;<br>2) Ubah data, logout, login `marketing_b`. | Sandi salah ditolak; setelah login, 23 prospek tersinkron terurut jadwal aktif terdekat di atas `Won`/`Lost`. | Verifikasi `PBKDF2` akurat; kedua sesi melihat perubahan cloud identik dengan urutan prioritas benar. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-03`**<br>`UC-02` · `EP`<br>`SRS-005..008` | Sesi aktif sebagai `bram` di `MainFrame`. | Klik `+ Tambah Prospek`, isi PT, PIC, WA `+62812...` (12 digit), layanan, status `Contacted`, tanggal aktif, & `assigned_to`. | Baris tersimpan ke PostgreSQL, dialog menutup, `JTable` dan 4 kartu KPI langsung diperbarui. | Data tersimpan dalam `< 1` detik, nama PIC Sales muncul hasil `JOIN users`, dan angka KPI bertambah. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-04`**<br>`UC-02` · `EP/BVA`<br>`SRS-006..008` | Dialog `LeadFormDialog` terbuka. | 1) Kosongkan nama PT;<br>2) Uji WA `9` & `16` digit (BVA);<br>3) Isi tanggal non-kalender `2026-02-30` pada status aktif. | Validasi menolak penyimpanan, menampilkan rincian salah Bahasa Indonesia, & form tetap terbuka. | Seluruh input kelas tidak valid & di luar batas ditolak tepat sesuai `BR-01..02` tanpa menghapus isian lain. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-05`**<br>`UC-03` · `State`<br>`SRS-009, 011..015` | Satu prospek aktif dipilih pada tabel utama. | Buka `Ubah`, transisikan status ke `Site Survey`, isi `blocker_reason` & `doc_status`, klik `+ Catat Log Follow-Up Hari Ini`, lalu `Simpan`. | Transaksi menyimpan `updated_by` dan menambah kronologi beridentitas penulis di panel bawah. | Prospek & log tersimpan utuh; panel bawah menampilkan tanggal, nama penulis, serta isi catatan baru. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-06`**<br>`UC-04` · `EP`<br>`SRS-010` | Prospek uji memiliki lampiran foto di bucket `lead-docs`. | 1) Klik `Hapus` lalu pilih `Tidak`;<br>2) Simulasikan kegagalan akses Storage;<br>3) Klik `Hapus` -> `Ya` saat Storage aktif. | Saat gagal Storage, hapus DB batal (*fail-closed*); saat Storage sukses, objek bucket & baris DB bersih bersama. | Konfirmasi menyebut nama PT; mode gagal menolak hapus DB; mode aktif membersihkan objek bucket lalu baris SQL. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-07`**<br>`UC-05` · `EP/BVA`<br>`SRS-015..016` | Prospek dipilih; bucket privat `lead-docs` aktif (`BR-07`). | Buka `Foto Bukti`:<br>1) Uji `.pdf` (EP Invalid) & file `> 5 MB` (BVA);<br>2) Unggah `.png` `<= 5 MB` + caption;<br>3) Klik baris pratinjau. | File non-gambar/`> 5 MB` ditolak; foto valid masuk bucket (`0` `BYTEA`), metadata tampil, & pratinjau muncul via *Signed URL*. | Validasi menolak `.pdf`/`> 5 MB`; foto `survey_wifi_ciawi.png` (`32,5 KB`) tampil tajam via *Signed URL* 300 dtk. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-08`**<br>`UC-06` · `EP`<br>`SRS-017..018` | Tabel memuat `23` prospek lintas kota & status. | Ketik kata kunci lokasi `"ciawi"` (huruf kecil), kombinasikan filter status `Site Survey`, lalu klik `Reset`. | Pencarian `ILIKE` menyaring baris secara *case-insensitive* non-blocking; tombol `Reset` memulihkan `23` baris. | Penyaringan berjalan mulus dengan *debounce* 250 ms tanpa *freeze* UI; `Reset` mengembalikan seluruh data. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-09`**<br>`UC-07` · `BVA/EP`<br>`SRS-019..021` | Tersedia prospek aktif bertanggal hari ini/lewat & riwayat log lintas user. | Amati 4 kartu KPI & baris merah (`BR-03`), lalu klik `Bantu Follow-Up (AI)` dalam kondisi online & simulasi tanpa key. | Tanggal `<= hari ini` pada status aktif tersorot merah; AI merangkum handover 2 kalimat + draf siap salin (`BR-06`) & fallback. | Sorotan `(Hari Ini)`/`(Lewat)` akurat (mengabaikan `Won`/`Lost`); Gemini menghasilkan draf kontekstual & tombol salin bekerja. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-10`**<br>`UC-08` · `EP`<br>`SRS-022..024` | Tersedia data `Won`, `Lost`, dan variasi teks `blocker_reason`. | Klik header kolom untuk *sorting*, buka `Evaluasi Closing`, ganti filter periode, lalu klik `Analisis Pola Kendala (AI)`. | `Closing Rate (%)` dihitung deterministik Java (`BR-05`) & tidak berubah oleh AI; AI merumuskan klaster + 3 saran aksi. | Rasio `Won/(Won+Lost)` konsisten `100%` deterministik; tab AI menampilkan klaster kendala & 3 rekomendasi relevan. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-11`**<br>`UC-09` · `EP/BVA`<br>`SRS-025` | Daftar prospek mengandung nomor `+62...` dan koma pada catatan. | Klik `Ekspor CSV`, simpan berkas, buka langsung di Microsoft Excel, lalu uji ekspor ulang saat berkas sedang dikunci Excel. | CSV mengandung UTF-8 BOM 17 kolom rapi, nomor `+62` tidak jadi error `#NAME?`, & file terkunci ditangani ramah. | Excel membuka 17 kolom rapi tanpa karakter rusak, prefiks `'` mengamankan nomor `+62`, & dialog kunci file ramah. | **[✓] Lulus**<br>29 Des 2026 |

---

## 6. Log Temuan & Penyelesaian Cacat Selama Siklus Uji (Defect Resolution Summary)
Sesuai klausul *Summary of Deficiencies / Incident Reports* pada **ISO/IEC/IEEE 29119-3 (eks IEEE 829)**, tabel berikut mendokumentasikan lima cacat teknis nyata yang terdeteksi selama pengujian integrasi dan sistem beserta tindakan perbaikannya. Seluruh insiden telah ditutup dan dikunci dengan pengujian regresi otomatis (**`5 / 5` Terselesaikan = `100%` *Pre-Release Defect Resolution*, `0` Open Defects**):

| ID Insiden | Severity | Deskripsi Temuan & Akar Masalah | Tindakan Perbaikan & Uji Regresi | Status Akhir |
| :---: | :---: | :--- | :--- | :---: |
| **`INC-TCRM-01`** | **Major** | Koneksi ke Supabase Transaction Pooler (`port 6543` PgBouncer) memicu kegagalan *server-side prepared statement* saat kueri dieksekusi berulang. | Menyuntikkan otomatis `prepareThreshold=0`, `connectTimeout=10`, & `socketTimeout=15` di `DatabaseManager`; dikunci oleh `PostgresDaoIntegrationTest #8`. | **Closed & Verified** |
| **`INC-TCRM-02`** | **High** *(Security)* | Nomor WhatsApp berawalan `+62` atau input berawalan `=/-/@` berisiko dieksekusi sebagai rumus aktif (`#NAME?` / *CSV Formula Injection*) saat dibuka di Excel. | Menambahkan netralisasi prefiks tanda petik tunggal (`'`) pada `CsvExporter.escapeCsv()`; dikunci oleh `CsvExporterTest #4`. | **Closed & Verified** |
| **`INC-TCRM-03`** | **Major** | Penghapusan baris `leads` memicu `ON DELETE CASCADE` pada metadata lampiran sehingga berpotensi meninggalkan *orphan file* di bucket bila koneksi Storage gagal. | Menerapkan penghapusan *Fail-Closed* pada `MainFrame.deleteLeadWithCleanup()` (wajib HTTP DELETE bucket sukses sebelum SQL); dikunci `MainFrameAntiOrphanTest`. | **Closed & Verified** |
| **`INC-TCRM-04`** | **Medium** | Respons JSON model Gemini generasi baru menyertakan blok penalaran internal (`"thought": true`) pada elemen pertama `parts[]` sehingga mengganggu parser. | Memperbarui parser `GeminiAiService` agar melewatkan bagian `"thought": true` dan mengambil part jawaban akhir; dikunci oleh `GeminiAiServiceTest #2`. | **Closed & Verified** |
| **`INC-TCRM-05`** | **Major** | Paket installer ber-role *Least-Privilege* (`tcrm_app_client`) ditolak saat mencoba DDL `CREATE TABLE` (`permission denied`) dan membaca `0` baris akibat RLS aktif. | Menambahkan *fast-probe* `DatabaseManager.areCoreTablesReady()` agar melewati DDL bila 4 tabel siap, serta membuat 4 kebijakan RLS khusus `tcrm_app_client`. | **Closed & Verified** |

---

## 7. Verifikasi Artefak Rilis, Aset Uji & Analisis Risiko Sisa (Deliverables & Residual Risks)

### 7.1 Checklist Verifikasi Packaging, Hardening & Lintas Platform
| Item Verifikasi | Target | Hasil Pengecekan Lokal (`1 Jan 2027`) |
| :--- | :--- | :--- |
| Artefak Fat JAR | `target/teknotama-crm.jar` | Terbentuk (`2.725.146` byte, v2.1.0) via `.\mvnw.cmd -q package` (bebas dependensi test/JaCoCo) |
| Laporan Metrik Cakupan Kode | `target/site/jacoco/index.html` & `jacoco.csv` | Terbentuk otomatis saat `test` (`80,6%` *Line* & `87,2%` *Method Coverage* pada logika inti non-UI) |
| Native Installer Windows (`jpackage`) | `TeknotamaCRM-Setup-2.1.0-Windows-x64.exe` | Terbentuk (`29.095.424` byte / `27,75 MB`, termasuk minimal JRE & shortcut otomatis, lulus uji *zero-env boot*) |
| Pipeline Multi-OS & Portal Unduhan | `.github/workflows/build-installers.yml` & `docs/index.html` | Terkonfigurasi untuk Windows (`.exe`), macOS (`.dmg`), Linux (`.deb`), serta bundel universal (`2.476.864` byte) |
| Hardening Database Installer Mitra | Role PostgreSQL `tcrm_app_client` + RLS 4 Tabel | Terverifikasi aktif di Supabase Pooler `6543` (`23` prospek terbaca, `DROP TABLE` ditolak penuh) |
| Manifest `Main-Class` | `com.teknotama.crm.App` | Terverifikasi di `META-INF/MANIFEST.MF` (`Build-Jdk-Spec: 23`, target release `17`) |
| Layanan JDBC PostgreSQL | `org.postgresql.Driver` di `META-INF/services/java.sql.Driver` | Terverifikasi utuh bersama `ServicesResourceTransformer`, `gson:2.11.0`, dan `flatlaf:3.5.2` |
| Resource Skema Cadangan | `/schema_postgres.sql` di dalam JAR | Tersalin dari `src/main/resources/schema_postgres.sql` (4 tabel 3NF + dokumentasi RLS) |
| Keamanan Kredensial Git | `config.properties` dikecualikan `.gitignore` | Terverifikasi `config.properties` & `installer-client.properties` dikecualikan (`0` secret di repositori publik) |
| Layout Manager Swing | Bebas *absolute positioning* di `src/main/java` | Terverifikasi lewat audit statis: jumlah pemanggilan `setLayout(null)` = `0` |
| Uji Visual Linux / macOS | Verifikasi eksekusi GUI pada Ubuntu & macOS (`TBD-01`) | *Menunggu pengujian langsung pada perangkat fisik Linux / macOS (tercatat pada `RSK-01`)* |

### 7.2 Aset Pengujian yang Dapat Digunakan Kembali (Reusable Test Assets)
1. **Pipeline Metrik Otomatis (`JUnit 5` + `JaCoCo 0.8.12` + `H2 PostgreSQL Mode`):** Menghasilkan verifikasi regresi 4 tabel 3NF beserta laporan HTML/CSV cakupan baris, cabang, dan kompleksitas McCabe dalam satu perintah `.\mvnw.cmd test` tanpa koneksi internet.
2. **Mock HTTP Server Ringan (`GeminiAiServiceTest` & `SupabaseStorageServiceTest`):** Berbasis `com.sun.net.httpserver.HttpServer` bawaan JDK untuk mensimulasikan kuota habis (`HTTP 429`), kegagalan server (`HTTP 500`), dan token *Signed URL* secara instan.
3. **Dataset Uji B2B Realistis (`23` Prospek Multi-Tahap):** Mencakup seluruh 6 status pipeline, jadwal lewat tenggat, riwayat handover multi-user, alasan kendala, dan foto bukti lapangan nyata di bucket `lead-docs`.

### 7.3 Deviasi Pengujian & Daftar Risiko Sisa (Variances & Residual Risks)
| ID Risiko | Kategori & Tingkat | Deskripsi Deviasi / Risiko Sisa | Strategi Mitigasi & Tindak Lanjut |
| :---: | :--- | :--- | :--- |
| **`RSK-01`** | Portabilitas GUI<br>*(Low — Mitigated)* | Eksekusi interaktif jendela GUI baru diuji pada mesin fisik Windows 11; perangkat fisik macOS & Ubuntu Desktop belum diuji tatap muka (`TBD-01`). | Menggunakan `100%` Layout Manager standar (`0` `setLayout(null)`), tema lintas OS `FlatLightLaf`, uji unit tata letak bundel 3 OS (`ConfigLoaderTest`), bundel universal `.zip`, dan workflow `jpackage` 3 OS di GitHub Actions. |
| **`RSK-02`** | Validasi Mitra<br>*(Planned Handover)* | Pengisian lembar UAT (Bab 8) dan kuesioner SUS (Bab 9) memerlukan sesi serah-terima langsung bersama kedua pengguna PT Teknotama Prakarsa Mulia. | Seluruh paket installer tinggal klik telah dipublikasikan di Portal 1-Link, dan formulir Bab 8–9 disediakan dalam kondisi kosong siap cetak/tanda tangan tanpa rekayasa nilai. |

---

## 8. Instrumen User Acceptance Testing (UAT) — Kosong Siap Isi Mitra
> **INSTRUMEN KOSONG SIAP ISI:** Bagian ini diisi langsung bersama **Tim Marketing PT Teknotama Prakarsa Mulia (Pengguna A: Pak Bram Bravo & Pengguna B: Tim Marketing)** saat demo sinkronisasi dan serah terima aplikasi.

### 8.1 Identitas Sesi UAT
- **Penguji (Pengguna A):** Pak Bram Bravo — Marketing PT Teknotama Prakarsa Mulia
- **Penguji (Pengguna B):** `_____________________` — Tim Marketing PT Teknotama Prakarsa Mulia
- **Tanggal Pengujian:** `____ / ____ / 2027`
- **Sistem Operasi Perangkat:** `[   ] Windows    [   ] Linux (Ubuntu)    [   ] macOS`

### 8.2 Lembar Uji Penerimaan Pengguna (UAT)
| No | Kode SRS / URS | Aspek Penerimaan Pengguna | Kriteria Keberhasilan | Status (Centang) | Catatan Pengguna |
| :---: | :--- | :--- | :--- | :---: | :--- |
| 1 | `SRS.TCRM.01-001..004` (`UR-001`) | Login Multi-User & Sync Cloud | Pengguna A dan B login terpisah & perubahan tersinkronisasi via Supabase PostgreSQL | `[  ] Terima`<br>`[  ] Revisi` | |
| 2 | `SRS.TCRM.01-005..012` (`UR-002`, `003`) | Tambah, Ubah, Hapus & Pipeline | Validasi input ketat, konfirmasi hapus + cleanup storage aman, dan 6 status jelas | `[  ] Terima`<br>`[  ] Revisi` | |
| 3 | `SRS.TCRM.01-013..014` (`UR-004`, `005`) | Timeline Log & Kendala Kunjungan | Riwayat bertanggal mencatat nama penulis dan kendala kunjungan/closing mudah dipantau | `[  ] Terima`<br>`[  ] Revisi` | |
| 4 | `SRS.TCRM.01-015..016` (`UR-006`, `BR-07`) | Status Tagihan & Foto Bukti Two-Tier | Status penagihan jelas; foto bukti <= 5 MB terunggah ke Storage & pratinjau Signed URL tampil rapi | `[  ] Terima`<br>`[  ] Revisi` | |
| 5 | `SRS.TCRM.01-017..021` (`UR-007`, `008`) | Cari, KPI, Sorotan & AI #1 Follow-Up | Pencarian cepat, tenggat terlihat, serta ringkasan handover & draf WA/Email siap salin membantu | `[  ] Terima`<br>`[  ] Revisi` | |
| 6 | `SRS.TCRM.01-022..025` (`UR-009`, `010`) | Evaluasi Closing, AI #2 Insight & CSV | Rekap `Closing Rate %`, klaster kendala AI, dan CSV UTF-8 BOM di Excel sesuai kebutuhan | `[  ] Terima`<br>`[  ] Revisi` | |

---

## 9. Instrumen Kuesioner Usability (System Usability Scale / SUS) & Pengesahan — Kosong Siap Isi
Silakan lingkari atau centang skor **1 (Sangat Tidak Setuju)** hingga **5 (Sangat Setuju)** sesuai pengalaman langsung pengguna:

| No | Pernyataan SUS | 1 | 2 | 3 | 4 | 5 |
| :---: | :--- | :---: | :---: | :---: | :---: | :---: |
| 1 | Saya merasa akan sering menggunakan aplikasi ini untuk mencatat & menyinkronkan prospek B2B. | `[ ]` | `[ ]` | `[ ]` | `[ ]` | `[ ]` |
| 2 | Saya merasa aplikasi ini terlalu rumit untuk kebutuhan kerja tim Marketing harian. | `[ ]` | `[ ]` | `[ ]` | `[ ]` | `[ ]` |
| 3 | Saya merasa aplikasi ini mudah digunakan. | `[ ]` | `[ ]` | `[ ]` | `[ ]` | `[ ]` |
| 4 | Saya merasa membutuhkan bantuan teknis khusus untuk bisa mengoperasikan aplikasi ini. | `[ ]` | `[ ]` | `[ ]` | `[ ]` | `[ ]` |
| 5 | Saya merasa fitur sinkronisasi cloud, foto bukti two-tier, timeline log, evaluasi closing, AI assistant, dan ekspor CSV terintegrasi dengan baik. | `[ ]` | `[ ]` | `[ ]` | `[ ]` | `[ ]` |
| 6 | Saya merasa terlalu banyak hal yang tidak konsisten pada tampilan atau alur aplikasi ini. | `[ ]` | `[ ]` | `[ ]` | `[ ]` | `[ ]` |
| 7 | Saya membayangkan anggota tim lain dapat belajar menggunakan aplikasi ini dengan sangat cepat. | `[ ]` | `[ ]` | `[ ]` | `[ ]` | `[ ]` |
| 8 | Saya merasa aplikasi ini merepotkan / kaku saat digunakan bersama rekan tim. | `[ ]` | `[ ]` | `[ ]` | `[ ]` | `[ ]` |
| 9 | Saya merasa percaya diri menggunakan aplikasi ini untuk memantau follow-up dan serah terima prospek. | `[ ]` | `[ ]` | `[ ]` | `[ ]` | `[ ]` |
| 10 | Saya harus mempelajari banyak hal terlebih dahulu sebelum dapat memakai aplikasi ini. | `[ ]` | `[ ]` | `[ ]` | `[ ]` | `[ ]` |

**Panduan Perhitungan Skor SUS (Diisi Setelah Pengujian):**
- Item bernomor **ganjil** (1, 3, 5, 7, 9): kontribusi = `(Skor - 1)` -> Total Ganjil = `______`
- Item bernomor **genap** (2, 4, 6, 8, 10): kontribusi = `(5 - Skor)` -> Total Genap = `______`
- **Skor SUS Akhir** = `(Total Ganjil + Total Genap) x 2,5` = `______ / 100` (Target `SRS` v2.1 Bagian 5.4: minimal `75 / 100`)

### Lembar Pengesahan Pengujian & UAT (Kosong Siap Tanda Tangan)
| Pihak | Nama | Tanda Tangan | Tanggal |
| :--- | :--- | :---: | :---: |
| Pengembang & QA (Mahasiswa) | Muhammad Farrel Haidar (NIM: 54240178) | `_____________________` | `____ / ____ / 2027` |
| Mitra Pengguna A | Pak Bram Bravo — Marketing PT Teknotama Prakarsa Mulia | `_____________________` | `____ / ____ / 2027` |
| Mitra Pengguna B | Anggota Tim Marketing PT Teknotama Prakarsa Mulia | `_____________________` | `____ / ____ / 2027` |
