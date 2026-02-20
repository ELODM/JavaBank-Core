package javabank.utils.export;

import javabank.database.entity.BankAccountEntity;
import javabank.database.entity.TransactionEntity;
import javabank.database.entity.User;

import java.io.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Service d'export des données en différents formats
 * Supporte CSV et génération de relevés
 */
public class ExportService {
    
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private static final SimpleDateFormat FILE_DATE_FORMAT = new SimpleDateFormat("yyyyMMdd_HHmmss");
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.FRANCE);
    
    /**
     * Exporte les transactions en CSV
     */
    public static void exportTransactionsToCSV(List<TransactionEntity> transactions, String filePath) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // En-tête
            writer.println("ID,Date,Type,Montant,Solde Après,Description,IBAN Destinataire,Statut");
            
            // Données
            for (TransactionEntity t : transactions) {
                writer.printf("%d,%s,%s,%.2f,%.2f,\"%s\",\"%s\",%s%n",
                    t.getId(),
                    t.getCreatedAt() != null ? DATE_FORMAT.format(t.getCreatedAt()) : "",
                    t.getTransactionTypeLabel(),
                    t.getAmount(),
                    t.getBalanceAfter(),
                    escapeCSV(t.getDescription()),
                    t.getRecipientIban() != null ? t.getRecipientIban() : "",
                    t.getStatusLabel()
                );
            }
        }
    }
    
    /**
     * Exporte les comptes en CSV
     */
    public static void exportAccountsToCSV(List<BankAccountEntity> accounts, String filePath) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // En-tête
            writer.println("ID,IBAN,Type,Solde,Devise,Actif,Date Création");
            
            // Données
            for (BankAccountEntity a : accounts) {
                writer.printf("%d,%s,%s,%.2f,%s,%s,%s%n",
                    a.getId(),
                    a.getFormattedIban(),
                    a.getAccountTypeLabel(),
                    a.getBalance(),
                    a.getCurrency(),
                    a.isActive() ? "Oui" : "Non",
                    a.getCreatedAt() != null ? DATE_FORMAT.format(a.getCreatedAt()) : ""
                );
            }
        }
    }
    
    /**
     * Exporte les utilisateurs en CSV (pour admin)
     */
    public static void exportUsersToCSV(List<User> users, String filePath) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // En-tête
            writer.println("ID,Nom d'utilisateur,Prénom,Nom,Email,Téléphone,Rôle,Actif,Date Inscription,Dernière Connexion");
            
            // Données
            for (User u : users) {
                writer.printf("%d,%s,%s,%s,%s,%s,%s,%s,%s,%s%n",
                    u.getId(),
                    escapeCSV(u.getUsername()),
                    escapeCSV(u.getFirstName()),
                    escapeCSV(u.getLastName()),
                    escapeCSV(u.getEmail()),
                    u.getPhone() != null ? u.getPhone() : "",
                    u.getRoleName() != null ? u.getRoleName() : "",
                    u.isActive() ? "Oui" : "Non",
                    u.getCreatedAt() != null ? DATE_FORMAT.format(u.getCreatedAt()) : "",
                    u.getLastLogin() != null ? DATE_FORMAT.format(u.getLastLogin()) : "Jamais"
                );
            }
        }
    }
    
    /**
     * Génère un relevé de compte en format texte (pseudo-PDF)
     */
    public static void generateAccountStatement(User user, BankAccountEntity account, 
                                                 List<TransactionEntity> transactions, 
                                                 String filePath) throws IOException {
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            String separator = "═".repeat(80);
            String thinSeparator = "─".repeat(80);
            
            // En-tête
            writer.println(separator);
            writer.println("                            JAVABANK - RELEVÉ DE COMPTE");
            writer.println(separator);
            writer.println();
            
            // Informations client
            writer.println("TITULAIRE DU COMPTE");
            writer.println(thinSeparator);
            writer.printf("Nom complet    : %s %s%n", user.getFirstName(), user.getLastName());
            writer.printf("Email          : %s%n", user.getEmail());
            writer.printf("Téléphone      : %s%n", user.getPhone() != null ? user.getPhone() : "Non renseigné");
            writer.println();
            
            // Informations compte
            writer.println("INFORMATIONS DU COMPTE");
            writer.println(thinSeparator);
            writer.printf("IBAN           : %s%n", account.getFormattedIban());
            writer.printf("Type de compte : %s%n", account.getAccountTypeLabel());
            writer.printf("Devise         : %s%n", account.getCurrency());
            writer.printf("Date ouverture : %s%n", 
                account.getCreatedAt() != null ? DATE_FORMAT.format(account.getCreatedAt()) : "N/A");
            writer.println();
            
            // Solde
            writer.println("SOLDE ACTUEL");
            writer.println(thinSeparator);
            writer.printf("               %s%n", CURRENCY_FORMAT.format(account.getBalance()));
            writer.println();
            
            // Historique des transactions
            writer.println("HISTORIQUE DES TRANSACTIONS");
            writer.println(thinSeparator);
            writer.printf("%-20s %-15s %15s %15s%n", "Date", "Type", "Montant", "Solde");
            writer.println(thinSeparator);
            
            if (transactions.isEmpty()) {
                writer.println("                    Aucune transaction trouvée");
            } else {
                for (TransactionEntity t : transactions) {
                    String date = t.getCreatedAt() != null ? DATE_FORMAT.format(t.getCreatedAt()) : "";
                    String type = t.getTransactionTypeLabel();
                    String amount = (t.isCredit() ? "+" : "-") + CURRENCY_FORMAT.format(t.getAmount());
                    String balance = CURRENCY_FORMAT.format(t.getBalanceAfter());
                    
                    writer.printf("%-20s %-15s %15s %15s%n", date, type, amount, balance);
                    
                    if (t.getDescription() != null && !t.getDescription().isEmpty()) {
                        writer.printf("    └─ %s%n", t.getDescription());
                    }
                }
            }
            
            writer.println();
            writer.println(thinSeparator);
            
            // Statistiques
            BigDecimal totalDeposits = BigDecimal.ZERO;
            BigDecimal totalWithdrawals = BigDecimal.ZERO;
            
            for (TransactionEntity t : transactions) {
                if (t.isCredit()) {
                    totalDeposits = totalDeposits.add(t.getAmount());
                } else {
                    totalWithdrawals = totalWithdrawals.add(t.getAmount());
                }
            }
            
            writer.println("RÉSUMÉ");
            writer.println(thinSeparator);
            writer.printf("Total des entrées  : %s%n", CURRENCY_FORMAT.format(totalDeposits));
            writer.printf("Total des sorties  : %s%n", CURRENCY_FORMAT.format(totalWithdrawals));
            writer.printf("Nombre d'opérations: %d%n", transactions.size());
            writer.println();
            
            // Pied de page
            writer.println(separator);
            writer.printf("Document généré le %s%n", DATE_FORMAT.format(new Date()));
            writer.println("Ce document est un relevé informatif - JavaBank ©2026");
            writer.println(separator);
        }
    }
    
    /**
     * Génère un rapport administrateur
     */
    public static void generateAdminReport(List<User> users, List<BankAccountEntity> accounts,
                                           List<TransactionEntity> recentTransactions,
                                           String filePath) throws IOException {
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            String separator = "═".repeat(80);
            String thinSeparator = "─".repeat(80);
            
            // En-tête
            writer.println(separator);
            writer.println("                         JAVABANK - RAPPORT ADMINISTRATEUR");
            writer.printf("                           Généré le %s%n", DATE_FORMAT.format(new Date()));
            writer.println(separator);
            writer.println();
            
            // Statistiques générales
            writer.println("STATISTIQUES GÉNÉRALES");
            writer.println(thinSeparator);
            writer.printf("Nombre total d'utilisateurs : %d%n", users.size());
            writer.printf("Nombre total de comptes     : %d%n", accounts.size());
            writer.printf("Nombre de transactions      : %d%n", recentTransactions.size());
            
            // Calculer les totaux
            BigDecimal totalFunds = BigDecimal.ZERO;
            for (BankAccountEntity a : accounts) {
                totalFunds = totalFunds.add(a.getBalance());
            }
            writer.printf("Fonds totaux gérés          : %s%n", CURRENCY_FORMAT.format(totalFunds));
            
            long activeUsers = users.stream().filter(User::isActive).count();
            writer.printf("Utilisateurs actifs         : %d%n", activeUsers);
            writer.println();
            
            // Top utilisateurs par solde
            writer.println("TOP 10 CLIENTS PAR SOLDE");
            writer.println(thinSeparator);
            // Note: Implémenter le tri et l'affichage
            writer.println("(Fonctionnalité à implémenter)");
            writer.println();
            
            // Transactions récentes
            writer.println("10 DERNIÈRES TRANSACTIONS");
            writer.println(thinSeparator);
            writer.printf("%-12s %-20s %-15s %15s%n", "ID", "Date", "Type", "Montant");
            writer.println(thinSeparator);
            
            int count = 0;
            for (TransactionEntity t : recentTransactions) {
                if (count >= 10) break;
                writer.printf("%-12d %-20s %-15s %15s%n",
                    t.getId(),
                    t.getCreatedAt() != null ? DATE_FORMAT.format(t.getCreatedAt()) : "",
                    t.getTransactionTypeLabel(),
                    CURRENCY_FORMAT.format(t.getAmount())
                );
                count++;
            }
            
            writer.println();
            writer.println(separator);
            writer.println("Fin du rapport");
            writer.println(separator);
        }
    }
    
    /**
     * Génère un nom de fichier avec timestamp
     */
    public static String generateFileName(String prefix, String extension) {
        return prefix + "_" + FILE_DATE_FORMAT.format(new Date()) + "." + extension;
    }
    
    /**
     * Échappe les caractères spéciaux pour CSV
     */
    private static String escapeCSV(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"").replace("\n", " ").replace("\r", "");
    }
}













