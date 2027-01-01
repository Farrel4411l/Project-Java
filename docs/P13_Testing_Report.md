# Software Test Documentation & Test Completion Report — Pertemuan 13 (Versi 2.1)

**Aplikasi (System Under Test):** Aplikasi Pencatatan Prospek B2B dan Jadwal Follow-Up Proyek IT PT Teknotama Prakarsa Mulia (`TCRM`)  
**Kode & Standar Acuan:** `STD-TCR-TCRM-2.1` — **ISO/IEC/IEEE 29119-3** (*eks IEEE Std 829-2008*) & **ISO/IEC 25010**  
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
| **Kerangka Standar** | **ISO/IEC/IEEE 29119-3** (*Test Plan, Test Case Specification, Test Completion Report*) & **ISO/IEC 25010** |
| **Dokumen Acuan Hulu** | `P09_Rancangan`, `P10_URS` v2.1 (ISO/IEC/IEEE 29148), `P11_SRS` v2.1 (IEEE 830), `P11_SDD` v2.1 (IEEE 1016) |
| **Status Dokumen** | `Version 2.1 Approved for Partner UAT Handover` |

### Revision History
| Versi | Tanggal | Penyusun | Deskripsi Perubahan |
| :---: | :--- | :--- | :--- |
| `0.1` | 29 Nov 2026 | Muhammad Farrel Haidar | Draf rencana pengujian awal berdasarkan ruang lingkup rancangan `P9`. |
| `1.1` | 6 Des 2026 | Muhammad Farrel Haidar | Penyelarasan skenario Blackbox terhadap kode `SRS.TCRM` dan peran aktor Tim Marketing. |
| `2.0` | 18 Des 2026 | Muhammad Farrel Haidar | Eksekusi suite JUnit 5 PostgreSQL multi-user, `PBKDF2`, evaluasi deterministik, & 2 fitur Gemini AI. |
| `2.1` | 29 Des 2026 | Muhammad Farrel Haidar | **Upgrade ISO/IEC/IEEE 29119-3:** Penambahan uji *Two-Tier Storage* (`BR-07`), *Anti-Orphan* (`SRS-010`), installer lintas OS (`43/43` JUnit + `11/11` Blackbox), log resolusi insiden, evaluasi `ISO/IEC 25010`, & analisis risiko sisa. |

---

## 1. Executive Summary & Keputusan Kelayakan Rilis (Release Readiness Verdict)
Dokumen ini merangkum perencanaan, spesifikasi kasus uji, hasil eksekusi verifikasi berlapis, resolusi cacat (*defect closure*), evaluasi kualitas produk, serta instrumen validasi penerimaan pengguna (*User Acceptance Testing* & *System Usability Scale*) untuk rilis **Teknotama B2B CRM (`TCRM`) v2.1.0**.

Seluruh siklus verifikasi teknis tingkat komponen, integrasi basis data 4 tabel 3NF, penyimpanan objek cloud dua lapis (*Two-Tier Private Storage*), asisten AI *human-in-the-loop*, hingga paket distribusi *native installer* telah diselesaikan dengan tingkat kelulusan **`100%` (`54 / 54` kasus uji lulus tanpa kegagalan)**:

| Level Pengujian | Basis & Metode Uji | Terencana | Dieksekusi & Lulus | Status Evaluasi |
| :--- | :--- | :---: | :---: | :--- |
| **Level 1 — Component Test** | Whitebox JUnit 5 + Mock HTTP Server (7 Suite) | 33 | **33 / 33 (100%)** | **LULUS PENUH** (`0` Defect) |
| **Level 2 — Integration Test** | Greybox H2 Mode PostgreSQL 3NF & Anti-Orphan (2 Suite) | 10 | **10 / 10 (100%)** | **LULUS PENUH** (`0` Defect) |
| **Level 3 — System Test** | End-to-End Blackbox pada Cloud Supabase & Gemini Nyata | 11 | **11 / 11 (100%)** | **LULUS PENUH** (`0` Defect) |
| **Level 4 — Acceptance Test** | UAT Fungsional & Kuesioner SUS bersama Mitra Nyata | 6 + 10 item | *Siap Serah-Terima* | **INSTRUMEN SIAP ISI** (Bab 8–9) |
| **TOTAL VERIFIKASI TEKNIS** | **Otomatis (Maven Surefire) + Sistem Cloud Nyata** | **54** | **54 / 54 (100%)** | **VERDICT: GO FOR UAT RELEASE** |

