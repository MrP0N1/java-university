package ua.edu.java.shop;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class Store {
    private final List<Product> catalog;
    private final List<Order> history = new ArrayList<>();

    public Store(List<Product> catalog) {
        this.catalog = List.copyOf(catalog);
    }

    public List<Product> search(String query) {
        String term = query.strip().toLowerCase(Locale.ROOT);
        return catalog.stream()
                .filter(product -> product.getName().toLowerCase(Locale.ROOT).contains(term)
                        || product.getCategory().getName().toLowerCase(Locale.ROOT).contains(term))
                .toList();
    }

    public Optional<Product> findById(int id) {
        return catalog.stream().filter(product -> product.getId() == id).findFirst();
    }

    public Order checkout(Cart cart) {
        Order order = Order.fromCart(history.size() + 1, cart);
        history.add(order);
        cart.clear();
        return order;
    }

    public List<Order> getHistory() {
        return List.copyOf(history);
    }
}
