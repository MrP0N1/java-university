package ua.edu.java.shop;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StoreTest {
    private final Product mouse = new Product(1, "Миша", new BigDecimal("599.00"),
            "Бездротова", new Category("Електроніка", "Пристрої"));
    private final Store store = new Store(List.of(mouse));
    private final Cart cart = new Cart();

    @Test
    void searchesByNameAndCategoryIgnoringCase() {
        assertEquals(List.of(mouse), store.search("МИШ"));
        assertEquals(List.of(mouse), store.search("електроніка"));
        assertTrue(store.search("Годинник").isEmpty());
    }

    @Test
    void removesOnlyOneItem() {
        cart.add(mouse);
        cart.add(mouse);
        assertTrue(cart.remove(1));
        assertFalse(cart.remove(99));
        assertEquals(new BigDecimal("599.00"), cart.getTotal());
    }

    @Test
    void keepsAnOrderSnapshotAfterClearingTheCart() {
        cart.add(mouse);
        Order order = store.checkout(cart);
        mouse.setName("Нова назва");
        assertTrue(cart.getProducts().isEmpty());
        assertEquals(List.of(order), store.getHistory());
        assertEquals("Миша", order.getItems().getFirst().name());
        assertEquals(Order.Status.NEW, order.getStatus());
        order.setStatus(Order.Status.CONFIRMED);
        assertEquals(Order.Status.CONFIRMED, store.getHistory().getFirst().getStatus());
    }

    @Test
    void rejectsEmptyCart() {
        assertThrows(IllegalStateException.class, () -> store.checkout(cart));
        assertTrue(store.getHistory().isEmpty());
    }
}
