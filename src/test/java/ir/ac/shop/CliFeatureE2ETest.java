package ir.ac.shop;

import ir.ac.shop.cli.ShopCli;
import ir.ac.shop.config.ShopContext;
import ir.ac.shop.model.Category;
import ir.ac.shop.model.Money;
import ir.ac.shop.model.Role;
import ir.ac.shop.service.CartService;
import ir.ac.shop.service.OrderService;
import ir.ac.shop.service.PaymentService;
import ir.ac.shop.service.ProductService;
import ir.ac.shop.service.ReviewService;
import ir.ac.shop.service.UserService;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CliFeatureE2ETest {

    private static final List<String> failures = new ArrayList<>();
    private static int passed;

    private static void check(boolean condition, String name) {
        if (condition) {
            System.out.println("PASS  CLI " + name);
            passed++;
        } else {
            System.out.println("FAIL  CLI " + name);
            failures.add(name);
        }
    }

    private static String extractOrderId(String output) {
        Matcher matcher = Pattern.compile("Order created: ([0-9a-fA-F-]{36})").matcher(output);
        if (!matcher.find()) {
            throw new IllegalStateException("Order id not found\n" + output);
        }
        return matcher.group(1);
    }

    private static String extractResetCode(String output) {
        Matcher matcher = Pattern.compile("Reset code \\(simulated email\\): (\\d{6})").matcher(output);
        if (!matcher.find()) {
            throw new IllegalStateException("Reset code not found\n" + output);
        }
        return matcher.group(1);
    }

    public static void main(String[] args) {
        String fullOutput = runFullSession();

        check(fullOutput.contains("Online Shop"), "boot");
        check(fullOutput.contains("Registered"), "register");
        check(fullOutput.contains("Welcome Cli User"), "login");
        check(fullOutput.contains("cliuser@shop.test"), "view profile");
        check(fullOutput.contains("09125556666"), "view phone");
        check(fullOutput.contains("Profile updated"), "edit profile");
        check(fullOutput.contains("Password changed"), "change password");
        check(fullOutput.contains("Address added"), "add address");
        check(fullOutput.contains("Tehran, Main, 12345"), "list addresses");
        check(fullOutput.contains("Books"), "list categories");
        check(fullOutput.contains("Java Handbook"), "catalog products");
        check(fullOutput.contains("Wireless Mouse"), "search/filter");
        check(fullOutput.contains("Programming guide"), "product details");
        check(fullOutput.contains("Cart updated"), "add/update cart");
        check(fullOutput.contains("Total: 500000.00"), "cart total before update");
        check(fullOutput.contains("Item removed"), "remove cart item");
        check(fullOutput.contains("Order created:"), "checkout");
        check(fullOutput.contains("Error: Enter ok or fail"), "reject invalid gateway input");
        check(fullOutput.split("Payment id:", -1).length == 3, "record only explicit attempts");
        check(fullOutput.contains("FAILED"), "pay fail");
        check(fullOutput.contains("SUCCESS"), "pay ok");
        check(fullOutput.contains("Order status: PAID"), "order paid");
        check(fullOutput.contains("Logged out"), "logout");
        check(fullOutput.contains("Welcome Admin"), "admin login");
        check(fullOutput.contains("shipped"), "admin ship");
        check(fullOutput.contains("delivered"), "admin deliver");
        check(fullOutput.contains("stock=42"), "admin set stock");
        check(fullOutput.contains("Wireless Mouse Pro"), "admin edit product");
        check(fullOutput.contains("Product deactivated"), "admin deactivate");
        check(fullOutput.contains("Product activated"), "admin activate");
        check(fullOutput.contains("Review saved"), "submit review");
        check(fullOutput.contains("Loved it"), "view reviews");
        check(fullOutput.contains("5/5"), "review score shown");
        check(fullOutput.contains("Cart cleared"), "clear cart");
        check(fullOutput.contains("Password updated"), "reset password");
        check(fullOutput.contains("Welcome Cli Renamed"), "login after reset");
        check(fullOutput.contains("Admin login required"), "customer blocked from admin");
        check(fullOutput.contains("Goodbye"), "exit");

        int deactivateAt = fullOutput.indexOf("Product deactivated");
        int activateAt = fullOutput.indexOf("Product activated");
        check(deactivateAt >= 0 && activateAt > deactivateAt, "deactivate before activate");
        String between = fullOutput.substring(deactivateAt, activateAt);
        check(
                !between.contains("Wireless Mouse Pro") && !between.contains("Wireless Mouse"),
                "inactive product hidden from list"
        );

        System.out.println();
        System.out.println("CLI Passed: " + passed);
        System.out.println("CLI Failed: " + failures.size());
        if (!failures.isEmpty()) {
            for (String failure : failures) {
                System.out.println(" - " + failure);
            }
            System.out.println("--- full output ---");
            System.out.println(fullOutput);
            System.exit(1);
        }
        System.out.println("ALL CLI CHECKS PASSED");
    }

    private static String runFullSession() {
        ShopContext shop = ShopContext.create();
        UserService users = shop.users();
        ProductService products = shop.products();
        CartService carts = shop.carts();
        OrderService orders = shop.orders();
        PaymentService payments = shop.payments();
        ReviewService reviews = shop.reviews();

        users.register("admin@shop.local", "09000000000", "Admin", "admin12345", Role.ADMIN);
        Category books = products.createCategory("Books");
        Category electronics = products.createCategory("Electronics");
        String booksId = books.id().toString();
        String bookId = products.add(
                "Java Handbook",
                "Programming guide",
                Money.of("250000"),
                15,
                books.id()
        ).getId().toString();
        String mouseId = products.add(
                "Wireless Mouse",
                "USB mouse",
                Money.of("480000"),
                8,
                electronics.id()
        ).getId().toString();

        List<String> lines = new ArrayList<>();
        lines.add("1");
        lines.add("cliuser@shop.test");
        lines.add("09125556666");
        lines.add("Cli User");
        lines.add("password123");
        lines.add("2");
        lines.add("cliuser@shop.test");
        lines.add("password123");
        lines.add("5");
        lines.add("6");
        lines.add("Cli Renamed");
        lines.add("7");
        lines.add("password123");
        lines.add("password456");
        lines.add("8");
        lines.add("1");
        lines.add("Tehran");
        lines.add("Main");
        lines.add("12345");
        lines.add("8");
        lines.add("4");
        lines.add("10");
        lines.add("11");
        lines.add(booksId);
        lines.add("12");
        lines.add("Mouse");
        lines.add("");
        lines.add("");
        lines.add("");
        lines.add("");
        lines.add("NAME");
        lines.add("13");
        lines.add(bookId);
        lines.add("14");
        lines.add(bookId);
        lines.add("2");
        lines.add("15");
        lines.add("16");
        lines.add(bookId);
        lines.add("1");
        lines.add("14");
        lines.add(mouseId);
        lines.add("1");
        lines.add("17");
        lines.add(mouseId);
        lines.add("19");
        lines.add("2");
        lines.add("0");
        lines.add("22");
        lines.add("{{ORDER_ID}}");
        lines.add("typo");
        lines.add("22");
        lines.add("{{ORDER_ID}}");
        lines.add("fail");
        lines.add("22");
        lines.add("{{ORDER_ID}}");
        lines.add("ok");
        lines.add("21");
        lines.add("{{ORDER_ID}}");
        lines.add("20");
        lines.add("3");
        lines.add("2");
        lines.add("admin@shop.local");
        lines.add("admin12345");
        lines.add("31");
        lines.add("32");
        lines.add("{{ORDER_ID}}");
        lines.add("33");
        lines.add("{{ORDER_ID}}");
        lines.add("30");
        lines.add(mouseId);
        lines.add("42");
        lines.add("27");
        lines.add(mouseId);
        lines.add("Wireless Mouse Pro");
        lines.add("Updated USB mouse");
        lines.add("499000");
        lines.add(booksId);
        lines.add("28");
        lines.add(mouseId);
        lines.add("9");
        lines.add("29");
        lines.add(mouseId);
        lines.add("3");
        lines.add("2");
        lines.add("cliuser@shop.test");
        lines.add("password456");
        lines.add("24");
        lines.add(bookId);
        lines.add("5");
        lines.add("Loved it");
        lines.add("25");
        lines.add(bookId);
        lines.add("14");
        lines.add(bookId);
        lines.add("1");
        lines.add("18");
        lines.add("3");
        lines.add("4");
        lines.add("cliuser@shop.test");
        lines.add("{{RESET_CODE}}");
        lines.add("newpass123");
        lines.add("2");
        lines.add("cliuser@shop.test");
        lines.add("newpass123");
        lines.add("32");
        lines.add("{{ORDER_ID}}");
        lines.add("0");

        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        Iterator<String> iterator = lines.iterator();
        try {
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            new ShopCli(
                    () -> {
                        if (!iterator.hasNext()) {
                            throw new IllegalStateException("Script exhausted unexpectedly");
                        }
                        String next = iterator.next();
                        String text = captured.toString(StandardCharsets.UTF_8);
                        if ("{{ORDER_ID}}".equals(next)) {
                            return extractOrderId(text);
                        }
                        if ("{{RESET_CODE}}".equals(next)) {
                            return extractResetCode(text);
                        }
                        return next;
                    },
                    users,
                    products,
                    carts,
                    orders,
                    payments,
                    reviews
            ).run();
        } finally {
            System.setOut(originalOut);
        }
        return captured.toString(StandardCharsets.UTF_8);
    }
}
