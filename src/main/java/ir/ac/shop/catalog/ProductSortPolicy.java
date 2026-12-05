package ir.ac.shop.catalog;

import ir.ac.shop.model.Product;
import ir.ac.shop.model.SortBy;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class ProductSortPolicy {

    private final Map<SortBy, Comparator<Product>> strategies;

    public ProductSortPolicy() {
        this(defaultStrategies());
    }

    public ProductSortPolicy(Map<SortBy, Comparator<Product>> strategies) {
        this.strategies = Map.copyOf(Objects.requireNonNull(strategies, "strategies"));
    }

    public Comparator<Product> comparatorFor(SortBy sortBy) {
        Comparator<Product> comparator = strategies.get(sortBy);
        if (comparator == null) {
            throw new IllegalArgumentException("Unsupported sort: " + sortBy);
        }
        return comparator;
    }

    private static Map<SortBy, Comparator<Product>> defaultStrategies() {
        Map<SortBy, Comparator<Product>> map = new EnumMap<>(SortBy.class);
        map.put(SortBy.PRICE_ASC, Comparator.comparing(Product::getPrice));
        map.put(SortBy.PRICE_DESC, Comparator.comparing(Product::getPrice).reversed());
        map.put(SortBy.RATING, Comparator.comparingDouble(Product::getAverageRating).reversed());
        map.put(SortBy.NAME, Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER));
        return map;
    }
}
