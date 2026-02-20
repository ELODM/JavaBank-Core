package javabank.database.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Entité représentant un compte bancaire dans la base de données
 * Mappée sur la table 'bank_accounts'
 */
public class BankAccountEntity implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private Long userId;
    private String iban;
    private String accountType; // COURANT, EPARGNE, ENTREPRISE
    private BigDecimal balance;
    private String currency;
    private boolean active;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    
    // Informations jointes (optionnel)
    private String ownerName;
    
    // Types de compte disponibles
    public static final String TYPE_COURANT = "COURANT";
    public static final String TYPE_EPARGNE = "EPARGNE";
    public static final String TYPE_ENTREPRISE = "ENTREPRISE";
    
    // Constructeur par défaut
    public BankAccountEntity() {
        this.balance = BigDecimal.ZERO;
        this.currency = "EUR";
        this.accountType = TYPE_COURANT;
        this.active = true;
    }
    
    // Constructeur avec paramètres
    public BankAccountEntity(Long userId, String iban, String accountType) {
        this();
        this.userId = userId;
        this.iban = iban;
        this.accountType = accountType;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getIban() {
        return iban;
    }
    
    public void setIban(String iban) {
        this.iban = iban;
    }
    
    /**
     * Retourne l'IBAN formaté avec espaces
     */
    public String getFormattedIban() {
        if (iban == null) return "";
        String clean = iban.replaceAll("\\s+", "");
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < clean.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                formatted.append(" ");
            }
            formatted.append(clean.charAt(i));
        }
        return formatted.toString();
    }
    
    public String getAccountType() {
        return accountType;
    }
    
    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }
    
    /**
     * Retourne le type de compte en français
     */
    public String getAccountTypeLabel() {
        if (accountType == null) return "Inconnu";
        switch (accountType) {
            case TYPE_COURANT: return "Compte Courant";
            case TYPE_EPARGNE: return "Compte Épargne";
            case TYPE_ENTREPRISE: return "Compte Entreprise";
            default: return accountType;
        }
    }
    
    public BigDecimal getBalance() {
        return balance;
    }
    
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    public Timestamp getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getOwnerName() {
        return ownerName;
    }
    
    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }
    
    // Méthodes métier
    
    /**
     * Vérifie si le compte a un solde suffisant
     */
    public boolean hasSufficientBalance(BigDecimal amount) {
        return balance.compareTo(amount) >= 0;
    }
    
    /**
     * Crédite le compte
     */
    public void credit(BigDecimal amount) {
        this.balance = this.balance.add(amount);
    }
    
    /**
     * Débite le compte
     */
    public void debit(BigDecimal amount) {
        this.balance = this.balance.subtract(amount);
    }
    
    @Override
    public String toString() {
        return "BankAccount{" +
                "id=" + id +
                ", iban='" + getFormattedIban() + '\'' +
                ", type='" + accountType + '\'' +
                ", balance=" + balance + " " + currency +
                ", active=" + active +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BankAccountEntity that = (BankAccountEntity) o;
        return id != null && id.equals(that.id);
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}













