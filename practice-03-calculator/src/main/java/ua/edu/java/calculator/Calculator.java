package ua.edu.java.calculator;

public class Calculator {
    public double add(double left, double right) throws InvalidInputException {
        validate(left, right);
        return left + right;
    }

    public double subtract(double left, double right) throws InvalidInputException {
        validate(left, right);
        return left - right;
    }

    public double multiply(double left, double right) throws InvalidInputException {
        validate(left, right);
        return left * right;
    }

    public double divide(double left, double right) throws InvalidInputException {
        validate(left, right);
        if (right == 0.0) {
            throw new ArithmeticException("Ділити на нуль не можна.");
        }
        return left / right;
    }

    private void validate(double left, double right) throws InvalidInputException {
        if (!Double.isFinite(left) || !Double.isFinite(right)) {
            throw new InvalidInputException("Обидва операнди мають бути скінченними числами.");
        }
    }
}
