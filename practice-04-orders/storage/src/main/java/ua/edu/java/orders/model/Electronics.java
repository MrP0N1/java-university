package ua.edu.java.orders.model;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Electronics implements Product {
    String name;
    BigDecimal price;
    int warrantyMonths;
}
