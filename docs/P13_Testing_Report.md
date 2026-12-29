# Laporan Pengujian, UAT & Packaging Final — Pertemuan 13 (Versi 2.1)

**Aplikasi:** Aplikasi Pencatatan Prospek B2B dan Jadwal Follow-Up Proyek IT PT Teknotama Prakarsa Mulia (`TCRM`)  
**Mahasiswa:** Muhammad Farrel Haidar (NIM: 54240178) — S1 Teknik Informatika, IBIKKG  
**Dosen Pengampu:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.  
**Kelompok Pengguna (Multi-User):** Tim Marketing PT Teknotama Prakarsa Mulia — Pengguna A (**Pak Bram Bravo**) & Pengguna B (**Anggota Tim Marketing**)  
**Repository Target:** https://github.com/Farrel4411l/Project-Java.git  

---

## 1. Ringkasan Eksekusi Pengujian Otomatis (`.\mvnw.cmd clean test` & `package`)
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

---

## 2. Rincian Pengujian Whitebox (JUnit 5 — 33 Test Case Lulus)

### 2.1 `LeadValidatorTest` (13 Test Case — 13 Lulus)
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

### 2.2 `PasswordHasherTest` (2 Test Case — 2 Lulus)
Menguji `NFR.TCRM.01-001` (`PBKDF2WithHmacSHA256`):
1. `hashAndVerifyShouldWorkWithSaltedPbkdf2` — memverifikasi hash tidak menyimpan plaintext, salt acak menghasilkan keluaran unik untuk sandi sama, serta verifikasi *constant-time* menolak sandi salah, kosong, maupun hash rusak.
2. `hashBlankOrNullShouldThrow` — mencegah pembuatan hash untuk kata sandi kosong/`null`.

### 2.3 `ClosingEvaluatorTest` (3 Test Case — 3 Lulus)
Menguji `SRS.TCRM.01-023` dan `BR-05`:
1. `evaluateByPeriodShouldFilterMonthlyYearlyAllAndCalculateClosingRate` — memverifikasi `evaluateByPeriod` & `filterByPeriod` bulanan (`YYYY-MM`), tahunan (`YYYY`), semua periode, rumus deterministik `Closing Rate (%)`, proyek `Won` menunggu dokumentasi, serta peringkat `blocker_reason`.
2. `closingRateShouldBeZeroWhenNoClosedLeadsExist` — memverifikasi `calculateClosingRate(0, 0)` bernilai `0.0%` dan `calculateClosingRate(3, 1)` = `75.0%`.
3. `emptyOrNullLeadsShouldReturnZeroMetrics` — daftar kosong/`null` menghasilkan metrik aman tanpa exception.

### 2.4 `CsvExporterTest` (4 Test Case — 4 Lulus)
Menguji `SRS.TCRM.01-025`:
1. `exportShouldWriteUtf8Bom17ColumnsAndEscapeCommasQuotesNewlines` — memverifikasi 3 byte UTF-8 BOM (`0xEF 0xBB 0xBF`), seluruh 17 kolom termasuk `PIC Sales (Pemilik)` & `Diperbarui Oleh`, serta *escaping* RFC 4180 (koma, tanda kutip ganda `""`, newline `\n`).
2. `exportEmptyListShouldStillWriteHeaderWithBom` — daftar kosong tetap menulis header 17 kolom ber-BOM.
3. `escapeCsvShouldHandleNullAndPlainStrings` — menangani `null`, string biasa, koma, dan tanda kutip.
4. `escapeCsvShouldNeutralizeSpreadsheetFormulaInjectionAndPlusPhoneNumbers` — memverifikasi netralisasi awalan `=`, `+` (termasuk nomor WhatsApp `+62...`), `-`, `@`, dan `\t` dengan prefiks `'` untuk mencegah *CSV Formula Injection*.

