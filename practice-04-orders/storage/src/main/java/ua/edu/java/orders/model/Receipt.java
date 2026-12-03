package ua.edu.java.orders.model;

import java.math.BigDecimal;

public record Receipt(long orderId, String productType, String productName, int quantity, BigDecimal total) {}
