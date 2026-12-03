package ua.edu.java.orders.threads;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import ua.edu.java.orders.model.Clothing;
import ua.edu.java.orders.model.Electronics;
import ua.edu.java.orders.model.Order;
import ua.edu.java.orders.model.Product;
import ua.edu.java.orders.model.Receipt;
import ua.edu.java.orders.processing.OrderProcessingException;
import ua.edu.java.orders.processing.OrderProcessor;

import static org.junit.jupiter.api.Assertions.*;

class OrderBatchTest {
    private final Electronics lamp = Electronics.builder().name("Лампа")
            .price(new BigDecimal("200.00")).warrantyMonths(12).build();
    private final Clothing top = Clothing.builder().name("Сорочка")
            .price(new BigDecimal("125.00")).size("S").build();

    @Test
    void processesGenericTypesAndRejectsConcurrentDuplicates() throws Exception {
        var processor = new OrderProcessor<Product>();
        List<Order<? extends Product>> orders = List.of(
                new Order<>(1, lamp, 2), new Order<>(2, top, 1), new Order<>(1, lamp, 2));
        var results = OrderBatch.process(orders, processor, ignored -> {});
        assertEquals(1, results.stream().filter(result -> result.error() != null).count());
        assertEquals(List.of("Electronics", "Clothing"),
                processor.receipts().stream().map(Receipt::productType).toList());
        assertEquals(new BigDecimal("400.00"), processor.receipts().getFirst().total());
        assertTrue(results.stream().allMatch(result -> result.worker().startsWith("worker-")));
    }

    @Test
    void rejectsBadQuantityAndPrice() {
        var processor = new OrderProcessor<Electronics>();
        var invalid = Electronics.builder().name("Помилкова ціна").price(BigDecimal.ZERO).build();
        assertThrows(OrderProcessingException.class, () -> processor.process(new Order<>(3, lamp, 0)));
        assertThrows(OrderProcessingException.class, () -> processor.process(new Order<>(4, invalid, 1)));
        assertTrue(processor.receipts().isEmpty());
    }
}