### 2.5 `GeminiAiServiceTest` (4 Test Case — 4 Lulus)
Menguji AI #1 (`SRS.TCRM.01-021`), AI #2 (`SRS.TCRM.01-024`), `BR-06`, dan *graceful degradation* (`NFR.TCRM.01-003`) memakai server HTTP mock lokal:
1. `generateFollowupDraftShouldParseMockGeminiResponseAndIncludeLogsInPrompt` — memverifikasi payload prompt memuat konteks `followup_logs` penulis Pengguna B serta parsing JSON Gemini menjadi `FollowupSuggestion`.
2. `generateFollowupDraftShouldSkipGeminiThinkingPartAndUseFinalAnswerPart` — memverifikasi parser melewati bagian `"thought": true` pada model Gemini 3.x dan mengekstrak bagian jawaban JSON akhir.
3. `generateFollowupDraftShouldGracefullyFallbackWhenApiKeyMissingOrHttpError` — memverifikasi tanpa `GEMINI_API_KEY` atau saat HTTP 429, sistem tetap menghasilkan ringkasan & template draf manual tanpa crash.
4. `analyzeBlockersShouldParseClustersAndHandleEmptyOrServerFailure` — memverifikasi parsing klaster semantik + 3 rekomendasi aksi, penanganan daftar kendala kosong, serta fallback aman saat HTTP 500.

### 2.6 `SupabaseStorageServiceTest` (4 Test Case — 4 Lulus — BARU v2.1)
Menguji Two-Tier Storage (`SRS.TCRM.01-016`, `UC-05`, `BR-07`, `NFR.TCRM.01-001`, `NFR.TCRM.01-003`) memakai server HTTP mock lokal:
1. `validateImageFileShouldAcceptValidExtensionsAndRejectInvalidOrOversized` — memverifikasi penerimaan ekstensi `.jpg`, `.jpeg`, `.png`, `.webp` (*case-insensitive*) serta penolakan `.pdf`, berkas 0 byte, berkas tidak ada, dan berkas `5.242.881` byte (> 5 MB, `BR-07`).
2. `buildStoragePathShouldSanitizeTraversalAndSpecialCharacters` — memverifikasi sanitasi `../../etc/passwd foto survey #1 (Ciawi).PNG` menjadi jalur aman `leads/{id}/{uuid}_...` tanpa *path traversal* maupun spasi.
3. `uploadImageShouldSendSupabaseHeadersAndFallbackGracefullyWhenUnconfigured` — memverifikasi *graceful degradation* saat `supabase.url`/`supabase.key` masih placeholder serta pengiriman header autentikasi `apikey`, `Authorization: Bearer`, `Content-Type`, dan `x-upsert: false` via HTTP POST.
4. `signedUrlDownloadAndDeleteShouldParseJsonAndHandleHttpErrors` — memverifikasi `createSignedUrl` (`{"expiresIn":300}`), pengunduhan byte gambar via `downloadBytesFromUrl`, penghapusan objek `DELETE` (200 & 404 idempoten), serta penanganan error HTTP 500 secara ramah.