> **Rekomendasi Kelayakan Rilis (*Test Completion Verdict*): `GO FOR PARTNER UAT & DEPLOYMENT`**  
> Seluruh kriteria keluar teknis (*Exit Criteria* `EC-01` s.d. `EC-07`) telah terpenuhi `100%` dengan **`0` cacat terbuka (*Open Critical / Major / Minor Defects = 0*)**. Aplikasi dinyatakan layak dan aman untuk diserahkan kepada Tim Marketing PT Teknotama Prakarsa Mulia pada sesi UAT dan penilaian *usability* akhir.

---

## 2. Strategi Pengujian, Lingkungan Uji & Kriteria Kelulusan (Test Plan & Completion Evaluation)

### 2.1 Strategi Pengujian Berlapis (4-Level V-Model Verification & Validation)
1. **Level 1 — Component / Whitebox Testing:** Menguji determinisme logika murni pada lapisan *Service* dan *Config* secara terisolasi tanpa ketergantungan internet, mencakup percabangan aturan bisnis `BR-01..07`, kriptografi `PBKDF2`, sanitasi *CSV Formula Injection*, resolusi jalur bundel `jpackage` 3 OS, serta simulasi respons/error REST API menggunakan server HTTP lokal.
2. **Level 2 — Integration / Greybox Testing:** Menguji interaksi nyata antara lapisan *DAO*, *UI Controller*, dan mesin SQL kompatibel PostgreSQL (4 tabel relasional 3NF + *constraint* + `JOIN` + transaksi atomik ACID `saveWithLogs`) serta kontrak *Fail-Closed Anti-Orphan* antara metadata database dan penghapusan objek bucket.
3. **Level 3 — System / End-to-End Cloud Blackbox Testing:** Menguji artefak rilis (`teknotama-crm.jar` dan installer Windows `.exe`) secara langsung terhadap infrastruktur cloud produksi **Supabase PostgreSQL Transaction Pooler (`port 6543`)**, **Supabase Private Bucket (`lead-docs`)**, dan **Google Gemini API**.
4. **Level 4 — User Acceptance & Usability Testing (UAT & SUS):** Validasi kesesuaian bisnis langsung oleh Pengguna A (**Pak Bram Bravo**) dan Pengguna B (**Tim Marketing**) menggunakan lembar UAT dan kuesioner baku 10-item **System Usability Scale (John Brooke)**.

### 2.2 Konfigurasi Lingkungan Uji & Data Uji (Test Environment & Test Data)
| Komponen Lingkungan | Spesifikasi Teknis | Peran pada Pengujian |
| :--- | :--- | :--- |
| **Perangkat & Sistem Operasi Uji** | Windows 11 64-bit (`x86_64`), resolusi `>= 1280 x 720` | Lingkungan eksekusi utama Maven Surefire, GUI Swing `FlatLightLaf`, & uji *zero-env boot* installer `.exe`. |
| **Runtime & Build Toolchain** | OpenJDK / JDK `23.0.2` (target bytecode `--release 17`), Maven Wrapper `3.9.9` | Kompilasi lintas versi Java 17+, eksekusi `maven-surefire-plugin:3.3.1`, Fat JAR Shade, & `jpackage`. |
| **Harness Otomatis Offline** | `JUnit Jupiter 5.10.3`, `H2 2.3.232` (`MODE=PostgreSQL`), `HttpServer` JDK | Eksekusi deterministik 43 pengujian otomatis tanpa koneksi internet maupun kebocoran data produksi. |
| **Infrastruktur Cloud Sistem** | Supabase PostgreSQL Pooler (`port 6543`, TLS/SSL), Private Bucket `lead-docs`, Gemini API | Target pengujian sistem *end-to-end* (`BB-01..11`), sinkronisasi multi-user, *Signed URL* 300 detik, & 2 fitur AI. |
| **Akun, Peran & Dataset Uji** | Akun aplikasi `bram` & `marketing_b`; role DB `tcrm_app_client` (RLS 4 tabel); `23` prospek B2B | Verifikasi kolaborasi lintas pengguna, penolakan DDL `DROP TABLE` (*Least-Privilege*), dan skenario jatuh tempo/foto bukti. |

