# Software Requirements Specification (SRS) — Teknotama B2B CRM (TCRM)

**Aplikasi:** Aplikasi Pencatatan Prospek B2B & Jadwal Follow-Up Proyek IT PT Teknotama Prakarsa Mulia (`TCRM`)  
**Versi:** Version 1.1 approved  
**Disusun oleh:** Muhammad Farrel Haidar (NIM: 54240178) — Program Studi S1 Teknik Informatika, IBIKKG  
**Dosen Pengampu:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.  
**Tanggal:** 6 Desember 2026  

---

## Revision History
| Name | Date | Reason For Changes | Version |
| :--- | :--- | :--- | :--- |
| Muhammad Farrel Haidar | 29 Nov 2026 | Penyusunan draf awal spesifikasi kebutuhan perangkat lunak berdasarkan rancangan P9 | 0.1 |
| Muhammad Farrel Haidar | 2 Des 2026 | Pembaruan kebutuhan berdasarkan hasil wawancara tatap muka dengan Pak Bram Bravo (1 Des 2026) | 0.9 |
| Muhammad Farrel Haidar | 4 Des 2026 | Penyelarasan penuh dengan template SRS IEEE/Wiegers dan keterlacakan kode URS (`UR.TCRM.01-001` s.d. `010`) | 1.0 approved |
| Muhammad Farrel Haidar | 6 Des 2026 | Penyeragaman kode kebutuhan SRS menjadi `SRS.TCRM.01-001` s.d. `SRS.TCRM.01-021` dan pembaruan Bagian 1.5 References agar merujuk langsung ke kode `UR.TCRM` dan `NFR.TCRM` pada `P10_URS` | 1.1 approved |

---

## 1. Introduction

### 1.1 Purpose
Dokumen *Software Requirements Specification* (SRS) versi 1.1 ini mendefinisikan secara rinci seluruh kebutuhan fungsional, antarmuka eksternal, dan kebutuhan non-fungsional untuk produk perangkat lunak desktop *"Aplikasi Pencatatan Prospek B2B & Jadwal Follow-Up Proyek IT PT Teknotama Prakarsa Mulia"* (kode singkat: `TCRM`). Dokumen ini mencakup keseluruhan subsistem aplikasi desktop *offline-first* berbasis Java Swing dan SQLite yang dikembangkan untuk pengguna tunggal (**Pak Bram Bravo — Marketing PT Teknotama Prakarsa Mulia**) sebagai bagian dari Proyek Besar Pemrograman Java (Pertemuan 9 s.d. 15).

### 1.2 Document Conventions
- **Penamaan Kode Kebutuhan:** Setiap kebutuhan fungsional rinci meneruskan format penamaan dari `P10_URS` dengan pola `SRS.TCRM.01-001` hingga `SRS.TCRM.01-021` (`SRS` = Software Requirements Specification, `TCRM` = Teknotama CRM, `01` = Marketing selaku pengguna tunggal, `001`–`021` = nomor urut kebutuhan fungsional). Setiap butir `SRS.TCRM` dipetakan langsung ke kode acuan pada `P10_URS` (`UR.TCRM.01-001` s.d. `UR.TCRM.01-010`) serta sumber wawancara (`INT.01-001` s.d. `INT.01-010`). Kebutuhan non-fungsional meneruskan kode `NFR.TCRM.01-001` s.d. `NFR.TCRM.01-004`.
- **Pewarisan Prioritas:** Prioritas fitur (*High*, *Medium*, *Low*) beserta skala penilaian relatif 1–9 (*Benefit, Penalty, Cost, Risk*) pada tingkat *System Feature* secara bawaan diwarisi oleh seluruh kode `SRS.TCRM` di bawahnya, kecuali dinyatakan lain.
- **Konvensi Penulisan Teknis:** Nama kelas Java, berkas, kolom basis data, dan nilai status tetap (seperti `MainFrame`, `data/teknotama_crm.db`, `New Lead`) ditulis tegas sesuai penamaan aktual pada implementasi agar tidak menimbulkan ambiguitas antara SRS, SDD, dan kode sumber.
- **Penanda TBD:** Label `TBD` (*To Be Determined*) digunakan secara eksplisit untuk informasi yang masih menunggu konfirmasi atau eksekusi fisik (dirangkum pada Appendix C).

