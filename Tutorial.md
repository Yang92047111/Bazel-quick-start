# Kotlin + Bazel: Production-Ready Setup Guide

A comprehensive guide for building modern Kotlin applications with Bazel, featuring testing, CI/CD, and engineering best practices.

**Repository:** https://github.com/Yang92047111/Bazel-quick-start

## Table of Contents

1. [Quick Start](#quick-start)
2. [How Bazel Works](#how-bazel-works)
3. [Setup & Configuration](#setup--configuration)
4. [Building & Testing](#building--testing)
5. [Development Workflow](#development-workflow)
6. [CI/CD & Best Practices](#cicd--best-practices)
7. [Troubleshooting](#troubleshooting)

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

## How Bazel Works

### Core Concepts

#### Build Graph & Targets

Bazel models your project as a **directed acyclic graph (DAG)** where each piece of your code is a **target**:

```
App Binary (kt_jvm_binary)
├── Calculator Library (kt_jvm_library)
│   ├── Kotlin Standard Library (external dependency)
│   └── Calculator.kt (source file)
└── Main Class (kt_jvm_library)  
    ├── Main.kt (source file)
    └── Calculator Library (shared dependency)
```

**Understanding the Graph:**
- **Nodes** = Targets (libraries, binaries, tests)
- **Edges** = Dependencies between targets
- **Labels** = Unique identifiers like `//src/main:calculator`
- **Packages** = Directories containing BUILD files

**Target Types in Kotlin Projects:**
```python
# Library target - produces .jar files
kt_jvm_library(
    name = "calculator",
    srcs = ["Calculator.kt"],
    deps = ["@maven//:kotlin_stdlib"],
)

# Binary target - produces executable
kt_jvm_binary(
    name = "app",
    srcs = ["Main.kt"], 
    main_class = "com.example.MainKt",
    deps = [":calculator"],
)

# Test target - produces test runner
kt_jvm_test(
    name = "calculator_test",
    srcs = ["CalculatorTest.kt"],
    test_class = "com.example.CalculatorTest",
    deps = [":calculator", "@maven//:junit"],
)
```

#### Labels and Visibility System

**Label Format:**
```
//path/to/package:target_name
@external_repo//path:target_name  
:local_target_name
```

**Visibility Controls:**
```python
kt_jvm_library(
    name = "internal_utils",
    visibility = [
        "//src/main:__subpackages__",     # Only main package tree
        "//src/test:__subpackages__",     # Only test package tree  
    ],
)

kt_jvm_library(
    name = "public_api",
    visibility = ["//visibility:public"],  # Anyone can depend on this
)
```

### Hermetic Builds

#### What Makes Builds Hermetic?

Bazel ensures **complete isolation** from the host environment:

```
Traditional Build Environment:
┌─────────────────────────────┐
│ Host System                 │
│ ├── System Java (random)    │
│ ├── Maven cache (shared)    │  ❌ Non-deterministic
│ ├── Environment variables   │
│ └── Network access         │
└─────────────────────────────┘

Bazel Hermetic Environment:
┌─────────────────────────────┐
│ Isolated Sandbox           │
│ ├── Declared Java version  │  ✅ Reproducible
│ ├── Explicit dependencies  │
│ ├── Controlled environment │
│ └── No network access      │
└─────────────────────────────┘
```

**Hermeticity Guarantees:**
1. **Same inputs → Same outputs**: Bit-identical builds across machines
2. **Declared dependencies only**: Cannot access undeclared system libraries
3. **Isolated execution**: Each action runs in its own sandbox
4. **Content addressable**: Outputs identified by input hash

**Example - Hermetic Java Compilation:**
```python
# This target can ONLY access these specific dependencies
kt_jvm_library(
    name = "calculator",
    srcs = ["Calculator.kt"],
    deps = [
        "@maven//:org_jetbrains_kotlin_kotlin_stdlib",  # Explicit version
        "//src/common:utils",                           # Internal dependency
    ],
    # Cannot access:
    # - System-installed Kotlin
    # - Random JARs in classpath
    # - Network resources
    # - Undeclared files
)
```

#### Benefits of Hermetic Builds

**Reproducibility Across Environments:**
```bash
# Developer machine
developer-laptop$ bazel build //src/main:app
# Produces: bazel-bin/src/main/app.jar (hash: abc123...)

# CI server  
ci-server$ bazel build //src/main:app  
# Produces: bazel-bin/src/main/app.jar (hash: abc123...) ← Same hash!

# Production deployment server
prod-server$ bazel build //src/main:app
# Produces: bazel-bin/src/main/app.jar (hash: abc123...) ← Same hash!
```

### Incremental Compilation

#### How Bazel Determines What to Rebuild

Bazel uses **content-based change detection**:

```
File Change Detection:
┌──────────────────┐    ┌─────────────────┐    ┌──────────────────┐
│ Input Files      │ -> │ Content Hash    │ -> │ Rebuild Decision │
│ - Calculator.kt  │    │ SHA-256: def456 │    │ REBUILD NEEDED   │
│ - Main.kt        │    │ SHA-256: abc123 │    │ USE CACHE        │
└──────────────────┘    └─────────────────┘    └──────────────────┘
```

**Incremental Build Example:**

*Initial Build:*
```bash
$ bazel build //src/main:app
INFO: Build completed, 15 targets (15 packages loaded, 45 targets configured)
# Everything built from scratch
```

*Change Calculator.kt:*
```bash  
$ bazel build //src/main:app
INFO: Build completed, 3 targets (0 packages loaded, 3 targets configured)
# Only Calculator + dependent targets rebuilt
```

*No changes:*
```bash
$ bazel build //src/main:app  
INFO: Build completed, 0 targets (0 packages loaded, 0 targets configured)
# Pure cache hit - nothing rebuilt
```

#### Fine-Grained Incrementality

**Traditional Build System (Module-Level):**
```
Change in utils.kt -> Rebuild entire utils module -> Rebuild all dependents
```

**Bazel (Target-Level):**
```
Change in Calculator.kt:
├── Rebuild :calculator target ✓
├── Keep :database target (unrelated) ✗  
├── Rebuild :calculator_test ✓ (depends on :calculator)
└── Keep :user_service ✗ (doesn't use Calculator)
```

**Impact Visualization:**
```
Build Impact Analysis:
┌─────────────────┐
│ File Changed    │ -> Calculator.kt
├─────────────────┤
│ Direct Impact   │ -> //src/main:calculator (1 target)
├─────────────────┤  
│ Transitive     │ -> //src/main:app (1 target)
│ Impact         │    //src/test:calculator_test (1 target)
├─────────────────┤
│ No Impact      │ -> //src/service:* (5 targets)
│                │    //src/data:* (3 targets)
└─────────────────┘
Total Rebuild: 3/12 targets (25%)
```

### Build Process Deep Dive

#### Phase 1: Loading & Package Loading
```
MODULE.bazel Analysis:
┌─────────────────────────────┐
│ 1. Parse MODULE.bazel       │ -> Load external dependencies
│ 2. Resolve dependency tree  │ -> Maven, Git repos, etc.
│ 3. Download & cache deps    │ -> ~/.cache/bazel-repo-cache
└─────────────────────────────┘

BUILD File Analysis:  
┌─────────────────────────────┐
│ 1. Find all BUILD files     │ -> Recursive directory scan
│ 2. Parse target definitions │ -> Create target graph
│ 3. Validate dependencies    │ -> Check for cycles, visibility
└─────────────────────────────┘
```

#### Phase 2: Analysis & Action Generation
```
Target Analysis:
Input: bazel build //src/main:app

1. Dependency Resolution:
   //src/main:app depends on //src/main:calculator
   //src/main:calculator depends on @maven//:kotlin_stdlib

2. Action Graph Creation:
   ┌─────────────────────┐
   │ KotlinCompile       │ -> Compile Calculator.kt
   │ Input: Calculator.kt │
   │ Output: calculator.jar
   └─────────────────────┘
           ↓
   ┌─────────────────────┐  
   │ KotlinCompile       │ -> Compile Main.kt + link
   │ Input: Main.kt      │
   │ Deps: calculator.jar│
   │ Output: app.jar     │
   └─────────────────────┘
```

#### Phase 3: Execution & Caching

**Action Execution:**
```
For each action in topological order:

1. Input Analysis:
   ┌─────────────────────┐
   │ Hash all inputs     │ -> Files, compiler flags, dependencies
   │ SHA-256: abc123def  │
   └─────────────────────┘

2. Cache Lookup:
   ┌─────────────────────┐
   │ Check local cache   │ -> ~/.cache/bazel-disk-cache
   │ Check remote cache  │ -> Remote cache server (optional)
   └─────────────────────┘

3. Execute or Retrieve:
   Cache Hit:  Use cached output ✓ (fast)
   Cache Miss: Execute action ✗ (slow)
```

### Memory and Performance Model

#### Build Performance Characteristics

**Build Time Analysis:**
```
Clean Build (First Time):
Analysis Phase:  ████ 15%     (Parse files, create graph)
Download Phase:  ██ 10%       (Fetch dependencies)  
Execution Phase: ████████ 75% (Compile everything)
Total: 100% baseline

Incremental Build (1 file changed):
Analysis Phase:  ██ 20%       (Quick graph update)
Download Phase:  ░ 0%         (Already cached)
Execution Phase: ████ 80%     (Compile changed + dependents)  
Total: ~15% of baseline

No-op Build (no changes):
Analysis Phase:  ████ 95%     (Verify no changes)
Download Phase:  ░ 0%         (Already cached)
Execution Phase: ░ 5%         (Cache lookups only)
Total: ~2% of baseline
```

#### Memory Usage Patterns

**Bazel Memory Distribution:**
```
Bazel Server Memory Usage:
┌─────────────────────────────────┐
│ Analysis Cache    ████████ 40%  │ -> Target/rule analysis results
│ Action Cache      ██████ 30%    │ -> Input/output mappings  
│ Package Cache     ████ 20%      │ -> BUILD file parse results
│ Execution State   ██ 10%        │ -> Running action metadata
└─────────────────────────────────┘
Total: ~2-4GB for large projects
```

**Memory Configuration:**
```python
# .bazelrc memory tuning
build --host_jvm_args=-Xmx4g                    # Analysis phase memory
build --local_ram_resources=HOST_RAM*0.75       # Action execution memory  
build --local_cpu_resources=HOST_CPUS           # Parallel job count
build --jobs=auto                               # Auto-detect parallelism

# For CI environments with limited memory:
build:ci --host_jvm_args=-Xmx2g
build:ci --local_ram_resources=4096  # 4GB limit
build:ci --jobs=2                    # Limit parallelism
```

#### Performance Optimization Strategies

**1. Target Granularity Optimization:**
```python
# ❌ Coarse-grained (poor incrementality)
kt_jvm_library(
    name = "everything",
    srcs = glob(["**/*.kt"]),  # 100+ files in one target
)

# ✅ Fine-grained (good incrementality)
kt_jvm_library(
    name = "calculator",
    srcs = ["Calculator.kt"],
)

kt_jvm_library(
    name = "formatter", 
    srcs = ["Formatter.kt"],
)
```

**2. Dependency Minimization:**
```python
# ❌ Over-broad dependencies
kt_jvm_library(
    name = "utils",
    deps = [
        "//src/database:all",      # Only need one function!
        "//src/network:all",       # Not used at all!
        "@maven//:guava",          # Huge library for one utility
    ],
)

# ✅ Minimal dependencies  
kt_jvm_library(
    name = "utils",
    deps = [
        "//src/database:connection",  # Just what we need
        "@maven//:kotlin_stdlib",     # Standard library only
    ],
)
```

**3. Build Performance Monitoring:**
```bash
# Profile build performance
bazel build //... --profile=profile.json

# Analyze bottlenecks
bazel analyze-profile profile.json

# Key metrics to watch:
# - Analysis time (target: <10% of total build)
# - Action cache hit rate (target: >90% for incremental)
# - Critical path length (longest dependency chain)
# - Memory usage patterns
```

**4. Remote Caching Setup:**
```python
# .bazelrc remote cache configuration
build:remote --remote_cache=https://cache-server.company.com
build:remote --remote_upload_local_results=true
build:remote --remote_accept_cached=true

# Team benefits:
# - Share compilation results across developers
# - Faster CI builds using dev cache
# - Consistent performance across machines
```

### Advanced Performance Concepts

#### Action Parallelism
```
Bazel's Parallel Execution Model:

Time →
Thread 1: [Compile A] -------- [Link Final]
Thread 2: [Compile B] [Test B] --------  
Thread 3: [Compile C] [Compile D] ----
Thread 4: [Download] [Compile E] ------

Independent actions run in parallel automatically
Dependencies create synchronization points
```

#### Content-Based Caching
```
Cache Key Generation:
┌─────────────────────────────┐
│ Input Files Hash            │ -> SHA-256 of all source files
│ + Compiler Flags Hash       │ -> SHA-256 of build flags
│ + Dependency Outputs Hash   │ -> SHA-256 of .jar files used  
│ + Rule Definition Hash      │ -> SHA-256 of build rule code
│ = Action Cache Key          │ -> Unique identifier
└─────────────────────────────┘

Cache Lookup:
if (cache.contains(actionKey)) {
    return cache.get(actionKey);  // Instant result
} else {
    result = executeAction();
    cache.put(actionKey, result);
    return result;
}
```

This deep understanding of Bazel's internals helps you write efficient build configurations, debug performance issues, and leverage Bazel's full power for large-scale Kotlin development.

## Setup & Configuration

### Prerequisites
- **Java 11+** (Java 21+ recommended)
- **Bazel 8.0+** with Bzlmod support
- **Git**

### Installation

**macOS:** `brew install bazel`

**Ubuntu/Debian:**
```bash
curl -fsSL https://bazel.build/bazel-release.pub.gpg | gpg --dearmor > bazel.gpg
sudo mv bazel.gpg /etc/apt/trusted.gpg.d/
echo "deb [arch=amd64] https://storage.googleapis.com/bazel-apt stable jdk1.8" | sudo tee /etc/apt/sources.list.d/bazel.list
sudo apt update && sudo apt install bazel
```

### Project Structure

```
kotlin-bazel-demo/
├── MODULE.bazel              # Bazel module definition
├── BUILD                     # Root build file
├── .bazelrc                  # Build configuration
├── Makefile                  # Development commands
├── src/main/kotlin/com/example/demo/
│   ├── BUILD                 # Main code build rules
│   ├── Calculator.kt
│   └── Main.kt
└── src/test/kotlin/com/example/demo/
    ├── BUILD                 # Test build rules
    └── CalculatorTest.kt
```

### Core Configuration Files

**MODULE.bazel** (Modern Bzlmod):
```python
module(name = "kotlin_bazel_demo", version = "1.0.0")

# Dependencies
bazel_dep(name = "rules_kotlin", version = "1.9.6")
bazel_dep(name = "rules_jvm_external", version = "6.3")

# Maven dependencies
maven = use_extension("@rules_jvm_external//:extensions.bzl", "maven")
maven.install(
    artifacts = [
        "org.jetbrains.kotlin:kotlin-stdlib:1.9.24",
        "org.junit.jupiter:junit-jupiter-api:5.10.2",
        "org.junit.jupiter:junit-jupiter-engine:5.10.2",
        "org.mockito.kotlin:mockito-kotlin:5.3.1",
    ],
    repositories = ["https://repo1.maven.org/maven2"],
    lock_file = "//:maven_install.json",
)
use_repo(maven, "maven")

# Kotlin compiler
kotlin = use_extension("@rules_kotlin//kotlin:extensions.bzl", "kt")
kotlin.compiler(version = "1.9.24")
```

**.bazelrc** (Build optimization):
```
# Enable modern module system
common --enable_bzlmod

# Build optimizations
build --watchfs --jobs=auto
test --test_output=errors --test_summary=detailed

# Java toolchain
build --java_runtime_version=local_jdk

# CI configuration
build:ci --loading_phase_threads=1 --jobs=2 --test_output=all

# Coverage
coverage --combined_report=lcov

# Personal settings
try-import %workspace%/.bazelrc.user
```

## Building & Testing

### Application Code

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
    println("5 + 3 = ${calculator.add(5, 3)}")
    println("15 / 3 = ${calculator.divide(15, 3)}")
    
    if (args.isNotEmpty()) {
        println("Arguments: ${args.joinToString(", ")}")
    }
}
```

### Build Configuration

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
    jvm_flags = ["-Xms256m", "-Xmx1g"],
)
```

### Testing Setup

**CalculatorTest.kt:**
```kotlin
package com.example.demo

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.assertThrows

class CalculatorTest {
    private val calculator = Calculator()

    @Test
    fun `should add positive numbers`() {
        assertEquals(8, calculator.add(5, 3))
    }

    @Test
    fun `should throw exception for division by zero`() {
        assertThrows<IllegalArgumentException> {
            calculator.divide(5, 0)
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
```

## Development Workflow

### Makefile Commands

```bash
# Essential commands
make build          # Build application
make run           # Build and run  
make test          # Run tests with coverage
make clean         # Clean build artifacts

# Maintenance
make generate-lock  # Update dependencies
make help          # Show all commands
```

### Development Tips

**Personal Configuration:**
```bash
# Create personal config
cp .bazelrc.user.template .bazelrc.user

# Example content:
build:local --disk_cache=~/.cache/bazel-disk-cache
build:dev --config=local --jobs=auto --color=yes
```

**Dependency Management:**
1. Add dependencies to `MODULE.bazel`
2. Run `make generate-lock`
3. Test with `bazel build //... --config=ci`

**Build Analysis:**
```bash
# Profile builds
bazel build //... --profile=profile.json
bazel analyze-profile profile.json

# Query dependencies
bazel query 'deps(//src/main:main)'
bazel query 'tests(//...)'
```

## CI/CD & Best Practices

### GitHub Actions Pipeline

**.github/workflows/ci.yml:**
```yaml
name: CI

on:
  push:
    branches: [main]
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
        key: bazel-${{ hashFiles('MODULE.bazel', '.bazelrc') }}
    
    - name: Build & Test
      run: |
        bazel build //... --config=ci
        bazel test //... --config=ci --test_output=all
```

### Engineering Best Practices

**Code Organization:**
- Create fine-grained targets for better incrementality
- Minimize dependencies between targets
- Use clear visibility declarations
- Follow standard Java/Kotlin conventions

**Performance Optimization:**
- Leverage incremental builds (only rebuild what changed)
- Use remote caching for team collaboration
- Configure resource limits appropriately
- Profile builds to identify bottlenecks

**Testing Strategy:**
- Write comprehensive unit tests with JUnit 5
- Use Mockito for dependency isolation
- Maintain high test coverage
- Organize tests with descriptive names

**Quality Standards:**
- Follow Kotlin coding conventions
- Use meaningful error messages
- Prefer immutable data structures
- Document public APIs with KDoc

## Troubleshooting

### Common Issues

**Java Toolchain Problems (Bazel 8+):**
```bash
# Use Makefile instead of direct bazel commands
make run    # instead of bazel run
make test   # instead of bazel test
```

**Build Performance Issues:**
```bash
# Clean and rebuild
make clean && make build

# Profile slow builds
bazel build //... --profile=profile.json
bazel analyze-profile profile.json
```

**Dependency Conflicts:**
```bash
make generate-lock
bazel build //... --config=ci
```

**Debug Mode:**
```bash
bazel build //... --verbose_failures --sandbox_debug
```

### Getting Help
- [Bazel Documentation](https://bazel.build/docs)
- [Kotlin Rules](https://github.com/bazelbuild/rules_kotlin)
- [Project Repository](https://github.com/Yang92047111/Bazel-quick-start)

## Next Steps

**Extend the Application:**
- Add REST API with Spring Boot
- Implement database persistence
- Create microservices architecture

**Production Readiness:**
- Add structured logging and monitoring
- Implement security and configuration management
- Set up Docker and Kubernetes deployment

**Advanced Bazel:**
- Remote execution for distributed builds
- Custom build rules for domain-specific needs
- Multi-platform builds and deployment

---

This guide provides a solid foundation for building production-ready Kotlin applications with Bazel's modern build system. The combination of hermetic builds, intelligent caching, and fine-grained incrementality makes Bazel an excellent choice for scalable software development. 🚀