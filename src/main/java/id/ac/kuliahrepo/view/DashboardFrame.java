package id.ac.kuliahrepo.view;

import id.ac.kuliahrepo.controller.DashboardController;
import id.ac.kuliahrepo.model.*;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.util.List;

/**
 * Layar 2: Dashboard Utama dengan Pemisahan Tegas antara Source File & Summary File,
 * Tree Direktori Akademik, Pencarian Real-Time, dan Leaderboard Terpisah.
 */
public class DashboardFrame extends JFrame {
    private final DashboardController controller;

    private JTree directoryTree;
    private JLabel lblBreadcrumb;
    private JTextField txtSearch;
    private JPanel sourceListPanel;
    private JPanel summaryListPanel;
    private JTabbedPane centerTabs;
    private JPanel lbSourcePanel;
    private JPanel lbSummaryPanel;
    private JLabel lblLeaderboardSubtitle;
    private JLabel lblStatusFooter;

    public DashboardFrame(DashboardController controller) {
        this.controller = controller;
        setTitle("KuliahRepo Desktop — Dashboard Repositori");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 760);
        setMinimumSize(new Dimension(1024, 650));
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG_APP);

        root.add(buildTopHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(12, 12));
        body.setBackground(UITheme.BG_APP);
        body.setBorder(new EmptyBorder(14, 16, 10, 16));

        body.add(buildBannerAndSearchBar(), BorderLayout.NORTH);
        body.add(buildMainThreeColumns(), BorderLayout.CENTER);

        root.add(body, BorderLayout.CENTER);

        // Status Bar Toast di bagian bawah
        lblStatusFooter = new JLabel("Siap digunakan.");
        lblStatusFooter.setFont(UITheme.FONT_SMALL);
        lblStatusFooter.setForeground(UITheme.TEXT_MUTED);
        lblStatusFooter.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_LIGHT),
                new EmptyBorder(6, 16, 6, 16)));
        lblStatusFooter.setOpaque(true);
        lblStatusFooter.setBackground(Color.WHITE);
        root.add(lblStatusFooter, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildTopHeader() {
        User user = controller.getCurrentUser();
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_LIGHT),
                new EmptyBorder(10, 18, 10, 18)));

        // Brand Kiri
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandPanel.setBackground(Color.WHITE);
        JLabel logo = UITheme.createBadge("KR", UITheme.PRIMARY, Color.WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 16));
        JLabel title = new JLabel("KuliahRepo Desktop");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(UITheme.TEXT_DARK);
        brandPanel.add(logo);
        brandPanel.add(title);

        // Info User & Tombol Aksi Kanan
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setBackground(Color.WHITE);

        boolean isDosen = user.getAllowedUploadType() == DocumentType.SOURCE;
        String uploadBtnText = isDosen ? "+ Upload Source File" : "+ Upload Summary File";
        Color uploadBtnColor = isDosen ? UITheme.SOURCE_GREEN : UITheme.PRIMARY;

        JButton btnUpload = UITheme.createPrimaryButton(uploadBtnText, uploadBtnColor);
        btnUpload.addActionListener(e -> controller.handleOpenUpload());

        JLabel lblUser = new JLabel(user.getNama() + " (" + user.getRole() + " • " + user.getNomorIdentitas() + ")");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblUser.setForeground(UITheme.TEXT_DARK);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setForeground(UITheme.DANGER);
        btnLogout.addActionListener(e -> controller.handleLogout());

        rightPanel.add(btnUpload);
        rightPanel.add(Box.createHorizontalStrut(6));
        rightPanel.add(lblUser);
        rightPanel.add(btnLogout);

        header.add(brandPanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel buildBannerAndSearchBar() {
        User user = controller.getCurrentUser();
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        // Banner Polimorfik Hak Akses
        boolean isDosen = user.getAllowedUploadType() == DocumentType.SOURCE;
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(isDosen ? UITheme.SOURCE_LIGHT : UITheme.PRIMARY_LIGHT);
        banner.setBorder(new CompoundBorder(
                new LineBorder(isDosen ? new Color(167, 243, 208) : new Color(199, 210, 254), 1, true),
                new EmptyBorder(10, 14, 10, 14)));
        JLabel lblHakAkses = new JLabel("Status Sesi: " + user.getHakAkses());
        lblHakAkses.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblHakAkses.setForeground(isDosen ? new Color(6, 78, 59) : new Color(49, 46, 129));
        banner.add(lblHakAkses, BorderLayout.CENTER);

        // Search & Breadcrumb Bar
        JPanel filterCard = new JPanel(new BorderLayout(12, 0));
        filterCard.setBackground(Color.WHITE);
        filterCard.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_LIGHT, 1, true),
                new EmptyBorder(10, 14, 10, 14)));

        JPanel breadPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        breadPanel.setBackground(Color.WHITE);
        JLabel lblDirTitle = new JLabel("Direktori Aktif:");
        lblDirTitle.setFont(UITheme.FONT_BOLD_SMALL);
        lblDirTitle.setForeground(UITheme.TEXT_MUTED);
        lblBreadcrumb = new JLabel("Semua Fakultas");
        lblBreadcrumb.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblBreadcrumb.setForeground(UITheme.PRIMARY);
        JButton btnReset = new JButton("Reset");
        btnReset.setFont(UITheme.FONT_SMALL);
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            directoryTree.setSelectionRow(0);
            controller.onDirectorySelected("ALL", null, "Semua Fakultas");
        });
        breadPanel.add(lblDirTitle);
        breadPanel.add(lblBreadcrumb);
        breadPanel.add(btnReset);

        JPanel searchPanel = new JPanel(new BorderLayout(6, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setPreferredSize(new Dimension(340, 32));
        JLabel lblSearch = new JLabel("Cari:");
        lblSearch.setFont(UITheme.FONT_BOLD_SMALL);
        txtSearch = new JTextField();
        txtSearch.putClientProperty("JTextField.placeholderText", "Cari judul, penulis, format (PDF/DOCX), matkul...");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { controller.onSearchChanged(txtSearch.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { controller.onSearchChanged(txtSearch.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { controller.onSearchChanged(txtSearch.getText()); }
        });
        searchPanel.add(lblSearch, BorderLayout.WEST);
        searchPanel.add(txtSearch, BorderLayout.CENTER);

        filterCard.add(breadPanel, BorderLayout.WEST);
        filterCard.add(searchPanel, BorderLayout.EAST);

        panel.add(banner, BorderLayout.NORTH);
        panel.add(filterCard, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildMainThreeColumns() {
        JPanel grid = new JPanel(new BorderLayout(12, 0));
        grid.setOpaque(false);

        // KOLOM KIRI: Direktori Akademik (JTree)
        JPanel leftCard = new JPanel(new BorderLayout(0, 8));
        leftCard.setPreferredSize(new Dimension(255, 0));
        leftCard.setBackground(Color.WHITE);
        leftCard.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_LIGHT, 1, true),
                new EmptyBorder(12, 12, 12, 12)));

        JLabel leftTitle = new JLabel("Direktori Akademik");
        leftTitle.setFont(UITheme.FONT_SUBTITLE);
        JLabel leftSub = new JLabel("Fakultas → Prodi → Mata Kuliah");
        leftSub.setFont(UITheme.FONT_SMALL);
        leftSub.setForeground(UITheme.TEXT_MUTED);
        JPanel leftHeader = new JPanel(new GridLayout(2, 1));
        leftHeader.setBackground(Color.WHITE);
        leftHeader.add(leftTitle);
        leftHeader.add(leftSub);

        directoryTree = new JTree();
        directoryTree.setFont(UITheme.FONT_BODY);
        directoryTree.setRowHeight(24);
        directoryTree.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) directoryTree.getLastSelectedPathComponent();
            if (node == null) return;
            Object userObj = node.getUserObject();
            if (userObj instanceof TreeFilterNode filterNode) {
                controller.onDirectorySelected(filterNode.level, filterNode.targetId, filterNode.fullLabel);
            }
        });

        leftCard.add(leftHeader, BorderLayout.NORTH);
        leftCard.add(new JScrollPane(directoryTree), BorderLayout.CENTER);

        // KOLOM TENGAH: Tab Terpisah Source File vs Summary File
        centerTabs = new JTabbedPane();
        centerTabs.setFont(new Font("SansSerif", Font.BOLD, 13));

        sourceListPanel = new JPanel();
        sourceListPanel.setLayout(new BoxLayout(sourceListPanel, BoxLayout.Y_AXIS));
        sourceListPanel.setBackground(UITheme.BG_APP);
        sourceListPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        summaryListPanel = new JPanel();
        summaryListPanel.setLayout(new BoxLayout(summaryListPanel, BoxLayout.Y_AXIS));
        summaryListPanel.setBackground(UITheme.BG_APP);
        summaryListPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane srcScroll = new JScrollPane(sourceListPanel);
        srcScroll.getVerticalScrollBar().setUnitIncrement(16);
        srcScroll.setBorder(null);

        JScrollPane sumScroll = new JScrollPane(summaryListPanel);
        sumScroll.getVerticalScrollBar().setUnitIncrement(16);
        sumScroll.setBorder(null);

        centerTabs.addTab("Source File (Materi Dosen)", srcScroll);
        centerTabs.addTab("Summary File (Rangkuman Mahasiswa)", sumScroll);

        // KOLOM KANAN: Top Leaderboard Terpisah (Source vs Summary)
        JPanel rightCard = new JPanel(new BorderLayout(0, 8));
        rightCard.setPreferredSize(new Dimension(295, 0));
        rightCard.setBackground(Color.WHITE);
        rightCard.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_LIGHT, 1, true),
                new EmptyBorder(12, 12, 12, 12)));

        JPanel lbHeader = new JPanel(new GridLayout(2, 1));
        lbHeader.setBackground(Color.WHITE);
        JLabel lbTitle = new JLabel("★ Top Leaderboard Terpisah");
        lbTitle.setFont(UITheme.FONT_SUBTITLE);
        lbTitle.setForeground(UITheme.AMBER);
        lblLeaderboardSubtitle = new JLabel("Cabang: Semua Fakultas");
        lblLeaderboardSubtitle.setFont(UITheme.FONT_SMALL);
        lblLeaderboardSubtitle.setForeground(UITheme.TEXT_MUTED);
        lbHeader.add(lbTitle);
        lbHeader.add(lblLeaderboardSubtitle);

        JTabbedPane lbTabs = new JTabbedPane();
        lbTabs.setFont(UITheme.FONT_BOLD_SMALL);

        lbSourcePanel = new JPanel();
        lbSourcePanel.setLayout(new BoxLayout(lbSourcePanel, BoxLayout.Y_AXIS));
        lbSourcePanel.setBackground(Color.WHITE);

        lbSummaryPanel = new JPanel();
        lbSummaryPanel.setLayout(new BoxLayout(lbSummaryPanel, BoxLayout.Y_AXIS));
        lbSummaryPanel.setBackground(Color.WHITE);

        lbTabs.addTab("Top Source", new JScrollPane(lbSourcePanel));
        lbTabs.addTab("Top Summary", new JScrollPane(lbSummaryPanel));

        rightCard.add(lbHeader, BorderLayout.NORTH);
        rightCard.add(lbTabs, BorderLayout.CENTER);

        grid.add(leftCard, BorderLayout.WEST);
        grid.add(centerTabs, BorderLayout.CENTER);
        grid.add(rightCard, BorderLayout.EAST);
        return grid;
    }

    public void renderDirectoryTree(List<Fakultas> fakultasList) {
        int totalDocs = fakultasList.stream()
                .flatMap(f -> f.getDaftarProdi().stream())
                .flatMap(p -> p.getDaftarMatkul().stream())
                .mapToInt(MataKuliah::getTotalDokumen)
                .sum();

        DefaultMutableTreeNode root = new DefaultMutableTreeNode(
                new TreeFilterNode("ALL", null, "Semua Fakultas (" + totalDocs + ")", "Semua Fakultas"));

        for (Fakultas fak : fakultasList) {
            DefaultMutableTreeNode fakNode = new DefaultMutableTreeNode(
                    new TreeFilterNode("FAKULTAS", fak.getFakultasId(), fak.getNamaFakultas(), fak.getNamaFakultas()));
            for (ProgramStudi prodi : fak.getDaftarProdi()) {
                String prodiPath = fak.getNamaFakultas() + " > " + prodi.getNamaProdi();
                DefaultMutableTreeNode prodiNode = new DefaultMutableTreeNode(
                        new TreeFilterNode("PRODI", prodi.getProdiId(), prodi.getNamaProdi(), prodiPath));
                for (MataKuliah mk : prodi.getDaftarMatkul()) {
                    String mkPath = prodiPath + " > " + mk.getNamaMatkul();
                    String mkDisplay = mk.getNamaMatkul() + " (" + mk.getTotalDokumen() + ")";
                    prodiNode.add(new DefaultMutableTreeNode(
                            new TreeFilterNode("MATKUL", mk.getKodeMatkul(), mkDisplay, mkPath)));
                }
                fakNode.add(prodiNode);
            }
            root.add(fakNode);
        }

        directoryTree.setModel(new DefaultTreeModel(root));
        for (int i = 0; i < directoryTree.getRowCount(); i++) {
            directoryTree.expandRow(i);
        }
    }

    public void updateBreadcrumb(String label) {
        lblBreadcrumb.setText(label);
    }

    public void renderSourceList(List<SourceDokumen> sources) {
        centerTabs.setTitleAt(0, "Source File — Materi Dosen (" + sources.size() + ")");
        renderDocumentCards(sourceListPanel, sources, "Belum ada Source File pada direktori/pencarian ini.");
    }

    public void renderSummaryList(List<SummaryDokumen> summaries) {
        centerTabs.setTitleAt(1, "Summary File — Rangkuman Mahasiswa (" + summaries.size() + ")");
        renderDocumentCards(summaryListPanel, summaries, "Belum ada Summary File pada direktori/pencarian ini.");
    }

    private void renderDocumentCards(JPanel container, List<? extends Dokumen> docs, String emptyMessage) {
        container.removeAll();
        if (docs.isEmpty()) {
            JLabel empty = new JLabel(emptyMessage, SwingConstants.CENTER);
            empty.setFont(UITheme.FONT_BODY);
            empty.setForeground(UITheme.TEXT_MUTED);
            empty.setBorder(new EmptyBorder(32, 16, 32, 16));
            container.add(empty);
        } else {
            for (Dokumen doc : docs) {
                container.add(createDocumentCard(doc));
                container.add(Box.createVerticalStrut(10));
            }
        }
        container.revalidate();
        container.repaint();
    }

    private JPanel createDocumentCard(Dokumen doc) {
        boolean isSource = (doc.getJenis() == DocumentType.SOURCE);
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));
        card.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_LIGHT, 1, true),
                new EmptyBorder(12, 14, 12, 14)));

        // Top badges
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        topRow.setBackground(Color.WHITE);
        if (doc instanceof SourceDokumen src) {
            topRow.add(UITheme.createBadge("SOURCE • Pertemuan " + src.getPertemuanKe(),
                    UITheme.SOURCE_LIGHT, UITheme.SOURCE_GREEN));
        } else {
            topRow.add(UITheme.createBadge("SUMMARY • Rangkuman Mandiri",
                    UITheme.PRIMARY_LIGHT, UITheme.PRIMARY));
        }
        topRow.add(UITheme.createBadge("[" + doc.getFileAsset().getExtension() + "] " + doc.getFileAsset().getFormattedSize(),
                new Color(241, 245, 249), UITheme.TEXT_DARK));

        // Middle Info
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 0, 2));
        infoPanel.setBackground(Color.WHITE);

        JLabel lblMatkul = new JLabel(controller.getHierarchyLabel(doc.getKodeMatkul()));
        lblMatkul.setFont(UITheme.FONT_SMALL);
        lblMatkul.setForeground(UITheme.TEXT_MUTED);

        JLabel lblTitle = new JLabel(doc.getJudul());
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTitle.setForeground(UITheme.TEXT_DARK);

        JLabel lblAuthor = new JLabel("Oleh: " + doc.getPenulis().getNama() + " (" + doc.getPenulis().getRole()
                + ")  •  File: " + doc.getFileAsset().getOriginalFileName());
        lblAuthor.setFont(UITheme.FONT_SMALL);
        lblAuthor.setForeground(UITheme.TEXT_MUTED);

        infoPanel.add(lblMatkul);
        infoPanel.add(lblTitle);
        infoPanel.add(lblAuthor);

        // Bottom Actions
        JPanel actionRow = new JPanel(new BorderLayout());
        actionRow.setBackground(Color.WHITE);
        actionRow.setBorder(new EmptyBorder(4, 0, 0, 0));

        JButton btnStar = new JButton("★ " + doc.getSkorPopularitas() + " Star");
        btnStar.setBackground(UITheme.AMBER_LIGHT);
        btnStar.setForeground(UITheme.AMBER);
        btnStar.setFont(UITheme.FONT_BOLD_SMALL);
        btnStar.addActionListener(e -> controller.handleQuickStar(doc.getDocId()));

        JButton btnOpen = UITheme.createPrimaryButton("Buka Dokumen Asli",
                isSource ? UITheme.SOURCE_GREEN : UITheme.PRIMARY);
        btnOpen.addActionListener(e -> controller.handleOpenReader(doc.getDocId()));

        actionRow.add(btnStar, BorderLayout.WEST);
        actionRow.add(btnOpen, BorderLayout.EAST);

        card.add(topRow, BorderLayout.NORTH);
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(actionRow, BorderLayout.SOUTH);
        return card;
    }

    public void renderLeaderboards(List<SourceDokumen> topSources, List<SummaryDokumen> topSummaries, String scopeLabel) {
        lblLeaderboardSubtitle.setText("Cabang: " + scopeLabel);
        fillLeaderboardPanel(lbSourcePanel, topSources);
        fillLeaderboardPanel(lbSummaryPanel, topSummaries);
    }

    private void fillLeaderboardPanel(JPanel panel, List<? extends Dokumen> docs) {
        panel.removeAll();
        panel.setBorder(new EmptyBorder(8, 6, 8, 6));
        if (docs.isEmpty()) {
            JLabel lbl = new JLabel("Belum ada data peringkat.");
            lbl.setFont(UITheme.FONT_SMALL);
            lbl.setForeground(UITheme.TEXT_MUTED);
            panel.add(lbl);
        } else {
            for (int i = 0; i < docs.size(); i++) {
                Dokumen d = docs.get(i);
                JPanel row = new JPanel(new BorderLayout(8, 0));
                row.setBackground(new Color(248, 250, 252));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
                row.setBorder(new CompoundBorder(
                        new LineBorder(UITheme.BORDER_LIGHT, 1, true),
                        new EmptyBorder(6, 8, 6, 8)));

                JLabel rank = UITheme.createBadge("#" + (i + 1),
                        i == 0 ? UITheme.AMBER_LIGHT : new Color(226, 232, 240),
                        i == 0 ? UITheme.AMBER : UITheme.TEXT_DARK);

                JPanel textBox = new JPanel(new GridLayout(2, 1));
                textBox.setOpaque(false);
                JLabel title = new JLabel(d.getJudul());
                title.setFont(UITheme.FONT_BOLD_SMALL);
                JLabel meta = new JLabel(d.getKodeMatkul() + " • " + d.getPenulis().getNama());
                meta.setFont(new Font("SansSerif", Font.PLAIN, 10));
                meta.setForeground(UITheme.TEXT_MUTED);
                textBox.add(title);
                textBox.add(meta);

                JLabel star = new JLabel("★ " + d.getSkorPopularitas());
                star.setFont(UITheme.FONT_BOLD_SMALL);
                star.setForeground(UITheme.AMBER);

                row.add(rank, BorderLayout.WEST);
                row.add(textBox, BorderLayout.CENTER);
                row.add(star, BorderLayout.EAST);
                row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                row.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent e) {
                        controller.handleOpenReader(d.getDocId());
                    }
                });

                panel.add(row);
                panel.add(Box.createVerticalStrut(6));
            }
        }
        panel.revalidate();
        panel.repaint();
    }

    public void showInfoToast(String msg) {
        lblStatusFooter.setForeground(UITheme.SOURCE_GREEN);
        lblStatusFooter.setText("✓ " + msg);
    }

    public void showErrorDialog(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    private record TreeFilterNode(String level, String targetId, String displayText, String fullLabel) {
        @Override
        public String toString() {
            return displayText;
        }
    }
}
