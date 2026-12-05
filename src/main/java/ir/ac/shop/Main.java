package ir.ac.shop;

import ir.ac.shop.cli.ShopCli;
import ir.ac.shop.config.ShopContext;
import ir.ac.shop.model.Category;
import ir.ac.shop.model.Money;
import ir.ac.shop.model.Role;

import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        ShopContext shop = ShopContext.create();

        shop.users().register(
                "admin@shop.local",
                "09000000000",
                "Admin",
                "admin12345",
                Role.ADMIN
        );

        Category books = shop.products().createCategory("Books");
        Category electronics = shop.products().createCategory("Electronics");
        shop.products().add(
                "Java Handbook",
                "Programming guide",
                Money.of("250000"),
                15,
                books.id()
        );
        shop.products().add(
                "Wireless Mouse",
                "USB mouse",
                Money.of("480000"),
                8,
                electronics.id()
        );

        new ShopCli(
                new Scanner(System.in),
                shop.users(),
                shop.products(),
                shop.carts(),
                shop.orders(),
                shop.payments(),
                shop.reviews()
        ).run();
    }
}
