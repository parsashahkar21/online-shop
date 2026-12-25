package ir.ac.shop;

import ir.ac.shop.catalog.ProductSortPolicy;
import ir.ac.shop.config.ShopContext;
import ir.ac.shop.model.Address;
import ir.ac.shop.model.Money;
import ir.ac.shop.model.OrderStatus;
import ir.ac.shop.model.PaymentStatus;
import ir.ac.shop.model.Role;
import ir.ac.shop.payment.PaymentGatewayResult;
import ir.ac.shop.security.Sha256PasswordHasher;

public final class PaymentContractTest {
    private static void reject(Runnable operation) {
        try {
            operation.run();
            throw new AssertionError("Invalid gateway response accepted");
        } catch (IllegalArgumentException expected) {
            // The synchronous gateway contract rejected this result.
        }
    }

    public static void main(String[] args) {
        reject(() -> new PaymentGatewayResult("ref", PaymentStatus.REFUNDED));
        reject(() -> new PaymentGatewayResult(" ", PaymentStatus.SUCCESS));
        reject(() -> new PaymentGatewayResult("ref", null));
        var shop = ShopContext.create(new Sha256PasswordHasher(), (amount, approved) -> {
            if (!Money.of("20").equals(amount)) throw new AssertionError("Incorrect charge");
            return new PaymentGatewayResult("test", approved ? PaymentStatus.SUCCESS : PaymentStatus.PENDING);
        }, new ProductSortPolicy());
        var buyer = shop.users().register("buyer@example.org", "09120000000",
                "Buyer", "password123", Role.CUSTOMER).getId();
        var category = shop.products().createCategory("Books").id();
        var book = shop.products().add("Book", "Guide", Money.of("10"), 5, category);
        shop.carts().addOrUpdate(buyer, book.getId(), 2);
        var order = shop.orders().checkout(buyer, new Address("Tehran", "St", "12345"));
        book.changePrice(Money.of("30"));
        reject(() -> shop.payments().pay(order.getId(), buyer, false));
        if (!shop.payments().byOrder(order.getId()).isEmpty()
                || order.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new AssertionError("Invalid response changed order or history");
        }
        shop.payments().pay(order.getId(), buyer, true);
        if (order.getStatus() != OrderStatus.PAID) throw new AssertionError("Retry failed");
        System.out.println("Payment contract checks passed");
    }
}
