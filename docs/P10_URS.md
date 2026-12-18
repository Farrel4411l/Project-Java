# User Requirements Specification (URS) — Versi 2.0

**Aplikasi:** Aplikasi Pencatatan Prospek B2B dan Jadwal Follow-Up Proyek IT PT Teknotama Prakarsa Mulia (`TCRM`)  
**Kode Singkat Proyek:** `TCRM` (*Teknotama CRM*)  
**Mahasiswa:** Muhammad Farrel Haidar (NIM: 54240178) — S1 Teknik Informatika IBIKKG  
**Mata Kuliah / Dosen:** Proyek Besar Pemrograman Java — Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.  
**Mitra / Kelompok Pengguna:** Tim Marketing PT Teknotama Prakarsa Mulia — Pengguna A (**Pak Bram Bravo**) & Pengguna B (**Anggota Tim Marketing**)  
**Arsitektur Target (v2.0):** Java 17+ Desktop Swing (`FlatLaf`) + Supabase PostgreSQL Cloud (JDBC SSL) + Gemini API (2 Fitur AI)  
**Repository Target:** https://github.com/Farrel4411l/Project-Java.git  
**Status Dokumen:** Versi 2.0 Terverifikasi (18 Desember 2026 — Upgrade Multi-User Cloud, Prioritas Monotonik & 2 Fitur AI)

---

## 1. Pendahuluan & Profil Pengguna Nyata (Multi-User Tim Marketing)
Dokumen *User Requirements Specification* (URS) Versi 2.0 ini mendefinisikan kebutuhan bisnis dan kebutuhan operasional pengguna akhir terhadap aplikasi desktop pencatatan prospek B2B PT Teknotama Prakarsa Mulia. Pada Versi 2.0 ini, arsitektur ditingkatkan menjadi basis data online terpusat (**Supabase PostgreSQL**) agar data prospek tersinkronisasi secara *real-time* antara Pengguna A dan Pengguna B, disertai klasifikasi prioritas kebutuhan secara monotonik (`Tinggi`, `Sedang`, `Rendah`) dan dua fitur bantu berbasis kecerdasan buatan (Gemini API) yang tepat guna.

| Atribut | Rincian |
| :--- | :--- |
| **Kode Aktor** | `01` (Tim Marketing — Multi-User Sinkron: Pengguna A & Pengguna B) |
| **Narasumber Utama (Pengguna A)** | **Pak Bram Bravo** — Marketing PT Teknotama Prakarsa Mulia (sekaligus mentor magang mahasiswa) |
| **Kolaborator (Pengguna B)** | **Anggota Tim Marketing** PT Teknotama Prakarsa Mulia yang berbagi pengelolaan prospek dan follow-up |
| **Fokus Layanan Perusahaan** | Infrastruktur jaringan internet, instalasi hotspot/Wi-Fi, dan CCTV |
| **Model Operasional** | Perusahaan beroperasi secara **virtual** sehingga sinkronisasi basis data online antarperangkat menjadi krusial |
| **Lokasi & Tanggal Wawancara** | Kampus Institut Bisnis dan Informatika Kwik Kian Gie (IBIKKG) — **Selasa, 1 Desember 2026** (Durasi: 09:50) |

---

## 2. Analisis Masalah & Proses Bisnis (As-Is vs To-Be)

