package ua.edu.java.calculator;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorTest {
    private final Calculator calculator = new Calculator();

    @Test
    void performsAllFourOperations() throws InvalidInputException {
        assertEquals(3.5, calculator.add(6, -2.5));
        assertEquals(-4, calculator.subtract(5, 9));
        assertEquals(-7.5, calculator.multiply(-3, 2.5));
        assertEquals(2.5, calculator.divide(5, 2));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -0.0})
    void rejectsZeroDivisors(double divisor) {
        assertThrows(ArithmeticException.class, () -> calculator.divide(9, divisor));
    }

    @Test
    void rejectsNonFiniteOperandsInEveryOperation() {
        assertThrows(InvalidInputException.class, () -> calculator.add(Double.NaN, 2));
        assertThrows(InvalidInputException.class, () -> calculator.subtract(2, Double.POSITIVE_INFINITY));
        assertThrows(InvalidInputException.class, () -> calculator.multiply(Double.NEGATIVE_INFINITY, 2));
        assertThrows(InvalidInputException.class, () -> calculator.divide(2, Double.NaN));
    }

    @ParameterizedTest
    @CsvSource({
            "'9 0 /', 'Ділити на нуль'",
            "'two 9 +', 'Помилка вводу'",
            "'NaN 2 +', 'скінченними числами'",
            "'7 2 %', 'Невідома арифметична операція'",
            "'7 2 /', 'Результат: 3.5'"
    })
    void reportsResultAndAlwaysCompletes(String userInput, String message) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (Scanner input = new Scanner(userInput);
             PrintStream output = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            Main.run(input, output);
        }
        String output = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains(message));
        assertTrue(output.stripTrailing().endsWith("Обробку запиту завершено."));
    }
}