### 2.7 `ConfigLoaderTest` (3 Test Case — 3 Lulus — Distribusi Installer Lintas OS)
Menguji resolusi konfigurasi otomatis tanpa setup `.env` manual (`SRS.TCRM.01-001`, `NFR.TCRM.01-001`, `NFR.TCRM.01-002`) pada struktur paket native `jpackage`:
1. `bundledAppDirectoryConfigShouldResolveAcrossWindowsMacAndLinuxJpackageLayouts` — memverifikasi penemuan otomatis `config.properties` pada tata letak instalasi Windows (`<InstallDir>\app\`), macOS (`TeknotamaCRM.app/Contents/app/`), dan Linux (`/opt/teknotama-crm/lib/app/`).
2. `userProfileOverrideShouldTakePrecedenceAndPlaceholderShouldSkipToValidBundledConfig` — memverifikasi berkas placeholder dilewati otomatis ke konfigurasi bundel yang valid, serta prioritas *override* profil pengguna `~/.tcrm/config.properties`.
3. `missingAllCandidatesShouldFallbackCleanlyToDefaultPath` — memverifikasi fallback aman ke jalur standar saat seluruh lokasi kandidat kosong.

---

## 3. Rincian Pengujian Greybox & Anti-Orphan Integration (10 Test Case Lulus)

### 3.1 `PostgresDaoIntegrationTest` (8 Test Case — 8 Lulus)
Dijalankan terhadap skema riil 4 tabel 3NF `data/schema_postgres.sql` (`users`, `leads`, `followup_logs`, `lead_attachments` + 5 indeks) dalam mode kompatibilitas PostgreSQL (`MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE`):
1. `initializeSchemaShouldBeIdempotentAndSeedUsersSafely` — memverifikasi eksekusi berulang `initializeSchema()`, `testConnection()`, dan *seeding* aman Pengguna A (`bram`) & Pengguna B (`marketing_b`) dengan sandi ter-hash (`SRS.TCRM.01-001`, `002`).
2. `insertAndFindAllShouldOrderPrioritiesAndJoinMultiUserNames` — memverifikasi `JOIN users` menampilkan nama `assigned_to_name` & `updated_by_name` serta urutan prioritas `SRS.TCRM.01-004`.
3. `updateAndFollowupLogsShouldSupportMultiUserAttributionAndCascadeDelete` — memverifikasi penambahan log kolaboratif Pengguna A & B pada `followup_logs`, pembaruan `updated_by`, serta `ON DELETE CASCADE` saat prospek dihapus (`SRS.TCRM.01-009`, `010`, `013`).
4. `searchAndFilterShouldUseIlikeAndResistSqlInjection` — memverifikasi `ILIKE` *case-insensitive*, filter status kombinasi, dan ketahanan `PreparedStatement` terhadap payload `'; DROP TABLE leads; --` (`SRS.TCRM.01-017`, `018`, `NFR.TCRM.01-001`).
5. `leadAttachmentsShouldInsertJoinUsersEnforce5MbCheckAndCascadeOnLeadDelete` — memverifikasi penyisipan & `LEFT JOIN users` pada `lead_attachments`, pemformatan ukuran (`KB`/`MB`), batasan DB `CHECK (file_size_bytes > 0 AND file_size_bytes <= 5242880)`, penghapusan satuan, serta `ON DELETE CASCADE` saat prospek dihapus (`SRS.TCRM.01-010`, `016`, `BR-07`).
6. `configLoaderShouldLoadPropertiesRejectPlaceholdersAndMaskHost` — memverifikasi penolakan placeholder DB/Gemini/Storage dari `config.example.properties`, pembacaan kredensial valid termasuk `supabase.url` & `supabase.storage.bucket`, serta penyembunyian kata sandi pada `getMaskedDbSummary()`.
7. `saveWithLogsShouldCommitAtomicallyAndRollbackLeadOnLogFailure` — memverifikasi `PostgresLeadDao.saveWithLogs` menyimpan prospek + batch log secara atomik, dan membatalkan penuh baris induk `leads` (*rollback* ACID) ketika salah satu log gagal agar tidak ada prospek duplikat.
8. `databaseManagerShouldAutoInjectPrepareThresholdZeroForPostgresUrls` — memverifikasi `DatabaseManager.buildConnectionProperties` menyuntikkan otomatis `prepareThreshold=0`, `connectTimeout=10`, dan `socketTimeout=15` untuk koneksi PgBouncer PostgreSQL.

### 3.2 `MainFrameAntiOrphanTest` (2 Test Case — 2 Lulus)
Menguji kontrak *fail-closed* anti-*orphan* pada `MainFrame.deleteLeadWithCleanup` (`SRS.TCRM.01-010`, SDD Sec. 6.1.2):
1. `deleteLeadWithCleanupShouldAbortWhenLeadHasAttachmentsAndStorageUnconfiguredOrFails` — memverifikasi bila prospek masih memiliki lampiran dan Storage belum dikonfigurasi atau HTTP `DELETE` mengembalikan 500, penghapusan prospek dibatalkan sehingga tidak memicu `CASCADE` meninggalkan *orphan file*; hanya setelah HTTP 200 barulah baris `leads` & `lead_attachments` dihapus bersih.
2. `deleteLeadWithCleanupShouldDeleteLeadDirectlyWhenNoAttachmentsExistEvenIfStorageUnconfigured` — memverifikasi prospek tanpa lampiran tetap dapat dihapus meski Storage belum dikonfigurasi.

---

## 4. Matriks Pengujian Blackbox (`SRS.TCRM.01-001` s.d. `SRS.TCRM.01-025`)
> **Lingkup Pengujian Blackbox Pengembang (`29 Des 2026`):** Seluruh 11 skenario fungsional (`BB-01` s.d. `BB-11`) telah diuji secara *end-to-end* pada lingkungan **Windows 11 + JDK 23.0.2** terhubung langsung ke **Supabase PostgreSQL (`port 6543`)**, **Supabase Private Storage (`lead-docs`)**, dan **Google Gemini API**. Adapun lembar penerimaan pengguna nyata (**UAT Bab 5** & **SUS Bab 6**) tetap dibiarkan **KOSONG SIAP ISI** untuk sesi serah terima bersama mitra.

| ID | Use Case | Kode SRS | Skenario & Input Uji | Hasil yang Diharapkan | Cakupan Otomatis | Hasil Uji Blackbox |
| :---: | :---: | :--- | :--- | :--- | :--- | :---: |
| **BB-01** | `UC-01` | `SRS.TCRM.01-001` | Jalankan JAR tanpa file config, lalu dengan `config.properties` ke Supabase | Tanpa config: pesan panduan muncul aman; dengan config: DDL 4 tabel terbentuk idempoten | Smoke test JAR & `PostgresDaoIntegration` | **[✓] Lulus**<br>(29 Des 2026) |
| **BB-02** | `UC-01` | `SRS.TCRM.01-002..004` | Login sebagai `bram`, lalu tambah/ubah data & buka pada akun `marketing_b` | Autentikasi berhasil, sinkronisasi cloud & urutan aktif terdekat -> `Won`/`Lost` | `PostgresDaoIntegration`, `PasswordHasherTest` | **[✓] Lulus**<br>(29 Des 2026) |
| **BB-03** | `UC-02` | `SRS.TCRM.01-005..008` | Klik `+ Tambah Prospek`, isi data valid & pilih penanggung jawab (`assigned_to`) | Data masuk ke Supabase, dialog tutup, tabel & KPI langsung terbarui | `LeadValidatorTest`, `PostgresDaoIntegration` | **[✓] Lulus**<br>(29 Des 2026) |
| **BB-04** | `UC-02` | `SRS.TCRM.01-006..008` | Uji nama perusahaan kosong, kontak kosong/format salah, tanggal `2026-02-30` | Dialog validasi Bahasa Indonesia menolak & form tetap terbuka | `LeadValidatorTest` (13 test) | **[✓] Lulus**<br>(29 Des 2026) |
| **BB-05** | `UC-03` | `SRS.TCRM.01-009`, `011..015` | Buka ubah data -> ubah status -> klik `+ Catat Log Follow-Up Hari Ini`, isi kendala & `doc_status` | `updated_by` mencatat pengubah terakhir; `followup_logs` menyimpan kronologi + penulis | `PostgresDaoIntegration` (`saveWithLogs`) | **[✓] Lulus**<br>(29 Des 2026) |
| **BB-06** | `UC-04` | `SRS.TCRM.01-010` | Pilih baris berfoto bukti -> klik `Hapus` -> uji `Tidak`, uji Storage gagal (*fail-closed*), lalu uji `Ya` saat Storage aktif | Konfirmasi menyebut nama perusahaan; bila hapus objek bucket gagal, prospek aman tidak terhapus; bila sukses, bucket & DB terhapus bersih | `PostgresDaoIntegration`, `SupabaseStorageTest`, `MainFrameAntiOrphan` | **[✓] Lulus**<br>(29 Des 2026) |
| **BB-07** | `UC-05` | `SRS.TCRM.01-015..016` | Buka `Foto Bukti`, uji unggah `.pdf` / > 5 MB (ditolak `BR-07`), unggah `.jpg/.png` <= 5 MB + caption, pratinjau Signed URL, lalu hapus | File invalid ditolak; foto valid terunggah ke bucket & `lead_attachments`, pratinjau muncul proporsional, hapus membersihkan bucket dulu | `SupabaseStorageTest`, `PostgresDaoIntegration` | **[✓] Lulus**<br>(29 Des 2026) |
| **BB-08** | `UC-06` | `SRS.TCRM.01-017..018` | Ketik kata kunci (Perusahaan, PIC, atau Lokasi), pilih status, tekan `Reset` | Filter `ILIKE` bekerja real-time dan `Reset` memulihkan daftar penuh | `PostgresDaoIntegration` | **[✓] Lulus**<br>(29 Des 2026) |
| **BB-09** | `UC-07` | `SRS.TCRM.01-019..021` | Cek 4 KPI, sorotan merah jatuh tempo (`BR-03`), & klik `Bantu Follow-Up (AI)` (online & offline) | KPI akurat; muncul ringkasan 2 kalimat + draf WA/Email siap salin (`BR-06`) dengan fallback aman | `LeadValidatorTest`, `GeminiAiServiceTest` | **[✓] Lulus**<br>(29 Des 2026) |
| **BB-10** | `UC-08` | `SRS.TCRM.01-022..024` | Urutkan kolom tabel, buka `Evaluasi Closing`, klik `Analisis Pola Kendala (AI)` | `Closing Rate %` deterministik tidak berubah; AI menghasilkan klaster + 3 rekomendasi | `ClosingEvaluatorTest`, `GeminiAiServiceTest` | **[✓] Lulus**<br>(29 Des 2026) |
| **BB-11** | `UC-09` | `SRS.TCRM.01-025` | Klik `Ekspor CSV`, buka di Microsoft Excel (dan uji proteksi formula `+62` & file terkunci) | Berkas CSV UTF-8 BOM 17 kolom rapi; nomor `+62` aman; file terkunci menampilkan dialog ramah | `CsvExporterTest` | **[✓] Lulus**<br>(29 Des 2026) |

---

## 5. Instrumen User Acceptance Testing (UAT) — Kosong Siap Isi
> **INSTRUMEN KOSONG SIAP ISI:** Bagian ini diisi langsung bersama **Tim Marketing PT Teknotama Prakarsa Mulia (Pengguna A: Pak Bram Bravo & Pengguna B: Tim Marketing)** saat demo sinkronisasi dan serah terima aplikasi.

### 5.1 Identitas Sesi UAT
- **Penguji (Pengguna A):** Pak Bram Bravo — Marketing PT Teknotama Prakarsa Mulia
- **Penguji (Pengguna B):** `_____________________` — Tim Marketing PT Teknotama Prakarsa Mulia
- **Tanggal Pengujian:** `____ / ____ / 2026`
- **Sistem Operasi Perangkat:** `[   ] Windows    [   ] Linux (Ubuntu)    [   ] macOS`

### 5.2 Lembar Uji Penerimaan Pengguna (UAT)
| No | Kode SRS / URS | Aspek Penerimaan Pengguna | Kriteria Keberhasilan | Status (Centang) | Catatan Pengguna |
| :---: | :--- | :--- | :--- | :---: | :--- |
| 1 | `SRS.TCRM.01-001..004` (`UR-001`) | Login Multi-User & Sync Cloud | Pengguna A dan B login terpisah & perubahan tersinkronisasi via Supabase PostgreSQL | `[  ] Terima`<br>`[  ] Revisi` | |
| 2 | `SRS.TCRM.01-005..012` (`UR-002`, `003`) | Tambah, Ubah, Hapus & Pipeline | Validasi input ketat, konfirmasi hapus + cleanup storage aman, dan 6 status jelas | `[  ] Terima`<br>`[  ] Revisi` | |
| 3 | `SRS.TCRM.01-013..014` (`UR-004`, `005`) | Timeline Log & Kendala Kunjungan | Riwayat bertanggal mencatat nama penulis dan kendala kunjungan/closing mudah dipantau | `[  ] Terima`<br>`[  ] Revisi` | |
| 4 | `SRS.TCRM.01-015..016` (`UR-006`, `BR-07`) | Status Tagihan & Foto Bukti Two-Tier | Status penagihan jelas; foto bukti <= 5 MB terunggah ke Storage & pratinjau Signed URL tampil rapi | `[  ] Terima`<br>`[  ] Revisi` | |
| 5 | `SRS.TCRM.01-017..021` (`UR-007`, `008`) | Cari, KPI, Sorotan & AI #1 Follow-Up | Pencarian cepat, tenggat terlihat, serta ringkasan handover & draf WA/Email siap salin membantu | `[  ] Terima`<br>`[  ] Revisi` | |
| 6 | `SRS.TCRM.01-022..025` (`UR-009`, `010`) | Evaluasi Closing, AI #2 Insight & CSV | Rekap `Closing Rate %`, klaster kendala AI, dan CSV UTF-8 BOM di Excel sesuai kebutuhan | `[  ] Terima`<br>`[  ] Revisi` | |

---

## 6. Instrumen Kuesioner Usability (System Usability Scale / SUS) — Kosong Siap Isi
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

### Lembar Pengesahan UAT (Kosong Siap Tanda Tangan)
| Pihak | Nama | Tanda Tangan | Tanggal |
| :--- | :--- | :---: | :---: |
| Pengembang (Mahasiswa) | Muhammad Farrel Haidar (NIM: 54240178) | `_____________________` | `____ / ____ / 2026` |
| Mitra Pengguna A | Pak Bram Bravo — Marketing PT Teknotama Prakarsa Mulia | `_____________________` | `____ / ____ / 2026` |
| Mitra Pengguna B | Anggota Tim Marketing PT Teknotama Prakarsa Mulia | `_____________________` | `____ / ____ / 2026` |

---

## 7. Checklist Verifikasi Packaging & Lintas Platform (Windows, Linux/Ubuntu & macOS)

| Item Verifikasi | Target | Hasil Pengecekan Lokal (`29 Des 2026`) |
| :--- | :--- | :--- |
| Artefak Fat JAR | `target/teknotama-crm.jar` | Terbentuk (`2.724.646` byte, v2.1.0) via `.\mvnw.cmd -q package` |
| Native Installer Windows (`jpackage`) | `TeknotamaCRM-Setup-2.1.0-Windows-x64.exe` | Terbentuk (`29.095.424` byte / `27,75 MB`, termasuk minimal JRE & shortcut otomatis, lulus uji *zero-env boot*) |
| Pipeline Multi-OS & Portal Unduhan | `.github/workflows/build-installers.yml` & `docs/portal/index.html` | Terkonfigurasi untuk Windows (`.exe`), macOS (`.dmg`), Linux (`.deb`), serta bundel universal (`2.476.864` byte) |
| Hardening Database Installer Mitra | Role PostgreSQL `tcrm_app_client` + RLS 4 Tabel | Terverifikasi aktif di Supabase Pooler `6543` (`23` prospek terbaca, `DROP TABLE` ditolak penuh) |
| Manifest `Main-Class` | `com.teknotama.crm.App` | Terverifikasi di `META-INF/MANIFEST.MF` (`Build-Jdk-Spec: 23`, target release `17`) |
| Layanan JDBC PostgreSQL | `org.postgresql.Driver` di `META-INF/services/java.sql.Driver` | Terverifikasi utuh bersama `ServicesResourceTransformer`, `gson:2.11.0`, dan `flatlaf:3.5.2` |
| Resource Skema Cadangan | `/schema_postgres.sql` di dalam JAR | Tersalin dari `src/main/resources/schema_postgres.sql` (4 tabel 3NF) |
| Keamanan Kredensial Git | `config.properties` dikecualikan `.gitignore` | Terverifikasi `config.properties` & `scripts/` dikecualikan serta `0` secret di staging/repo |
| Layout Manager Swing | Bebas *absolute positioning* di `src/main/java` | Terverifikasi lewat pencarian: jumlah `setLayout(null)` = `0` |
| Uji Visual Linux / macOS | Verifikasi eksekusi GUI pada Ubuntu & macOS (`TBD-01`) | *Menunggu pengujian langsung pada perangkat fisik Linux / macOS* |
