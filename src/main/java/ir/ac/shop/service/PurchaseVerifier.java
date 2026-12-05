package ir.ac.shop.service;

import java.util.UUID;

public interface PurchaseVerifier {
    boolean userPurchasedProduct(UUID userId, UUID productId);
}
