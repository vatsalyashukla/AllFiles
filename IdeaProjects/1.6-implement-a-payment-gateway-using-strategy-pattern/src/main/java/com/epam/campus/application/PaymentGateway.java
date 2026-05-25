package com.epam.campus.application;

public class PaymentGateway {
    private PaymentStrategy paymentStrategy;

    public PaymentGateway(PaymentStrategy paymentStrategy) {
        setPaymentStrategy(paymentStrategy);
    }

    public PaymentStrategy getPaymentStrategy() {
        return paymentStrategy;
    }

    public void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        if (paymentStrategy == null) {
            throw new NullPointerException("paymentStrategy is null");
        }
        this.paymentStrategy = paymentStrategy;
    }
    public void makePayment() {
        paymentStrategy.pay();
    }
}
