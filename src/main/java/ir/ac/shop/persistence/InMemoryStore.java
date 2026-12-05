package ir.ac.shop.persistence;

import ir.ac.shop.model.Cart;
import ir.ac.shop.model.Category;
import ir.ac.shop.model.Order;
import ir.ac.shop.model.PasswordResetToken;
import ir.ac.shop.model.Payment;
import ir.ac.shop.model.Product;
import ir.ac.shop.model.Review;
import ir.ac.shop.model.User;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class InMemoryStore {

    final Map<UUID, User> users = new LinkedHashMap<>();
    final Map<String, UUID> emailIndex = new HashMap<>();
    final Map<String, UUID> phoneIndex = new HashMap<>();
    final Map<UUID, Category> categories = new LinkedHashMap<>();
    final Map<UUID, Product> products = new LinkedHashMap<>();
    final Map<UUID, Cart> carts = new HashMap<>();
    final Map<UUID, Order> orders = new LinkedHashMap<>();
    final Map<UUID, Payment> payments = new LinkedHashMap<>();
    final Map<UUID, Review> reviews = new LinkedHashMap<>();
    final Map<String, PasswordResetToken> resetTokens = new HashMap<>();
}
