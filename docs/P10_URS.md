# User Requirements Specification (URS) — Milestone P10

**Aplikasi:** Aplikasi Pencatatan Prospek B2B dan Jadwal Follow-Up Proyek IT PT Teknotama Prakarsa Mulia (`TCRM`)  
**Mahasiswa:** Muhammad Farrel Haidar (NIM: 54240178) — S1 Teknik Informatika, Fakultas Komunikasi dan Komputer, IBIKKG  
**Mata Kuliah:** Proyek Besar Pemrograman Java  
**Dosen Pengampu:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.  
**Mitra / Pengguna Tunggal:** Pak Bram Bravo — Marketing PT Teknotama Prakarsa Mulia (fokus layanan infrastruktur jaringan internet, instalasi hotspot/Wi-Fi, dan CCTV)  
**Repository Target:** https://github.com/Farrel4411l/Project-Java.git  
**Status Dokumen:** Final Terverifikasi (Hasil Wawancara Tatap Muka, 1 Desember 2026)  

---

## 1. Pendahuluan & Profil Pengguna Nyata (Single User)
Dokumen *User Requirements Specification* (URS) ini mendefinisikan kebutuhan bisnis dan kebutuhan operasional pengguna akhir terhadap aplikasi desktop pencatatan prospek B2B PT Teknotama Prakarsa Mulia. Seluruh butir kebutuhan pada dokumen ini disusun berdasarkan pengumpulan data primer (wawancara semi-terstruktur) serta data sekunder (observasi lapangan dan telaah dokumen internal) dan menjadi acuan resmi untuk tahap perancangan sistem (SRS & SDD) serta implementasi aplikasi.

| Atribut | Rincian |
| :--- | :--- |
| **Kode Aktor** | `01` (Single User / Pengguna Tunggal) |
| **Nama Pengguna** | **Pak Bram Bravo** |
| **Peran / Jabatan** | **Marketing PT Teknotama Prakarsa Mulia** (sekaligus mentor magang mahasiswa) |
| **Fokus Layanan Perusahaan** | Infrastruktur jaringan internet, instalasi hotspot/Wi-Fi, dan CCTV |
| **Model Operasional** | Perusahaan beroperasi secara **virtual** (tidak memiliki kantor fisik tetap) |
| **Lokasi & Tanggal Wawancara** | Kampus Institut Bisnis dan Informatika Kwik Kian Gie (IBIKKG) — **Selasa, 1 Desember 2026** |

---

## 2. Analisis Masalah & Proses Bisnis (As-Is vs To-Be)

### 2.1 Kondisi Saat Ini (As-Is) & Masalah dalam Angka Terverifikasi
Berdasarkan hasil wawancara langsung dengan Pak Bram Bravo dan observasi proses kerja internal, pengelolaan prospek klien B2B saat ini masih dilakukan secara manual pada **Notes HP** dan percakapan **WhatsApp**:
- **Sumber Prospek & Skala Proyek:** Seluruh prospek saat ini masih mengandalkan relasi dan referensi mulut ke mulut (*word-of-mouth*) tanpa kampanye digital terstruktur (seperti proyek jaringan pabrik di Ciawi), dengan skala pengerjaan umumnya 10–20 titik hotspot/Wi-Fi per lokasi hingga kebutuhan 10 kantor cabang sekaligus.
- **Volume Deal Aktual:** Rata-rata klien yang berhasil *deal* hanya **5–6 klien per 2–3 bulan** (sekitar **2–3 klien per bulan**).
- **Volume Prospek Gagal Closing (Loss):** Prospek potensial yang lepas atau gagal *closing* mencapai **20–30 prospek per semester** atau sekitar **4–5 prospek per bulan**.
- **Tiga Akar Kendala Utama Proses Manual:**
  1. **Riwayat *follow-up* dan status komunikasi manual:** Karena tidak tercatat terstruktur, tim sering lupa sejauh mana progres pembicaraan terakhir dan mengulang pertanyaan yang sama kepada calon klien sehingga menimbulkan ketidaknyamanan.
  2. **Tidak ada catatan alasan kendala tiap kunjungan/tahapan:** Sulit melakukan evaluasi *closing* bulanan maupun tahunan karena alasan proyek tertunda (*stuck*) atau gagal (*loss*) pada setiap kunjungan tidak terdokumentasi.
  3. **Dokumentasi pekerjaan lapangan masih lewat WhatsApp:** Pengiriman bukti pekerjaan (foto/video) secara manual via chat WhatsApp memperlambat proses verifikasi dan penagihan pembayaran (*invoicing*).

