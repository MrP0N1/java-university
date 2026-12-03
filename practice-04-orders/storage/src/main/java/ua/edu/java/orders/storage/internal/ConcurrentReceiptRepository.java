package ua.edu.java.orders.storage.internal;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import ua.edu.java.orders.model.Receipt;
import ua.edu.java.orders.storage.ReceiptRepository;

public final class ConcurrentReceiptRepository implements ReceiptRepository {
    private final ConcurrentMap<Long, Receipt> receipts = new ConcurrentHashMap<>();

    @Override
    public boolean insert(Receipt receipt) {
        return receipts.putIfAbsent(receipt.orderId(), receipt) == null;
    }

    @Override
    public List<Receipt> receipts() {
        return receipts.values().stream().sorted(Comparator.comparingLong(Receipt::orderId)).toList();
    }
}
