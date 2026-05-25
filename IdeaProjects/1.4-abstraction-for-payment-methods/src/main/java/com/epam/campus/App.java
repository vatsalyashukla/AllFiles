package com.epam.campus;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {

        System.out.println("Hello World!");
        //Demonstration
        // when payment done through credit card
        Payment creditCardPayment = new CreditCardPayment();
        creditCardPayment.processPayment();
        //when payment done through PayPal
        Payment paypalPayment = new PayPalPayment();
        paypalPayment.processPayment();

        /*negative points:
        Clear class hierarchy
        Could improve encapsulation by adding private fields for payment details
        Demonstration in main method shows proper usage
        Could include payment amount and transaction details for more realistic implementation
        Basic functionality works as expected
        Missing error handling for:
        Failed payments
        Invalid payment amounts
        Transaction timeouts
         */


    }
}
