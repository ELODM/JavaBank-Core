package javabank.service;

import javabank.domain.BankAccount;
import javabank.domain.Card;
import javabank.domain.Client;
import javabank.domain.Tuple;
import javabank.domain.banking.operations.Operation;
import javabank.domain.banking.operations.TransactionRecord;
import javabank.domain.validators.BankAccountValidator;
import javabank.domain.validators.CardValidator;
import javabank.repository.memory.InMemoryRepository;

import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service gérant les opérations bancaires (dépôt, retrait, virement)
 */
public class BankingOperationService {
    
    private List<TransactionRecord> transactionHistory;
    private AtomicLong transactionIdGenerator;
    private AtomicLong accountIdGenerator;
    
    private static final String TRANSACTIONS_FILE = "data/transactions.dat";
    
    public BankingOperationService() {
        this.transactionHistory = new ArrayList<>();
        this.transactionIdGenerator = new AtomicLong(1);
        this.accountIdGenerator = new AtomicLong(1);
        loadTransactions();
    }
    
    /**
     * Crée un nouveau compte bancaire pour un client
     */
    public BankAccount createAccount(Client client, String accountType) throws Exception {
        if (client == null || client.getBankAccounts() == null) {
            throw new Exception("Client invalide");
        }
        
        // Générer un IBAN unique
        String iban = generateIBAN();
        
        // Créer le compte
        InMemoryRepository<Long, Card> validCards = new InMemoryRepository<>(new CardValidator());
        List<Class<? extends Operation>> validOperations = new ArrayList<>();
        InMemoryRepository<Long, Tuple<Operation, Card>> bankingOperations = new InMemoryRepository<>(null);
        
        BankAccount account = new BankAccount(iban, 0.0, validCards, validOperations, bankingOperations);
        account.setId(accountIdGenerator.getAndIncrement());
        
        // Bonus de bienvenue pour le premier compte
        boolean isFirstAccount = true;
        for (BankAccount acc : client.getBankAccounts().findAll()) {
            isFirstAccount = false;
            break;
        }
        
        if (isFirstAccount) {
            account.setBalance(50.0); // Bonus de bienvenue
            
            // Enregistrer la transaction de bonus
            TransactionRecord bonusRecord = new TransactionRecord(
                transactionIdGenerator.getAndIncrement(),
                client.getId(),
                iban,
                "deposit",
                50.0,
                "Bonus de bienvenue",
                "Complété"
            );
            transactionHistory.add(bonusRecord);
        }
        
        // Ajouter le compte au client
        client.getBankAccounts().save(account);
        
        saveTransactions();
        
        return account;
    }
    
    /**
     * Effectue un dépôt sur un compte
     */
    public boolean deposit(BankAccount account, double amount, String description) {
        if (account == null || amount <= 0) {
            return false;
        }
        
        try {
            account.setBalance(account.getBalance() + amount);
            
            // Enregistrer la transaction
            TransactionRecord record = new TransactionRecord(
                transactionIdGenerator.getAndIncrement(),
                null, // Client ID sera mis à jour si nécessaire
                account.getIbanCode(),
                "deposit",
                amount,
                description.isEmpty() ? "Dépôt d'espèces" : description,
                "Complété"
            );
            transactionHistory.add(record);
            
            saveTransactions();
            return true;
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Effectue un retrait sur un compte
     */
    public boolean withdraw(BankAccount account, double amount, String description) {
        if (account == null || amount <= 0 || account.getBalance() < amount) {
            return false;
        }
        
        try {
            account.setBalance(account.getBalance() - amount);
            
            // Enregistrer la transaction
            TransactionRecord record = new TransactionRecord(
                transactionIdGenerator.getAndIncrement(),
                null,
                account.getIbanCode(),
                "withdraw",
                amount,
                description.isEmpty() ? "Retrait d'espèces" : description,
                "Complété"
            );
            transactionHistory.add(record);
            
            saveTransactions();
            return true;
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Effectue un virement entre comptes
     */
    public boolean transfer(BankAccount sourceAccount, String recipientIban, double amount, String description) {
        if (sourceAccount == null || amount <= 0 || sourceAccount.getBalance() < amount) {
            return false;
        }
        
        if (recipientIban == null || recipientIban.trim().isEmpty()) {
            return false;
        }
        
        try {
            // Débiter le compte source
            sourceAccount.setBalance(sourceAccount.getBalance() - amount);
            
            // Enregistrer la transaction
            TransactionRecord record = new TransactionRecord(
                transactionIdGenerator.getAndIncrement(),
                null,
                sourceAccount.getIbanCode(),
                "transfer",
                amount,
                description.isEmpty() ? "Virement vers " + recipientIban : description,
                "Complété"
            );
            transactionHistory.add(record);
            
            saveTransactions();
            return true;
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Récupère l'historique des transactions d'un client
     */
    public List<TransactionRecord> getTransactionHistory(Client client) {
        List<TransactionRecord> clientTransactions = new ArrayList<>();
        
        if (client == null || client.getBankAccounts() == null) {
            return clientTransactions;
        }
        
        // Récupérer les IBANs du client
        Set<String> clientIbans = new HashSet<>();
        for (BankAccount account : client.getBankAccounts().findAll()) {
            clientIbans.add(account.getIbanCode());
        }
        
        // Filtrer les transactions
        for (TransactionRecord record : transactionHistory) {
            if (clientIbans.contains(record.getAccountIban())) {
                clientTransactions.add(record);
            }
        }
        
        // Trier par date décroissante
        clientTransactions.sort((a, b) -> b.getDate().compareTo(a.getDate()));
        
        return clientTransactions;
    }
    
    /**
     * Récupère toutes les transactions (pour l'admin)
     */
    public List<TransactionRecord> getAllTransactions() {
        List<TransactionRecord> all = new ArrayList<>(transactionHistory);
        all.sort((a, b) -> b.getDate().compareTo(a.getDate()));
        return all;
    }
    
    /**
     * Génère un IBAN unique
     */
    private String generateIBAN() {
        Random random = new Random();
        StringBuilder iban = new StringBuilder("FR76 ");
        
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 4; j++) {
                iban.append(random.nextInt(10));
            }
            if (i < 4) iban.append(" ");
        }
        
        iban.append(" ");
        for (int i = 0; i < 3; i++) {
            iban.append(random.nextInt(10));
        }
        
        return iban.toString();
    }
    
    /**
     * Sauvegarde les transactions
     */
    private void saveTransactions() {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }
            
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(TRANSACTIONS_FILE));
            oos.writeObject(transactionHistory);
            oos.writeLong(transactionIdGenerator.get());
            oos.writeLong(accountIdGenerator.get());
            oos.close();
        } catch (Exception e) {
            System.err.println("Erreur lors de la sauvegarde des transactions: " + e.getMessage());
        }
    }
    
    /**
     * Charge les transactions
     */
    @SuppressWarnings("unchecked")
    private void loadTransactions() {
        File file = new File(TRANSACTIONS_FILE);
        if (!file.exists()) {
            return;
        }
        
        try {
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream(TRANSACTIONS_FILE));
            transactionHistory = (List<TransactionRecord>) ois.readObject();
            transactionIdGenerator.set(ois.readLong());
            accountIdGenerator.set(ois.readLong());
            ois.close();
            
            System.out.println("Transactions chargées: " + transactionHistory.size());
            
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement des transactions: " + e.getMessage());
            transactionHistory = new ArrayList<>();
        }
    }
}













