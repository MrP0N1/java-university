package ua.edu.java.finance;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Stream;

public abstract class TransactionAnalyzer {
    private TransactionAnalyzer() {}

    public static BigDecimal calculateTotalBalance(List<Transaction> transactions) {
        return transactions.stream().map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static long countTransactionsByMonth(List<Transaction> transactions, YearMonth month) {
        return transactions.stream().filter(transaction -> YearMonth.from(transaction.getDate()).equals(month))
                .count();
    }

    public static List<Transaction> findTopExpenses(List<Transaction> transactions) {
        return expenses(transactions).sorted(Comparator.comparing(Transaction::getAmount)).limit(10).toList();
    }

    public static List<Transaction> expenseExtremes(
            List<Transaction> transactions, LocalDate begin, LocalDate end) {
        if (end.isBefore(begin)) {
            throw new IllegalArgumentException("Кінець періоду має бути після початку або збігатися з ним.");
        }
        List<Transaction> ordered = expenses(transactions)
                .filter(transaction -> !transaction.getDate().isBefore(begin) && !transaction.getDate().isAfter(end))
                .sorted(Comparator.comparing(Transaction::getAmount)).toList();
        return switch (ordered.size()) {
            case 0, 1 -> ordered;
            default -> List.of(ordered.getFirst(), ordered.getLast());
        };
    }

    public static Map<String, BigDecimal> expensesByCategory(List<Transaction> transactions) {
        return expenseTotals(transactions, Transaction::getDescription);
    }

    public static Map<YearMonth, BigDecimal> expensesByMonth(List<Transaction> transactions) {
        return expenseTotals(transactions, transaction -> YearMonth.from(transaction.getDate()));
    }

    private static Stream<Transaction> expenses(List<Transaction> transactions) {
        return transactions.stream().filter(transaction -> transaction.getAmount().signum() < 0);
    }

    private static <K extends Comparable<? super K>> Map<K, BigDecimal> expenseTotals(
            List<Transaction> transactions, Function<Transaction, K> key) {
        Map<K, BigDecimal> totals = new TreeMap<>();
        expenses(transactions).forEach(transaction ->
                totals.merge(key.apply(transaction), transaction.getAmount().negate(), BigDecimal::add));
        return totals;
    }
}