### 2.2 Proses Usulan (To-Be — Aplikasi Desktop Java Swing + SQLite)
Aplikasi desktop *offline-first* berbasis Java Swing dan basis data lokal SQLite (jalur relatif `data/teknotama_crm.db`) dipasang pada laptop Pak Bram Bravo (lintas platform Windows dan macOS) untuk:
1. Menyimpan seluruh data prospek B2B secara terpusat dan tervalidasi.
2. Melacak tahapan status prospek ala papan kerja Trello/Redmine (`New Lead`, `Contacted`, `Site Survey`, `Quotation`, `Won`, `Lost`) beserta jadwal *follow-up* terdekat.
3. Mencatat riwayat komunikasi/*follow-up* bertanggal, alasan kendala tiap kunjungan/tahapan, serta status administratif kelengkapan dokumentasi penagihan.
4. Menyediakan pencarian cepat, penyaringan status, ringkasan KPI harian, evaluasi *closing* bulanan/tahunan, serta ekspor ke berkas CSV (UTF-8 BOM) yang langsung rapi dibuka di Microsoft Excel.

---

## 3. Metode Pengumpulan Data & Transkrip Referensi Sumber Data
Pengumpulan kebutuhan pengguna dilakukan melalui dua sumber data untuk menjamin validitas dan keterlacakan (*traceability*) setiap butir kebutuhan pada tabel URS:
- **Data Primer — Wawancara Semi-Terstruktur (Kode: `INT`):** Wawancara tatap muka dengan narasumber tunggal Pak Bram Bravo (Kode Narasumber: `01`, Marketing PT Teknotama Prakarsa Mulia) pada Selasa, 1 Desember 2026 di Kampus IBIKKG (rekaman audio berdurasi 09:50). Setiap satu pertanyaan wawancara beserta jawabannya diberi satu kode unik `INT.01-001` hingga `INT.01-010`.
- **Data Sekunder — Observasi (Kode: `OBS`) dan Telaah Dokumen (Kode: `DOK`):** Pengamatan langsung proses pencatatan manual selama magang serta telaah dokumen katalog layanan PT Teknotama Prakarsa Mulia dan Rancangan Proyek Pertemuan 9.

### 3.1 Tabel Transkrip Wawancara Data Primer (1 Pertanyaan = 1 Kode INT)
| Kode | Pertanyaan Wawancara | Transkrip Jawaban Narasumber |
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
| `OBS.01-001` | Data Sekunder — Observasi Magang di PT Teknotama Prakarsa Mulia | Pencatatan prospek harian dilakukan manual di Notes HP tanpa urutan prioritas jadwal tindak lanjut, sehingga prospek yang mendekati tenggat mudah terlewat. |
| `OBS.01-002` | Data Sekunder — Observasi Alur Operasional Lapangan | Bukti pengerjaan instalasi tersebar pada riwayat obrolan WhatsApp tanpa penanda status apakah dokumen syarat penagihan suatu proyek sudah lengkap atau belum. |
| `DOK.01-001` | Data Sekunder — Katalog Layanan & Portal Internal PT Teknotama | Standarisasi enam kategori layanan teknis perusahaan (`Fiber Optic & LAN Cat6/Cat6A`; `Server, Rack & Data Center`; `Firewall Security & VPN`; `IP CCTV & Access Control`; `Enterprise Wi-Fi & Heatmap`; `Managed IT & NOC 24/7`) beserta ringkasan BOQ. |
| `DOK.01-002` | Data Sekunder — Rancangan Proyek 1 Halaman (P9) & Sketsa UI | Penetapan enam tahapan pipeline standar (`New Lead`, `Contacted`, `Site Survey`, `Quotation`, `Won`, `Lost`), lima fitur inti wajib, empat pemanis, serta syarat lintas platform Windows & macOS. |

---

## 4. Spesifikasi Kebutuhan Pengguna (User Requirements Specification — URS)

### 4.1 Konvensi Penamaan Kode Kebutuhan
Setiap butir kebutuhan menggunakan format penamaan standar `UR.<KODE_PROYEK>.<KODE_USER>-<NOMOR_MODUL>` agar mudah ditelusuri hingga tahap SRS, SDD, implementasi, dan pengujian:
- `UR`: User Requirement (Kebutuhan Fungsional Pengguna), sedangkan `NFR` menandai Non-Functional Requirement.
- `TCRM`: Kode singkat proyek (*Teknotama CRM* — Aplikasi Pencatatan Prospek B2B & Jadwal Follow-Up).
- `01`: Kode aktor/pengguna yang dibantu (`01` = Marketing PT Teknotama Prakarsa Mulia, Pak Bram Bravo, selaku pengguna tunggal).
- `001` s.d. `010`: Nomor urut modul/butir kebutuhan.
- **Referensi:** Kode keterlacakan langsung ke Tabel 3.1 (`INT.01-001` s.d. `INT.01-010`, di mana 1 pertanyaan wawancara = 1 kode `INT`) dan Tabel 3.2 (`OBS` untuk Observasi, `DOK` untuk Dokumen).

### 4.2 Tabel User Requirements Specification (URS — Kebutuhan Fungsional)
| Kode | Kebutuhan | Referensi |
| :--- | :--- | :--- |
| `UR.TCRM.01-001` | Marketing dapat melihat seluruh daftar prospek B2B dalam satu tabel terpusat yang terurut otomatis berdasarkan jadwal follow-up terdekat dan input terbaru di bagian atas. | `INT.01-003`, `INT.01-007`, `INT.01-010`, `OBS.01-001` |
| `UR.TCRM.01-002` | Marketing dapat melakukan CRUD (tambah, lihat, ubah, dan hapus dengan dialog konfirmasi eksplisit) terkait data prospek B2B (nama perusahaan, nama PIC, email, nomor WhatsApp, lokasi/alamat site, kategori layanan Teknotama, tanggal follow-up, dan ringkasan BOQ/jumlah titik) dengan validasi input ketat. | `INT.01-001`, `INT.01-004`, `INT.01-008`, `DOK.01-001`, `DOK.01-002` |
| `UR.TCRM.01-003` | Marketing dapat memperbarui dan memantau status tahapan setiap prospek secara terstruktur ala papan kerja Trello/Redmine (`New Lead`, `Contacted`, `Site Survey`, `Quotation`, `Won`, `Lost`). | `INT.01-007`, `INT.01-009`, `DOK.01-002` |
| `UR.TCRM.01-004` | Marketing membutuhkan informasi dan fitur pencatatan riwayat komunikasi/follow-up bertanggal beserta panel pratinjau cepat agar progres pembicaraan terakhir tidak terlupa dan tidak mengulang pertanyaan ke calon klien. | `INT.01-002`, `INT.01-007`, `INT.01-010` |
| `UR.TCRM.01-005` | Marketing dapat mencatat alasan kendala pada setiap kunjungan atau tahapan untuk prospek yang tertunda (stuck) maupun gagal closing (loss) sebagai bahan evaluasi. | `INT.01-006`, `INT.01-009`, `INT.01-010` |
| `UR.TCRM.01-006` | Marketing membutuhkan informasi dan pencatatan status administratif kelengkapan dokumentasi pekerjaan lapangan untuk kebutuhan penagihan (invoicing) pada tiap prospek. | `INT.01-007`, `INT.01-008`, `OBS.01-002` |
| `UR.TCRM.01-007` | Marketing dapat mencari prospek berdasarkan kata kunci (nama perusahaan, nama PIC, atau lokasi/site proyek) serta menyaring daftar prospek berdasarkan status tahapan pipeline. | `INT.01-008`, `INT.01-009`, `DOK.01-002` |
| `UR.TCRM.01-008` | Marketing membutuhkan informasi ringkasan KPI secara cepat (total prospek, jumlah tahap Site Survey, jumlah proyek Won, dan jumlah jatuh tempo follow-up) dilengkapi pembedaan warna status dan sorotan merah untuk jadwal follow-up yang jatuh tempo atau terlewat. | `INT.01-005`, `INT.01-006`, `INT.01-007`, `OBS.01-001` |
| `UR.TCRM.01-009` | Marketing membutuhkan informasi ringkasan evaluasi closing bulanan dan tahunan (jumlah deal/Won, gagal/Lost, persentase closing rate, proyek yang menunggu dokumentasi penagihan, dan rekap alasan kendala) serta pengurutan data melalui klik kepala kolom tabel. | `INT.01-005`, `INT.01-006`, `INT.01-009`, `INT.01-010` |
| `UR.TCRM.01-010` | Marketing dapat mengekspor daftar prospek ke berkas berformat CSV (UTF-8 BOM) agar dapat langsung dibuka rapi di Microsoft Excel untuk kebutuhan laporan internal perusahaan. | `INT.01-009` |

### 4.3 Tabel Kebutuhan Non-Fungsional (NFR)
| Kode | Kebutuhan | Referensi |
| :--- | :--- | :--- |
| `NFR.TCRM.01-001` | Aplikasi harus berjalan konsisten lintas platform (Windows dan macOS) menggunakan Java 17+ Swing dengan Layout Manager (tanpa absolute positioning) serta jalur basis data lokal SQLite relatif (`data/teknotama_crm.db`). | `DOK.01-002` |
| `NFR.TCRM.01-002` | Aplikasi harus beroperasi mandiri secara offline melalui satu berkas executable JAR (`teknotama-crm.jar`) tanpa membutuhkan koneksi internet, server web, maupun instalasi DBMS terpisah. | `DOK.01-002` |
| `NFR.TCRM.01-003` | Aplikasi harus merespons operasi pemuatan tabel, penyimpanan, pencarian, dan penyaringan data lokal dalam waktu di bawah 1 detik untuk skala ratusan hingga ribuan entri prospek. | `DOK.01-002` |
| `NFR.TCRM.01-004` | Seluruh interaksi basis data harus aman menggunakan PreparedStatement dengan inisialisasi skema otomatis dari berkas `data/schema.sql` serta validasi input untuk menjaga integritas data. | `DOK.01-002` |

---

## 5. Batasan Tegas Ruang Lingkup (Di Luar Lingkup)
Untuk menjaga fokus aplikasi desktop Java *offline* bagi pengguna tunggal (Pak Bram Bravo) sesuai cakupan proyek enam minggu, fitur-fitur berikut **secara tegas berada di luar lingkup** (termasuk beberapa harapan jangka panjang narasumber yang muncul saat wawancara):
- **Modul Digital Marketing & AI Prospecting** (Referensi: `INT.01-001`, `INT.01-002`, `INT.01-003`): Pencarian prospek baru otomatis, optimasi SEO, kampanye *outbound*, riset *website*/RSS, *marketing funnel*, *AI case study*, dan master harga.
- **AI Auto-Follow-Up & Komunikasi Otomatis** (Referensi: `INT.01-002`): Pengiriman email (SMTP) atau WhatsApp otomatis (WhatsApp Gateway/API) serta pemanggilan LLM API/AI Lead Scoring.
- **Akses Web/Mobile Multi-User & Upload Media Cloud** (Referensi: `INT.01-008`): Login multi-user berbasis web/*handphone* pada domain perusahaan, sinkronisasi Google Sheets/*cloud database*, serta unggah file foto dan video dokumentasi lapangan ke server menyerupai internal Google Drive.
- **Laporan Presentasi Eksternal** (Referensi: `INT.01-009`): Pembuatan berkas presentasi PowerPoint (PPT) dan PDF otomatis untuk rapat manajemen tahunan (cakupan aplikasi fokus pada ekspor CSV/Excel untuk kebutuhan internal).
