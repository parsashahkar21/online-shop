package ir.ac.shop;

import ir.ac.shop.config.ShopContext;
import ir.ac.shop.model.Address;
import ir.ac.shop.model.Money;
import ir.ac.shop.model.OrderStatus;
import ir.ac.shop.model.PaymentStatus;
import ir.ac.shop.model.Role;

public final class OrderInventoryTest {
    private static void check(boolean condition, String reason) {
        if (!condition) throw new AssertionError(reason);
    }

    public static void main(String[] args) {
        var shop = ShopContext.create();
        var buyer = shop.users().register("buyer@example.org", "09120000000",
                "Buyer", "password123", Role.CUSTOMER).getId();
        var category = shop.products().createCategory("Books").id();
        var first = shop.products().add("Book A", "A", Money.of("8"), 4, category);
        var second = shop.products().add("Book B", "B", Money.of("9"), 5, category);
        shop.carts().addOrUpdate(buyer, first.getId(), 1);
        shop.carts().addOrUpdate(buyer, second.getId(), 2);
        var address = new Address("Tehran", "Street", "12345");
        second.setStock(1);
        try {
            shop.orders().checkout(buyer, address);
            throw new AssertionError("Expected a stale stock rejection");
        } catch (IllegalArgumentException expected) {
            check(first.getStock() == 4 && second.getStock() == 1, "partial reservation");
            check(shop.carts().get(buyer).getItems().size() == 2, "lost cart");
            check(shop.orders().byUser(buyer).isEmpty(), "unexpected order");
        }
        second.setStock(5);
        var order = shop.orders().checkout(buyer, address);
        shop.payments().pay(order.getId(), buyer, true);
        second.setStock(Integer.MAX_VALUE);
        try {
            shop.orders().cancelOwned(order.getId(), buyer);
            throw new AssertionError("Expected an overflow rejection");
        } catch (IllegalArgumentException expected) {
            check(first.getStock() == 3 && second.getStock() == Integer.MAX_VALUE, "partial return");
            check(order.getStatus() == OrderStatus.PAID, "premature cancellation");
            check(order.getPaymentStatus() == PaymentStatus.SUCCESS, "premature refund");
        }
        second.setStock(3);
        second.deactivate();
        shop.orders().cancelOwned(order.getId(), buyer);
        check(first.getStock() == 4 && second.getStock() == 5, "return after retry");
        check(order.getPaymentStatus() == PaymentStatus.REFUNDED, "refund after retry");
        try {
            shop.orders().cancel(order.getId());
            throw new AssertionError("Duplicate cancellation accepted");
        } catch (IllegalStateException expected) {
            check(first.getStock() == 4 && second.getStock() == 5, "duplicate return");
        }
        System.out.println("Order inventory checks passed");
    }
}
