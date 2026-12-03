package ua.edu.java.shop;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class Store {
    private final List<Product> catalog;
    private final List<Order> history;
    private final OrderHistoryFile historyFile;

    public Store(List<Product> catalog) {
        this(catalog, null, List.of());
    }

    public static Store persistent(List<Product> catalog, Path path) throws IOException {
        OrderHistoryFile file = new OrderHistoryFile(path);
        return new Store(catalog, file, file.read());
    }

    private Store(List<Product> catalog, OrderHistoryFile historyFile, List<Order> orders) {
        this.catalog = List.copyOf(catalog);
        this.historyFile = historyFile;
        this.history = new ArrayList<>(orders);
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
        if (historyFile != null) {
            try {
                historyFile.save(history);
            } catch (IOException exception) {
                history.removeLast();
                throw new UncheckedIOException("Не вдалося зберегти замовлення.", exception);
            }
        }
        cart.clear();
        return order;
    }

    public List<Order> getHistory() {
        return List.copyOf(history);
    }
}
