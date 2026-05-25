package com.epam.campus.application;

public class CreditCardPayment implements PaymentStrategy {
    private String payer;
    private String payee;
    private int amount;

    public CreditCardPayment(String payer, String payee, int amount) {
        setPayer(payer);
        setPayee(payee);
        setAmount(amount);
    }

    public String getPayer() {
        return payer;
    }

    public void setPayer(String payer) {
        if (payer == null || payer.trim().isEmpty()) {
            throw new IllegalArgumentException("Payer cannot be empty");
        }
        this.payer = payer;
    }

    public String getPayee() {
        return payee;
    }

    public void setPayee(String payee) {
        if (payee == null || payee.trim().isEmpty()) {
            throw new IllegalArgumentException("Payee cannot be empty");
        }
        this.payee = payee;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.amount = amount;
    }

    @Override
    public void pay() {
        System.out.println(payer + " paid " + amount + " to " + payee + " using Credit card");
    }
}
