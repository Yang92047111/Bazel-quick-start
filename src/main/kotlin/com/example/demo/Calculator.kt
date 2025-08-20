package com.example.demo

/**
 * A simple calculator class demonstrating basic Kotlin with Bazel
 */
class Calculator {
    
    fun add(a: Int, b: Int): Int = a + b
    
    fun subtract(a: Int, b: Int): Int = a - b
    
    fun multiply(a: Int, b: Int): Int = a * b
    
    fun divide(a: Int, b: Int): Int {
        if (b == 0) throw IllegalArgumentException("Division by zero")
        return a / b
    }
    
    fun factorial(n: Int): Long {
        if (n < 0) throw IllegalArgumentException("Factorial of negative number")
        return if (n <= 1) 1 else n * factorial(n - 1)
    }
}