package org.example.ConcretePaymentStrategies;

import org.example.Interfaces.PaymentStrategy;

public class DebitCardStrategy  implements PaymentStrategy {
    @Override
    public boolean processPayment() {
        return true;
    }
}
