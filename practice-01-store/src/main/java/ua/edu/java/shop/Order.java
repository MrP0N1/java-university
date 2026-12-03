package ua.edu.java.shop;

import java.math.BigDecimal;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Order {
    public enum Status { NEW, CONFIRMED }

    private final int id;
    private final List<Line> items;
    private final BigDecimal total;
    @Setter
    private Status status;

    public static Order fromCart(int id, Cart cart) {
        if (cart.getProducts().isEmpty()) {
            throw new IllegalStateException("Кошик порожній.");
        }
        List<Line> lines = cart.getProducts().stream()
                .map(product -> new Line(product.getId(), product.getName(), product.getPrice()))
                .toList();
        return new Order(id, lines, cart.getTotal(), Status.NEW);
    }

    static Order restore(int id, List<Line> items, BigDecimal total, Status status) {
        return new Order(id, List.copyOf(items), total, status);
    }

    public record Line(int id, String name, BigDecimal price) {}
}
