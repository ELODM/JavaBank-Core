package javabank.gui.panels;

import javabank.domain.Client;
import javabank.gui.MainFrame;
import javabank.gui.utils.ComponentFactory;
import javabank.gui.utils.ThemeColors;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Panneau d'administration
 */
public class AdminPanel extends JPanel {
    
    private MainFrame mainFrame;
    
    private JTable clientsTable;
    private DefaultTableModel tableModel;
    private JLabel totalClientsLabel;
    private JLabel totalBalanceLabel;
    
    private NumberFormat currencyFormat;
    
    public AdminPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.currencyFormat = NumberFormat.getCurrencyInstance(Locale.FRANCE);
        initializePanel();
    }
    
    private void initializePanel() {
        setLayout(new BorderLayout());
        setBackground(ThemeColors.BACKGROUND);
        
        // En-tête admin
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Contenu principal
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(ThemeColors.BACKGROUND);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 30, 30));
        
        // Statistiques
        JPanel statsPanel = createStatsPanel();
        contentPanel.add(statsPanel, BorderLayout.NORTH);
        
        // Tableau des clients
        JPanel tablePanel = createTablePanel();
        contentPanel.add(tablePanel, BorderLayout.CENTER);
        
        add(contentPanel, BorderLayout.CENTER);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, ThemeColors.PRIMARY_DARK,
                    getWidth(), 0, ThemeColors.PRIMARY
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                g2d.dispose();
            }
        };
        
        panel.setLayout(new BorderLayout());
        panel.setPreferredSize(new Dimension(0, 80));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        
        // Logo et titre
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftPanel.setOpaque(false);
        
        JLabel logoLabel = new JLabel("🏦");
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        leftPanel.add(logoLabel);
        
        JLabel titleLabel = new JLabel("JavaBank - Administration");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(ThemeColors.TEXT_LIGHT);
        leftPanel.add(titleLabel);
        
        panel.add(leftPanel, BorderLayout.WEST);
        
        // Bouton de déconnexion
        JButton logoutButton = new JButton("Déconnexion") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(new Color(255, 255, 255, 30));
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                
                g2d.setColor(ThemeColors.TEXT_LIGHT);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
                
                g2d.dispose();
            }
        };
        logoutButton.setFont(ComponentFactory.FONT_BUTTON);
        logoutButton.setPreferredSize(new Dimension(130, 40));
        logoutButton.setBorderPainted(false);
        logoutButton.setFocusPainted(false);
        logoutButton.setContentAreaFilled(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> mainFrame.logout());
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setOpaque(false);
        rightPanel.add(logoutButton);
        
        panel.add(rightPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Carte nombre de clients
        JPanel clientsCard = createStatCard("👥", "Clients Totaux", "0");
        totalClientsLabel = (JLabel) findComponentByName(clientsCard, "valueLabel");
        panel.add(clientsCard);
        
        // Carte solde total
        JPanel balanceCard = createStatCard("💰", "Fonds Gérés", "0 €");
        totalBalanceLabel = (JLabel) findComponentByName(balanceCard, "valueLabel");
        panel.add(balanceCard);
        
        // Carte transactions
        JPanel transactionsCard = createStatCard("📊", "Transactions/jour", "0");
        panel.add(transactionsCard);
        
        // Carte comptes actifs
        JPanel activeCard = createStatCard("✅", "Comptes Actifs", "0");
        panel.add(activeCard);
        
        return panel;
    }
    
    private JPanel createStatCard(String icon, String title, String value) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Ombre
                g2d.setColor(ThemeColors.SHADOW);
                g2d.fill(new RoundRectangle2D.Float(4, 4, getWidth() - 4, getHeight() - 4, 15, 15));
                
                // Fond
                g2d.setColor(ThemeColors.CARD_BACKGROUND);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 4, getHeight() - 4, 15, 15));
                
                g2d.dispose();
            }
        };
        
        card.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 15));
        card.setPreferredSize(new Dimension(220, 100));
        card.setOpaque(false);
        
        // Icône
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 35));
        card.add(iconLabel);
        
        // Texte
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(ComponentFactory.FONT_SMALL);
        titleLabel.setForeground(ThemeColors.TEXT_SECONDARY);
        textPanel.add(titleLabel);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(ThemeColors.TEXT_PRIMARY);
        valueLabel.setName("valueLabel");
        textPanel.add(valueLabel);
        
        card.add(textPanel);
        
        return card;
    }
    
    private Component findComponentByName(Container container, String name) {
        for (Component c : container.getComponents()) {
            if (name.equals(c.getName())) {
                return c;
            }
            if (c instanceof Container) {
                Component found = findComponentByName((Container) c, name);
                if (found != null) return found;
            }
        }
        return null;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Ombre
                g2d.setColor(ThemeColors.SHADOW);
                g2d.fill(new RoundRectangle2D.Float(4, 4, getWidth() - 4, getHeight() - 4, 20, 20));
                
                // Fond
                g2d.setColor(ThemeColors.CARD_BACKGROUND);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 4, getHeight() - 4, 20, 20));
                
                g2d.dispose();
            }
        };
        
        panel.setLayout(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // En-tête du tableau
        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        tableHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        
        JLabel tableTitle = ComponentFactory.createSubtitleLabel("Liste des Clients");
        tableHeader.add(tableTitle, BorderLayout.WEST);
        
        // Boutons d'action
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionsPanel.setOpaque(false);
        
        JButton refreshBtn = ComponentFactory.createSecondaryButton("🔄 Actualiser");
        refreshBtn.setPreferredSize(new Dimension(120, 35));
        refreshBtn.addActionListener(e -> refreshData());
        actionsPanel.add(refreshBtn);
        
        JButton exportBtn = ComponentFactory.createPrimaryButton("📥 Exporter");
        exportBtn.setPreferredSize(new Dimension(120, 35));
        exportBtn.addActionListener(e -> exportClients());
        actionsPanel.add(exportBtn);
        
        tableHeader.add(actionsPanel, BorderLayout.EAST);
        panel.add(tableHeader, BorderLayout.NORTH);
        
        // Tableau
        String[] columns = {"ID", "Nom", "Prénom", "Email", "Téléphone", "Nb Comptes", "Solde Total", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7; // Seulement la colonne actions
            }
        };
        
        clientsTable = new JTable(tableModel);
        clientsTable.setFont(ComponentFactory.FONT_BODY);
        clientsTable.setRowHeight(50);
        clientsTable.setShowGrid(false);
        clientsTable.setIntercellSpacing(new Dimension(0, 0));
        
        // Style de l'en-tête
        JTableHeader header = clientsTable.getTableHeader();
        header.setFont(ComponentFactory.FONT_HEADER);
        header.setBackground(ThemeColors.BACKGROUND_DARK);
        header.setForeground(ThemeColors.TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(0, 50));
        
        // Renderer personnalisé
        clientsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? ThemeColors.CARD_BACKGROUND : ThemeColors.BACKGROUND);
                }
                c.setForeground(ThemeColors.TEXT_PRIMARY);
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
                
                return c;
            }
        });
        
        // Colonne Actions avec boutons
        clientsTable.getColumnModel().getColumn(7).setCellRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                
                JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
                panel.setBackground(row % 2 == 0 ? ThemeColors.CARD_BACKGROUND : ThemeColors.BACKGROUND);
                
                JButton viewBtn = new JButton("👁");
                viewBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
                viewBtn.setPreferredSize(new Dimension(35, 30));
                viewBtn.setToolTipText("Voir détails");
                panel.add(viewBtn);
                
                JButton deleteBtn = new JButton("🗑");
                deleteBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
                deleteBtn.setPreferredSize(new Dimension(35, 30));
                deleteBtn.setToolTipText("Supprimer");
                deleteBtn.setForeground(ThemeColors.DANGER);
                panel.add(deleteBtn);
                
                return panel;
            }
        });
        
        // Ajouter un listener pour les clics sur les boutons d'action
        clientsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = clientsTable.rowAtPoint(e.getPoint());
                int col = clientsTable.columnAtPoint(e.getPoint());
                
                if (col == 7 && row >= 0) {
                    // Déterminer quel bouton a été cliqué
                    Rectangle cellRect = clientsTable.getCellRect(row, col, true);
                    int relativeX = e.getX() - cellRect.x;
                    
                    if (relativeX < cellRect.width / 2) {
                        // Bouton Voir
                        showClientDetails(row);
                    } else {
                        // Bouton Supprimer
                        deleteClient(row);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(clientsTable);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(ThemeColors.CARD_BACKGROUND);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void showClientDetails(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) return;
        
        Long clientId = (Long) tableModel.getValueAt(row, 0);
        String firstName = (String) tableModel.getValueAt(row, 2);
        String lastName = (String) tableModel.getValueAt(row, 1);
        String email = (String) tableModel.getValueAt(row, 3);
        String phone = (String) tableModel.getValueAt(row, 4);
        
        String message = String.format(
            "ID: %d\nNom: %s %s\nEmail: %s\nTéléphone: %s",
            clientId, firstName, lastName, email, phone
        );
        
        JOptionPane.showMessageDialog(this, message, "Détails du Client", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void deleteClient(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) return;
        
        Long clientId = (Long) tableModel.getValueAt(row, 0);
        String name = tableModel.getValueAt(row, 2) + " " + tableModel.getValueAt(row, 1);
        
        int result = JOptionPane.showConfirmDialog(
            this,
            "Êtes-vous sûr de vouloir supprimer le client " + name + " ?",
            "Confirmation de suppression",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (result == JOptionPane.YES_OPTION) {
            if (mainFrame.getAuthService().deleteClient(clientId)) {
                refreshData();
                JOptionPane.showMessageDialog(this, "Client supprimé avec succès", "Succès", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Erreur lors de la suppression", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void exportClients() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Exporter les clients");
        fileChooser.setSelectedFile(new java.io.File("clients.csv"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.File file = fileChooser.getSelectedFile();
                java.io.PrintWriter writer = new java.io.PrintWriter(file);
                
                // En-tête
                writer.println("ID,Nom,Prénom,Email,Téléphone,Nb Comptes,Solde Total");
                
                // Données
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    StringBuilder line = new StringBuilder();
                    for (int j = 0; j < tableModel.getColumnCount() - 1; j++) {
                        if (j > 0) line.append(",");
                        Object value = tableModel.getValueAt(i, j);
                        line.append(value != null ? "\"" + value.toString() + "\"" : "");
                    }
                    writer.println(line.toString());
                }
                
                writer.close();
                
                JOptionPane.showMessageDialog(this,
                    "Clients exportés avec succès !",
                    "Export",
                    JOptionPane.INFORMATION_MESSAGE);
                    
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Erreur lors de l'export: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public void refreshData() {
        tableModel.setRowCount(0);
        
        List<Client> clients = mainFrame.getAuthService().getAllClients();
        
        double totalBalance = 0;
        int totalAccounts = 0;
        
        for (Client client : clients) {
            double clientBalance = 0;
            int numAccounts = 0;
            
            if (client.getBankAccounts() != null) {
                for (var account : client.getBankAccounts().findAll()) {
                    clientBalance += account.getBalance();
                    numAccounts++;
                }
            }
            
            totalBalance += clientBalance;
            totalAccounts += numAccounts;
            
            tableModel.addRow(new Object[]{
                client.getId(),
                client.getLastName(),
                client.getFirstName(),
                client.getEmail(),
                client.getTelephoneNumber(),
                numAccounts,
                currencyFormat.format(clientBalance),
                "" // Actions column
            });
        }
        
        // Mettre à jour les statistiques
        if (totalClientsLabel != null) {
            totalClientsLabel.setText(String.valueOf(clients.size()));
        }
        if (totalBalanceLabel != null) {
            totalBalanceLabel.setText(currencyFormat.format(totalBalance));
        }
    }
}













