package ua.edu.java.finance;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public abstract class TransactionReportGenerator {
    private static final BigDecimal BAR_UNIT = BigDecimal.valueOf(1000);

    private TransactionReportGenerator() {}

    public static void printRows(PrintStream output, List<Transaction> transactions) {
        transactions.forEach(transaction -> output.printf("%s | %s грн | %s%n",
                transaction.getDate(), transaction.getAmount(), transaction.getDescription()));
    }

    public static void printSummary(PrintStream output, BigDecimal balance, YearMonth month, long count) {
        output.printf("Загальний баланс: %s грн%nТранзакцій за %s: %d%n", balance, month, count);
    }

    public static void printBars(PrintStream output, Map<?, BigDecimal> totals) {
        totals.forEach((label, amount) -> {
            BigDecimal units = amount.divideToIntegralValue(BAR_UNIT);
            int width = units.min(BigDecimal.valueOf(50)).intValueExact();
            String overflow = units.compareTo(BigDecimal.valueOf(50)) > 0 ? "+" : "";
            output.printf("%s | %s%s (%s грн)%n", label, "*".repeat(width), overflow, amount);
        });
    }
}