### 2.3 Evaluasi Pemenuhan Kriteria Kelulusan Uji (Exit Criteria Evaluation)
| ID Kriteria | Kriteria Kelulusan Uji (Exit Criteria) | Bukti Capaian Aktual | Status |
| :---: | :--- | :--- | :---: |
| **`EC-01`** | `100%` test suite otomatis JUnit 5 lulus tanpa *failure* atau *error*. | `43 / 43` test case lulus di 9 suite (`7,245` detik, `0` gagal, `0` error). | **TERPENUHI** |
| **`EC-02`** | `100%` kebutuhan fungsional `SRS-001..025` (`Tinggi`, `Sedang`, `Rendah`) terverifikasi. | Seluruh `25 / 25` kode SRS tercakup pada kombinasi JUnit 5 dan Blackbox `BB-01..11`. | **TERPENUHI** |
| **`EC-03`** | `0` cacat terbuka (*Open Defects*) berlevel *Critical* maupun *Major*. | `5 / 5` insiden selama siklus pengembangan telah diperbaiki & ditutup (`0` *open defect*). | **TERPENUHI** |
| **`EC-04`** | Kepatuhan penuh arsitektur GUI Swing (`0` `setLayout(null)` & I/O via `SwingWorker`). | Audit kode sumber pada 34 kelas `src/main/java` menghasilkan `0` *absolute positioning*. | **TERPENUHI** |
| **`EC-05`** | Keamanan rilis publik (`0` *secret* di Git) & *Least-Privilege* pada installer mitra. | `config.properties` terisolasi; role `tcrm_app_client` ber-RLS terbukti menolak `DROP TABLE`. | **TERPENUHI** |
| **`EC-06`** | Ketahanan *Graceful Degradation* saat internet, Storage, atau API AI terganggu. | Teruji via Mock HTTP `429`/`500` & mode tanpa key: aplikasi tetap stabil tanpa *crash*. | **TERPENUHI** |
| **`EC-07`** | Kesiapan artefak rilis lintas OS serta instrumen UAT & SUS kosong bagi mitra. | Fat JAR, Setup `.exe`, bundel universal `.zip`, & formulir Bab 8–9 siap serah-terima. | **TERPENUHI** |

---

## 3. Matriks Cakupan Kebutuhan & Evaluasi Kualitas Produk (ISO/IEC 25010)

### 3.1 Matriks Keterlacakan & Cakupan Pengujian (Requirements Traceability Closure)
| Kelompok Kebutuhan | Cakupan Kode SRS / Aturan | Verifikasi Otomatis (JUnit 5) | Verifikasi Sistem & Mitra | Cakupan |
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
| **Maintainability & Testability** | `NFR.TCRM.01-004` | Pemisahan 4-Layer dengan 4 kontrak interface DAO memungkinkan 43 pengujian otomatis berjalan *offline* dalam `7,25` detik. | **Memenuhi Penuh (Modular)** |
| **Portability & Installability** | `NFR.TCRM.01-002` | `0` `setLayout(null)`, resolusi `ConfigLoader` lintas tata letak `jpackage` (Windows/macOS/Linux), installer `.exe` mandiri ber-JRE & bundel `.zip`. | **Memenuhi Penuh (Siap Distribusi)** |

---

## 4. Hasil Eksekusi Pengujian Otomatis — Level 1 & Level 2 (`.\mvnw.cmd clean test`)
Pengujian otomatis dijalankan secara *offline* menggunakan **JUnit 5 (Jupiter 5.10.3)**, **H2 Database Engine 2.3.232** (`MODE=PostgreSQL` untuk 4 tabel 3NF), dan **JDK HTTP Mock Server** (`com.sun.net.httpserver.HttpServer`) melalui **Maven Surefire Plugin 3.3.1** pada **JDK 23.0.2** dengan target kompilasi **Java 17** (diverifikasi ulang `29 Des 2026`):

