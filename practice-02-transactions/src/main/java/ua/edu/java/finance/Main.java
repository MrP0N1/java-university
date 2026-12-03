package ua.edu.java.finance;

import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;

public class Main {
    public static void main(String[] args) throws java.io.IOException {
        List<Transaction> transactions = args.length == 0
                ? readSample() : readSource(args[0]);
        YearMonth month = args.length > 1 ? YearMonth.parse(args[1]) : YearMonth.of(2024, 1);

        System.out.println("Операції з CSV:");
        TransactionReportGenerator.printRows(System.out, transactions);
        TransactionReportGenerator.printSummary(System.out, TransactionAnalyzer.calculateTotalBalance(transactions),
                month, TransactionAnalyzer.countTransactionsByMonth(transactions, month));
        System.out.println("10 найбільших витрат:");
        TransactionReportGenerator.printRows(System.out, TransactionAnalyzer.findTopExpenses(transactions));
        System.out.println("Найбільша й найменша витрати за " + month + ":");
        List<Transaction> extremes = TransactionAnalyzer.expenseExtremes(
                transactions, month.atDay(1), month.atEndOfMonth());
        if (extremes.isEmpty()) {
            System.out.println("За цей період витрат немає.");
        }
        TransactionReportGenerator.printRows(System.out, extremes);
        System.out.println("Витрати за категоріями (позначка * = 1000 грн):");
        TransactionReportGenerator.printBars(System.out, TransactionAnalyzer.expensesByCategory(transactions));
        System.out.println("Витрати за місяцями:");
        TransactionReportGenerator.printBars(System.out, TransactionAnalyzer.expensesByMonth(transactions));
    }

    private static List<Transaction> readSample() throws java.io.IOException {
        try (Reader input = new InputStreamReader(
                Main.class.getResourceAsStream("/transactions.csv"), StandardCharsets.UTF_8)) {
            return TransactionCSVReader.parse(input);
        }
    }

    private static List<Transaction> readSource(String source) throws java.io.IOException {
        if (source.startsWith("https://") || source.startsWith("http://")) {
            return TransactionCSVReader.read(URI.create(source));
        }
        return TransactionCSVReader.read(Path.of(source));
    }
}
