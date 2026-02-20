package javabank.domain.banking.operations;

public class BillPayment extends Operation {
    public BillPayment() {
        super(new java.util.Date(), "Bill Payment", true);
    }
}
