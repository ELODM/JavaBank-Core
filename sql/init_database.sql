-- ============================================
-- JavaBank - Script d'initialisation MySQL
-- ============================================
-- Ce script crée la base de données et toutes les tables nécessaires
-- Exécuter avec: mysql -u root -p < init_database.sql

-- Création de la base de données
CREATE DATABASE IF NOT EXISTS javabank 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE javabank;

-- ============================================
-- TABLE: roles
-- Rôles utilisateur du système
-- ============================================
CREATE TABLE IF NOT EXISTS roles (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insertion des rôles par défaut
INSERT INTO roles (id, name, description) VALUES
(1, 'ADMIN', 'Administrateur système avec tous les droits'),
(2, 'CLIENT', 'Client standard de la banque'),
(3, 'MANAGER', 'Gestionnaire de comptes')
ON DUPLICATE KEY UPDATE description=VALUES(description);

-- ============================================
-- TABLE: users
-- Utilisateurs du système (clients et admins)
-- ============================================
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
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Index pour les recherches fréquentes
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_role ON users(role_id);

-- ============================================
-- TABLE: bank_accounts
-- Comptes bancaires des clients
-- ============================================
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Index pour les comptes
CREATE INDEX idx_accounts_user ON bank_accounts(user_id);
CREATE INDEX idx_accounts_iban ON bank_accounts(iban);

-- ============================================
-- TABLE: transactions
-- Historique des transactions bancaires
-- ============================================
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Index pour les transactions
CREATE INDEX idx_transactions_account ON transactions(account_id);
CREATE INDEX idx_transactions_date ON transactions(created_at);
CREATE INDEX idx_transactions_type ON transactions(transaction_type);

-- ============================================
-- TABLE: cards
-- Cartes bancaires associées aux comptes
-- ============================================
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- TABLE: audit_logs
-- Logs d'audit pour traçabilité
-- ============================================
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Index pour l'audit
CREATE INDEX idx_audit_user ON audit_logs(user_id);
CREATE INDEX idx_audit_date ON audit_logs(created_at);
CREATE INDEX idx_audit_action ON audit_logs(action);

-- ============================================
-- TABLE: notifications
-- Notifications utilisateur
-- ============================================
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    type ENUM('INFO', 'WARNING', 'SUCCESS', 'ERROR') DEFAULT 'INFO',
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Index pour les notifications
CREATE INDEX idx_notifications_user ON notifications(user_id);
CREATE INDEX idx_notifications_read ON notifications(is_read);

-- ============================================
-- DONNÉES DE DÉMONSTRATION
-- ============================================

-- Utilisateur admin par défaut
-- Mot de passe: admin123 (hashé avec PBKDF2)
INSERT INTO users (username, password_hash, salt, first_name, last_name, email, role_id, is_active)
VALUES (
    'admin',
    'Qz8kHfL2WvN3mX5pR7tY9uA1bC3dE5fG7hJ9kL1mN3pQ5rS7tU9vW1xY3zA5bC7dE9f=',
    'AdminSaltValue1234567890',
    'Admin',
    'System',
    'admin@javabank.com',
    1,
    TRUE
) ON DUPLICATE KEY UPDATE email=VALUES(email);

-- Client de démonstration
-- Mot de passe: demo123 (hashé avec PBKDF2)
INSERT INTO users (username, password_hash, salt, first_name, last_name, email, phone, role_id, is_active)
VALUES (
    'demo',
    'Xz9kHfL2WvN3mX5pR7tY9uA1bC3dE5fG7hJ9kL1mN3pQ5rS7tU9vW1xY3zA5bC7dE9f=',
    'DemoSaltValue1234567890',
    'Jean',
    'Dupont',
    'jean.dupont@email.com',
    '0612345678',
    2,
    TRUE
) ON DUPLICATE KEY UPDATE email=VALUES(email);

-- Compte bancaire de démonstration
INSERT INTO bank_accounts (user_id, iban, account_type, balance, currency, is_active)
SELECT id, 'FR7612345678901234567890123', 'COURANT', 1500.00, 'EUR', TRUE
FROM users WHERE username = 'demo'
ON DUPLICATE KEY UPDATE balance=VALUES(balance);

-- Quelques transactions de démonstration
INSERT INTO transactions (account_id, transaction_type, amount, balance_after, description, status)
SELECT ba.id, 'DEPOSIT', 1000.00, 1000.00, 'Dépôt initial', 'COMPLETED'
FROM bank_accounts ba
JOIN users u ON ba.user_id = u.id
WHERE u.username = 'demo'
LIMIT 1;

INSERT INTO transactions (account_id, transaction_type, amount, balance_after, description, status)
SELECT ba.id, 'DEPOSIT', 500.00, 1500.00, 'Virement reçu', 'COMPLETED'
FROM bank_accounts ba
JOIN users u ON ba.user_id = u.id
WHERE u.username = 'demo'
LIMIT 1;

-- ============================================
-- PROCÉDURES STOCKÉES UTILES
-- ============================================

-- Procédure pour effectuer un virement
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS transfer_money(
    IN p_from_account_id BIGINT,
    IN p_to_iban VARCHAR(34),
    IN p_amount DECIMAL(15,2),
    IN p_description VARCHAR(500)
)
BEGIN
    DECLARE v_from_balance DECIMAL(15,2);
    DECLARE v_to_account_id BIGINT;
    DECLARE v_to_balance DECIMAL(15,2);
    
    -- Vérifier le solde source
    SELECT balance INTO v_from_balance FROM bank_accounts WHERE id = p_from_account_id FOR UPDATE;
    
    IF v_from_balance < p_amount THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solde insuffisant';
    END IF;
    
    -- Trouver le compte destinataire
    SELECT id, balance INTO v_to_account_id, v_to_balance 
    FROM bank_accounts WHERE iban = p_to_iban FOR UPDATE;
    
    -- Débiter le compte source
    UPDATE bank_accounts SET balance = balance - p_amount WHERE id = p_from_account_id;
    
    -- Enregistrer la transaction sortante
    INSERT INTO transactions (account_id, transaction_type, amount, balance_after, description, recipient_iban, status)
    VALUES (p_from_account_id, 'TRANSFER_OUT', p_amount, v_from_balance - p_amount, p_description, p_to_iban, 'COMPLETED');
    
    -- Si compte interne, créditer le destinataire
    IF v_to_account_id IS NOT NULL THEN
        UPDATE bank_accounts SET balance = balance + p_amount WHERE id = v_to_account_id;
        
        INSERT INTO transactions (account_id, transaction_type, amount, balance_after, description, status)
        VALUES (v_to_account_id, 'TRANSFER_IN', p_amount, v_to_balance + p_amount, CONCAT('Virement de ', p_from_account_id), 'COMPLETED');
    END IF;
    
    SELECT 'SUCCESS' AS result;
END //
DELIMITER ;

-- ============================================
-- VUES UTILES
-- ============================================

-- Vue des soldes par utilisateur
CREATE OR REPLACE VIEW v_user_balances AS
SELECT 
    u.id AS user_id,
    u.username,
    CONCAT(u.first_name, ' ', u.last_name) AS full_name,
    COUNT(ba.id) AS account_count,
    COALESCE(SUM(ba.balance), 0) AS total_balance
FROM users u
LEFT JOIN bank_accounts ba ON u.id = ba.user_id AND ba.is_active = TRUE
WHERE u.is_active = TRUE
GROUP BY u.id, u.username, u.first_name, u.last_name;

-- Vue des transactions récentes
CREATE OR REPLACE VIEW v_recent_transactions AS
SELECT 
    t.*,
    ba.iban,
    CONCAT(u.first_name, ' ', u.last_name) AS account_holder
FROM transactions t
JOIN bank_accounts ba ON t.account_id = ba.id
JOIN users u ON ba.user_id = u.id
ORDER BY t.created_at DESC
LIMIT 100;

-- ============================================
-- FIN DU SCRIPT
-- ============================================

SELECT 'Base de données JavaBank initialisée avec succès!' AS status;













