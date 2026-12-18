package com.example.calculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CalculatorTest {

    private final Calculator calc = new Calculator();

    private static BigDecimal d(String value) {
        return new BigDecimal(value);
    }

    @Test
    void addsExactly() {
        assertEquals(d("0.3"), calc.add(d("0.1"), d("0.2")));
    }

    @Test
    void subtracts() {
        assertEquals(d("-2"), calc.subtract(d("3"), d("5")));
    }

    @Test
    void multiplies() {
        assertEquals(0, d("12.5").compareTo(calc.multiply(d("2.5"), d("5"))));
    }

    @Test
    void divides() {
        assertEquals(0, d("2.5").compareTo(calc.divide(d("10"), d("4"))));
    }

    @Test
    void divisionByZeroThrows() {
        CalculatorException e = assertThrows(CalculatorException.class, () -> calc.divide(d("1"), d("0")));
        assertEquals("Division by zero", e.getMessage());
    }

    @Test
    void moduloByZeroThrows() {
        assertThrows(CalculatorException.class, () -> calc.modulo(d("1"), d("0")));
    }

    @Test
    void modulo() {
        assertEquals(0, d("1").compareTo(calc.modulo(d("10"), d("3"))));
    }

    @Test
    void power() {
        assertEquals(0, d("1024").compareTo(calc.power(d("2"), d("10"))));
        assertEquals(0, d("0.125").compareTo(calc.power(d("2"), d("-3"))));
    }

    @Test
    void nonIntegerExponentThrows() {
        assertThrows(CalculatorException.class, () -> calc.power(d("2"), d("0.5")));
    }

    @Test
    void zeroToNegativePowerThrows() {
        assertThrows(CalculatorException.class, () -> calc.power(d("0"), d("-1")));
    }

    @Test
    void sqrt() {
        assertEquals(0, d("4").compareTo(calc.sqrt(d("16"))));
    }

    @Test
    void sqrtOfNegativeThrows() {
        assertThrows(CalculatorException.class, () -> calc.sqrt(d("-1")));
    }
}
