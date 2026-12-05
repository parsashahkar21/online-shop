package ir.ac.shop.service;

import ir.ac.shop.catalog.ProductSortPolicy;
import ir.ac.shop.model.Category;
import ir.ac.shop.model.Money;
import ir.ac.shop.model.Product;
import ir.ac.shop.model.ProductQuery;
import ir.ac.shop.repository.CategoryRepository;
import ir.ac.shop.repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

public final class ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final ProductSortPolicy sortPolicy;

    public ProductService(
            ProductRepository products,
            CategoryRepository categories,
            ProductSortPolicy sortPolicy
    ) {
        this.products = Objects.requireNonNull(products, "products");
        this.categories = Objects.requireNonNull(categories, "categories");
        this.sortPolicy = Objects.requireNonNull(sortPolicy, "sortPolicy");
    }

    public Category createCategory(String name) {
        Category category = new Category(UUID.randomUUID(), name);
        categories.save(category);
        return category;
    }

    public List<Category> listCategories() {
        return List.copyOf(categories.findAll());
    }

    public Category requireCategory(UUID id) {
        return categories.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Unknown category"));
    }

    public Product add(
            String name,
            String description,
            Money price,
            int stock,
            UUID categoryId
    ) {
        requireCategory(categoryId);
        Product product = new Product(
                UUID.randomUUID(),
                name,
                description,
                price,
                stock,
                categoryId
        );
        products.save(product);
        return product;
    }

    public Product require(UUID id) {
        return products.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Unknown product"));
    }

    public Product requireActive(UUID id) {
        Product product = require(id);
        if (!product.isActive()) {
            throw new IllegalArgumentException("Product is inactive");
        }
        return product;
    }

    public List<Product> listActive() {
        return products.findAll().stream()
                .filter(Product::isActive)
                .toList();
    }

    public List<Product> listAll() {
        return List.copyOf(products.findAll());
    }

    public List<Product> byCategory(UUID categoryId) {
        requireCategory(categoryId);
        return listActive().stream()
                .filter(product -> product.getCategoryId().equals(categoryId))
                .toList();
    }

    public List<Product> search(String keyword) {
        ProductQuery query = new ProductQuery();
        query.setKeyword(keyword);
        return filter(query);
    }

    public List<Product> filter(ProductQuery query) {
        Objects.requireNonNull(query, "query");
        if (query.getCategoryId() != null) {
            requireCategory(query.getCategoryId());
        }
        if (query.getMinPrice() != null
                && query.getMaxPrice() != null
                && query.getMinPrice().compareTo(query.getMaxPrice()) > 0) {
            throw new IllegalArgumentException("minPrice cannot be greater than maxPrice");
        }

        List<Product> result = new ArrayList<>(listActive());

        if (query.getKeyword() != null) {
            String needle = query.getKeyword().toLowerCase(Locale.ROOT);
            result = result.stream()
                    .filter(product -> matchesKeyword(product, needle))
                    .collect(Collectors.toCollection(ArrayList::new));
        }

        if (query.getCategoryId() != null) {
            result.removeIf(product -> !product.getCategoryId().equals(query.getCategoryId()));
        }

        if (query.getMinPrice() != null) {
            result.removeIf(product -> product.getPrice().compareTo(query.getMinPrice()) < 0);
        }

        if (query.getMaxPrice() != null) {
            result.removeIf(product -> product.getPrice().compareTo(query.getMaxPrice()) > 0);
        }

        if (query.getMinRating() != null) {
            result.removeIf(product -> product.getAverageRating() < query.getMinRating());
        }

        result.sort(sortPolicy.comparatorFor(query.getSortBy()));
        return List.copyOf(result);
    }

    public void updateProduct(
            UUID productId,
            String name,
            String description,
            Money price,
            UUID categoryId
    ) {
        Product product = require(productId);
        requireCategory(categoryId);
        product.rename(name);
        product.changeDescription(description);
        product.changePrice(price);
        product.changeCategory(categoryId);
    }

    public void changePrice(UUID productId, Money price) {
        require(productId).changePrice(price);
    }

    public void setStock(UUID productId, int stock) {
        require(productId).setStock(stock);
    }

    public void restock(UUID productId, int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Positive restock amount required");
        }
        require(productId).adjustStock(count);
    }

    public void deactivate(UUID productId) {
        require(productId).deactivate();
    }

    public void activate(UUID productId) {
        require(productId).activate();
    }

    private static boolean matchesKeyword(Product product, String needle) {
        return product.getName().toLowerCase(Locale.ROOT).contains(needle)
                || product.getDescription().toLowerCase(Locale.ROOT).contains(needle);
    }
}
