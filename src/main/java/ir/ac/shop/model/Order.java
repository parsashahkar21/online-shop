package ir.ac.shop.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class Order {

    private final UUID id;
    private final UUID userId;
    private final List<OrderItem> items;
    private final Address shippingAddress;
    private final Money total;
    private final Instant createdAt;
    private OrderStatus status = OrderStatus.PLACED;
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    public Order(UUID id, UUID userId, List<OrderItem> items, Address address) {
        this.id = Objects.requireNonNull(id, "id");
        this.userId = Objects.requireNonNull(userId, "userId");
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        this.items = List.copyOf(items);
        this.shippingAddress = Objects.requireNonNull(address, "address");
        this.total = items.stream()
                .map(OrderItem::subtotal)
                .reduce(Money.zero(), Money::add);
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public Address getShippingAddress() {
        return shippingAddress;
    }

    public Money getTotal() {
        return total;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public boolean containsProduct(UUID productId) {
        return items.stream().anyMatch(item -> item.productId().equals(productId));
    }

    public void markPaymentFailed() {
        if (status != OrderStatus.PLACED) {
            throw new IllegalStateException("Only placed orders can fail payment");
        }
        if (paymentStatus == PaymentStatus.SUCCESS) {
            throw new IllegalStateException("Already paid");
        }
        paymentStatus = PaymentStatus.FAILED;
    }

    public void markPaid() {
        if (status != OrderStatus.PLACED) {
            throw new IllegalStateException("Only placed orders can be paid");
        }
        if (paymentStatus == PaymentStatus.SUCCESS) {
            throw new IllegalStateException("Duplicate payment confirmation is not allowed");
        }
        paymentStatus = PaymentStatus.SUCCESS;
        status = OrderStatus.PAID;
    }

    public void markShipped() {
        if (status != OrderStatus.PAID) {
            throw new IllegalStateException("Order must be paid before shipping");
        }
        status = OrderStatus.SHIPPED;
    }

    public void markDelivered() {
        if (status != OrderStatus.SHIPPED) {
            throw new IllegalStateException("Order must be shipped before delivery");
        }
        status = OrderStatus.DELIVERED;
    }

    public void requireCancellable() {
        if (status != OrderStatus.PLACED && status != OrderStatus.PAID) {
            throw new IllegalStateException("Order cannot be cancelled in state " + status);
        }
    }

    public void cancel() {
        requireCancellable();
        if (status == OrderStatus.PAID) {
            paymentStatus = PaymentStatus.REFUNDED;
        }
        status = OrderStatus.CANCELLED;
    }

    public boolean canRetryPayment() {
        return status == OrderStatus.PLACED
                && (paymentStatus == PaymentStatus.PENDING || paymentStatus == PaymentStatus.FAILED);
    }
}
