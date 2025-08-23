# Kotlin + Bazel Tutorial: From Zero to Production

A comprehensive guide to building modern Kotlin applications with Bazel, featuring testing, CI/CD, and best practices.

## Table of Contents

1. [Quick Start](#quick-start)
2. [Project Setup](#project-setup)
3. [Basic Kotlin with Bazel](#basic-kotlin-with-bazel)
4. [Testing Setup](#testing-setup)
5. [Development Workflow](#development-workflow)
6. [Advanced Configuration](#advanced-configuration)
7. [CI/CD Pipeline](#cicd-pipeline)
8. [Best Practices](#best-practices)
9. [Troubleshooting](#troubleshooting)

## Quick Start

Get up and running in 5 minutes:

```bash
# Clone and build
git clone <repository-url>
cd kotlin-bazel-demo

# Build everything
make build

# Run the application
make run

# Build and verify tests
make test

# Show all available commands
make help
```

## Project Setup

### Prerequisites

- **Java 11+** (Java 24+ recommended for best compatibility)
- **Bazel 8.0+** (uses modern Bzlmod module system)
- **Git** for version control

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

### Project Structure

```
kotlin-bazel-demo/
├── MODULE.bazel                    # Bazel module definition (Bzlmod)
├── BUILD                           # Root build file
├── Makefile                        # Development commands
├── .bazelrc                        # Bazel configuration
├── .bazelrc.user.template          # Personal config template
├── src/
│   ├── main/kotlin/com/example/demo/
│   │   ├── BUILD
│   │   ├── Calculator.kt
│   │   └── Main.kt
│   └── test/kotlin/com/example/demo/
│       ├── BUILD
│       ├── CalculatorTest.kt
│       └── CalculatorServiceTest.kt
├── .github/workflows/ci.yml        # GitHub Actions
└── README.md
```

## Basic Kotlin with Bazel

### 1. MODULE.bazel Configuration

The heart of modern Bazel projects using Bzlmod:

```python
module(
    name = "kotlin_bazel_demo",
    version = "1.0.0",
    compatibility_level = 1,
)

# Core Bazel rules
bazel_dep(name = "rules_kotlin", version = "1.9.6")
bazel_dep(name = "rules_jvm_external", version = "6.3")
bazel_dep(name = "bazel_skylib", version = "1.7.1")

# Maven dependencies
maven = use_extension("@rules_jvm_external//:extensions.bzl", "maven")
maven.install(
    artifacts = [
        # Kotlin standard libraries
        "org.jetbrains.kotlin:kotlin-stdlib:1.9.24",
        "org.jetbrains.kotlin:kotlin-reflect:1.9.24",

        # Testing framework
        "org.junit.jupiter:junit-jupiter-api:5.10.2",
        "org.junit.jupiter:junit-jupiter-engine:5.10.2",
        "org.junit.platform:junit-platform-launcher:1.10.2",

        # Mocking and testing utilities
        "org.mockito:mockito-core:5.11.0",
        "org.mockito.kotlin:mockito-kotlin:5.3.1",
        "org.assertj:assertj-core:3.25.3",
    ],
    repositories = [
        "https://repo1.maven.org/maven2",
        "https://maven.google.com",
    ],
    # Lock file for reproducible builds
    lock_file = "//:maven_install.json",
    fail_if_repin_required = True,
)
use_repo(maven, "maven")

# Kotlin compiler configuration
kotlin = use_extension("@rules_kotlin//kotlin:extensions.bzl", "kt")
kotlin.compiler(version = "1.9.24")
use_repo(kotlin, "kotlin_compiler")
```

### 2. .bazelrc Configuration

Essential build optimizations:

```
# Enable Bzlmod for Bazel 8+
common --enable_bzlmod

# Build optimizations
build --incompatible_strict_action_env
build --watchfs
build --jobs=auto

# Test configuration
test --test_output=errors
test --test_summary=detailed

# Coverage configuration
coverage --combined_report=lcov
coverage --coverage_report_generator=@bazel_tools//tools/test:coverage_report_generator

# Java configuration
build --java_runtime_version=local_jdk
build --java_language_version=11

# CI optimizations
build:ci --loading_phase_threads=1
build:ci --jobs=2
build:ci --test_output=all

# Personal configuration
try-import %workspace%/.bazelrc.user
```

### 3. Create Your First Kotlin Code

**Calculator.kt:**

```kotlin
package com.example.demo

class Calculator {
    fun add(a: Int, b: Int): Int = a + b
    fun subtract(a: Int, b: Int): Int = a - b
    fun multiply(a: Int, b: Int): Int = a * b

    fun divide(a: Int, b: Int): Int {
        if (b == 0) throw IllegalArgumentException("Division by zero")
        return a / b
    }
}
```

**Main.kt:**

```kotlin
package com.example.demo

fun main(args: Array<String>) {
    val calculator = Calculator()

    println("Bazel + Kotlin Demo")
    println("==================")

    println("5 + 3 = ${calculator.add(5, 3)}")
    println("5 - 3 = ${calculator.subtract(5, 3)}")
    println("5 * 3 = ${calculator.multiply(5, 3)}")
    println("15 / 3 = ${calculator.divide(15, 3)}")

    if (args.isNotEmpty()) {
        println("Arguments: ${args.joinToString(", ")}")
    }
}
```

### 4. BUILD File Configuration

**src/main/kotlin/com/example/demo/BUILD:**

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
    jvm_flags = [
        "-Xms256m",
        "-Xmx1g",
        "-XX:+UseG1GC",
    ],
)
```

### 5. Build and Run

```bash
# Build the application
make build

# Run the application
make run

# Run with arguments
make run ARGS="arg1 arg2"
```

## Testing Setup

### 1. Create Comprehensive Tests

**CalculatorTest.kt:**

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
        @DisplayName("Should handle division by zero")
        fun testDivideByZero() {
            assertThrows<IllegalArgumentException> {
                calculator.divide(5, 0)
            }
        }
    }
}
```

**CalculatorServiceTest.kt (with Mocking):**

```kotlin
package com.example.demo

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach
import org.mockito.kotlin.*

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

### 2. Test BUILD Configuration

**src/test/kotlin/com/example/demo/BUILD:**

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
        "@maven//:org_junit_platform_junit_platform_launcher",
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
        "@maven//:org_junit_platform_junit_platform_launcher",
        "@maven//:org_mockito_mockito_core",
        "@maven//:org_mockito_kotlin_mockito_kotlin",
        "@maven//:org_assertj_assertj_core",
    ],
)

test_suite(
    name = "all_tests",
    tests = [
        ":calculator_test",
        ":calculator_service_test",
    ],
)
```

### 3. Run Tests

```bash
# Build and verify tests
make test

# Analyze coverage setup
make coverage

# Manual test building (Bazel 8+ may have execution issues)
bazel build //src/test/kotlin/com/example/demo:all_tests --collect_code_coverage
```

## Development Workflow

### Using the Makefile (Recommended)

The project includes a comprehensive Makefile for convenient development:

```bash
# Show all available commands
make help

# Build commands
make build          # Build the application
make test           # Build tests with coverage instrumentation
make coverage       # Analyze coverage setup

# Run commands
make run            # Build and run the application
make run ARGS='...' # Run with arguments

# Maintenance commands
make clean          # Clean Bazel outputs
make generate-lock  # Generate Maven dependency lock file
make all            # Build everything (app + tests)
```

### Personal Configuration

Create your personal Bazel configuration:

```bash
# Copy the template
cp .bazelrc.user.template .bazelrc.user

# Edit for your preferences
vim .bazelrc.user
```

Example `.bazelrc.user`:

```
# Personal development configuration
build:local --disk_cache=~/.cache/bazel-disk-cache
build:local --repository_cache=~/.cache/bazel-repo-cache

# Faster builds for development
build:dev --config=local --jobs=auto --color=yes

# Resource limits for my machine
build --local_cpu_resources=6
build --local_ram_resources=16384
```

### Dependency Management

**Adding New Dependencies:**

1. Edit `MODULE.bazel` and add to the `artifacts` list
2. Regenerate the lock file: `make generate-lock`
3. Verify the build: `bazel build //... --config=ci`
4. Commit both files

**Example:**

```python
maven.install(
    artifacts = [
        # ... existing artifacts ...
        "com.fasterxml.jackson.core:jackson-core:2.17.1",
        "com.fasterxml.jackson.module:jackson-module-kotlin:2.17.1",
    ],
    # ... rest of configuration ...
)
```

## Advanced Configuration

### Build Configurations

The `.bazelrc` file includes several build configurations:

```bash
# CI/CD optimized build
bazel build //... --config=ci

# Debug build with symbols
bazel build //... --config=debug

# Optimized release build
bazel build //... --config=release

# Local development with caching
bazel build //... --config=local
```

### Custom Build Rules

For complex projects, create custom build macros in `build_defs/kotlin_rules.bzl`:

```python
def kt_junit5_test(name, srcs, test_class, deps = [], **kwargs):
    """Simplified JUnit 5 test creation."""
    native.kt_jvm_test(
        name = name,
        srcs = srcs,
        test_class = test_class,
        deps = deps + [
            "@maven//:org_junit_jupiter_junit_jupiter_api",
            "@maven//:org_junit_jupiter_junit_jupiter_engine",
            "@maven//:org_junit_platform_junit_platform_launcher",
        ],
        **kwargs
    )
```

### Coverage Configuration

The project includes comprehensive coverage setup:

```bash
# Build with coverage instrumentation
make coverage

# Manual coverage build
bazel build //... --collect_code_coverage
```

## CI/CD Pipeline

### GitHub Actions Configuration

**.github/workflows/ci.yml:**

```yaml
name: CI

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  test:
    runs-on: ubuntu-latest

    steps:
      - uses: actions/checkout@v4

      - name: Set up Java
        uses: actions/setup-java@v4
        with:
          java-version: "21"
          distribution: "temurin"

      - name: Cache Bazel
        uses: actions/cache@v4
        with:
          path: |
            ~/.cache/bazel
          key: ${{ runner.os }}-bazel-${{ hashFiles('.bazelversion', '.bazelrc', 'MODULE.bazel') }}

      - name: Build
        run: bazel build //... --config=ci

      - name: Test
        run: bazel test //... --config=ci

      - name: Coverage
        run: bazel coverage //... --config=ci
```

### Pipeline Features

- **Automated Testing**: Runs on every push and pull request
- **Bazel Caching**: Speeds up builds with intelligent caching
- **Multi-platform Support**: Configurable for different operating systems
- **Coverage Reporting**: Generates coverage reports
- **Artifact Generation**: Builds release artifacts

## Best Practices

### Project Organization

- **Fine-grained Targets**: Create small, focused build targets
- **Clear Dependencies**: Minimize dependencies between targets
- **Consistent Structure**: Follow standard Java/Kotlin package conventions
- **Documentation**: Document custom build rules and complex configurations

### Performance Optimization

- **Incremental Builds**: Bazel only rebuilds what changed
- **Remote Caching**: Use remote cache for team builds
- **Resource Management**: Configure CPU and memory limits appropriately
- **Parallel Execution**: Leverage Bazel's parallel build capabilities

### Testing Strategy

- **Comprehensive Coverage**: Test both positive and negative cases
- **Test Organization**: Use nested test classes for better structure
- **Mocking**: Use Mockito for dependency isolation
- **Integration Tests**: Test complete workflows end-to-end

### Code Quality

- **Kotlin Conventions**: Follow official Kotlin coding standards
- **Documentation**: Use KDoc for public APIs
- **Error Handling**: Provide meaningful error messages
- **Immutability**: Prefer immutable data structures

## Troubleshooting

### Common Issues

**Java Toolchain Issues (Bazel 8+):**

```bash
# Use Makefile commands instead of bazel run/test
make run
make test

# Or use helper scripts
./run_app.sh
./run_tests.sh
```

**Build Cache Issues:**

```bash
make clean
make build
```

**Dependency Problems:**

```bash
make generate-lock
bazel build //... --config=ci
```

**Performance Issues:**

```bash
# Profile the build
bazel build //... --profile=profile.json
bazel analyze-profile profile.json
```

### Debug Configuration

Enable debug mode for troubleshooting:

```bash
# Debug build with symbols
bazel build //... --config=debug

# Verbose output
bazel build //... --verbose_failures --sandbox_debug
```

### Getting Help

- **Bazel Documentation**: https://bazel.build/docs
- **Kotlin Rules**: https://github.com/bazelbuild/rules_kotlin
- **JUnit 5 Guide**: https://junit.org/junit5/docs/current/user-guide/
- **Project Issues**: Check GitHub issues for common problems

## Next Steps

### Extending the Project

1. **Add More Features**: Implement additional calculator operations
2. **Database Integration**: Add persistence with JPA/Hibernate
3. **Web API**: Create REST endpoints with Spring Boot
4. **Microservices**: Split into multiple services
5. **Android Support**: Add Android targets with rules_android

### Production Readiness

1. **Logging**: Add structured logging with Logback
2. **Monitoring**: Integrate with Micrometer/Prometheus
3. **Security**: Add authentication and authorization
4. **Configuration**: Externalize configuration management
5. **Deployment**: Set up Docker and Kubernetes deployment

### Advanced Bazel Features

1. **Remote Execution**: Set up remote build execution
2. **Custom Rules**: Create domain-specific build rules
3. **Aspects**: Implement cross-cutting concerns
4. **Platforms**: Support multiple target platforms
5. **Toolchains**: Create custom toolchain definitions

## Conclusion

This tutorial demonstrates a complete, production-ready Kotlin + Bazel setup with:

- ✅ Modern Bzlmod configuration
- ✅ Comprehensive testing with JUnit 5 and Mockito
- ✅ Coverage instrumentation with JaCoCo
- ✅ CI/CD pipeline with GitHub Actions
- ✅ Development tools and helper scripts
- ✅ Best practices and troubleshooting guides

The project serves as a solid foundation for building scalable Kotlin applications with Bazel's powerful build system.

Happy coding! 🚀
