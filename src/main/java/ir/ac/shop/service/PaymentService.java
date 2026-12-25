package ir.ac.shop.service;

import ir.ac.shop.model.Order;
import ir.ac.shop.model.Payment;
import ir.ac.shop.model.PaymentStatus;
import ir.ac.shop.payment.PaymentGateway;
import ir.ac.shop.payment.PaymentGatewayResult;
import ir.ac.shop.repository.PaymentRepository;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class PaymentService {

    private final PaymentRepository payments;
    private final PaymentOrders orders;
    private final PaymentGateway paymentGateway;

    public PaymentService(
            PaymentRepository payments,
            PaymentOrders orders,
            PaymentGateway paymentGateway
    ) {
        this.payments = Objects.requireNonNull(payments, "payments");
        this.orders = Objects.requireNonNull(orders, "orders");
        this.paymentGateway = Objects.requireNonNull(paymentGateway, "paymentGateway");
    }

    public Payment pay(UUID orderId, UUID userId, boolean gatewayApproved) {
        Order order = orders.requireOwned(orderId, userId);
        if (!order.canRetryPayment()) {
            throw new IllegalStateException("Payment is not allowed for this order");
        }

        PaymentGatewayResult result = paymentGateway.charge(order.getTotal(), gatewayApproved);
        Payment payment = new Payment(
                UUID.randomUUID(),
                order.getId(),
                order.getTotal(),
                result.reference(),
                result.status()
        );
        payments.save(payment);

        if (result.status() == PaymentStatus.SUCCESS) {
            if (!payment.getAmount().equals(order.getTotal())) {
                throw new IllegalStateException("Payment amount mismatch");
            }
            order.markPaid();
        } else {
            order.markPaymentFailed();
        }
        return payment;
    }

    public List<Payment> byOrder(UUID orderId) {
        orders.require(orderId);
        return payments.findByOrderId(orderId);
    }
}
