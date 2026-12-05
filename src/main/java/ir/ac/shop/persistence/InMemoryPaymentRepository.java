package ir.ac.shop.persistence;

import ir.ac.shop.model.Payment;
import ir.ac.shop.repository.PaymentRepository;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class InMemoryPaymentRepository implements PaymentRepository {

    private final InMemoryStore store;

    public InMemoryPaymentRepository(InMemoryStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    @Override
    public void save(Payment payment) {
        store.payments.put(payment.getId(), payment);
    }

    @Override
    public List<Payment> findByOrderId(UUID orderId) {
        return store.payments.values().stream()
                .filter(payment -> payment.getOrderId().equals(orderId))
                .toList();
    }
}
