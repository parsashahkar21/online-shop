package ir.ac.shop.payment;

import ir.ac.shop.model.PaymentStatus;

public record PaymentGatewayResult(String reference, PaymentStatus status) {
}
