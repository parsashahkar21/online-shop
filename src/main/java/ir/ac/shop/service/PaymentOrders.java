package ir.ac.shop.service;

import ir.ac.shop.model.Order;

import java.util.UUID;

/** The order lookups needed to charge and display payment attempts. */
public interface PaymentOrders {
    Order require(UUID orderId);
    Order requireOwned(UUID orderId, UUID userId);
}
