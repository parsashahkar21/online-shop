package ir.ac.shop.service;

import ir.ac.shop.model.Cart;
import ir.ac.shop.model.CartItem;
import ir.ac.shop.model.Money;
import ir.ac.shop.model.Product;
import ir.ac.shop.model.Role;
import ir.ac.shop.model.User;
import ir.ac.shop.repository.CartRepository;

import java.util.Objects;
import java.util.UUID;

public final class CartService {

    private final CartRepository carts;
    private final UserService users;
    private final ProductService products;

    public CartService(CartRepository carts, UserService users, ProductService products) {
        this.carts = Objects.requireNonNull(carts, "carts");
        this.users = Objects.requireNonNull(users, "users");
        this.products = Objects.requireNonNull(products, "products");
    }

    public Cart get(UUID userId) {
        requireCustomer(userId);
        return carts.getOrCreate(userId);
    }

    public void addOrUpdate(UUID userId, UUID productId, int quantity) {
        Cart cart = get(userId);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        Product product = products.requireActive(productId);
        int existing = cart.contains(productId)
                ? cart.getItems().stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .map(CartItem::getQuantity)
                .orElse(0)
                : 0;
        int next = existing + quantity;
        if (product.getStock() < next) {
            throw new IllegalArgumentException("Product unavailable or insufficient stock");
        }
        cart.put(productId, next);
    }

    public void setQuantity(UUID userId, UUID productId, int quantity) {
        Cart cart = get(userId);
        if (quantity == 0) {
            cart.remove(productId);
            return;
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Invalid quantity");
        }

        Product product = products.requireActive(productId);
        if (product.getStock() < quantity) {
            throw new IllegalArgumentException("Product unavailable or insufficient stock");
        }
        cart.put(productId, quantity);
    }

    public void removeItem(UUID userId, UUID productId) {
        Cart cart = get(userId);
        if (!cart.contains(productId)) {
            throw new IllegalArgumentException("Item not found in cart");
        }
        cart.remove(productId);
    }

    public void clear(UUID userId) {
        get(userId).clear();
    }

    public Money total(UUID userId) {
        Money sum = Money.zero();
        for (CartItem item : get(userId).getItems()) {
            Product product = products.require(item.getProductId());
            sum = sum.add(product.getPrice().multiply(item.getQuantity()));
        }
        return sum;
    }

    private User requireCustomer(UUID userId) {
        User user = users.require(userId);
        if (user.getRole() != Role.CUSTOMER) {
            throw new IllegalArgumentException("Customer only");
        }
        return user;
    }
}
