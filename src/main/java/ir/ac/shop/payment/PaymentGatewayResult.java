package ir.ac.shop.payment;

import ir.ac.shop.model.PaymentStatus;

/** A synchronous charge must finish with a traceable approval or decline. */
public record PaymentGatewayResult(String reference, PaymentStatus status) {
    public PaymentGatewayResult {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("Missing gateway reference");
        }
        if (status != PaymentStatus.SUCCESS && status != PaymentStatus.FAILED) {
            throw new IllegalArgumentException("Unexpected charge status: " + status);
        }
    }
}
