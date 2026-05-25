package com.epam.campus;

/**
 * BankAccountService provides business operations
 * related to {@link BankAccount}.
 *
 * <p>
 * This class acts as a service layer that contains
 * business rules such as balance validation during withdrawal.
 * </p>
 */
public class BankAccountService {

    /**
     * Bank account on which operations are performed.
     */
    private BankAccount bankAccount;

    /**
     * Constructs the service with a BankAccount instance.
     *
     * @param bankAccount the bank account to operate on
     */
    public BankAccountService(BankAccount bankAccount) {
        this.bankAccount = bankAccount;
    }

    /**
     * Returns the associated BankAccount.
     *
     * @return bank account
     */
    public BankAccount getBankAccount() {
        return bankAccount;
    }

    /**
     * Sets the BankAccount for this service.
     *
     * @param bankAccount bank account to associate
     */
    public void setBankAccount(BankAccount bankAccount) {
        if (bankAccount==null) {
            throw new NullPointerException("Bank account cannot be null");
        }
        this.bankAccount = bankAccount;
    }

    /**
     * Withdraws the specified amount from the bank account.
     *
     * <p>
     * Business rule:
     * Withdrawal is not allowed if the account balance
     * is less than the requested amount.
     * </p>
     *
     * @param amount amount to withdraw
     * @throws IllegalArgumentException if insufficient balance is available
     */
    public void withdraw(int amount) throws IllegalArgumentException {

        // Validate sufficient balance before withdrawal
        if (bankAccount.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient funds!");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdraw amount must be greater than zero.");
        }

        // Deduct amount from balance
        bankAccount.setBalance(
                bankAccount.getBalance() - amount
        );

        System.out.println("Withdraw Successful!");
    }
}
