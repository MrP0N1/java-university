package ua.edu.java.shop;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Cart {
    private final List<Product> products = new ArrayList<>();

    public void add(Product product) {
        products.add(product);
    }

    public boolean remove(int productId) {
        return products.stream()
                .filter(product -> product.getId() == productId)
                .findFirst()
                .map(products::remove)
                .orElse(false);
    }

    public List<Product> getProducts() {
        return List.copyOf(products);
    }

    public BigDecimal getTotal() {
        return products.stream().map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void clear() {
        products.clear();
    }
}
