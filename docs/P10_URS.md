# User Requirements Specification (URS) — Versi 2.1

**Aplikasi:** Aplikasi Pencatatan Prospek B2B dan Jadwal Follow-Up Proyek IT PT Teknotama Prakarsa Mulia (`TCRM`)  
**Kode Singkat Proyek:** `TCRM` (*Teknotama CRM*)  
**Mahasiswa:** Muhammad Farrel Haidar (NIM: 54240178) — S1 Teknik Informatika IBIKKG  
**Mata Kuliah / Dosen:** Proyek Besar Pemrograman Java — Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.  
**Mitra / Kelompok Pengguna:** Tim Marketing PT Teknotama Prakarsa Mulia — Pengguna A (**Pak Bram Bravo**) & Pengguna B (**Anggota Tim Marketing**)  
**Arsitektur Target (v2.1):** Java 17+ Desktop Swing (`FlatLaf`) + Two-Tier Supabase (PostgreSQL 4 Tabel Metadata + Supabase Storage Private Bucket) + Gemini API (2 Fitur AI)  
**Repository Target:** https://github.com/Farrel4411l/Project-Java.git  
**Status Dokumen:** Versi 2.1 Terverifikasi (18 Desember 2026 — Penambahan Two-Tier Object Storage Foto Bukti Lapangan & Prioritas Monotonik)

---

## 1. Pendahuluan & Profil Pengguna Nyata (Multi-User Tim Marketing)
Dokumen *User Requirements Specification* (URS) Versi 2.1 ini mendefinisikan kebutuhan bisnis dan operasional pengguna akhir terhadap aplikasi desktop pencatatan prospek B2B PT Teknotama Prakarsa Mulia. Versi 2.1 menyempurnakan Versi 2.0 dengan menerapkan standar industri penyimpanan dua lapis (**Two-Tier Storage**: berkas biner foto bukti instalasi disimpan di *private bucket* **Supabase Object Storage**, sedangkan metadata & pointer `storage_path` disimpan di tabel ke-4 PostgreSQL `lead_attachments`), di samping sinkronisasi multi-user *real-time*, klasifikasi prioritas kebutuhan secara monotonik (`Tinggi`, `Sedang`, `Rendah`), dan dua fitur bantu berbasis kecerdasan buatan (Gemini API).

| Atribut | Rincian |
| :--- | :--- |
| **Kode Aktor** | `01` (Tim Marketing — Multi-User Sinkron: Pengguna A & Pengguna B) |
| **Narasumber Utama (Pengguna A)** | **Pak Bram Bravo** — Marketing PT Teknotama Prakarsa Mulia (sekaligus mentor magang mahasiswa) |
| **Kolaborator (Pengguna B)** | **Anggota Tim Marketing** PT Teknotama Prakarsa Mulia yang berbagi pengelolaan prospek, follow-up, dan verifikasi foto bukti site |
| **Fokus Layanan Perusahaan** | Infrastruktur jaringan internet, instalasi hotspot/Wi-Fi, dan CCTV |
| **Model Operasional** | Perusahaan beroperasi secara **virtual** sehingga sinkronisasi basis data online dan akses foto bukti antarperangkat menjadi krusial |
| **Lokasi & Tanggal Wawancara** | Kampus Institut Bisnis dan Informatika Kwik Kian Gie (IBIKKG) — **Selasa, 1 Desember 2026** (Durasi: 09:50) |

---

## 2. Analisis Masalah & Proses Bisnis (As-Is vs To-Be)

