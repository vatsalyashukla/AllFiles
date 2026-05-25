package com.epam.campus;

/**
 * Application entry point.
 *
 * <p>
 * This class demonstrates a simple banking scenario where a user
 * attempts to withdraw money from a bank account using a service layer.
 * </p>
 */
public class App {

    /**
     * Main method that starts the application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        System.out.println("Hello World!");

        // Create a bank account with an initial balance
        BankAccount bankAccount = new BankAccount("Rajiv", 10000);

        // Create a service to perform operations on the bank account
        BankAccountService bankAccountService =
                new BankAccountService(bankAccount);

        /*
         * Attempt to withdraw an amount from the account.
         * Any exception thrown by the service is handled here.
         */
        try {
            bankAccountService.withdraw(1200);
        } catch (Exception e) {
            // Display error message if withdrawal fails
            System.err.println(e.getMessage());
        }
    }
}
