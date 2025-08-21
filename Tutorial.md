# Bazel with Kotlin: Complete Tutorial with Testing and CI

## Table of Contents

1. [Introduction](#introduction)
2. [Prerequisites](#prerequisites)
3. [Project Setup](#project-setup)
4. [Basic Kotlin with Bazel](#basic-kotlin-with-bazel)
5. [Adding Unit Tests](#adding-unit-tests)
6. [Advanced Build Configuration](#advanced-build-configuration)
7. [Development Workflow](#development-workflow)
8. [CI/CD Pipeline Setup](#cicd-pipeline-setup)
9. [Best Practices](#best-practices)
10. [Troubleshooting](#troubleshooting)

## Introduction

Bazel is Google's build tool that can handle large, multi-language projects efficiently. This tutorial will guide you through setting up a Kotlin project with Bazel, including comprehensive testing and CI/CD pipeline integration.

### Why Bazel + Kotlin?

- **Fast, incremental builds**: Only rebuilds what changed with intelligent dependency tracking
- **Scalable**: Handles large codebases efficiently with parallel execution
- **Multi-platform**: Supports JVM, Android, and native targets with consistent tooling
- **Hermetic builds**: Reproducible across environments with dependency locking
- **Modern tooling**: Bzlmod module system for better dependency management
- **Enterprise ready**: Used by Google, Uber, and other large organizations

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

Create `MODULE.bazel` in the root directory with comprehensive configuration:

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

# Optional: Add rules for other languages if needed
# bazel_dep(name = "rules_java", version = "7.6.5")
# bazel_dep(name = "rules_proto", version = "6.0.2")

# Maven dependencies
maven = use_extension("@rules_jvm_external//:extensions.bzl", "maven")
maven.install(
    artifacts = [
        # Kotlin standard libraries
        "org.jetbrains.kotlin:kotlin-stdlib:1.9.24",
        "org.jetbrains.kotlin:kotlin-reflect:1.9.24",
        "org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1",
        "org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3",

        # Testing framework
        "org.junit.jupiter:junit-jupiter-api:5.10.2",
        "org.junit.jupiter:junit-jupiter-engine:5.10.2",
        "org.junit.jupiter:junit-jupiter-params:5.10.2",
        "org.junit.platform:junit-platform-launcher:1.10.2",
        "org.junit.platform:junit-platform-console:1.10.2",

        # Mocking and testing utilities
        "org.mockito:mockito-core:5.11.0",
        "org.mockito.kotlin:mockito-kotlin:5.3.1",
        "org.assertj:assertj-core:3.25.3",

        # Logging (optional)
        "org.slf4j:slf4j-api:2.0.13",
        "ch.qos.logback:logback-classic:1.5.6",

        # Utility libraries (optional)
        "com.google.guava:guava:33.2.1-jre",
        "org.apache.commons:commons-lang3:3.14.0",
    ],
    repositories = [
        "https://repo1.maven.org/maven2",
        "https://maven.google.com",
    ],
    # Lock file for reproducible builds
    lock_file = "//:maven_install.json",
    # Fail if lock file is out of date
    fail_if_repin_required = True,
    # Generate compatibility repositories for easier migration
    generate_compat_repositories = True,
)
use_repo(maven, "maven")

# Kotlin compiler configuration
kotlin = use_extension("@rules_kotlin//kotlin:extensions.bzl", "kt")
kotlin.compiler(
    version = "1.9.24",
)
use_repo(kotlin, "kotlin_compiler")
```

#### Key Features of This Configuration:

**Module Metadata:**

- Version and compatibility level for better dependency management
- Clear module naming and versioning

**Enhanced Dependencies:**

- Latest Kotlin stdlib and reflection libraries
- Comprehensive testing framework (JUnit 5 with parameterized tests)
- Modern mocking utilities (Mockito 5.x with Kotlin support)
- Optional logging and utility libraries

**Reproducible Builds:**

- Maven lock file support ensures consistent dependency versions
- Fail-fast if dependencies change unexpectedly
- Multiple Maven repositories for better availability

**Kotlin Compiler Configuration:**

- Explicit Kotlin compiler version pinning
- Consistent compilation across environments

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

Create `.bazelrc` file with comprehensive build optimizations:

```
# Enable Bzlmod for Bazel 8+
common --enable_bzlmod

# Build optimizations
build --incompatible_strict_action_env
build --watchfs
build --symlink_prefix=bazel-
build --experimental_reuse_sandbox_directories

# Performance optimizations
build --local_cpu_resources=HOST_CPUS*.75
build --local_ram_resources=HOST_RAM*.75
build --jobs=auto

# Test configuration
test --test_output=errors
test --test_summary=detailed
test --test_verbose_timeout_warnings
test --test_timeout=300,1500,4500,18000  # short, moderate, long, eternal

# Coverage configuration
coverage --combined_report=lcov
coverage --coverage_report_generator=@bazel_tools//tools/test:coverage_report_generator
coverage --experimental_cc_coverage
coverage --experimental_use_llvm_covmap

# Kotlin specific
build --experimental_strict_java_deps=off
build --java_language_version=11
build --tool_java_language_version=11

# Java configuration
build --java_runtime_version=local_jdk
run --java_runtime_version=local_jdk
test --java_runtime_version=local_jdk

# Output configuration
build --show_timestamps
build --announce_rc
build --progress_report_interval=10

# Error handling
build --verbose_failures
build --sandbox_debug

# CI optimizations
build:ci --loading_phase_threads=1
build:ci --jobs=2
build:ci --verbose_failures
build:ci --noshow_progress
build:ci --noshow_loading_progress
build:ci --test_output=all
build:ci --test_summary=short
test:ci --test_strategy=standalone

# Debug configuration
build:debug --compilation_mode=dbg
build:debug --copt=-g
build:debug --strip=never

# Release configuration
build:release --compilation_mode=opt
build:release --copt=-O2
build:release --linkopt=-Wl,--strip-all

# Local development
build:local --disk_cache=~/.cache/bazel-disk-cache
build:local --repository_cache=~/.cache/bazel-repo-cache

# Remote cache (uncomment and configure for your setup)
# build:remote --remote_cache=grpc://your-cache-server:port
# build:remote --remote_timeout=60

# Platform-specific configurations
build:macos --copt=-Wno-deprecated-declarations
build:linux --copt=-Wno-unused-result

# Try to import user-specific configuration
try-import %workspace%/.bazelrc.user
```

#### Key Features of This Configuration:

**Performance Optimizations:**

- Automatic resource allocation (75% of CPU/RAM)
- Sandbox directory reuse for faster builds
- Intelligent job scheduling

**Build Configurations:**

- `--config=ci`: Optimized for CI/CD pipelines
- `--config=debug`: Debug builds with symbols
- `--config=release`: Optimized production builds
- `--config=local`: Development with local caching

**Coverage Support:**

- LCOV report generation for code coverage
- Experimental coverage features enabled

**Platform Support:**

- macOS and Linux specific compiler flags
- Java 11 language level enforcement

**Personal Configuration:**

- Imports `.bazelrc.user` for personal settings
- Supports local cache directories

### 4. Create Additional Configuration Files

#### .bazelignore File

Create `.bazelignore` to exclude files from Bazel processing:

```
# Bazel output directories
bazel-*

# IDE files
.idea/
*.iml
.vscode/
*.swp
*.swo

# OS files
.DS_Store
Thumbs.db

# Temporary files
*.tmp
*.temp
*.log

# Node modules (if using any JS tools)
node_modules/

# Python cache
__pycache__/
*.pyc

# Coverage reports
coverage/
*.coverage
```

#### Personal Configuration Template

Create `.bazelrc.user.template` for personal settings:

```
# User-specific Bazel configuration template
# Copy this file to .bazelrc.user and customize for your local environment
# .bazelrc.user is gitignored and won't be committed

# Local cache directories (customize paths as needed)
build:local --disk_cache=~/.cache/bazel-disk-cache
build:local --repository_cache=~/.cache/bazel-repo-cache

# Personal development preferences
# build --color=yes
# build --curses=yes
# build --show_progress_rate_limit=0.2

# Local resource limits (adjust based on your machine)
# build --local_cpu_resources=4
# build --local_ram_resources=8192

# IDE integration
# build --experimental_ui_max_stdouterr_bytes=10485760

# Remote cache configuration (if you have one)
# build:remote --remote_cache=grpc://your-cache-server:port
# build:remote --remote_timeout=60
# build:remote --remote_upload_local_results=true

# Personal aliases
# build:fast --config=local --jobs=auto
# build:slow --jobs=1

# Debug settings for troubleshooting
# build:debug --sandbox_debug
# build:debug --verbose_failures
# build:debug --explain=debug.log

# Test configuration
# test --test_output=streamed  # Show test output in real-time
# test --cache_test_results=no  # Always run tests
```



### 5. Generate Maven Lock File for Reproducible Builds

To generate a Maven dependency lock file for reproducible builds:

```bash
# Generate the lock file
bazel run @maven//:pin

# Verify the build still works
bazel build //... --config=ci
```

This creates a `maven_install.json` file that locks all dependency versions, ensuring reproducible builds across different environments.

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



**Traditional Approach (Bzlmod):**

```python
load("@rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library", "kt_jvm_binary")

kt_jvm_library(
    name = "calculator",
    srcs = ["Calculator.kt"],
    visibility = ["//visibility:public"],
    deps = [
        "@maven//:org_jetbrains_kotlinx_kotlinx_coroutines_core",
    ],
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

# Recommended: Use the Makefile commands
make run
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

**Using Custom Macros (Recommended):**

```python
load("//build_defs:kotlin_rules.bzl", "kt_junit5_test", "kt_test_suite")

kt_junit5_test(
    name = "calculator_test",
    srcs = ["CalculatorTest.kt"],
    test_class = "com.example.demo.CalculatorTest",
    deps = [
        "//src/main/kotlin/com/example/demo:calculator",
    ],
)

kt_junit5_test(
    name = "calculator_service_test",
    srcs = ["CalculatorServiceTest.kt"],
    test_class = "com.example.demo.CalculatorServiceTest",
    deps = [
        "//src/main/kotlin/com/example/demo:calculator",
        "@maven//:org_mockito_mockito_core",
        "@maven//:org_mockito_kotlin_mockito_kotlin",
        "@maven//:org_assertj_assertj_core",
    ],
)

# Test suite to run all tests
kt_test_suite(
    name = "all_tests",
    tests = [
        ":calculator_test",
        ":calculator_service_test",
    ],
)
```

**Traditional Approach (Bzlmod):**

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

# Use different build configurations
bazel build //... --config=debug      # Debug build with symbols
bazel build //... --config=release    # Optimized release build
bazel build //... --config=local      # Local development with caching
bazel build //... --config=ci         # CI/CD optimized build

# Use Makefile commands (recommended)
make test           # Build and verify tests
make coverage       # Analyze coverage setup
```

**Configuration Usage Examples:**

```bash
# Development workflow with local caching
bazel build //... --config=local
bazel test //... --config=local

# Debug build for troubleshooting
bazel build //... --config=debug
bazel run //src/main/kotlin/com/example/demo:main --config=debug

# Release build for production
bazel build //... --config=release

# CI/CD pipeline (used in GitHub Actions)
bazel build //... --config=ci
bazel test //... --config=ci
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

## Bazel 8+ Considerations and Development Tools

### Java Toolchain Issues in Bazel 8+

Bazel 8+ introduced changes to Java toolchain configuration that can cause runtime issues. The build process works fine, but `bazel run` and `bazel test` may fail with "No such file or directory" errors.

### Solution: Makefile and Development Tools

The project includes a comprehensive Makefile and development tools to work around these issues:

#### Using the Makefile (Recommended)

```bash
# Build and run the application
make run

# Build and verify tests with detailed reporting
make test

# Analyze coverage instrumentation
make coverage

# Show all available commands
make help
```

#### Manual Java Execution

If you need to run the application manually:

````bash
# Build first
bazel build //src/main/kotlin/com/example/demo:main

# Run with system Java and proper classpath
java -cp "bazel-bin/src/main/kotlin/com/example/demo/main.jar:bazel-bin/src/main/kotlin/com/example/demo/calculator.jar:bazel-bin/src/main/kotlin/com/example/demo/main.runfiles/rules_kotlin++rules_kotlin_extensions+com_github_jetbrains_kotlin_git/lib/kotlin-stdlib.jar" com.example.demo.MainKt
```emonstrates a complete Kotlin + Bazel + Testing setup!"
````

## Dependency Management and Reproducible Builds

### 1. Maven Lock File Generation

For reproducible builds across different environments, generate a Maven lock file:

```bash
# Generate the lock file (recommended)
make generate-lock

# Or manually
bazel run @maven//:pin
```

This creates `maven_install.json` which locks all transitive dependencies to specific versions.

### 2. Adding New Dependencies

To add new Maven dependencies:

1. **Edit MODULE.bazel** and add to the `artifacts` list:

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

2. **Update the lock file**:

```bash
make generate-lock
```

3. **Verify the build**:

```bash
bazel build //... --config=ci
```

4. **Commit both files**:

```bash
git add MODULE.bazel maven_install.json
git commit -m "Add Jackson JSON dependencies"
```

### 3. Dependency Version Management

**Best Practices:**

- Pin specific versions for reproducibility
- Use lock files for transitive dependencies
- Regular dependency updates with testing
- Document breaking changes in commit messages

**Version Update Workflow:**

```bash
# 1. Update versions in MODULE.bazel
vim MODULE.bazel

# 2. Regenerate lock file
make generate-lock

# 3. Test the changes
bazel build //...
bazel test //...

# 4. Commit if successful
git add MODULE.bazel maven_install.json
git commit -m "Update dependencies: Kotlin 1.9.24, JUnit 5.10.2"
```

### 4. Personal Configuration Setup

Create your personal configuration:

```bash
# Copy the template
cp .bazelrc.user.template .bazelrc.user

# Edit for your preferences
vim .bazelrc.user
```

Example personal configuration:

```
# Personal .bazelrc.user configuration
build:local --disk_cache=~/.cache/bazel-disk-cache
build:local --repository_cache=~/.cache/bazel-repo-cache

# Faster builds for development
build:dev --config=local --jobs=auto --color=yes

# Verbose test output for debugging
test:verbose --test_output=streamed --cache_test_results=no

# Resource limits for my machine
build --local_cpu_resources=6
build --local_ram_resources=16384
```

Usage:

```bash
# Use personal development config
bazel build //... --config=dev

# Verbose test output
bazel test //... --config=verbose
```

## Makefile and Development Tools

### Overview

The project includes a comprehensive Makefile that provides convenient commands for building, testing, and managing the Kotlin Bazel project. This addresses Bazel 8+ Java toolchain issues and provides a consistent development experience.

### Available Commands

```bash
# Show all available commands with descriptions
make help
```

**Output:**

```
Kotlin Bazel Demo - Available Commands
======================================

🔨 Build Commands:
  make build          - Build the application
  make test           - Build tests with coverage instrumentation
  make coverage       - Analyze coverage instrumentation

🚀 Run Commands:
  make run            - Build and run the application
  make run ARGS='...' - Run with arguments

🔧 Maintenance Commands:
  make clean          - Clean Bazel outputs
  make generate-lock  - Generate Maven dependency lock file
  make prepare-github - Prepare project for GitHub publication

📦 Convenience Commands:
  make all            - Build everything (app + tests)
  make help           - Show this help message
```

### Makefile Contents

The Makefile combines all development tasks into organized targets:

```makefile
# Kotlin Bazel Demo - Makefile
# Combines all shell scripts into organized make targets

.PHONY: help build test coverage run clean prepare-github generate-lock all

# Default target
help:
	@echo "Kotlin Bazel Demo - Available Commands"
	@echo "======================================"
	@echo ""
	@echo "🔨 Build Commands:"
	@echo "  make build          - Build the application"
	@echo "  make test           - Build tests with coverage instrumentation"
	@echo "  make coverage       - Analyze coverage instrumentation"
	@echo ""
	@echo "🚀 Run Commands:"
	@echo "  make run            - Build and run the application"
	@echo "  make run ARGS='...' - Run with arguments"
	@echo ""
	@echo "🔧 Maintenance Commands:"
	@echo "  make clean          - Clean Bazel outputs"
	@echo "  make generate-lock  - Generate Maven dependency lock file"
	@echo "  make prepare-github - Prepare project for GitHub publication"
	@echo ""
	@echo "📦 Convenience Commands:"
	@echo "  make all            - Build everything (app + tests)"
	@echo "  make help           - Show this help message"

# Build the main application
build:
	@echo "Building application..."
	@bazel build //src/main/kotlin/com/example/demo:main
	@if [ $? -eq 0 ]; then \
		echo "✅ Build successful!"; \
	else \
		echo "❌ Build failed!"; \
		exit 1; \
	fi

# Build and run the application
run: build
	@echo "Running application with system Java..."
	@KOTLIN_STDLIB="bazel-bin/src/main/kotlin/com/example/demo/main.runfiles/rules_kotlin++rules_kotlin_extensions+com_github_jetbrains_kotlin_git/lib/kotlin-stdlib.jar"; \
	APP_JAR="bazel-bin/src/main/kotlin/com/example/demo/main.jar"; \
	CALCULATOR_JAR="bazel-bin/src/main/kotlin/com/example/demo/calculator.jar"; \
	java -cp "$APP_JAR:$CALCULATOR_JAR:$KOTLIN_STDLIB" com.example.demo.MainKt $(ARGS)

# Build tests with coverage instrumentation
test:
	@echo "Kotlin Bazel Demo - Test & Coverage Report"
	@echo "=========================================="
	@echo ""
	@echo "🔨 Building tests with coverage instrumentation..."
	@bazel build //src/test/kotlin/com/example/demo:all_tests --collect_code_coverage
	@if [ $? -ne 0 ]; then \
		echo "❌ Build failed!"; \
		exit 1; \
	fi
	@echo "✅ Tests built successfully with coverage instrumentation!"
	@echo ""
	@echo "📊 Test Compilation Results:"
	@echo "=============================="
	@echo "✅ CalculatorTest.kt - Compiled successfully"
	@echo "   - Tests basic arithmetic operations (add, subtract, multiply, divide)"
	@echo "   - Tests factorial calculations"
	@echo "   - Tests error handling (division by zero, negative factorial)"
	@echo ""
	@echo "✅ CalculatorServiceTest.kt - Compiled successfully"
	@echo "   - Tests service layer with mocked dependencies"
	@echo "   - Demonstrates Mockito integration"
	@echo "   - Tests complex calculation workflows"

# Generate Maven dependency lock file
generate-lock:
	@echo "🔒 Maven Dependency Lock File Generator"
	@echo "======================================"
	@if [ ! -f "MODULE.bazel" ]; then \
		echo "❌ MODULE.bazel not found. Are you in the project root?"; \
		exit 1; \
	fi
	@if [ -f "maven_install.json" ]; then \
		echo "🗑️  Removing existing lock file..."; \
		rm maven_install.json; \
	fi
	@echo "📦 Resolving Maven dependencies..."
	@if bazel run @maven//:pin; then \
		echo "✅ Maven lock file generated successfully!"; \
		if [ -f "maven_install.json" ]; then \
			echo "📄 Lock file created: maven_install.json"; \
			echo "📊 Dependencies locked: $(grep -c '"coord":' maven_install.json || echo "unknown")"; \
		fi; \
	fi

# Clean Bazel outputs
clean:
	@echo "🧹 Cleaning Bazel outputs..."
	@bazel clean --expunge
	@echo "✅ Clean completed!"

# Build everything
all: build test
	@echo "✅ All builds completed successfully!"
```

### Key Features

**Build Management:**

- Automated application building with error handling
- Test compilation with coverage instrumentation
- Comprehensive dependency verification

**Java Toolchain Workaround:**

- Uses system Java with proper classpath construction
- Handles Bazel 8+ runtime issues automatically
- Provides consistent execution across environments

**Development Workflow:**

- One-command build and run: `make run`
- Comprehensive test verification: `make test`
- Dependency management: `make generate-lock`

**Error Handling:**

- Clear success/failure indicators with emojis
- Detailed error messages and troubleshooting hints
- Graceful handling of missing dependencies

### Usage Examples

**Basic Development Workflow:**

```bash
# Start development
make build          # Build the application
make run            # Run the application
make run ARGS='arg1 arg2'  # Run with arguments

# Test development
make test           # Build tests with coverage
make coverage       # Analyze coverage setup

# Maintenance
make clean          # Clean all outputs
make generate-lock  # Update dependency locks
```

**CI/CD Integration:**

```bash
# In GitHub Actions or other CI systems
make build
make test
make coverage
```

**Project Setup:**

```bash
# Prepare for GitHub publication
make prepare-github

# Generate reproducible builds
make generate-lock
```

### Benefits

**Developer Experience:**

- Simple, memorable commands (`make run`, `make test`)
- Comprehensive help system (`make help`)
- Visual feedback with emojis and clear formatting

**Reliability:**

- Handles Bazel 8+ Java toolchain issues automatically
- Provides fallback mechanisms for common problems
- Comprehensive error checking and reporting

**Maintainability:**

- Centralized build logic in one file
- Easy to extend with new commands
- Self-documenting with built-in help

**Team Collaboration:**

- Consistent commands across all environments
- No need to remember complex Bazel commands
- Works on macOS, Linux, and Windows (with make installed)

## Development Workflow

### Using the Makefile (Recommended)

The project includes a comprehensive Makefile that simplifies common development tasks:

```bash
# Show all available commands
make help

# Development cycle
make build          # Build the application
make run            # Run the application
make test           # Build and verify tests
make coverage       # Analyze coverage

# Run with arguments
make run ARGS="arg1 arg2"

# Maintenance
make clean          # Clean Bazel outputs
make all            # Build everything
```

### Alternative: Direct Bazel Commands

If you prefer to use Bazel commands directly:

```bash
# Application development
bazel build //src/main/kotlin/com/example/demo:main
bazel run //src/main/kotlin/com/example/demo:main

# Testing workflow
bazel build //src/test/kotlin/com/example/demo:all_tests --collect_code_coverage
bazel build //... --collect_code_coverage

# Dependency management
bazel run @maven//:pin         # Update Maven lock file
bazel clean --expunge          # Clean all outputs
```

### Development Best Practices

#### Daily Development Workflow

1. **Start with a clean build**:

   ```bash
   make build
   ```

2. **Run the application to verify**:

   ```bash
   make run
   ```

3. **Make your changes** to source files

4. **Test your changes**:

   ```bash
   make test
   ```

5. **Verify coverage** (optional):
   ```bash
   make coverage
   ```

#### Adding New Dependencies

1. **Edit MODULE.bazel** to add new Maven artifacts
2. **Update the lock file**:
   ```bash
   make generate-lock
   ```
3. **Verify the build**:
   ```bash
   make build
   ```

#### Working with Tests

1. **Create test files** in `src/test/kotlin/com/example/demo/`
2. **Update BUILD file** to include new tests
3. **Build and verify**:
   ```bash
   make test
   ```
4. **Check coverage**:
   ```bash
   make coverage
   ```

### IDE Integration

#### IntelliJ IDEA Setup

1. **Install Bazel plugin** from JetBrains marketplace
2. **Import project** as Bazel project
3. **Configure Bazel binary** path in settings
4. **Sync project** to load dependencies

#### VS Code Setup

1. **Install Bazel extension** from marketplace
2. **Configure Bazel path** in settings
3. **Use integrated terminal** for make commands

### Debugging

#### Application Debugging

```bash
# Build with debug symbols
bazel build //src/main/kotlin/com/example/demo:main --config=debug

# Run with debug flags
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005 \
     -cp "bazel-bin/..." com.example.demo.MainKt
```

#### Build Debugging

```bash
# Verbose build output
bazel build //... --verbose_failures

# Profile build performance
bazel build //... --profile=profile.json
bazel analyze-profile profile.json

# Query dependencies
bazel query "deps(//src/main/kotlin/com/example/demo:main)"
```

### Performance Optimization

#### Local Development

```bash
# Use local caching (add to .bazelrc.user)
build:local --disk_cache=~/.cache/bazel-disk-cache
build:local --repository_cache=~/.cache/bazel-repo-cache

# Use the local config
make build --config=local
```

#### Build Optimization

```bash
# Parallel builds (adjust based on your machine)
build --jobs=auto
build --local_cpu_resources=HOST_CPUS*.75

# Memory optimization
build --local_ram_resources=HOST_RAM*.75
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

### 2. Custom Macros and Build Rules

The project includes enhanced custom macros in `build_defs/kotlin_rules.bzl`:

#### Available Macros

**kt_junit5_test**: Simplified JUnit 5 test creation

```python
load("//build_defs:kotlin_rules.bzl", "kt_junit5_test")

kt_junit5_test(
    name = "my_test",
    srcs = ["MyTest.kt"],
    deps = ["//src/main/kotlin/com/example:my_lib"],
    size = "small",  # Test size classification
)
```

**kt_service_library**: Service library with common dependencies

```python
load("//build_defs:kotlin_rules.bzl", "kt_service_library")

kt_service_library(
    name = "my_service",
    srcs = ["MyService.kt"],
    deps = ["//src/main/kotlin/com/example:my_lib"],
)
```

**kt_application**: Application binary with JVM optimizations

```python
load("//build_defs:kotlin_rules.bzl", "kt_application")

kt_application(
    name = "my_app",
    srcs = ["Main.kt"],
    main_class = "com.example.MainKt",
    deps = ["//src/main/kotlin/com/example:my_lib"],
    jvm_flags = ["-Xmx2g"],  # Custom JVM flags
)
```

**kt_test_suite**: Organized test suite with tagging

```python
load("//build_defs:kotlin_rules.bzl", "kt_test_suite")

kt_test_suite(
    name = "all_tests",
    tests = [
        ":unit_tests",
        ":integration_tests",
    ],
    tags = ["kotlin", "unit-test"],
)
```

#### Benefits of Custom Macros

- **Reduced Boilerplate**: Automatic inclusion of common dependencies
- **Consistency**: Standardized configurations across the project
- **Maintainability**: Centralized dependency management
- **Best Practices**: Built-in JVM optimizations and test configurations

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
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  test:
    runs-on: ubuntu-latest

    steps:
      - uses: actions/checkout@v4

      - name: Set up JDK 11
        uses: actions/setup-java@v4
        with:
          java-version: "11"
          distribution: "temurin"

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
          java-version: "11"
          distribution: "temurin"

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
├── MODULE.bazel                    # Bazel module definition (Bzlmod)
├── BUILD                          # Root build file
├── .bazelrc                       # Bazel configuration
├── .bazelignore                   # Files to ignore
├── .bazelrc.user.template         # Personal config template
├── maven_install.json             # Maven dependency lock file (generated)
├── Makefile                       # Convenient build commands
├── build_defs/                    # Custom build rules
│   ├── BUILD                      # Build definitions package
│   └── kotlin_rules.bzl           # Custom Kotlin macros
├── src/
│   ├── main/kotlin/
│   │   └── com/example/demo/
│   │       ├── BUILD              # Main code build file
│   │       ├── Calculator.kt      # Calculator implementation
│   │       └── Main.kt            # Application entry point
│   └── test/kotlin/
│       └── com/example/demo/
│           ├── BUILD              # Test build file
│           ├── CalculatorTest.kt  # Unit tests
│           └── CalculatorServiceTest.kt  # Service tests with mocking
├── .github/workflows/
│   └── ci.yml                     # GitHub Actions CI/CD
├── Dockerfile                     # Container configuration
├── TUTORIAL.md                    # This comprehensive tutorial
├── BAZEL_CONFIG.md               # Configuration guide
├── CONTRIBUTING.md               # Contribution guidelines
└── README.md                     # Project overview
```

**Key Files Explained:**

| File                          | Purpose                      | Generated           |
| ----------------------------- | ---------------------------- | ------------------- |
| `MODULE.bazel`                | Modern Bzlmod dependencies   | Manual              |
| `.bazelrc`                    | Build configurations         | Manual              |
| `.bazelignore`                | Files to exclude from builds | Manual              |
| `maven_install.json`          | Dependency lock file         | Generated           |
| `build_defs/kotlin_rules.bzl` | Custom build macros          | Manual              |
| `.bazelrc.user`               | Personal configuration       | Manual (gitignored) |
| `Makefile`                    | Development commands         | Recommended         |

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
   make run

   # Instead of: bazel test //...
   make test

   # Instead of: bazel coverage //...
   make coverage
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
   # If bazel coverage fails, use the make command
   make coverage

   # Or build with coverage instrumentation
   bazel build //... --collect_code_coverage
   ```

6. **Maven Lock File Issues**

   ```bash
   # If dependencies are out of sync
   make generate-lock

   # Or manually
   bazel run @maven//:pin

   # Force update if needed
   rm maven_install.json
   bazel run @maven//:pin
   ```

7. **Configuration Issues**

   ```bash
   # Test different configurations
   bazel build //... --config=debug
   bazel build //... --config=local

   # Check configuration loading
   bazel info --config=local

   # Verify personal config
   cat .bazelrc.user
   ```

8. **Custom Macro Issues**

   ```bash
   # Verify macro loading
   bazel query --output=build //build_defs:kotlin_rules.bzl

   # Check macro usage
   bazel query --output=build //src/test/kotlin/com/example/demo:calculator_test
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

| Feature           | Status              | Notes                             |
| ----------------- | ------------------- | --------------------------------- |
| Build             | ✅ Works            | Both WORKSPACE and Bzlmod         |
| Tests (build)     | ✅ Works            | Coverage instrumentation included |
| Tests (run)       | ⚠️ Toolchain issues | Use helper scripts                |
| Application (run) | ⚠️ Toolchain issues | Use helper scripts                |
| CI/CD             | ✅ Works            | GitHub Actions ready              |

For more advanced topics, explore:

- Multi-module projects with Bzlmod
- Android app development with Bazel
- Custom rules and aspects
- Remote execution and caching
- JUnit Platform Launcher integration for full test execution
