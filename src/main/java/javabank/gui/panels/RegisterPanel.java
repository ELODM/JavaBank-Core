package javabank.gui.panels;

import javabank.gui.MainFrame;
import javabank.gui.utils.ComponentFactory;
import javabank.gui.utils.ThemeColors;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Panneau d'inscription pour les nouveaux clients
 */
public class RegisterPanel extends JPanel {
    
    private MainFrame mainFrame;
    
    // Champs du formulaire
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField cnpField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JLabel errorLabel;
    private JLabel successLabel;
    
    public RegisterPanel(MainFrame mainFrame) {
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
        
        // Panneau droit - Formulaire d'inscription
        JPanel rightPanel = createRegisterFormPanel();
        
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
                    0, 0, ThemeColors.PRIMARY_LIGHT,
                    getWidth(), getHeight(), ThemeColors.PRIMARY
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Motif décoratif - cercles
                g2d.setColor(new Color(255, 255, 255, 15));
                for (int i = 0; i < 15; i++) {
                    int x = (int) (Math.random() * getWidth());
                    int y = (int) (Math.random() * getHeight());
                    int size = (int) (Math.random() * 150) + 50;
                    g2d.fillOval(x - size/2, y - size/2, size, size);
                }
                
                g2d.dispose();
            }
        };
        
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 0, 10, 0);
        
        // Icône
        JLabel iconLabel = new JLabel("📝");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 70));
        panel.add(iconLabel, gbc);
        
        // Titre
        JLabel titleLabel = new JLabel("Rejoignez-nous");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(ThemeColors.TEXT_LIGHT);
        panel.add(titleLabel, gbc);
        
        // Description
        gbc.insets = new Insets(20, 40, 20, 40);
        JLabel descLabel = new JLabel("<html><center>Créez votre compte en quelques<br>minutes et profitez de tous nos<br>services bancaires modernes.</center></html>");
        descLabel.setFont(ComponentFactory.FONT_BODY);
        descLabel.setForeground(new Color(255, 255, 255, 200));
        descLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(descLabel, gbc);
        
        // Avantages
        gbc.insets = new Insets(30, 0, 5, 0);
        String[] benefits = {
            "🎁 Bonus de bienvenue de 50€",
            "💳 Carte bancaire gratuite",
            "📱 Application mobile incluse",
            "🔒 Sécurité maximale"
        };
        
        for (String benefit : benefits) {
            JLabel benefitLabel = new JLabel(benefit);
            benefitLabel.setFont(ComponentFactory.FONT_BODY);
            benefitLabel.setForeground(new Color(255, 255, 255, 180));
            gbc.insets = new Insets(8, 0, 8, 0);
            panel.add(benefitLabel, gbc);
        }
        
        return panel;
    }
    
    private JPanel createRegisterFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ThemeColors.BACKGROUND);
        
        // Panneau scrollable pour le formulaire
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(ThemeColors.BACKGROUND);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(5, 0, 5, 0);
        
        // Titre
        JLabel formTitle = ComponentFactory.createTitleLabel("Inscription");
        formPanel.add(formTitle, gbc);
        
        JLabel formSubtitle = ComponentFactory.createLabel(
            "Remplissez le formulaire ci-dessous",
            ComponentFactory.FONT_BODY,
            ThemeColors.TEXT_SECONDARY
        );
        gbc.insets = new Insets(0, 0, 20, 0);
        formPanel.add(formSubtitle, gbc);
        
        // Panneau pour les deux colonnes
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.insets = new Insets(5, 10, 5, 10);
        
        // Prénom
        fgbc.gridx = 0;
        fgbc.gridy = 0;
        fgbc.anchor = GridBagConstraints.WEST;
        fieldsPanel.add(ComponentFactory.createLabel("Prénom", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY), fgbc);
        
        fgbc.gridy = 1;
        firstNameField = ComponentFactory.createTextField("Votre prénom");
        firstNameField.setPreferredSize(new Dimension(200, 40));
        fieldsPanel.add(firstNameField, fgbc);
        
        // Nom
        fgbc.gridx = 1;
        fgbc.gridy = 0;
        fieldsPanel.add(ComponentFactory.createLabel("Nom", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY), fgbc);
        
        fgbc.gridy = 1;
        lastNameField = ComponentFactory.createTextField("Votre nom");
        lastNameField.setPreferredSize(new Dimension(200, 40));
        fieldsPanel.add(lastNameField, fgbc);
        
        // Email
        fgbc.gridx = 0;
        fgbc.gridy = 2;
        fieldsPanel.add(ComponentFactory.createLabel("Email", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY), fgbc);
        
        fgbc.gridy = 3;
        emailField = ComponentFactory.createTextField("votre@email.com");
        emailField.setPreferredSize(new Dimension(200, 40));
        fieldsPanel.add(emailField, fgbc);
        
        // Téléphone
        fgbc.gridx = 1;
        fgbc.gridy = 2;
        fieldsPanel.add(ComponentFactory.createLabel("Téléphone", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY), fgbc);
        
        fgbc.gridy = 3;
        phoneField = ComponentFactory.createTextField("+33 6 XX XX XX XX");
        phoneField.setPreferredSize(new Dimension(200, 40));
        fieldsPanel.add(phoneField, fgbc);
        
        // CNP/ID
        fgbc.gridx = 0;
        fgbc.gridy = 4;
        fgbc.gridwidth = 2;
        fieldsPanel.add(ComponentFactory.createLabel("Numéro d'identité (CNP)", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY), fgbc);
        
        fgbc.gridy = 5;
        cnpField = ComponentFactory.createTextField("Numéro d'identité national");
        cnpField.setPreferredSize(new Dimension(420, 40));
        fieldsPanel.add(cnpField, fgbc);
        
        // Nom d'utilisateur
        fgbc.gridy = 6;
        fgbc.gridwidth = 1;
        fieldsPanel.add(ComponentFactory.createLabel("Nom d'utilisateur", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY), fgbc);
        
        fgbc.gridy = 7;
        usernameField = ComponentFactory.createTextField("Choisissez un identifiant");
        usernameField.setPreferredSize(new Dimension(200, 40));
        fieldsPanel.add(usernameField, fgbc);
        
        // Espace vide
        fgbc.gridx = 1;
        fgbc.gridy = 6;
        fieldsPanel.add(new JLabel(""), fgbc);
        
        // Mot de passe
        fgbc.gridx = 0;
        fgbc.gridy = 8;
        fieldsPanel.add(ComponentFactory.createLabel("Mot de passe", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY), fgbc);
        
        fgbc.gridy = 9;
        passwordField = ComponentFactory.createPasswordField("Minimum 8 caractères");
        passwordField.setPreferredSize(new Dimension(200, 40));
        fieldsPanel.add(passwordField, fgbc);
        
        // Confirmation mot de passe
        fgbc.gridx = 1;
        fgbc.gridy = 8;
        fieldsPanel.add(ComponentFactory.createLabel("Confirmer le mot de passe", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY), fgbc);
        
        fgbc.gridy = 9;
        confirmPasswordField = ComponentFactory.createPasswordField("Confirmez votre mot de passe");
        confirmPasswordField.setPreferredSize(new Dimension(200, 40));
        fieldsPanel.add(confirmPasswordField, fgbc);
        
        gbc.insets = new Insets(5, 0, 5, 0);
        formPanel.add(fieldsPanel, gbc);
        
        // Messages d'erreur et succès
        errorLabel = ComponentFactory.createLabel("", ComponentFactory.FONT_SMALL, ThemeColors.DANGER);
        gbc.insets = new Insets(10, 0, 0, 0);
        formPanel.add(errorLabel, gbc);
        
        successLabel = ComponentFactory.createLabel("", ComponentFactory.FONT_SMALL, ThemeColors.SUCCESS);
        gbc.insets = new Insets(0, 0, 10, 0);
        formPanel.add(successLabel, gbc);
        
        // Bouton d'inscription
        gbc.insets = new Insets(15, 0, 10, 0);
        JButton registerButton = ComponentFactory.createPrimaryButton("S'inscrire");
        registerButton.addActionListener(e -> performRegistration());
        formPanel.add(registerButton, gbc);
        
        // Lien vers connexion
        gbc.insets = new Insets(5, 0, 5, 0);
        JButton backToLoginButton = ComponentFactory.createSecondaryButton("Déjà inscrit ? Se connecter");
        backToLoginButton.addActionListener(e -> mainFrame.showPanel(MainFrame.LOGIN_PANEL));
        formPanel.add(backToLoginButton, gbc);
        
        // Scroll pane
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(ThemeColors.BACKGROUND);
        
        gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        panel.add(scrollPane, gbc);
        
        return panel;
    }
    
    private void performRegistration() {
        // Réinitialiser les messages
        errorLabel.setText("");
        successLabel.setText("");
        
        // Récupérer les valeurs
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String cnp = cnpField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        
        // Validation
        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || 
            phone.isEmpty() || cnp.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }
        
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showError("Format d'email invalide");
            return;
        }
        
        if (password.length() < 8) {
            showError("Le mot de passe doit contenir au moins 8 caractères");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showError("Les mots de passe ne correspondent pas");
            return;
        }
        
        // Tentative d'inscription
        if (mainFrame.register(firstName, lastName, email, phone, cnp, username, password)) {
            showSuccess("Inscription réussie ! Vous pouvez maintenant vous connecter.");
            clearFields();
            
            // Redirection vers la page de connexion après 2 secondes
            Timer timer = new Timer(2000, e -> mainFrame.showPanel(MainFrame.LOGIN_PANEL));
            timer.setRepeats(false);
            timer.start();
        } else {
            showError("Erreur lors de l'inscription. Nom d'utilisateur peut-être déjà utilisé.");
        }
    }
    
    private void showError(String message) {
        errorLabel.setText(message);
        successLabel.setText("");
    }
    
    private void showSuccess(String message) {
        successLabel.setText(message);
        errorLabel.setText("");
    }
    
    private void clearFields() {
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        cnpField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
    }
}













