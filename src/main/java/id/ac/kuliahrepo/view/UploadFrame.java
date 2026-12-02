package id.ac.kuliahrepo.view;

import id.ac.kuliahrepo.controller.UploadController;
import id.ac.kuliahrepo.exception.*;
import id.ac.kuliahrepo.model.*;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.*;
import java.io.File;
import java.util.List;

/**
 * Layar 4: Form Unggah File Asli (Drag-and-Drop + File Chooser) dengan pemisahan tegas
 * alur Source File (Dosen) vs Summary File (Mahasiswa) dan tanpa fitur Linked-to-Source maupun .md.
 */
public class UploadFrame extends JDialog {
    private final UploadController controller;

    private final JComboBox<Fakultas> cbFakultas = new JComboBox<>();
    private final JComboBox<ProgramStudi> cbProdi = new JComboBox<>();
    private final JComboBox<MataKuliah> cbMatkul = new JComboBox<>();
    private final JTextField txtJudul = new JTextField();
    private final JSpinner spPertemuan = new JSpinner(new SpinnerNumberModel(1, 1, 16, 1));
    private final JLabel lblFileStatus = new JLabel("Belum ada file dipilih (Seret file ke area ini atau klik Pilih File)", SwingConstants.CENTER);
    private final JLabel lblError = new JLabel(" ");

    private File selectedFile;

    public UploadFrame(JFrame parent, UploadController controller) {
        super(parent, true);
        this.controller = controller;

        boolean isDosen = controller.getCurrentUser().getAllowedUploadType() == DocumentType.SOURCE;
        setTitle(isDosen ? "Upload Source File (Materi Kuliah Dosen)" : "Upload Summary File (Rangkuman Mahasiswa)");
        setSize(580, 560);
        setLocationRelativeTo(parent);
        setResizable(false);

        initComponents(isDosen);
        loadFakultasData();
    }

    private void initComponents(boolean isDosen) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Header Mode Unggah
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(isDosen ? UITheme.SOURCE_GREEN : UITheme.PRIMARY);
        header.setBorder(new EmptyBorder(16, 22, 16, 22));

        JLabel title = new JLabel(isDosen
                ? "Upload Source File (Khusus Dosen)"
                : "Upload Summary File (Khusus Mahasiswa)");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel(isDosen
                ? "Disimpan ke storage/source/ dalam format asli (PDF, DOCX, TXT, RTF, HTML)"
                : "Disimpan mandiri ke storage/summary/ dalam format asli (PDF, DOCX, TXT, RTF, HTML)");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(new Color(236, 253, 245));
        sub.setBorder(new EmptyBorder(4, 0, 0, 0));

        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // Form Body
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(16, 24, 16, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        lblError.setForeground(UITheme.DANGER);
        lblError.setFont(UITheme.FONT_BOLD_SMALL);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 8, 0);
        form.add(lblError, gbc);

        // Cascading Dropdown: Fakultas -> Prodi -> Mata Kuliah
        JPanel dirGrid = new JPanel(new GridLayout(2, 3, 10, 4));
        dirGrid.setBackground(Color.WHITE);
        dirGrid.add(new JLabel("Fakultas"));
        dirGrid.add(new JLabel("Program Studi"));
        dirGrid.add(new JLabel("Mata Kuliah"));
        dirGrid.add(cbFakultas);
        dirGrid.add(cbProdi);
        dirGrid.add(cbMatkul);

        cbFakultas.addActionListener(e -> onFakultasChanged());
        cbProdi.addActionListener(e -> onProdiChanged());

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(dirGrid, gbc);

