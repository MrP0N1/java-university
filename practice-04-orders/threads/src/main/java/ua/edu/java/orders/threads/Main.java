package ua.edu.java.orders.threads;

import com.github.javafaker.Faker;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import ua.edu.java.orders.model.Clothing;
import ua.edu.java.orders.model.Electronics;
import ua.edu.java.orders.model.Order;
import ua.edu.java.orders.model.Product;
import ua.edu.java.orders.processing.OrderProcessor;

public class Main {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        Faker faker = new Faker(Locale.ENGLISH, new Random(36));
        Electronics headphones = Electronics.builder().name(faker.commerce().productName())
                .price(new BigDecimal("429.00")).warrantyMonths(24).build();
        Clothing jacket = Clothing.builder().name(faker.commerce().productName())
                .price(new BigDecimal("250.00")).size("M").build();

        List<Order<? extends Product>> orders = List.of(
                new Order<>(101, headphones, 2), new Order<>(102, jacket, 1),
                new Order<>(103, headphones, 0), new Order<>(101, headphones, 2),
                new Order<>(104, jacket, 3));

        OrderProcessor<Product> processor = new OrderProcessor<>();
        var results = OrderBatch.process(orders, processor, Main::printResult);
        long rejected = results.stream().filter(result -> result.error() != null).count();
        System.out.printf("Збережено: %d. Відхилено: %d.%n", processor.receipts().size(), rejected);
    }

    private static void printResult(OrderBatch.Result result) {
        if (result.error() != null) {
            System.out.printf("[%s] №%d відхилено: %s%n", result.worker(), result.id(), result.error());
            return;
        }
        var receipt = result.receipt();
        System.out.printf("[%s] №%d %s | %s | %d од. | %s грн%n",
                result.worker(), result.id(), receipt.productType(),
                receipt.productName(), receipt.quantity(), receipt.total());
    }
}
