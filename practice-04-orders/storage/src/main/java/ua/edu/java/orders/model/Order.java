package ua.edu.java.orders.model;

public record Order<T extends Product>(long id, T product, int quantity) {}
