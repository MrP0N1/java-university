package ua.edu.java.orders.processing;

import java.math.BigDecimal;
import java.util.List;
import ua.edu.java.orders.model.Order;
import ua.edu.java.orders.model.Product;
import ua.edu.java.orders.model.Receipt;
import ua.edu.java.orders.storage.ReceiptRepository;

public final class OrderProcessor<T extends Product> {
    private final ReceiptRepository receipts = ReceiptRepository.inMemory();

    public Receipt process(Order<? extends T> order) throws OrderProcessingException {
        if (order == null || order.id() <= 0 || order.quantity() <= 0 || order.product() == null) {
            throw new OrderProcessingException("Некоректний номер, товар або кількість.");
        }

        T product = order.product();
        BigDecimal price = product.getPrice();
        if (product.getName() == null || product.getName().isBlank() || price == null || price.signum() <= 0) {
            throw new OrderProcessingException("Товар має містити назву та додатну ціну.");
        }

        Receipt receipt = new Receipt(order.id(), product.getClass().getSimpleName(),
                product.getName(), order.quantity(), price.multiply(BigDecimal.valueOf(order.quantity())));
        if (!receipts.insert(receipt)) {
            throw new OrderProcessingException("Замовлення №" + order.id() + " уже оброблене.");
        }
        return receipt;
    }

    public List<Receipt> receipts() {
        return receipts.receipts();
    }
}
