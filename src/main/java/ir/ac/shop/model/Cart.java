package ir.ac.shop.model;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class Cart {

    private final UUID userId;
    private final Map<UUID, CartItem> items = new LinkedHashMap<>();

    public Cart(UUID userId) {
        this.userId = Objects.requireNonNull(userId, "userId");
    }

    public UUID getUserId() {
        return userId;
    }

    public Collection<CartItem> getItems() {
        return Collections.unmodifiableCollection(items.values());
    }

    public void put(UUID productId, int quantity) {
        items.put(productId, new CartItem(productId, quantity));
    }

    public void remove(UUID productId) {
        items.remove(productId);
    }

    public void clear() {
        items.clear();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public boolean contains(UUID productId) {
        return items.containsKey(productId);
    }
}
