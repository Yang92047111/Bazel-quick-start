package com.example.demo

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.mockito.kotlin.*

// Service class that uses Calculator
class CalculatorService(private val calculator: Calculator) {
    fun performComplexCalculation(a: Int, b: Int): Int {
        val sum = calculator.add(a, b)
        val product = calculator.multiply(sum, 2)
        return calculator.subtract(product, a)
    }
}

class CalculatorServiceTest {

    private lateinit var mockCalculator: Calculator
    private lateinit var calculatorService: CalculatorService

    @BeforeEach
    fun setup() {
        mockCalculator = mock()
        calculatorService = CalculatorService(mockCalculator)
    }

    @Test
    fun `should perform complex calculation with mocked dependencies`() {
        // Given
        whenever(mockCalculator.add(5, 3)).thenReturn(8)
        whenever(mockCalculator.multiply(8, 2)).thenReturn(16)
        whenever(mockCalculator.subtract(16, 5)).thenReturn(11)

        // When
        val result = calculatorService.performComplexCalculation(5, 3)

        // Then
        assertEquals(11, result)
        verify(mockCalculator).add(5, 3)
        verify(mockCalculator).multiply(8, 2)
        verify(mockCalculator).subtract(16, 5)
    }
}