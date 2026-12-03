package ua.edu.java.shop;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Product {
    private final int id;
    private String name;
    private BigDecimal price;
    private String description;
    private Category category;

    @Override
    public String toString() {
        return "%d. %s — %s грн [%s]".formatted(id, name, price, category.getName());
    }
}
