# Laporan Implementasi & Panduan Pengguna — Pertemuan 12 (Versi 2.0)

**Aplikasi:** Aplikasi Pencatatan Prospek B2B dan Jadwal Follow-Up Proyek IT PT Teknotama Prakarsa Mulia (`TCRM`)  
**Mahasiswa:** Muhammad Farrel Haidar (NIM: 54240178) — S1 Teknik Informatika, IBIKKG  
**Dosen Pengampu:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.  
**Kelompok Pengguna (Multi-User):** Tim Marketing PT Teknotama Prakarsa Mulia — Pengguna A (**Pak Bram Bravo**) & Pengguna B (**Anggota Tim Marketing**)  
**Repository Target:** https://github.com/Farrel4411l/Project-Java.git  

---

## 1. Ringkasan Capaian Implementasi Versi 2.0 (Milestone P12)
Pada Versi 2.0 seluruh kebutuhan fungsional monotonik `SRS.TCRM.01-001` s.d. `SRS.TCRM.01-024`, kebutuhan non-fungsional `NFR.TCRM.01-001` s.d. `NFR.TCRM.01-004`, serta aturan bisnis `BR-01` s.d. `BR-06` telah diimplementasikan lengkap dalam arsitektur berlapis 4-tier (*Clean Layered Architecture*) dengan eksekusi jaringan asinkron via `SwingWorker` dan bebas *absolute positioning* (`setLayout(null)` = 0):

### 1.1 Fitur Prioritas Tinggi (Operasional Inti Multi-User & Sync Supabase)
1. **Autentikasi Multi-User & Koneksi Supabase SSL (`SRS.TCRM.01-001..004`):** `ConfigLoader` membaca `config.properties` (dikecualikan `.gitignore`), `DatabaseManager` menginisialisasi skema 3NF 3 tabel (`users`, `leads`, `followup_logs`) via JDBC SSL, `LoginDialog` memverifikasi kata sandi ter-hash (`PBKDF2WithHmacSHA256`), serta `MainFrame` menyinkronkan data lewat tombol **Sinkronkan** dan *auto-polling* 30 detik.
2. **CRUD Prospek B2B & Validasi Ketat (`SRS.TCRM.01-005..010`):** `LeadFormDialog` (`GridBagLayout`) mencatat seluruh atribut termasuk penanggung jawab (`assigned_to`), memperbarui `updated_by` dan `updated_at`, menegakkan `LeadValidator` (`BR-01` s.d. `BR-04`), dan konfirmasi hapus eksplisit (`ON DELETE CASCADE` ke `followup_logs`).
3. **6 Tahapan Pipeline & Timeline Multi-User (`SRS.TCRM.01-011..014`):** Pelacakan `New Lead` s.d. `Won`/`Lost`, tombol `+ Catat Log Follow-Up Hari Ini` yang menyimpan catatan beridentitas pencatat (`author_id`) ke `followup_logs`, panel pratinjau `JSplitPane`, dan field `blocker_reason`.

### 1.2 Fitur Prioritas Sedang & Rendah (Produktivitas, Evaluasi & 2 Fitur Gemini AI)
1. **Status Dokumentasi, Pencarian `ILIKE` & Filter (`SRS.TCRM.01-015..017`):** Pelacakan 4 `DocBillingStatus`, pencarian *case-insensitive* PostgreSQL `ILIKE` (Perusahaan / PIC / Lokasi) ber-*debounce* 250 ms, filter Status Pipeline, dan **Reset**.
2. **4 Kartu KPI, Sorotan Merah & Fitur AI #1 Follow-Up Assistant (`SRS.TCRM.01-018..020`):** Kartu ringkasan atas, badge 6 status & sorotan `(Hari Ini)` / `(Lewat)` khusus status aktif (`BR-03`), serta `AiAssistantDialog` (`Bantu Follow-Up (AI)`) yang merangkum konteks riwayat lintas pengguna dalam 2 kalimat dan menyusun draf WhatsApp/Email siap salin (`BR-06` *human-in-the-loop*, dengan template fallback bila offline/tanpa API key).
3. **Sorting Kolom, Evaluasi Closing & Fitur AI #2 Blocker Insight (`SRS.TCRM.01-021..023`):** `TableRowSorter` (komparator numerik kolom ID), `ClosingEvaluationDialog` deterministik (`BR-05`: `Won`, `Lost`, `Closing Rate %`, proyek `Won` belum siap tagih), serta tombol **Analisis Pola Kendala (AI)** yang mengelompokkan penyebab kendala secara semantik + merumuskan 3 rekomendasi aksi strategis.
4. **Ekspor CSV UTF-8 BOM 17 Kolom (`SRS.TCRM.01-024`):** `CsvExporter.exportToCsv` mengekspor seluruh kolom prospek termasuk `PIC Sales (Pemilik)` & `Diperbarui Oleh` berawalan 3 byte BOM (`0xEF 0xBB 0xBF`) dan *escaping* RFC 4180, dengan pesan ramah bila file dikunci Excel.

---