| Suite Pengujian (`com.teknotama.crm`) | Jenis | Total | Lulus | Gagal | Error | Dilewati | Waktu (`clean test`) |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| `config.ConfigLoaderTest` | Whitebox (Resolusi Installer Lintas OS) | 3 | 3 | 0 | 0 | 0 | 0.143 s |
| `dao.PostgresDaoIntegrationTest` | Greybox (H2 PG Mode — 4 Tabel) | 8 | 8 | 0 | 0 | 0 | 0.919 s |
| `service.ClosingEvaluatorTest` | Whitebox | 3 | 3 | 0 | 0 | 0 | 0.010 s |
| `service.CsvExporterTest` | Whitebox | 4 | 4 | 0 | 0 | 0 | 0.025 s |
| `service.GeminiAiServiceTest` | Whitebox + Mock HTTP | 4 | 4 | 0 | 0 | 0 | 0.326 s |
| `service.LeadValidatorTest` | Whitebox | 13 | 13 | 0 | 0 | 0 | 0.058 s |
| `service.PasswordHasherTest` | Whitebox | 2 | 2 | 0 | 0 | 0 | 0.107 s |
| `service.SupabaseStorageServiceTest` | Whitebox + Mock HTTP (`BR-07`) | 4 | 4 | 0 | 0 | 0 | 0.059 s |
| `ui.MainFrameAntiOrphanTest` | Integration (Anti-Orphan `SRS-010`) | 2 | 2 | 0 | 0 | 0 | 0.125 s |
| **TOTAL SUITE (9 SUITE)** | **Whitebox + Greybox + Integration** | **43** | **43** | **0** | **0** | **0** | **BUILD SUCCESS (7.245 s)** |

### 4.1 Rincian Level 1 — Component / Whitebox Testing (33 Test Case Lulus)

#### 4.1.1 `LeadValidatorTest` (13 Test Case — 13 Lulus)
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

#### 4.1.2 `PasswordHasherTest` (2 Test Case — 2 Lulus)
Menguji `NFR.TCRM.01-001` (`PBKDF2WithHmacSHA256`):
1. `hashAndVerifyShouldWorkWithSaltedPbkdf2` — memverifikasi hash tidak menyimpan plaintext, salt acak menghasilkan keluaran unik untuk sandi sama, serta verifikasi *constant-time* menolak sandi salah, kosong, maupun hash rusak.
2. `hashBlankOrNullShouldThrow` — mencegah pembuatan hash untuk kata sandi kosong/`null`.

#### 4.1.3 `ClosingEvaluatorTest` (3 Test Case — 3 Lulus)
Menguji `SRS.TCRM.01-023` dan `BR-05`:
1. `evaluateByPeriodShouldFilterMonthlyYearlyAllAndCalculateClosingRate` — memverifikasi `evaluateByPeriod` & `filterByPeriod` bulanan (`YYYY-MM`), tahunan (`YYYY`), semua periode, rumus deterministik `Closing Rate (%)`, proyek `Won` menunggu dokumentasi, serta peringkat `blocker_reason`.
2. `closingRateShouldBeZeroWhenNoClosedLeadsExist` — memverifikasi `calculateClosingRate(0, 0)` bernilai `0.0%` dan `calculateClosingRate(3, 1)` = `75.0%`.
3. `emptyOrNullLeadsShouldReturnZeroMetrics` — daftar kosong/`null` menghasilkan metrik aman tanpa exception.

#### 4.1.4 `CsvExporterTest` (4 Test Case — 4 Lulus)
Menguji `SRS.TCRM.01-025`:
1. `exportShouldWriteUtf8Bom17ColumnsAndEscapeCommasQuotesNewlines` — memverifikasi 3 byte UTF-8 BOM (`0xEF 0xBB 0xBF`), seluruh 17 kolom termasuk `PIC Sales (Pemilik)` & `Diperbarui Oleh`, serta *escaping* RFC 4180 (koma, tanda kutip ganda `""`, newline `\n`).
2. `exportEmptyListShouldStillWriteHeaderWithBom` — daftar kosong tetap menulis header 17 kolom ber-BOM.
3. `escapeCsvShouldHandleNullAndPlainStrings` — menangani `null`, string biasa, koma, dan tanda kutip.
4. `escapeCsvShouldNeutralizeSpreadsheetFormulaInjectionAndPlusPhoneNumbers` — memverifikasi netralisasi awalan `=`, `+` (termasuk nomor WhatsApp `+62...`), `-`, `@`, dan `\t` dengan prefiks `'` untuk mencegah *CSV Formula Injection*.

