package service;

import exception.FileReadException;
import model.Dosen;
import model.FileAsset;
import model.Mahasiswa;
import model.MataKuliah;
import model.SourceDokumen;
import model.SummaryDokumen;
import model.Topik;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import repository.IDocumentRepository;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

public class SeedDataInitializer {
    private final IDocumentRepository repository;

    public SeedDataInitializer(IDocumentRepository repository) {
        this.repository = repository;
    }

    public void initializeIfEmpty() throws FileReadException {
        if (!repository.isEmpty()) {
            return;
        }

        MataKuliah jarkom = new MataKuliah("IF301", "Jaringan Komputer");
        jarkom.tambahTopik(new Topik("Virtual LAN"));
        jarkom.tambahTopik(new Topik("TCP/IP & Subnetting"));

        MataKuliah pbo = new MataKuliah("IF202", "Pemrograman Berorientasi Objek");
        pbo.tambahTopik(new Topik("Polymorphism"));
        pbo.tambahTopik(new Topik("SOLID Principles"));

        MataKuliah ml = new MataKuliah("IF401", "Machine Learning");
        ml.tambahTopik(new Topik("Regresi Linear"));

        repository.addMataKuliah(jarkom);
        repository.addMataKuliah(pbo);
        repository.addMataKuliah(ml);

        Dosen dosenBudi = new Dosen("0012058801", "Dr. Budi Santoso");
        Dosen dosenSiti = new Dosen("0015088502", "Dr. Siti Rahmawati");
        Dosen dosenHendra = new Dosen("0020117903", "Prof. Hendra Wijaya");

        Mahasiswa mhsRina = new Mahasiswa("220101001", "Rina Kartika");
        Mahasiswa mhsAndi = new Mahasiswa("220101045", "Andi Pratama");
        Mahasiswa mhsDewi = new Mahasiswa("220101089", "Dewi Lestari");

        try {
            FileAsset vlanPdf = createSamplePdf(
                    "source", "IF301", "modul_virtual_lan.pdf",
                    "Modul Jaringan Komputer: Virtual LAN (VLAN)",
                    new String[]{
                            "1. Pengertian VLAN",
                            "Virtual LAN (VLAN) adalah segmentasi logis pada jaringan Layer 2",
                            "yang memisahkan broadcast domain pada satu atau beberapa switch fisik.",
                            "Standar IEEE 802.1Q digunakan untuk trunking antar switch."
                    },
                    new String[]{
                            "2. Manfaat Utama VLAN",
                            "- Keamanan: trafik antar departemen terisolasi di Layer 2.",
                            "- Efisiensi Broadcast: mengurangi trafik broadcast yang tidak perlu.",
                            "- Fleksibilitas: pengelompokan host tidak bergantung pada lokasi fisik."
                    }
            );
            SourceDokumen srcVlan = new SourceDokumen(
                    UUID.randomUUID().toString(),
                    "Modul Virtual LAN & IEEE 802.1Q",
                    dosenBudi, "IF301", "Virtual LAN", vlanPdf
            );
            srcVlan.tambahStar("MHS-220101001");
            srcVlan.tambahStar("MHS-220101045");
            srcVlan.tambahStar("MHS-220101089");
            repository.saveSource("IF301", "Virtual LAN", srcVlan);

            FileAsset vlanDocx = createSampleDocx(
                    "summary", "IF301", "rangkuman_vlan.docx",
                    "Rangkuman Virtual LAN (VLAN)",
                    "Catatan singkat konfigurasi VLAN di Cisco Switch untuk persiapan praktikum.",
                    new String[][]{
                            {"Mode Port", "Fungsi Utama"},
                            {"Access Port", "Menghubungkan end-device (PC/Laptop) ke 1 VLAN"},
                            {"Trunk Port", "Membawa trafik banyak VLAN antar switch (802.1Q)"}
                    }
            );
            SummaryDokumen sumVlan = new SummaryDokumen(
                    UUID.randomUUID().toString(),
                    "Ringkasan Access vs Trunk Port VLAN",
                    mhsRina, "IF301", "Virtual LAN", vlanDocx
            );
            sumVlan.tambahStar("MHS-220101045");
            sumVlan.tambahStar("DOSEN-0012058801");
            repository.saveSummary("IF301", "Virtual LAN", sumVlan);

            String htmlPoly = "<html><body style='font-family:SansSerif; padding:8px;'>"
                    + "<h2>Pemrograman Berorientasi Objek: Polymorphism</h2>"
                    + "<p><b>Polymorphism</b> memungkinkan satu antarmuka atau superclass "
                    + "merepresentasikan berbagai implementasi konkret pada saat runtime (<i>dynamic dispatch</i>).</p>"
                    + "<ul>"
                    + "<li><b>Method Overriding:</b> Subclass menyediakan perilaku spesifik.</li>"
                    + "<li><b>Interface Implementation:</b> Mempermudah ekstensi sesuai prinsip OCP.</li>"
                    + "</ul>"
                    + "<p><i>Contoh di KuliahRepo:</i> <code>user.canUpload(jenis)</code> dan "
                    + "<code>dokumen.formatTampilan()</code>.</p>"
                    + "</body></html>";
            FileAsset polyHtml = createTextFile("source", "IF202", "konsep_polymorphism.html", "html", htmlPoly);
            SourceDokumen srcPoly = new SourceDokumen(
                    UUID.randomUUID().toString(),
                    "Slide Konsep Runtime Polymorphism Java",
                    dosenSiti, "IF202", "Polymorphism", polyHtml
            );
            srcPoly.tambahStar("MHS-220101001");
            srcPoly.tambahStar("MHS-220101089");
            repository.saveSource("IF202", "Polymorphism", srcPoly);

            String txtPoly = "CATATAN RINGKAS POLYMORPHISM (JAVA)\n"
                    + "=====================================\n\n"
                    + "1. Hindari pengecekan if (obj instanceof ...) untuk logika bisnis.\n"
                    + "2. Deklarasikan method abstract di superclass atau interface.\n"
                    + "3. Override method tersebut di setiap subclass (misal Dosen & Mahasiswa).\n"
                    + "4. Saat dipanggil lewat referensi tipe induk, JVM otomatis menjalankan\n"
                    + "   implementasi milik objek aktualnya.\n";
            FileAsset polyTxt = createTextFile("summary", "IF202", "catatan_polymorphism.txt", "txt", txtPoly);
            SummaryDokumen sumPoly = new SummaryDokumen(
                    UUID.randomUUID().toString(),
                    "Catatan Cepat Anti-instanceof & Polymorphism",
                    mhsAndi, "IF202", "Polymorphism", polyTxt
            );
            sumPoly.tambahStar("MHS-220101001");
            sumPoly.tambahStar("MHS-220101089");
            sumPoly.tambahStar("DOSEN-0015088502");
            repository.saveSummary("IF202", "Polymorphism", sumPoly);

            String rtfMl = "{\\rtf1\\ansi\\deff0"
                    + "{\\fonttbl{\\f0 SansSerif;}}"
                    + "\\fs28\\b Pengantar Regresi Linear\\b0\\par\\par"
                    + "\\fs22 Regresi linear memodelkan hubungan linear antara variabel input (x) "
                    + "dan target numerik (y) menggunakan persamaan: y = w*x + b.\\par\\par"
                    + "Fungsi biaya (Loss Function) yang umum dipakai adalah Mean Squared Error (MSE) "
                    + "yang diminimalkan menggunakan Gradient Descent.\\par"
                    + "}";
            FileAsset mlRtf = createTextFile("source", "IF401", "pengantar_regresi_linear.rtf", "rtf", rtfMl);
            SourceDokumen srcMl = new SourceDokumen(
                    UUID.randomUUID().toString(),
                    "Handout Regresi Linear & MSE",
                    dosenHendra, "IF401", "Regresi Linear", mlRtf
            );
            srcMl.tambahStar("MHS-220101045");
            repository.saveSource("IF401", "Regresi Linear", srcMl);

            String txtMl = "RANGKUMAN REGRESI LINEAR\n"
                    + "========================\n\n"
                    + "- Tujuan: Memprediksi nilai kontinu.\n"
                    + "- Rumus: y_hat = w * x + b\n"
                    + "- Evaluasi: MSE, RMSE, dan R-Squared.\n"
                    + "- Tips: Lakukan feature scaling agar Gradient Descent lebih cepat konvergen.\n";
            FileAsset mlTxt = createTextFile("summary", "IF401", "rangkuman_regresi_linear.txt", "txt", txtMl);
            SummaryDokumen sumMl = new SummaryDokumen(
                    UUID.randomUUID().toString(),
                    "Cheatsheet Rumus Regresi Linear",
                    mhsDewi, "IF401", "Regresi Linear", mlTxt
            );
            sumMl.tambahStar("MHS-220101001");
            repository.saveSummary("IF401", "Regresi Linear", sumMl);

        } catch (IOException e) {
            throw new FileReadException("Gagal membuat file contoh awal: " + e.getMessage(), e);
        }
    }

