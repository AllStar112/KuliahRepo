package id.ac.kuliahrepo.service;

import id.ac.kuliahrepo.exception.StorageException;
import id.ac.kuliahrepo.model.*;
import id.ac.kuliahrepo.repository.IDocumentRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.poi.xwpf.usermodel.*;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Menginisialisasi data demo (Fakultas, Prodi, Matkul, serta file fisik asli PDF, DOCX, HTML, TXT)
 * secara otomatis pada saat pertama kali aplikasi dijalankan (ketika repository.dat belum ada).
 */
public class DataSeeder {

    public static void seedIfEmpty(IDocumentRepository repo) throws StorageException {
        repo.loadAll();
        if (!repo.isEmpty()) {
            return;
        }

        // 1. Hierarki Fakultas
        Fakultas fakIF = new Fakultas("FAK-IF", "Fakultas Informatika");
        Fakultas fakFEB = new Fakultas("FAK-FEB", "Fakultas Ekonomi & Bisnis");
        Fakultas fakFK = new Fakultas("FAK-FK", "Fakultas Kedokteran");
        repo.tambahFakultas(fakIF);
        repo.tambahFakultas(fakFEB);
        repo.tambahFakultas(fakFK);

        // 2. Program Studi
        repo.tambahProdi(new ProgramStudi("PRODI-IF", "Informatika", "FAK-IF"));
        repo.tambahProdi(new ProgramStudi("PRODI-SI", "Sistem Informasi", "FAK-IF"));
        repo.tambahProdi(new ProgramStudi("PRODI-SD", "Sains Data", "FAK-IF"));
        repo.tambahProdi(new ProgramStudi("PRODI-MNJ", "Manajemen & Bisnis", "FAK-FEB"));
        repo.tambahProdi(new ProgramStudi("PRODI-KED", "Pendidikan Dokter", "FAK-FK"));

        // 3. Mata Kuliah
        repo.tambahMataKuliah(new MataKuliah("IF101", "Algoritma & Pemrograman", "PRODI-IF"));
        repo.tambahMataKuliah(new MataKuliah("IF201", "Pemrograman Berorientasi Objek", "PRODI-IF"));
        repo.tambahMataKuliah(new MataKuliah("IF304", "Machine Learning", "PRODI-IF"));
        repo.tambahMataKuliah(new MataKuliah("SI201", "Analisis & Perancangan Sistem", "PRODI-SI"));
        repo.tambahMataKuliah(new MataKuliah("SD202", "Statistika & Probabilitas", "PRODI-SD"));
        repo.tambahMataKuliah(new MataKuliah("EB101", "Pengantar Ekonomi & Bisnis", "PRODI-MNJ"));
        repo.tambahMataKuliah(new MataKuliah("KD101", "Anatomi & Fisiologi Dasar", "PRODI-KED"));

        // 4. Contoh Pengguna
        Dosen dosen1 = new Dosen("U-01", "Dr. Hendra Wijaya, M.Kom.", "0014088502");
        Dosen dosen2 = new Dosen("U-02", "Prof. Siti Aminah, M.Si.", "0021057901");
        Mahasiswa mhs1 = new Mahasiswa("U-03", "Nadia Putri", "23051204008");
        Mahasiswa mhs2 = new Mahasiswa("U-04", "Dimas Saputra", "23051204019");
        Mahasiswa mhs3 = new Mahasiswa("U-05", "Alya Rahmawati", "23051204025");

        try {
            // --- SOURCE FILES (MATERI DOSEN di storage/source/) ---
            FileAsset pdfML = createSamplePdf(
                    "storage/source/IF304/SRC-301_Modul_Supervised_Learning.pdf",
                    "Modul_Supervised_Learning.pdf",
                    "MODUL PERTEMUAN 3: SUPERVISED LEARNING",
                    new String[]{
                            "Mata Kuliah : IF304 - Machine Learning",
                            "Dosen       : Dr. Hendra Wijaya, M.Kom.",
                            "",
                            "1. Definisi Supervised Learning",
                            "Supervised learning melatih model menggunakan dataset berlabel (pasangan input X dan target Y).",
                            "",
                            "2. Regresi Linear & Loss Function",
                            "Fungsi hipotesis memprediksi nilai kontinu. Kesalahan model diukur dengan Mean Squared Error (MSE).",
                            "",
                            "3. Algoritma Optimasi Gradient Descent",
                            "Bobot model diperbarui secara iteratif berlawanan arah gradien untuk meminimalkan nilai error."
                    });
            repo.simpanSourceDokumen(new SourceDokumen(
                    "SRC-301", "Modul Pertemuan 3: Supervised Learning & Regresi Linear",
                    dosen1, "IF304", pdfML, 3, 29));

            FileAsset pdfPBO = createSamplePdf(
                    "storage/source/IF201/SRC-201_Modul_OOP_SOLID.pdf",
                    "Modul_OOP_SOLID.pdf",
                    "MODUL PERTEMUAN 4: ENCAPSULATION, INHERITANCE & SOLID",
                    new String[]{
                            "Mata Kuliah : IF201 - Pemrograman Berorientasi Objek",
                            "Dosen       : Dr. Hendra Wijaya, M.Kom.",
                            "",
                            "1. Pilar Pemrograman Berorientasi Objek",
                            "- Encapsulation: Membungkus state (private) dan menyediakan akses terkontrol via method public.",
                            "- Inheritance: Mewariskan atribut dan perilaku dari superclass ke subclass.",
                            "- Polymorphism: Satu kontrak method dieksekusi berbeda sesuai subclass saat runtime.",
                            "",
                            "2. Prinsip SOLID",
                            "- Single Responsibility Principle (SRP)",
                            "- Open/Closed Principle (OCP)",
                            "- Dependency Inversion Principle (DIP)"
                    });
            repo.simpanSourceDokumen(new SourceDokumen(
                    "SRC-201", "Modul Pertemuan 4: Encapsulation, Inheritance & SOLID",
                    dosen1, "IF201", pdfPBO, 4, 24));

            FileAsset htmlStat = createSampleHtml(
                    "storage/source/SD202/SRC-202_Distribusi_Normal.html",
                    "Distribusi_Normal.html",
                    "<html><body style='font-family:SansSerif; padding:10px;'>"
                            + "<h1 style='color:#0f172a;'>Materi Pertemuan 2: Distribusi Peluang &amp; Distribusi Normal</h1>"
                            + "<p><b>Dosen:</b> Prof. Siti Aminah, M.Si. | <b>Mata Kuliah:</b> SD202 Statistika &amp; Probabilitas</p>"
                            + "<hr/>"
                            + "<h2>Karakteristik Kurva Normal</h2>"
                            + "<ul>"
                            + "<li>Berbentuk lonceng simetris terhadap nilai rata-rata (mean).</li>"
                            + "<li>Nilai mean, median, dan modus berada pada satu titik yang sama.</li>"
                            + "<li>Luas total di bawah kurva sama dengan 1.</li>"
                            + "</ul>"
                            + "<p>Transformasi <b>Z-Score</b> digunakan untuk mengubah sebaran normal umum menjadi distribusi normal baku.</p>"
                            + "</body></html>");
            repo.simpanSourceDokumen(new SourceDokumen(
                    "SRC-202", "Materi Pertemuan 2: Distribusi Peluang & Distribusi Normal",
                    dosen2, "SD202", htmlStat, 2, 19));

            // --- SUMMARY FILES (RANGKUMAN MAHASISWA di storage/summary/) ---
            FileAsset docxML = createSampleDocx(
                    "storage/summary/IF304/SUM-301_Rangkuman_Gradient_Descent.docx",
                    "Rangkuman_Gradient_Descent.docx",
                    "Rangkuman Mandiri: Optimasi Gradient Descent & Overfitting",
                    new String[]{
                            "Disusun oleh Nadia Putri (NIM: 23051204008) — Mata Kuliah Machine Learning.",
                            "Learning Rate menentukan seberapa besar langkah pembaruan parameter setiap iterasi. Jika terlalu besar, model gagal konvergen; jika terlalu kecil, proses training sangat lambat.",
                            "Untuk mencegah overfitting pada data latih yang kecil, gunakan teknik Regularisasi L1 (Lasso), Regularisasi L2 (Ridge), atau Cross-Validation."
                    },
                    new String[][]{
                            {"Konsep", "Fungsi Utama"},
                            {"MSE (Loss Function)", "Mengukur rata-rata kuadrat galat prediksi"},
                            {"Gradient Descent", "Mencari titik minimum fungsi loss"},
                            {"Regularisasi L2", "Memberikan penalti pada bobot besar"}
                    });
            repo.simpanSummaryDokumen(new SummaryDokumen(
                    "SUM-301", "Rangkuman Mandiri Gradient Descent & Regularisasi",
                    mhs1, "IF304", docxML, 34));

            FileAsset txtAlgo = createSampleTxt(
                    "storage/summary/IF101/SUM-101_Cheatsheet_BigO_Sorting.txt",
                    "Cheatsheet_BigO_Sorting.txt",
                    "====================================================\n"
                            + "CHEAT SHEET KOMPLEKSITAS BIG-O & ALGORITMA SORTING\n"
                            + "Penulis: Dimas Saputra (NIM: 23051204019)\n"
                            + "====================================================\n\n"
                            + "1. O(1)       -> Akses indeks Array, Lookup HashMap\n"
                            + "2. O(log n)   -> Binary Search pada array terurut\n"
                            + "3. O(n)       -> Linear Search, iterasi satu loop\n"
                            + "4. O(n log n) -> Merge Sort (stabil), Quick Sort (rata-rata)\n"
                            + "5. O(n^2)     -> Bubble Sort, Insertion Sort (worst case)\n\n"
                            + "Tips Praktikum:\n"
                            + "Gunakan Collections.sort() di Java (TimSort) untuk performa optimal O(n log n).\n");
            repo.simpanSummaryDokumen(new SummaryDokumen(
                    "SUM-101", "Cheat Sheet Big-O Notation & Perbandingan Sorting",
                    mhs2, "IF101", txtAlgo, 27));

            FileAsset docxPBO = createSampleDocx(
                    "storage/summary/IF201/SUM-201_Catatan_Polymorphism_Abstract.docx",
                    "Catatan_Polymorphism_Abstract.docx",
                    "Catatan Praktikum: Abstract Class vs Interface di Java",
                    new String[]{
                            "Disusun oleh Alya Rahmawati (NIM: 23051204025) — Mata Kuliah PBO.",
                            "Abstract Class cocok digunakan saat beberapa subclass berbagi state (atribut) dan perilaku dasar yang sama, misalnya hierarki Dokumen -> SourceDokumen & SummaryDokumen.",
                            "Interface cocok untuk mendefinisikan kontrak kemampuan lintas hierarki class, misalnya interface Rankable atau INativeDocumentReader."
                    },
                    new String[][]{
                            {"Aspek", "Abstract Class", "Interface"},
                            {"Atribut Instance", "Boleh (non-final)", "Hanya konstanta (static final)"},
                            {"Pewarisan", "Single (extends)", "Multiple (implements)"}
                    });
            repo.simpanSummaryDokumen(new SummaryDokumen(
                    "SUM-201", "Catatan Praktikum: Abstract Class vs Interface di Java",
                    mhs3, "IF201", docxPBO, 25));

            repo.saveAll();
        } catch (IOException e) {
            throw new StorageException("Gagal membuat file seed awal: " + e.getMessage(), e);
        }
    }