### 1.3 Intended Audience and Reading Suggestions
- **Dosen Pengampu (Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.):** Disarankan membaca Bagian 1 (*Scope & References*), Bagian 2 (*Constraints*), Bagian 4 (*System Features & traceability ke URS*), serta Bagian 5.
- **Pengembang Perangkat Lunak (Mahasiswa):** Disarankan membaca seluruh dokumen secara berurutan, dengan fokus utama pada Bagian 3, Bagian 4 (`SRS.TCRM.01-001` s.d. `SRS.TCRM.01-021`), Bagian 5.5 (*Business Rules*), dan Appendix B sebagai acuan langsung penyusunan SDD dan kode Java.
- **Pengguna Akhir / Mitra (Pak Bram Bravo — Marketing PT Teknotama Prakarsa Mulia):** Disarankan fokus pada Bagian 1.4, Bagian 2.2, Bagian 3.1, dan Bagian 4.
- **Penguji / QA (Pertemuan 13):** Disarankan fokus pada Bagian 4, Bagian 5 (*Nonfunctional Requirements & Business Rules*), serta Appendix C sebagai dasar uji Whitebox, Greybox, Blackbox, dan UAT.

### 1.4 Product Scope
Aplikasi Teknotama B2B CRM (`TCRM`) adalah aplikasi desktop lintas platform (Windows dan macOS) yang dirancang untuk menggantikan pencatatan manual prospek B2B di Notes HP dan percakapan WhatsApp pada PT Teknotama Prakarsa Mulia (perusahaan virtual di bidang infrastruktur jaringan internet, instalasi hotspot/Wi-Fi, dan CCTV).

Berdasarkan hasil wawancara tatap muka pada 1 Desember 2026, PT Teknotama saat ini memperoleh prospek dari referensi mulut ke mulut dengan rata-rata **5–6 klien deal per 2–3 bulan (±2–3 klien/bulan)**, namun mengalami kehilangan prospek potensial (*loss*) mencapai **20–30 prospek per semester (±4–5 prospek/bulan)** akibat riwayat *follow-up* tidak tercatat rapi, tidak adanya dokumentasi kendala tiap kunjungan, serta tertundanya pelacakan status dokumentasi penagihan.

**Batasan tegas (di luar lingkup):** `TCRM` tidak mencakup fitur login multi-user berbasis web/mobile, modul digital marketing/AI prospecting, AI auto-email/WhatsApp otomatis, unggah file foto/video ke server cloud, maupun generator laporan PPT/PDF manajemen eksternal.

### 1.5 References
#### Tabel 1.5.1 Acuan Kode Kebutuhan dari P10_URS
| Kode URS | Deskripsi Kebutuhan pada P10_URS | Sumber Asal (P10_URS) |
| :--- | :--- | :--- |
| `UR.TCRM.01-001` | Marketing dapat melihat seluruh daftar prospek B2B dalam satu tabel terpusat yang terurut otomatis berdasarkan jadwal follow-up terdekat dan input terbaru di bagian atas. | `INT.01-003`, `INT.01-007`, `INT.01-010`, `OBS.01-001` |
| `UR.TCRM.01-002` | Marketing dapat melakukan CRUD (tambah, lihat, ubah, dan hapus dengan konfirmasi eksplisit) data prospek B2B dengan validasi input ketat. | `INT.01-001`, `INT.01-004`, `INT.01-008`, `DOK.01-001`, `DOK.01-002` |
| `UR.TCRM.01-003` | Marketing dapat memperbarui dan memantau status tahapan setiap prospek secara terstruktur ala papan kerja Trello/Redmine (`New Lead` s.d. `Won`/`Lost`). | `INT.01-007`, `INT.01-009`, `DOK.01-002` |
| `UR.TCRM.01-004` | Marketing membutuhkan pencatatan riwayat komunikasi/follow-up bertanggal beserta panel pratinjau cepat agar tidak mengulang pertanyaan ke klien. | `INT.01-002`, `INT.01-007`, `INT.01-010` |
| `UR.TCRM.01-005` | Marketing dapat mencatat alasan kendala pada setiap kunjungan atau tahapan untuk prospek yang tertunda (stuck) maupun gagal closing (loss). | `INT.01-006`, `INT.01-009`, `INT.01-010` |
| `UR.TCRM.01-006` | Marketing membutuhkan pencatatan status administratif kelengkapan dokumentasi pekerjaan lapangan untuk penagihan (invoicing). | `INT.01-007`, `INT.01-008`, `OBS.01-002` |
| `UR.TCRM.01-007` | Marketing dapat mencari prospek berdasarkan kata kunci (perusahaan, PIC, lokasi/site) dan menyaring berdasarkan status tahapan pipeline. | `INT.01-008`, `INT.01-009`, `DOK.01-002` |
| `UR.TCRM.01-008` | Marketing membutuhkan ringkasan KPI cepat dilengkapi pembedaan warna status dan sorotan merah jadwal follow-up jatuh tempo/terlewat. | `INT.01-005`, `INT.01-006`, `INT.01-007`, `OBS.01-001` |
| `UR.TCRM.01-009` | Marketing membutuhkan ringkasan evaluasi closing bulanan/tahunan (`Won`, `Lost`, *closing rate*, status dokumentasi, rekap kendala) serta pengurutan kolom tabel. | `INT.01-005`, `INT.01-006`, `INT.01-009`, `INT.01-010` |
| `UR.TCRM.01-010` | Marketing dapat mengekspor daftar prospek ke berkas CSV (UTF-8 BOM) agar langsung rapi dibuka di Microsoft Excel. | `INT.01-009` |
| `NFR.TCRM.01-001` | Portabilitas lintas platform Windows & macOS menggunakan Java 17+ Swing Layout Manager dan jalur SQLite relatif (`data/teknotama_crm.db`). | `DOK.01-002` |
| `NFR.TCRM.01-002` | Operasi mandiri secara offline melalui satu berkas executable JAR (`teknotama-crm.jar`) tanpa server atau DBMS terpisah. | `DOK.01-002` |
| `NFR.TCRM.01-003` | Kinerja respons pemuatan, penyimpanan, pencarian, dan penyaringan data lokal di bawah 1 detik. | `DOK.01-002` |
| `NFR.TCRM.01-004` | Keamanan dan integritas basis data menggunakan `PreparedStatement`, inisialisasi otomatis `data/schema.sql`, serta validasi input. | `DOK.01-002` |

