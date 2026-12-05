package ir.ac.shop.payment;

import ir.ac.shop.model.Money;
import ir.ac.shop.model.PaymentStatus;

import java.util.UUID;

public final class SimulatedPaymentGateway implements PaymentGateway {

    @Override
    public PaymentGatewayResult charge(Money amount, boolean approved) {
        String reference = "GW-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        PaymentStatus status = approved ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;
        return new PaymentGatewayResult(reference, status);
    }
}