### 2.1 Kondisi Saat Ini (As-Is) & Masalah dalam Angka Terverifikasi
Berdasarkan hasil wawancara langsung dengan Pak Bram Bravo dan observasi proses kerja internal, pengelolaan prospek klien B2B saat ini masih dilakukan secara manual pada **Notes HP** dan percakapan **WhatsApp**:
- **Sumber Prospek & Skala Proyek:** Seluruh prospek masih mengandalkan relasi dan referensi mulut ke mulut (*word-of-mouth*) tanpa kampanye digital terstruktur (seperti proyek jaringan pabrik di Ciawi), dengan skala pengerjaan umumnya 10–20 titik hotspot/Wi-Fi per lokasi hingga kebutuhan 10 kantor cabang sekaligus.
- **Volume Deal Aktual:** Rata-rata klien yang berhasil *deal* hanya **5–6 klien per 2–3 bulan** (sekitar **2–3 klien per bulan**).
- **Volume Prospek Gagal Closing (Loss):** Prospek potensial yang lepas atau gagal *closing* mencapai **20–30 prospek per semester** atau sekitar **4–5 prospek per bulan**.
- **Empat Akar Kendala Utama Proses Manual:**
  1. Riwayat *follow-up* manual menyebabkan tim sering lupa progres pembicaraan dan mengulang pertanyaan ke klien.
  2. Data terpisah antaranggota tim yang bekerja secara virtual (Pengguna A dan B tidak melihat pembaruan yang sama).
  3. Alasan kendala tiap kunjungan/tahapan (*stuck*/*loss*) tidak terdokumentasi untuk evaluasi akhir bulan.
  4. Status dokumentasi pekerjaan lapangan masih tercecer di WhatsApp sehingga menghambat penagihan (*invoicing*).

### 2.2 Proses Usulan (To-Be — Desktop Java Swing + Supabase PostgreSQL + 2 Fitur AI)
Aplikasi desktop lintas platform (**Windows**, **Linux/Ubuntu**, dan **macOS**) berbasis Java 17+ Swing (`FlatLaf`) terhubung langsung ke basis data online **Supabase PostgreSQL** (JDBC SSL) dan **Google Gemini API** (HTTPS 443) untuk:
- **Sinkronisasi Real-Time Multi-User (Pengguna A <-> B):** Seluruh prospek, penanggung jawab (`assigned_to`), pengubah terakhir (`updated_by`), serta riwayat log (`followup_logs`) tersimpan terpusat di Supabase PostgreSQL.
- **Pipeline Terstruktur & Validasi Ketat:** Pelacakan 6 tahapan ala Trello/Redmine (`New Lead` s.d. `Won`/`Lost`), validasi bisnis ketat, pencatatan kendala, serta status dokumentasi penagihan.
- **Dua Fitur Bantu Gemini AI (Human-in-the-Loop):**
  1. **AI Follow-Up Assistant** untuk merangkum konteks riwayat lintas pengguna dalam 2 kalimat dan menyusun draf pesan WA/Email siap salin.
  2. **AI Blocker & Closing Insight** untuk mengelompokkan pola kendala secara semantik dan merumuskan 3 rekomendasi aksi bulanan, sementara metrik angka *closing* tetap dihitung deterministik oleh Java.

---

## 3. Metode Pengumpulan Data & Transkrip Referensi Sumber Data
Pengumpulan kebutuhan pengguna dilakukan melalui dua sumber data untuk menjamin validitas dan keterlacakan (*traceability*) setiap butir kebutuhan: **Data Primer Wawancara Semi-Terstruktur** (`INT.01-001` s.d. `INT.01-010`, Selasa 1 Des 2026) serta **Data Sekunder Observasi** (`OBS`) dan **Telaah Dokumen** (`DOK`).

### 3.1 Tabel Transkrip Wawancara Data Primer (1 Pertanyaan = 1 Kode INT)
| Kode | Pertanyaan Wawancara | Transkrip Jawaban Narasumber (Verbatim) |
| :--- | :--- | :--- |
| `INT.01-001` (00:54–02:02) | "Boleh kenalkan dari Bapak dulu, dengan nama siapa dan sebagai apa di Teknotama?" | "Saya Bram, saya merupakan CTO boleh, CEO juga boleh, sekaligus. Jadi kami itu lebih ke infrastruktur—internet, network, juga bisa ke CCTV. Nah, kekurangan kami itu di marketing. Sebenarnya sudah ada tim marketing tapi kurang perform, kenapa? Karena digital marketing-nya belum jalan. Itulah yang pengin kita maksimalin dari sisi SEO dan lain-lain. Bagus lagi dengan rencana Farrel kemarin yang mau buat sistem dengan AI di dalam marketing, jadi kita bisa mendapatkan kandidat klien yang akan kita proses sudah ada di list-nya, nggak asal ketok pintu, sudah ada target company-nya." |
| `INT.01-002` (02:02–02:47) | "Marketing dan CRM itu dua hal yang berbeda: marketing untuk mencari klien baru, sedangkan CRM untuk kontak dan follow-up yang sudah didapat. Dari Bapak sendiri, lebih membutuhkan marketing untuk mencari baru atau CRM untuk follow-up?" | "Lebih ke dua-duanya juga bisa sih, jadi benar-benar cari partner baru sama manage existing partner. Kalaupun nanti kita nggak sempat, mungkin AI-nya bisa otomatis untuk follow-up itu, baik via email ataupun via yang lain-lainnya." |
| `INT.01-003` (02:48–03:32) | "Selama ini kan Bapak dan tim melakukannya manual. Berarti selama ini Bapak mencatatnya atau melakukannya dengan sistem yang bagaimana, Pak?" | "Kita sudah ada dokumentasi sebenarnya tapi belum secanggih sistem yang dibuat dengan Farrel ini. Jadi lebih ke dari mulut ke mulut dapatnya. Misalnya kayak kemarin kita barusan ngerjain networking di pabriknya Adem Sari di Ciawi, nah itu mereka dapat referral-nya dari mulut ke mulut. Belum ada marketing yang benar-benar target new yang belum pernah konek, itu belum." |
| `INT.01-004` (03:33–04:33) | "Karena Bapak dari mulut ke mulut, kurang lebih penawaran ke calon klien potensial per bulan atau per tahun itu kira-kira ke berapa perusahaan, Pak?" | "Tergantung sih, yang kita tawarkan kan jumlah titik hotspot misalnya. Misal satu hotspot itu Rp750.000, biasanya orang mintanya 10 sampai 20 titik. Nah itu nggak cuma di satu cabang, kadang-kadang minta pasang di 10 kantor cabang di tempat A, B, C masing-masing 10 titik. Jadi cukup besarnya di akumulasinya itu, apakah mereka membeli hardware-nya lalu kita yang pasang atau diserahkan 100% A to Z." |
| `INT.01-005` (04:34–04:53) | "Sejauh ini, anggaplah tahun terakhir, klien yang berhasil deal kurang lebih berapa, Pak?" | "Ya per dua sampai tiga bulan kadang 5 atau 6 klien yang sudah deal." |
| `INT.01-006` (04:53–05:13) | "Kalau itu yang deal, yang potensial tapi nggak deal (gagal closing) berapa, Pak?" | "Ya lebih, bisa 2 sampai 4 kali lipat itu. Loss-nya di situ. Kurang lebih di 20 sampai 30-an ya per semester itu." |
| `INT.01-007` (05:15–06:44) | "Dengan saya membuat sistem ini yang mempercepat pencatatan dan merapikan follow-up, apakah menurut Bapak akan meningkatkan prospek yang gagal itu menjadi deal?" | "Bisa sangat. Karena kadang-kadang kita ada proses dokumentasi setelah pasang dan amankan network—kita nggak mungkin langsung minta bayaran tanpa bukti dokumentasi. Kadang proses dokumentasi agak kurang cepat karena belum ada sistem untuk meletakkan hasilnya; masih simpan di handphone kemudian share di WhatsApp dan lain-lain. Harapannya nanti sistem CRM ini mengakomodir kebutuhan kantor dari A to Z: mulai dari kandidat partner sebelum follow-up (new coming), lalu ada status sudah di-follow-up, ajak ketemu meeting, di-checklist lagi—jadi kayak Trello atau Redmine, tapi lebih ke untuk company kita sendiri." |
| `INT.01-008` (06:45–07:56) | "Untuk informasi seperti lokasi/alamat perusahaan di mana dan layanan apa yang diambil, apakah penting dimasukkan ke dalam tabel sistem nanti? Lalu dokumentasi yang dimaksud berupa foto atau video?" | "Penting, penting sekali, karena ke depannya orang tinggal buka sistem—kita mau ke site mana, tinggal klik nanti ada alamatnya, nomor teleponnya, ada PIC-nya dan lain sebagainya lengkap di situ. Termasuk buat upload dokumentasi foto dan video kalau bisa, jadi kayak internal Google Drive supaya saat satu orang di site A, tim di kantor bisa memantau dari jauh bahwa buktinya sudah ada." |
| `INT.01-009` (07:59–08:52) | "Mengenai laporan CRM per bulan atau per tahun, Bapak ingin laporannya dalam bentuk list biasa, atau bentuk laporan ekspor CSV yang rapi, atau bagaimana?" | "Tergantung laporannya buat siapa dulu. Kalau untuk rapat manajemen tahunan biasanya PDF sama PPT. Tapi kalau untuk internal kita sendiri, CSV sama Excel udah oke. Nanti terlihat site A status akhirnya apa di tanggal closing akhir tahun. Kita biasanya cek closing itu di akhir bulan—mana yang kendala dan kendalanya apa, itu nanti ter-track semua." |
| `INT.01-010` (08:52–09:40) | "Berarti tiap kunjungan dan tiap kendala/kegagalan untuk closing itu juga perlu di-track di sistem ya, Pak?" | "Iya perlu di-track, misalnya sudah kita hubungi dan sudah visit ke sana, kemudian setiap kunjungan dan setiap proses ada catatannya. Jadi kalaupun nanti stuck, kita lihat di catatannya itu kenapa, kita coba perbaiki di situ. Kadang-kadang kita kan manual, 'Ini kenapa nih kemarin? Oh nggak tahu ya, kemarin kapan ya?' Itu kendalanya jadi nggak tahu, ulang lagi dari awal kayak gitu. Takutnya kan mereka nggak nyaman, 'Kemarin kan sudah tahu setelah ini kok masih nanya lagi.' Nah itu takutnya kendala itu." |

### 3.2 Tabel Referensi Data Sekunder (Observasi & Dokumen)
| Kode | Jenis & Sumber Data | Ringkasan Temuan / Acuan |
| :--- | :--- | :--- |
| `OBS.01-001` | Data Sekunder — Observasi Magang di PT Teknotama Prakarsa Mulia | Pencatatan prospek harian dilakukan manual di Notes HP tanpa urutan prioritas jadwal tindak lanjut dan tanpa sinkronisasi antaranggota tim virtual. |
| `OBS.01-002` | Data Sekunder — Observasi Alur Operasional Lapangan | Bukti pengerjaan instalasi tersebar pada riwayat obrolan WhatsApp tanpa penanda status apakah dokumen syarat penagihan suatu proyek sudah lengkap atau belum. |
| `DOK.01-001` | Data Sekunder — Katalog Layanan & Portal Internal PT Teknotama | Standarisasi enam kategori layanan teknis perusahaan (`Fiber Optic & LAN Cat6/Cat6A`; `Server, Rack & Data Center`; `Firewall Security & VPN`; `IP CCTV & Access Control`; `Enterprise Wi-Fi & Heatmap`; `Managed IT & NOC 24/7`) beserta ringkasan BOQ. |
| `DOK.01-002` | Data Sekunder — Rancangan Proyek 1 Halaman (P9) & Revisi Dosen | Penetapan 6 tahapan pipeline standar, kebutuhan sinkronisasi basis data online multi-user, pemeringkatan prioritas monotonik (`Tinggi -> Sedang -> Rendah`), serta syarat lintas platform Windows, Linux/Ubuntu, dan macOS. |

---

## 4. Spesifikasi Kebutuhan Pengguna (URS) — Prioritas Monotonik

### 4.1 Konvensi Penamaan & Aturan Pengurutan Prioritas
Setiap butir kebutuhan menggunakan pola standar `UR.TCRM.01-001` s.d. `UR.TCRM.01-010` (`UR` = User Requirement, `NFR` = Non-Functional Requirement, `TCRM` = Teknotama CRM, `01` = Kelompok Pengguna Tim Marketing). Sesuai arahan dosen pengampu, seluruh kode disusun secara **monotonik** berdasarkan tingkat kepentingan: semakin kecil nomor urut kode, semakin tinggi prioritas kebutuhannya (`Tinggi`: 001–005 -> `Sedang`: 006–008 -> `Rendah`: 009–010).

### 4.2 Tabel User Requirements Specification (URS — Kebutuhan Fungsional)
| Kode | Prioritas | Deskripsi Kebutuhan Pengguna (Tim Marketing — Pengguna A & B) | Referensi |
| :--- | :---: | :--- | :--- |
| `UR.TCRM.01-001` | **Tinggi** | Tim Marketing (Pengguna A & Pengguna B) dapat masuk ke aplikasi (*login*) dan melihat seluruh daftar prospek B2B yang tersinkronisasi secara online melalui Supabase PostgreSQL dalam satu tabel terpusat yang terurut otomatis berdasarkan jadwal *follow-up* terdekat di bagian atas. | `INT.01-003`, `INT.01-007`, `INT.01-008`, `INT.01-010`, `OBS.01-001` |
| `UR.TCRM.01-002` | **Tinggi** | Tim Marketing dapat melakukan CRUD (tambah, lihat, ubah, dan hapus dengan dialog konfirmasi eksplisit) data prospek B2B (perusahaan, PIC, email, WhatsApp, lokasi/site, kategori layanan, tanggal *follow-up*, BOQ, serta pencatatan penanggung jawab `assigned_to` & pengubah terakhir `updated_by`) dengan validasi input ketat. | `INT.01-001`, `INT.01-004`, `INT.01-008`, `DOK.01-001`, `DOK.01-002` |
| `UR.TCRM.01-003` | **Tinggi** | Tim Marketing dapat memperbarui dan memantau status tahapan setiap prospek secara terstruktur ala papan kerja Trello/Redmine (`New Lead`, `Contacted`, `Site Survey`, `Quotation`, `Won`, `Lost`) beserta penegakan aturan tanggal *follow-up*. | `INT.01-007`, `INT.01-009`, `DOK.01-002` |
| `UR.TCRM.01-004` | **Tinggi** | Tim Marketing membutuhkan pencatatan riwayat komunikasi/*follow-up* bertanggal terstruktur per pengguna (tabel relasional `followup_logs` dengan pencatat `author_id`) beserta panel pratinjau cepat agar progres pembicaraan lintas Pengguna A dan B tidak terlupa dan tidak mengulang pertanyaan ke klien. | `INT.01-002`, `INT.01-007`, `INT.01-010` |
| `UR.TCRM.01-005` | **Tinggi** | Tim Marketing dapat mencatat alasan kendala pada setiap kunjungan atau tahapan (`blocker_reason`) untuk prospek yang tertunda (*stuck*) maupun gagal *closing* (*loss*) sebagai bahan evaluasi. | `INT.01-006`, `INT.01-009`, `INT.01-010` |
| `UR.TCRM.01-006` | **Sedang** | Tim Marketing membutuhkan informasi dan pencatatan status administratif kelengkapan dokumentasi pekerjaan lapangan (`doc_status`) untuk memantau kesiapan penagihan (*invoicing*) antaranggota tim. | `INT.01-007`, `INT.01-008`, `OBS.01-002` |
| `UR.TCRM.01-007` | **Sedang** | Tim Marketing dapat mencari prospek secara *real-time* berdasarkan kata kunci (nama perusahaan, nama PIC, atau lokasi/site proyek) serta menyaring daftar prospek berdasarkan status tahapan pipeline. | `INT.01-008`, `INT.01-009`, `DOK.01-002` |
| `UR.TCRM.01-008` | **Sedang** | Tim Marketing membutuhkan ringkasan 4 kartu KPI cepat (dilengkapi warna badge status & sorotan merah jadwal jatuh tempo) serta **AI Follow-Up Assistant** (berbasis Gemini API) yang merangkum konteks riwayat lintas pengguna dalam 2 kalimat dan menyusun draf pesan *follow-up* WA/Email siap salin (*human-in-the-loop*). | `INT.01-002`, `INT.01-005`, `INT.01-006`, `INT.01-007`, `INT.01-010`, `OBS.01-001` |
| `UR.TCRM.01-009` | **Rendah** | Tim Marketing membutuhkan ringkasan evaluasi *closing* bulanan/tahunan (`Won`, `Lost`, *closing rate* %, proyek `Won` menunggu dokumentasi), **AI Blocker & Closing Insight Analytics** (pengelompokan pola kendala secara semantik + 3 rekomendasi aksi), serta pengurutan kolom tabel. | `INT.01-005`, `INT.01-006`, `INT.01-009`, `INT.01-010` |
| `UR.TCRM.01-010` | **Rendah** | Tim Marketing dapat mengekspor daftar prospek ke berkas berformat CSV (UTF-8 BOM) agar dapat langsung dibuka rapi di Microsoft Excel untuk kebutuhan laporan internal perusahaan. | `INT.01-009` |

### 4.3 Tabel Kebutuhan Non-Fungsional (NFR — Prioritas Monotonik)
| Kode | Prioritas | Kebutuhan Non-Fungsional | Referensi |
| :--- | :---: | :--- | :--- |
| `NFR.TCRM.01-001` | **Tinggi** | **Keamanan & Integritas Basis Data Online:** Seluruh koneksi ke Supabase PostgreSQL wajib menggunakan JDBC SSL (`sslmode=require`), 100% `PreparedStatement` (anti SQL injection), *password hashing* pengguna, serta penyimpanan kredensial DB & API key pada berkas eksternal `config.properties` (dikecualikan `.gitignore`). | `DOK.01-002` |
| `NFR.TCRM.01-002` | **Tinggi** | **Portabilitas Lintas Platform & Fat JAR:** Aplikasi harus berjalan konsisten di Windows 10/11, Linux (Ubuntu), dan macOS menggunakan Java 17+ Swing Layout Manager (0 `setLayout(null)`) dalam satu berkas executable `target/teknotama-crm.jar`. | `DOK.01-002` |
| `NFR.TCRM.01-003` | **Sedang** | **Ketahanan Layanan (Graceful Degradation) & Kinerja Sync:** Kueri sinkronisasi cloud selesai di bawah 2 detik pada koneksi normal; apabila Gemini API mengalami *timeout* atau batas kuota, seluruh fitur inti CRM (CRUD, sync, KPI, CSV) harus tetap beroperasi penuh tanpa *crash*. | `DOK.01-002` |
| `NFR.TCRM.01-004` | **Rendah** | **Keterujian & Pemeliharaan:** Arsitektur berlapis 4-tier dengan antarmuka DAO terpisah agar pengujian otomatis JUnit 5 berjalan cepat dan independen tanpa bergantung pada jaringan cloud. | `DOK.01-002` |

---

## 5. Batasan Tegas Ruang Lingkup (Di Luar Lingkup)
Meskipun Versi 2.0 telah mendukung basis data online Supabase PostgreSQL dan dua fitur bantu Gemini AI, fitur-fitur berikut tetap secara tegas berada **di luar lingkup** aplikasi desktop Java `TCRM` (dan diposisikan sebagai Fase 2 / modul web terpisah):
1. **Modul Digital Marketing, Web Scraping & AI Auto-Prospecting** (`INT.01-001`, `INT.01-003`): Pencarian calon klien baru secara otomatis (*Sales Intelligence* / *Google Maps scraping*), optimasi SEO, dan kampanye iklan berada di luar lingkup karena termasuk ranah pemasaran *top-of-funnel* dan tunduk pada kepatuhan UU No. 27 Tahun 2022 (UU PDP).
2. **Pengiriman Pesan Otomatis / Auto-Blasting Tanpa Tinjauan Manusia** (`INT.01-002`): Aplikasi tidak mengirim email SMTP atau pesan WhatsApp API secara otomatis tanpa kendali pengguna guna mencegah pemblokiran akun dan spam. Fitur AI #1 bersifat *human-in-the-loop* (menghasilkan draf siap salin untuk ditinjau dan dikirim manual oleh Marketing).
3. **Aplikasi Mobile/Web & Unggah File Foto/Video Biner ke Cloud Storage** (`INT.01-008`): Akses berbasis aplikasi mobile/web serta unggah media foto/video menyerupai Google Drive berada di luar lingkup; aplikasi mengelola pelacakan status administratif dokumentasi penagihan (`doc_status`).
4. **Generator Presentasi Eksternal PPT/PDF** (`INT.01-009`): Pembuatan slide PowerPoint dan dokumen PDF presentasi rapat manajemen tahunan berada di luar lingkup (fokus ekspor internal pada CSV UTF-8 BOM siap buka di Microsoft Excel).
