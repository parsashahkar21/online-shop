package ir.ac.shop.payment;

import ir.ac.shop.model.Money;

public interface PaymentGateway {
    PaymentGatewayResult charge(Money amount, boolean approved);
}
