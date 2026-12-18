package com.example.calculator;

/** Thrown for any user-facing calculation or parsing error (bad input, divide by zero, ...). */
public class CalculatorException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CalculatorException(String message) {
        super(message);
    }
}
