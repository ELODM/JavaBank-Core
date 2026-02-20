package javabank.gui.utils;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Fabrique de composants personnalisés pour l'interface graphique
 * Crée des composants stylisés et cohérents
 */
public class ComponentFactory {
    
    // Polices
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 14);
    
    /**
     * Crée un bouton stylisé principal
     */
    public static JButton createPrimaryButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(ThemeColors.PRIMARY_DARK);
                } else if (getModel().isRollover()) {
                    g2d.setColor(ThemeColors.PRIMARY_LIGHT);
                } else {
                    g2d.setColor(ThemeColors.PRIMARY);
                }
                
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
        
        button.setFont(FONT_BUTTON);
        button.setForeground(ThemeColors.TEXT_LIGHT);
        button.setPreferredSize(new Dimension(200, 45));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    /**
     * Crée un bouton secondaire
     */
    public static JButton createSecondaryButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(ThemeColors.CARD_BACKGROUND);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                
                g2d.setColor(ThemeColors.PRIMARY);
                g2d.setStroke(new BasicStroke(2));
                g2d.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 10, 10));
                
                if (getModel().isRollover()) {
                    g2d.setColor(ThemeColors.PRIMARY_LIGHT);
                } else {
                    g2d.setColor(ThemeColors.PRIMARY);
                }
                
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
                
                g2d.dispose();
            }
        };
        
        button.setFont(FONT_BUTTON);
        button.setPreferredSize(new Dimension(200, 45));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    /**
     * Crée un bouton d'accent (doré)
     */
    public static JButton createAccentButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(ThemeColors.ACCENT_DARK);
                } else if (getModel().isRollover()) {
                    g2d.setColor(ThemeColors.ACCENT);
                } else {
                    g2d.setColor(ThemeColors.ACCENT);
                }
                
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                
                g2d.setColor(ThemeColors.TEXT_PRIMARY);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);
                
                g2d.dispose();
            }
        };
        
        button.setFont(FONT_BUTTON);
        button.setPreferredSize(new Dimension(200, 45));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    /**
     * Crée un champ de texte stylisé
     */
    public static JTextField createTextField(String placeholder) {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !hasFocus()) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setColor(ThemeColors.TEXT_SECONDARY);
                    g2d.setFont(getFont());
                    Insets insets = getInsets();
                    g2d.drawString(placeholder, insets.left, getHeight() / 2 + g2d.getFontMetrics().getAscent() / 2 - 2);
                    g2d.dispose();
                }
            }
        };
        
        field.setFont(FONT_BODY);
        field.setPreferredSize(new Dimension(300, 45));
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(ThemeColors.BORDER, 1, true),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        field.setBackground(ThemeColors.CARD_BACKGROUND);
        
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(ThemeColors.PRIMARY, 2, true),
                    BorderFactory.createEmptyBorder(5, 15, 5, 15)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(ThemeColors.BORDER, 1, true),
                    BorderFactory.createEmptyBorder(5, 15, 5, 15)
                ));
            }
        });
        
        return field;
    }
    
    /**
     * Crée un champ de mot de passe stylisé
     */
    public static JPasswordField createPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0 && !hasFocus()) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setColor(ThemeColors.TEXT_SECONDARY);
                    g2d.setFont(getFont());
                    Insets insets = getInsets();
                    g2d.drawString(placeholder, insets.left, getHeight() / 2 + g2d.getFontMetrics().getAscent() / 2 - 2);
                    g2d.dispose();
                }
            }
        };
        
        field.setFont(FONT_BODY);
        field.setPreferredSize(new Dimension(300, 45));
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(ThemeColors.BORDER, 1, true),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        field.setBackground(ThemeColors.CARD_BACKGROUND);
        
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(ThemeColors.PRIMARY, 2, true),
                    BorderFactory.createEmptyBorder(5, 15, 5, 15)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(ThemeColors.BORDER, 1, true),
                    BorderFactory.createEmptyBorder(5, 15, 5, 15)
                ));
            }
        });
        
        return field;
    }
    
    /**
     * Crée un label stylisé
     */
    public static JLabel createLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }
    
    /**
     * Crée un label de titre
     */
    public static JLabel createTitleLabel(String text) {
        return createLabel(text, FONT_TITLE, ThemeColors.TEXT_PRIMARY);
    }
    
    /**
     * Crée un label de sous-titre
     */
    public static JLabel createSubtitleLabel(String text) {
        return createLabel(text, FONT_SUBTITLE, ThemeColors.TEXT_PRIMARY);
    }
    
    /**
     * Crée un panneau carte avec ombre
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel() {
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
        
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        return panel;
    }
    
    /**
     * Crée un panneau avec dégradé
     */
    public static JPanel createGradientPanel(Color startColor, Color endColor) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, startColor,
                    getWidth(), getHeight(), endColor
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                g2d.dispose();
            }
        };
    }
    
    /**
     * Crée un séparateur horizontal stylisé
     */
    public static JSeparator createSeparator() {
        JSeparator separator = new JSeparator();
        separator.setForeground(ThemeColors.BORDER_LIGHT);
        return separator;
    }
    
    /**
     * Crée une barre de navigation latérale
     */
    public static JPanel createSideNavButton(String text, String iconText, boolean selected) {
        JPanel button = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (selected) {
                    g2d.setColor(ThemeColors.PRIMARY_LIGHT);
                    g2d.fill(new RoundRectangle2D.Float(5, 0, getWidth() - 10, getHeight(), 8, 8));
                }
                
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JLabel iconLabel = new JLabel(iconText);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        iconLabel.setForeground(selected ? ThemeColors.TEXT_LIGHT : ThemeColors.TEXT_SECONDARY);
        
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(FONT_BODY);
        textLabel.setForeground(selected ? ThemeColors.TEXT_LIGHT : ThemeColors.TEXT_SECONDARY);
        
        button.add(iconLabel);
        button.add(textLabel);
        
        return button;
    }
}













