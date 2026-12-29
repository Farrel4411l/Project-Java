# Teknotama B2B CRM (`TCRM`) — Versi 2.1 (Two-Tier Supabase Storage + PostgreSQL 4 Tabel + 2 Fitur Gemini AI)

**Proyek Besar Pemrograman Java (Pertemuan 9 – 13)**  
- **Mahasiswa:** Muhammad Farrel Haidar (NIM: 54240178) — S1 Teknik Informatika, IBIKKG  
- **Dosen Pengampu:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.  
- **Pengguna (Multi-User Tim Marketing):** Pengguna A (**Pak Bram Bravo**) & Pengguna B (**Anggota Tim Marketing**) PT Teknotama Prakarsa Mulia (layanan infrastruktur jaringan internet, hotspot/Wi-Fi, dan CCTV)  

---

## Ringkasan Arsitektur v2.1 (Two-Tier Storage & 4-Tier Clean Layered)
Aplikasi desktop lintas platform (**Windows**, **Linux/Ubuntu**, dan **macOS**) berbasis **Java 17+ Swing** (*FlatLightLaf*, `0` pemakaian `setLayout(null)`, non-blocking `SwingWorker`) yang menghubungkan laptop Tim Marketing secara sinkron ke:
1. **Supabase PostgreSQL Cloud (Storage #2):** 4 tabel relasional 3NF (`users`, `leads`, `followup_logs`, `lead_attachments`) melalui JDBC SSL.
2. **Supabase Object Storage (Storage #1):** *Private bucket* (`lead-docs`) untuk berkas biner foto bukti instalasi (`.jpg/.jpeg/.png/.webp` maks. 5 MB — `BR-07`, `0` kolom `BYTEA`) dengan pratinjau *Signed URL* (300 detik) dan penghapusan anti-*orphan*.
3. **Google Gemini REST API:** 2 fitur kecerdasan buatan yang *human-in-the-loop* (`BR-06`) dan *graceful degradation* (`NFR.TCRM.01-003`).

## Fitur Utama (Prioritas Monotonik `SRS.TCRM.01-001` s.d. `025`)
1. **Prioritas Tinggi — Multi-User Sync & Operasional Inti (`UC-01` s.d. `UC-04`):**
   - `LoginDialog` terenkripsi `PBKDF2WithHmacSHA256`, auto-sync Supabase tiap 30 detik + tombol **Sinkronkan**, urutan prioritas *follow-up* terdekat di atas.
   - CRUD tervalidasi ketat (`BR-01` s.d. `BR-04`) dengan audit `assigned_to`, `updated_by`, 6 status pipeline ala Trello/Redmine, pencatatan `blocker_reason`, timeline multi-user `followup_logs`, serta konfirmasi hapus yang ikut membersihkan objek foto di bucket Storage (`SRS.TCRM.01-010`).
2. **Prioritas Sedang — Two-Tier Foto Bukti, Produktivitas & AI #1 (`UC-05` s.d. `UC-07`):**
   - Status administratif dokumentasi penagihan (`DocBillingStatus`) dan dialog **Foto Bukti** (`AttachmentDialog`: unggah foto ≤ 5 MB ke Supabase Storage, catat metadata ke `lead_attachments`, pratinjau *Signed URL*, serta hapus anti-*orphan*).
   - Pencarian *real-time* `ILIKE` + filter status + `Reset`.
   - 4 Kartu KPI, badge warna 6 status, sorotan merah jatuh tempo (`BR-03`), serta **AI #1 Follow-Up Assistant (`Bantu Follow-Up (AI)`)** untuk ringkasan handover 2 kalimat & draf pesan WhatsApp/Email siap salin.
3. **Prioritas Rendah — Analitik Periodik & Ekspor (`UC-08`, `UC-09`):**
   - Sorting kolom (`TableRowSorter`), **Evaluasi Closing** deterministik (`BR-05`: `Won`, `Lost`, `Closing Rate %`, proyek `Won` belum siap tagih), **AI #2 Blocker & Closing Insight** (klaster semantik kendala + 3 rekomendasi aksi), serta ekspor CSV UTF-8 BOM 17 kolom siap buka di Microsoft Excel.

---

## Dua Jalur Pemakaian: Installer Siap Pakai (End-User Mitra) vs. Kode Sumber (Developer)

### A. Jalur Pengguna Akhir / Mitra PT Teknotama (Zero-Setup Native Installer Lintas OS)
Pengguna akhir (**Pak Bram Bravo & Tim Marketing**) **tidak perlu** menginstal JDK manual, tidak perlu menjalankan terminal, dan **tidak perlu menyunting `.env` / `config.properties`**:
1. Buka **Portal Terpadu Dokumen, Pitch Deck & Rilis Mitra** di **[https://farrel4411l.github.io/Project-Java/](https://farrel4411l.github.io/Project-Java/)** (atau `docs/index.html` / `Demo-TCRM/portal/index.html`) untuk membaca langsung (*web preview*) seluruh dokumen `P09–P13` + Pitch Deck maupun mengunduh paket aplikasi sesuai sistem operasi:
   - **Windows 10/11 (x64):** `TeknotamaCRM-Setup-2.1.0-Windows-x64.exe` (27,75 MB — hasil bundel `jpackage` sudah termasuk *custom Java Runtime*, otomatis membuat pintasan Desktop & Start Menu).
   - **macOS & Linux (Ubuntu/Debian):** Paket native `.dmg` / `.deb` (dibangun otomatis lewat workflow `.github/workflows/build-installers.yml`) atau bundel siap klik `TeknotamaCRM-2.1.0-Universal-macOS-Linux-Win.zip` (`Jalankan-macOS.command` / `Jalankan-Linux.sh`).
2. `ConfigLoader` otomatis menemukan konfigurasi terbundel di direktori instalasi aplikasi (`app/`) yang menggunakan **Least-Privilege PostgreSQL Role (`tcrm_app_client`)** ber-RLS 4 tabel (hanya izin baca/tulis data operasional, **0** hak `DROP`/`ALTER`/superuser), sehingga repositori Git publik tetap 100% bebas *secret*.
3. Klik ikon **Teknotama B2B CRM** di Desktop lalu langsung login (`bram` atau `marketing_b`).

### B. Jalur Pengembang / Audit Kode Sumber (`git clone` — Wajib Bebas Secret)
Berkas `config.properties` **dikecualikan di `.gitignore`** agar kredensial Supabase & Gemini API Anda tidak pernah ikut ter-commit ke repositori publik.

1. Salin `config.example.properties` menjadi `config.properties` di direktori proyek (atau di folder yang sama dengan `teknotama-crm.jar`):
   ```properties
   DB_URL=jdbc:postgresql://aws-0-ap-southeast-1.pooler.supabase.com:6543/postgres?sslmode=require&prepareThreshold=0
   DB_USER=postgres.YOUR_PROJECT_REF
   DB_PASS=YOUR_SUPABASE_DB_PASSWORD
   GEMINI_API_KEY=YOUR_GEMINI_API_KEY
   GEMINI_MODEL=gemini-3.5-flash-lite
   supabase.url=https://YOUR_PROJECT_REF.supabase.co
   supabase.key=YOUR_SUPABASE_SERVICE_OR_ANON_KEY
   supabase.storage.bucket=lead-docs
   ```
   *(Catatan: `DatabaseManager` secara otomatis menyuntikkan `prepareThreshold=0` untuk koneksi PostgreSQL agar kompatibel penuh dengan Supabase Transaction/Session Pooler PgBouncer port `6543` meski lupa ditulis di URL. `GEMINI_API_KEY` bersifat opsional—jika dikosongkan, CRM tetap berjalan normal dalam mode template cadangan. Untuk `supabase.key` pada private bucket `lead-docs`, gunakan Supabase Secret / Service Key agar aplikasi desktop tidak terkena **HTTP 403 RLS violation**—atau tambahkan policy `storage.objects` pada contoh di akhir `data/schema_postgres.sql` bila memakai `anon` / publishable key).*
2. Saat pertama kali dijalankan terhadap basis data Supabase kosong, `DatabaseManager` otomatis mengeksekusi DDL `schema_postgres.sql` (4 tabel 3NF) dan `PostgresUserDao` membuat 2 akun awal untuk demo multi-user:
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
- `docs/P10_URS.md` & `docs/docx/P10_URS_v2.1_Supabase_Storage_AI.docx`
- `docs/P11_SRS.md` & `docs/docx/P11_SRS_v2.1_Supabase_Storage_AI.docx`
- `docs/P11_SDD.md` & `docs/docx/P11_SDD_v2.1_Supabase_Storage_AI.docx`
- `docs/P12_Implementation.md` & `docs/docx/P12_Implementation.docx`
- `docs/P13_Testing_Report.md` & `docs/docx/P13_Testing_Report.docx`
