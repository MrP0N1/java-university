package ua.edu.java.calculator;

import java.io.PrintStream;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            run(input, System.out);
        }
    }

    static void run(Scanner input, PrintStream output) {
        Calculator calculator = new Calculator();
        try {
            input.useLocale(Locale.ROOT);
            output.println("Перше число:");
            double left = input.nextDouble();
            output.println("Друге число:");
            double right = input.nextDouble();
            output.println("Операція (+, -, *, /):");
            String operation = input.next();

            double result = switch (operation) {
                case "+" -> calculator.add(left, right);
                case "-" -> calculator.subtract(left, right);
                case "*" -> calculator.multiply(left, right);
                case "/" -> calculator.divide(left, right);
                default -> throw new InvalidInputException("Невідома арифметична операція.");
            };
            output.println("Результат: " + result);
        } catch (NoSuchElementException exception) {
            output.println("Помилка вводу: очікувалися два числа та знак операції.");
        } catch (InvalidInputException | ArithmeticException exception) {
            output.println("Помилка: " + exception.getMessage());
        } finally {
            output.println("Обробку запиту завершено.");
        }
    }
}
