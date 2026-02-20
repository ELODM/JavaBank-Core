package javabank.gui.utils;

import java.awt.*;

/**
 * Classe définissant les couleurs du thème de l'application
 * Thème moderne inspiré des applications bancaires premium
 */
public class ThemeColors {
    
    // Couleurs principales
    public static final Color PRIMARY = new Color(15, 76, 117);          // Bleu marine profond
    public static final Color PRIMARY_DARK = new Color(10, 55, 85);      // Bleu marine foncé
    public static final Color PRIMARY_LIGHT = new Color(27, 133, 184);   // Bleu clair
    
    // Couleurs d'accent
    public static final Color ACCENT = new Color(255, 183, 77);          // Or/Ambre
    public static final Color ACCENT_DARK = new Color(255, 160, 0);      // Orange doré
    
    // Couleurs de fond
    public static final Color BACKGROUND = new Color(245, 247, 250);     // Gris très clair
    public static final Color BACKGROUND_DARK = new Color(235, 238, 243); // Gris clair
    public static final Color CARD_BACKGROUND = Color.WHITE;              // Blanc pour les cartes
    
    // Couleurs de texte
    public static final Color TEXT_PRIMARY = new Color(33, 37, 41);      // Gris foncé
    public static final Color TEXT_SECONDARY = new Color(108, 117, 125); // Gris moyen
    public static final Color TEXT_LIGHT = Color.WHITE;                   // Blanc
    
    // Couleurs de statut
    public static final Color SUCCESS = new Color(40, 167, 69);          // Vert succès
    public static final Color SUCCESS_LIGHT = new Color(212, 237, 218);  // Vert clair
    public static final Color DANGER = new Color(220, 53, 69);           // Rouge danger
    public static final Color DANGER_LIGHT = new Color(248, 215, 218);   // Rouge clair
    public static final Color WARNING = new Color(255, 193, 7);          // Jaune avertissement
    public static final Color INFO = new Color(23, 162, 184);            // Cyan info
    
    // Couleurs des bordures
    public static final Color BORDER = new Color(206, 212, 218);         // Gris bordure
    public static final Color BORDER_LIGHT = new Color(233, 236, 239);   // Gris bordure clair
    
    // Ombres
    public static final Color SHADOW = new Color(0, 0, 0, 30);           // Ombre légère
    
    // Dégradés
    public static Color[] getPrimaryGradient() {
        return new Color[]{PRIMARY, PRIMARY_LIGHT};
    }
    
    public static Color[] getAccentGradient() {
        return new Color[]{ACCENT, ACCENT_DARK};
    }
    
    public static Color[] getSuccessGradient() {
        return new Color[]{new Color(56, 193, 114), SUCCESS};
    }
}













