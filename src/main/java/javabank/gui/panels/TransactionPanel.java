package javabank.gui.panels;

import javabank.domain.BankAccount;
import javabank.domain.Client;
import javabank.gui.MainFrame;
import javabank.gui.utils.ComponentFactory;
import javabank.gui.utils.ThemeColors;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Panneau des transactions (dépôt, retrait, virement)
 */
public class TransactionPanel extends JPanel {
    
    private MainFrame mainFrame;
    private Client client;
    
    private JComboBox<String> accountSelector;
    private JTextField amountField;
    private JTextField recipientField;
    private JTextArea descriptionArea;
    private JLabel statusLabel;
    
    private JPanel transactionTypePanel;
    private String selectedTransactionType = "deposit";
    
    private NumberFormat currencyFormat;
    private List<BankAccount> accounts;
    
    public TransactionPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.currencyFormat = NumberFormat.getCurrencyInstance(Locale.FRANCE);
        this.accounts = new ArrayList<>();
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
        
        // Titre
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel titleLabel = ComponentFactory.createTitleLabel("Transactions");
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        JButton backButton = ComponentFactory.createSecondaryButton("← Retour");
        backButton.setPreferredSize(new Dimension(120, 40));
        backButton.addActionListener(e -> mainFrame.showPanel(MainFrame.DASHBOARD_PANEL));
        headerPanel.add(backButton, BorderLayout.EAST);
        
        contentPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Centre - Formulaire de transaction
        JPanel centerPanel = createTransactionForm();
        JScrollPane scrollPane = new JScrollPane(centerPanel);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getViewport().setBackground(ThemeColors.BACKGROUND);
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        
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
        boolean isCurrentPanel = panelName.equals(MainFrame.TRANSACTION_PANEL);
        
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
    
