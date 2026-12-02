# KuliahRepo Desktop (Full-Stack Java OOP)

Aplikasi desktop repositori dokumen akademik **100% Java** (Swing + FlatLaf + Native Document Reader + Penyimpanan Lokal `.dat`).

## Fitur Utama
1. **Tanpa Konversi Markdown (`.md`):** Menampilkan file langsung dari format aslinya menggunakan *Backend Native Reader*:
   - `.pdf` → **Apache PDFBox** (Navigasi halaman & Zoom)
   - `.docx` → **Apache POI** (Heading, paragraf, bold/italic, tabel)
   - `.html` / `.htm` → **Swing `JEditorPane`**
   - `.rtf` → **Swing `RTFEditorKit`**
   - `.txt` → **Swing `JTextArea`**
2. **Pemisahan Tegas antara Source File & Summary File:**
   - **Source File (Materi Dosen):** Tab tersendiri, Leaderboard tersendiri, penyimpanan fisik di `storage/source/{kodeMatkul}/`, hanya bisa diunggah oleh **Dosen** (dengan nomor pertemuan 1–16).
   - **Summary File (Rangkuman Mahasiswa):** Tab tersendiri, Leaderboard tersendiri, penyimpanan fisik di `storage/summary/{kodeMatkul}/`, berdiri mandiri (**tanpa fitur linked-to-source**), hanya bisa diunggah oleh **Mahasiswa**.
3. **Penyimpanan Lokal Tanpa DB Eksternal (`.dat`):**
   - Metadata seluruh hierarki (`Fakultas → ProgramStudi → MataKuliah → Source & Summary`) otomatis diserialisasi ke `storage/data/repository.dat`.
   - Saat dijalankan pertama kali, `DataSeeder` otomatis membuat file demo asli (PDF, DOCX, HTML, TXT) sehingga siap langsung didemokan.

## Cara Menjalankan Proyek
Pastikan **JDK 17+** dan **Apache Maven** sudah terinstal di komputer Anda.

### Opsi 1: Melalui Terminal / Command Prompt
```bash
cd kuliahrepo-desktop
mvn clean compile exec:java
```

### Opsi 2: Melalui IntelliJ IDEA / NetBeans / VS Code
1. Ekstrak folder `kuliahrepo-desktop`.
2. Buka sebagai **Maven Project** (`File -> Open -> pilih pom.xml`).
3. Tunggu Maven mengunduh dependensi (`FlatLaf`, `PDFBox`, `Apache POI`).
4. Jalankan class `id.ac.kuliahrepo.MainApp`.

## Akun Demo Cepat
Pada layar Login tersedia tombol **Demo Mahasiswa** dan **Demo Dosen** untuk menguji pemisahan hak akses unggah secara langsung.
