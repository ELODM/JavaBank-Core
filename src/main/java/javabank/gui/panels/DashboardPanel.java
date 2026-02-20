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
import java.util.Locale;

/**
 * Panneau principal du tableau de bord client
 * Affiche le solde, les comptes et les actions rapides
 */
public class DashboardPanel extends JPanel {
    
    private MainFrame mainFrame;
    private Client client;
    
    private JPanel contentPanel;
    private JLabel welcomeLabel;
    private JLabel balanceLabel;
    private JPanel accountsPanel;
    private JPanel sideNav;
    
    private NumberFormat currencyFormat;
    
    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.currencyFormat = NumberFormat.getCurrencyInstance(Locale.FRANCE);
        initializePanel();
    }
    
    private void initializePanel() {
        setLayout(new BorderLayout());
        setBackground(ThemeColors.BACKGROUND);
        
        // Navigation latérale
        sideNav = createSideNavigation();
        add(sideNav, BorderLayout.WEST);
        
        // Contenu principal
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(ThemeColors.BACKGROUND);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // En-tête
        JPanel headerPanel = createHeaderPanel();
        contentPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Centre - Cartes de compte et actions
        JPanel centerPanel = createCenterPanel();
        JScrollPane scrollPane = new JScrollPane(centerPanel);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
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
        
        // Bouton de déconnexion
        JPanel logoutButton = createLogoutButton();
        panel.add(logoutButton);
        
        return panel;
    }
    
    private JPanel createNavButton(String icon, String text, String panelName) {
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
                
                if (hovered) {
                    g2d.setColor(new Color(255, 255, 255, 30));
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
    
    private JPanel createLogoutButton() {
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
                        int result = JOptionPane.showConfirmDialog(
                            mainFrame,
                            "Êtes-vous sûr de vouloir vous déconnecter ?",
                            "Déconnexion",
                            JOptionPane.YES_NO_OPTION
                        );
                        if (result == JOptionPane.YES_OPTION) {
                            mainFrame.logout();
                        }
                    }
                });
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (hovered) {
                    g2d.setColor(new Color(220, 53, 69, 100));
                } else {
                    g2d.setColor(new Color(220, 53, 69, 60));
                }
                g2d.fill(new RoundRectangle2D.Float(5, 0, getWidth() - 10, getHeight(), 10, 10));
                
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(200, 45));
        
        JLabel iconLabel = new JLabel("🚪");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        iconLabel.setForeground(ThemeColors.TEXT_LIGHT);
        
        JLabel textLabel = new JLabel("Déconnexion");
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
        
        // Message de bienvenue
        welcomeLabel = new JLabel("Bienvenue !");
        welcomeLabel.setFont(ComponentFactory.FONT_TITLE);
        welcomeLabel.setForeground(ThemeColors.TEXT_PRIMARY);
        panel.add(welcomeLabel, BorderLayout.WEST);
        
        // Date
        JLabel dateLabel = new JLabel(java.time.LocalDate.now().format(
            java.time.format.DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy", Locale.FRANCE)
        ));
        dateLabel.setFont(ComponentFactory.FONT_BODY);
        dateLabel.setForeground(ThemeColors.TEXT_SECONDARY);
        panel.add(dateLabel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        
        // Carte de solde total
        JPanel balanceCard = createBalanceCard();
        panel.add(balanceCard);
        
        panel.add(Box.createVerticalStrut(20));
        
        // Actions rapides
        JPanel actionsPanel = createQuickActionsPanel();
        panel.add(actionsPanel);
        
        panel.add(Box.createVerticalStrut(20));
        
        // Liste des comptes
        accountsPanel = createAccountsPanel();
        panel.add(accountsPanel);
        
        return panel;
    }
    
    private JPanel createBalanceCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Dégradé
                GradientPaint gradient = new GradientPaint(
                    0, 0, ThemeColors.PRIMARY,
                    getWidth(), getHeight(), ThemeColors.PRIMARY_LIGHT
                );
                g2d.setPaint(gradient);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                
                // Motif décoratif
                g2d.setColor(new Color(255, 255, 255, 15));
                g2d.fillOval(getWidth() - 150, -50, 200, 200);
                g2d.fillOval(getWidth() - 100, getHeight() - 100, 150, 150);
                
                g2d.dispose();
            }
        };
        
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(0, 180));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        card.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.WEST;
        
        JLabel titleLabel = new JLabel("Solde Total");
        titleLabel.setFont(ComponentFactory.FONT_BODY);
        titleLabel.setForeground(new Color(255, 255, 255, 200));
        card.add(titleLabel, gbc);
        
        gbc.insets = new Insets(10, 0, 0, 0);
        balanceLabel = new JLabel(currencyFormat.format(0));
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        balanceLabel.setForeground(ThemeColors.TEXT_LIGHT);
        card.add(balanceLabel, gbc);
        
        gbc.insets = new Insets(15, 0, 0, 0);
        JLabel infoLabel = new JLabel("💳 Tous comptes confondus");
        infoLabel.setFont(ComponentFactory.FONT_SMALL);
        infoLabel.setForeground(new Color(255, 255, 255, 180));
        card.add(infoLabel, gbc);
        
        return card;
    }
    
    private JPanel createQuickActionsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        
        // Actions rapides
        String[][] actions = {
            {"💰", "Dépôt", "deposit"},
            {"💸", "Retrait", "withdraw"},
            {"🔄", "Virement", "transfer"},
            {"📊", "Historique", "history"}
        };
        
        for (String[] action : actions) {
            JPanel actionCard = createActionCard(action[0], action[1], action[2]);
            panel.add(actionCard);
        }
        
        return panel;
    }
    
    private JPanel createActionCard(String icon, String text, String actionType) {
        JPanel card = new JPanel() {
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
                        handleAction(actionType);
                    }
                });
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Ombre
                g2d.setColor(ThemeColors.SHADOW);
                g2d.fill(new RoundRectangle2D.Float(4, 4, getWidth() - 4, getHeight() - 4, 15, 15));
                
                // Fond
                if (hovered) {
                    g2d.setColor(ThemeColors.BACKGROUND_DARK);
                } else {
                    g2d.setColor(ThemeColors.CARD_BACKGROUND);
                }
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 4, getHeight() - 4, 15, 15));
                
                g2d.dispose();
            }
        };
        
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(140, 90));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        card.add(iconLabel, gbc);
        
        gbc.insets = new Insets(8, 0, 0, 0);
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(ComponentFactory.FONT_SMALL);
        textLabel.setForeground(ThemeColors.TEXT_PRIMARY);
        card.add(textLabel, gbc);
        
        return card;
    }
    
    private void handleAction(String actionType) {
        switch (actionType) {
            case "deposit":
            case "withdraw":
            case "transfer":
                mainFrame.showPanel(MainFrame.TRANSACTION_PANEL);
                break;
            case "history":
                mainFrame.showPanel(MainFrame.HISTORY_PANEL);
                break;
        }
    }
    
    private JPanel createAccountsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        
        // Titre
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        
        JLabel titleLabel = ComponentFactory.createSubtitleLabel("Mes Comptes");
        titlePanel.add(titleLabel, BorderLayout.WEST);
        
        JButton newAccountBtn = ComponentFactory.createSecondaryButton("+ Nouveau compte");
        newAccountBtn.setPreferredSize(new Dimension(150, 35));
        newAccountBtn.addActionListener(e -> createNewAccount());
        titlePanel.add(newAccountBtn, BorderLayout.EAST);
        
        panel.add(titlePanel);
        panel.add(Box.createVerticalStrut(15));
        
        // Message si pas de comptes
        JLabel noAccountsLabel = new JLabel("Aucun compte bancaire. Créez votre premier compte !");
        noAccountsLabel.setFont(ComponentFactory.FONT_BODY);
        noAccountsLabel.setForeground(ThemeColors.TEXT_SECONDARY);
        noAccountsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(noAccountsLabel);
        
        return panel;
    }
    
    private void createNewAccount() {
        if (client == null) return;
        
        String[] accountTypes = {"Compte Courant", "Compte Épargne", "Compte Entreprise"};
        String selectedType = (String) JOptionPane.showInputDialog(
            mainFrame,
            "Sélectionnez le type de compte:",
            "Nouveau Compte",
            JOptionPane.QUESTION_MESSAGE,
            null,
            accountTypes,
            accountTypes[0]
        );
        
        if (selectedType != null) {
            try {
                mainFrame.getBankingService().createAccount(client, selectedType);
                mainFrame.refreshCurrentClient();
                refreshData();
                JOptionPane.showMessageDialog(
                    mainFrame,
                    "Compte créé avec succès !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                    mainFrame,
                    "Erreur lors de la création du compte: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
    
    public void setClient(Client client) {
        this.client = client;
        refreshData();
    }
    
    public void refreshData() {
        if (client == null) return;
        
        // Mettre à jour le message de bienvenue
        welcomeLabel.setText("Bienvenue, " + client.getFirstName() + " !");
        
        // Calculer et afficher le solde total
        double totalBalance = 0;
        if (client.getBankAccounts() != null) {
            for (BankAccount account : client.getBankAccounts().findAll()) {
                totalBalance += account.getBalance();
            }
        }
        balanceLabel.setText(currencyFormat.format(totalBalance));
        
        // Rafraîchir la liste des comptes
        refreshAccountsList();
    }
    
    private void refreshAccountsList() {
        // Recréer le panneau des comptes
        contentPanel.remove(1); // Retirer le scroll pane
        
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        
        // Carte de solde
        JPanel balanceCard = createBalanceCard();
        centerPanel.add(balanceCard);
        centerPanel.add(Box.createVerticalStrut(20));
        
        // Actions rapides
        JPanel actionsPanel = createQuickActionsPanel();
        centerPanel.add(actionsPanel);
        centerPanel.add(Box.createVerticalStrut(20));
        
        // Titre des comptes
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        
        JLabel titleLabel = ComponentFactory.createSubtitleLabel("Mes Comptes");
        titlePanel.add(titleLabel, BorderLayout.WEST);
        
        JButton newAccountBtn = ComponentFactory.createSecondaryButton("+ Nouveau compte");
        newAccountBtn.setPreferredSize(new Dimension(150, 35));
        newAccountBtn.addActionListener(e -> createNewAccount());
        titlePanel.add(newAccountBtn, BorderLayout.EAST);
        
        centerPanel.add(titlePanel);
        centerPanel.add(Box.createVerticalStrut(15));
        
        // Liste des comptes
        if (client != null && client.getBankAccounts() != null) {
            boolean hasAccounts = false;
            for (BankAccount account : client.getBankAccounts().findAll()) {
                hasAccounts = true;
                JPanel accountCard = createAccountCard(account);
                centerPanel.add(accountCard);
                centerPanel.add(Box.createVerticalStrut(10));
            }
            
            if (!hasAccounts) {
                JLabel noAccountsLabel = new JLabel("Aucun compte bancaire. Créez votre premier compte !");
                noAccountsLabel.setFont(ComponentFactory.FONT_BODY);
                noAccountsLabel.setForeground(ThemeColors.TEXT_SECONDARY);
                noAccountsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                centerPanel.add(noAccountsLabel);
            }
        }
        
        JScrollPane scrollPane = new JScrollPane(centerPanel);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(ThemeColors.BACKGROUND);
        
        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private JPanel createAccountCard(BankAccount account) {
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
        
        card.setLayout(new BorderLayout(20, 0));
        card.setPreferredSize(new Dimension(0, 80));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        card.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        card.setOpaque(false);
        
        // Icône et type
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel("💳");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        leftPanel.add(iconLabel);
        
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        
        JLabel typeLabel = new JLabel("Compte Courant");
        typeLabel.setFont(ComponentFactory.FONT_HEADER);
        typeLabel.setForeground(ThemeColors.TEXT_PRIMARY);
        infoPanel.add(typeLabel);
        
        JLabel ibanLabel = new JLabel(account.getIbanCode());
        ibanLabel.setFont(ComponentFactory.FONT_SMALL);
        ibanLabel.setForeground(ThemeColors.TEXT_SECONDARY);
        infoPanel.add(ibanLabel);
        
        leftPanel.add(infoPanel);
        card.add(leftPanel, BorderLayout.WEST);
        
        // Solde
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setOpaque(false);
        
        JLabel balanceLabel = new JLabel(currencyFormat.format(account.getBalance()));
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        balanceLabel.setForeground(account.getBalance() >= 0 ? ThemeColors.SUCCESS : ThemeColors.DANGER);
        rightPanel.add(balanceLabel);
        
        card.add(rightPanel, BorderLayout.EAST);
        
        return card;
    }
}













