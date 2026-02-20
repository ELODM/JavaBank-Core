package javabank.console;

import javabank.gui.MainFrame;

import javax.swing.*;
import java.io.IOException;

/**
 * Point d'entrée principal de l'application JavaBank
 * Lance l'interface graphique Swing moderne
 */
public class Main {
    public static void main(String[] args) throws IOException {
        // Configuration du Look and Feel système
        try {
            // Tenter d'utiliser le look and feel du système
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            // Configuration pour un meilleur rendu
            System.setProperty("awt.useSystemAAFontSettings", "on");
            System.setProperty("swing.aatext", "true");
            
        } catch (Exception e) {
            System.err.println("Impossible de configurer le Look and Feel: " + e.getMessage());
        }
        
        // Lancement de l'application sur l'Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);
                
                System.out.println("===========================================");
                System.out.println("       JavaBank - Application démarrée     ");
                System.out.println("===========================================");
                System.out.println("");
                System.out.println("Identifiants de démonstration:");
                System.out.println("  Utilisateur: demo");
                System.out.println("  Mot de passe: demo123");
                System.out.println("");
                System.out.println("Identifiants administrateur:");
                System.out.println("  Utilisateur: admin");
                System.out.println("  Mot de passe: admin123");
                System.out.println("===========================================");
                
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, 
                    "Erreur lors du démarrage de l'application:\n" + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
