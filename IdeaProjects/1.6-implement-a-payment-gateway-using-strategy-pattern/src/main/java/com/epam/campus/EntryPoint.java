package com.epam.campus;

import com.epam.campus.application.*;

/**
 * This class acts as the entry point of the application
 * and is also responsible for demonstrating the working
 * of the application
 */
public class EntryPoint {
    public static void main(String[] args) {
        String payer= "Ajay";
        String payee= "Raj";
        int amount= 10000;
        PaymentStrategy paymentStrategy=new CreditCardPayment(payer,payee,amount);
        PaymentGateway paymentGateway=new PaymentGateway(paymentStrategy);
        paymentGateway.makePayment();

        paymentStrategy=new BitcoinPayment(payer,payee,amount);
        paymentGateway.setPaymentStrategy(paymentStrategy);
        paymentGateway.makePayment();

        paymentStrategy=new PayPalPayment(payer,payee,amount);
        paymentGateway.setPaymentStrategy(paymentStrategy);
        paymentGateway.makePayment();

    }
}
