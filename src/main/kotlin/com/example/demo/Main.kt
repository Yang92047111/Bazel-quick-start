package com.example.demo

fun main(args: Array<String>) {
    val calculator = Calculator()
    
    println("Bazel + Kotlin Demo")
    println("==================")
    
    // Basic operations
    println("5 + 3 = ${calculator.add(5, 3)}")
    println("5 - 3 = ${calculator.subtract(5, 3)}")
    println("5 * 3 = ${calculator.multiply(5, 3)}")
    println("15 / 3 = ${calculator.divide(15, 3)}")
    
    // Factorial
    println("5! = ${calculator.factorial(5)}")
    
    if (args.isNotEmpty()) {
        println("Command line arguments: ${args.joinToString(", ")}")
    }
}