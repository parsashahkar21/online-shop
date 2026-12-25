package ir.ac.shop.cli;

import ir.ac.shop.model.Address;
import ir.ac.shop.model.CartItem;
import ir.ac.shop.model.Category;
import ir.ac.shop.model.Money;
import ir.ac.shop.model.Order;
import ir.ac.shop.model.OrderItem;
import ir.ac.shop.model.Payment;
import ir.ac.shop.model.Product;
import ir.ac.shop.model.ProductQuery;
import ir.ac.shop.model.Review;
import ir.ac.shop.model.Role;
import ir.ac.shop.model.SortBy;
import ir.ac.shop.model.User;
import ir.ac.shop.service.CartService;
import ir.ac.shop.service.OrderService;
import ir.ac.shop.service.PaymentService;
import ir.ac.shop.service.ProductService;
import ir.ac.shop.service.ReviewService;
import ir.ac.shop.service.UserService;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;
import java.util.UUID;
import java.util.function.Supplier;

public final class ShopCli {

    private final Supplier<String> lines;
    private final UserService users;
    private final ProductService products;
    private final CartService carts;
    private final OrderService orders;
    private final PaymentService payments;
    private final ReviewService reviews;
    private User current;

    public ShopCli(
            Scanner input,
            UserService users,
            ProductService products,
            CartService carts,
            OrderService orders,
            PaymentService payments,
            ReviewService reviews
    ) {
        this(() -> input.nextLine(), users, products, carts, orders, payments, reviews);
    }

    public ShopCli(
            Supplier<String> lines,
            UserService users,
            ProductService products,
            CartService carts,
            OrderService orders,
            PaymentService payments,
            ReviewService reviews
    ) {
        this.lines = Objects.requireNonNull(lines, "lines");
        this.users = users;
        this.products = products;
        this.carts = carts;
        this.orders = orders;
        this.payments = payments;
        this.reviews = reviews;
    }

