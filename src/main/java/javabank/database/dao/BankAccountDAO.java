package javabank.database.dao;

import javabank.database.DatabaseConnection;
import javabank.database.entity.BankAccountEntity;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO pour la gestion des comptes bancaires
 */
public class BankAccountDAO implements GenericDAO<BankAccountEntity, Long> {
    
    private final DatabaseConnection dbConnection;
    
    public BankAccountDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public BankAccountEntity create(BankAccountEntity account) {
        String sql = """
            INSERT INTO bank_accounts (user_id, iban, account_type, balance, currency, is_active)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, account.getUserId());
            stmt.setString(2, account.getIban());
            stmt.setString(3, account.getAccountType());
            stmt.setBigDecimal(4, account.getBalance());
            stmt.setString(5, account.getCurrency());
            stmt.setBoolean(6, account.isActive());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        account.setId(rs.getLong(1));
                    }
                }
            }
            
            dbConnection.releaseConnection(conn);
            return account;
            
        } catch (SQLException e) {
            System.err.println("[BankAccountDAO] Erreur création compte: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public Optional<BankAccountEntity> findById(Long id) {
        String sql = "SELECT * FROM bank_accounts WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    BankAccountEntity account = mapResultSetToAccount(rs);
                    dbConnection.releaseConnection(conn);
                    return Optional.of(account);
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[BankAccountDAO] Erreur recherche par ID: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Trouve un compte par son IBAN
     */
    public Optional<BankAccountEntity> findByIban(String iban) {
        String sql = "SELECT * FROM bank_accounts WHERE iban = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, iban.replaceAll("\\s+", ""));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    BankAccountEntity account = mapResultSetToAccount(rs);
                    dbConnection.releaseConnection(conn);
                    return Optional.of(account);
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[BankAccountDAO] Erreur recherche par IBAN: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Trouve tous les comptes d'un utilisateur
     */
    public List<BankAccountEntity> findByUserId(Long userId) {
        List<BankAccountEntity> accounts = new ArrayList<>();
        String sql = "SELECT * FROM bank_accounts WHERE user_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapResultSetToAccount(rs));
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[BankAccountDAO] Erreur recherche par user: " + e.getMessage());
        }
        
        return accounts;
    }
    
    @Override
    public List<BankAccountEntity> findAll() {
        List<BankAccountEntity> accounts = new ArrayList<>();
        String sql = "SELECT * FROM bank_accounts ORDER BY created_at DESC";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                accounts.add(mapResultSetToAccount(rs));
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[BankAccountDAO] Erreur récupération comptes: " + e.getMessage());
        }
        
        return accounts;
    }
    
    @Override
    public BankAccountEntity update(BankAccountEntity account) {
        String sql = """
            UPDATE bank_accounts SET 
                account_type = ?, balance = ?, currency = ?, is_active = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, account.getAccountType());
            stmt.setBigDecimal(2, account.getBalance());
            stmt.setString(3, account.getCurrency());
            stmt.setBoolean(4, account.isActive());
            stmt.setLong(5, account.getId());
            
            stmt.executeUpdate();
            dbConnection.releaseConnection(conn);
            
            return account;
            
        } catch (SQLException e) {
            System.err.println("[BankAccountDAO] Erreur mise à jour: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Met à jour le solde d'un compte (avec transaction)
     */
    public boolean updateBalance(Long accountId, java.math.BigDecimal newBalance) {
        String sql = "UPDATE bank_accounts SET balance = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setBigDecimal(1, newBalance);
            stmt.setLong(2, accountId);
            
            int rows = stmt.executeUpdate();
            dbConnection.releaseConnection(conn);
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("[BankAccountDAO] Erreur mise à jour solde: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM bank_accounts WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            int rows = stmt.executeUpdate();
            dbConnection.releaseConnection(conn);
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("[BankAccountDAO] Erreur suppression: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM bank_accounts";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                long count = rs.getLong(1);
                dbConnection.releaseConnection(conn);
                return count;
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[BankAccountDAO] Erreur count: " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Compte les comptes d'un utilisateur
     */
    public long countByUserId(Long userId) {
        String sql = "SELECT COUNT(*) FROM bank_accounts WHERE user_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    long count = rs.getLong(1);
                    dbConnection.releaseConnection(conn);
                    return count;
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[BankAccountDAO] Erreur count by user: " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Calcule le solde total d'un utilisateur
     */
    public java.math.BigDecimal getTotalBalance(Long userId) {
        String sql = "SELECT COALESCE(SUM(balance), 0) FROM bank_accounts WHERE user_id = ? AND is_active = TRUE";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    java.math.BigDecimal total = rs.getBigDecimal(1);
                    dbConnection.releaseConnection(conn);
                    return total;
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[BankAccountDAO] Erreur calcul solde total: " + e.getMessage());
        }
        
        return java.math.BigDecimal.ZERO;
    }
    
    @Override
    public boolean exists(Long id) {
        String sql = "SELECT 1 FROM bank_accounts WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                boolean exists = rs.next();
                dbConnection.releaseConnection(conn);
                return exists;
            }
            
        } catch (SQLException e) {
            System.err.println("[BankAccountDAO] Erreur exists: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Convertit un ResultSet en objet BankAccountEntity
     */
    private BankAccountEntity mapResultSetToAccount(ResultSet rs) throws SQLException {
        BankAccountEntity account = new BankAccountEntity();
        account.setId(rs.getLong("id"));
        account.setUserId(rs.getLong("user_id"));
        account.setIban(rs.getString("iban"));
        account.setAccountType(rs.getString("account_type"));
        account.setBalance(rs.getBigDecimal("balance"));
        account.setCurrency(rs.getString("currency"));
        account.setActive(rs.getBoolean("is_active"));
        account.setCreatedAt(rs.getTimestamp("created_at"));
        account.setUpdatedAt(rs.getTimestamp("updated_at"));
        return account;
    }
}