    private static FileAsset createSamplePdf(String relPath, String origName, String heading, String[] lines) throws IOException {
        Path path = Paths.get(relPath);
        Files.createDirectories(path.getParent());
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA_BOLD, 15);
                cs.newLineAtOffset(50, 770);
                cs.showText(heading);
                cs.endText();

                float y = 735;
                for (String line : lines) {
                    cs.beginText();
                    cs.setFont(PDType1Font.HELVETICA, 11);
                    cs.newLineAtOffset(50, y);
                    cs.showText(line);
                    cs.endText();
                    y -= 20;
                }
            }
            doc.save(path.toFile());
        }
        return new FileAsset(origName, "PDF", relPath, Files.size(path));
    }

    private static FileAsset createSampleDocx(String relPath, String origName, String heading,
                                              String[] paragraphs, String[][] tableData) throws IOException {
        Path path = Paths.get(relPath);
        Files.createDirectories(path.getParent());
        try (XWPFDocument doc = new XWPFDocument();
             OutputStream os = Files.newOutputStream(path)) {
            XWPFParagraph h1 = doc.createParagraph();
            h1.setStyle("Heading1");
            XWPFRun runH1 = h1.createRun();
            runH1.setBold(true);
            runH1.setFontSize(16);
            runH1.setText(heading);

            for (String pText : paragraphs) {
                XWPFParagraph p = doc.createParagraph();
                XWPFRun r = p.createRun();
                r.setFontSize(12);
                r.setText(pText);
            }

            if (tableData != null && tableData.length > 0) {
                XWPFTable table = doc.createTable(tableData.length, tableData[0].length);
                for (int r = 0; r < tableData.length; r++) {
                    for (int c = 0; c < tableData[r].length; c++) {
                        table.getRow(r).getCell(c).setText(tableData[r][c]);
                    }
                }
            }
            doc.write(os);
        }
        return new FileAsset(origName, "DOCX", relPath, Files.size(path));
    }

    private static FileAsset createSampleTxt(String relPath, String origName, String content) throws IOException {
        Path path = Paths.get(relPath);
        Files.createDirectories(path.getParent());
        Files.writeString(path, content, StandardCharsets.UTF_8);
        return new FileAsset(origName, "TXT", relPath, Files.size(path));
    }

    private static FileAsset createSampleHtml(String relPath, String origName, String htmlContent) throws IOException {
        Path path = Paths.get(relPath);
        Files.createDirectories(path.getParent());
        Files.writeString(path, htmlContent, StandardCharsets.UTF_8);
        return new FileAsset(origName, "HTML", relPath, Files.size(path));
    }
}
