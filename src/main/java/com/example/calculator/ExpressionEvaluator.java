package com.example.calculator;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Evaluates arithmetic expressions such as {@code 2 + 3 * (4 - 1) ^ 2}.
 *
 * <p>Supported: {@code + - * / % ^}, parentheses, unary minus/plus, decimals and
 * {@code sqrt(...)}. Implemented as a recursive-descent parser with this grammar:</p>
 *
 * <pre>
 * expression := term (('+' | '-') term)*
 * term       := power (('*' | '/' | '%') power)*
 * power      := unary ('^' power)?              // right-associative
 * unary      := ('-' | '+') unary | primary
 * primary    := NUMBER | 'sqrt' '(' expression ')' | '(' expression ')'
 * </pre>
 */
public final class ExpressionEvaluator {

    private final Calculator calculator;

    private String input;
    private int pos;

    public ExpressionEvaluator(Calculator calculator) {
        this.calculator = calculator;
    }

    /**
     * Evaluates {@code expression} and returns the result.
     *
     * @throws CalculatorException on syntax errors or invalid arithmetic
     */
    public BigDecimal evaluate(String expression) {
        if (expression == null || expression.isBlank()) {
            throw new CalculatorException("Empty expression");
        }
        this.input = expression;
        this.pos = 0;

        BigDecimal result = parseExpression();
        skipWhitespace();
        if (pos < input.length()) {
            throw new CalculatorException("Unexpected '" + input.charAt(pos) + "' at position " + (pos + 1));
        }
        return result;
    }

    /** Formats a result for display: trims trailing zeros and avoids scientific notation. */
    public static String format(BigDecimal value) {
        BigDecimal rounded = value.setScale(Math.min(Math.max(value.scale(), 0), 10), RoundingMode.HALF_UP);
        BigDecimal stripped = rounded.signum() == 0 ? BigDecimal.ZERO : rounded.stripTrailingZeros();
        return stripped.toPlainString();
    }

    // ---- grammar rules ------------------------------------------------------

    private BigDecimal parseExpression() {
        BigDecimal left = parseTerm();
        while (true) {
            skipWhitespace();
            if (match('+')) {
                left = calculator.add(left, parseTerm());
            } else if (match('-')) {
                left = calculator.subtract(left, parseTerm());
            } else {
                return left;
            }
        }
    }

    private BigDecimal parseTerm() {
        BigDecimal left = parsePower();
        while (true) {
            skipWhitespace();
            if (match('*')) {
                left = calculator.multiply(left, parsePower());
            } else if (match('/')) {
                left = calculator.divide(left, parsePower());
            } else if (match('%')) {
                left = calculator.modulo(left, parsePower());
            } else {
                return left;
            }
        }
    }

    private BigDecimal parsePower() {
        BigDecimal base = parseUnary();
        skipWhitespace();
        if (match('^')) {
            return calculator.power(base, parsePower()); // right-associative
        }
        return base;
    }

    private BigDecimal parseUnary() {
        skipWhitespace();
        if (match('-')) {
            return calculator.negate(parseUnary());
        }
        if (match('+')) {
            return parseUnary();
        }
        return parsePrimary();
    }

    private BigDecimal parsePrimary() {
        skipWhitespace();
        if (pos >= input.length()) {
            throw new CalculatorException("Unexpected end of expression");
        }

        char c = input.charAt(pos);
        if (c == '(') {
            pos++;
            BigDecimal inner = parseExpression();
            expect(')');
            return inner;
        }
        if (Character.isLetter(c)) {
            return parseFunction();
        }
        if (Character.isDigit(c) || c == '.') {
            return parseNumber();
        }
        throw new CalculatorException("Unexpected '" + c + "' at position " + (pos + 1));
    }

    private BigDecimal parseFunction() {
        int start = pos;
        while (pos < input.length() && Character.isLetter(input.charAt(pos))) {
            pos++;
        }
        String name = input.substring(start, pos).toLowerCase();
        if (!name.equals("sqrt")) {
            throw new CalculatorException("Unknown function '" + name + "'");
        }
        skipWhitespace();
        expect('(');
        BigDecimal argument = parseExpression();
        expect(')');
        return calculator.sqrt(argument);
    }

    private BigDecimal parseNumber() {
        int start = pos;
        boolean seenDot = false;
        while (pos < input.length()) {
            char c = input.charAt(pos);
            if (c == '.') {
                if (seenDot) {
                    throw new CalculatorException("Malformed number at position " + (start + 1));
                }
                seenDot = true;
            } else if (!Character.isDigit(c)) {
                break;
            }
            pos++;
        }
        String text = input.substring(start, pos);
        if (text.equals(".")) {
            throw new CalculatorException("Malformed number at position " + (start + 1));
        }
        return new BigDecimal(text);
    }

    // ---- helpers ------------------------------------------------------------

    private void skipWhitespace() {
        while (pos < input.length() && Character.isWhitespace(input.charAt(pos))) {
            pos++;
        }
    }

    private boolean match(char expected) {
        if (pos < input.length() && input.charAt(pos) == expected) {
            pos++;
            return true;
        }
        return false;
    }

    private void expect(char expected) {
        skipWhitespace();
        if (!match(expected)) {
            throw new CalculatorException("Expected '" + expected + "' at position " + (pos + 1));
        }
    }
}
