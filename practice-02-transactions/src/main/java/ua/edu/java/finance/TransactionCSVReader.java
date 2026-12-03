package ua.edu.java.finance;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

public abstract class TransactionCSVReader {
    private static final DateTimeFormatter DATE = DateTimeFormatter
            .ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private TransactionCSVReader() {}

    public static List<Transaction> read(Path source) throws IOException {
        try (BufferedReader input = Files.newBufferedReader(source, StandardCharsets.UTF_8)) {
            return parse(input);
        }
    }

    public static List<Transaction> read(URI source) throws IOException {
        URLConnection connection = source.toURL().openConnection();
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        try (Reader input = new java.io.InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)) {
            return parse(input);
        }
    }

    public static List<Transaction> parse(Reader source) throws IOException {
        BufferedReader input = new BufferedReader(source);
        List<Transaction> transactions = new ArrayList<>();
        int lineNumber = 0;
        for (String line; (line = input.readLine()) != null; ) {
            lineNumber++;
            if (!line.isBlank()) {
                transactions.add(parseRow(line, lineNumber));
            }
        }
        return List.copyOf(transactions);
    }

    private static Transaction parseRow(String line, int lineNumber) throws IOException {
        String[] columns = line.split(",", 3);
        if (columns.length < 3 || columns[2].isBlank()) {
            throw new IOException("Рядок " + lineNumber + " має містити дату, суму й опис.");
        }
        try {
            String description = columns[2].strip();
            if (description.startsWith("\"") && description.endsWith("\"") && description.length() > 1) {
                description = description.substring(1, description.length() - 1).replace("\"\"", "\"");
            }
            return new Transaction(LocalDate.parse(columns[0].strip(), DATE),
                    new BigDecimal(columns[1].strip()), description);
        } catch (java.time.format.DateTimeParseException | NumberFormatException exception) {
            throw new IOException("Некоректна дата або сума у рядку " + lineNumber, exception);
        }
    }
}
