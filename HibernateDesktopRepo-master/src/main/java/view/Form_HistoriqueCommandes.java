package view;

import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import bo.Commande;
import bo.Ligne_Commande;
import controller.CommandeController;

public class Form_HistoriqueCommandes extends JFrame {

    private JTextField txtRecherche;
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel lblResultat;
    private DefaultTableModel detailModel;
    private JLabel lblTotalDetail;

    public Form_HistoriqueCommandes() {
        setTitle("Historique des Commandes");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── Barre de recherche ────────────────────────────────
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchBar.add(new JLabel("Rechercher par nom client :"));

        txtRecherche = new JTextField(20);
        searchBar.add(txtRecherche);

        JButton btnSearch = new JButton("Rechercher");
        btnSearch.addActionListener(e -> rechercherCommandes());
        searchBar.add(btnSearch);

        JButton btnReset = new JButton("Afficher tout");
        btnReset.addActionListener(e -> { txtRecherche.setText(""); chargerTout(); });
        searchBar.add(btnReset);

        lblResultat = new JLabel("");
        searchBar.add(lblResultat);

        txtRecherche.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) rechercherCommandes();
            }
        });

        root.add(searchBar, BorderLayout.NORTH);

        // ── Tableau principal des commandes ───────────────────
        String[] cols = {"N° Cmd", "Date", "Client", "Adresse", "Total (MAD)", "Nb Articles"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.getTableHeader().setReorderingAllowed(false);
        table.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) afficherDetail();
        });

        // ── Tableau  des lignes ──────────────────────
        String[] detailCols = {"Reference", "Designation", "Qte", "Prix unitaire (MAD)", "Sous-Total (MAD)"};
        detailModel = new DefaultTableModel(detailCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tableDetail = new JTable(detailModel);
        tableDetail.getTableHeader().setReorderingAllowed(false);

        // ── Label total du détail ─────────────────────────────
        lblTotalDetail = new JLabel("Total : --");
        JPanel detailSouth = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        detailSouth.add(lblTotalDetail);

        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBorder(BorderFactory.createTitledBorder("Detail de la commande selectionnee"));
        detailPanel.add(new JScrollPane(tableDetail), BorderLayout.CENTER);
        detailPanel.add(detailSouth, BorderLayout.SOUTH);

        // ── SplitPane haut/bas ────────────────────────────────
        JSplitPane split = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            new JScrollPane(table),
            detailPanel
        );
        split.setDividerLocation(300);

        root.add(split, BorderLayout.CENTER);
        setContentPane(root);

        chargerTout();
    }

    private void chargerTout() {
        List<Commande> liste = new CommandeController().getAllCommandes();
        remplirTable(liste);
        lblResultat.setText(liste.size() + " commande(s)");
    }

    private void rechercherCommandes() {
        String terme = txtRecherche.getText().trim();
        List<Commande> liste = terme.isEmpty()
            ? new CommandeController().getAllCommandes()
            : new CommandeController().rechercherParNomClient(terme);
        remplirTable(liste);
        lblResultat.setText(liste.size() + " resultat(s)");
    }

    private void remplirTable(List<Commande> liste) {
        tableModel.setRowCount(0);
        detailModel.setRowCount(0);
        lblTotalDetail.setText("Total : --");
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        for (Commande c : liste) {
            double total = 0;
            int nbArt = 0;
            if (c.getLignes() != null) {
                for (Ligne_Commande l : c.getLignes()) {
                    if (l.getProduit() != null)
                        total += l.getQuantite() * l.getProduit().getPrix();
                    nbArt += l.getQuantite();
                }
            }
            tableModel.addRow(new Object[]{
                c.getIdcmd(),
                c.getDatecmd() != null ? sdf.format(c.getDatecmd()) : "--",
                c.getClient() != null ? c.getClient().getNom() : "--",
                c.getClient() != null ? c.getClient().getAdresse() : "--",
                String.format("%.2f", total),
                nbArt
            });
        }
        table.putClientProperty("commandes", liste);
    }

    @SuppressWarnings("unchecked")
    private void afficherDetail() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        List<Commande> liste = (List<Commande>) table.getClientProperty("commandes");
        if (liste == null || row >= liste.size()) return;

        Commande c = liste.get(row);
        detailModel.setRowCount(0);
        double total = 0;

        if (c.getLignes() != null) {
            for (Ligne_Commande l : c.getLignes()) {
                if (l.getProduit() == null) continue;
                double st = l.getQuantite() * l.getProduit().getPrix();
                total += st;
                detailModel.addRow(new Object[]{
                    l.getProduit().getId(),
                    l.getProduit().getLibelle(),
                    l.getQuantite(),
                    String.format("%.2f", l.getProduit().getPrix()),
                    String.format("%.2f", st)
                });
            }
        }
        lblTotalDetail.setText(String.format("Total : %.2f MAD", total));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Form_HistoriqueCommandes().setVisible(true));
    }
}