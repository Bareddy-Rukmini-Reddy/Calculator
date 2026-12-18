# Java Calculator

A small, well-tested command-line calculator built with Java 17 and Maven.

## Features

- Operators: `+  -  *  /  %  ^` with correct precedence (`^` is right-associative)
- Parentheses, unary minus/plus, decimals
- `sqrt(x)` function
- Exact decimal arithmetic via `BigDecimal` (`0.1 + 0.2 = 0.3`)
- Clear error messages (division by zero, bad syntax, negative square root, ...)
- Interactive mode with `ans` (previous result), plus one-shot mode

## Project structure

```
calculator/
├── pom.xml
└── src
    ├── main/java/com/example/calculator/
    │   ├── Calculator.java            # arithmetic operations (no I/O)
    │   ├── ExpressionEvaluator.java   # recursive-descent parser / evaluator
    │   ├── CalculatorException.java   # user-facing errors
    │   └── Main.java                  # CLI entry point
    └── test/java/com/example/calculator/
        ├── CalculatorTest.java
        └── ExpressionEvaluatorTest.java
```

## Requirements

- JDK 17 or newer
- Maven 3.8+

## Build and test

```bash
mvn clean verify
```

## Run

One-shot:

```bash
java -jar target/calculator-1.0.0.jar "2 + 3 * (4 - 1) ^ 2"
# 29
```

Interactive:

```bash
java -jar target/calculator-1.0.0.jar
> 10 / 4
= 2.5
> ans * 2
= 5
> sqrt(16) + 1
= 5
> exit
```

## Design notes

- **Separation of concerns:** `Calculator` does math, `ExpressionEvaluator` parses,
  `Main` handles I/O. Each can be tested and reused independently.
- **Grammar** (lowest to highest precedence):

  ```
  expression := term (('+' | '-') term)*
  term       := power (('*' | '/' | '%') power)*
  power      := unary ('^' power)?
  unary      := ('-' | '+') unary | primary
  primary    := NUMBER | 'sqrt' '(' expression ')' | '(' expression ')'
  ```
- Division and roots use 20 significant digits; displayed results are rounded to
  at most 10 decimal places.

## Extending

Add a new operation to `Calculator`, then add a branch for it in
`ExpressionEvaluator` (a new operator in the right grammar rule, or a new function
in `parseFunction`), and add tests.
