package ir.ac.shop;

import ir.ac.shop.model.Address;
import ir.ac.shop.model.Category;
import ir.ac.shop.model.Money;
import ir.ac.shop.model.Order;
import ir.ac.shop.model.OrderStatus;
import ir.ac.shop.model.Payment;
import ir.ac.shop.model.PaymentStatus;
import ir.ac.shop.model.Product;
import ir.ac.shop.model.ProductQuery;
import ir.ac.shop.model.Review;
import ir.ac.shop.model.Role;
import ir.ac.shop.model.SortBy;
import ir.ac.shop.model.User;
import ir.ac.shop.config.ShopContext;
import ir.ac.shop.service.CartService;
import ir.ac.shop.service.OrderService;
import ir.ac.shop.service.PaymentService;
import ir.ac.shop.service.ProductService;
import ir.ac.shop.service.ReviewService;
import ir.ac.shop.service.UserService;

import java.util.ArrayList;
import java.util.List;

public final class FullFeatureE2ETest {

    private static final List<String> failures = new ArrayList<>();
    private static int passed;

    private static void check(boolean condition, String name) {
        if (condition) {
            System.out.println("PASS  " + name);
            passed++;
        } else {
            System.out.println("FAIL  " + name);
            failures.add(name);
        }
    }

    private static void expectError(Runnable action, String name) {
        try {
            action.run();
            check(false, name + " (expected error)");
        } catch (RuntimeException exception) {
            check(true, name + " -> " + exception.getMessage());
        }
    }

