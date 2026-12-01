package calculator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests derived from the Calculator JavaDoc specification.
 * Each test describes a separate rule or boundary case.
 */
class CalculatorTest {

    private static final double DELTA = 1e-9;
    private Calculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new Calculator();
    }

    // Test positive, negative and zero operands, including the identity property of zero.
    @ParameterizedTest
    @CsvSource({
            "2, 3, 5",
            "-2, -3, -5",
            "-2, 5, 3",
            "7, 0, 7",
            "0, 7, 7",
            "0, 0, 0",
            "-9, 9, 0"
    })
    void addHandlesSignedNumbersAndZero(double a, double b, double expected) {
        assertEquals(expected, calculator.add(a, b), DELTA);
    }

    // Check fractional operands with tolerance because doubles cannot represent 0.1 exactly.
    @Test
    void addHandlesFractions() {
        assertAll(
                () -> assertEquals(0.3, calculator.add(0.1, 0.2), DELTA),
                () -> assertEquals(4.0, calculator.add(1.5, 2.5), DELTA),
                () -> assertEquals(-0.25, calculator.add(-0.75, 0.5), DELTA)
        );
    }

    // Check operand order: subtraction is not commutative.
    @ParameterizedTest
    @CsvSource({
            "5, 3, 2",
            "3, 5, -2",
            "-3, -5, 2",
            "0, 4, -4",
            "4, 0, 4",
            "2.5, 0.5, 2",
            "-2.5, 0.5, -3",
            "1, 1, 0"
    })
    void subtractUsesFirstMinusSecond(double a, double b, double expected) {
        assertEquals(expected, calculator.subtract(a, b), DELTA);
    }

    // Verify the sign combinations, zero, and non-integer products.
    @ParameterizedTest
    @CsvSource({
            "3, 4, 12",
            "-3, 4, -12",
            "3, -4, -12",
            "-3, -4, 12",
            "5, 0, 0",
            "0, -5, 0",
            "2.5, 4, 10",
            "0.5, 0.5, 0.25",
            "-0.25, 4, -1"
    })
    void multiplyHandlesSignsZeroAndDecimals(double a, double b, double expected) {
        assertEquals(expected, calculator.multiply(a, b), DELTA);
    }

    // Division must produce a floating-point quotient, not integer truncation.
    @ParameterizedTest
    @CsvSource({
            "10, 2, 5",
            "7, 2, 3.5",
            "1, 3, 0.3333333333333333",
            "-9, 3, -3",
            "9, -3, -3",
            "-9, -3, 3",
            "1, 0.5, 2",
            "0, 5, 0",
            "2.5, 0.5, 5"
    })
    void divideHandlesExactFractionalAndSignedQuotients(double a, double b, double expected) {
        assertEquals(expected, calculator.divide(a, b), DELTA);
    }

    // A nonzero value divided by zero has no real quotient.
    @Test
    void divideByZeroThrowsIllegalArgumentException() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> calculator.divide(5.0, 0.0)),
                () -> assertThrows(IllegalArgumentException.class, () -> calculator.divide(-5.0, 0.0)),
                () -> assertThrows(IllegalArgumentException.class, () -> calculator.divide(5.0, -0.0))
        );
    }

    // Zero divided by zero is undefined too, not the number zero.
    @Test
    void divideZeroByZeroThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.divide(0.0, 0.0));
    }

    // Verify exponentiation, negative bases, signs, and positive exponent boundaries.
    @ParameterizedTest
    @CsvSource({
            "2, 10, 1024",
            "2, 1, 2",
            "1.5, 2, 2.25",
            "-2, 3, -8",
            "-2, 4, 16",
            "0, 5, 0",
            "-1, 11, -1",
            "-1, 12, 1",
            "1, 100, 1"
    })
    void powerHandlesPositiveExponents(double base, int exponent, double expected) {
        assertEquals(expected, calculator.power(base, exponent), DELTA);
    }

    // Raising a nonzero base to exponent zero must yield the multiplicative identity.
    @Test
    void powerOfNonzeroBaseToZeroIsOne() {
        assertAll(
                () -> assertEquals(1.0, calculator.power(5.0, 0), DELTA),
                () -> assertEquals(1.0, calculator.power(-3.0, 0), DELTA),
                () -> assertEquals(1.0, calculator.power(1.0, 0), DELTA)
        );
    }

    // Negative exponents require reciprocals; loops that only handle n > 0 will fail.
    @ParameterizedTest
    @CsvSource({
            "2, -2, 0.25",
            "10, -1, 0.1",
            "-2, -1, -0.5",
            "-2, -2, 0.25",
            "0.5, -2, 4",
            "-1, -3, -1",
            "-1, -4, 1"
    })
    void powerHandlesNegativeExponents(double base, int exponent, double expected) {
        assertEquals(expected, calculator.power(base, exponent), DELTA);
    }

    // Zero to a negative exponent requires division by zero and is undefined.
    @Test
    void zeroToNegativePowerThrowsIllegalArgumentException() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> calculator.power(0.0, -1)),
                () -> assertThrows(IllegalArgumentException.class, () -> calculator.power(0.0, -3))
        );
    }

    // Nonnegative perfect squares, zero and non-square numbers all have real roots.
    @ParameterizedTest
    @CsvSource({
            "16, 4",
            "25, 5",
            "0, 0",
            "1, 1",
            "0.25, 0.5",
            "2, 1.4142135623730951",
            "0.01, 0.1"
    })
    void sqrtHandlesRealNonnegativeInputs(double value, double expected) {
        assertEquals(expected, calculator.sqrt(value), DELTA);
    }

    // A negative input has no real square root; absolute-value workarounds are wrong.
    @Test
    void sqrtNegativeThrowsIllegalArgumentException() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> calculator.sqrt(-4.0)),
                () -> assertThrows(IllegalArgumentException.class, () -> calculator.sqrt(-0.25))
        );
    }

    // Test factorial base cases, ordinary values, and the maximum value that fits long.
    @ParameterizedTest
    @CsvSource({
            "0, 1",
            "1, 1",
            "2, 2",
            "3, 6",
            "5, 120",
            "10, 3628800",
            "12, 479001600",
            "20, 2432902008176640000"
    })
    void factorialCalculatesValuesWithinLongRange(int n, long expected) {
        assertEquals(expected, calculator.factorial(n));
    }

    // Factorial is mathematically undefined for negative integers.
    @Test
    void factorialNegativeThrowsIllegalArgumentException() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> calculator.factorial(-1)),
                () -> assertThrows(IllegalArgumentException.class, () -> calculator.factorial(-5))
        );
    }

    // 21! and larger exist but overflow a 64-bit signed long, so ArithmeticException is required.
    @Test
    void factorialOverflowThrowsArithmeticException() {
        assertAll(
                () -> assertThrows(ArithmeticException.class, () -> calculator.factorial(21)),
                () -> assertThrows(ArithmeticException.class, () -> calculator.factorial(100))
        );
    }
}
