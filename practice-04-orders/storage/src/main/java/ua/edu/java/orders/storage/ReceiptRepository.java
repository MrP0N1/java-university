package ua.edu.java.orders.storage;

import java.util.List;
import ua.edu.java.orders.model.Receipt;
import ua.edu.java.orders.storage.internal.ConcurrentReceiptRepository;

public interface ReceiptRepository {
    boolean insert(Receipt receipt);

    List<Receipt> receipts();

    static ReceiptRepository inMemory() {
        return new ConcurrentReceiptRepository();
    }
}
