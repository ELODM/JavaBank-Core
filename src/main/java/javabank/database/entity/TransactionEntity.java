package javabank.database.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Entité représentant une transaction bancaire dans la base de données
 * Mappée sur la table 'transactions'
 */
public class TransactionEntity implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private Long accountId;
    private String transactionType; // DEPOSIT, WITHDRAWAL, TRANSFER_OUT, TRANSFER_IN
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String description;
    private String recipientIban;
    private String status; // PENDING, COMPLETED, FAILED, CANCELLED
    private Timestamp createdAt;
    
    // Informations jointes (optionnel)
    private String accountIban;
    private String accountOwner;
    
    // Types de transaction
    public static final String TYPE_DEPOSIT = "DEPOSIT";
    public static final String TYPE_WITHDRAWAL = "WITHDRAWAL";
    public static final String TYPE_TRANSFER_OUT = "TRANSFER_OUT";
    public static final String TYPE_TRANSFER_IN = "TRANSFER_IN";
    
    // Statuts
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    
    // Constructeur par défaut
    public TransactionEntity() {
        this.status = STATUS_COMPLETED;
    }
    
    // Constructeur pour dépôt/retrait
    public TransactionEntity(Long accountId, String type, BigDecimal amount, BigDecimal balanceAfter, String description) {
        this();
        this.accountId = accountId;
        this.transactionType = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description;
    }
    
    // Constructeur pour virement
    public TransactionEntity(Long accountId, String type, BigDecimal amount, BigDecimal balanceAfter, 
                            String description, String recipientIban) {
        this(accountId, type, amount, balanceAfter, description);
        this.recipientIban = recipientIban;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getAccountId() {
        return accountId;
    }
    
    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }
    
    public String getTransactionType() {
        return transactionType;
    }
    
    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }
    
    /**
     * Retourne le type de transaction en français
     */
    public String getTransactionTypeLabel() {
        if (transactionType == null) return "Inconnu";
        switch (transactionType) {
            case TYPE_DEPOSIT: return "Dépôt";
            case TYPE_WITHDRAWAL: return "Retrait";
            case TYPE_TRANSFER_OUT: return "Virement envoyé";
            case TYPE_TRANSFER_IN: return "Virement reçu";
            default: return transactionType;
        }
    }
    
    /**
     * Retourne l'icône associée au type de transaction
     */
    public String getTransactionTypeIcon() {
        if (transactionType == null) return "💱";
        switch (transactionType) {
            case TYPE_DEPOSIT: return "💰";
            case TYPE_WITHDRAWAL: return "💸";
            case TYPE_TRANSFER_OUT: return "📤";
            case TYPE_TRANSFER_IN: return "📥";
            default: return "💱";
        }
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    /**
     * Retourne le montant avec signe (+ ou -)
     */
    public String getSignedAmount() {
        if (amount == null) return "0.00";
        if (isCredit()) {
            return "+" + amount.toString();
        } else {
            return "-" + amount.toString();
        }
    }
    
    /**
     * Vérifie si c'est un crédit (entrée d'argent)
     */
    public boolean isCredit() {
        return TYPE_DEPOSIT.equals(transactionType) || TYPE_TRANSFER_IN.equals(transactionType);
    }
    
    /**
     * Vérifie si c'est un débit (sortie d'argent)
     */
    public boolean isDebit() {
        return TYPE_WITHDRAWAL.equals(transactionType) || TYPE_TRANSFER_OUT.equals(transactionType);
    }
    
    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }
    
    public void setBalanceAfter(BigDecimal balanceAfter) {
        this.balanceAfter = balanceAfter;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getRecipientIban() {
        return recipientIban;
    }
    
    public void setRecipientIban(String recipientIban) {
        this.recipientIban = recipientIban;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    /**
     * Retourne le statut en français
     */
    public String getStatusLabel() {
        if (status == null) return "Inconnu";
        switch (status) {
            case STATUS_PENDING: return "En attente";
            case STATUS_COMPLETED: return "Complété";
            case STATUS_FAILED: return "Échoué";
            case STATUS_CANCELLED: return "Annulé";
            default: return status;
        }
    }
    
    public Timestamp getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getAccountIban() {
        return accountIban;
    }
    
    public void setAccountIban(String accountIban) {
        this.accountIban = accountIban;
    }
    
    public String getAccountOwner() {
        return accountOwner;
    }
    
    public void setAccountOwner(String accountOwner) {
        this.accountOwner = accountOwner;
    }
    
    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", type='" + transactionType + '\'' +
                ", amount=" + amount +
                ", status='" + status + '\'' +
                ", date=" + createdAt +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TransactionEntity that = (TransactionEntity) o;
        return id != null && id.equals(that.id);
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}