---

## 2. Overall Description

### 2.1 Product Perspective
`TCRM` merupakan perangkat lunak desktop mandiri (*self-contained*, *offline-first*) yang dibangun dengan Java:
`Pengguna Tunggal: Pak Bram Bravo (Windows / macOS)` -> `Antarmuka Grafis (Java Swing / FlatLaf)` -> `Lapisan Presentasi (MainFrame, LeadFormDialog, ClosingEvaluationDialog)` -> `Lapisan Layanan Bisnis (LeadValidator, ClosingEvaluator, CsvExporter)` -> `Lapisan Akses Data & Konfigurasi (SqliteLeadDao, DatabaseManager)` -> `Basis Data Lokal: data/teknotama_crm.db (Inisialisasi via data/schema.sql)`.

### 2.2 Product Functions
1. Menampilkan seluruh daftar prospek B2B terurut prioritas (`UR.TCRM.01-001`).
2. Mencatat, mengubah, dan menghapus (dengan konfirmasi eksplisit) data prospek B2B dengan validasi ketat (`UR.TCRM.01-002`).
3. Memantau 6 tahapan pipeline standar: `New Lead`, `Contacted`, `Site Survey`, `Quotation`, `Won`, `Lost` (`UR.TCRM.01-003`).
4. Mencatat riwayat komunikasi bertanggal, alasan kendala kunjungan/closing, serta status dokumentasi penagihan (`UR.TCRM.01-004`, `005`, `006`).
5. Pencarian real-time, filter status, dan pengurutan klik kepala kolom (`UR.TCRM.01-007`, `009`).
6. Empat kartu KPI, pewarnaan status, sorotan merah jatuh tempo, panel pratinjau detail, dialog evaluasi closing bulanan/tahunan, dan ekspor CSV UTF-8 BOM (`UR.TCRM.01-008`, `009`, `010`).

### 2.3 User Classes and Characteristics
- **Pengguna Tunggal:** Marketing PT Teknotama Prakarsa Mulia (Pak Bram Bravo, Kode Aktor: `01`), akses penuh lokal tanpa login.

### 2.4 Operating Environment
- Perangkat keras x86_64 atau ARM64 (Apple Silicon), RAM minimal 4 GB, layar minimal 1280x720 px, OS Windows 10/11 (64-bit) & macOS, JRE/JDK 17+.