    public static void main(String[] args) {
        ShopContext shop = ShopContext.create();
        UserService users = shop.users();
        ProductService products = shop.products();
        CartService carts = shop.carts();
        OrderService orders = shop.orders();
        PaymentService payments = shop.payments();
        ReviewService reviews = shop.reviews();

        User alice = users.register(
                "alice@shop.test",
                "09121111111",
                "Alice",
                "password123",
                Role.CUSTOMER
        );
        check(alice.getEmail().equals("alice@shop.test"), "US1 register email");
        check(alice.getPhone().equals("09121111111"), "US1 register phone");
        check(alice.getRole() == Role.CUSTOMER, "US1 register role");

        expectError(
                () -> users.register("alice@shop.test", "09122222222", "X", "password123", Role.CUSTOMER),
                "US1 duplicate email rejected"
        );
        expectError(
                () -> users.register("bob@shop.test", "09121111111", "X", "password123", Role.CUSTOMER),
                "US1 duplicate phone rejected"
        );
        expectError(
                () -> users.register("bad", "09123333333", "X", "password123", Role.CUSTOMER),
                "US1 invalid email rejected"
        );
        expectError(
                () -> users.register("ok@shop.test", "09123333333", "X", "short", Role.CUSTOMER),
                "US1 short password rejected"
        );

        check(users.login("alice@shop.test", "password123") == alice, "US2 login success");
        expectError(() -> users.login("alice@shop.test", "wrongpass"), "US2 login wrong password");
        expectError(() -> users.login("", "password123"), "US2 login empty email");
        expectError(() -> users.login("alice@shop.test", ""), "US2 login empty password");

        users.deactivate(alice.getId());
        expectError(() -> users.require(alice.getId()), "US3 inactive blocked");
        alice.activate();
        check(users.require(alice.getId()).isActive(), "US3 reactivate");

        String code = users.requestPasswordReset("alice@shop.test");
        check(code != null && code.length() == 6, "US4 reset code issued");
        expectError(
                () -> users.resetPassword("alice@shop.test", "000000", "password999"),
                "US4 bad code rejected"
        );
        users.resetPassword("alice@shop.test", code, "password999");
        check(users.login("alice@shop.test", "password999") == alice, "US4 reset applied");
        users.changePassword(alice.getId(), "password999", "password123");
        check(users.login("alice@shop.test", "password123") == alice, "US change password");

        users.updateProfile(alice.getId(), "Alice A");
        check(users.viewProfile(alice.getId()).getName().equals("Alice A"), "US5/6 edit profile");
        expectError(() -> users.updateProfile(alice.getId(), "  "), "US5/6 blank name rejected");

        users.addAddress(alice.getId(), new Address("Tehran", "Valiasr", "11111"));
        users.addAddress(alice.getId(), new Address("Shiraz", "Zand", "22222"));
        check(users.listAddresses(alice.getId()).size() == 2, "US7 add addresses");
        users.updateAddress(alice.getId(), 0, new Address("Tehran", "Enghelab", "11112"));
        check(users.listAddresses(alice.getId()).get(0).street().equals("Enghelab"), "US7 update address");
        users.removeAddress(alice.getId(), 1);
        check(users.listAddresses(alice.getId()).size() == 1, "US7 remove address");

        User admin = users.register(
                "admin@shop.test",
                "09000000001",
                "Admin",
                "admin12345",
                Role.ADMIN
        );
        Category books = products.createCategory("Books");
        Category gadgets = products.createCategory("Gadgets");
        check(products.listCategories().size() == 2, "US8 list categories");

        Product handbook = products.add(
                "Java Handbook",
                "Programming guide",
                Money.of("250000"),
                15,
                books.id()
        );
        Product mouse = products.add(
                "Wireless Mouse",
                "USB mouse",
                Money.of("480000"),
                8,
                gadgets.id()
        );
        Product cheap = products.add(
                "Bookmark",
                "Paper bookmark",
                Money.of("5000"),
                50,
                books.id()
        );
        check(products.listActive().size() == 3, "US8/9 list products");
        check(products.byCategory(books.id()).size() == 2, "US13/14 by category");
        check(products.require(handbook.getId()).getName().equals("Java Handbook"), "US9 product details");

        ProductQuery q = new ProductQuery();
        q.setKeyword("mouse");
        check(products.filter(q).size() == 1, "US10 keyword search");

        q = new ProductQuery();
        q.setMinPrice(Money.of("100000"));
        q.setMaxPrice(Money.of("300000"));
        check(products.filter(q).size() == 1, "US11 price filter");

        q = new ProductQuery();
        q.setCategoryId(books.id());
        q.setSortBy(SortBy.PRICE_DESC);
        List<Product> sorted = products.filter(q);
        check(sorted.get(0).getId().equals(handbook.getId()), "US12 sort price desc");

        expectError(() -> {
            ProductQuery bad = new ProductQuery();
            bad.setKeyword("x".repeat(101));
        }, "US10 keyword length limit");

        expectError(() -> {
            ProductQuery bad = new ProductQuery();
            bad.setMinRating(6.0);
        }, "US11 invalid min rating");

        carts.addOrUpdate(alice.getId(), handbook.getId(), 2);
        carts.addOrUpdate(alice.getId(), handbook.getId(), 1);
        check(
                carts.get(alice.getId()).getItems().iterator().next().getQuantity() == 3,
                "US15 merge cart lines"
        );
        check(carts.total(alice.getId()).equals(Money.of("750000")), "US16/17 cart total");

        carts.setQuantity(alice.getId(), handbook.getId(), 2);
        check(
                carts.get(alice.getId()).getItems().iterator().next().getQuantity() == 2,
                "US17 update quantity"
        );

        carts.addOrUpdate(alice.getId(), mouse.getId(), 1);
        carts.removeItem(alice.getId(), mouse.getId());
        check(carts.get(alice.getId()).getItems().size() == 1, "US18 remove cart item");

        expectError(
                () -> carts.addOrUpdate(alice.getId(), handbook.getId(), 100),
                "US15 overstock rejected"
        );

        carts.clear(alice.getId());
        check(carts.get(alice.getId()).isEmpty(), "US19 clear cart");

        carts.addOrUpdate(alice.getId(), handbook.getId(), 2);
        carts.addOrUpdate(alice.getId(), cheap.getId(), 1);
        int stockBefore = handbook.getStock();
        Order order = orders.checkoutWithSavedAddress(alice.getId(), 0);
        check(order.getStatus() == OrderStatus.PLACED, "US20/21/22 order placed");
        check(order.getTotal().equals(Money.of("505000")), "US22 system total");
        check(handbook.getStock() == stockBefore - 2, "US22 stock reserved");
        check(carts.get(alice.getId()).isEmpty(), "US22 cart cleared after checkout");

        Payment failed = payments.pay(order.getId(), alice.getId(), false);
        check(failed.getStatus() == PaymentStatus.FAILED, "US24 payment failed");
        check(order.getPaymentStatus() == PaymentStatus.FAILED, "US24 order payment failed");
        check(order.canRetryPayment(), "US24 retry allowed");

        Payment ok = payments.pay(order.getId(), alice.getId(), true);
        check(ok.getStatus() == PaymentStatus.SUCCESS, "US23 payment success");
        check(order.getStatus() == OrderStatus.PAID, "US25 order paid");
        check(order.getPaymentStatus() == PaymentStatus.SUCCESS, "US25 payment status");
        expectError(
                () -> payments.pay(order.getId(), alice.getId(), true),
                "US25 duplicate pay blocked"
        );

        check(orders.byUser(alice.getId()).size() == 1, "US26 order history");
        Order details = orders.requireOwned(order.getId(), alice.getId());
        check(details.getItems().size() == 2, "US27 order details items");
        expectError(
                () -> orders.requireOwned(order.getId(), admin.getId()),
                "US27 foreign order blocked"
        );

        check(orders.listAll().size() == 1, "US36 admin list orders");
        orders.ship(order.getId());
        check(order.getStatus() == OrderStatus.SHIPPED, "US36 ship");
        orders.deliver(order.getId());
        check(order.getStatus() == OrderStatus.DELIVERED, "US36 deliver");

        expectError(
                () -> reviews.submit(alice.getId(), mouse.getId(), 5, "Nope"),
                "US30 review without purchase blocked"
        );
        Review review = reviews.submit(alice.getId(), handbook.getId(), 5, "Excellent");
        check(review.getRating() == 5, "US30/31 submit review");
        check(handbook.getAverageRating() == 5.0, "US31 rating applied");
        check(reviews.byProduct(handbook.getId()).size() == 1, "US32 view reviews");
        expectError(
                () -> reviews.submit(alice.getId(), handbook.getId(), 4, "Again"),
                "US31 duplicate review blocked"
        );
        expectError(
                () -> reviews.submit(alice.getId(), cheap.getId(), 0, "bad"),
                "US31 invalid rating blocked"
        );

        ProductQuery rated = new ProductQuery();
        rated.setMinRating(4.0);
        rated.setSortBy(SortBy.RATING);
        check(products.filter(rated).size() == 1, "US12 rating filter/sort");

        products.updateProduct(
                mouse.getId(),
                "Wireless Mouse Pro",
                "Updated mouse",
                Money.of("500000"),
                gadgets.id()
        );
        check(products.require(mouse.getId()).getName().equals("Wireless Mouse Pro"), "US34 edit product");

        products.setStock(mouse.getId(), 20);
        check(mouse.getStock() == 20, "US28/29 set stock");
        products.restock(mouse.getId(), 5);
        check(mouse.getStock() == 25, "US29 restock");
        expectError(() -> products.setStock(mouse.getId(), -1), "US29 negative stock blocked");

        products.deactivate(mouse.getId());
        check(
                products.listActive().stream().noneMatch(p -> p.getId().equals(mouse.getId())),
                "US35 hidden when inactive"
        );
        expectError(
                () -> carts.addOrUpdate(alice.getId(), mouse.getId(), 1),
                "US35 inactive not purchasable"
        );
        check(orders.require(order.getId()).getItems().size() == 2, "US35 order history kept");
        products.activate(mouse.getId());
        check(products.requireActive(mouse.getId()).isActive(), "US35 reactivate");

        carts.addOrUpdate(alice.getId(), cheap.getId(), 2);
        int cheapStock = cheap.getStock();
        Order cancellable = orders.checkout(alice.getId(), new Address("Isfahan", "ChaharBagh", "33333"));
        payments.pay(cancellable.getId(), alice.getId(), true);
        orders.cancelOwned(cancellable.getId(), alice.getId());
        check(cancellable.getStatus() == OrderStatus.CANCELLED, "cancel after pay");
        check(cancellable.getPaymentStatus() == PaymentStatus.REFUNDED, "refund status");
        check(cheap.getStock() == cheapStock, "restock after cancel");

        expectError(() -> orders.cancel(order.getId()), "cannot cancel delivered");
        expectError(
                () -> carts.addOrUpdate(admin.getId(), handbook.getId(), 1),
                "admin blocked from cart"
        );

        System.out.println();
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failures.size());
        if (!failures.isEmpty()) {
            System.out.println("Failures:");
            for (String failure : failures) {
                System.out.println(" - " + failure);
            }
            System.exit(1);
        }
        System.out.println("ALL FEATURE CHECKS PASSED");
    }
}
