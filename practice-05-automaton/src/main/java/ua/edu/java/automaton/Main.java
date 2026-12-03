package ua.edu.java.automaton;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        TestRecognizer recognizer = new TestRecognizer();
        if (args.length > 0) {
            for (String argument : args) {
                show(recognizer, argument);
            }
        } else {
            try (Scanner input = new Scanner(System.in)) {
                while (input.hasNextLine()) {
                    show(recognizer, input.nextLine());
                }
            }
        }
    }

    private static void show(TestRecognizer recognizer, String input) {
        System.out.printf("\"%s\" -> %s%n", input, recognizer.recognize(input).label());
    }
}
