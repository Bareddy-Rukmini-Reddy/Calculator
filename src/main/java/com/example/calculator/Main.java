package com.example.calculator;

import java.math.BigDecimal;
import java.util.Scanner;

/**
 * Command-line entry point.
 *
 * <ul>
 *   <li>With arguments: evaluates them as one expression and exits
 *       (e.g. {@code java -jar calculator.jar "2 + 3 * 4"}).</li>
 *   <li>Without arguments: starts an interactive session.</li>
 * </ul>
 */
public final class Main {

    private static final String HELP = """
            Operators : +  -  *  /  %  ^   (parentheses and unary minus supported)
            Functions : sqrt(x)
            Commands  : help, ans (last result), exit
            Examples  : 2 + 3 * 4      (2^3)^2      sqrt(16) + 10 / 4
            """;

    private Main() {
    }

    public static void main(String[] args) {
        ExpressionEvaluator evaluator = new ExpressionEvaluator(new Calculator());

        if (args.length > 0) {
            System.exit(runOnce(evaluator, String.join(" ", args)));
        }
        runInteractive(evaluator);
    }

    private static int runOnce(ExpressionEvaluator evaluator, String expression) {
        try {
            System.out.println(ExpressionEvaluator.format(evaluator.evaluate(expression)));
            return 0;
        } catch (CalculatorException e) {
            System.err.println("Error: " + e.getMessage());
            return 1;
        }
    }

    private static void runInteractive(ExpressionEvaluator evaluator) {
        System.out.println("Java Calculator - type 'help' for usage, 'exit' to quit.");
        BigDecimal lastResult = BigDecimal.ZERO;

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (line.equalsIgnoreCase("exit") || line.equalsIgnoreCase("quit")) {
                    break;
                }
                if (line.equalsIgnoreCase("help")) {
                    System.out.print(HELP);
                    continue;
                }

                try {
                    // 'ans' refers to the previous result.
                    String expression = line.replaceAll("(?i)\\bans\\b", "(" + lastResult.toPlainString() + ")");
                    lastResult = evaluator.evaluate(expression);
                    System.out.println("= " + ExpressionEvaluator.format(lastResult));
                } catch (CalculatorException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }
        System.out.println("Goodbye!");
    }
}
