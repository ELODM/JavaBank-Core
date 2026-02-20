package javabank.gui.panels;

import javabank.gui.MainFrame;
import javabank.gui.utils.ComponentFactory;
import javabank.gui.utils.ThemeColors;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Panneau de connexion avec design moderne
 */
public class LoginPanel extends JPanel {
    
    private MainFrame mainFrame;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JButton adminLoginButton;
    private JLabel errorLabel;
    
    public LoginPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initializePanel();
    }
    
    private void initializePanel() {
        setLayout(new BorderLayout());
        setBackground(ThemeColors.BACKGROUND);
        
        // Panneau principal divisé en deux
        JPanel contentPanel = new JPanel(new GridLayout(1, 2));
        contentPanel.setOpaque(false);
        
        // Panneau gauche - Branding
        JPanel leftPanel = createBrandingPanel();
        
        // Panneau droit - Formulaire de connexion
        JPanel rightPanel = createLoginFormPanel();
        
        contentPanel.add(leftPanel);
        contentPanel.add(rightPanel);
        
        add(contentPanel, BorderLayout.CENTER);
    }
    
    private JPanel createBrandingPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Dégradé de fond
                GradientPaint gradient = new GradientPaint(
                    0, 0, ThemeColors.PRIMARY,
                    getWidth(), getHeight(), ThemeColors.PRIMARY_DARK
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Motif décoratif
                g2d.setColor(new Color(255, 255, 255, 20));
                for (int i = 0; i < 10; i++) {
                    int x = (int) (Math.random() * getWidth());
                    int y = (int) (Math.random() * getHeight());
                    int size = (int) (Math.random() * 100) + 50;
                    g2d.fill(new RoundRectangle2D.Float(x, y, size, size, 20, 20));
                }
                
                g2d.dispose();
            }
        };
        
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 0, 10, 0);
        
        // Logo / Icône
        JLabel iconLabel = new JLabel("🏦");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        panel.add(iconLabel, gbc);
        
        // Titre
        JLabel titleLabel = new JLabel("JavaBank");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        titleLabel.setForeground(ThemeColors.TEXT_LIGHT);
        panel.add(titleLabel, gbc);
        
        // Sous-titre
        JLabel subtitleLabel = new JLabel("Votre Banque Moderne & Sécurisée");
        subtitleLabel.setFont(ComponentFactory.FONT_BODY);
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));
        panel.add(subtitleLabel, gbc);
        
        // Caractéristiques
        gbc.insets = new Insets(30, 0, 5, 0);
        String[] features = {
            "✓ Transactions sécurisées",
            "✓ Suivi en temps réel",
            "✓ Historique complet",
            "✓ Support 24/7"
        };
        
        for (String feature : features) {
            JLabel featureLabel = new JLabel(feature);
            featureLabel.setFont(ComponentFactory.FONT_BODY);
            featureLabel.setForeground(new Color(255, 255, 255, 180));
            gbc.insets = new Insets(5, 0, 5, 0);
            panel.add(featureLabel, gbc);
        }
        
        return panel;
    }
    
    private JPanel createLoginFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeColors.BACKGROUND);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 0, 10, 0);
        
        // Titre du formulaire
        JLabel formTitle = ComponentFactory.createTitleLabel("Connexion");
        panel.add(formTitle, gbc);
        
        JLabel formSubtitle = ComponentFactory.createLabel(
            "Accédez à votre espace personnel",
            ComponentFactory.FONT_BODY,
            ThemeColors.TEXT_SECONDARY
        );
        gbc.insets = new Insets(0, 0, 30, 0);
        panel.add(formSubtitle, gbc);
        
        // Champ nom d'utilisateur
        gbc.insets = new Insets(5, 0, 5, 0);
        JLabel usernameLabel = ComponentFactory.createLabel("Nom d'utilisateur", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY);
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(usernameLabel, gbc);
        
        usernameField = ComponentFactory.createTextField("Entrez votre nom d'utilisateur");
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(usernameField, gbc);
        
        // Champ mot de passe
        gbc.insets = new Insets(15, 0, 5, 0);
        JLabel passwordLabel = ComponentFactory.createLabel("Mot de passe", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY);
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(passwordLabel, gbc);
        
        gbc.insets = new Insets(5, 0, 5, 0);
        passwordField = ComponentFactory.createPasswordField("Entrez votre mot de passe");
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(passwordField, gbc);
        
        // Message d'erreur
        errorLabel = ComponentFactory.createLabel("", ComponentFactory.FONT_SMALL, ThemeColors.DANGER);
        gbc.insets = new Insets(10, 0, 10, 0);
        panel.add(errorLabel, gbc);
        
        // Bouton de connexion
        gbc.insets = new Insets(20, 0, 10, 0);
        loginButton = ComponentFactory.createPrimaryButton("Se connecter");
        loginButton.addActionListener(e -> performLogin());
        panel.add(loginButton, gbc);
        
        // Bouton créer un compte
        gbc.insets = new Insets(5, 0, 5, 0);
        registerButton = ComponentFactory.createSecondaryButton("Créer un compte");
        registerButton.addActionListener(e -> mainFrame.showPanel(MainFrame.REGISTER_PANEL));
        panel.add(registerButton, gbc);
        
        // Séparateur
        gbc.insets = new Insets(20, 0, 20, 0);
        JPanel separatorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        separatorPanel.setOpaque(false);
        JSeparator sep1 = new JSeparator();
        sep1.setPreferredSize(new Dimension(80, 1));
        JSeparator sep2 = new JSeparator();
        sep2.setPreferredSize(new Dimension(80, 1));
        JLabel orLabel = ComponentFactory.createLabel("ou", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY);
        separatorPanel.add(sep1);
        separatorPanel.add(orLabel);
        separatorPanel.add(sep2);
        panel.add(separatorPanel, gbc);
        
        // Bouton connexion admin
        gbc.insets = new Insets(5, 0, 5, 0);
        adminLoginButton = ComponentFactory.createAccentButton("Accès Administrateur");
        adminLoginButton.addActionListener(e -> showAdminLoginDialog());
        panel.add(adminLoginButton, gbc);
        
        // Action sur Entrée
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        });
        
        return panel;
    }
    
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }
        
        if (mainFrame.login(username, password)) {
            clearFields();
            errorLabel.setText("");
        } else {
            showError("Nom d'utilisateur ou mot de passe incorrect");
            passwordField.setText("");
        }
    }
    
    private void showAdminLoginDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Connexion Administrateur", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        dialog.getContentPane().setBackground(ThemeColors.BACKGROUND);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel titleLabel = ComponentFactory.createSubtitleLabel("Accès Administrateur");
        dialog.add(titleLabel, gbc);
        
        JTextField adminUsername = ComponentFactory.createTextField("Identifiant admin");
        dialog.add(adminUsername, gbc);
        
        JPasswordField adminPassword = ComponentFactory.createPasswordField("Mot de passe admin");
        dialog.add(adminPassword, gbc);
        
        JLabel adminErrorLabel = ComponentFactory.createLabel("", ComponentFactory.FONT_SMALL, ThemeColors.DANGER);
        dialog.add(adminErrorLabel, gbc);
        
        JButton adminLoginBtn = ComponentFactory.createPrimaryButton("Connexion Admin");
        adminLoginBtn.addActionListener(e -> {
            String user = adminUsername.getText().trim();
            String pass = new String(adminPassword.getPassword());
            
            if (mainFrame.loginAdmin(user, pass)) {
                dialog.dispose();
            } else {
                adminErrorLabel.setText("Identifiants administrateur invalides");
            }
        });
        dialog.add(adminLoginBtn, gbc);
        
        dialog.setVisible(true);
    }
    
    private void showError(String message) {
        errorLabel.setText(message);
        
        // Animation de secousse
        Timer timer = new Timer(50, null);
        final int[] count = {0};
        final int originalX = usernameField.getX();
        
        timer.addActionListener(e -> {
            count[0]++;
            int offset = (count[0] % 2 == 0) ? 5 : -5;
            usernameField.setLocation(originalX + offset, usernameField.getY());
            passwordField.setLocation(originalX + offset, passwordField.getY());
            
            if (count[0] >= 6) {
                timer.stop();
                usernameField.setLocation(originalX, usernameField.getY());
                passwordField.setLocation(originalX, passwordField.getY());
            }
        });
        timer.start();
    }
    
    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        errorLabel.setText("");
    }
}













