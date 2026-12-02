package id.ac.kuliahrepo.view;

import id.ac.kuliahrepo.controller.LoginController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Layar 1: Autentikasi & Pemilihan Peran (Dosen vs Mahasiswa) dengan Validasi Input.
 */
public class LoginFrame extends JFrame {
    private final LoginController controller;

    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtNomor = new JTextField(20);
    private final JRadioButton rbMahasiswa = new JRadioButton("Mahasiswa (Upload Summary File)", true);
    private final JRadioButton rbDosen = new JRadioButton("Dosen (Upload Source File)");
    private final JLabel lblError = new JLabel(" ");

    public LoginFrame(LoginController controller) {
        this.controller = controller;
        setTitle("KuliahRepo Desktop — Masuk Sesi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 490);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_APP);

        // Header Brand
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("KuliahRepo Desktop", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Repositori Source & Summary Kuliah (Native Java Reader)", SwingConstants.CENTER);
        subtitle.setFont(UITheme.FONT_SMALL);
        subtitle.setForeground(new Color(224, 231, 255));
        subtitle.setBorder(new EmptyBorder(6, 0, 0, 0));

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(22, 28, 22, 28));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        lblError.setForeground(UITheme.DANGER);
        lblError.setFont(UITheme.FONT_BOLD_SMALL);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 8, 0);
        formPanel.add(lblError, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(4, 0, 4, 0);
        JLabel lNama = new JLabel("Nama Lengkap");
        lNama.setFont(UITheme.FONT_SUBTITLE);
        formPanel.add(lNama, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 12, 0);
        txtNama.setPreferredSize(new Dimension(0, 36));
        formPanel.add(txtNama, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(4, 0, 4, 0);
        JLabel lNomor = new JLabel("NIM / NIDN (Hanya Angka)");
        lNomor.setFont(UITheme.FONT_SUBTITLE);
        formPanel.add(lNomor, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 12, 0);
        txtNomor.setPreferredSize(new Dimension(0, 36));
        formPanel.add(txtNomor, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(4, 0, 4, 0);
        JLabel lRole = new JLabel("Peran Pengguna");
        lRole.setFont(UITheme.FONT_SUBTITLE);
        formPanel.add(lRole, gbc);

        ButtonGroup roleGroup = new ButtonGroup();
        roleGroup.add(rbMahasiswa);
        roleGroup.add(rbDosen);
        rbMahasiswa.setBackground(Color.WHITE);
        rbDosen.setBackground(Color.WHITE);

        JPanel rolePanel = new JPanel(new GridLayout(2, 1, 0, 4));
        rolePanel.setBackground(Color.WHITE);
        rolePanel.add(rbMahasiswa);
        rolePanel.add(rbDosen);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 16, 0);
        formPanel.add(rolePanel, gbc);

        // Tombol Submit (hanya mendelegasikan ke Controller)
        JButton btnLogin = UITheme.createPrimaryButton("Masuk ke Aplikasi", UITheme.PRIMARY);
        btnLogin.setPreferredSize(new Dimension(0, 40));
        btnLogin.addActionListener(e -> {
            String role = rbDosen.isSelected() ? "Dosen" : "Mahasiswa";
            controller.handleLogin(this, txtNama.getText(), txtNomor.getText(), role);
        });

        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 10, 0);
        formPanel.add(btnLogin, gbc);

        // Tombol Akun Demo Cepat (Mahasiswa & Dosen)
        JPanel demoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        demoPanel.setBackground(Color.WHITE);

        JButton btnDemoMhs = new JButton("Demo Mahasiswa");
        btnDemoMhs.setFont(UITheme.FONT_SMALL);
        btnDemoMhs.addActionListener(e -> {
            txtNama.setText("Raka Pratama");
            txtNomor.setText("23051204011");
            rbMahasiswa.setSelected(true);
            lblError.setText(" ");
        });

        JButton btnDemoDosen = new JButton("Demo Dosen");
        btnDemoDosen.setFont(UITheme.FONT_SMALL);
        btnDemoDosen.addActionListener(e -> {
            txtNama.setText("Dr. Hendra Wijaya, M.Kom.");
            txtNomor.setText("0014088502");
            rbDosen.setSelected(true);
            lblError.setText(" ");
        });

        demoPanel.add(btnDemoMhs);
        demoPanel.add(btnDemoDosen);

        gbc.gridy = 8;
        formPanel.add(demoPanel, gbc);

        root.add(formPanel, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(btnLogin);
    }

    public void showErrorMessage(String message) {
        lblError.setText("Validasi Gagal: " + message);
    }
}
