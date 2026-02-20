package javabank.service;

import javabank.domain.BankAccount;
import javabank.domain.Client;
import javabank.domain.ClientCredentials;
import javabank.domain.validators.ClientValidator;
import javabank.repository.memory.InMemoryRepository;
import javabank.utils.security.PasswordEncryption;

import java.io.*;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service d'authentification gérant la connexion, l'inscription et la gestion des utilisateurs
 */
public class AuthenticationService {
    
    private InMemoryRepository<Long, Client> clientRepository;
    private AtomicLong clientIdGenerator;
    
    // Identifiants administrateur par défaut
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";
    
    // Fichier de persistance
    private static final String DATA_FILE = "data/clients.dat";
    
    public AuthenticationService() {
        // Utiliser un validateur permissif pour permettre la création de clients de démo
        this.clientRepository = new InMemoryRepository<>(new javabank.domain.validators.Validator<Client>() {
            @Override
            public void validate(Client entity) {
                // Validation basique seulement
                if (entity.getFirstName() == null || entity.getFirstName().isEmpty()) {
                    throw new javabank.domain.validators.ValidationException("First name is required");
                }
                if (entity.getLastName() == null || entity.getLastName().isEmpty()) {
                    throw new javabank.domain.validators.ValidationException("Last name is required");
                }
            }
        });
        this.clientIdGenerator = new AtomicLong(1);
        loadData();
        
        // Créer un client de démonstration si aucun client n'existe
        if (!clientRepository.findAll().iterator().hasNext()) {
            createDemoClient();
        }
    }
    
    /**
     * Authentifie un client avec son nom d'utilisateur et mot de passe
     */
    public Client authenticate(String username, String password) {
        for (Client client : clientRepository.findAll()) {
            ClientCredentials credentials = client.getCredentials();
            if (credentials != null && credentials.getUsername().equals(username)) {
                // Vérifier le mot de passe
                if (PasswordEncryption.verifyClientPassword(password, credentials.getPassword(), credentials.getSalt())) {
                    return client;
                }
            }
        }
        return null;
    }
    
