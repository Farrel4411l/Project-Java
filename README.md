# Teknotama B2B CRM (`TCRM`) — Versi 2.0 (Supabase PostgreSQL 3NF + 2 Fitur Gemini AI)

**Proyek Besar Pemrograman Java (Pertemuan 9 – 13)**  
- **Mahasiswa:** Muhammad Farrel Haidar (NIM: 54240178) — S1 Teknik Informatika, IBIKKG  
- **Dosen Pengampu:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.  
- **Pengguna (Multi-User Tim Marketing):** Pengguna A (**Pak Bram Bravo**) & Pengguna B (**Anggota Tim Marketing**) PT Teknotama Prakarsa Mulia (layanan infrastruktur jaringan internet, hotspot/Wi-Fi, dan CCTV)  

---

## Ringkasan Arsitektur v2.0
Aplikasi desktop lintas platform (**Windows**, **Linux/Ubuntu**, dan **macOS**) berbasis **Java 17+ Swing** (*FlatLightLaf*, 0 `setLayout(null)`, non-blocking `SwingWorker`) yang menghubungkan laptop Tim Marketing secara sinkron ke **Supabase PostgreSQL Cloud** (3 tabel 3NF via JDBC SSL) serta mengintegrasikan **Google Gemini API** untuk dua fitur kecerdasan buatan yang *human-in-the-loop* (`BR-06`) dan *graceful degradation* (`NFR.TCRM.01-003`).

## Fitur Utama (Prioritas Monotonik `SRS.TCRM.01-001` s.d. `024`)
1. **Prioritas Tinggi — Multi-User Sync & Operasional Inti (`UC-01` s.d. `UC-04`):**
   - `LoginDialog` terenkripsi `PBKDF2WithHmacSHA256`, auto-sync Supabase tiap 30 detik + tombol **Sinkronkan**, urutan prioritas *follow-up* terdekat di atas.
   - CRUD tervalidasi ketat (`BR-01` s.d. `BR-04`) dengan audit `assigned_to`, `updated_by`, 6 status pipeline ala Trello/Redmine, pencatatan `blocker_reason`, dan riwayat kronologis multi-user pada tabel `followup_logs`.
2. **Prioritas Sedang — Produktivitas & AI #1 (`UC-05`, `UC-06`):**
   - Status administratif dokumentasi penagihan (`DocBillingStatus`), pencarian *real-time* `ILIKE` + filter status + `Reset`.
   - 4 Kartu KPI, badge warna 6 status, sorotan merah jatuh tempo (`BR-03`), serta **AI #1 Follow-Up Assistant (`Bantu Follow-Up (AI)`)** untuk ringkasan handover 2 kalimat & draf pesan WhatsApp/Email siap salin.
3. **Prioritas Rendah — Analitik Periodik & Ekspor (`UC-07`, `UC-08`):**
   - Sorting kolom (`TableRowSorter`), **Evaluasi Closing** deterministik (`BR-05`: `Won`, `Lost`, `Closing Rate %`, proyek `Won` belum siap tagih), **AI #2 Blocker & Closing Insight** (klaster semantik kendala + 3 rekomendasi aksi), serta ekspor CSV UTF-8 BOM 17 kolom siap buka di Microsoft Excel.

---

## Penyiapan Kredensial (`config.properties`) — Wajib Sebelum Menjalankan Aplikasi
Berkas `config.properties` **dikecualikan di `.gitignore`** agar kredensial Supabase & Gemini API Anda tidak pernah ikut ter-commit ke repositori publik.

1. Salin `config.example.properties` menjadi `config.properties` di direktori proyek (atau di folder yang sama dengan `teknotama-crm.jar`):
   ```properties
   DB_URL=jdbc:postgresql://aws-0-ap-southeast-1.pooler.supabase.com:6543/postgres?sslmode=require&prepareThreshold=0
   DB_USER=postgres.YOUR_PROJECT_REF
   DB_PASS=YOUR_SUPABASE_DB_PASSWORD
   GEMINI_API_KEY=YOUR_GEMINI_API_KEY
   GEMINI_MODEL=gemini-3.5-flash-lite
   ```
   *(Catatan: parameter `prepareThreshold=0` memastikan kompatibilitas penuh dengan Supabase Transaction/Session Pooler PgBouncer; `GEMINI_API_KEY` bersifat opsional—jika dikosongkan, CRM tetap berjalan normal dalam mode template cadangan).*
2. Saat pertama kali dijalankan terhadap basis data Supabase kosong, `DatabaseManager` otomatis mengeksekusi DDL `schema_postgres.sql` dan `PostgresUserDao` membuat 2 akun awal untuk demo multi-user:
   - **Pengguna A:** username `bram` | sandi awal `teknotama123` (`Pak Bram Bravo`)
   - **Pengguna B:** username `marketing_b` | sandi awal `teknotama123` (`Tim Marketing B`)

---

## Menjalankan Uji Otomatis (Offline), Build Fat JAR & Aplikasi
Unit test dan Greybox test berjalan **100% offline** menggunakan H2 `MODE=PostgreSQL` dan mock HTTP server (`com.sun.net.httpserver.HttpServer`) tanpa memerlukan `config.properties`:

```powershell
# Windows PowerShell (pastikan JAVA_HOME mengarah ke JDK 17+)
.\mvnw.cmd clean test
.\mvnw.cmd clean package
java -jar target\teknotama-crm.jar
```

```bash
# macOS / Linux (Ubuntu)
chmod +x mvnw
./mvnw clean test
./mvnw clean package
java -jar target/teknotama-crm.jar
```

---

## Dokumentasi Akademik (`.md` & `.docx`)
- `RANCANGAN.md` & `docs/docx/P09_Rancangan_1_Halaman.docx` (serta `sketsa.jpg` dan `data/schema_postgres.sql`)
- `docs/P10_URS.md` & `docs/docx/P10_URS_v2.0_Supabase_AI.docx`
- `docs/P11_SRS.md` & `docs/docx/P11_SRS_v2.0_Supabase_AI.docx`
- `docs/P11_SDD.md` & `docs/docx/P11_SDD_v2.0_Supabase_AI.docx`
- `docs/P12_Implementation.md` & `docs/docx/P12_Implementation.docx`
- `docs/P13_Testing_Report.md` & `docs/docx/P13_Testing_Report.docx`
