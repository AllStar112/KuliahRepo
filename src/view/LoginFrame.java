package view;

import controller.LoginController;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final LoginController controller;
    private final JTextField namaField;
    private final JTextField nomorIndukField;
    private final JRadioButton dosenRadio;
    private final JRadioButton mahasiswaRadio;

    public LoginFrame(LoginController controller) {
        super("KuliahRepo Desktop - Login");
        this.controller = controller;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(430, 310);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel titleLabel = new JLabel("KuliahRepo - Informatika");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        root.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("Nama Lengkap"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        namaField = new JTextField(20);
        formPanel.add(namaField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("NIM / NIDN"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        nomorIndukField = new JTextField(20);
        formPanel.add(nomorIndukField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("Peran"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        dosenRadio = new JRadioButton("Dosen");
        mahasiswaRadio = new JRadioButton("Mahasiswa", true);
        ButtonGroup roleGroup = new ButtonGroup();
        roleGroup.add(dosenRadio);
        roleGroup.add(mahasiswaRadio);
        rolePanel.add(dosenRadio);
        rolePanel.add(mahasiswaRadio);
        formPanel.add(rolePanel, gbc);

        root.add(formPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        JPanel demoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton demoDosenBtn = new JButton("Demo Dosen");
        JButton demoMhsBtn = new JButton("Demo Mahasiswa");
        demoPanel.add(demoDosenBtn);
        demoPanel.add(demoMhsBtn);

        JButton loginButton = new JButton("Masuk");
        getRootPane().setDefaultButton(loginButton);

        bottomPanel.add(demoPanel, BorderLayout.WEST);
        bottomPanel.add(loginButton, BorderLayout.EAST);
        root.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(root);

        demoDosenBtn.addActionListener(e -> {
            namaField.setText("Dr. Budi Santoso");
            nomorIndukField.setText("0012058801");
            dosenRadio.setSelected(true);
        });

        demoMhsBtn.addActionListener(e -> {
            namaField.setText("Rina Kartika");
            nomorIndukField.setText("220101001");
            mahasiswaRadio.setSelected(true);
        });

        loginButton.addActionListener(e -> {
            String role = dosenRadio.isSelected() ? "Dosen" : "Mahasiswa";
            controller.handleLogin(
                    namaField.getText(),
                    nomorIndukField.getText(),
                    role,
                    this
            );
        });
    }
}
