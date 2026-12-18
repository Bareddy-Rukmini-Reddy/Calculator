package com.example.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ExpressionEvaluatorTest {

    private final ExpressionEvaluator evaluator = new ExpressionEvaluator(new Calculator());

    private String eval(String expression) {
        return ExpressionEvaluator.format(evaluator.evaluate(expression));
    }

    @ParameterizedTest(name = "{0} = {1}")
    @CsvSource(delimiter = '|', value = {
            "1 + 2                | 3",
            "2 + 3 * 4            | 14",
            "(2 + 3) * 4          | 20",
            "10 / 4               | 2.5",
            "10 / 3               | 3.3333333333",
            "10 % 3               | 1",
            "2 ^ 3 ^ 2            | 512",
            "(2 ^ 3) ^ 2          | 64",
            "-3 + 5               | 2",
            "- -3                 | 3",
            "2 * -3               | -6",
            "0.1 + 0.2            | 0.3",
            "sqrt(16) + 10 / 4    | 6.5",
            "SQRT( 9 )            | 3",
            "  7   -   2          | 5",
            ".5 + .5              | 1",
            "2 - 2                | 0"
    })
    void evaluatesExpressions(String expression, String expected) {
        assertEquals(expected.trim(), eval(expression.trim()));
    }

    @Test
    void divisionByZeroIsReported() {
        CalculatorException e = assertThrows(CalculatorException.class, () -> eval("5 / (3 - 3)"));
        assertEquals("Division by zero", e.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "2 +", "(1 + 2", "1 + 2)", "2 $ 3", "1..2 + 3", "foo(3)", ".", "* 3"})
    void rejectsInvalidInput(String expression) {
        assertThrows(CalculatorException.class, () -> evaluator.evaluate(expression));
    }

    @Test
    void rejectsNull() {
        assertThrows(CalculatorException.class, () -> evaluator.evaluate(null));
    }
}
