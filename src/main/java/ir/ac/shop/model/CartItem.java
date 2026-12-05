package ir.ac.shop.model;

import java.util.Objects;
import java.util.UUID;

public final class CartItem {

    private final UUID productId;
    private int quantity;

    public CartItem(UUID productId, int quantity) {
        this.productId = Objects.requireNonNull(productId, "productId");
        setQuantity(quantity);
    }

    public UUID getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.quantity = quantity;
    }
}
