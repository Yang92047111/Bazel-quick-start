package com.example.demo

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.assertThrows

@DisplayName("Calculator Tests")
class CalculatorTest {

    private val calculator = Calculator()

    @Nested
    @DisplayName("Basic Operations")
    inner class BasicOperations {

        @Test
        @DisplayName("Should add two positive numbers")
        fun testAddPositive() {
            assertEquals(8, calculator.add(5, 3))
        }

        @Test
        @DisplayName("Should add negative numbers")
        fun testAddNegative() {
            assertEquals(-2, calculator.add(-5, 3))
            assertEquals(-8, calculator.add(-5, -3))
        }

        @Test
        @DisplayName("Should subtract correctly")
        fun testSubtract() {
            assertEquals(2, calculator.subtract(5, 3))
            assertEquals(-8, calculator.subtract(-5, 3))
        }

        @Test
        @DisplayName("Should multiply correctly")
        fun testMultiply() {
            assertEquals(15, calculator.multiply(5, 3))
            assertEquals(0, calculator.multiply(5, 0))
            assertEquals(-15, calculator.multiply(-5, 3))
        }

        @Test
        @DisplayName("Should divide correctly")
        fun testDivide() {
            assertEquals(5, calculator.divide(15, 3))
            assertEquals(-5, calculator.divide(-15, 3))
        }

        @Test
        @DisplayName("Should throw exception when dividing by zero")
        fun testDivideByZero() {
            assertThrows<IllegalArgumentException> {
                calculator.divide(5, 0)
            }
        }
    }

    @Nested
    @DisplayName("Factorial Tests")
    inner class FactorialTests {

        @Test
        @DisplayName("Should calculate factorial correctly")
        fun testFactorial() {
            assertEquals(1, calculator.factorial(0))
            assertEquals(1, calculator.factorial(1))
            assertEquals(2, calculator.factorial(2))
            assertEquals(6, calculator.factorial(3))
            assertEquals(24, calculator.factorial(4))
            assertEquals(120, calculator.factorial(5))
        }

        @Test
        @DisplayName("Should throw exception for negative factorial")
        fun testNegativeFactorial() {
            assertThrows<IllegalArgumentException> {
                calculator.factorial(-1)
            }
        }
    }
}