#### 4.1.5 `GeminiAiServiceTest` (4 Test Case — 4 Lulus)
Menguji AI #1 (`SRS.TCRM.01-021`), AI #2 (`SRS.TCRM.01-024`), `BR-06`, dan *graceful degradation* (`NFR.TCRM.01-003`) memakai server HTTP mock lokal:
1. `generateFollowupDraftShouldParseMockGeminiResponseAndIncludeLogsInPrompt` — memverifikasi payload prompt memuat konteks `followup_logs` penulis Pengguna B serta parsing JSON Gemini menjadi `FollowupSuggestion`.
2. `generateFollowupDraftShouldSkipGeminiThinkingPartAndUseFinalAnswerPart` — memverifikasi parser melewati bagian `"thought": true` pada model Gemini 3.x dan mengekstrak bagian jawaban JSON akhir.
3. `generateFollowupDraftShouldGracefullyFallbackWhenApiKeyMissingOrHttpError` — memverifikasi tanpa `GEMINI_API_KEY` atau saat HTTP 429, sistem tetap menghasilkan ringkasan & template draf manual tanpa crash.
4. `analyzeBlockersShouldParseClustersAndHandleEmptyOrServerFailure` — memverifikasi parsing klaster semantik + 3 rekomendasi aksi, penanganan daftar kendala kosong, serta fallback aman saat HTTP 500.

#### 4.1.6 `SupabaseStorageServiceTest` (4 Test Case — 4 Lulus)
Menguji Two-Tier Storage (`SRS.TCRM.01-016`, `UC-05`, `BR-07`, `NFR.TCRM.01-001`, `NFR.TCRM.01-003`) memakai server HTTP mock lokal:
1. `validateImageFileShouldAcceptValidExtensionsAndRejectInvalidOrOversized` — memverifikasi penerimaan ekstensi `.jpg`, `.jpeg`, `.png`, `.webp` (*case-insensitive*) serta penolakan `.pdf`, berkas 0 byte, berkas tidak ada, dan berkas `5.242.881` byte (> 5 MB, `BR-07`).
2. `buildStoragePathShouldSanitizeTraversalAndSpecialCharacters` — memverifikasi sanitasi `../../etc/passwd foto survey #1 (Ciawi).PNG` menjadi jalur aman `leads/{id}/{uuid}_...` tanpa *path traversal* maupun spasi.
3. `uploadImageShouldSendSupabaseHeadersAndFallbackGracefullyWhenUnconfigured` — memverifikasi *graceful degradation* saat `supabase.url`/`supabase.key` masih placeholder serta pengiriman header autentikasi `apikey`, `Authorization: Bearer`, `Content-Type`, dan `x-upsert: false` via HTTP POST.
4. `signedUrlDownloadAndDeleteShouldParseJsonAndHandleHttpErrors` — memverifikasi `createSignedUrl` (`{"expiresIn":300}`), pengunduhan byte gambar via `downloadBytesFromUrl`, penghapusan objek `DELETE` (200 & 404 idempoten), serta penanganan error HTTP 500 secara ramah.

