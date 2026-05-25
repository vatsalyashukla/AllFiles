package com.epam.campus;
//Subclass of Payment
public class CreditCardPayment extends Payment {
    @Override
    public void processPayment() {
        System.out.println("Payment Successful"+"\n"+"Payment done through credit card");
    }
}
