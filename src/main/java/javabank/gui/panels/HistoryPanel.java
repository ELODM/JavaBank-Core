package javabank.gui.panels;

import javabank.domain.BankAccount;
import javabank.domain.Client;
import javabank.domain.banking.operations.TransactionRecord;
import javabank.gui.MainFrame;
import javabank.gui.utils.ComponentFactory;
import javabank.gui.utils.ThemeColors;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Panneau d'historique des transactions
 */
public class HistoryPanel extends JPanel {
    
    private MainFrame mainFrame;
    private Client client;
    
    private JTable transactionTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> accountFilter;
    private JComboBox<String> typeFilter;
    
    private NumberFormat currencyFormat;
    private SimpleDateFormat dateFormat;
    
    public HistoryPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.currencyFormat = NumberFormat.getCurrencyInstance(Locale.FRANCE);
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        initializePanel();
    }
    
    private void initializePanel() {
        setLayout(new BorderLayout());
        setBackground(ThemeColors.BACKGROUND);
        
        // Navigation latérale
        JPanel sideNav = createSideNavigation();
        add(sideNav, BorderLayout.WEST);
        
        // Contenu principal
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(ThemeColors.BACKGROUND);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        // En-tête
        JPanel headerPanel = createHeaderPanel();
        contentPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Tableau des transactions
        JPanel tablePanel = createTablePanel();
        contentPanel.add(tablePanel, BorderLayout.CENTER);
        
        add(contentPanel, BorderLayout.CENTER);
    }
    
    private JPanel createSideNavigation() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, ThemeColors.PRIMARY_DARK,
                    0, getHeight(), ThemeColors.PRIMARY
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                g2d.dispose();
            }
        };
        
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(220, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        
        // Logo
        JLabel logoLabel = new JLabel("🏦 JavaBank");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logoLabel.setForeground(ThemeColors.TEXT_LIGHT);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(logoLabel);
        
        panel.add(Box.createVerticalStrut(40));
        
        // Éléments de navigation
        String[][] navItems = {
            {"🏠", "Tableau de bord", MainFrame.DASHBOARD_PANEL},
            {"💸", "Transactions", MainFrame.TRANSACTION_PANEL},
            {"📊", "Historique", MainFrame.HISTORY_PANEL},
            {"👤", "Mon Profil", MainFrame.PROFILE_PANEL}
        };
        
        for (String[] item : navItems) {
            JPanel navButton = createNavButton(item[0], item[1], item[2]);
            panel.add(navButton);
            panel.add(Box.createVerticalStrut(5));
        }
        
        panel.add(Box.createVerticalGlue());
        
        return panel;
    }
    
    private JPanel createNavButton(String icon, String text, String panelName) {
        boolean isCurrentPanel = panelName.equals(MainFrame.HISTORY_PANEL);
        
        JPanel button = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12)) {
            private boolean hovered = false;
            
            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }
                    
                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                    
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        mainFrame.showPanel(panelName);
                    }
                });
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (isCurrentPanel || hovered) {
                    g2d.setColor(new Color(255, 255, 255, isCurrentPanel ? 50 : 30));
                    g2d.fill(new RoundRectangle2D.Float(5, 0, getWidth() - 10, getHeight(), 10, 10));
                }
                
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(200, 45));
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        iconLabel.setForeground(ThemeColors.TEXT_LIGHT);
        
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(ComponentFactory.FONT_BODY);
        textLabel.setForeground(ThemeColors.TEXT_LIGHT);
        
        button.add(iconLabel);
        button.add(textLabel);
        
        return button;
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Titre
        JLabel titleLabel = ComponentFactory.createTitleLabel("Historique des Transactions");
        panel.add(titleLabel, BorderLayout.WEST);
        
        // Filtres
        JPanel filtersPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        filtersPanel.setOpaque(false);
        
        // Filtre par compte
        JLabel accountLabel = ComponentFactory.createLabel("Compte:", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY);
        filtersPanel.add(accountLabel);
        
        accountFilter = new JComboBox<>(new String[]{"Tous les comptes"});
        accountFilter.setFont(ComponentFactory.FONT_BODY);
        accountFilter.setPreferredSize(new Dimension(180, 35));
        accountFilter.addActionListener(e -> applyFilters());
        filtersPanel.add(accountFilter);
        
        // Filtre par type
        JLabel typeLabel = ComponentFactory.createLabel("Type:", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY);
        filtersPanel.add(typeLabel);
        
        typeFilter = new JComboBox<>(new String[]{"Tous", "Dépôt", "Retrait", "Virement"});
        typeFilter.setFont(ComponentFactory.FONT_BODY);
        typeFilter.setPreferredSize(new Dimension(120, 35));
        typeFilter.addActionListener(e -> applyFilters());
        filtersPanel.add(typeFilter);
        
        // Bouton d'export
        JButton exportButton = ComponentFactory.createSecondaryButton("📥 Exporter");
        exportButton.setPreferredSize(new Dimension(120, 35));
        exportButton.addActionListener(e -> exportTransactions());
        filtersPanel.add(exportButton);
        
        panel.add(filtersPanel, BorderLayout.EAST);
        
        return panel;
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
        
        // Création du modèle de tableau
        String[] columns = {"Date", "Type", "Compte", "Montant", "Description", "Statut"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        transactionTable = new JTable(tableModel);
        transactionTable.setFont(ComponentFactory.FONT_BODY);
        transactionTable.setRowHeight(45);
        transactionTable.setShowGrid(false);
        transactionTable.setIntercellSpacing(new Dimension(0, 0));
        transactionTable.setSelectionBackground(new Color(ThemeColors.PRIMARY.getRed(), 
                                                          ThemeColors.PRIMARY.getGreen(), 
                                                          ThemeColors.PRIMARY.getBlue(), 50));
        
        // Style de l'en-tête
        JTableHeader header = transactionTable.getTableHeader();
        header.setFont(ComponentFactory.FONT_HEADER);
        header.setBackground(ThemeColors.BACKGROUND_DARK);
        header.setForeground(ThemeColors.TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(0, 50));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ThemeColors.BORDER));
        
        // Renderer personnalisé pour les cellules
        transactionTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? ThemeColors.CARD_BACKGROUND : ThemeColors.BACKGROUND);
                }
                
                // Coloration du montant
                if (column == 3 && value != null) {
                    String amountStr = value.toString();
                    if (amountStr.startsWith("+")) {
                        c.setForeground(ThemeColors.SUCCESS);
                    } else if (amountStr.startsWith("-")) {
                        c.setForeground(ThemeColors.DANGER);
                    } else {
                        c.setForeground(ThemeColors.TEXT_PRIMARY);
                    }
                } else if (column == 5 && value != null) {
                    // Coloration du statut
                    if ("Complété".equals(value)) {
                        c.setForeground(ThemeColors.SUCCESS);
                    } else if ("En attente".equals(value)) {
                        c.setForeground(ThemeColors.WARNING);
                    } else if ("Échoué".equals(value)) {
                        c.setForeground(ThemeColors.DANGER);
                    }
                } else {
                    c.setForeground(ThemeColors.TEXT_PRIMARY);
                }
                
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
                
                return c;
            }
        });
        
        // Largeurs des colonnes
        transactionTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        transactionTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        transactionTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        transactionTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        transactionTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        transactionTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(ThemeColors.CARD_BACKGROUND);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Message si pas de transactions
        JLabel emptyLabel = new JLabel("Aucune transaction à afficher");
        emptyLabel.setFont(ComponentFactory.FONT_BODY);
        emptyLabel.setForeground(ThemeColors.TEXT_SECONDARY);
        emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        return panel;
    }
    
    private void applyFilters() {
        // Implémenter la logique de filtrage
        refreshData();
    }
    
    private void exportTransactions() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Exporter les transactions");
        fileChooser.setSelectedFile(new java.io.File("transactions.csv"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                java.io.File file = fileChooser.getSelectedFile();
                java.io.PrintWriter writer = new java.io.PrintWriter(file);
                
                // En-tête
                writer.println("Date,Type,Compte,Montant,Description,Statut");
                
                // Données
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    StringBuilder line = new StringBuilder();
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        if (j > 0) line.append(",");
                        Object value = tableModel.getValueAt(i, j);
                        line.append(value != null ? "\"" + value.toString() + "\"" : "");
                    }
                    writer.println(line.toString());
                }
                
                writer.close();
                
                JOptionPane.showMessageDialog(this,
                    "Transactions exportées avec succès !",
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
    
    public void setClient(Client client) {
        this.client = client;
        refreshAccountFilter();
        refreshData();
    }
    
    private void refreshAccountFilter() {
        accountFilter.removeAllItems();
        accountFilter.addItem("Tous les comptes");
        
        if (client != null && client.getBankAccounts() != null) {
            for (BankAccount account : client.getBankAccounts().findAll()) {
                accountFilter.addItem(account.getIbanCode());
            }
        }
    }
    
    public void refreshData() {
        tableModel.setRowCount(0);
        
        if (client == null) return;
        
        // Récupérer les transactions du service
        List<TransactionRecord> transactions = mainFrame.getBankingService().getTransactionHistory(client);
        
        String selectedAccount = (String) accountFilter.getSelectedItem();
        String selectedType = (String) typeFilter.getSelectedItem();
        
        for (TransactionRecord record : transactions) {
            // Appliquer les filtres
            if (!"Tous les comptes".equals(selectedAccount) && !record.getAccountIban().equals(selectedAccount)) {
                continue;
            }
            
            if (!"Tous".equals(selectedType)) {
                String typeLabel = "";
                switch (record.getType()) {
                    case "deposit": typeLabel = "Dépôt"; break;
                    case "withdraw": typeLabel = "Retrait"; break;
                    case "transfer": typeLabel = "Virement"; break;
                }
                if (!typeLabel.equals(selectedType)) {
                    continue;
                }
            }
            
            // Ajouter la ligne
            String dateStr = dateFormat.format(record.getDate());
            String typeLabel = "";
            String amountStr = "";
            
            switch (record.getType()) {
                case "deposit":
                    typeLabel = "💰 Dépôt";
                    amountStr = "+" + currencyFormat.format(record.getAmount());
                    break;
                case "withdraw":
                    typeLabel = "💸 Retrait";
                    amountStr = "-" + currencyFormat.format(record.getAmount());
                    break;
                case "transfer":
                    typeLabel = "🔄 Virement";
                    amountStr = "-" + currencyFormat.format(record.getAmount());
                    break;
            }
            
            tableModel.addRow(new Object[]{
                dateStr,
                typeLabel,
                record.getAccountIban(),
                amountStr,
                record.getDescription(),
                record.getStatus()
            });
        }
        
        // Si pas de transactions, ajouter un message
        if (tableModel.getRowCount() == 0) {
            // Le message sera affiché via une autre méthode ou overlay
        }
    }
}