### 2.5 Design and Implementation Constraints
- Wajib Java 17+ Swing dengan Layout Manager (`BorderLayout`, `GridBagLayout`, `GridLayout`, `FlowLayout`, `BoxLayout`, `JSplitPane`); dilarang `setLayout(null)`.
- Wajib jalur database relatif `data/teknotama_crm.db` via `java.nio.file.Paths`.
- Build Maven + Maven Wrapper (`mvnw` / `mvnw.cmd`) menghasilkan `target/teknotama-crm.jar`.
- Seluruh operasi SQL menggunakan `PreparedStatement`.

### 2.6 User Documentation
- `README.md`, Panduan Singkat Pengguna (`P12_Implementation`), serta Lembar UAT & SUS (`P13_Testing_Report`).

### 2.7 Assumptions and Dependencies
- Library: `org.xerial:sqlite-jdbc:3.46.1.3`, `com.formdev:flatlaf:3.5.2`, `org.junit.jupiter:junit-jupiter:5.10.3`.

---

## 3. External Interface Requirements

### 3.1 User Interfaces
- `MainFrame` (`BorderLayout` + `JSplitPane`): `NORTH` memuat judul, 4 kartu KPI, toolbar (`Cari...`, `Semua Status`, `+ Tambah Prospek`, `Ubah`, `Hapus`, `Evaluasi Closing`, `Ekspor CSV`, `Reset`); `CENTER` memuat `JTable` dan panel pratinjau detail; `SOUTH` memuat status bar.
- `LeadFormDialog` (`GridBagLayout`): mode Tambah dan Ubah, tanda `*`, tombol `+ Catat Log Follow-Up Hari Ini`, `Batal`, `Simpan`.
- `ClosingEvaluationDialog`: filter periode Bulanan/Tahunan, ringkasan `Won`, `Lost`, `Closing Rate (%)`, daftar proyek `Won` menunggu dokumentasi, dan rekap kendala.

### 3.2 Hardware Interfaces
Keyboard, tetikus/trackpad, layar min. 1280x720 px, media penyimpanan lokal.

### 3.3 Software Interfaces
| Komponen / Library | Versi / Lokasi | Peran & Pertukaran Data |
| :--- | :--- | :--- |
| SQLite Embedded Engine via `xerial/sqlite-jdbc` | `3.46.1.3` (`data/teknotama_crm.db`) | Menyimpan/membaca tabel `leads` lokal via `PreparedStatement`; auto-init dari `data/schema.sql` (fallback `/schema.sql`). |
| FormDev FlatLaf | `3.5.2` | Tema `FlatLightLaf` seragam Windows & macOS (fallback Nimbus). |
| Java Standard Library (`java.nio.file`) | Java SE 17 | Resolusi jalur relatif & penulisan berkas CSV UTF-8 BOM. |
| Microsoft Excel / LibreOffice Calc | Eksternal | Membuka berkas `.csv` UTF-8 BOM RFC 4180 hasil ekspor `CsvExporter`. |

### 3.4 Communications Interfaces
Beroperasi 100% offline tanpa antarmuka jaringan, SMTP, WhatsApp API, atau cloud sync.

---

## 4. System Features

### 4.1 Tampilan Daftar Prospek B2B Terurut Prioritas (`UR.TCRM.01-001`)
- **Prioritas:** High (`Benefit: 9, Penalty: 9, Cost: 3, Risk: 2`).
- `SRS.TCRM.01-001`: Inisialisasi direktori `data/` dan database SQLite `data/teknotama_crm.db` otomatis dari `data/schema.sql` (fallback `/schema.sql`).
- `SRS.TCRM.01-002`: Memuat seluruh entri `leads` pada `JTable` dengan kolom minimal `ID`, `Perusahaan`, `Nama PIC`, `Kontak (WA/Email)`, `Lokasi`, `Kategori Layanan`, `Status`, `Jadwal Follow-Up`, dan `Status Dokumentasi`.
- `SRS.TCRM.01-003`: Mengurutkan prospek aktif bertanggal follow-up terdekat/lewat paling atas, diikuti prospek aktif tanpa tanggal, lalu `Won`/`Lost` berdasarkan `updated_at` terbaru.

