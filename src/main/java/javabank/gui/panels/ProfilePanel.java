package javabank.gui.panels;

import javabank.domain.Client;
import javabank.gui.MainFrame;
import javabank.gui.utils.ComponentFactory;
import javabank.gui.utils.ThemeColors;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Panneau de profil utilisateur
 */
public class ProfilePanel extends JPanel {
    
    private MainFrame mainFrame;
    private Client client;
    
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JLabel statusLabel;
    
    public ProfilePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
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
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel titleLabel = ComponentFactory.createTitleLabel("Mon Profil");
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        contentPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Contenu du profil
        JPanel profileContent = createProfileContent();
        JScrollPane scrollPane = new JScrollPane(profileContent);
        scrollPane.setBorder(null);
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
        boolean isCurrentPanel = panelName.equals(MainFrame.PROFILE_PANEL);
        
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
    
    private JPanel createProfileContent() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));
        
        // Avatar et informations de base
        JPanel avatarPanel = createAvatarSection();
        panel.add(avatarPanel);
        
        panel.add(Box.createVerticalStrut(30));
        
        // Formulaire de modification
        JPanel formPanel = createFormSection();
        panel.add(formPanel);
        
        panel.add(Box.createVerticalStrut(30));
        
        // Section sécurité
        JPanel securityPanel = createSecuritySection();
        panel.add(securityPanel);
        
        return panel;
    }
    
    private JPanel createAvatarSection() {
        JPanel panel = new JPanel() {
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
                
                g2d.dispose();
            }
        };
        
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 30, 30));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        panel.setOpaque(false);
        
        // Avatar
        JLabel avatarLabel = new JLabel("👤") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(new Color(255, 255, 255, 50));
                g2d.fillOval(0, 0, getWidth(), getHeight());
                
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        avatarLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
        avatarLabel.setPreferredSize(new Dimension(90, 90));
        avatarLabel.setHorizontalAlignment(SwingConstants.CENTER);
        avatarLabel.setVerticalAlignment(SwingConstants.CENTER);
        panel.add(avatarLabel);
        
        // Infos
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        
        JLabel nameLabel = new JLabel("Nom complet");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        nameLabel.setForeground(ThemeColors.TEXT_LIGHT);
        nameLabel.setName("nameLabel");
        infoPanel.add(nameLabel);
        
        JLabel memberLabel = new JLabel("Membre depuis janvier 2026");
        memberLabel.setFont(ComponentFactory.FONT_BODY);
        memberLabel.setForeground(new Color(255, 255, 255, 180));
        infoPanel.add(memberLabel);
        
        JLabel statusMemberLabel = new JLabel("✓ Compte vérifié");
        statusMemberLabel.setFont(ComponentFactory.FONT_SMALL);
        statusMemberLabel.setForeground(ThemeColors.SUCCESS_LIGHT);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(statusMemberLabel);
        
        panel.add(infoPanel);
        
        return panel;
    }
    
    private JPanel createFormSection() {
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
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        
        // Titre de section
        JLabel sectionTitle = ComponentFactory.createSubtitleLabel("Informations personnelles");
        gbc.insets = new Insets(0, 0, 20, 0);
        card.add(sectionTitle, gbc);
        
        // Grille pour les champs
        JPanel fieldsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        fieldsPanel.setOpaque(false);
        
        // Prénom
        JPanel firstNamePanel = createFieldPanel("Prénom", "firstNameField");
        firstNameField = (JTextField) ((JPanel) firstNamePanel.getComponent(2)).getComponent(0);
        fieldsPanel.add(firstNamePanel);
        
        // Nom
        JPanel lastNamePanel = createFieldPanel("Nom", "lastNameField");
        lastNameField = (JTextField) ((JPanel) lastNamePanel.getComponent(2)).getComponent(0);
        fieldsPanel.add(lastNamePanel);
        
        // Email
        JPanel emailPanel = createFieldPanel("Email", "emailField");
        emailField = (JTextField) ((JPanel) emailPanel.getComponent(2)).getComponent(0);
        fieldsPanel.add(emailPanel);
        
        // Téléphone
        JPanel phonePanel = createFieldPanel("Téléphone", "phoneField");
        phoneField = (JTextField) ((JPanel) phonePanel.getComponent(2)).getComponent(0);
        fieldsPanel.add(phonePanel);
        
        gbc.insets = new Insets(0, 0, 20, 0);
        card.add(fieldsPanel, gbc);
        
        // Message de statut
        statusLabel = ComponentFactory.createLabel("", ComponentFactory.FONT_BODY, ThemeColors.TEXT_SECONDARY);
        card.add(statusLabel, gbc);
        
        // Bouton de sauvegarde
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        JButton saveButton = ComponentFactory.createPrimaryButton("Enregistrer les modifications");
        saveButton.addActionListener(e -> saveProfile());
        card.add(saveButton, gbc);
        
        return card;
    }
    
    private JPanel createFieldPanel(String label, String fieldName) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        
        JLabel labelComponent = ComponentFactory.createLabel(label, ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY);
        labelComponent.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(labelComponent);
        
        panel.add(Box.createVerticalStrut(5));
        
        JPanel fieldWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        fieldWrapper.setOpaque(false);
        
        JTextField field = ComponentFactory.createTextField("");
        field.setName(fieldName);
        field.setPreferredSize(new Dimension(250, 40));
        fieldWrapper.add(field);
        
        panel.add(fieldWrapper);
        
        return panel;
    }
    
    private JPanel createSecuritySection() {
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
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Titre
        JLabel sectionTitle = ComponentFactory.createSubtitleLabel("🔒 Sécurité");
        gbc.insets = new Insets(0, 0, 20, 0);
        card.add(sectionTitle, gbc);
        
        // Boutons de sécurité
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        buttonsPanel.setOpaque(false);
        
        JButton changePasswordBtn = ComponentFactory.createSecondaryButton("Changer le mot de passe");
        changePasswordBtn.setPreferredSize(new Dimension(200, 40));
        changePasswordBtn.addActionListener(e -> showChangePasswordDialog());
        buttonsPanel.add(changePasswordBtn);
        
        JButton enable2FABtn = ComponentFactory.createAccentButton("Activer 2FA");
        enable2FABtn.setPreferredSize(new Dimension(150, 40));
        enable2FABtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                "L'authentification à deux facteurs sera bientôt disponible !",
                "2FA",
                JOptionPane.INFORMATION_MESSAGE);
        });
        buttonsPanel.add(enable2FABtn);
        
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(buttonsPanel, gbc);
        
        return card;
    }
    
    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Changer le mot de passe", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(ThemeColors.BACKGROUND);
        dialog.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 30, 10, 30);
        
        JLabel titleLabel = ComponentFactory.createSubtitleLabel("Nouveau mot de passe");
        dialog.add(titleLabel, gbc);
        
        dialog.add(ComponentFactory.createLabel("Mot de passe actuel", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY), gbc);
        JPasswordField currentPassword = ComponentFactory.createPasswordField("");
        dialog.add(currentPassword, gbc);
        
        dialog.add(ComponentFactory.createLabel("Nouveau mot de passe", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY), gbc);
        JPasswordField newPassword = ComponentFactory.createPasswordField("");
        dialog.add(newPassword, gbc);
        
        dialog.add(ComponentFactory.createLabel("Confirmer le nouveau mot de passe", ComponentFactory.FONT_SMALL, ThemeColors.TEXT_SECONDARY), gbc);
        JPasswordField confirmPassword = ComponentFactory.createPasswordField("");
        dialog.add(confirmPassword, gbc);
        
        JLabel errorLabel = ComponentFactory.createLabel("", ComponentFactory.FONT_SMALL, ThemeColors.DANGER);
        dialog.add(errorLabel, gbc);
        
        JButton submitBtn = ComponentFactory.createPrimaryButton("Changer");
        submitBtn.addActionListener(e -> {
            String current = new String(currentPassword.getPassword());
            String newPass = new String(newPassword.getPassword());
            String confirm = new String(confirmPassword.getPassword());
            
            if (current.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
                errorLabel.setText("Veuillez remplir tous les champs");
                return;
            }
            
            if (!newPass.equals(confirm)) {
                errorLabel.setText("Les mots de passe ne correspondent pas");
                return;
            }
            
            if (newPass.length() < 8) {
                errorLabel.setText("Le mot de passe doit contenir au moins 8 caractères");
                return;
            }
            
            // Changer le mot de passe
            if (mainFrame.getAuthService().changePassword(client, current, newPass)) {
                dialog.dispose();
                JOptionPane.showMessageDialog(this,
                    "Mot de passe changé avec succès !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                errorLabel.setText("Mot de passe actuel incorrect");
            }
        });
        dialog.add(submitBtn, gbc);
        
        dialog.setVisible(true);
    }
    
    private void saveProfile() {
        if (client == null) return;
        
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        
        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
            showStatus("Veuillez remplir tous les champs obligatoires", false);
            return;
        }
        
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showStatus("Format d'email invalide", false);
            return;
        }
        
        // Mettre à jour le client
        client.setFirstName(firstName);
        client.setLastName(lastName);
        client.setEmail(email);
        client.setTelephoneNumber(phone);
        
        if (mainFrame.getAuthService().updateClient(client)) {
            showStatus("Profil mis à jour avec succès !", true);
            mainFrame.refreshCurrentClient();
        } else {
            showStatus("Erreur lors de la mise à jour", false);
        }
    }
    
    private void showStatus(String message, boolean success) {
        statusLabel.setText(message);
        statusLabel.setForeground(success ? ThemeColors.SUCCESS : ThemeColors.DANGER);
    }
    
    public void setClient(Client client) {
        this.client = client;
        refreshData();
    }
    
    public void refreshData() {
        if (client == null) return;
        
        firstNameField.setText(client.getFirstName());
        lastNameField.setText(client.getLastName());
        emailField.setText(client.getEmail());
        phoneField.setText(client.getTelephoneNumber());
        statusLabel.setText("");
        
        // Mettre à jour le nom dans l'avatar section
        // Trouver et mettre à jour le label du nom
        updateNameLabel(this);
    }
    
    private void updateNameLabel(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JLabel) {
                JLabel label = (JLabel) c;
                if ("nameLabel".equals(label.getName())) {
                    label.setText(client.getFirstName() + " " + client.getLastName());
                }
            }
            if (c instanceof Container) {
                updateNameLabel((Container) c);
            }
        }
    }
}