## 2. Struktur Paket & Kelas Java (v2.0)
| Paket | Kelas / Antarmuka | Tanggung Jawab |
| :--- | :--- | :--- |
| `com.teknotama.crm` | `App` | Entry point, tema `FlatLightLaf` (fallback Nimbus), lokalisasi `JOptionPane`, deteksi `config.properties`, inisialisasi asinkron DB, dan alur `LoginDialog` -> `MainFrame`. |
| `com.teknotama.crm.config` | `ConfigLoader`, `DatabaseManager` | Memuat kredensial eksternal `config.properties` (fallback env var), koneksi JDBC SSL ke Supabase PostgreSQL, dan auto-init `schema_postgres.sql`. |
| `com.teknotama.crm.model` | `User`, `Lead`, `FollowupLog`, `FollowupSuggestion`, `BlockerInsight`, `LeadStatus`, `ServiceCategory`, `DocBillingStatus` | 3 POJO tabel relasional 3NF, 2 DTO hasil AI (`FollowupSuggestion`, `BlockerInsight`), serta 3 enumerasi domain tetap. |
| `com.teknotama.crm.dao` | `UserDao`, `LeadDao`, `FollowupLogDao`, `PostgresUserDao`, `PostgresLeadDao`, `PostgresFollowupLogDao` | Akses basis data 100% `PreparedStatement` + `try-with-resources`, JOIN `users`, pencarian `ILIKE`, dan manajemen log kronologis. |
| `com.teknotama.crm.service` | `PasswordHasher`, `LeadValidator`, `ClosingEvaluator`, `CsvExporter`, `GeminiAiService` | Hashing `PBKDF2WithHmacSHA256`, validasi bisnis `BR-01..04`, evaluasi deterministik `BR-05`, ekspor CSV 17 kolom, dan integrasi Gemini REST API (HTTPS 443 + *graceful fallback*). |
| `com.teknotama.crm.ui` | `LoginDialog`, `MainFrame`, `LeadTableModel`, `LeadFormDialog`, `AiAssistantDialog`, `ClosingEvaluationDialog`, `StatusCellRenderer` | Antarmuka Swing berbasis Layout Manager (`BorderLayout`, `GridBagLayout`, `GridLayout`, `FlowLayout`, `BoxLayout`, `JSplitPane`) dengan eksekusi `SwingWorker`. |

---

## 3. Panduan Konfigurasi, Build & Menjalankan Aplikasi (Windows, Linux/Ubuntu & macOS)

### 3.1 Penyiapan Kredensial (`config.properties`)
1. Salin `config.example.properties` menjadi `config.properties` pada direktori aplikasi.
2. Isi `DB_URL` Supabase (sertakan `?sslmode=require&prepareThreshold=0` bila memakai Pooler port `6543`), `DB_USER`, `DB_PASS`, `GEMINI_API_KEY`, serta `GEMINI_MODEL=gemini-3.5-flash-lite` (opsional; tanpa API key, fitur AI otomatis beralih ke mode template/rekap manual yang aman).
3. Pastikan berkas `config.properties` **tidak** dimasukkan ke repositori Git (sudah terdaftar di `.gitignore`).

### 3.2 Build Executable Fat JAR
- **Windows (PowerShell):** `.\mvnw.cmd clean package`
- **macOS / Linux (Ubuntu):** `chmod +x mvnw && ./mvnw clean package`  
Hasil build menghasilkan berkas tunggal `target/teknotama-crm.jar` yang membungkus `postgresql:42.7.4`, `gson:2.11.0`, dan `flatlaf:3.5.2` (target bytecode Java 17).

### 3.3 Menjalankan Aplikasi & Akun Awal
Jalankan dari folder yang berisi `config.properties`:
```bash
java -jar target/teknotama-crm.jar
```
*(Catatan Windows: jika `java -version` masih mengarah ke Java 8 lama, gunakan `"C:\Program Files\Java\jdk-23\bin\java.exe" -jar target\teknotama-crm.jar`.)*  
Saat koneksi perdana ke tabel `users` yang masih kosong, aplikasi otomatis membuat 2 akun standar: **`bram`** (Pengguna A — Pak Bram Bravo) dan **`marketing_b`** (Pengguna B — Tim Marketing B) dengan kata sandi awal `teknotama123`.

---

## 4. Panduan Singkat Pengguna (Pengguna A & Pengguna B — Tim Marketing)
1. **Masuk & Sinkronisasi Cloud:** Login memakai akun masing-masing (`bram` atau `marketing_b`). Data otomatis disinkronkan tiap 30 detik atau klik **Sinkronkan** kapan saja. Gunakan **Ganti Pengguna / Logout** bila bergantian akun pada satu komputer demo.
2. **Catat & Perbarui Prospek:** Klik **+ Tambah Prospek** (atau klik ganda baris untuk **Ubah**), tentukan **Penanggung Jawab (PIC Sales)**, perbarui tahapan Trello/Redmine, isi **Kendala Kunjungan / Closing** dan **Status Dokumentasi Penagihan**, lalu klik **+ Catat Log Follow-Up Hari Ini** agar riwayat tercatat dengan nama Anda di `followup_logs`.
3. **Bantu Follow-Up (AI #1):** Pilih baris prospek yang ingin dilanjutkan (terutama saat *handover* dari rekan tim), klik **Bantu Follow-Up (AI)**, baca ringkasan 2 kalimat, tinjau draf WA/Email, lalu tekan **Salin Draf** untuk dikirim manual (`BR-06`).
4. **Evaluasi Closing & Analisis Kendala (AI #2):** Klik **Evaluasi Closing**, pilih Tahun/Bulan, tinjau metrik `Closing Rate %` dan proyek `Won` belum siap tagih, lalu klik **Analisis Pola Kendala (AI)** untuk pengelompokan kendala semantik dan 3 rekomendasi aksi.
5. **Ekspor ke Excel:** Klik **Ekspor CSV** untuk menyimpan berkas `.csv` 17 kolom ber-BOM UTF-8 yang siap dibuka di Microsoft Excel / LibreOffice Calc.
