package ua.edu.java.shop;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

final class OrderHistoryFile {
    private final Path path;

    OrderHistoryFile(Path path) {
        this.path = path.toAbsolutePath();
    }

    List<Order> read() throws IOException {
        if (Files.notExists(path)) {
            return List.of();
        }

        Properties data = new Properties();
        try (var input = Files.newBufferedReader(path)) {
            data.load(input);
        }
        try {
            List<Order> orders = new ArrayList<>();
            int count = Integer.parseInt(data.getProperty("orders"));
            for (int number = 1; number <= count; number++) {
                String key = "order." + number + ".";
                List<Order.Line> lines = new ArrayList<>();
                int size = Integer.parseInt(data.getProperty(key + "items"));
                for (int item = 1; item <= size; item++) {
                    String itemKey = key + "item." + item + ".";
                    lines.add(new Order.Line(Integer.parseInt(data.getProperty(itemKey + "id")),
                            data.getProperty(itemKey + "name"),
                            new BigDecimal(data.getProperty(itemKey + "price"))));
                }
                orders.add(Order.restore(number, lines, new BigDecimal(data.getProperty(key + "total")),
                        Order.Status.valueOf(data.getProperty(key + "status"))));
            }
            return orders;
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new IOException("Не вдалося прочитати історію замовлень.", exception);
        }
    }

    void save(List<Order> orders) throws IOException {
        Properties data = new Properties();
        data.setProperty("orders", Integer.toString(orders.size()));
        for (Order order : orders) {
            String key = "order." + order.getId() + ".";
            data.setProperty(key + "total", order.getTotal().toPlainString());
            data.setProperty(key + "status", order.getStatus().name());
            data.setProperty(key + "items", Integer.toString(order.getItems().size()));
            for (int index = 0; index < order.getItems().size(); index++) {
                Order.Line line = order.getItems().get(index);
                String itemKey = key + "item." + (index + 1) + ".";
                data.setProperty(itemKey + "id", Integer.toString(line.id()));
                data.setProperty(itemKey + "name", line.name());
                data.setProperty(itemKey + "price", line.price().toPlainString());
            }
        }

        Path directory = path.getParent();
        Files.createDirectories(directory);
        Path temporary = Files.createTempFile(directory, ".orders-", ".tmp");
        try {
            try (var output = Files.newBufferedWriter(temporary)) {
                data.store(output, "Order history");
            }
            try {
                Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException exception) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