### 2.1 Kondisi Saat Ini (As-Is) & Masalah dalam Angka Terverifikasi
Berdasarkan hasil wawancara langsung dengan Pak Bram Bravo dan observasi proses kerja internal, pengelolaan prospek klien B2B saat ini masih dilakukan secara manual pada **Notes HP** dan percakapan **WhatsApp**:
- **Sumber Prospek & Skala Proyek:** Seluruh prospek masih mengandalkan relasi dan referensi mulut ke mulut (*word-of-mouth*) tanpa kampanye digital terstruktur (seperti proyek jaringan pabrik di Ciawi), dengan skala pengerjaan umumnya 10–20 titik hotspot/Wi-Fi per lokasi hingga kebutuhan 10 kantor cabang sekaligus.
- **Volume Deal vs Loss Aktual:** Rata-rata klien berhasil *deal* hanya **5–6 klien per 2–3 bulan** (~2–3 klien/bulan), sementara prospek potensial gagal *closing* (*loss*) mencapai **20–30 prospek per semester** (~4–5 prospek/bulan).
- **Empat Akar Kendala Utama Proses Manual:**
  1. Riwayat *follow-up* manual di Notes HP membuat tim lupa progres dan mengulang pertanyaan ke klien.
  2. Data terpisah antaranggota tim virtual (Pengguna A & B tidak tersinkronisasi).
  3. Alasan kendala tiap kunjungan/*loss* tidak terdokumentasi untuk evaluasi akhir bulan.
  4. Foto bukti pekerjaan lapangan masih tercecer di chat WhatsApp tanpa sistem terpusat maupun penanda status dokumentasi sehingga memperlambat proses penagihan (*invoicing*).

### 2.2 Proses Usulan (To-Be — Desktop Java Swing + Two-Tier Supabase + 2 Fitur AI)
Aplikasi desktop lintas platform (**Windows**, **Linux/Ubuntu**, dan **macOS**) berbasis Java 17+ Swing (`FlatLaf`) terhubung langsung ke cloud Supabase dan Google Gemini API untuk:
- **Sinkronisasi Cloud Multi-User (Pengguna A <-> B):** Seluruh prospek, penanggung jawab (`assigned_to`), pengubah terakhir (`updated_by`), dan kronologi interaksi (`followup_logs`) tersimpan terpusat di Supabase PostgreSQL.
- **Two-Tier Storage untuk Dokumentasi Foto Bukti (Best Practice Industri):** Foto bukti survey/instalasi (maks. 5 MB) diunggah ke *private bucket* **Supabase Storage**, sedangkan PostgreSQL (tabel `lead_attachments`) hanya menyimpan alamat (`storage_path`) dan metadata agar database tetap ringan dan tim di kantor dapat meninjau bukti foto dari jauh via *Signed URL*.
- **Dua Fitur Bantu Gemini AI (Human-in-the-Loop):**
  1. **AI Follow-Up Assistant** untuk ringkasan handover 2 kalimat lintas pengguna + draf pesan WA/Email siap salin.
  2. **AI Blocker & Closing Insight** untuk klaster semantik kendala + 3 rekomendasi aksi bulanan, sementara metrik angka *closing* tetap dihitung deterministik oleh Java.

---

## 3. Metode Pengumpulan Data & Transkrip Referensi Sumber Data
Pengumpulan kebutuhan pengguna dilakukan melalui dua sumber data untuk menjamin validitas dan keterlacakan (*traceability*): **Data Primer Wawancara Semi-Terstruktur** (`INT.01-001` s.d. `INT.01-010`, Selasa 1 Des 2026) serta **Data Sekunder Observasi** (`OBS.01-001..002`) dan **Telaah Dokumen** (`DOK.01-001..002`).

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
| `OBS.01-002` | Data Sekunder — Observasi Alur Operasional Lapangan | Foto bukti pengerjaan instalasi tersebar di chat WhatsApp tanpa penyimpanan terpusat maupun penanda status kesiapan penagihan proyek. |
| `DOK.01-001` | Data Sekunder — Katalog Layanan & Portal Internal PT Teknotama | Standarisasi enam kategori layanan teknis perusahaan (`Fiber Optic & LAN Cat6/Cat6A`; `Server, Rack & Data Center`; `Firewall Security & VPN`; `IP CCTV & Access Control`; `Enterprise Wi-Fi & Heatmap`; `Managed IT & NOC 24/7`) beserta ringkasan BOQ. |
| `DOK.01-002` | Data Sekunder — Rancangan P9 & Arahan Dosen Pengampu | Penetapan 6 tahapan pipeline, sinkronisasi cloud multi-user, pemisahan Object Storage & Metadata DB (*best practice* industri), prioritas monotonik (`Tinggi -> Sedang -> Rendah`), serta syarat lintas OS Windows, Linux/Ubuntu, dan macOS. |

---

## 4. Spesifikasi Kebutuhan Pengguna (URS) — Prioritas Monotonik
Seluruh kode kebutuhan mengikuti pola `UR.TCRM.01-001` s.d. `UR.TCRM.01-010` dengan aturan prioritas monotonik ketat: semakin kecil nomor urut kode, semakin tinggi prioritas kebutuhannya (`Tinggi`: 001–005 -> `Sedang`: 006–008 -> `Rendah`: 009–010).

### 4.1 Tabel User Requirements Specification (URS — Kebutuhan Fungsional)
| Kode | Prioritas | Deskripsi Kebutuhan Pengguna (Tim Marketing — Pengguna A & B) | Referensi |
| :--- | :---: | :--- | :--- |
| `UR.TCRM.01-001` | **Tinggi** | Tim Marketing (Pengguna A & Pengguna B) dapat masuk ke aplikasi (*login*) dan melihat seluruh daftar prospek B2B yang tersinkronisasi secara online melalui Supabase PostgreSQL dalam satu tabel terpusat terurut otomatis berdasarkan jadwal *follow-up* terdekat di atas. | `INT.01-003`, `INT.01-007`, `INT.01-008`, `INT.01-010`, `OBS.01-001` |
| `UR.TCRM.01-002` | **Tinggi** | Tim Marketing dapat melakukan CRUD (tambah, lihat, ubah, hapus dengan konfirmasi eksplisit) data prospek B2B lengkap dengan penanggung jawab (`assigned_to`) dan audit pengubah terakhir (`updated_by`) serta validasi input ketat. | `INT.01-001`, `INT.01-004`, `INT.01-008`, `DOK.01-001`, `DOK.01-002` |
| `UR.TCRM.01-003` | **Tinggi** | Tim Marketing dapat memperbarui dan memantau status tahapan setiap prospek secara terstruktur ala papan kerja Trello/Redmine (`New Lead`, `Contacted`, `Site Survey`, `Quotation`, `Won`, `Lost`) beserta aturan tanggal *follow-up*. | `INT.01-007`, `INT.01-009`, `DOK.01-002` |
| `UR.TCRM.01-004` | **Tinggi** | Tim Marketing membutuhkan pencatatan riwayat komunikasi/*follow-up* bertanggal terstruktur per pengguna (tabel relasional `followup_logs` dengan pencatat `author_id`) beserta panel pratinjau cepat agar progres pembicaraan lintas Pengguna A dan B tidak terlupa. | `INT.01-002`, `INT.01-007`, `INT.01-010` |
| `UR.TCRM.01-005` | **Tinggi** | Tim Marketing dapat mencatat alasan kendala pada setiap kunjungan atau tahapan (`blocker_reason`) untuk prospek tertunda (*stuck*) maupun gagal *closing* (*loss*). | `INT.01-006`, `INT.01-009`, `INT.01-010` |
| `UR.TCRM.01-006` | **Sedang** | Tim Marketing dapat melacak status administratif dokumentasi penagihan (`doc_status`) sekaligus mengunggah, melihat pratinjau dari jauh, dan menghapus foto bukti pekerjaan lapangan (`.jpg/.png/.webp` maks. 5 MB) menggunakan pemisahan penyimpanan dua lapis (berkas biner di Supabase Object Storage, pointer `storage_path` di PostgreSQL `lead_attachments`). | `INT.01-007`, `INT.01-008`, `OBS.01-002`, `DOK.01-002` |
| `UR.TCRM.01-007` | **Sedang** | Tim Marketing dapat mencari prospek secara *real-time* berdasarkan kata kunci (perusahaan, PIC, lokasi/site) dan menyaring berdasarkan status pipeline. | `INT.01-008`, `INT.01-009`, `DOK.01-002` |
| `UR.TCRM.01-008` | **Sedang** | Tim Marketing membutuhkan 4 kartu KPI cepat (warna status & sorotan merah jatuh tempo) serta **AI Follow-Up Assistant** (Gemini API) yang merangkum konteks riwayat lintas pengguna dalam 2 kalimat dan menyusun draf pesan WA/Email siap salin (*human-in-the-loop*). | `INT.01-002`, `INT.01-005`, `INT.01-006`, `INT.01-007`, `INT.01-010`, `OBS.01-001` |
| `UR.TCRM.01-009` | **Rendah** | Tim Marketing membutuhkan Evaluasi Closing bulanan/tahunan deterministik (`Won`, `Lost`, *closing rate* %, proyek `Won` menunggu dokumentasi), **AI Blocker & Closing Insight** (klaster semantik kendala + 3 rekomendasi aksi), serta pengurutan kolom tabel. | `INT.01-005`, `INT.01-006`, `INT.01-009`, `INT.01-010` |
| `UR.TCRM.01-010` | **Rendah** | Tim Marketing dapat mengekspor daftar prospek ke berkas berformat CSV (UTF-8 BOM) agar langsung rapi dibuka di Microsoft Excel. | `INT.01-009` |

### 4.2 Tabel Kebutuhan Non-Fungsional (NFR — Prioritas Monotonik)
| Kode | Prioritas | Kebutuhan Non-Fungsional | Referensi |
| :--- | :---: | :--- | :--- |
| `NFR.TCRM.01-001` | **Tinggi** | **Keamanan, Privasi & Pemisahan Penyimpanan:** Koneksi PostgreSQL wajib JDBC SSL (`sslmode=require`), 100% `PreparedStatement`, password hashing `PBKDF2`, foto bukti disimpan pada *private bucket* Supabase Storage (diakses via *Signed URL* sementara, 0 kolom `BYTEA` di DB), dan seluruh kredensial (`DB_*`, `GEMINI_API_KEY`, `supabase.url/key`) berada di `config.properties` yang dikecualikan `.gitignore`. | `DOK.01-002` |
| `NFR.TCRM.01-002` | **Tinggi** | **Portabilitas Lintas Platform & Fat JAR:** Berjalan konsisten di Windows 10/11, Linux (Ubuntu), dan macOS menggunakan Java 17+ Swing Layout Manager (`0` `setLayout(null)`) dalam satu *executable* `target/teknotama-crm.jar`. | `DOK.01-002` |
| `NFR.TCRM.01-003` | **Sedang** | **Ketahanan Layanan (Graceful Degradation) & Kinerja:** Sync cloud < 2 detik; unggah/pratinjau foto dan panggilan Gemini API berjalan non-blocking via `SwingWorker` dengan fallback ramah apabila API Gemini atau konfigurasi Storage tidak aktif. | `DOK.01-002` |
| `NFR.TCRM.01-004` | **Rendah** | **Keterujian & Pemeliharaan:** Arsitektur berlapis 4-tier dengan 4 kontrak DAO terpisah sehingga pengujian JUnit 5 berjalan cepat dan independen tanpa jaringan cloud. | `DOK.01-002` |

---

## 5. Batasan Tegas Ruang Lingkup (Di Luar Lingkup)
1. **Modul Digital Marketing, Web Scraping & AI Auto-Prospecting (`INT.01-001`, `INT.01-003`):** Pencarian calon klien baru secara otomatis (*Sales Intelligence*), SEO, dan kampanye iklan berada di luar lingkup desktop CRM dan diposisikan sebagai Fase 2 terpisah dengan kepatuhan UU PDP.
2. **Pengiriman Pesan Otomatis / Auto-Blasting Tanpa Tinjauan Manusia (`INT.01-002`):** Aplikasi tidak mengirim email SMTP/WhatsApp otomatis guna mencegah spam dan pemblokiran nomor; AI #1 bekerja secara *human-in-the-loop* (draf siap salin).
3. **Aplikasi Mobile/Web & Streaming Video Berukuran Besar (`INT.01-008`):** Akses aplikasi mobile/web serta unggah/streaming berkas video berdurasi panjang berada di luar lingkup; **v2.1 memfokuskan penyimpanan media cloud pada foto bukti lapangan (`.jpg`, `.png`, `.webp` maks. 5 MB) melalui arsitektur Two-Tier Storage**.
4. **Generator Presentasi Eksternal PPT/PDF (`INT.01-009`):** Pembuatan slide PowerPoint dan dokumen PDF presentasi rapat manajemen tahunan berada di luar lingkup (fokus ekspor internal pada CSV UTF-8 BOM siap Excel).
