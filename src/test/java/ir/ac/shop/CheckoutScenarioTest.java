package ir.ac.shop;

import ir.ac.shop.config.ShopContext;
import ir.ac.shop.model.Address;
import ir.ac.shop.model.Money;
import ir.ac.shop.model.OrderStatus;
import ir.ac.shop.model.PaymentStatus;
import ir.ac.shop.model.Role;

import java.util.List;

/** Reproduce the object and sequence diagrams using the public service APIs. */
public final class CheckoutScenarioTest {
    private static void check(boolean condition, String reason) {
        if (!condition) throw new AssertionError(reason);
    }

    public static void main(String[] args) {
        var shop = ShopContext.create();
        var alice = shop.users().register("alice@shop.test", "09120000001", "Alice",
                "password123", Role.CUSTOMER).getId();
        var address = new Address("Tehran", "Street 2", "22222");
        shop.users().addAddress(alice, address);
        var books = shop.products().createCategory("Books");
        var book = shop.products().add("Java Handbook", "Programming guide",
                Money.of("250000"), 15, books.id());
        shop.carts().addOrUpdate(alice, book.getId(), 2);
        var order = shop.orders().checkoutWithSavedAddress(alice, 0);
        check(order.getShippingAddress().equals(address), "address snapshot");
        check(order.getItems().size() == 1 && order.getItems().get(0).quantity() == 2, "line");
        check(order.getTotal().equals(Money.of("500000")), "total");
        check(shop.carts().get(alice).isEmpty(), "cart cleared");
        var decline = shop.payments().pay(order.getId(), alice, false);
        check(order.canRetryPayment() && decline.getStatus() == PaymentStatus.FAILED, "decline");
        var approval = shop.payments().pay(order.getId(), alice, true);
        check(approval.getStatus() == PaymentStatus.SUCCESS && approval.getAmount().equals(order.getTotal()),
                "approval");
        check(shop.payments().byOrder(order.getId()).equals(List.of(decline, approval)), "attempts");
        check(book.getStock() == 13 && order.getStatus() == OrderStatus.PAID, "single reservation");
        shop.reviews().submit(alice, book.getId(), 5, "Great book");
        check(book.getAverageRating() == 5 && book.getRatingCount() == 1, "review");
        System.out.println("Checkout scenario checks passed");
    }
}