        // Judul Dokumen
        gbc.gridy = 2;
        gbc.insets = new Insets(2, 0, 4, 0);
        JLabel lJudul = new JLabel("Judul Dokumen");
        lJudul.setFont(UITheme.FONT_SUBTITLE);
        form.add(lJudul, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        txtJudul.setPreferredSize(new Dimension(0, 34));
        form.add(txtJudul, gbc);

        // Field Kondisional: Pertemuan Ke- HANYA untuk Dosen (Source File)
        if (isDosen) {
            JPanel pRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            pRow.setBackground(Color.WHITE);
            JLabel lPertemuan = new JLabel("Pertemuan Ke- (1–16):");
            lPertemuan.setFont(UITheme.FONT_SUBTITLE);
            spPertemuan.setPreferredSize(new Dimension(80, 30));
            pRow.add(lPertemuan);
            pRow.add(spPertemuan);

            gbc.gridy = 4;
            gbc.insets = new Insets(0, 0, 12, 0);
            form.add(pRow, gbc);
        }

        // Area Drag-and-Drop + Tombol File Chooser
        JPanel dropZone = new JPanel(new BorderLayout(0, 8));
        dropZone.setBackground(UITheme.BG_APP);
        dropZone.setPreferredSize(new Dimension(0, 130));
        dropZone.setBorder(new CompoundBorder(
                new LineBorder(isDosen ? UITheme.SOURCE_GREEN : UITheme.PRIMARY, 2, true),
                new EmptyBorder(16, 16, 16, 16)));

        JLabel dropHint = new JLabel("Seret & Lepas File ke Sini (Drag & Drop)", SwingConstants.CENTER);
        dropHint.setFont(new Font("SansSerif", Font.BOLD, 14));
        dropHint.setForeground(UITheme.TEXT_DARK);

        lblFileStatus.setFont(UITheme.FONT_SMALL);
        lblFileStatus.setForeground(UITheme.TEXT_MUTED);

        JButton btnBrowse = new JButton("Pilih File dari Komputer...");
        btnBrowse.addActionListener(e -> chooseFileFromDialog());
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrap.setOpaque(false);
        btnWrap.add(btnBrowse);

        dropZone.add(dropHint, BorderLayout.NORTH);
        dropZone.add(lblFileStatus, BorderLayout.CENTER);
        dropZone.add(btnWrap, BorderLayout.SOUTH);

        setupDragAndDrop(dropZone);

        gbc.gridy = 5;
        gbc.insets = new Insets(4, 0, 16, 0);
        form.add(dropZone, gbc);

        // Footer Buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setBackground(Color.WHITE);
        JButton btnBatal = new JButton("Batal");
        btnBatal.addActionListener(e -> dispose());

        JButton btnSimpan = UITheme.createPrimaryButton(
                isDosen ? "Simpan Source File" : "Simpan Summary File",
                isDosen ? UITheme.SOURCE_GREEN : UITheme.PRIMARY);
        btnSimpan.addActionListener(e -> onSubmit());

        footer.add(btnBatal);
        footer.add(btnSimpan);

        gbc.gridy = 6;
        form.add(footer, gbc);

        root.add(form, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void loadFakultasData() {
        cbFakultas.removeAllItems();
        for (Fakultas f : controller.getSemuaFakultas()) {
            cbFakultas.addItem(f);
        }
        onFakultasChanged();
    }

    private void onFakultasChanged() {
        cbProdi.removeAllItems();
        Fakultas fak = (Fakultas) cbFakultas.getSelectedItem();
        if (fak != null) {
            for (ProgramStudi p : fak.getDaftarProdi()) {
                cbProdi.addItem(p);
            }
        }
        onProdiChanged();
    }

    private void onProdiChanged() {
        cbMatkul.removeAllItems();
        ProgramStudi prodi = (ProgramStudi) cbProdi.getSelectedItem();
        if (prodi != null) {
            for (MataKuliah mk : prodi.getDaftarMatkul()) {
                cbMatkul.addItem(mk);
            }
        }
    }

    private void chooseFileFromDialog() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih File Dokumen Asli");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Dokumen Kuliah (PDF, DOCX, TXT, RTF, HTML)", "pdf", "docx", "txt", "rtf", "html", "htm"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            setSelectedFile(chooser.getSelectedFile());
        }
    }

    private void setupDragAndDrop(JPanel dropZone) {
        new DropTarget(dropZone, new DropTargetAdapter() {
            @Override
            @SuppressWarnings("unchecked")
            public void drop(DropTargetDropEvent dtde) {
                try {
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);
                    Object data = dtde.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                    if (data instanceof List<?> files && !files.isEmpty()) {
                        File droppedFile = (File) files.get(0);
                        setSelectedFile(droppedFile);
                    }
                } catch (Exception ex) {
                    lblError.setText("Gagal menerima file drag-and-drop: " + ex.getMessage());
                }
            }
        });
    }

    private void setSelectedFile(File file) {
        this.selectedFile = file;
        lblFileStatus.setForeground(UITheme.SOURCE_GREEN);
        lblFileStatus.setText("✓ File terpilih: " + file.getName() + " (" + (file.length() / 1024 + 1) + " KB)");
        if (txtJudul.getText().trim().isEmpty()) {
            String baseName = file.getName().replaceFirst("\\.[^.]+$", "");
            txtJudul.setText(baseName);
        }
        lblError.setText(" ");
    }

    private void onSubmit() {
        MataKuliah selectedMk = (MataKuliah) cbMatkul.getSelectedItem();
        String kodeMatkul = (selectedMk != null) ? selectedMk.getKodeMatkul() : "";
        int pertemuan = (Integer) spPertemuan.getValue();

        try {
            Dokumen saved = controller.handleSubmitUpload(kodeMatkul, txtJudul.getText(), pertemuan, selectedFile);
            JOptionPane.showMessageDialog(this,
                    "Berhasil menyimpan " + saved.getJenis().getDisplayName() + ":\n" + saved.getJudul(),
                    "Upload Berhasil", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (UnauthorizedActionException | ValidationException | InvalidFileFormatException | StorageException ex) {
            lblError.setText(ex.getMessage());
        }
    }
}
