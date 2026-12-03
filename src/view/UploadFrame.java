package view;

import controller.UploadController;
import model.JenisDokumen;
import model.MataKuliah;
import model.Topik;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.TransferHandler;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.util.List;

public class UploadFrame extends JDialog {
    private static final long serialVersionUID = 1L;

    private final UploadController controller;
    private final JComboBox<MataKuliah> matkulCombo;
    private final JComboBox<String> topikCombo;
    private final JTextField judulField;
    private final JLabel selectedFileLabel;
    private File selectedFile;

    public UploadFrame(JFrame owner, UploadController controller, Runnable onSuccess) {
        super(owner, "Upload Dokumen Kuliah", true);
        this.controller = controller;

        setSize(520, 390);
        setResizable(false);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JenisDokumen allowedJenis = controller.getAllowedUploadJenis();
        JLabel kategoriLabel = new JLabel("Kategori Unggahan: " + allowedJenis.getLabel());
        kategoriLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        root.add(kategoriLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.28;
        formPanel.add(new JLabel("Mata Kuliah"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        matkulCombo = new JComboBox<>();
        for (MataKuliah mk : controller.getAllMataKuliah()) {
            matkulCombo.addItem(mk);
        }
        formPanel.add(matkulCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.28;
        formPanel.add(new JLabel("Topik"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        topikCombo = new JComboBox<>();
        topikCombo.setEditable(true);
        formPanel.add(topikCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.28;
        formPanel.add(new JLabel("Judul Dokumen"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        judulField = new JTextField(22);
        formPanel.add(judulField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;

        JPanel dropZone = new JPanel(new BorderLayout(6, 6));
        dropZone.setPreferredSize(new Dimension(440, 105));
        dropZone.setBorder(BorderFactory.createDashedBorder(Color.GRAY, 4, 4));
        dropZone.setBackground(new Color(248, 249, 251));

        selectedFileLabel = new JLabel(
                "Tarik & lepas file di sini (.pdf, .docx, .txt, .rtf, .html) atau klik Pilih File",
                SwingConstants.CENTER
        );
        JButton browseBtn = new JButton("Pilih File...");
        JPanel browseWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        browseWrap.setOpaque(false);
        browseWrap.add(browseBtn);

        dropZone.add(selectedFileLabel, BorderLayout.CENTER);
        dropZone.add(browseWrap, BorderLayout.SOUTH);
        dropZone.setTransferHandler(createFileDropHandler());
        formPanel.add(dropZone, gbc);

        root.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton cancelBtn = new JButton("Batal");
        JButton submitBtn = new JButton("Simpan Dokumen");
        buttonPanel.add(cancelBtn);
        buttonPanel.add(submitBtn);
        root.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(root);

        refreshTopikOptions();
        matkulCombo.addActionListener(e -> refreshTopikOptions());
        browseBtn.addActionListener(e -> chooseFile());
        cancelBtn.addActionListener(e -> dispose());

        submitBtn.addActionListener(e -> {
            MataKuliah selectedMk = (MataKuliah) matkulCombo.getSelectedItem();
            String kodeMatkul = selectedMk == null ? "" : selectedMk.getKodeMatkul();
            Object editorVal = topikCombo.getEditor().getItem();
            String namaTopik = editorVal == null ? "" : editorVal.toString();

            controller.handleUpload(
                    kodeMatkul,
                    namaTopik,
                    judulField.getText(),
                    selectedFile,
                    this,
                    onSuccess
            );
        });
    }

    private void refreshTopikOptions() {
        topikCombo.removeAllItems();
        MataKuliah mk = (MataKuliah) matkulCombo.getSelectedItem();
        if (mk != null) {
            for (Topik t : controller.getTopikByMataKuliah(mk.getKodeMatkul())) {
                topikCombo.addItem(t.getNamaTopik());
            }
        }
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Dokumen Kuliah");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Dokumen Didukung (*.pdf, *.docx, *.txt, *.rtf, *.html)",
                "pdf", "docx", "txt", "rtf", "html", "htm"
        ));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            setSelectedFile(chooser.getSelectedFile());
        }
    }

    private void setSelectedFile(File file) {
        this.selectedFile = file;
        selectedFileLabel.setText("File dipilih: " + file.getName());
    }

    private TransferHandler createFileDropHandler() {
        return new TransferHandler() {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }

            @Override
            @SuppressWarnings("unchecked")
            public boolean importData(TransferSupport support) {
                if (!canImport(support)) {
                    return false;
                }
                try {
                    List<File> files = (List<File>) support.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);
                    if (files != null && !files.isEmpty()) {
                        setSelectedFile(files.get(0));
                        return true;
                    }
                } catch (Exception ignored) {
                    return false;
                }
                return false;
            }
        };
    }
}
