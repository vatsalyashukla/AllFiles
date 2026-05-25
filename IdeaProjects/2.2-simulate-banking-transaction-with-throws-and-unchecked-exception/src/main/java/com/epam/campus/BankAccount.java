package com.epam.campus;

/**
 * BankAccount represents a simple bank account entity.
 *
 * <p>
 * It stores basic account details such as account holder name
 * and current balance.
 * </p>
 */
public class BankAccount {

    /**
     * Name of the account holder.
     */
    private String name;

    /**
     * Current balance of the account.
     */
    private double balance;

    /**
     * Constructs a BankAccount with the specified name and balance.
     *
     * @param name    account holder name
     * @param balance initial account balance
     */
    public BankAccount(String name, double balance) {
        setName(name);
        setBalance(balance);
    }

    /**
     * Returns the account holder name.
     *
     * @return name of the account holder
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the account holder name.
     *
     * @param name account holder name
     */
    public void setName(String name) {
        if (name == null||name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name;
    }

    /**
     * Returns the current account balance.
     *
     * @return current balance
     */
    public double getBalance() {
        return balance;
    }

    /**
     * Sets the account balance.
     *
     * @param balance new account balance
     */
    public void setBalance(double balance) {
        if (balance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
        this.balance = balance;
    }
}
