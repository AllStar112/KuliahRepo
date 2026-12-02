# KuliahRepo Informatika

Repositori materi kuliah khusus jurusan **Informatika** dengan struktur tree sederhana:
**Informatika > Mata Kuliah > Topik** (tanpa konsep *pertemuan*, langsung ke topik spesifik seperti `Virtual LAN`).

## Struktur Proyek

```text
kuliahrepo-informatika/
├── app.py        # Server HTTP & REST API (pure Python stdlib, tanpa dependency luar)
├── db.py         # Database SQLite otomatis + seed data awal Informatika
├── web/
│   ├── index.html
│   ├── style.css
│   └── app.js
├── run.bat       # Skrip jalankan & auto-install untuk Windows
├── run.sh        # Skrip jalankan & auto-install untuk Linux
├── data/         # File database SQLite (otomatis terbuat)
└── uploads/      # File materi yang diunggah
```

## Cara Menjalankan (Otomatis, Tanpa Install Manual)

Tidak perlu install Maven, JDK, Node.js, pip, atau database server. Skrip otomatis mengecek runtime lokal dan mengunduh runtime portable jika belum tersedia.

### Windows
1. Ekstrak file ZIP ini.
2. Klik dua kali `run.bat` (atau jalankan `run.bat 8080` di Command Prompt).
3. Browser otomatis membuka `http://localhost:8080`.

### Linux
```bash
chmod +x run.sh
./run.sh
```
Lalu buka `http://localhost:8080` (untuk port lain: `./run.sh 9000`).

## Akun Demo
- **Admin:** `admin` / `admin123`
- **Mahasiswa:** `budi` / `budi123`, `siti` / `siti123`, `dimas` / `dimas123`
