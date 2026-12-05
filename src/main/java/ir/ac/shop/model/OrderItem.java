package ir.ac.shop.model;

import java.util.Objects;
import java.util.UUID;

public record OrderItem(
        UUID productId,
        String productName,
        Money unitPrice,
        int quantity
) {

    public OrderItem {
        Objects.requireNonNull(productId, "productId");
        Objects.requireNonNull(unitPrice, "unitPrice");
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        productName = productName.trim();
    }

    public Money subtotal() {
        return unitPrice.multiply(quantity);
    }
}
