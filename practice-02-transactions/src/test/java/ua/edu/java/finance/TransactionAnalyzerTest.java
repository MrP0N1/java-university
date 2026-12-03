package ua.edu.java.finance;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransactionAnalyzerTest {
    private final LocalDate january = LocalDate.of(2024, 1, 1);
    private final LocalDate february = january.plusMonths(1);

    @Test
    void ranksExactlyTenExpensesAndIgnoresIncome() {
        List<Transaction> data = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            data.add(new Transaction(january, BigDecimal.valueOf(-i), "Категорія"));
        }
        data.add(new Transaction(january, BigDecimal.valueOf(500), "Дохід"));
        var largest = TransactionAnalyzer.findTopExpenses(data);
        assertEquals(10, largest.size());
        assertEquals(BigDecimal.valueOf(-12), largest.getFirst().getAmount());
        assertEquals(BigDecimal.valueOf(-3), largest.getLast().getAmount());
    }

    @Test
    void groupsExpensesAndFindsInclusivePeriodExtremes() {
        var first = new Transaction(january, BigDecimal.valueOf(-500), "Аптека");
        var last = new Transaction(january.plusDays(30), BigDecimal.valueOf(-50), "Аптека");
        var other = new Transaction(february, BigDecimal.valueOf(-900), "Проїзд");
        var income = new Transaction(january, BigDecimal.valueOf(2000), "Зарплата");
        var all = List.of(first, income, last, other);
        YearMonth month = YearMonth.from(january);
        assertEquals(BigDecimal.valueOf(550), TransactionAnalyzer.calculateTotalBalance(all));
        assertEquals(3, TransactionAnalyzer.countTransactionsByMonth(all, month));
        assertEquals(List.of(first, last), TransactionAnalyzer.expenseExtremes(all, january, month.atEndOfMonth()));
        assertEquals(BigDecimal.valueOf(550), TransactionAnalyzer.expensesByCategory(all).get("Аптека"));
        assertEquals(BigDecimal.valueOf(550), TransactionAnalyzer.expensesByMonth(all).get(month));
    }
}
