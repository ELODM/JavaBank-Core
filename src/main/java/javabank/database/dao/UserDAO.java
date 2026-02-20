package javabank.database.dao;

import javabank.database.DatabaseConnection;
import javabank.database.entity.User;
import javabank.database.entity.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO pour la gestion des utilisateurs
 * Implémente les opérations CRUD et les requêtes spécifiques
 */
public class UserDAO implements GenericDAO<User, Long> {
    
    private final DatabaseConnection dbConnection;
    
    public UserDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public User create(User user) {
        String sql = """
            INSERT INTO users (username, password_hash, salt, first_name, last_name, 
                              email, phone, cnp, role_id, is_active)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, user.getSalt());
            stmt.setString(4, user.getFirstName());
            stmt.setString(5, user.getLastName());
            stmt.setString(6, user.getEmail());
            stmt.setString(7, user.getPhone());
            stmt.setString(8, user.getCnp());
            stmt.setInt(9, user.getRoleId());
            stmt.setBoolean(10, user.isActive());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setId(rs.getLong(1));
                    }
                }
            }
            
            dbConnection.releaseConnection(conn);
            return user;
            
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur création utilisateur: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public Optional<User> findById(Long id) {
        String sql = """
            SELECT u.*, r.name as role_name, r.description as role_desc
            FROM users u
            LEFT JOIN roles r ON u.role_id = r.id
            WHERE u.id = ?
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = mapResultSetToUser(rs);
                    dbConnection.releaseConnection(conn);
                    return Optional.of(user);
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur recherche par ID: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Trouve un utilisateur par son nom d'utilisateur
     */
    public Optional<User> findByUsername(String username) {
        String sql = """
            SELECT u.*, r.name as role_name, r.description as role_desc
            FROM users u
            LEFT JOIN roles r ON u.role_id = r.id
            WHERE u.username = ?
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = mapResultSetToUser(rs);
                    dbConnection.releaseConnection(conn);
                    return Optional.of(user);
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur recherche par username: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Trouve un utilisateur par son email
     */
    public Optional<User> findByEmail(String email) {
        String sql = """
            SELECT u.*, r.name as role_name, r.description as role_desc
            FROM users u
            LEFT JOIN roles r ON u.role_id = r.id
            WHERE u.email = ?
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = mapResultSetToUser(rs);
                    dbConnection.releaseConnection(conn);
                    return Optional.of(user);
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur recherche par email: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    
    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = """
            SELECT u.*, r.name as role_name, r.description as role_desc
            FROM users u
            LEFT JOIN roles r ON u.role_id = r.id
            ORDER BY u.created_at DESC
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur récupération utilisateurs: " + e.getMessage());
        }
        
        return users;
    }
    
    /**
     * Recherche d'utilisateurs avec filtres
     */
    public List<User> search(String keyword, Integer roleId, Boolean isActive) {
        List<User> users = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT u.*, r.name as role_name, r.description as role_desc
            FROM users u
            LEFT JOIN roles r ON u.role_id = r.id
            WHERE 1=1
        """);
        
        List<Object> params = new ArrayList<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (u.first_name LIKE ? OR u.last_name LIKE ? OR u.email LIKE ? OR u.username LIKE ?)");
            String searchPattern = "%" + keyword + "%";
            params.add(searchPattern);
            params.add(searchPattern);
            params.add(searchPattern);
            params.add(searchPattern);
        }
        
        if (roleId != null) {
            sql.append(" AND u.role_id = ?");
            params.add(roleId);
        }
        
        if (isActive != null) {
            sql.append(" AND u.is_active = ?");
            params.add(isActive);
        }
        
        sql.append(" ORDER BY u.created_at DESC");
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
            
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur recherche: " + e.getMessage());
        }
        
        return users;
    }
    
    @Override
    public User update(User user) {
        String sql = """
            UPDATE users SET 
                first_name = ?, last_name = ?, email = ?, phone = ?, 
                cnp = ?, role_id = ?, is_active = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getFirstName());
            stmt.setString(2, user.getLastName());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getPhone());
            stmt.setString(5, user.getCnp());
            stmt.setInt(6, user.getRoleId());
            stmt.setBoolean(7, user.isActive());
            stmt.setLong(8, user.getId());
            
            stmt.executeUpdate();
            dbConnection.releaseConnection(conn);
            
            return user;
            
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur mise à jour: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Met à jour le mot de passe d'un utilisateur
     */
    public boolean updatePassword(Long userId, String passwordHash, String salt) {
        String sql = "UPDATE users SET password_hash = ?, salt = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, passwordHash);
            stmt.setString(2, salt);
            stmt.setLong(3, userId);
            
            int rows = stmt.executeUpdate();
            dbConnection.releaseConnection(conn);
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur mise à jour mot de passe: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Met à jour la date de dernière connexion
     */
    public void updateLastLogin(Long userId) {
        String sql = "UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.executeUpdate();
            dbConnection.releaseConnection(conn);
            
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur mise à jour last_login: " + e.getMessage());
        }
    }
    
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            int rows = stmt.executeUpdate();
            dbConnection.releaseConnection(conn);
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur suppression: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Désactivation soft d'un utilisateur (au lieu de suppression)
     */
    public boolean deactivate(Long id) {
        String sql = "UPDATE users SET is_active = FALSE, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            int rows = stmt.executeUpdate();
            dbConnection.releaseConnection(conn);
            
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur désactivation: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM users";
        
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
            System.err.println("[UserDAO] Erreur count: " + e.getMessage());
        }
        
        return 0;
    }
    
    @Override
    public boolean exists(Long id) {
        String sql = "SELECT 1 FROM users WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                boolean exists = rs.next();
                dbConnection.releaseConnection(conn);
                return exists;
            }
            
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur exists: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Vérifie si un username existe déjà
     */
    public boolean usernameExists(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                boolean exists = rs.next();
                dbConnection.releaseConnection(conn);
                return exists;
            }
            
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur vérification username: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Vérifie si un email existe déjà
     */
    public boolean emailExists(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            
            try (ResultSet rs = stmt.executeQuery()) {
                boolean exists = rs.next();
                dbConnection.releaseConnection(conn);
                return exists;
            }
            
        } catch (SQLException e) {
            System.err.println("[UserDAO] Erreur vérification email: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Convertit un ResultSet en objet User
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setSalt(rs.getString("salt"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setCnp(rs.getString("cnp"));
        user.setRoleId(rs.getInt("role_id"));
        user.setActive(rs.getBoolean("is_active"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        user.setLastLogin(rs.getTimestamp("last_login"));
        
        // Informations du rôle
        try {
            user.setRoleName(rs.getString("role_name"));
        } catch (SQLException ignored) {}
        
        return user;
    }
}













