package javabank.database.dao;

import javabank.database.DatabaseConnection;
import javabank.database.entity.TransactionEntity;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO pour la gestion des transactions bancaires
 */
public class TransactionDAO implements GenericDAO<TransactionEntity, Long> {
    
    private final DatabaseConnection dbConnection;
    
    public TransactionDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public TransactionEntity create(TransactionEntity transaction) {
        String sql = """
            INSERT INTO transactions (account_id, transaction_type, amount, balance_after, 
                                      description, recipient_iban, status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, transaction.getAccountId());
            stmt.setString(2, transaction.getTransactionType());
            stmt.setBigDecimal(3, transaction.getAmount());
            stmt.setBigDecimal(4, transaction.getBalanceAfter());
            stmt.setString(5, transaction.getDescription());
            stmt.setString(6, transaction.getRecipientIban());
            stmt.setString(7, transaction.getStatus());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        transaction.setId(rs.getLong(1));
                    }
                }
            }
            
            dbConnection.releaseConnection(conn);
            return transaction;
            
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Erreur création transaction: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public Optional<TransactionEntity> findById(Long id) {
        String sql = "SELECT * FROM transactions WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    TransactionEntity transaction = mapResultSetToTransaction(rs);
                    dbConnection.releaseConnection(conn);
                    return Optional.of(transaction);
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Erreur recherche par ID: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Trouve les transactions d'un compte
     */
    public List<TransactionEntity> findByAccountId(Long accountId) {
        return findByAccountId(accountId, 100, 0);
    }
    
    /**
     * Trouve les transactions d'un compte avec pagination
     */
    public List<TransactionEntity> findByAccountId(Long accountId, int limit, int offset) {
        List<TransactionEntity> transactions = new ArrayList<>();
        String sql = """
            SELECT * FROM transactions 
            WHERE account_id = ? 
            ORDER BY created_at DESC 
            LIMIT ? OFFSET ?
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, accountId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Erreur recherche par compte: " + e.getMessage());
        }
        
        return transactions;
    }
    
    /**
     * Trouve les transactions d'un utilisateur (tous ses comptes)
     */
    public List<TransactionEntity> findByUserId(Long userId) {
        return findByUserId(userId, 100, 0);
    }
    
    /**
     * Trouve les transactions d'un utilisateur avec pagination
     */
    public List<TransactionEntity> findByUserId(Long userId, int limit, int offset) {
        List<TransactionEntity> transactions = new ArrayList<>();
        String sql = """
            SELECT t.* FROM transactions t
            INNER JOIN bank_accounts ba ON t.account_id = ba.id
            WHERE ba.user_id = ?
            ORDER BY t.created_at DESC
            LIMIT ? OFFSET ?
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Erreur recherche par user: " + e.getMessage());
        }
        
        return transactions;
    }
    
    /**
     * Recherche avancée de transactions avec filtres
     */
    public List<TransactionEntity> search(Long accountId, String transactionType, 
                                          Timestamp startDate, Timestamp endDate,
                                          BigDecimal minAmount, BigDecimal maxAmount,
                                          int limit, int offset) {
        List<TransactionEntity> transactions = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM transactions WHERE 1=1");
        List<Object> params = new ArrayList<>();
        
        if (accountId != null) {
            sql.append(" AND account_id = ?");
            params.add(accountId);
        }
        
        if (transactionType != null && !transactionType.isEmpty()) {
            sql.append(" AND transaction_type = ?");
            params.add(transactionType);
        }
        
        if (startDate != null) {
            sql.append(" AND created_at >= ?");
            params.add(startDate);
        }
        
        if (endDate != null) {
            sql.append(" AND created_at <= ?");
            params.add(endDate);
        }
        
        if (minAmount != null) {
            sql.append(" AND amount >= ?");
            params.add(minAmount);
        }
        
        if (maxAmount != null) {
            sql.append(" AND amount <= ?");
            params.add(maxAmount);
        }
        
        sql.append(" ORDER BY created_at DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Erreur recherche avancée: " + e.getMessage());
        }
        
        return transactions;
    }
    
    @Override
    public List<TransactionEntity> findAll() {
        List<TransactionEntity> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY created_at DESC LIMIT 1000";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Erreur récupération transactions: " + e.getMessage());
        }
        
        return transactions;
    }
    
    @Override
    public TransactionEntity update(TransactionEntity transaction) {
        String sql = "UPDATE transactions SET status = ?, description = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, transaction.getStatus());
            stmt.setString(2, transaction.getDescription());
            stmt.setLong(3, transaction.getId());
            
            stmt.executeUpdate();
            dbConnection.releaseConnection(conn);
            
            return transaction;
            
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Erreur mise à jour: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public boolean delete(Long id) {
        // Les transactions ne devraient pas être supprimées (audit)
        // Mais on garde la méthode pour l'interface
        String sql = "DELETE FROM transactions WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            int rows = stmt.executeUpdate();
            dbConnection.releaseConnection(conn);
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Erreur suppression: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM transactions";
        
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
            System.err.println("[TransactionDAO] Erreur count: " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Compte les transactions d'un compte
     */
    public long countByAccountId(Long accountId) {
        String sql = "SELECT COUNT(*) FROM transactions WHERE account_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, accountId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    long count = rs.getLong(1);
                    dbConnection.releaseConnection(conn);
                    return count;
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Erreur count by account: " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Calcule le total des dépôts d'un compte
     */
    public BigDecimal getTotalDeposits(Long accountId) {
        String sql = """
            SELECT COALESCE(SUM(amount), 0) 
            FROM transactions 
            WHERE account_id = ? AND transaction_type IN ('DEPOSIT', 'TRANSFER_IN')
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, accountId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal(1);
                    dbConnection.releaseConnection(conn);
                    return total;
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Erreur calcul dépôts: " + e.getMessage());
        }
        
        return BigDecimal.ZERO;
    }
    
    /**
     * Calcule le total des retraits d'un compte
     */
    public BigDecimal getTotalWithdrawals(Long accountId) {
        String sql = """
            SELECT COALESCE(SUM(amount), 0) 
            FROM transactions 
            WHERE account_id = ? AND transaction_type IN ('WITHDRAWAL', 'TRANSFER_OUT')
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, accountId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal(1);
                    dbConnection.releaseConnection(conn);
                    return total;
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Erreur calcul retraits: " + e.getMessage());
        }
        
        return BigDecimal.ZERO;
    }
    
    @Override
    public boolean exists(Long id) {
        String sql = "SELECT 1 FROM transactions WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                boolean exists = rs.next();
                dbConnection.releaseConnection(conn);
                return exists;
            }
            
        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Erreur exists: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Convertit un ResultSet en objet TransactionEntity
     */
    private TransactionEntity mapResultSetToTransaction(ResultSet rs) throws SQLException {
        TransactionEntity transaction = new TransactionEntity();
        transaction.setId(rs.getLong("id"));
        transaction.setAccountId(rs.getLong("account_id"));
        transaction.setTransactionType(rs.getString("transaction_type"));
        transaction.setAmount(rs.getBigDecimal("amount"));
        transaction.setBalanceAfter(rs.getBigDecimal("balance_after"));
        transaction.setDescription(rs.getString("description"));
        transaction.setRecipientIban(rs.getString("recipient_iban"));
        transaction.setStatus(rs.getString("status"));
        transaction.setCreatedAt(rs.getTimestamp("created_at"));
        return transaction;
    }
}