    public void run() {
        System.out.println("Online Shop | in-memory storage");
        while (true) {
            try {
                printMenu();
                String choice = ask("Choose");
                if ("0".equals(choice)) {
                    System.out.println("Goodbye");
                    return;
                }
                dispatch(choice);
            } catch (RuntimeException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("=== Account ===");
        System.out.println("1  Register");
        System.out.println("2  Login");
        System.out.println("3  Logout");
        System.out.println("4  Reset password");
        System.out.println("5  View profile");
        System.out.println("6  Edit profile");
        System.out.println("7  Change password");
        System.out.println("8  Manage addresses");
        System.out.println();
        System.out.println("=== Catalog ===");
        System.out.println("9  List products");
        System.out.println("10 List categories");
        System.out.println("11 Products by category");
        System.out.println("12 Search / filter / sort");
        System.out.println("13 Product details");
        System.out.println();
        System.out.println("=== Cart & Orders ===");
        System.out.println("14 Add to cart");
        System.out.println("15 View cart");
        System.out.println("16 Update cart item");
        System.out.println("17 Remove cart item");
        System.out.println("18 Clear cart");
        System.out.println("19 Checkout");
        System.out.println("20 My orders");
        System.out.println("21 Order details");
        System.out.println("22 Pay order");
        System.out.println("23 Cancel order");
        System.out.println();
        System.out.println("=== Reviews ===");
        System.out.println("24 Submit review");
        System.out.println("25 View reviews");
        System.out.println();
        System.out.println("=== Admin ===");
        System.out.println("26 Add product");
        System.out.println("27 Edit product");
        System.out.println("28 Deactivate product");
        System.out.println("29 Activate product");
        System.out.println("30 Set stock");
        System.out.println("31 List all orders");
        System.out.println("32 Ship order");
        System.out.println("33 Deliver order");
        System.out.println();
        System.out.println("0  Exit");
    }

    private void dispatch(String choice) {
        switch (choice) {
            case "1" -> register();
            case "2" -> login();
            case "3" -> logout();
            case "4" -> resetPassword();
            case "5" -> viewProfile();
            case "6" -> editProfile();
            case "7" -> changePassword();
            case "8" -> manageAddresses();
            case "9" -> listProducts();
            case "10" -> listCategories();
            case "11" -> productsByCategory();
            case "12" -> searchFilterSort();
            case "13" -> productDetails();
            case "14" -> addToCart();
            case "15" -> viewCart();
            case "16" -> updateCartItem();
            case "17" -> removeCartItem();
            case "18" -> clearCart();
            case "19" -> checkout();
            case "20" -> myOrders();
            case "21" -> orderDetails();
            case "22" -> payOrder();
            case "23" -> cancelOrder();
            case "24" -> submitReview();
            case "25" -> viewReviews();
            case "26" -> adminAddProduct();
            case "27" -> adminEditProduct();
            case "28" -> adminDeactivateProduct();
            case "29" -> adminActivateProduct();
            case "30" -> adminSetStock();
            case "31" -> adminListOrders();
            case "32" -> adminShip();
            case "33" -> adminDeliver();
            default -> System.out.println("Unknown command");
        }
    }

    private void register() {
        String email = ask("Email");
        String phone = ask("Phone");
        String name = ask("Name");
        String password = ask("Password");
        current = users.register(email, phone, name, password, Role.CUSTOMER);
        System.out.println("Registered. User id: " + current.getId());
    }

    private void login() {
        current = users.login(ask("Email"), ask("Password"));
        System.out.println("Welcome " + current.getName() + " (" + current.getRole() + ")");
    }

    private void logout() {
        requireLogin();
        current = null;
        System.out.println("Logged out");
    }

    private void resetPassword() {
        String email = ask("Email");
        String code = users.requestPasswordReset(email);
        System.out.println("Reset code (simulated email): " + code);
        String entered = ask("Enter reset code");
        String newPassword = ask("New password");
        users.resetPassword(email, entered, newPassword);
        System.out.println("Password updated");
    }

    private void viewProfile() {
        User user = users.viewProfile(requireLogin().getId());
        System.out.println("Id: " + user.getId());
        System.out.println("Email: " + user.getEmail());
        System.out.println("Phone: " + user.getPhone());
        System.out.println("Name: " + user.getName());
        System.out.println("Role: " + user.getRole());
        System.out.println("Addresses: " + user.getAddresses().size());
    }

    private void editProfile() {
        User user = requireLogin();
        users.updateProfile(user.getId(), ask("New name"));
        current = users.require(user.getId());
        System.out.println("Profile updated");
    }

    private void changePassword() {
        User user = requireLogin();
        users.changePassword(user.getId(), ask("Current password"), ask("New password"));
        System.out.println("Password changed");
    }

    private void manageAddresses() {
        User user = requireCustomer();
        System.out.println("1 Add  2 Update  3 Remove  4 List");
        String action = ask("Action");
        switch (action) {
            case "1" -> {
                users.addAddress(user.getId(), readAddress());
                System.out.println("Address added");
            }
            case "2" -> {
                listAddresses(user.getId());
                int index = Integer.parseInt(ask("Address index"));
                users.updateAddress(user.getId(), index, readAddress());
                System.out.println("Address updated");
            }
            case "3" -> {
                listAddresses(user.getId());
                int index = Integer.parseInt(ask("Address index"));
                users.removeAddress(user.getId(), index);
                System.out.println("Address removed");
            }
            case "4" -> listAddresses(user.getId());
            default -> System.out.println("Unknown address action");
        }
        current = users.require(user.getId());
    }

    private void listAddresses(UUID userId) {
        List<Address> addresses = users.listAddresses(userId);
        if (addresses.isEmpty()) {
            System.out.println("No saved addresses");
            return;
        }
        for (int i = 0; i < addresses.size(); i++) {
            System.out.println(i + " | " + addresses.get(i));
        }
    }

    private void listProducts() {
        products.listActive().forEach(this::showProduct);
    }

    private void listCategories() {
        for (Category category : products.listCategories()) {
            System.out.println(category.id() + " | " + category.name());
        }
    }

    private void productsByCategory() {
        UUID categoryId = uuid("Category UUID");
        products.byCategory(categoryId).forEach(this::showProduct);
    }

    private void searchFilterSort() {
        ProductQuery query = new ProductQuery();
        String keyword = ask("Keyword (blank=skip)");
        if (!keyword.isBlank()) {
            query.setKeyword(keyword);
        }

        String category = ask("Category UUID (blank=skip)");
        if (!category.isBlank()) {
            query.setCategoryId(UUID.fromString(category));
        }

        String minPrice = ask("Min price (blank=skip)");
        if (!minPrice.isBlank()) {
            query.setMinPrice(Money.of(minPrice));
        }

        String maxPrice = ask("Max price (blank=skip)");
        if (!maxPrice.isBlank()) {
            query.setMaxPrice(Money.of(maxPrice));
        }

        String minRating = ask("Min rating 1-5 (blank=skip)");
        if (!minRating.isBlank()) {
            query.setMinRating(Double.parseDouble(minRating));
        }

        String sort = ask("Sort NAME|PRICE_ASC|PRICE_DESC|RATING");
        query.setSortBy(SortBy.valueOf(sort.trim().toUpperCase(Locale.ROOT)));
        products.filter(query).forEach(this::showProduct);
    }

    private void productDetails() {
        Product product = products.require(uuid("Product UUID"));
        showProduct(product);
        System.out.println("Description: " + product.getDescription());
        System.out.println("Category: " + product.getCategoryId());
        System.out.println("Active: " + product.isActive());
    }

    private void addToCart() {
        User user = requireCustomer();
        carts.addOrUpdate(
                user.getId(),
                uuid("Product UUID"),
                Integer.parseInt(ask("Quantity"))
        );
        System.out.println("Cart updated. Total: " + carts.total(user.getId()));
    }

    private void viewCart() {
        User user = requireCustomer();
        for (CartItem item : carts.get(user.getId()).getItems()) {
            Product product = products.require(item.getProductId());
            System.out.println(
                    product.getId()
                            + " | " + product.getName()
                            + " | qty=" + item.getQuantity()
                            + " | unit=" + product.getPrice()
            );
        }
        System.out.println("Total: " + carts.total(user.getId()));
    }

    private void updateCartItem() {
        User user = requireCustomer();
        carts.setQuantity(
                user.getId(),
                uuid("Product UUID"),
                Integer.parseInt(ask("New quantity (0 removes)"))
        );
        System.out.println("Cart updated. Total: " + carts.total(user.getId()));
    }

    private void removeCartItem() {
        User user = requireCustomer();
        carts.removeItem(user.getId(), uuid("Product UUID"));
        System.out.println("Item removed. Total: " + carts.total(user.getId()));
    }

    private void clearCart() {
        User user = requireCustomer();
        carts.clear(user.getId());
        System.out.println("Cart cleared");
    }

    private void checkout() {
        User user = requireCustomer();
        System.out.println("1 New address  2 Saved address");
        String mode = ask("Mode");
        Order order;
        if ("2".equals(mode)) {
            listAddresses(user.getId());
            int index = Integer.parseInt(ask("Address index"));
            order = orders.checkoutWithSavedAddress(user.getId(), index);
        } else {
            order = orders.checkout(user.getId(), readAddress());
            users.addAddress(user.getId(), order.getShippingAddress());
            current = users.require(user.getId());
        }
        System.out.println("Order created: " + order.getId());
        System.out.println("Total: " + order.getTotal());
        System.out.println("Status: " + order.getStatus() + " / " + order.getPaymentStatus());
    }

    private void myOrders() {
        User user = requireCustomer();
        for (Order order : orders.byUser(user.getId())) {
            System.out.println(
                    order.getId()
                            + " | " + order.getStatus()
                            + " | pay=" + order.getPaymentStatus()
                            + " | " + order.getTotal()
            );
        }
    }

    private void orderDetails() {
        User user = requireCustomer();
        Order order = orders.requireOwned(uuid("Order UUID"), user.getId());
        printOrderDetails(order, false);
    }

    private void payOrder() {
        User user = requireCustomer();
        UUID orderId = uuid("Order UUID");
        String gateway = ask("Gateway result (ok/fail)");
        boolean approved = switch (gateway.toLowerCase(Locale.ROOT)) {
            case "ok" -> true;
            case "fail" -> false;
            default -> throw new IllegalArgumentException("Enter ok or fail");
        };
        Payment payment = payments.pay(orderId, user.getId(), approved);
        Order order = orders.require(orderId);
        System.out.println("Payment id: " + payment.getId());
        System.out.println("Gateway ref: " + payment.getGatewayReference());
        System.out.println("Payment status: " + payment.getStatus());
        System.out.println("Order status: " + order.getStatus() + " / " + order.getPaymentStatus());
    }

    private void cancelOrder() {
        User user = requireCustomer();
        orders.cancelOwned(uuid("Order UUID"), user.getId());
        System.out.println("Order cancelled");
    }

    private void submitReview() {
        User user = requireCustomer();
        Review review = reviews.submit(
                user.getId(),
                uuid("Product UUID"),
                Integer.parseInt(ask("Rating 1-5")),
                ask("Comment")
        );
        System.out.println("Review saved: " + review.getId());
    }

    private void viewReviews() {
        UUID productId = uuid("Product UUID");
        List<Review> list = reviews.byProduct(productId);
        if (list.isEmpty()) {
            System.out.println("No reviews yet");
            return;
        }
        for (Review review : list) {
            System.out.println(
                    review.getAuthorName()
                            + " | " + review.getRating() + "/5"
                            + " | " + review.getComment()
            );
        }
    }

    private void adminAddProduct() {
        requireAdmin();
        Category category = products.createCategory(ask("Category name"));
        Product product = products.add(
                ask("Name"),
                ask("Description"),
                Money.of(ask("Price")),
                Integer.parseInt(ask("Stock")),
                category.id()
        );
        showProduct(product);
    }

    private void adminEditProduct() {
        requireAdmin();
        UUID productId = uuid("Product UUID");
        products.updateProduct(
                productId,
                ask("New name"),
                ask("New description"),
                Money.of(ask("New price")),
                uuid("Category UUID")
        );
        showProduct(products.require(productId));
    }

    private void adminDeactivateProduct() {
        requireAdmin();
        products.deactivate(uuid("Product UUID"));
        System.out.println("Product deactivated");
    }

    private void adminActivateProduct() {
        requireAdmin();
        products.activate(uuid("Product UUID"));
        System.out.println("Product activated");
    }

    private void adminSetStock() {
        requireAdmin();
        UUID productId = uuid("Product UUID");
        products.setStock(productId, Integer.parseInt(ask("New stock")));
        Product product = products.require(productId);
        System.out.println(product.getName() + " stock=" + product.getStock());
    }

    private void adminListOrders() {
        requireAdmin();
        for (Order order : orders.listAll()) {
            System.out.println(
                    order.getId()
                            + " | user=" + order.getUserId()
                            + " | " + order.getStatus()
                            + " | pay=" + order.getPaymentStatus()
                            + " | " + order.getTotal()
            );
        }
    }

    private void adminShip() {
        requireAdmin();
        orders.ship(uuid("Order UUID"));
        System.out.println("Order marked as shipped");
    }

    private void adminDeliver() {
        requireAdmin();
        orders.deliver(uuid("Order UUID"));
        System.out.println("Order marked as delivered");
    }

    private void printOrderDetails(Order order, boolean includeSensitivePayment) {
        System.out.println("Order: " + order.getId());
        System.out.println("Status: " + order.getStatus());
        System.out.println("Payment: " + order.getPaymentStatus());
        System.out.println("Total: " + order.getTotal());
        System.out.println("Created: " + order.getCreatedAt());
        System.out.println("Ship to: " + order.getShippingAddress());
        for (OrderItem item : order.getItems()) {
            System.out.println(
                    " - " + item.productName()
                            + " x" + item.quantity()
                            + " @ " + item.unitPrice()
                            + " = " + item.subtotal()
            );
        }
        if (includeSensitivePayment) {
            for (Payment payment : payments.byOrder(order.getId())) {
                System.out.println(
                        "Payment attempt: " + payment.getStatus()
                                + " ref=" + payment.getGatewayReference()
                );
            }
        }
    }

    private void showProduct(Product product) {
        System.out.println(
                product.getId()
                        + " | " + product.getName()
                        + " | " + product.getPrice()
                        + " | stock=" + product.getStock()
                        + " | rating="
                        + String.format(Locale.ROOT, "%.1f", product.getAverageRating())
                        + "(" + product.getRatingCount() + ")"
        );
    }

    private Address readAddress() {
        return new Address(ask("City"), ask("Street"), ask("Postal code"));
    }

    private String ask(String label) {
        System.out.print(label + ": ");
        System.out.flush();
        return lines.get().trim();
    }

    private UUID uuid(String label) {
        return UUID.fromString(ask(label));
    }

    private User requireLogin() {
        if (current == null) {
            throw new IllegalStateException("Login required");
        }
        current = users.require(current.getId());
        return current;
    }

    private User requireCustomer() {
        User user = requireLogin();
        if (user.getRole() != Role.CUSTOMER) {
            throw new IllegalStateException("Customer login required");
        }
        return user;
    }

    private User requireAdmin() {
        User user = requireLogin();
        if (user.getRole() != Role.ADMIN) {
            throw new IllegalStateException("Admin login required");
        }
        return user;
    }
}
