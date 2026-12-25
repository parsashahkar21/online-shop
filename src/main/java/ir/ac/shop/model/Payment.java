package ir.ac.shop.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Payment {

    private final UUID id;
    private final UUID orderId;
    private final Money amount;
    private final String gatewayReference;
    private final Instant attemptedAt;
    private final PaymentStatus status;

    public Payment(
            UUID id,
            UUID orderId,
            Money amount,
            String gatewayReference,
            PaymentStatus status
    ) {
        this.id = Objects.requireNonNull(id, "id");
        this.orderId = Objects.requireNonNull(orderId, "orderId");
        this.amount = Objects.requireNonNull(amount, "amount");
        this.gatewayReference = Objects.requireNonNull(gatewayReference, "gatewayReference");
        this.status = Objects.requireNonNull(status, "status");
        this.attemptedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public Money getAmount() {
        return amount;
    }

    public String getGatewayReference() {
        return gatewayReference;
    }

    public Instant getAttemptedAt() {
        return attemptedAt;
    }

    public PaymentStatus getStatus() {
        return status;
    }
}
