package javabank.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Gestionnaire de connexions à la base de données MySQL
 * Implémente un pool de connexions simple pour de meilleures performances
 * 
 * Pattern: Singleton + Connection Pool
 */
public class DatabaseConnection {
    
    private static DatabaseConnection instance;
    private BlockingQueue<Connection> connectionPool;
    private DatabaseConfig config;
    private boolean initialized = false;
    
    private DatabaseConnection() {
        config = DatabaseConfig.getInstance();
        initializePool();
    }
    
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    /**
     * Initialise le pool de connexions
     */
    private void initializePool() {
        try {
            // Charger le driver MySQL
            Class.forName(config.getDriver());
            
            int poolSize = config.getMaxPoolSize();
            connectionPool = new ArrayBlockingQueue<>(poolSize);
            
            // Créer les connexions initiales
            for (int i = 0; i < config.getMinPoolSize(); i++) {
                connectionPool.offer(createConnection());
            }
            
            initialized = true;
            System.out.println("[DatabaseConnection] Pool de connexions initialisé (" + 
                              config.getMinPoolSize() + "/" + poolSize + " connexions)");
            
            // Initialiser le schéma de la base
            initializeSchema();
            
        } catch (ClassNotFoundException e) {
            System.err.println("[DatabaseConnection] Driver MySQL non trouvé: " + e.getMessage());
            System.err.println("[DatabaseConnection] Assurez-vous que mysql-connector-java est dans le classpath");
            initialized = false;
        } catch (SQLException e) {
            System.err.println("[DatabaseConnection] Erreur de connexion MySQL: " + e.getMessage());
            initialized = false;
        }
    }
    
    /**
     * Crée une nouvelle connexion à la base de données
     */
    private Connection createConnection() throws SQLException {
        return DriverManager.getConnection(
            config.getUrl(),
            config.getUser(),
            config.getPassword()
        );
    }
    
    /**
     * Obtient une connexion du pool
     */
    public Connection getConnection() throws SQLException {
        if (!initialized) {
            throw new SQLException("Le pool de connexions n'est pas initialisé");
        }
        
        Connection conn = connectionPool.poll();
        
        if (conn == null || conn.isClosed()) {
            conn = createConnection();
        }
        
        return conn;
    }
    
    /**
     * Retourne une connexion au pool
     */
    public void releaseConnection(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    if (connectionPool.size() < config.getMaxPoolSize()) {
                        connectionPool.offer(connection);
                    } else {
                        connection.close();
                    }
                }
            } catch (SQLException e) {
                System.err.println("[DatabaseConnection] Erreur lors de la libération de connexion: " + e.getMessage());
            }
        }
    }
    
    /**
     * Vérifie si la connexion est disponible
     */
    public boolean isAvailable() {
        return initialized;
    }
    
    /**
     * Initialise le schéma de la base de données
     */
    private void initializeSchema() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Table des rôles
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS roles (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    name VARCHAR(50) NOT NULL UNIQUE,
                    description VARCHAR(255),
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);
            
            // Table des utilisateurs/clients
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    username VARCHAR(50) NOT NULL UNIQUE,
                    password_hash VARCHAR(255) NOT NULL,
                    salt VARCHAR(100) NOT NULL,
                    first_name VARCHAR(100) NOT NULL,
                    last_name VARCHAR(100) NOT NULL,
                    email VARCHAR(255) NOT NULL UNIQUE,
                    phone VARCHAR(20),
                    cnp VARCHAR(20),
                    role_id INT DEFAULT 2,
                    is_active BOOLEAN DEFAULT TRUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    last_login TIMESTAMP NULL,
                    FOREIGN KEY (role_id) REFERENCES roles(id)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);
            
            // Index pour les recherches
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_users_email ON users(email)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_users_username ON users(username)");
            
            // Table des comptes bancaires
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS bank_accounts (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    user_id BIGINT NOT NULL,
                    iban VARCHAR(34) NOT NULL UNIQUE,
                    account_type ENUM('COURANT', 'EPARGNE', 'ENTREPRISE') DEFAULT 'COURANT',
                    balance DECIMAL(15, 2) DEFAULT 0.00,
                    currency VARCHAR(3) DEFAULT 'EUR',
                    is_active BOOLEAN DEFAULT TRUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);
            
            // Index pour les comptes
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_accounts_user ON bank_accounts(user_id)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_accounts_iban ON bank_accounts(iban)");
            
            // Table des transactions
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS transactions (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    account_id BIGINT NOT NULL,
                    transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_OUT', 'TRANSFER_IN') NOT NULL,
                    amount DECIMAL(15, 2) NOT NULL,
                    balance_after DECIMAL(15, 2) NOT NULL,
                    description VARCHAR(500),
                    recipient_iban VARCHAR(34),
                    status ENUM('PENDING', 'COMPLETED', 'FAILED', 'CANCELLED') DEFAULT 'COMPLETED',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (account_id) REFERENCES bank_accounts(id) ON DELETE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);
            
            // Index pour les transactions
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_transactions_account ON transactions(account_id)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_transactions_date ON transactions(created_at)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_transactions_type ON transactions(transaction_type)");
            
            // Table des cartes bancaires
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS cards (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    account_id BIGINT NOT NULL,
                    card_number VARCHAR(19) NOT NULL,
                    card_holder VARCHAR(100) NOT NULL,
                    expiry_date DATE NOT NULL,
                    cvv_hash VARCHAR(255) NOT NULL,
                    pin_hash VARCHAR(255) NOT NULL,
                    card_type ENUM('DEBIT', 'CREDIT', 'PREPAID') DEFAULT 'DEBIT',
                    is_active BOOLEAN DEFAULT TRUE,
                    daily_limit DECIMAL(10, 2) DEFAULT 1000.00,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (account_id) REFERENCES bank_accounts(id) ON DELETE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);
            
            // Table des logs d'audit
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS audit_logs (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    user_id BIGINT,
                    action VARCHAR(100) NOT NULL,
                    entity_type VARCHAR(50),
                    entity_id BIGINT,
                    old_value TEXT,
                    new_value TEXT,
                    ip_address VARCHAR(45),
                    user_agent VARCHAR(255),
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);
            
            // Index pour l'audit
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_audit_user ON audit_logs(user_id)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_audit_date ON audit_logs(created_at)");
            
            // Table des notifications
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS notifications (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    user_id BIGINT NOT NULL,
                    title VARCHAR(200) NOT NULL,
                    message TEXT NOT NULL,
                    type ENUM('INFO', 'WARNING', 'SUCCESS', 'ERROR') DEFAULT 'INFO',
                    is_read BOOLEAN DEFAULT FALSE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);
            
            // Insérer les rôles par défaut
            stmt.executeUpdate("""
                INSERT IGNORE INTO roles (id, name, description) VALUES
                (1, 'ADMIN', 'Administrateur système avec tous les droits'),
                (2, 'CLIENT', 'Client standard de la banque'),
                (3, 'MANAGER', 'Gestionnaire de comptes')
            """);
            
            System.out.println("[DatabaseConnection] Schéma de base de données initialisé avec succès");
            
            releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[DatabaseConnection] Erreur lors de l'initialisation du schéma: " + e.getMessage());
        }
    }
    
    /**
     * Ferme toutes les connexions du pool
     */
    public void closeAllConnections() {
        for (Connection conn : connectionPool) {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("[DatabaseConnection] Erreur lors de la fermeture: " + e.getMessage());
            }
        }
        connectionPool.clear();
        System.out.println("[DatabaseConnection] Toutes les connexions fermées");
    }
}













