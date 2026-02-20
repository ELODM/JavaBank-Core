package javabank.domain.banking.operations;

/**
 * Représente une transaction bancaire
 */
public class Transaction extends Operation {
    
    private double amount;
    private String targetAccount;
    
    public Transaction() {
        super(new java.util.Date(), "", true);
    }
    
    public Transaction(java.util.Date date, String details, boolean success, double amount) {
        super(date, details, success);
        this.amount = amount;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    public String getTargetAccount() {
        return targetAccount;
    }
    
    public void setTargetAccount(String targetAccount) {
        this.targetAccount = targetAccount;
    }
}
