package ua.edu.java.orders.threads;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import ua.edu.java.orders.model.Order;
import ua.edu.java.orders.model.Product;
import ua.edu.java.orders.model.Receipt;
import ua.edu.java.orders.processing.OrderProcessingException;
import ua.edu.java.orders.processing.OrderProcessor;

final class OrderBatch {
    record Result(long id, String worker, Receipt receipt, String error) {}

    static List<Result> process(List<Order<? extends Product>> orders, OrderProcessor<Product> processor,
                                Consumer<Result> onCompletion) throws InterruptedException, ExecutionException {
        AtomicInteger sequence = new AtomicInteger();
        try (var executor = Executors.newFixedThreadPool(3, task ->
                new Thread(task, "worker-" + sequence.incrementAndGet()))) {
            List<Callable<Result>> tasks = orders.stream()
                    .map(order -> task(order, processor, onCompletion)).toList();
            List<Result> results = new ArrayList<>();
            for (Future<Result> future : executor.invokeAll(tasks)) {
                results.add(future.get());
            }
            return List.copyOf(results);
        }
    }

    private static Callable<Result> task(Order<? extends Product> order, OrderProcessor<Product> processor,
                                         Consumer<Result> onCompletion) {
        return () -> {
            String worker = Thread.currentThread().getName();
            Result result;
            try {
                result = new Result(order.id(), worker, processor.process(order), null);
            } catch (OrderProcessingException exception) {
                result = new Result(order.id(), worker, null, exception.getMessage());
            }
            onCompletion.accept(result);
            return result;
        };
    }
}
