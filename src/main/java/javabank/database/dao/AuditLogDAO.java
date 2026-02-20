package javabank.database.dao;

import javabank.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des logs d'audit
 * Permet de tracer toutes les actions importantes dans le système
 */
public class AuditLogDAO {
    
    private final DatabaseConnection dbConnection;
    
    public AuditLogDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Enregistre une action d'audit
     */
    public void logAction(Long userId, String action, String entityType, Long entityId, 
                          String oldValue, String newValue) {
        String sql = """
            INSERT INTO audit_logs (user_id, action, entity_type, entity_id, old_value, new_value)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            if (userId != null) {
                stmt.setLong(1, userId);
            } else {
                stmt.setNull(1, Types.BIGINT);
            }
            stmt.setString(2, action);
            stmt.setString(3, entityType);
            if (entityId != null) {
                stmt.setLong(4, entityId);
            } else {
                stmt.setNull(4, Types.BIGINT);
            }
            stmt.setString(5, oldValue);
            stmt.setString(6, newValue);
            
            stmt.executeUpdate();
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[AuditLogDAO] Erreur enregistrement audit: " + e.getMessage());
        }
    }
    
    /**
     * Enregistre une connexion
     */
    public void logLogin(Long userId, boolean success) {
        logAction(userId, success ? "LOGIN_SUCCESS" : "LOGIN_FAILED", "USER", userId, null, null);
    }
    
    /**
     * Enregistre une déconnexion
     */
    public void logLogout(Long userId) {
        logAction(userId, "LOGOUT", "USER", userId, null, null);
    }
    
    /**
     * Enregistre une création d'entité
     */
    public void logCreate(Long userId, String entityType, Long entityId, String newValue) {
        logAction(userId, "CREATE", entityType, entityId, null, newValue);
    }
    
    /**
     * Enregistre une modification d'entité
     */
    public void logUpdate(Long userId, String entityType, Long entityId, String oldValue, String newValue) {
        logAction(userId, "UPDATE", entityType, entityId, oldValue, newValue);
    }
    
    /**
     * Enregistre une suppression d'entité
     */
    public void logDelete(Long userId, String entityType, Long entityId, String oldValue) {
        logAction(userId, "DELETE", entityType, entityId, oldValue, null);
    }
    
    /**
     * Enregistre une transaction bancaire
     */
    public void logTransaction(Long userId, String transactionType, Long accountId, String details) {
        logAction(userId, "TRANSACTION_" + transactionType, "ACCOUNT", accountId, null, details);
    }
    
    /**
     * Récupère les logs d'audit (avec pagination)
     */
    public List<AuditEntry> findAll(int limit, int offset) {
        List<AuditEntry> entries = new ArrayList<>();
        String sql = """
            SELECT al.*, u.username 
            FROM audit_logs al
            LEFT JOIN users u ON al.user_id = u.id
            ORDER BY al.created_at DESC
            LIMIT ? OFFSET ?
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    entries.add(mapResultSetToEntry(rs));
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[AuditLogDAO] Erreur récupération logs: " + e.getMessage());
        }
        
        return entries;
    }
    
    /**
     * Récupère les logs d'un utilisateur
     */
    public List<AuditEntry> findByUserId(Long userId, int limit) {
        List<AuditEntry> entries = new ArrayList<>();
        String sql = """
            SELECT al.*, u.username 
            FROM audit_logs al
            LEFT JOIN users u ON al.user_id = u.id
            WHERE al.user_id = ?
            ORDER BY al.created_at DESC
            LIMIT ?
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setInt(2, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    entries.add(mapResultSetToEntry(rs));
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[AuditLogDAO] Erreur récupération logs user: " + e.getMessage());
        }
        
        return entries;
    }
    
    /**
     * Recherche dans les logs
     */
    public List<AuditEntry> search(String action, String entityType, Timestamp startDate, 
                                   Timestamp endDate, int limit) {
        List<AuditEntry> entries = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT al.*, u.username 
            FROM audit_logs al
            LEFT JOIN users u ON al.user_id = u.id
            WHERE 1=1
        """);
        
        List<Object> params = new ArrayList<>();
        
        if (action != null && !action.isEmpty()) {
            sql.append(" AND al.action LIKE ?");
            params.add("%" + action + "%");
        }
        
        if (entityType != null && !entityType.isEmpty()) {
            sql.append(" AND al.entity_type = ?");
            params.add(entityType);
        }
        
        if (startDate != null) {
            sql.append(" AND al.created_at >= ?");
            params.add(startDate);
        }
        
        if (endDate != null) {
            sql.append(" AND al.created_at <= ?");
            params.add(endDate);
        }
        
        sql.append(" ORDER BY al.created_at DESC LIMIT ?");
        params.add(limit);
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    entries.add(mapResultSetToEntry(rs));
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[AuditLogDAO] Erreur recherche logs: " + e.getMessage());
        }
        
        return entries;
    }
    
    private AuditEntry mapResultSetToEntry(ResultSet rs) throws SQLException {
        AuditEntry entry = new AuditEntry();
        entry.setId(rs.getLong("id"));
        entry.setUserId(rs.getLong("user_id"));
        entry.setUsername(rs.getString("username"));
        entry.setAction(rs.getString("action"));
        entry.setEntityType(rs.getString("entity_type"));
        entry.setEntityId(rs.getLong("entity_id"));
        entry.setOldValue(rs.getString("old_value"));
        entry.setNewValue(rs.getString("new_value"));
        entry.setCreatedAt(rs.getTimestamp("created_at"));
        return entry;
    }
    
    /**
     * Classe interne pour représenter une entrée d'audit
     */
    public static class AuditEntry {
        private Long id;
        private Long userId;
        private String username;
        private String action;
        private String entityType;
        private Long entityId;
        private String oldValue;
        private String newValue;
        private Timestamp createdAt;
        
        // Getters et Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getAction() { return action; }
        public void setAction(String action) { this.action = action; }
        
        public String getEntityType() { return entityType; }
        public void setEntityType(String entityType) { this.entityType = entityType; }
        
        public Long getEntityId() { return entityId; }
        public void setEntityId(Long entityId) { this.entityId = entityId; }
        
        public String getOldValue() { return oldValue; }
        public void setOldValue(String oldValue) { this.oldValue = oldValue; }
        
        public String getNewValue() { return newValue; }
        public void setNewValue(String newValue) { this.newValue = newValue; }
        
        public Timestamp getCreatedAt() { return createdAt; }
        public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    }
}













