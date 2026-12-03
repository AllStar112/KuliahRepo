package view;

import controller.DashboardController;
import model.Dokumen;
import model.MataKuliah;
import model.SourceDokumen;
import model.SummaryDokumen;
import model.Topik;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class DashboardFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final String STAR_CHAR = "\u2605";

    private final DashboardController controller;

    private final JTextField searchField;
    private final JTree repoTree;
    private final DefaultTableModel sourceTableModel;
    private final DefaultTableModel summaryTableModel;
    private final JTable sourceTable;
    private final JTable summaryTable;

    private final DefaultListModel<LeaderboardItem> topSourceListModel;
    private final DefaultListModel<LeaderboardItem> topSummaryListModel;
    private final JLabel scopeLabel;

    private List<SourceDokumen> displayedSources = new ArrayList<>();
    private List<SummaryDokumen> displayedSummaries = new ArrayList<>();

    private String selectedKodeMatkul = null;
    private String selectedTopik = null;

    public DashboardFrame(DashboardController controller) {
        super("KuliahRepo Desktop - Informatika");
        this.controller = controller;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1160, 680);
        setMinimumSize(new Dimension(920, 560));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));

        // TOP BAR (tanpa banner selamat datang & tanpa banner status sesi)
        JPanel topBar = new JPanel(new BorderLayout(10, 6));
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(4, 4, 8, 4)
        ));

        JLabel titleLabel = new JLabel("KuliahRepo - Informatika");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        searchField = new JTextField(24);
        searchField.putClientProperty("JTextField.placeholderText", "Cari judul, topik, penulis...");
        JButton searchBtn = new JButton("Cari");
        JButton resetBtn = new JButton("Reset");
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton uploadBtn = new JButton("+ Upload");
        JLabel userInfoLabel = new JLabel(controller.getCurrentUser().toString());
        userInfoLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        JButton logoutBtn = new JButton("Logout");
        rightActions.add(uploadBtn);
        rightActions.add(userInfoLabel);
        rightActions.add(logoutBtn);

        topBar.add(titleLabel, BorderLayout.WEST);
        topBar.add(searchPanel, BorderLayout.CENTER);
        topBar.add(rightActions, BorderLayout.EAST);

        // LEFT PANEL: JTree (Informatika -> Mata Kuliah -> Topik)
        repoTree = new JTree();
        repoTree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
        JScrollPane treeScroll = new JScrollPane(repoTree);
        treeScroll.setBorder(BorderFactory.createTitledBorder("Direktori Informatika"));
        treeScroll.setPreferredSize(new Dimension(245, 500));

        // CENTER PANEL: JTabbedPane (Source Files vs Summary Files)
        String[] columns = {"Judul Dokumen", "Topik", "Penulis", "Format", STAR_CHAR + " Star"};
        sourceTableModel = createReadOnlyTableModel(columns);
        summaryTableModel = createReadOnlyTableModel(columns);

        sourceTable = createDocumentTable(sourceTableModel);
        summaryTable = createDocumentTable(summaryTableModel);

        JPanel sourceTab = buildTableTab(sourceTable, () -> openSelectedFromTable(sourceTable, displayedSources));
        JPanel summaryTab = buildTableTab(summaryTable, () -> openSelectedFromTable(summaryTable, displayedSummaries));

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Source Files (Dosen)", sourceTab);
        tabbedPane.addTab("Summary Files (Mahasiswa)", summaryTab);

        JPanel centerWrapper = new JPanel(new BorderLayout(6, 6));
        scopeLabel = new JLabel("Cakupan: Informatika (Semua Mata Kuliah)");
        scopeLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        scopeLabel.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        centerWrapper.add(scopeLabel, BorderLayout.NORTH);
        centerWrapper.add(tabbedPane, BorderLayout.CENTER);

        // RIGHT PANEL: Leaderboard (Top Source vs Top Summary)
        topSourceListModel = new DefaultListModel<>();
        topSummaryListModel = new DefaultListModel<>();

        JList<LeaderboardItem> topSourceList = createLeaderboardList(topSourceListModel);
        JList<LeaderboardItem> topSummaryList = createLeaderboardList(topSummaryListModel);

        JPanel leaderboardPanel = new JPanel(new GridLayout(2, 1, 8, 8));
        leaderboardPanel.setPreferredSize(new Dimension(260, 500));

        JScrollPane topSourceScroll = new JScrollPane(topSourceList);
        topSourceScroll.setBorder(BorderFactory.createTitledBorder("Top Source (" + STAR_CHAR + ")"));

        JScrollPane topSummaryScroll = new JScrollPane(topSummaryList);
        topSummaryScroll.setBorder(BorderFactory.createTitledBorder("Top Summary (" + STAR_CHAR + ")"));

        leaderboardPanel.add(topSourceScroll);
        leaderboardPanel.add(topSummaryScroll);

        JSplitPane centerRightSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, centerWrapper, leaderboardPanel);
        centerRightSplit.setResizeWeight(0.74);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, treeScroll, centerRightSplit);
        mainSplit.setResizeWeight(0.22);

        root.add(topBar, BorderLayout.NORTH);
        root.add(mainSplit, BorderLayout.CENTER);
        setContentPane(root);

        searchBtn.addActionListener(e -> refreshContent());
        searchField.addActionListener(e -> refreshContent());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            refreshContent();
        });
        uploadBtn.addActionListener(e -> controller.openUploadDialog(this));
        logoutBtn.addActionListener(e -> controller.handleLogout(this));

        repoTree.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) repoTree.getLastSelectedPathComponent();
            if (node == null) {
                return;
            }
            TreeNodeData data = (TreeNodeData) node.getUserObject();
            selectedKodeMatkul = data.kodeMatkul;
            selectedTopik = data.namaTopik;
            scopeLabel.setText("Cakupan: " + data.scopeDescription);
            refreshContent();
        });

        refreshAll();
    }

    public void refreshAll() {
        rebuildTree();
        refreshContent();
    }

    public void refreshContent() {
        String keyword = searchField.getText();
        displayedSources = controller.getSourceDocuments(selectedKodeMatkul, selectedTopik, keyword);
        displayedSummaries = controller.getSummaryDocuments(selectedKodeMatkul, selectedTopik, keyword);

        populateTable(sourceTableModel, displayedSources);
        populateTable(summaryTableModel, displayedSummaries);

        populateLeaderboard(topSourceListModel, controller.getTopSourceLeaderboard(selectedKodeMatkul, selectedTopik));
        populateLeaderboard(topSummaryListModel, controller.getTopSummaryLeaderboard(selectedKodeMatkul, selectedTopik));
    }

    private void rebuildTree() {
        DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode(
                new TreeNodeData("Informatika", null, null, "Informatika (Semua Mata Kuliah)")
        );

        for (MataKuliah mk : controller.getAllMataKuliah()) {
            DefaultMutableTreeNode mkNode = new DefaultMutableTreeNode(
                    new TreeNodeData(mk.toString(), mk.getKodeMatkul(), null, "Informatika > " + mk.toString())
            );
            for (Topik t : mk.getDaftarTopik()) {
                DefaultMutableTreeNode topikNode = new DefaultMutableTreeNode(
                        new TreeNodeData(t.getNamaTopik(), mk.getKodeMatkul(), t.getNamaTopik(),
                                "Informatika > " + mk.getNamaMatkul() + " > " + t.getNamaTopik())
                );
                mkNode.add(topikNode);
            }
            rootNode.add(mkNode);
        }

        repoTree.setModel(new DefaultTreeModel(rootNode));
        for (int i = 0; i < repoTree.getRowCount(); i++) {
            repoTree.expandRow(i);
        }
    }

    private DefaultTableModel createReadOnlyTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createDocumentTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(1).setPreferredWidth(115);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(60);
        table.getColumnModel().getColumn(4).setPreferredWidth(65);
        return table;
    }

    private JPanel buildTableTab(JTable table, Runnable onOpenAction) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        JButton openBtn = new JButton("Buka Dokumen");
        footer.add(openBtn);
        panel.add(footer, BorderLayout.SOUTH);

        openBtn.addActionListener(e -> onOpenAction.run());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    onOpenAction.run();
                }
            }
        });
        return panel;
    }

    private JList<LeaderboardItem> createLeaderboardList(DefaultListModel<LeaderboardItem> model) {
        JList<LeaderboardItem> list = new JList<>(model);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    LeaderboardItem item = list.getSelectedValue();
                    if (item != null) {
                        controller.openDocument(item.docId, DashboardFrame.this);
                    }
                }
            }
        });
        return list;
    }

    private void openSelectedFromTable(JTable table, List<? extends Dokumen> docs) {
        int row = table.getSelectedRow();
        if (row >= 0 && row < docs.size()) {
            controller.openDocument(docs.get(row).getDocId(), this);
        }
    }

    private void populateTable(DefaultTableModel model, List<? extends Dokumen> docs) {
        model.setRowCount(0);
        for (Dokumen d : docs) {
            model.addRow(new Object[]{
                    d.getJudul(),
                    d.getNamaTopik(),
                    d.getPenulis().getNama(),
                    "." + d.getFileAsset().getExtension().toUpperCase(),
                    STAR_CHAR + " " + d.getSkorPopularitas()
            });
        }
    }

    private void populateLeaderboard(DefaultListModel<LeaderboardItem> model, List<? extends Dokumen> docs) {
        model.clear();
        int rank = 1;
        for (Dokumen d : docs) {
            String label = rank + ". [" + STAR_CHAR + " " + d.getSkorPopularitas() + "] " + d.getJudul();
            model.addElement(new LeaderboardItem(d.getDocId(), label));
            rank++;
        }
    }

    private static class TreeNodeData {
        final String label;
        final String kodeMatkul;
        final String namaTopik;
        final String scopeDescription;

        TreeNodeData(String label, String kodeMatkul, String namaTopik, String scopeDescription) {
            this.label = label;
            this.kodeMatkul = kodeMatkul;
            this.namaTopik = namaTopik;
            this.scopeDescription = scopeDescription;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static class LeaderboardItem {
        final String docId;
        final String display;

        LeaderboardItem(String docId, String display) {
            this.docId = docId;
            this.display = display;
        }

        @Override
        public String toString() {
            return display;
        }
    }
}
