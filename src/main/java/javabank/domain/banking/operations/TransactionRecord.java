package javabank.domain.banking.operations;

import java.io.Serializable;
import java.util.Date;

/**
 * Enregistrement d'une transaction bancaire
 * Stocke les détails d'une opération effectuée
 */
public class TransactionRecord implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long id;
    private Long clientId;
    private String accountIban;
    private String type; // "deposit", "withdraw", "transfer"
    private double amount;
    private String description;
    private String status; // "Complété", "En attente", "Échoué"
    private Date date;
    
    /**
     * Constructeur principal
     */
    public TransactionRecord(Long id, Long clientId, String accountIban, 
                            String type, double amount, String description, String status) {
        this.id = id;
        this.clientId = clientId;
        this.accountIban = accountIban;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.status = status;
        this.date = new Date();
    }
    
    // Getters et Setters
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getClientId() {
        return clientId;
    }
    
    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }
    
    public String getAccountIban() {
        return accountIban;
    }
    
    public void setAccountIban(String accountIban) {
        this.accountIban = accountIban;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Date getDate() {
        return date;
    }
    
    public void setDate(Date date) {
        this.date = date;
    }
    
    @Override
    public String toString() {
        return "TransactionRecord{" +
                "id=" + id +
                ", accountIban='" + accountIban + '\'' +
                ", type='" + type + '\'' +
                ", amount=" + amount +
                ", description='" + description + '\'' +
                ", status='" + status + '\'' +
                ", date=" + date +
                '}';
    }
}













