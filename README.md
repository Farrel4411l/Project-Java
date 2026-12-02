# Aplikasi Pencatatan Prospek B2B & Jadwal Follow-Up Proyek IT — PT Teknotama Prakarsa Mulia

**Proyek Besar Pemrograman Java (Pertemuan 9 – 13)**  
- **Mahasiswa:** Muhammad Farrel Haidar (NIM: 54240178) — S1 Teknik Informatika  
- **Institusi:** Institut Bisnis dan Informatika Kwik Kian Gie (IBIKKG)  
- **Dosen Pengampu:** Ir. Muhammad Ihsan Fawzi, S.Kom., M.Kom.  
- **Pengguna Nyata:** Pak Bram Bravo — CEO / CTO PT Teknotama Prakarsa Mulia (fokus layanan infrastruktur jaringan internet, instalasi hotspot/Wi-Fi, dan CCTV)

## Ringkasan Proyek
Aplikasi desktop lintas platform (Windows & macOS) berbasis **Java 17+ Swing** dan **SQLite** lokal (`data/teknotama_crm.db`) untuk menggantikan pencatatan manual prospek klien B2B yang sebelumnya dilakukan di Notes HP.

## Struktur Milestone
- **P9 (Milestone saat ini):** Rancangan 1 halaman (`RANCANGAN.md` & `.docx`), skema database (`data/schema.sql`), wireframe (`sketsa.jpg`), dan kerangka Maven.
- **P10:** Dokumen URS + Fitur 1 (Tampil semua prospek B2B).
- **P11:** Dokumen SRS & SDD + Fitur 2 (Tambah prospek baru dengan validasi).
- **P12:** Fitur 3–5 (Ubah, Hapus berkonfirmasi, Cari & Filter) + 4 Fitur Pemanis + Laporan Implementasi.
- **P13:** Unit & Integration Testing JUnit 5, Laporan Pengujian + Instrumen UAT/SUS siap isi, serta Fat JAR `target/teknotama-crm.jar`.

## Validasi Build Kerangka (P9)
Gunakan Maven Wrapper bawaan repositori (membutuhkan JDK 17+ pada `JAVA_HOME`/`PATH`):

```powershell
# Windows PowerShell
.\mvnw.cmd validate
```

```bash
# macOS / Linux
./mvnw validate
```
