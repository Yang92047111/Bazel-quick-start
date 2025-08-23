# Kotlin + Bazel Tutorial: Production-Ready Setup

A comprehensive guide for building modern Kotlin applications with Bazel, featuring testing, CI/CD, and engineering best practices.

**Repository:** https://github.com/Yang92047111/Bazel-quick-start

## Table of Contents

1. [Quick Start](#quick-start)
2. [Prerequisites & Setup](#prerequisites--setup)
3. [Project Architecture](#project-architecture)
4. [Core Configuration](#core-configuration)
5. [Building & Testing](#building--testing)
6. [Development Workflow](#development-workflow)
7. [CI/CD Integration](#cicd-integration)
8. [Engineering Best Practices](#engineering-best-practices)
9. [Troubleshooting](#troubleshooting)

## Quick Start

```bash
# Clone and setup
git clone https://github.com/Yang92047111/Bazel-quick-start.git
cd Bazel-quick-start

# Build and run
make build && make run

# Test with coverage
make test && make coverage

# View all commands
make help
```

## Prerequisites & Setup

### Required Tools
- **Java 11+** (Java 21+ recommended)
- **Bazel 8.0+** with Bzlmod support
- **Git** for version control

### Installation

**macOS:**
```bash
brew install bazel
```

**Ubuntu/Debian:**
```bash
curl -fsSL https://bazel.build/bazel-release.pub.gpg | gpg --dearmor > bazel.gpg
sudo mv bazel.gpg /etc/apt/trusted.gpg.d/
echo "deb [arch=amd64] https://storage.googleapis.com/bazel-apt stable jdk1.8" | sudo tee /etc/apt/sources.list.d/bazel.list
sudo apt update && sudo apt install bazel
```

## Project Architecture

```
kotlin-bazel-demo/
├── MODULE.bazel                    # Bazel module definition
├── BUILD                           # Root build configuration
├── .bazelrc                        # Build settings
├── .bazelrc.user.template          # Personal config template
├── Makefile                        # Development commands
├── src/
│   ├── main/kotlin/com/example/demo/
│   │   ├── BUILD                   # Main code build rules
│   │   ├── Calculator.kt
│   │   └── Main.kt
│   └── test/kotlin/com/example/demo/
│       ├── BUILD                   # Test build rules
│       ├── CalculatorTest.kt
│       └── CalculatorServiceTest.kt
├── .github/workflows/ci.yml        # CI pipeline
└── README.md
```

## Core Configuration

### MODULE.bazel (Bzlmod Configuration)

```python
module(
    name = "kotlin_bazel_demo",
    version = "1.0.0",
    compatibility_level = 1,
)

# Core dependencies
bazel_dep(name = "rules_kotlin", version = "1.9.6")
bazel_dep(name = "rules_jvm_external", version = "6.3")
bazel_dep(name = "bazel_skylib", version = "1.7.1")

# Maven dependencies
maven = use_extension("@rules_jvm_external//:extensions.bzl", "maven")
maven.install(
    artifacts = [
        # Kotlin runtime
        "org.jetbrains.kotlin:kotlin-stdlib:1.9.24",
        "org.jetbrains.kotlin:kotlin-reflect:1.9.24",
        
        # Testing framework
        "org.junit.jupiter:junit-jupiter-api:5.10.2",
        "org.junit.jupiter:junit-jupiter-engine:5.10.2",
        "org.junit.platform:junit-platform-launcher:1.10.2",
        
        # Testing utilities
        "org.mockito:mockito-core:5.11.0",
        "org.mockito.kotlin:mockito-kotlin:5.3.1",
        "org.assertj:assertj-core:3.25.3",
    ],
    repositories = ["https://repo1.maven.org/maven2"],
    lock_file = "//:maven_install.json",
    fail_if_repin_required = True,
)
use_repo(maven, "maven")

# Kotlin compiler
kotlin = use_extension("@rules_kotlin//kotlin:extensions.bzl", "kt")
kotlin.compiler(version = "1.9.24")
use_repo(kotlin, "kotlin_compiler")
```

### .bazelrc (Build Configuration)

```
# Enable Bzlmod
common --enable_bzlmod

# Build optimizations
build --incompatible_strict_action_env
build --watchfs
build --jobs=auto

# Test configuration  
test --test_output=errors
test --test_summary=detailed

# Java toolchain
build --java_runtime_version=local_jdk
build --java_language_version=11

# CI configuration
build:ci --loading_phase_threads=1
build:ci --jobs=2
build:ci --test_output=all

# Coverage reporting
coverage --combined_report=lcov
coverage --coverage_report_generator=@bazel_tools//tools/test:coverage_report_generator

# Import personal settings
try-import %workspace%/.bazelrc.user
```

## Building & Testing

### Application Code Structure

**Calculator.kt:**
```kotlin
package com.example.demo

class Calculator {
    fun add(a: Int, b: Int): Int = a + b
    fun subtract(a: Int, b: Int): Int = a - b
    fun multiply(a: Int, b: Int): Int = a * b
    
    fun divide(a: Int, b: Int): Int {
        require(b != 0) { "Division by zero" }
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

### Build Rules Configuration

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

### Test Configuration

**CalculatorTest.kt:**
```kotlin
package com.example.demo

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.assertThrows

@DisplayName("Calculator Operations")
class CalculatorTest {
    private val calculator = Calculator()

    @Nested
    @DisplayName("Basic Operations")
    inner class BasicOperations {
        
        @Test
        @DisplayName("Addition of positive numbers")
        fun testAddPositive() {
            assertEquals(8, calculator.add(5, 3))
        }
        
        @Test
        @DisplayName("Division by zero throws exception")
        fun testDivideByZero() {
            assertThrows<IllegalArgumentException> {
                calculator.divide(5, 0)
            }
        }
    }
}
```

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

test_suite(
    name = "all_tests",
    tests = [":calculator_test"],
)
```

## Development Workflow

### Makefile Commands

```bash
# Essential commands
make build          # Build application
make run           # Build and run
make test          # Run tests with coverage
make clean         # Clean build artifacts

# Development helpers
make generate-lock  # Update Maven dependencies
make coverage      # Analyze test coverage
make all           # Build everything
make help          # Show all commands
```

### Personal Configuration

```bash
# Create personal config
cp .bazelrc.user.template .bazelrc.user

# Example .bazelrc.user content:
build:local --disk_cache=~/.cache/bazel-disk-cache
build:local --repository_cache=~/.cache/bazel-repo-cache
build:dev --config=local --jobs=auto --color=yes
```

### Dependency Management

1. **Add dependencies** to `MODULE.bazel` artifacts list
2. **Regenerate lock file**: `make generate-lock`
3. **Verify build**: `bazel build //... --config=ci`
4. **Commit changes** to both files

## CI/CD Integration

### GitHub Actions Pipeline

**.github/workflows/ci.yml:**
```yaml
name: CI Pipeline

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
    
    - name: Setup Java
      uses: actions/setup-java@v4
      with:
        java-version: '21'
        distribution: 'temurin'
    
    - name: Cache Bazel
      uses: actions/cache@v4
      with:
        path: ~/.cache/bazel
        key: ${{ runner.os }}-bazel-${{ hashFiles('.bazelversion', 'MODULE.bazel') }}
    
    - name: Build & Test
      run: |
        bazel build //... --config=ci
        bazel test //... --config=ci
        
    - name: Coverage Report
      run: bazel coverage //... --config=ci
```

### Pipeline Features
- **Automated builds** on every push/PR
- **Intelligent caching** for faster builds
- **Test coverage reporting**
- **Multi-platform support**

## Engineering Best Practices

### Code Organization
- **Fine-grained targets**: Small, focused build units
- **Clear dependencies**: Minimal coupling between components  
- **Standard structure**: Follow Java/Kotlin conventions
- **Comprehensive documentation**: Document complex configurations

### Build Performance
- **Incremental builds**: Only rebuild changed components
- **Remote caching**: Share build artifacts across team
- **Resource limits**: Configure appropriate CPU/memory usage
- **Parallel execution**: Leverage Bazel's parallelism

### Testing Strategy
- **Unit tests**: Test individual components in isolation
- **Integration tests**: Verify component interactions
- **Mocking**: Use Mockito for dependency isolation
- **Coverage goals**: Maintain high test coverage

### Quality Standards
- **Kotlin idioms**: Follow language conventions
- **Error handling**: Provide meaningful error messages
- **Immutable design**: Prefer immutable data structures
- **API documentation**: Use KDoc for public interfaces

## Troubleshooting

### Common Issues & Solutions

**Java Toolchain Problems (Bazel 8+):**
```bash
# Use Makefile instead of direct bazel commands
make run    # instead of bazel run
make test   # instead of bazel test
```

**Build Cache Issues:**
```bash
make clean && make build
```

**Dependency Conflicts:**
```bash
make generate-lock
bazel build //... --config=ci
```

**Performance Analysis:**
```bash
bazel build //... --profile=profile.json
bazel analyze-profile profile.json
```

### Debug Configuration
```bash
# Debug build with symbols
bazel build //... --config=debug --compilation_mode=dbg

# Verbose error reporting
bazel build //... --verbose_failures --sandbox_debug
```

### Getting Help
- [Bazel Documentation](https://bazel.build/docs)
- [Kotlin Rules for Bazel](https://github.com/bazelbuild/rules_kotlin)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Project Repository](https://github.com/Yang92047111/Bazel-quick-start)

## Next Steps

### Extending Functionality
1. **Additional features**: More calculator operations, validation
2. **Database integration**: Add JPA/Hibernate persistence
3. **REST API**: Implement web endpoints with Spring Boot
4. **Microservices**: Split into multiple services

### Production Readiness
1. **Structured logging**: Integrate Logback/SLF4J
2. **Monitoring**: Add Micrometer/Prometheus metrics
3. **Security**: Implement authentication/authorization
4. **Configuration management**: Externalize settings
5. **Containerization**: Docker and Kubernetes deployment

### Advanced Bazel Features
1. **Remote execution**: Distributed build execution
2. **Custom rules**: Domain-specific build logic
3. **Aspects**: Cross-cutting build concerns
4. **Toolchain definitions**: Custom compilation toolchains

---

This tutorial provides a production-ready foundation for Kotlin applications using Bazel's modern build system, complete with testing, CI/CD, and engineering best practices. 🚀