package ir.ac.shop.service;

import ir.ac.shop.model.Cart;
import ir.ac.shop.model.CartItem;
import ir.ac.shop.model.OrderItem;
import ir.ac.shop.model.Product;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Prepare all changes before mutating any stock in the single-threaded shop. */
final class OrderInventory {
    private final ProductService products;

    OrderInventory(ProductService products) {
        this.products = Objects.requireNonNull(products, "products");
    }

    List<OrderItem> quote(Cart cart) {
        List<OrderItem> lines = new ArrayList<>();
        for (CartItem item : cart.getItems()) {
            Product product = products.requireActive(item.getProductId());
            if (product.getStock() < item.getQuantity()) {
                throw new IllegalArgumentException("Stock changed for " + product.getName());
            }
            lines.add(new OrderItem(product.getId(), product.getName(),
                    product.getPrice(), item.getQuantity()));
        }
        return List.copyOf(lines);
    }

    void reserve(List<OrderItem> lines) {
        for (OrderItem line : lines) {
            products.require(line.productId()).adjustStock(-line.quantity());
        }
    }

    Runnable prepareRelease(List<OrderItem> lines) {
        Map<Product, Integer> restored = new LinkedHashMap<>();
        for (OrderItem line : lines) {
            Product product = products.require(line.productId());
            int stock = restored.getOrDefault(product, product.getStock());
            if (line.quantity() > Integer.MAX_VALUE - stock) {
                throw new IllegalArgumentException("Stock limit exceeded for " + product.getName());
            }
            restored.put(product, stock + line.quantity());
        }
        return () -> restored.forEach(Product::setStock);
    }
}
