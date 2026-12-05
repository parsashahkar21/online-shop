package ir.ac.shop.config;

import ir.ac.shop.catalog.ProductSortPolicy;
import ir.ac.shop.payment.PaymentGateway;
import ir.ac.shop.payment.SimulatedPaymentGateway;
import ir.ac.shop.persistence.InMemoryCartRepository;
import ir.ac.shop.persistence.InMemoryCategoryRepository;
import ir.ac.shop.persistence.InMemoryOrderRepository;
import ir.ac.shop.persistence.InMemoryPasswordResetTokenRepository;
import ir.ac.shop.persistence.InMemoryPaymentRepository;
import ir.ac.shop.persistence.InMemoryProductRepository;
import ir.ac.shop.persistence.InMemoryReviewRepository;
import ir.ac.shop.persistence.InMemoryStore;
import ir.ac.shop.persistence.InMemoryUserRepository;
import ir.ac.shop.security.PasswordHasher;
import ir.ac.shop.security.Sha256PasswordHasher;
import ir.ac.shop.service.CartService;
import ir.ac.shop.service.OrderService;
import ir.ac.shop.service.PaymentService;
import ir.ac.shop.service.ProductService;
import ir.ac.shop.service.ReviewService;
import ir.ac.shop.service.UserService;

public final class ShopContext {

    private final UserService users;
    private final ProductService products;
    private final CartService carts;
    private final OrderService orders;
    private final PaymentService payments;
    private final ReviewService reviews;

    private ShopContext(
            UserService users,
            ProductService products,
            CartService carts,
            OrderService orders,
            PaymentService payments,
            ReviewService reviews
    ) {
        this.users = users;
        this.products = products;
        this.carts = carts;
        this.orders = orders;
        this.payments = payments;
        this.reviews = reviews;
    }

    public static ShopContext create() {
        return create(new Sha256PasswordHasher(), new SimulatedPaymentGateway(), new ProductSortPolicy());
    }

    public static ShopContext create(
            PasswordHasher passwordHasher,
            PaymentGateway paymentGateway,
            ProductSortPolicy sortPolicy
    ) {
        InMemoryStore store = new InMemoryStore();

        UserService users = new UserService(
                new InMemoryUserRepository(store),
                new InMemoryPasswordResetTokenRepository(store),
                passwordHasher
        );
        ProductService products = new ProductService(
                new InMemoryProductRepository(store),
                new InMemoryCategoryRepository(store),
                sortPolicy
        );
        CartService carts = new CartService(new InMemoryCartRepository(store), users, products);
        OrderService orders = new OrderService(
                new InMemoryOrderRepository(store),
                users,
                products,
                carts
        );
        PaymentService payments = new PaymentService(
                new InMemoryPaymentRepository(store),
                orders,
                paymentGateway
        );
        ReviewService reviews = new ReviewService(
                new InMemoryReviewRepository(store),
                users,
                products,
                orders
        );
        return new ShopContext(users, products, carts, orders, payments, reviews);
    }

    public UserService users() {
        return users;
    }

    public ProductService products() {
        return products;
    }

    public CartService carts() {
        return carts;
    }

    public OrderService orders() {
        return orders;
    }

    public PaymentService payments() {
        return payments;
    }

    public ReviewService reviews() {
        return reviews;
    }
}
