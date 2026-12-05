package ir.ac.shop.service;

import ir.ac.shop.model.Address;
import ir.ac.shop.model.Cart;
import ir.ac.shop.model.CartItem;
import ir.ac.shop.model.Order;
import ir.ac.shop.model.OrderItem;
import ir.ac.shop.model.OrderStatus;
import ir.ac.shop.model.Product;
import ir.ac.shop.model.Role;
import ir.ac.shop.model.User;
import ir.ac.shop.repository.OrderRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class OrderService implements PurchaseVerifier {

    private final OrderRepository orders;
    private final UserService users;
    private final ProductService products;
    private final CartService carts;

    public OrderService(
            OrderRepository orders,
            UserService users,
            ProductService products,
            CartService carts
    ) {
        this.orders = Objects.requireNonNull(orders, "orders");
        this.users = Objects.requireNonNull(users, "users");
        this.products = Objects.requireNonNull(products, "products");
        this.carts = Objects.requireNonNull(carts, "carts");
    }

    public Order checkout(UUID userId, Address address) {
        User user = users.require(userId);
        if (user.getRole() != Role.CUSTOMER) {
            throw new IllegalArgumentException("Customer only");
        }

        Cart cart = carts.get(userId);
        if (cart.isEmpty()) {
            throw new IllegalArgumentException("Empty cart");
        }

        List<OrderItem> lines = new ArrayList<>();
        for (CartItem item : cart.getItems()) {
            Product product = products.requireActive(item.getProductId());
            if (product.getStock() < item.getQuantity()) {
                throw new IllegalArgumentException("Stock changed for " + product.getName());
            }
            lines.add(new OrderItem(
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    item.getQuantity()
            ));
        }

        Order order = new Order(UUID.randomUUID(), userId, lines, address);
        for (OrderItem line : lines) {
            products.require(line.productId()).adjustStock(-line.quantity());
        }
        orders.save(order);
        cart.clear();
        return order;
    }

    public Order checkoutWithSavedAddress(UUID userId, int addressIndex) {
        Address address = users.require(userId).getAddress(addressIndex);
        return checkout(userId, address);
    }

    public Order require(UUID orderId) {
        return orders.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown order"));
    }

    public Order requireOwned(UUID orderId, UUID userId) {
        Order order = require(orderId);
        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Order not owned by user");
        }
        return order;
    }

    public List<Order> byUser(UUID userId) {
        users.require(userId);
        return orders.findByUserId(userId);
    }

    public List<Order> listAll() {
        return List.copyOf(orders.findAll());
    }

    public void ship(UUID orderId) {
        require(orderId).markShipped();
    }

    public void deliver(UUID orderId) {
        require(orderId).markDelivered();
    }

    public void cancel(UUID orderId) {
        Order order = require(orderId);
        OrderStatus previous = order.getStatus();
        order.cancel();
        if (previous == OrderStatus.PLACED || previous == OrderStatus.PAID) {
            for (OrderItem item : order.getItems()) {
                products.require(item.productId()).adjustStock(item.quantity());
            }
        }
    }

    public void cancelOwned(UUID orderId, UUID userId) {
        requireOwned(orderId, userId);
        cancel(orderId);
    }

    @Override
    public boolean userPurchasedProduct(UUID userId, UUID productId) {
        return byUser(userId).stream().anyMatch(order ->
                order.getStatus() != OrderStatus.CANCELLED
                        && order.getStatus() != OrderStatus.PLACED
                        && order.containsProduct(productId)
        );
    }
}