    private FileAsset createTextFile(String subFolder, String kodeMatkul, String fileName,
                                     String ext, String content) throws IOException {
        Path dir = Paths.get("storage", subFolder, kodeMatkul);
        Files.createDirectories(dir);
        Path target = dir.resolve(fileName);
        Files.writeString(target, content, StandardCharsets.UTF_8);
        String relativePath = "storage/" + subFolder + "/" + kodeMatkul + "/" + fileName;
        return new FileAsset(fileName, ext, relativePath, Files.size(target));
    }

    private FileAsset createSamplePdf(String subFolder, String kodeMatkul, String fileName,
                                      String title, String[] page1Lines, String[] page2Lines) throws IOException {
        Path dir = Paths.get("storage", subFolder, kodeMatkul);
        Files.createDirectories(dir);
        Path target = dir.resolve(fileName);

        try (PDDocument doc = new PDDocument()) {
            writePdfPage(doc, title, page1Lines);
            writePdfPage(doc, title + " (Lanjutan)", page2Lines);
            doc.save(target.toFile());
        }

        String relativePath = "storage/" + subFolder + "/" + kodeMatkul + "/" + fileName;
        return new FileAsset(fileName, "pdf", relativePath, Files.size(target));
    }

    private void writePdfPage(PDDocument doc, String header, String[] lines) throws IOException {
        PDPage page = new PDPage();
        doc.addPage(page);
        try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
            cs.beginText();
            cs.setFont(PDType1Font.HELVETICA_BOLD, 16);
            cs.newLineAtOffset(50, 720);
            cs.showText(header);
            cs.endText();

            float y = 685;
            for (String line : lines) {
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.newLineAtOffset(50, y);
                cs.showText(line);
                cs.endText();
                y -= 22;
            }
        }
    }

    private FileAsset createSampleDocx(String subFolder, String kodeMatkul, String fileName,
                                       String heading, String intro, String[][] tableRows) throws IOException {
        Path dir = Paths.get("storage", subFolder, kodeMatkul);
        Files.createDirectories(dir);
        Path target = dir.resolve(fileName);

        try (XWPFDocument doc = new XWPFDocument();
             OutputStream out = Files.newOutputStream(target)) {
            XWPFParagraph pTitle = doc.createParagraph();
            XWPFRun rTitle = pTitle.createRun();
            rTitle.setBold(true);
            rTitle.setFontSize(16);
            rTitle.setText(heading);

            XWPFParagraph pIntro = doc.createParagraph();
            XWPFRun rIntro = pIntro.createRun();
            rIntro.setFontSize(12);
            rIntro.setText(intro);

            XWPFTable table = doc.createTable(tableRows.length, tableRows[0].length);
            for (int r = 0; r < tableRows.length; r++) {
                for (int c = 0; c < tableRows[r].length; c++) {
                    table.getRow(r).getCell(c).setText(tableRows[r][c]);
                }
            }
            doc.write(out);
        }

        String relativePath = "storage/" + subFolder + "/" + kodeMatkul + "/" + fileName;
        return new FileAsset(fileName, "docx", relativePath, Files.size(target));
    }
}
