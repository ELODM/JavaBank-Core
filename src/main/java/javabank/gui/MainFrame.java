package javabank.gui;

import javabank.domain.Client;
import javabank.gui.panels.*;
import javabank.gui.utils.ThemeColors;
import javabank.service.AuthenticationService;
import javabank.service.BankingOperationService;

import javax.swing.*;
import java.awt.*;

/**
 * Fenêtre principale de l'application JavaBank
 * Gère la navigation entre les différents panneaux
 */
public class MainFrame extends JFrame {
    
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    // Services
    private AuthenticationService authService;
    private BankingOperationService bankingService;
    
    // Panneaux
    private LoginPanel loginPanel;
    private RegisterPanel registerPanel;
    private DashboardPanel dashboardPanel;
    private TransactionPanel transactionPanel;
    private HistoryPanel historyPanel;
    private ProfilePanel profilePanel;
    private AdminPanel adminPanel;
    
    // Client connecté
    private Client currentClient;
    
    // Noms des panneaux pour la navigation
    public static final String LOGIN_PANEL = "LOGIN";
    public static final String REGISTER_PANEL = "REGISTER";
    public static final String DASHBOARD_PANEL = "DASHBOARD";
    public static final String TRANSACTION_PANEL = "TRANSACTION";
    public static final String HISTORY_PANEL = "HISTORY";
    public static final String PROFILE_PANEL = "PROFILE";
    public static final String ADMIN_PANEL = "ADMIN";
    
    public MainFrame() {
        initializeServices();
        initializeFrame();
        initializePanels();
        showPanel(LOGIN_PANEL);
    }
    
    private void initializeServices() {
        authService = new AuthenticationService();
        bankingService = new BankingOperationService();
    }
    
    private void initializeFrame() {
        setTitle("JavaBank - Votre Banque Moderne");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);
        
        // Icône de l'application
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/icons/bank_icon.png"));
            setIconImage(icon.getImage());
        } catch (Exception e) {
            // Ignorer si l'icône n'est pas trouvée
        }
        
        // Layout principal avec CardLayout pour la navigation
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(ThemeColors.BACKGROUND);
        
        add(mainPanel);
    }
    
    private void initializePanels() {
        loginPanel = new LoginPanel(this);
        registerPanel = new RegisterPanel(this);
        dashboardPanel = new DashboardPanel(this);
        transactionPanel = new TransactionPanel(this);
        historyPanel = new HistoryPanel(this);
        profilePanel = new ProfilePanel(this);
        adminPanel = new AdminPanel(this);
        
        mainPanel.add(loginPanel, LOGIN_PANEL);
        mainPanel.add(registerPanel, REGISTER_PANEL);
        mainPanel.add(dashboardPanel, DASHBOARD_PANEL);
        mainPanel.add(transactionPanel, TRANSACTION_PANEL);
        mainPanel.add(historyPanel, HISTORY_PANEL);
        mainPanel.add(profilePanel, PROFILE_PANEL);
        mainPanel.add(adminPanel, ADMIN_PANEL);
    }
    
    /**
     * Affiche le panneau spécifié
     */
    public void showPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);
        
        // Mise à jour des données si nécessaire
        if (currentClient != null) {
            switch (panelName) {
                case DASHBOARD_PANEL:
                    dashboardPanel.refreshData();
                    break;
                case HISTORY_PANEL:
                    historyPanel.refreshData();
                    break;
                case PROFILE_PANEL:
                    profilePanel.refreshData();
                    break;
            }
        }
    }
    
    /**
     * Connexion d'un client
     */
    public boolean login(String username, String password) {
        Client client = authService.authenticate(username, password);
        if (client != null) {
            this.currentClient = client;
            dashboardPanel.setClient(client);
            transactionPanel.setClient(client);
            historyPanel.setClient(client);
            profilePanel.setClient(client);
            showPanel(DASHBOARD_PANEL);
            return true;
        }
        return false;
    }
    
    /**
     * Connexion administrateur
     */
    public boolean loginAdmin(String username, String password) {
        if (authService.authenticateAdmin(username, password)) {
            adminPanel.refreshData();
            showPanel(ADMIN_PANEL);
            return true;
        }
        return false;
    }
    
    /**
     * Déconnexion
     */
    public void logout() {
        currentClient = null;
        loginPanel.clearFields();
        showPanel(LOGIN_PANEL);
    }
    
    /**
     * Inscription d'un nouveau client
     */
    public boolean register(String firstName, String lastName, String email, 
                           String phone, String cnp, String username, String password) {
        try {
            Client newClient = authService.registerClient(firstName, lastName, email, 
                                                          phone, cnp, username, password);
            if (newClient != null) {
                return true;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Erreur lors de l'inscription: " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }
    
    // Getters
    public Client getCurrentClient() {
        return currentClient;
    }
    
    public AuthenticationService getAuthService() {
        return authService;
    }
    
    public BankingOperationService getBankingService() {
        return bankingService;
    }
    
    public void refreshCurrentClient() {
        if (currentClient != null) {
            currentClient = authService.getClientById(currentClient.getId());
            dashboardPanel.setClient(currentClient);
            transactionPanel.setClient(currentClient);
            historyPanel.setClient(currentClient);
            profilePanel.setClient(currentClient);
        }
    }
    
    public static void main(String[] args) {
        // Configuration du Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Lancement de l'application sur l'EDT
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}













