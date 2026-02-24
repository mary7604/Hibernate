package view;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Form_Main extends JFrame {

    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Form_Main().setVisible(true));
    }

    public Form_Main() {
        setTitle("Gestion Commerciale");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 320);
        setLocationRelativeTo(null);
        setResizable(false);


        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(220, 235, 255), 0, getHeight(), Color.WHITE));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // ── Titre ────────────────────────────────────────────
        JLabel title = new JLabel("Gestion Commerciale", SwingConstants.CENTER);
        title.setFont(new Font("Georgia", Font.BOLD, 18));
        title.setForeground(new Color(20, 60, 140));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        root.add(title, BorderLayout.NORTH);

        // ── Panel boutons ────────────────────────────────────
        JPanel panel = new JPanel(new GridLayout(5, 1, 8, 8));
        panel.setOpaque(false);

        panel.add(makeButton("Tableau de Bord",      e -> new Form_Dashboard().setVisible(true),          false));
        panel.add(makeButton("Historique Commandes", e -> new Form_HistoriqueCommandes().setVisible(true), false));
        panel.add(makeButton("Gestion Clients",      e -> new Form_Client().setVisible(true),              false));
        panel.add(makeButton("Nouvelle Commande",    e -> new Form_Commande().setVisible(true),            false));
        panel.add(makeButton("Quitter",              e -> System.exit(0),                                  true));

        root.add(panel, BorderLayout.CENTER);
        setContentPane(root);
    }

    // ── Btn
    private JButton makeButton(String label, ActionListener action, boolean isQuit) {
        Color c1 = isQuit ? new Color(210, 60, 60)  : new Color(50, 120, 220);
        Color c2 = isQuit ? new Color(170, 30, 30)  : new Color(20, 80, 180);

        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, c1, 0, getHeight(), c2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth()  - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        btn.setFont(new Font("Georgia", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);
        return btn;
    }
}