### 4.2 Pengelolaan Data Prospek B2B dengan Validasi Ketat (`UR.TCRM.01-002`)
- **Prioritas:** High (`Benefit: 9, Penalty: 9, Cost: 4, Risk: 3`).
- `SRS.TCRM.01-004`: Dialog modal mencatat & mengubah 12 bidang input prospek (`Nama Perusahaan`, `Nama PIC`, `Email`, `No. WhatsApp`, `Lokasi`, `Kategori Layanan`, `Status Pipeline`, `Tanggal Follow-Up`, `Ringkasan BOQ`, `Kendala Kunjungan/Closing`, `Status Dokumentasi Penagihan`, `Catatan Riwayat Follow-Up`).
- `SRS.TCRM.01-005`: Menolak penyimpanan jika Nama Perusahaan kosong/spasi saja dengan pesan menyebut `Nama Perusahaan`.
- `SRS.TCRM.01-006`: Mewajibkan minimal satu kontak (Email valid `nama@domain.tld` atau WhatsApp angka awalan `+`/`08`/`62` panjang 10–15 digit).
- `SRS.TCRM.01-007`: Memvalidasi Kategori Layanan dari 6 kategori standar Teknotama dan Status Pipeline dari 6 tahapan standar.
- `SRS.TCRM.01-008`: Memperbarui kolom `updated_at` setiap kali data diubah.
- `SRS.TCRM.01-009`: Dialog konfirmasi eksplisit menyebut nama perusahaan sebelum menghapus tepat satu baris berdasarkan ID.

### 4.3 Pelacakan Tahapan Pipeline & Jadwal Follow-Up (`UR.TCRM.01-003`, `UR.TCRM.01-008`)
- **Prioritas:** High (`Benefit: 9, Penalty: 8, Cost: 3, Risk: 2`).
- `SRS.TCRM.01-010`: Mendukung 6 status pipeline: `New Lead`, `Contacted`, `Site Survey`, `Quotation`, `Won`, `Lost`.
- `SRS.TCRM.01-011`: Mewajibkan Tanggal Follow-Up `YYYY-MM-DD` valid (`ResolverStyle.STRICT`) untuk status aktif; opsional untuk `Won` dan `Lost`.
- `SRS.TCRM.01-012`: Pewarnaan latar & teks pembeda 6 status serta sorotan merah jadwal jatuh tempo/lewat khusus status aktif.

### 4.4 Riwayat Komunikasi, Kendala Kunjungan & Status Dokumentasi Penagihan (`UR.TCRM.01-004..006`)
- **Prioritas:** High (`Benefit: 9, Penalty: 8, Cost: 3, Risk: 2`).
- `SRS.TCRM.01-013`: Tombol bantu `+ Catat Log Follow-Up Hari Ini` pada formulir dan panel pratinjau cepat (`JSplitPane`) pada `MainFrame`.
- `SRS.TCRM.01-014`: Field khusus `Kendala Kunjungan / Closing` (`blocker_reason`).
- `SRS.TCRM.01-015`: Pilihan terstruktur `Status Dokumentasi Penagihan` (`doc_status`): `Belum Ada Pekerjaan Lapangan`, `Menunggu Dokumentasi`, `Dokumentasi Lengkap / Siap Tagih`, `Sudah Ditagih / Lunas`.

### 4.5 Pencarian Real-Time, Penyaringan Status & Pengurutan Kolom (`UR.TCRM.01-007`, `UR.TCRM.01-009`)
- **Prioritas:** High (`Benefit: 8, Penalty: 7, Cost: 2, Risk: 1`).
- `SRS.TCRM.01-016`: Pencarian *case-insensitive* pada Nama Perusahaan, Nama PIC, dan Lokasi Proyek/Site.
- `SRS.TCRM.01-017`: Dropdown filter Status Pipeline dikombinasikan dengan pencarian kata kunci + tombol `Reset`.
- `SRS.TCRM.01-018`: Pengurutan naik/turun seluruh kolom via `TableRowSorter` dengan komparator numerik kolom `ID`.

### 4.6 Ringkasan KPI, Evaluasi Closing Bulanan/Tahunan & Ekspor CSV (`UR.TCRM.01-008..010`)
- **Prioritas:** Medium (`Benefit: 8, Penalty: 5, Cost: 3, Risk: 2`).
- `SRS.TCRM.01-019`: Empat kartu KPI otomatis di atas `MainFrame` (`Total Prospek`, `Tahap Site Survey`, `Prospek Won`, `Jatuh Tempo Follow-Up`).
- `SRS.TCRM.01-020`: Modul `Evaluasi Closing` menghitung `Won`, `Lost`, `Closing Rate (%)`, daftar proyek `Won` belum lengkap dokumentasi penagihannya, serta peringkat frekuensi alasan kendala berdasarkan filter bulan atau tahun.
- `SRS.TCRM.01-021`: Ekspor data ke berkas `.csv` dengan byte awal UTF-8 BOM (`0xEF 0xBB 0xBF`) dan *escaping* RFC 4180.

