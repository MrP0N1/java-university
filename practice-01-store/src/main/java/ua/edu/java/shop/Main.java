package ua.edu.java.shop;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Category electronics = new Category("Електроніка", "Пристрої");
        Category clothing = new Category("Одяг", "Повсякденний одяг");
        List<Product> catalog = List.of(
                new Product(1, "Миша", new BigDecimal("599.00"), "Бездротова", electronics),
                new Product(2, "Худі", new BigDecimal("899.00"), "Бавовна", clothing),
                new Product(3, "Навушники", new BigDecimal("1299.00"), "З мікрофоном", electronics));
        Store store;
        try {
            Path history = args.length == 0 ? Path.of("order-history.properties") : Path.of(args[0]);
            store = Store.persistent(catalog, history);
        } catch (IOException exception) {
            System.err.println("Помилка історії: " + exception.getMessage());
            return;
        }
        Cart cart = new Cart();
        try (Scanner input = new Scanner(System.in)) {
            System.out.println("Каталог: 1, додати: 2, кошик: 3, видалити: 4, "
                    + "оформити: 5, історія: 6, пошук: 7, вихід: 0.");
            while (input.hasNextLine()) {
                switch (input.nextLine().strip()) {
                    case "0" -> { return; }
                    case "1" -> printProducts(store.search(""));
                    case "2" -> changeCart(input, store, cart, true);
                    case "3" -> {
                        printProducts(cart.getProducts());
                        System.out.println("Разом: " + cart.getTotal() + " грн");
                    }
                    case "4" -> changeCart(input, store, cart, false);
                    case "5" -> {
                        try {
                            showOrder(store.checkout(cart));
                        } catch (IllegalStateException | UncheckedIOException exception) {
                            System.out.println(exception.getMessage());
                        }
                    }
                    case "6" -> {
                        System.out.println("Історія замовлень:");
                        store.getHistory().forEach(Main::showOrder);
                    }
                    case "7" -> {
                        System.out.println("Введіть назву або категорію:");
                        if (input.hasNextLine()) {
                            printProducts(store.search(input.nextLine()));
                        }
                    }
                    default -> System.out.println("Обрати можна лише пункт меню.");
                }
            }
        }
    }

    private static void changeCart(Scanner input, Store store, Cart cart, boolean add) {
        System.out.println("Введіть код товару:");
        if (!input.hasNextLine()) {
            return;
        }
        try {
            int id = Integer.parseInt(input.nextLine().strip());
            if (add) {
                store.findById(id).ifPresentOrElse(product -> {
                    cart.add(product);
                    System.out.println("Додано: " + product.getName());
                }, () -> System.out.println("Товар не знайдено."));
            } else {
                System.out.println(cart.remove(id) ? "Видалено з кошика." : "Товару немає в кошику.");
            }
        } catch (NumberFormatException exception) {
            System.out.println("Код товару має бути цілим числом.");
        }
    }

    private static void printProducts(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("Список порожній.");
        }
        products.forEach(System.out::println);
    }

    private static void showOrder(Order order) {
        String status = order.getStatus() == Order.Status.NEW ? "нове" : "підтверджене";
        System.out.printf("Замовлення №%d: %d товар(и), %s грн, статус: %s%n",
                order.getId(), order.getItems().size(), order.getTotal(), status);
    }
}
