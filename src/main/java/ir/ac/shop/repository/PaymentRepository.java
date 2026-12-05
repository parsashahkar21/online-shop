package ir.ac.shop.repository;

import ir.ac.shop.model.Payment;

import java.util.List;
import java.util.UUID;

public interface PaymentRepository {
    void save(Payment payment);

    List<Payment> findByOrderId(UUID orderId);
}
