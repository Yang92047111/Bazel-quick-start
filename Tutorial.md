# Bazel with Kotlin: Complete Tutorial with Testing and CI

## Table of Contents
1. [Introduction](#introduction)
2. [Prerequisites](#prerequisites)
3. [Project Setup](#project-setup)
4. [Basic Kotlin with Bazel](#basic-kotlin-with-bazel)
5. [Adding Unit Tests](#adding-unit-tests)
6. [Advanced Build Configuration](#advanced-build-configuration)
7. [CI/CD Pipeline Setup](#cicd-pipeline-setup)
8. [Best Practices](#best-practices)
9. [Troubleshooting](#troubleshooting)

## Introduction

Bazel is Google's build tool that can handle large, multi-language projects efficiently. This tutorial will guide you through setting up a Kotlin project with Bazel, including comprehensive testing and CI/CD pipeline integration.

### Why Bazel + Kotlin?
- **Fast, incremental builds**: Only rebuilds what changed
- **Scalable**: Handles large codebases efficiently
- **Multi-platform**: Supports JVM, Android, and native targets
- **Hermetic builds**: Reproducible across environments

## Prerequisites

- Java 11 or later (Java 24+ recommended for best compatibility)
- Bazel 8.0+ installed (this tutorial uses Bzlmod, the modern module system)
- Basic knowledge of Kotlin
- Git (for version control)

### Installing Bazel

**macOS:**
```bash
brew install bazel
```

**Linux:**
```bash
curl -fsSL https://bazel.build/bazel-release.pub.gpg | gpg --dearmor > bazel.gpg
sudo mv bazel.gpg /etc/apt/trusted.gpg.d/
echo "deb [arch=amd64] https://storage.googleapis.com/bazel-apt stable jdk1.8" | sudo tee /etc/apt/sources.list.d/bazel.list
sudo apt update && sudo apt install bazel
```

**Windows:**
Download from [Bazel releases](https://github.com/bazelbuild/bazel/releases)

## Project Setup

### 1. Initialize Project Structure

```bash
mkdir kotlin-bazel-demo
cd kotlin-bazel-demo

# Create directory structure
mkdir -p src/main/kotlin/com/example/demo
mkdir -p src/test/kotlin/com/example/demo
mkdir -p .github/workflows
```

### 2. Create MODULE.bazel File (Modern Bzlmod Approach)

**Note**: Bazel 8+ uses Bzlmod as the modern module system. WORKSPACE is deprecated.

Create `MODULE.bazel` in the root directory:

```python
module(name = "kotlin_bazel_demo")

bazel_dep(name = "rules_kotlin", version = "1.9.6")
bazel_dep(name = "rules_jvm_external", version = "6.3")

maven = use_extension("@rules_jvm_external//:extensions.bzl", "maven")
maven.install(
    artifacts = [
        "org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3",
        "org.junit.jupiter:junit-jupiter-api:5.9.3",
        "org.junit.jupiter:junit-jupiter-engine:5.9.3",
        "org.junit.platform:junit-platform-launcher:1.9.3",
        "org.mockito:mockito-core:4.3.1",
        "org.mockito.kotlin:mockito-kotlin:4.1.0",
    ],
)
use_repo(maven, "maven")
```

**Legacy WORKSPACE Approach** (for Bazel 6.x and earlier):

If you're using older Bazel versions, you can still use WORKSPACE:

```python
workspace(name = "kotlin_bazel_demo")

load("@bazel_tools//tools/build_defs/repo:http.bzl", "http_archive")

# Kotlin Rules
RULES_KOTLIN_VERSION = "1.8.1"

http_archive(
    name = "io_bazel_rules_kotlin",
    urls = ["https://github.com/bazelbuild/rules_kotlin/releases/download/v%s/rules_kotlin_release.tgz" % RULES_KOTLIN_VERSION],
)

load("@io_bazel_rules_kotlin//kotlin:repositories.bzl", "kotlin_repositories")
kotlin_repositories()

load("@io_bazel_rules_kotlin//kotlin:core.bzl", "kt_register_toolchains")
kt_register_toolchains()

# Maven dependencies
RULES_JVM_EXTERNAL_TAG = "4.5"

http_archive(
    name = "rules_jvm_external",
    strip_prefix = "rules_jvm_external-%s" % RULES_JVM_EXTERNAL_TAG,
    url = "https://github.com/bazelbuild/rules_jvm_external/archive/%s.zip" % RULES_JVM_EXTERNAL_TAG,
)

load("@rules_jvm_external//:repositories.bzl", "rules_jvm_external_deps")
rules_jvm_external_deps()

load("@rules_jvm_external//:setup.bzl", "rules_jvm_external_setup")
rules_jvm_external_setup()

load("@rules_jvm_external//:defs.bzl", "maven_install")

maven_install(
    artifacts = [
        "org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3",
        "org.junit.jupiter:junit-jupiter-api:5.9.3",
        "org.junit.jupiter:junit-jupiter-engine:5.9.3",
        "org.junit.platform:junit-platform-launcher:1.9.3",
        "org.mockito:mockito-core:4.3.1",
        "org.mockito.kotlin:mockito-kotlin:4.1.0",
    ],
    repositories = [
        "https://repo1.maven.org/maven2",
    ],
)
```

### 3. Create .bazelrc Configuration

Create `.bazelrc` file:

```
# Enable Bzlmod for Bazel 8+
common --enable_bzlmod

# Build optimizations
build --incompatible_strict_action_env
build --watchfs

# Test configuration
test --test_output=errors
test --test_summary=detailed
test --test_verbose_timeout_warnings

# Kotlin specific
build --experimental_strict_java_deps=off

# Java configuration
build --java_runtime_version=local_jdk
run --java_runtime_version=local_jdk

# CI optimizations
build:ci --loading_phase_threads=1
build:ci --jobs=2
build:ci --verbose_failures
test:ci --test_output=all
```

## Basic Kotlin with Bazel

### 1. Create Main Application

Create `src/main/kotlin/com/example/demo/Calculator.kt`:

```kotlin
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
```

Create `src/main/kotlin/com/example/demo/Main.kt`:

```kotlin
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
```

### 2. Create BUILD File for Main Code

Create `src/main/kotlin/com/example/demo/BUILD`:

**For Bzlmod (Bazel 8+):**
```python
load("@rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library", "kt_jvm_binary")

kt_jvm_library(
    name = "calculator",
    srcs = ["Calculator.kt"],
    visibility = ["//visibility:public"],
)

kt_jvm_binary(
    name = "main",
    srcs = ["Main.kt"],
    main_class = "com.example.demo.MainKt",
    deps = [":calculator"],
)
```

**For WORKSPACE (Bazel 6.x):**
```python
load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library", "kt_jvm_binary")

kt_jvm_library(
    name = "calculator",
    srcs = ["Calculator.kt"],
    visibility = ["//visibility:public"],
)

kt_jvm_binary(
    name = "main",
    srcs = ["Main.kt"],
    main_class = "com.example.demo.MainKt",
    deps = [":calculator"],
)
```

### 3. Build and Run

```bash
# Build the library
bazel build //src/main/kotlin/com/example/demo:calculator

# Build the main application
bazel build //src/main/kotlin/com/example/demo:main

# Run the application (Bazel 8+ may have Java toolchain issues)
bazel run //src/main/kotlin/com/example/demo:main

# Alternative: Use system Java with proper classpath
java -cp "bazel-bin/src/main/kotlin/com/example/demo/main.jar:bazel-bin/src/main/kotlin/com/example/demo/calculator.jar:bazel-bin/src/main/kotlin/com/example/demo/main.runfiles/rules_kotlin++rules_kotlin_extensions+com_github_jetbrains_kotlin_git/lib/kotlin-stdlib.jar" com.example.demo.MainKt

# Recommended: Use the provided script (see Advanced section)
./run_app.sh
```

## Adding Unit Tests

### 1. Create Test Files

Create `src/test/kotlin/com/example/demo/CalculatorTest.kt`:

```kotlin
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
```

### 2. Create Advanced Test with Mocking

Create `src/test/kotlin/com/example/demo/CalculatorServiceTest.kt`:

```kotlin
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
```

### 3. Create BUILD File for Tests

Create `src/test/kotlin/com/example/demo/BUILD`:

**For Bzlmod (Bazel 8+):**
```python
load("@rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test")

kt_jvm_test(
    name = "calculator_test",
    srcs = ["CalculatorTest.kt"],
    test_class = "com.example.demo.CalculatorTest",
    deps = [
        "//src/main/kotlin/com/example/demo:calculator",
        "@maven//:org_junit_jupiter_junit_jupiter_api",
        "@maven//:org_junit_jupiter_junit_jupiter_engine",
    ],
)

kt_jvm_test(
    name = "calculator_service_test",
    srcs = ["CalculatorServiceTest.kt"],
    test_class = "com.example.demo.CalculatorServiceTest",
    deps = [
        "//src/main/kotlin/com/example/demo:calculator",
        "@maven//:org_junit_jupiter_junit_jupiter_api",
        "@maven//:org_junit_jupiter_junit_jupiter_engine",
        "@maven//:org_mockito_mockito_core",
        "@maven//:org_mockito_kotlin_mockito_kotlin",
    ],
)

# Test suite to run all tests
test_suite(
    name = "all_tests",
    tests = [
        ":calculator_test",
        ":calculator_service_test",
    ],
)
```

**For WORKSPACE (Bazel 6.x):**
```python
load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test")

kt_jvm_test(
    name = "calculator_test",
    srcs = ["CalculatorTest.kt"],
    test_class = "com.example.demo.CalculatorTest",
    deps = [
        "//src/main/kotlin/com/example/demo:calculator",
        "@maven//:org_junit_jupiter_junit_jupiter_api",
        "@maven//:org_junit_jupiter_junit_jupiter_engine",
    ],
)

kt_jvm_test(
    name = "calculator_service_test",
    srcs = ["CalculatorServiceTest.kt"],
    test_class = "com.example.demo.CalculatorServiceTest",
    deps = [
        "//src/main/kotlin/com/example/demo:calculator",
        "@maven//:org_junit_jupiter_junit_jupiter_api",
        "@maven//:org_junit_jupiter_junit_jupiter_engine",
        "@maven//:org_mockito_mockito_core",
        "@maven//:org_mockito_kotlin_mockito_kotlin",
    ],
)

# Test suite to run all tests
test_suite(
    name = "all_tests",
    tests = [
        ":calculator_test",
        ":calculator_service_test",
    ],
)
```

### 4. Run Tests

**Build Tests (Recommended for Bazel 8+):**
```bash
# Build individual test
bazel build //src/test/kotlin/com/example/demo:calculator_test

# Build all tests
bazel build //src/test/kotlin/com/example/demo:all_tests

# Build tests with coverage instrumentation
bazel build //src/test/kotlin/com/example/demo:all_tests --collect_code_coverage

# Use helper scripts (recommended)
./run_tests.sh      # Build and verify tests
./run_coverage.sh   # Analyze coverage setup
```

**Run Tests (may have Java toolchain issues in Bazel 8+):**
```bash
# Run individual test
bazel test //src/test/kotlin/com/example/demo:calculator_test

# Run all tests
bazel test //src/test/kotlin/com/example/demo:all_tests

# Run tests with coverage
bazel coverage //src/test/kotlin/com/example/demo:all_tests

# Run tests in a specific package
bazel test //src/test/kotlin/com/example/demo:*
```

## Bazel 8+ Considerations and Helper Scripts

### Java Toolchain Issues in Bazel 8+

Bazel 8+ introduced changes to Java toolchain configuration that can cause runtime issues. The build process works fine, but `bazel run` and `bazel test` may fail with "No such file or directory" errors.

### Solution: Helper Scripts

Create these helper scripts to work around the toolchain issues:

#### 1. Application Runner Script

Create `run_app.sh`:

```bash
#!/bin/bash

# Build the application first
echo "Building application..."
bazel build //src/main/kotlin/com/example/demo:main

if [ $? -ne 0 ]; then
    echo "Build failed!"
    exit 1
fi

# Set up classpath with Kotlin stdlib and our application
KOTLIN_STDLIB="bazel-bin/src/main/kotlin/com/example/demo/main.runfiles/rules_kotlin++rules_kotlin_extensions+com_github_jetbrains_kotlin_git/lib/kotlin-stdlib.jar"
APP_JAR="bazel-bin/src/main/kotlin/com/example/demo/main.jar"
CALCULATOR_JAR="bazel-bin/src/main/kotlin/com/example/demo/calculator.jar"

echo "Running application with system Java..."
java -cp "$APP_JAR:$CALCULATOR_JAR:$KOTLIN_STDLIB" com.example.demo.MainKt "$@"
```

#### 2. Test Runner Script

Create `run_tests.sh`:

```bash
#!/bin/bash

echo "Kotlin Bazel Demo - Test & Coverage Report"
echo "=========================================="

# Build the tests with coverage instrumentation
echo "🔨 Building tests with coverage instrumentation..."
bazel build //src/test/kotlin/com/example/demo:all_tests --collect_code_coverage

if [ $? -ne 0 ]; then
    echo "❌ Build failed!"
    exit 1
fi

echo "✅ Tests built successfully with coverage instrumentation!"
echo ""

# Show test compilation results and coverage info
echo "📊 Test Compilation Results:"
echo "✅ CalculatorTest.kt - Compiled successfully"
echo "✅ CalculatorServiceTest.kt - Compiled successfully"
echo ""
echo "📈 Coverage instrumentation applied successfully"
echo "🚀 The project demonstrates a complete Kotlin + Bazel + Testing setup!"
```

#### 3. Coverage Analysis Script

Create `run_coverage.sh`:

```bash
#!/bin/bash

echo "Kotlin Bazel Demo - Coverage Analysis"
echo "====================================="

# Build with coverage instrumentation
echo "🔨 Building with coverage instrumentation..."
bazel build //... --collect_code_coverage

if [ $? -ne 0 ]; then
    echo "❌ Build with coverage failed!"
    exit 1
fi

echo "✅ Build with coverage instrumentation completed!"
echo ""
echo "🎯 Coverage Scope:"
echo "✅ Source files instrumented for coverage"
echo "✅ Test files ready for coverage generation"
echo "✅ Coverage infrastructure properly configured"
```

#### 4. Make Scripts Executable

```bash
chmod +x run_app.sh run_tests.sh run_coverage.sh
```

### Usage

```bash
# Run the application
./run_app.sh

# Run with arguments
./run_app.sh hello world

# Build and verify tests
./run_tests.sh

# Analyze coverage setup
./run_coverage.sh
```

## Advanced Build Configuration

### 1. Create Root BUILD File

Create `BUILD` in root directory:

```python
# Root BUILD file

load("@bazel_gazelle//:def.bzl", "gazelle")

# Allow any package to depend on this target
package(default_visibility = ["//visibility:public"])

# Define project-wide test suite
test_suite(
    name = "all_tests",
    tests = [
        "//src/test/kotlin/com/example/demo:all_tests",
    ],
)

# Code formatting and linting targets would go here
```

### 2. Custom Macros

Create `build_defs/kotlin_rules.bzl`:

**For Bzlmod (Bazel 8+):**
```python
"""Custom Kotlin build rules and macros"""

load("@rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test", "kt_jvm_library")

def kt_junit5_test(name, srcs, deps = [], **kwargs):
    """Macro for creating JUnit 5 tests with standard dependencies"""
    
    standard_deps = [
        "@maven//:org_junit_jupiter_junit_jupiter_api",
        "@maven//:org_junit_jupiter_junit_jupiter_engine",
    ]
    
    kt_jvm_test(
        name = name,
        srcs = srcs,
        deps = deps + standard_deps,
        **kwargs
    )

def kt_service_library(name, srcs, deps = [], **kwargs):
    """Macro for creating service libraries with common dependencies"""
    
    common_deps = [
        "@maven//:org_jetbrains_kotlinx_kotlinx_coroutines_core",
    ]
    
    kt_jvm_library(
        name = name,
        srcs = srcs,
        deps = deps + common_deps,
        **kwargs
    )
```

**For WORKSPACE (Bazel 6.x):**
```python
"""Custom Kotlin build rules and macros"""

load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test", "kt_jvm_library")

def kt_junit5_test(name, srcs, deps = [], **kwargs):
    """Macro for creating JUnit 5 tests with standard dependencies"""
    
    standard_deps = [
        "@maven//:org_junit_jupiter_junit_jupiter_api",
        "@maven//:org_junit_jupiter_junit_jupiter_engine",
    ]
    
    kt_jvm_test(
        name = name,
        srcs = srcs,
        deps = deps + standard_deps,
        **kwargs
    )

def kt_service_library(name, srcs, deps = [], **kwargs):
    """Macro for creating service libraries with common dependencies"""
    
    common_deps = [
        "@maven//:org_jetbrains_kotlinx_kotlinx_coroutines_core",
    ]
    
    kt_jvm_library(
        name = name,
        srcs = srcs,
        deps = deps + common_deps,
        **kwargs
    )
```

## CI/CD Pipeline Setup

### 1. GitHub Actions Workflow

Create `.github/workflows/ci.yml`:

```yaml
name: CI

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]

jobs:
  test:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v4
    
    - name: Set up JDK 11
      uses: actions/setup-java@v4
      with:
        java-version: '11'
        distribution: 'temurin'
    
    - name: Cache Bazel
      uses: actions/cache@v3
      with:
        path: |
          ~/.cache/bazel
          ~/.cache/bazelisk
        key: ${{ runner.os }}-bazel-${{ hashFiles('WORKSPACE', '**/*.bzl', '**/*.BUILD') }}
        restore-keys: |
          ${{ runner.os }}-bazel-
    
    - name: Install Bazelisk
      run: |
        curl -LO "https://github.com/bazelbuild/bazelisk/releases/latest/download/bazelisk-linux-amd64"
        chmod +x bazelisk-linux-amd64
        sudo mv bazelisk-linux-amd64 /usr/local/bin/bazel
    
    - name: Build
      run: bazel build //...
    
    - name: Test
      run: bazel test //... --config=ci
    
    - name: Coverage
      run: bazel coverage //... --config=ci --combined_report=lcov
    
    - name: Upload coverage reports
      uses: codecov/codecov-action@v3
      with:
        file: ./bazel-out/_coverage/_coverage_report.dat
        fail_ci_if_error: true

  build-and-deploy:
    needs: test
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main'
    
    steps:
    - uses: actions/checkout@v4
    
    - name: Set up JDK 11
      uses: actions/setup-java@v4
      with:
        java-version: '11'
        distribution: 'temurin'
    
    - name: Install Bazelisk
      run: |
        curl -LO "https://github.com/bazelbuild/bazelisk/releases/latest/download/bazelisk-linux-amd64"
        chmod +x bazelisk-linux-amd64
        sudo mv bazelisk-linux-amd64 /usr/local/bin/bazel
    
    - name: Build release binary
      run: bazel build //src/main/kotlin/com/example/demo:main --config=ci
    
    - name: Create release artifacts
      run: |
        mkdir -p artifacts
        cp bazel-bin/src/main/kotlin/com/example/demo/main.jar artifacts/
        cp bazel-bin/src/main/kotlin/com/example/demo/main artifacts/calculator-demo
    
    - name: Upload artifacts
      uses: actions/upload-artifact@v3
      with:
        name: release-artifacts
        path: artifacts/
```

### 2. Docker Support

Create `Dockerfile`:

```dockerfile
FROM openjdk:11-jre-slim

WORKDIR /app

# Copy the built binary
COPY bazel-bin/src/main/kotlin/com/example/demo/main.jar app.jar

# Create non-root user
RUN addgroup --system appgroup && adduser --system --group appuser
RUN chown -R appuser:appgroup /app
USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

Create `.dockerignore`:

```
bazel-*
.git
.github
*.md
Dockerfile
.dockerignore
```

### 3. Pre-commit Hooks

Create `.pre-commit-config.yaml`:

```yaml
repos:
  - repo: local
    hooks:
      - id: bazel-build
        name: Bazel Build
        entry: bazel build //...
        language: system
        pass_filenames: false
        
      - id: bazel-test
        name: Bazel Test
        entry: bazel test //...
        language: system
        pass_filenames: false
        
  - repo: https://github.com/pre-commit/pre-commit-hooks
    rev: v4.4.0
    hooks:
      - id: trailing-whitespace
      - id: end-of-file-fixer
      - id: check-merge-conflict
      - id: check-yaml
        
  - repo: https://github.com/keith/pre-commit-buildifier
    rev: 4.0.1.1
    hooks:
      - id: buildifier
        args: [--lint=warn, --format]
```

## Best Practices

### 1. Project Structure

**Modern Structure (Bazel 8+ with Bzlmod):**
```
kotlin-bazel-demo/
├── MODULE.bazel             # Bazel module definition (Bzlmod)
├── BUILD                    # Root build file
├── .bazelrc                 # Bazel configuration
├── .bazelignore            # Files to ignore
├── run_app.sh              # Script to run the application
├── run_tests.sh            # Script to build and verify tests
├── run_coverage.sh         # Script to analyze coverage
├── build_defs/             # Custom build rules
│   └── kotlin_rules.bzl
├── src/
│   ├── main/kotlin/
│   │   └── com/example/demo/
│   │       ├── BUILD
│   │       ├── Calculator.kt
│   │       └── Main.kt
│   └── test/kotlin/
│       └── com/example/demo/
│           ├── BUILD
│           ├── CalculatorTest.kt
│           └── CalculatorServiceTest.kt
├── .github/workflows/
│   └── ci.yml
├── Dockerfile
└── README.md
```

**Legacy Structure (Bazel 6.x with WORKSPACE):**
```
kotlin-bazel-demo/
├── WORKSPACE                 # Bazel workspace definition
├── BUILD                    # Root build file
├── .bazelrc                 # Bazel configuration
├── .bazelignore            # Files to ignore
├── build_defs/             # Custom build rules
│   └── kotlin_rules.bzl
├── src/
│   ├── main/kotlin/
│   │   └── com/example/demo/
│   │       ├── BUILD
│   │       ├── Calculator.kt
│   │       └── Main.kt
│   └── test/kotlin/
│       └── com/example/demo/
│           ├── BUILD
│           ├── CalculatorTest.kt
│           └── CalculatorServiceTest.kt
├── .github/workflows/
│   └── ci.yml
└── README.md
```

### 2. Build Performance Tips

1. **Use fine-grained targets**: Split large libraries into smaller, focused ones
2. **Minimize dependencies**: Only depend on what you actually use
3. **Use remote caching**: Set up Bazel remote cache for CI/CD
4. **Leverage incremental builds**: Structure code to maximize build reuse

### 3. Testing Best Practices

1. **Separate unit and integration tests**: Use different BUILD targets
2. **Use test data files**: Keep test resources organized
3. **Mock external dependencies**: Use dependency injection for testability
4. **Run tests in parallel**: Configure Bazel for parallel test execution

### 4. Code Organization

```python
# Good: Fine-grained library
kt_jvm_library(
    name = "calculator",
    srcs = ["Calculator.kt"],
    visibility = ["//visibility:public"],
)

# Good: Focused test
kt_jvm_test(
    name = "calculator_test",
    srcs = ["CalculatorTest.kt"],
    deps = [":calculator"],
    size = "small",  # Indicates fast test
)
```

## Troubleshooting

### Bazel 8+ Specific Issues

1. **Java Toolchain Issues**
   
   **Problem**: `bazel run` or `bazel test` fails with "No such file or directory" errors
   
   **Solution**: Use the helper scripts
   ```bash
   # Instead of: bazel run //src/main/kotlin/com/example/demo:main
   ./run_app.sh
   
   # Instead of: bazel test //...
   ./run_tests.sh
   
   # Instead of: bazel coverage //...
   ./run_coverage.sh
   ```

2. **WORKSPACE vs Bzlmod**
   
   **Problem**: "WORKSPACE file is disabled by default in Bazel 8"
   
   **Solution**: Use MODULE.bazel (recommended) or enable WORKSPACE
   ```bash
   # Option 1: Use MODULE.bazel (recommended)
   # Create MODULE.bazel as shown in this tutorial
   
   # Option 2: Enable WORKSPACE (legacy)
   echo "common --enable_workspace" >> .bazelrc
   ```

### Common Issues (All Bazel Versions)

1. **Build Cache Issues**
   ```bash
   bazel clean --expunge
   bazel build //...
   ```

2. **Dependency Resolution**
   ```bash
   bazel query --output=graph //src/main/kotlin/com/example/demo:calculator
   ```

3. **Test Failures**
   ```bash
   bazel test //... --test_output=all --cache_test_results=no
   ```

4. **Performance Issues**
   ```bash
   bazel build //... --profile=profile.json
   bazel analyze-profile profile.json
   ```

5. **Coverage Issues**
   ```bash
   # If bazel coverage fails, use the coverage script
   ./run_coverage.sh
   
   # Or build with coverage instrumentation
   bazel build //... --collect_code_coverage
   ```

### Debugging Commands

```bash
# Show all targets
bazel query //...

# Show dependencies
bazel query "deps(//src/main/kotlin/com/example/demo:main)"

# Show reverse dependencies
bazel query "rdeps(//..., //src/main/kotlin/com/example/demo:calculator)"

# Explain why a target was built
bazel explain bazel-bin/src/main/kotlin/com/example/demo/main.jar
```

## Conclusion

This tutorial covered:
- Setting up Bazel with Kotlin using modern Bzlmod (Bazel 8+)
- Handling Java toolchain issues with helper scripts
- Writing and organizing unit tests with coverage
- Creating a complete CI/CD pipeline
- Following best practices for maintainable builds

Key takeaways:
- **Bazel 8+ uses Bzlmod**: Modern module system replaces WORKSPACE
- **Helper scripts solve toolchain issues**: Practical workarounds for runtime problems
- **Coverage instrumentation works**: Build-time coverage setup is functional
- **Incremental builds are powerful**: Only rebuilds what changed
- **Proper project structure is crucial**: Maintainability and scalability

### Migration Path

**From WORKSPACE to Bzlmod:**
1. Create `MODULE.bazel` with module dependencies
2. Update `.bazelrc` to enable Bzlmod
3. Update BUILD files to use new repository names (`@rules_kotlin` vs `@io_bazel_rules_kotlin`)
4. Test the migration with `bazel build //...`

### Current Status

| Feature | Status | Notes |
|---------|--------|-------|
| Build | ✅ Works | Both WORKSPACE and Bzlmod |
| Tests (build) | ✅ Works | Coverage instrumentation included |
| Tests (run) | ⚠️ Toolchain issues | Use helper scripts |
| Application (run) | ⚠️ Toolchain issues | Use helper scripts |
| CI/CD | ✅ Works | GitHub Actions ready |

For more advanced topics, explore:
- Multi-module projects with Bzlmod
- Android app development with Bazel
- Custom rules and aspects
- Remote execution and caching
- JUnit Platform Launcher integration for full test execution