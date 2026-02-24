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

public class Form_Dashboard extends JFrame {

    private JLabel lblNbCommandes, lblCA, lblClients, lblMoyenne;
    private JTable tableRecentes;
    private DefaultTableModel tableModel;

    public Form_Dashboard() {
        setTitle("Tableau de Bord");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 580);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── 4 cartes KPI ─────────────────────────────────────
        JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 10, 0));

        lblNbCommandes = new JLabel("--", JLabel.CENTER);
        lblCA          = new JLabel("--", JLabel.CENTER);
        lblClients     = new JLabel("--", JLabel.CENTER);
        lblMoyenne     = new JLabel("--", JLabel.CENTER);

        kpiPanel.add(createKpiCard("Commandes totales",        lblNbCommandes));
        kpiPanel.add(createKpiCard("Chiffre d'affaires (MAD)", lblCA));
        kpiPanel.add(createKpiCard("Clients actifs",           lblClients));
        kpiPanel.add(createKpiCard("Panier moyen (MAD)",       lblMoyenne));

        root.add(kpiPanel, BorderLayout.NORTH);

        // ── Tableau des dern commandes ───────────────────
        String[] cols = {"N° Commande", "Date", "Client", "Adresse", "Total (MAD)", "Nb Articles"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableRecentes = new JTable(tableModel);
        tableRecentes.getTableHeader().setReorderingAllowed(false);

        root.add(new JScrollPane(tableRecentes), BorderLayout.CENTER);

        // ── Bouton historique ─────────────────────────────────
        JButton btnHistorique = new JButton("Voir tout l'historique");
        btnHistorique.addActionListener(e -> new Form_HistoriqueCommandes().setVisible(true));

        JButton btnActualiser = new JButton("Actualiser");
        btnActualiser.addActionListener(e -> chargerDonnees());

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(btnActualiser);
        south.add(btnHistorique);
        root.add(south, BorderLayout.SOUTH);

        setContentPane(root);
        chargerDonnees();
    }

    private JPanel createKpiCard(String titre, JLabel valLabel) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBorder(BorderFactory.createTitledBorder(titre));

        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        card.add(valLabel, BorderLayout.CENTER);

        return card;
    }

    private void chargerDonnees() {
        try {
            CommandeController ctrl = new CommandeController();

            long nbCmd     = ctrl.getNombreCommandes();
            double ca      = ctrl.getChiffreAffaires();
            long nbClients = ctrl.getNombreClientsActifs();
            double moyenne = nbCmd > 0 ? ca / nbCmd : 0;

            lblNbCommandes.setText(String.valueOf(nbCmd));
            lblCA.setText(String.format("%.2f", ca));
            lblClients.setText(String.valueOf(nbClients));
            lblMoyenne.setText(String.format("%.2f", moyenne));

            tableModel.setRowCount(0);
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

            for (Commande c : ctrl.getCommandesRecentes(10)) {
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
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Form_Dashboard().setVisible(true));
    }
}