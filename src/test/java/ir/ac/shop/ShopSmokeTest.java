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

public final class ShopSmokeTest {

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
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
                "alice@example.org",
                "09120000001",
                "Alice",
                "password123",
                Role.CUSTOMER
        );
        check(users.login("alice@example.org", "password123") == alice, "login");

        users.updateProfile(alice.getId(), "Alice Updated");
        check(users.require(alice.getId()).getName().equals("Alice Updated"), "profile");

        users.addAddress(alice.getId(), new Address("Tehran", "Street 1", "11111"));
        users.updateAddress(alice.getId(), 0, new Address("Tehran", "Street 2", "22222"));
        check(users.listAddresses(alice.getId()).size() == 1, "address");

        String code = users.requestPasswordReset("alice@example.org");
        users.resetPassword("alice@example.org", code, "password456");
        check(users.login("alice@example.org", "password456") == alice, "reset");

        Category category = products.createCategory("Test");
        Product book = products.add(
                "Book",
                "Book description",
                Money.of("12.50"),
                3,
                category.id()
        );
        Product pen = products.add(
                "Pen",
                "Blue pen",
                Money.of("2.00"),
                10,
                category.id()
        );

        ProductQuery query = new ProductQuery();
        query.setKeyword("book");
        query.setMinPrice(Money.of("10"));
        query.setSortBy(SortBy.PRICE_ASC);
        check(products.filter(query).size() == 1, "filter");

        carts.addOrUpdate(alice.getId(), book.getId(), 2);
        check(carts.total(alice.getId()).equals(Money.of("25")), "cart total");
        carts.setQuantity(alice.getId(), book.getId(), 1);
        carts.addOrUpdate(alice.getId(), book.getId(), 1);
        check(carts.get(alice.getId()).getItems().iterator().next().getQuantity() == 2, "merge");

        Order order = orders.checkout(
                alice.getId(),
                new Address("Tehran", "Street 2", "22222")
        );
        check(book.getStock() == 1, "stock reserved");

        Payment failed = payments.pay(order.getId(), alice.getId(), false);
        check(failed.getStatus() == PaymentStatus.FAILED, "payment fail");
        check(order.canRetryPayment(), "retry allowed");

        Payment success = payments.pay(order.getId(), alice.getId(), true);
        check(success.getStatus() == PaymentStatus.SUCCESS, "payment ok");
        check(order.getStatus() == OrderStatus.PAID, "order paid");

        boolean duplicateBlocked = false;
        try {
            payments.pay(order.getId(), alice.getId(), true);
        } catch (IllegalStateException exception) {
            duplicateBlocked = true;
        }
        check(duplicateBlocked, "no duplicate pay");

        orders.ship(order.getId());
        orders.deliver(order.getId());
        check(order.getStatus() == OrderStatus.DELIVERED, "delivered");

        Review review = reviews.submit(alice.getId(), book.getId(), 5, "Great book");
        check(review.getRating() == 5, "review");
        check(book.getAverageRating() == 5.0, "avg rating");
        check(reviews.byProduct(book.getId()).size() == 1, "list reviews");

        boolean beforePurchaseBlocked = false;
        try {
            reviews.submit(alice.getId(), pen.getId(), 4, "Nice");
        } catch (IllegalStateException exception) {
            beforePurchaseBlocked = true;
        }
        check(beforePurchaseBlocked, "must purchase first");

        products.deactivate(pen.getId());
        check(products.listActive().stream().noneMatch(p -> p.getId().equals(pen.getId())), "inactive");

        carts.addOrUpdate(alice.getId(), book.getId(), 1);
        Order next = orders.checkoutWithSavedAddress(alice.getId(), 0);
        payments.pay(next.getId(), alice.getId(), true);
        orders.cancel(next.getId());
        check(next.getPaymentStatus() == PaymentStatus.REFUNDED, "refund");
        check(book.getStock() == 1, "restock after cancel");

        products.setStock(book.getId(), 20);
        check(book.getStock() == 20, "admin stock");

        System.out.println("ALL SMOKE TESTS PASSED");
    }
}