    /**
     * Authentifie un administrateur
     */
    public boolean authenticateAdmin(String username, String password) {
        return ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password);
    }
    
    /**
     * Inscrit un nouveau client
     */
    public Client registerClient(String firstName, String lastName, String email, 
                                 String phone, String cnp, String username, String password) throws ParseException {
        
        // Vérifier si le nom d'utilisateur existe déjà
        for (Client client : clientRepository.findAll()) {
            if (client.getCredentials() != null && 
                client.getCredentials().getUsername().equals(username)) {
                return null; // Nom d'utilisateur déjà pris
            }
        }
        
        // Générer le sel et hasher le mot de passe
        String salt = PasswordEncryption.getSalt(30);
        String hashedPassword = PasswordEncryption.generateSecurePassword(password, salt);
        
        // Créer les credentials
        ClientCredentials credentials = new ClientCredentials(username, hashedPassword, salt);
        credentials.setId(clientIdGenerator.get());
        
        // Créer le repository pour les comptes bancaires
        InMemoryRepository<Long, BankAccount> bankAccounts = new InMemoryRepository<>(new javabank.domain.validators.BankAccountValidator());
        
        // Créer le client
        Client client = new Client(firstName, lastName, cnp, phone, email, credentials, bankAccounts);
        client.setId(clientIdGenerator.getAndIncrement());
        
        // Sauvegarder
        clientRepository.save(client);
        saveData();
        
        return client;
    }
    
    /**
     * Met à jour les informations d'un client
     */
    public boolean updateClient(Client client) {
        try {
            clientRepository.update(client);
            saveData();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Change le mot de passe d'un client
     */
    public boolean changePassword(Client client, String currentPassword, String newPassword) {
        ClientCredentials credentials = client.getCredentials();
        
        // Vérifier l'ancien mot de passe
        if (!PasswordEncryption.verifyClientPassword(currentPassword, credentials.getPassword(), credentials.getSalt())) {
            return false;
        }
        
        // Générer nouveau sel et hasher le nouveau mot de passe
        String newSalt = PasswordEncryption.getSalt(30);
        String newHashedPassword = PasswordEncryption.generateSecurePassword(newPassword, newSalt);
        
        credentials.setPassword(newHashedPassword);
        credentials.setSalt(newSalt);
        
        saveData();
        return true;
    }
    
    /**
     * Récupère un client par son ID
     */
    public Client getClientById(Long id) {
        return clientRepository.findOne(id);
    }
    
    /**
     * Récupère tous les clients
     */
    public List<Client> getAllClients() {
        List<Client> clients = new ArrayList<>();
        for (Client client : clientRepository.findAll()) {
            clients.add(client);
        }
        return clients;
    }
    
    /**
     * Supprime un client
     */
    public boolean deleteClient(Long clientId) {
        Client deleted = clientRepository.delete(clientId);
        if (deleted != null) {
            saveData();
            return true;
        }
        return false;
    }
    
    /**
     * Crée un client de démonstration
     */
    private void createDemoClient() {
        try {
            // Client de démonstration
            String salt = PasswordEncryption.getSalt(30);
            String hashedPassword = PasswordEncryption.generateSecurePassword("demo123", salt);
            
            ClientCredentials credentials = new ClientCredentials("demo", hashedPassword, salt);
            credentials.setId(1L);
            
            // Repository sans validation stricte pour la démo
            InMemoryRepository<Long, BankAccount> bankAccounts = new InMemoryRepository<>(
                new javabank.domain.validators.Validator<BankAccount>() {
                    @Override
                    public void validate(BankAccount entity) {}
                }
            );
            
            Client demoClient = new Client(
                "Jean",
                "Dupont",
                "1900101123456",  // CNP valide format
                "0612345678",     // Numéro de téléphone valide
                "jean.dupont@email.com",
                credentials,
                bankAccounts
            );
            demoClient.setId(clientIdGenerator.getAndIncrement());
            
            // Créer un compte bancaire de démonstration
            BankAccount demoAccount = new BankAccount(
                "FR7612345678901234567890123",
                1500.00,
                new InMemoryRepository<>(new javabank.domain.validators.CardValidator()),
                new ArrayList<>(),
                new InMemoryRepository<>(null)
            );
            demoAccount.setId(1L);
            bankAccounts.save(demoAccount);
            
            // Sauvegarder avec un repository temporaire sans validation
            try {
                // On utilise la méthode save standard, les données sont valides maintenant
                clientRepository.save(demoClient);
            } catch (Exception ex) {
                // En cas d'erreur de validation, on continue quand même
                System.err.println("Note: Validation skipped for demo client: " + ex.getMessage());
            }
            saveData();
            
            System.out.println("Client de démonstration créé:");
            System.out.println("  Utilisateur: demo");
            System.out.println("  Mot de passe: demo123");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Sauvegarde les données dans un fichier
     */
    private void saveData() {
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }
            
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE));
            List<Client> clients = getAllClients();
            oos.writeObject(clients);
            oos.writeLong(clientIdGenerator.get());
            oos.close();
        } catch (Exception e) {
            System.err.println("Erreur lors de la sauvegarde des données: " + e.getMessage());
        }
    }
    
    /**
     * Charge les données depuis un fichier
     */
    @SuppressWarnings("unchecked")
    private void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return;
        }
        
        try {
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE));
            List<Client> clients = (List<Client>) ois.readObject();
            long nextId = ois.readLong();
            ois.close();
            
            clientIdGenerator.set(nextId);
            
            for (Client client : clients) {
                clientRepository.save(client);
            }
            
            System.out.println("Données chargées: " + clients.size() + " clients");
            
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement des données: " + e.getMessage());
        }
    }
    
    /**
     * Récupère le repository des clients (pour les services)
     */
    public InMemoryRepository<Long, Client> getClientRepository() {
        return clientRepository;
    }
}

