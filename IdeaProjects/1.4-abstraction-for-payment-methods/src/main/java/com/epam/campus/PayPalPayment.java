package com.epam.campus;
//Subclass of Payment
public class PayPalPayment extends Payment{
    @Override
    public void processPayment() {
        System.out.println("Payment Successful"+"\n"+"Payment done through PayPal");
    }
}
