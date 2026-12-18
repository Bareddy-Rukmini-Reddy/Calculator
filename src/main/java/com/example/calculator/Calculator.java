package com.example.calculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Core arithmetic operations.
 *
 * <p>All operations use {@link BigDecimal} so results are exact for decimal input
 * (e.g. {@code 0.1 + 0.2 == 0.3}), unlike {@code double}.</p>
 */
public final class Calculator {

    /** Precision used for division and roots, which can produce non-terminating results. */
    private static final MathContext DIVISION_CONTEXT = new MathContext(20, RoundingMode.HALF_UP);

    public BigDecimal add(BigDecimal a, BigDecimal b) {
        return a.add(b);
    }

    public BigDecimal subtract(BigDecimal a, BigDecimal b) {
        return a.subtract(b);
    }

    public BigDecimal multiply(BigDecimal a, BigDecimal b) {
        return a.multiply(b);
    }

    /**
     * Divides {@code a} by {@code b}.
     *
     * @throws CalculatorException if {@code b} is zero
     */
    public BigDecimal divide(BigDecimal a, BigDecimal b) {
        if (b.signum() == 0) {
            throw new CalculatorException("Division by zero");
        }
        return a.divide(b, DIVISION_CONTEXT);
    }

    /**
     * Returns the remainder of {@code a / b}.
     *
     * @throws CalculatorException if {@code b} is zero
     */
    public BigDecimal modulo(BigDecimal a, BigDecimal b) {
        if (b.signum() == 0) {
            throw new CalculatorException("Modulo by zero");
        }
        return a.remainder(b);
    }

    /**
     * Raises {@code base} to an integer {@code exponent}.
     *
     * @throws CalculatorException if the exponent is not an integer, is too large,
     *                             or the operation is 0 to a negative power
     */
    public BigDecimal power(BigDecimal base, BigDecimal exponent) {
        final int n;
        try {
            n = exponent.intValueExact();
        } catch (ArithmeticException e) {
            throw new CalculatorException("Exponent must be an integer");
        }
        if (Math.abs(n) > 999) {
            throw new CalculatorException("Exponent out of range (max 999)");
        }
        if (n < 0 && base.signum() == 0) {
            throw new CalculatorException("Zero cannot be raised to a negative power");
        }
        return base.pow(n, DIVISION_CONTEXT);
    }

    /**
     * Returns the square root of {@code value}.
     *
     * @throws CalculatorException if {@code value} is negative
     */
    public BigDecimal sqrt(BigDecimal value) {
        if (value.signum() < 0) {
            throw new CalculatorException("Cannot take the square root of a negative number");
        }
        return value.sqrt(DIVISION_CONTEXT);
    }

    public BigDecimal negate(BigDecimal value) {
        return value.negate();
    }
}
