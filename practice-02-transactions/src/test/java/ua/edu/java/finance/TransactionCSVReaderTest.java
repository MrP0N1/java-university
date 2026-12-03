package ua.edu.java.finance;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class TransactionCSVReaderTest {
    @TempDir
    Path temp;

    @Test
    void readsDatesAmountsAndQuotedDescriptionsFromCsv() throws IOException {
        Path source = temp.resolve("data.csv");
        Files.writeString(source, "05-01-2024,-1250.50,\"Продукти, січень\"\n12-01-2024,4000,Зарплата\n");
        var transactions = TransactionCSVReader.read(source);
        assertEquals(2, transactions.size());
        assertEquals(LocalDate.of(2024, 1, 5), transactions.getFirst().getDate());
        assertEquals(new BigDecimal("-1250.50"), transactions.getFirst().getAmount());
        assertEquals("Продукти, січень", transactions.getFirst().getDescription());
    }

    @Test
    void reportsInvalidDatesWithLineNumber() throws IOException {
        Path source = temp.resolve("invalid.csv");
        Files.writeString(source, "31-02-2024,4000,Зарплата");
        IOException problem = assertThrows(IOException.class, () -> TransactionCSVReader.read(source));
        assertTrue(problem.getMessage().contains("рядку 1"));
    }
}