#### 4.1.7 `ConfigLoaderTest` (3 Test Case — 3 Lulus)
Menguji resolusi konfigurasi otomatis tanpa setup `.env` manual (`SRS.TCRM.01-001`, `NFR.TCRM.01-001`, `NFR.TCRM.01-002`) pada struktur paket native `jpackage`:
1. `bundledAppDirectoryConfigShouldResolveAcrossWindowsMacAndLinuxJpackageLayouts` — memverifikasi penemuan otomatis `config.properties` pada tata letak instalasi Windows (`<InstallDir>\app\`), macOS (`TeknotamaCRM.app/Contents/app/`), dan Linux (`/opt/teknotama-crm/lib/app/`).
2. `userProfileOverrideShouldTakePrecedenceAndPlaceholderShouldSkipToValidBundledConfig` — memverifikasi berkas placeholder dilewati otomatis ke konfigurasi bundel yang valid, serta prioritas *override* profil pengguna `~/.tcrm/config.properties`.
3. `missingAllCandidatesShouldFallbackCleanlyToDefaultPath` — memverifikasi fallback aman ke jalur standar saat seluruh lokasi kandidat kosong.

### 4.2 Rincian Level 2 — Integration / Greybox & Anti-Orphan Testing (10 Test Case Lulus)

#### 4.2.1 `PostgresDaoIntegrationTest` (8 Test Case — 8 Lulus)
Dijalankan terhadap skema riil 4 tabel 3NF `data/schema_postgres.sql` (`users`, `leads`, `followup_logs`, `lead_attachments` + 5 indeks) dalam mode kompatibilitas PostgreSQL (`MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE`):
1. `initializeSchemaShouldBeIdempotentAndSeedUsersSafely` — memverifikasi eksekusi berulang `initializeSchema()`, `testConnection()`, dan *seeding* aman Pengguna A (`bram`) & Pengguna B (`marketing_b`) dengan sandi ter-hash (`SRS.TCRM.01-001`, `002`).
2. `insertAndFindAllShouldOrderPrioritiesAndJoinMultiUserNames` — memverifikasi `JOIN users` menampilkan nama `assigned_to_name` & `updated_by_name` serta urutan prioritas `SRS.TCRM.01-004`.
3. `updateAndFollowupLogsShouldSupportMultiUserAttributionAndCascadeDelete` — memverifikasi penambahan log kolaboratif Pengguna A & B pada `followup_logs`, pembaruan `updated_by`, serta `ON DELETE CASCADE` saat prospek dihapus (`SRS.TCRM.01-009`, `010`, `013`).
4. `searchAndFilterShouldUseIlikeAndResistSqlInjection` — memverifikasi `ILIKE` *case-insensitive*, filter status kombinasi, dan ketahanan `PreparedStatement` terhadap payload `'; DROP TABLE leads; --` (`SRS.TCRM.01-017`, `018`, `NFR.TCRM.01-001`).
5. `leadAttachmentsShouldInsertJoinUsersEnforce5MbCheckAndCascadeOnLeadDelete` — memverifikasi penyisipan & `LEFT JOIN users` pada `lead_attachments`, pemformatan ukuran (`KB`/`MB`), batasan DB `CHECK (file_size_bytes > 0 AND file_size_bytes <= 5242880)`, penghapusan satuan, serta `ON DELETE CASCADE` saat prospek dihapus (`SRS.TCRM.01-010`, `016`, `BR-07`).
6. `configLoaderShouldLoadPropertiesRejectPlaceholdersAndMaskHost` — memverifikasi penolakan placeholder DB/Gemini/Storage dari `config.example.properties`, pembacaan kredensial valid termasuk `supabase.url` & `supabase.storage.bucket`, serta penyembunyian kata sandi pada `getMaskedDbSummary()`.
7. `saveWithLogsShouldCommitAtomicallyAndRollbackLeadOnLogFailure` — memverifikasi `PostgresLeadDao.saveWithLogs` menyimpan prospek + batch log secara atomik, dan membatalkan penuh baris induk `leads` (*rollback* ACID) ketika salah satu log gagal agar tidak ada prospek duplikat.
8. `databaseManagerShouldAutoInjectPrepareThresholdZeroForPostgresUrls` — memverifikasi `DatabaseManager.buildConnectionProperties` menyuntikkan otomatis `prepareThreshold=0`, `connectTimeout=10`, dan `socketTimeout=15` untuk koneksi PgBouncer PostgreSQL.

#### 4.2.2 `MainFrameAntiOrphanTest` (2 Test Case — 2 Lulus)
Menguji kontrak *fail-closed* anti-*orphan* pada `MainFrame.deleteLeadWithCleanup` (`SRS.TCRM.01-010`, SDD Sec. 6.1.2):
1. `deleteLeadWithCleanupShouldAbortWhenLeadHasAttachmentsAndStorageUnconfiguredOrFails` — memverifikasi bila prospek masih memiliki lampiran dan Storage belum dikonfigurasi atau HTTP `DELETE` mengembalikan 500, penghapusan prospek dibatalkan sehingga tidak memicu `CASCADE` meninggalkan *orphan file*; hanya setelah HTTP 200 barulah baris `leads` & `lead_attachments` dihapus bersih.
2. `deleteLeadWithCleanupShouldDeleteLeadDirectlyWhenNoAttachmentsExistEvenIfStorageUnconfigured` — memverifikasi prospek tanpa lampiran tetap dapat dihapus meski Storage belum dikonfigurasi.

---

## 5. Spesifikasi & Log Pengujian Sistem End-to-End — Level 3 (Blackbox Cloud)
> **Konteks Eksekusi (`ISO/IEC/IEEE 29119-3 Test Case Specification & Execution Log`):** Seluruh 11 spesifikasi uji sistem (`BB-01` s.d. `BB-11`) dieksekusi pada `29 Des 2026` di lingkungan **Windows 11 + JRE Mandiri / JDK 23.0.2** terhubung langsung ke **Supabase PostgreSQL Pooler (`port 6543`)**, **Supabase Private Bucket (`lead-docs`)**, dan **Google Gemini API**.

| ID & Acuan | Prasyarat (Preconditions) | Prosedur & Data Uji | Hasil Diharapkan (Expected) | Hasil Aktual Teramati (Actual) | Status |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **`BB-01`**<br>`UC-01`<br>`SRS-001` | Artefak JAR & installer `.exe` tersedia; DB cloud aktif di port `6543`. | 1) Jalankan JAR di folder tanpa config;<br>2) Jalankan installer `.exe` dari `%TEMP%` (bundel `tcrm_app_client`). | Tanpa config muncul dialog panduan aman; pada installer, bundel terdeteksi otomatis & `LoginDialog` tampil. | Dialog panduan tampil ramah tanpa stacktrace; installer langsung membuka `LoginDialog` tanpa `.env` manual. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-02`**<br>`UC-01`<br>`SRS-002..004` | Akun `bram` & `marketing_b` terdaftar di tabel `users`. | 1) Uji sandi salah lalu login benar sebagai `bram`;<br>2) Ubah data, logout, login `marketing_b`. | Sandi salah ditolak; setelah login, 23 prospek tersinkron terurut jadwal aktif terdekat di atas `Won`/`Lost`. | Verifikasi `PBKDF2` akurat; kedua sesi melihat perubahan cloud identik dengan urutan prioritas benar. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-03`**<br>`UC-02`<br>`SRS-005..008` | Sesi aktif sebagai `bram` di `MainFrame`. | Klik `+ Tambah Prospek`, isi PT, PIC, WA `+62812...`, kategori layanan, status `Contacted`, tanggal aktif, & `assigned_to`. | Baris tersimpan ke PostgreSQL, dialog menutup, `JTable` dan 4 kartu KPI langsung diperbarui. | Data tersimpan dalam `< 1` detik, nama PIC Sales muncul hasil `JOIN users`, dan angka KPI bertambah. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-04`**<br>`UC-02`<br>`SRS-006..008` | Dialog `LeadFormDialog` terbuka. | 1) Kosongkan nama PT;<br>2) Kosongkan WA & email;<br>3) Isi tanggal non-kalender `2026-02-30` pada status aktif. | `LeadValidator` menolak penyimpanan, menampilkan rincian salah Bahasa Indonesia, & form tetap terbuka. | Ketiga input invalid ditolak tepat sesuai `BR-01..02` & `ResolverStyle.STRICT` tanpa kehilangan ketikan lain. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-05`**<br>`UC-03`<br>`SRS-009, 011..015` | Satu prospek aktif dipilih pada tabel utama. | Buka `Ubah`, ganti status ke `Site Survey`, isi `blocker_reason` & `doc_status`, klik `+ Catat Log Follow-Up Hari Ini`, lalu `Simpan`. | Transaksi `saveWithLogs` mencatat `updated_by` dan menambah kronologi beridentitas penulis di panel bawah. | Prospek & log tersimpan atomik; panel bawah menampilkan tanggal, nama penulis, serta isi catatan baru. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-06`**<br>`UC-04`<br>`SRS-010` | Prospek uji memiliki lampiran foto di bucket `lead-docs`. | 1) Klik `Hapus` lalu pilih `Tidak`;<br>2) Simulasikan kegagalan akses Storage;<br>3) Klik `Hapus` -> `Ya` saat Storage aktif. | Saat gagal Storage, hapus DB batal (*fail-closed*); saat Storage sukses, objek bucket & baris DB bersih bersama. | Konfirmasi menyebut nama PT; mode gagal menolak hapus DB; mode aktif membersihkan objek bucket lalu baris SQL. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-07`**<br>`UC-05`<br>`SRS-015..016` | Prospek dipilih; bucket privat `lead-docs` aktif (`BR-07`). | Buka `Foto Bukti`:<br>1) Uji unggah `.pdf` & file `> 5 MB`;<br>2) Unggah `.png` `<= 5 MB` + caption;<br>3) Klik baris untuk pratinjau. | File non-gambar/`> 5 MB` ditolak; foto valid masuk bucket (`0` `BYTEA`), metadata tampil, & pratinjau muncul via *Signed URL*. | Validasi menolak `.pdf`/`> 5 MB`; foto `survey_wifi_ciawi.png` (`32,5 KB`) tampil tajam via *Signed URL* 300 dtk. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-08`**<br>`UC-06`<br>`SRS-017..018` | Tabel memuat `23` prospek lintas kota & status. | Ketik kata kunci lokasi `"ciawi"` (huruf kecil), kombinasikan filter status `Site Survey`, lalu klik `Reset`. | Pencarian `ILIKE` menyaring baris secara *case-insensitive* non-blocking; tombol `Reset` memulihkan `23` baris. | Penyaringan berjalan mulus dengan *debounce* 250 ms tanpa *freeze* UI; `Reset` mengembalikan seluruh data. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-09`**<br>`UC-07`<br>`SRS-019..021` | Tersedia prospek aktif bertanggal lewat & riwayat log lintas user. | Amati 4 kartu KPI & baris merah (`BR-03`), lalu klik `Bantu Follow-Up (AI)` dalam kondisi online & simulasi tanpa key. | Baris jatuh tempo tersorot merah; AI merangkum handover 2 kalimat + draf WA/Email siap salin (`BR-06`) & punya fallback lokal. | Sorotan `(Lewat)` akurat (mengabaikan `Won`/`Lost`); Gemini menghasilkan ringkasan kontekstual & tombol salin bekerja. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-10`**<br>`UC-08`<br>`SRS-022..024` | Tersedia data `Won`, `Lost`, dan variasi teks `blocker_reason`. | Klik header kolom untuk *sorting*, buka `Evaluasi Closing`, ganti filter periode, lalu klik `Analisis Pola Kendala (AI)`. | `Closing Rate (%)` dihitung deterministik Java (`BR-05`) & tidak berubah oleh AI; AI merumuskan klaster + 3 saran aksi. | Rasio `Won/(Won+Lost)` konsisten `100%` deterministik; tab AI menampilkan klaster kendala & 3 rekomendasi relevan. | **[✓] Lulus**<br>29 Des 2026 |
| **`BB-11`**<br>`UC-09`<br>`SRS-025` | Daftar prospek mengandung nomor `+62...` dan koma pada catatan. | Klik `Ekspor CSV`, simpan berkas, buka langsung di Microsoft Excel, lalu uji ekspor ulang saat berkas sedang dikunci Excel. | CSV mengandung UTF-8 BOM 17 kolom rapi, nomor `+62` tidak jadi error `#NAME?`, & file terkunci ditangani ramah. | Excel membuka 17 kolom rapi tanpa karakter rusak, prefiks `'` mengamankan nomor `+62`, & dialog kunci file ramah. | **[✓] Lulus**<br>29 Des 2026 |

---

## 6. Log Temuan & Penyelesaian Cacat Selama Siklus Uji (Defect Resolution Summary)
Sesuai klausul *Summary of Deficiencies / Incident Reports* pada **ISO/IEC/IEEE 29119-3 (eks IEEE 829)**, tabel berikut mendokumentasikan lima cacat teknis nyata yang terdeteksi selama pengujian integrasi dan sistem beserta tindakan perbaikannya. Seluruh insiden telah ditutup dan dikunci dengan pengujian regresi otomatis (**`0` Open Defects**):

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
| Item Verifikasi | Target | Hasil Pengecekan Lokal (`29 Des 2026`) |
| :--- | :--- | :--- |
| Artefak Fat JAR | `target/teknotama-crm.jar` | Terbentuk (`2.725.146` byte, v2.1.0) via `.\mvnw.cmd -q package` |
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
1. **Harness SQL Relasional In-Memory (`PostgresDaoIntegrationTest`):** Dapat dijalankan ulang setiap ada perubahan kueri atau skema 3NF tanpa membutuhkan koneksi internet.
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
