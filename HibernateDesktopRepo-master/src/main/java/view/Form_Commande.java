package view;

import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.border.LineBorder;

import controller.ClientController;
import controller.CommandeController;
import controller.Ligne_commandeController;
import controller.ProduitController;
import dto.ClientDTO;
import dto.CommandeDTO;
import dto.ProduitDTO;
import dto.Ligne_CommandeDTO;
import exception.ClientNotFoundException;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JComboBox;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.SimpleDateFormat;
import java.util.*;

import javax.swing.JTable;
import javax.swing.JScrollPane;
import java.awt.event.ItemListener;
import java.awt.event.ItemEvent;
import javax.swing.DefaultComboBoxModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class Form_Commande extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField textField_1;  // Id client
    private JTextField textField_2;  // Nom client
    private JTextField textField_3;  // Capital
    private JTextField textField_4;  // Adresse
    private JTextField textField_5;  // Quantité
    private JTextField textField_6;  // Désignation produit
    private JTextField textField_7;  // Prix produit
    private JTextField textField_8;  // Total commande
    private JTextField txtDate;      // Date automatique (lecture seule)
    private JComboBox  comboBox;
    private JTable     table_1;

    // ── Remplir le comboBox avec les produits en stock ────────
    private void remplircombo() {
        comboBox.removeAllItems();
        comboBox.addItem("Sélectionner un produit");
        for (ProduitDTO p : new ProduitController().getAllProduit())
            comboBox.addItem(p);
    }

    // ── Réinitialiser tout le formulaire après enregistrement ─
    private void resetFormulaire() {
        // Remet la date du jour automatiquement
        txtDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        textField_1.setText("");
        textField_2.setText("");
        textField_3.setText("");
        textField_4.setText("");
        textField_5.setText("1");
        textField_6.setText("");
        textField_7.setText("");
        textField_8.setText("");
        comboBox.setSelectedIndex(0);
        ((DefaultTableModel) table_1.getModel()).setRowCount(0);
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try { new Form_Commande().setVisible(true); }
            catch (Exception e) { e.printStackTrace(); }
        });
    }

    public Form_Commande() {
        setResizable(false);

        // ── Initialiser la commande à l'ouverture ─────────────
        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) {
                new CommandeController().createCommande();
                remplircombo();
            }
        });

        setTitle("Gestion de Commandes");
        setBounds(100, 100, 764, 724);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // ── Titre ─────────────────────────────────────────────
        JLabel lblTitre = new JLabel("Nouvelle Commande");
        lblTitre.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblTitre.setBounds(241, 23, 339, 13);
        contentPane.add(lblTitre);

        // ── Date automatique (lecture seule) ──────────────────
        JLabel lblDate = new JLabel("Date Commande");
        lblDate.setBounds(39, 65, 120, 16);
        contentPane.add(lblDate);

        txtDate = new JTextField();
        txtDate.setEditable(false);                          // non modifiable
        txtDate.setBackground(new Color(230, 245, 230));    // fond vert clair
        txtDate.setForeground(new Color(0, 120, 0));        // texte vert
        txtDate.setFont(new Font("Tahoma", Font.BOLD, 12));
        txtDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date())); // date du jour
        txtDate.setBounds(163, 60, 150, 26);
        contentPane.add(txtDate);

        // ── Panel client ──────────────────────────────────────
        JPanel panelClient = new JPanel();
        panelClient.setBorder(new LineBorder(new Color(0, 0, 0)));
        panelClient.setBounds(37, 103, 676, 131);
        panelClient.setLayout(null);
        contentPane.add(panelClient);

        JLabel lblIdClient = new JLabel("Id Client");
        lblIdClient.setBounds(22, 24, 105, 13);
        panelClient.add(lblIdClient);

        textField_1 = new JTextField();
        textField_1.setBounds(122, 21, 89, 19);
        textField_1.setColumns(10);
        panelClient.add(textField_1);

        JButton btnChercher = new JButton("Chercher");
        btnChercher.setBounds(247, 20, 117, 21);
        btnChercher.addActionListener(e -> {
            if (!textField_1.getText().equals("")) {
                try {
                    ClientDTO dto = new ClientController().getClientDTO(Integer.valueOf(textField_1.getText()));
                    textField_2.setText(dto.getNom());
                    textField_3.setText(String.valueOf(dto.getCapital()));
                    textField_4.setText(dto.getAdresse());
                    new CommandeController().associerClient(dto);
                } catch (ClientNotFoundException ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "Message", 0);
                }
            } else {
                JOptionPane.showMessageDialog(null, "Merci d'indiquer un Id valide de client !", "Message", 1);
            }
        });
        panelClient.add(btnChercher);

        JLabel lblNom = new JLabel("Nom Client");
        lblNom.setBounds(22, 73, 105, 13);
        panelClient.add(lblNom);

        textField_2 = new JTextField();
        textField_2.setFont(new Font("Dialog", Font.BOLD, 14));
        textField_2.setEnabled(false);
        textField_2.setBounds(122, 67, 201, 19);
        textField_2.setColumns(10);
        panelClient.add(textField_2);

        JLabel lblCapital = new JLabel("Capital");
        lblCapital.setBounds(333, 70, 69, 13);
        panelClient.add(lblCapital);

        textField_3 = new JTextField();
        textField_3.setFont(new Font("Dialog", Font.BOLD, 14));
        textField_3.setEnabled(false);
        textField_3.setBounds(412, 67, 183, 19);
        textField_3.setColumns(10);
        panelClient.add(textField_3);

        JLabel lblAdresse = new JLabel("Adresse");
        lblAdresse.setBounds(22, 108, 89, 13);
        panelClient.add(lblAdresse);

        textField_4 = new JTextField();
        textField_4.setFont(new Font("Dialog", Font.BOLD, 14));
        textField_4.setEnabled(false);
        textField_4.setBounds(121, 105, 474, 19);
        textField_4.setColumns(10);
        panelClient.add(textField_4);

        // ── Panel produit ─────────────────────────────────────
        JPanel panelProduit = new JPanel();
        panelProduit.setBounds(39, 256, 674, 119);
        panelProduit.setLayout(null);
        contentPane.add(panelProduit);

        JLabel lblProduits = new JLabel("Produits en stock");
        lblProduits.setBounds(10, 14, 118, 13);
        panelProduit.add(lblProduits);

        comboBox = new JComboBox();
        comboBox.setModel(new DefaultComboBoxModel(new String[]{"Sélectionner un produit"}));
        comboBox.setBounds(129, 10, 438, 21);
        comboBox.addItemListener(e -> {
            if (comboBox.getSelectedItem() != comboBox.getItemAt(0)) {
                ProduitDTO dto = (ProduitDTO) comboBox.getSelectedItem();
                textField_6.setText(dto.getLibelle());
                textField_7.setText(String.valueOf(dto.getPrix()));
            } else {
                textField_6.setText("");
                textField_7.setText("");
            }
        });
        panelProduit.add(comboBox);

        JLabel lblDesignation = new JLabel("Désignation");
        lblDesignation.setBounds(10, 68, 132, 13);
        panelProduit.add(lblDesignation);

        textField_6 = new JTextField();
        textField_6.setFont(new Font("Dialog", Font.BOLD, 14));
        textField_6.setEnabled(false);
        textField_6.setBounds(83, 65, 210, 19);
        textField_6.setColumns(10);
        panelProduit.add(textField_6);

        JLabel lblPrix = new JLabel("Prix");
        lblPrix.setBounds(303, 68, 45, 13);
        panelProduit.add(lblPrix);

        textField_7 = new JTextField();
        textField_7.setFont(new Font("Dialog", Font.BOLD, 14));
        textField_7.setEnabled(false);
        textField_7.setBounds(338, 65, 96, 19);
        textField_7.setColumns(10);
        panelProduit.add(textField_7);

        JLabel lblQuantite = new JLabel("Quantité");
        lblQuantite.setBounds(444, 68, 45, 13);
        panelProduit.add(lblQuantite);

        textField_5 = new JTextField("1");
        textField_5.setHorizontalAlignment(SwingConstants.CENTER);
        textField_5.setBounds(499, 65, 64, 19);
        textField_5.setColumns(10);
        panelProduit.add(textField_5);

        JButton btnAjouter = new JButton("Ajouter");
        btnAjouter.setBounds(579, 64, 85, 21);
        btnAjouter.addActionListener(e -> {
            DefaultTableModel model = (DefaultTableModel) table_1.getModel();
            if (comboBox.getSelectedIndex() != 0) {
                ProduitDTO pdto = (ProduitDTO) comboBox.getSelectedItem();
                if (new Ligne_commandeController().exists(pdto)) {
                    JOptionPane.showMessageDialog(null, "Produit déjà ajouté à votre commande !", "Message", 1);
                } else {
                    int qt = Integer.valueOf(textField_5.getText());
                    Ligne_CommandeDTO ligne = new Ligne_commandeController().newLigne(qt, pdto);
                    if (ligne != null) {
                        Vector<Object> row = new Vector<>();
                        row.add(ligne.getProduit().getId());
                        row.add(ligne.getProduit().getLibelle());
                        row.add(ligne.getQuantite());
                        row.add(ligne.getProduit().getPrix());
                        row.add(ligne.getSous_total());
                        model.addRow(row);
                        new CommandeController().ajouterLigne(ligne);
                        textField_8.setText(String.valueOf(new CommandeController().getCommande().getTotal()));
                    } else {
                        JOptionPane.showMessageDialog(null, "Quantité insuffisante en stock !", "Attention", 0);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(null, "Vous devez sélectionner un produit !", "Message", 1);
            }
        });
        panelProduit.add(btnAjouter);

        // ── Tableau des lignes ────────────────────────────────
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBounds(40, 409, 670, 200);
        contentPane.add(scrollPane);

        table_1 = new JTable();
        Vector<String> titles = new Vector<>(List.of("Référence", "Désignation", "QTE", "Prix", "Sous Total"));
        table_1.setModel(new DefaultTableModel(new Vector<>(), titles));
        scrollPane.setViewportView(table_1);

        // ── Total commande ────────────────────────────────────
        JLabel lblTotal = new JLabel("Total Commande");
        lblTotal.setBounds(507, 619, 95, 13);
        contentPane.add(lblTotal);

        textField_8 = new JTextField();
        textField_8.setForeground(new Color(0, 0, 255));
        textField_8.setFont(new Font("Tahoma", Font.BOLD, 14));
        textField_8.setEditable(false);
        textField_8.setBounds(617, 619, 96, 19);
        textField_8.setColumns(10);
        contentPane.add(textField_8);

        // ── Bouton Enregistrer ────────────────────────────────
        JButton btnEnregistrer = new JButton("Enregistrer");
        btnEnregistrer.setBounds(605, 656, 105, 21);
        btnEnregistrer.addActionListener(e -> {
            // Validation : client sélectionné + au moins une ligne
            if (textField_2.getText().equals("") || table_1.getModel().getRowCount() == 0) {
                JOptionPane.showMessageDialog(null, "Merci de compléter les données de la commande !", "Message", 1);
            } else {
                CommandeController ctr = new CommandeController();

                // ── Date du jour directement — plus de parse ──
                Date date = new Date();
                ctr.getCommande().setDatecmd(date);

                ctr.saveCommande(ctr.getCommande());
                JOptionPane.showMessageDialog(null, "Commande enregistrée avec succès !", "Succès", 1);

                new ProduitController().decrease_stock();
                remplircombo();
                new CommandeController().initialiserCommande();
                resetFormulaire();
            }
        });
        contentPane.add(btnEnregistrer);
    }
}