package javabank.database.entity;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Entité représentant un rôle utilisateur dans la base de données
 * Mappée sur la table 'roles'
 */
public class Role implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    // IDs des rôles prédéfinis
    public static final int ADMIN_ID = 1;
    public static final int CLIENT_ID = 2;
    public static final int MANAGER_ID = 3;
    
    // Noms des rôles
    public static final String ADMIN = "ADMIN";
    public static final String CLIENT = "CLIENT";
    public static final String MANAGER = "MANAGER";
    
    private int id;
    private String name;
    private String description;
    private Timestamp createdAt;
    
    // Constructeur par défaut
    public Role() {}
    
    // Constructeur avec paramètres
    public Role(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }
    
    // Getters et Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Retourne le nom du rôle en français
     */
    public String getDisplayName() {
        if (name == null) return "Inconnu";
        switch (name) {
            case ADMIN: return "Administrateur";
            case CLIENT: return "Client";
            case MANAGER: return "Gestionnaire";
            default: return name;
        }
    }
    
    @Override
    public String toString() {
        return "Role{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Role role = (Role) o;
        return id == role.id;
    }
    
    @Override
    public int hashCode() {
        return id;
    }
}