    private JPanel createTransactionForm() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));
        
        // Types de transaction
        transactionTypePanel = createTransactionTypeSelector();
        panel.add(transactionTypePanel);
        
        panel.add(Box.createVerticalStrut(30));
        
        // Carte du formulaire
        JPanel formCard = createFormCard();
        panel.add(formCard);
        
        return panel;
    }
    
    private JPanel createTransactionTypeSelector() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        
        String[][] types = {
            {"💰", "Dépôt", "deposit"},
            {"💸", "Retrait", "withdraw"},
            {"🔄", "Virement", "transfer"}
        };
        
        for (String[] type : types) {
            JPanel typeButton = createTypeButton(type[0], type[1], type[2]);
            panel.add(typeButton);
        }
        
        return panel;
    }
    
    private JPanel createTypeButton(String icon, String text, String type) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                boolean isSelected = type.equals(selectedTransactionType);
                
                // Ombre
                g2d.setColor(ThemeColors.SHADOW);
                g2d.fill(new RoundRectangle2D.Float(4, 4, getWidth() - 4, getHeight() - 4, 15, 15));
                
                // Fond
                if (isSelected) {
                    g2d.setColor(ThemeColors.PRIMARY);
                } else {
                    g2d.setColor(ThemeColors.CARD_BACKGROUND);
                }
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 4, getHeight() - 4, 15, 15));
                
                // Bordure si sélectionné
                if (isSelected) {
                    g2d.setColor(ThemeColors.ACCENT);
                    g2d.setStroke(new BasicStroke(3));
                    g2d.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 6, getHeight() - 6, 15, 15));
                }
                
                g2d.dispose();
            }
        };
        
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(160, 100));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setOpaque(false);
        
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedTransactionType = type;
                transactionTypePanel.repaint();
                updateFormForTransactionType();
                // Repaint all type buttons
                for (Component c : transactionTypePanel.getComponents()) {
                    c.repaint();
                }
            }
        });
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        card.add(iconLabel, gbc);
        
        gbc.insets = new Insets(10, 0, 0, 0);
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(ComponentFactory.FONT_HEADER);
        card.add(textLabel, gbc);
        
        return card;
    }
    
    private JPanel createFormCard() {
        JPanel card = new JPanel() {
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
        
        card.setLayout(new GridBagLayout());
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        card.setMaximumSize(new Dimension(600, 500));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        
        // Sélection du compte
        gbc.anchor = GridBagConstraints.WEST;
        card.add(ComponentFactory.createLabel("Compte source", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY), gbc);
        
        gbc.insets = new Insets(5, 0, 15, 0);
        accountSelector = new JComboBox<>();
        accountSelector.setFont(ComponentFactory.FONT_BODY);
        accountSelector.setPreferredSize(new Dimension(400, 45));
        card.add(accountSelector, gbc);
        
        // Champ destinataire (pour virement)
        gbc.insets = new Insets(5, 0, 5, 0);
        JLabel recipientLabel = ComponentFactory.createLabel("IBAN Destinataire", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY);
        recipientLabel.setName("recipientLabel");
        card.add(recipientLabel, gbc);
        
        gbc.insets = new Insets(5, 0, 15, 0);
        recipientField = ComponentFactory.createTextField("FR76 XXXX XXXX XXXX XXXX XXXX XXX");
        recipientField.setName("recipientField");
        card.add(recipientField, gbc);
        
        // Montant
        gbc.insets = new Insets(5, 0, 5, 0);
        card.add(ComponentFactory.createLabel("Montant (€)", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY), gbc);
        
        gbc.insets = new Insets(5, 0, 15, 0);
        amountField = ComponentFactory.createTextField("0.00");
        card.add(amountField, gbc);
        
        // Description
        gbc.insets = new Insets(5, 0, 5, 0);
        card.add(ComponentFactory.createLabel("Description (optionnel)", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY), gbc);
        
        gbc.insets = new Insets(5, 0, 15, 0);
        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setFont(ComponentFactory.FONT_BODY);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ThemeColors.BORDER, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        descScrollPane.setPreferredSize(new Dimension(400, 80));
        card.add(descScrollPane, gbc);
        
        // Message de statut
        statusLabel = ComponentFactory.createLabel("", ComponentFactory.FONT_BODY, ThemeColors.TEXT_SECONDARY);
        gbc.insets = new Insets(10, 0, 10, 0);
        card.add(statusLabel, gbc);
        
        // Bouton de validation
        gbc.insets = new Insets(20, 0, 0, 0);
        gbc.anchor = GridBagConstraints.CENTER;
        JButton submitButton = ComponentFactory.createPrimaryButton("Valider la transaction");
        submitButton.setPreferredSize(new Dimension(250, 50));
        submitButton.addActionListener(e -> performTransaction());
        card.add(submitButton, gbc);
        
        // Masquer le champ destinataire par défaut
        updateFormForTransactionType();
        
        return card;
    }
    
    private void updateFormForTransactionType() {
        boolean isTransfer = "transfer".equals(selectedTransactionType);
        
        // Trouver et mettre à jour les composants du destinataire
        Container parent = recipientField.getParent();
        if (parent != null) {
            for (Component c : parent.getComponents()) {
                if (c instanceof JLabel && "recipientLabel".equals(c.getName())) {
                    c.setVisible(isTransfer);
                }
                if (c == recipientField) {
                    c.setVisible(isTransfer);
                }
            }
        }
        recipientField.setVisible(isTransfer);
        
        // Chercher le label associé
        if (recipientField.getParent() != null) {
            for (Component c : recipientField.getParent().getComponents()) {
                if (c instanceof JLabel) {
                    JLabel label = (JLabel) c;
                    if ("recipientLabel".equals(label.getName())) {
                        label.setVisible(isTransfer);
                    }
                }
            }
        }
    }
    
    private void performTransaction() {
        if (client == null || accounts.isEmpty()) {
            showStatus("Aucun compte disponible", false);
            return;
        }
        
        try {
            double amount = Double.parseDouble(amountField.getText().replace(",", "."));
            if (amount <= 0) {
                showStatus("Le montant doit être positif", false);
                return;
            }
            
            int selectedIndex = accountSelector.getSelectedIndex();
            if (selectedIndex < 0 || selectedIndex >= accounts.size()) {
                showStatus("Veuillez sélectionner un compte", false);
                return;
            }
            
            BankAccount account = accounts.get(selectedIndex);
            String description = descriptionArea.getText().trim();
            
            boolean success = false;
            String message = "";
            
            switch (selectedTransactionType) {
                case "deposit":
                    success = mainFrame.getBankingService().deposit(account, amount, description);
                    message = success ? "Dépôt effectué avec succès !" : "Échec du dépôt";
                    break;
                    
                case "withdraw":
                    if (account.getBalance() < amount) {
                        showStatus("Solde insuffisant", false);
                        return;
                    }
                    success = mainFrame.getBankingService().withdraw(account, amount, description);
                    message = success ? "Retrait effectué avec succès !" : "Échec du retrait";
                    break;
                    
                case "transfer":
                    String recipientIban = recipientField.getText().trim().replaceAll("\\s+", "");
                    if (recipientIban.isEmpty()) {
                        showStatus("Veuillez entrer l'IBAN du destinataire", false);
                        return;
                    }
                    if (account.getBalance() < amount) {
                        showStatus("Solde insuffisant", false);
                        return;
                    }
                    success = mainFrame.getBankingService().transfer(account, recipientIban, amount, description);
                    message = success ? "Virement effectué avec succès !" : "Échec du virement (IBAN invalide ?)";
                    break;
            }
            
            showStatus(message, success);
            
            if (success) {
                // Réinitialiser le formulaire
                amountField.setText("");
                descriptionArea.setText("");
                recipientField.setText("");
                
                // Rafraîchir les données
                mainFrame.refreshCurrentClient();
                refreshAccountSelector();
            }
            
        } catch (NumberFormatException e) {
            showStatus("Montant invalide", false);
        }
    }
    
    private void showStatus(String message, boolean success) {
        statusLabel.setText(message);
        statusLabel.setForeground(success ? ThemeColors.SUCCESS : ThemeColors.DANGER);
    }
    
    public void setClient(Client client) {
        this.client = client;
        refreshAccountSelector();
    }
    
    private void refreshAccountSelector() {
        accountSelector.removeAllItems();
        accounts.clear();
        
        if (client != null && client.getBankAccounts() != null) {
            for (BankAccount account : client.getBankAccounts().findAll()) {
                accounts.add(account);
                String displayText = account.getIbanCode() + " - " + currencyFormat.format(account.getBalance());
                accountSelector.addItem(displayText);
            }
        }
        
        if (accounts.isEmpty()) {
            accountSelector.addItem("Aucun compte disponible");
        }
    }
}