---

## 5. Other Nonfunctional Requirements

### 5.1 Performance Requirements
- `NFR-P1` (`NFR.TCRM.01-003`): Muat tabel, CRUD, pencarian, filter < 1 detik (hingga 2.000 baris).
- `NFR-P2` (`NFR.TCRM.01-003`): Peluncuran `java -jar` hingga `MainFrame` siap <= 3 detik.
- `NFR-P3` (`NFR.TCRM.01-003`): Ekspor CSV <= 2.000 baris < 1 detik.

### 5.2 Safety Requirements
Konfirmasi eksplisit saat hapus, `CREATE TABLE IF NOT EXISTS`, dan log bertanggal tidak menimpa riwayat lama.

### 5.3 Security Requirements
Single user lokal tanpa login, anti SQL-injection via `PreparedStatement`, 100% offline.

### 5.4 Software Quality Attributes
Portabilitas Windows & macOS, Usability (target SUS >= 75/100 pada UAT P13), Reliability & Robustness (penanganan file CSV dikunci Excel / read-only), Maintainability & Testability (100% JUnit 5 pass).

### 5.5 Business Rules
| Kode | Aturan Bisnis |
| :--- | :--- |
| `BR-01` | Setiap catatan prospek B2B wajib memiliki Nama Perusahaan valid dan minimal satu kontak aktif (Email atau No. WhatsApp). |
| `BR-02` | Prospek tahapan aktif (`New Lead`, `Contacted`, `Site Survey`, `Quotation`) wajib memiliki Tanggal Follow-Up. |
| `BR-03` | Prospek status tertutup (`Won` atau `Lost`) tidak dihitung sebagai jadwal follow-up jatuh tempo/terlewat. |
| `BR-04` | Setiap proyek hanya dapat dikelompokkan ke dalam satu dari enam kategori layanan standar PT Teknotama Prakarsa Mulia. |
| `BR-05` | `Closing Rate (%)` = `Won / (Won + Lost) * 100` pada periode terpilih (bernilai `0%` jika `Won + Lost = 0`). |

---

## Appendix B: Analysis Models & Use Cases
| ID Use Case | Nama Use Case | Cakupan SRS & URS |
| :--- | :--- | :--- |
| `UC-01` | Lihat Semua Prospek B2B | `SRS.TCRM.01-001` s.d. `SRS.TCRM.01-003` (`UR.TCRM.01-001`) |
| `UC-02` | Tambah Prospek Baru & Validasi | `SRS.TCRM.01-004` s.d. `SRS.TCRM.01-007` (`UR.TCRM.01-002`) |
| `UC-03` | Ubah Prospek & Perbarui Tahapan | `SRS.TCRM.01-004`, `008`, `010`, `011`, `013`–`015` (`UR.TCRM.01-002` s.d. `006`) |
| `UC-04` | Hapus Prospek dengan Konfirmasi | `SRS.TCRM.01-009` (`UR.TCRM.01-002`) |
| `UC-05` | Cari, Saring Status & Urutkan Kolom | `SRS.TCRM.01-016` s.d. `SRS.TCRM.01-018` (`UR.TCRM.01-007`, `009`) |
| `UC-06` | Pantau KPI & Evaluasi Closing | `SRS.TCRM.01-012`, `019`, `020` (`UR.TCRM.01-008`, `009`) |
| `UC-07` | Ekspor Daftar Prospek ke CSV | `SRS.TCRM.01-021` (`UR.TCRM.01-010`) |

---

## Appendix C: To Be Determined List
| ID TBD | Bagian Terkait | Rincian Item yang Masih Perlu Ditetapkan |
| :--- | :--- | :--- |
| `TBD-01` | Bagian 2.4 & 5.4 (Portabilitas macOS) | Pengujian eksekusi visual langsung `target/teknotama-crm.jar` pada perangkat fisik macOS; dijadwalkan pada Pertemuan 13. |
| `TBD-02` | Bagian 5.4 (Usability & UAT) | Pelaksanaan sesi UAT dan pengisian kuesioner SUS bersama Pak Bram Bravo; dijadwalkan pada Pertemuan 13. |
| `TBD-03` | Bagian 4.2 (Enum Final) | Konfirmasi cepat akhir bersama Pak Bram Bravo saat demo P13 apakah diperlukan kategori tambahan di luar 6 kategori standar. |
