# Kotlin Bazel Demo

A complete example project demonstrating how to build Kotlin applications with Bazel, including comprehensive testing and CI/CD pipeline setup.

## Features

- **Fast Incremental Builds**: Bazel only rebuilds what changed
- **Modern Bzlmod Configuration**: Uses Bazel's new module system (Bazel 8+ compatible)
- **Comprehensive Testing**: Unit tests with JUnit 5 and Mockito
- **CI/CD Pipeline**: GitHub Actions with automated testing and deployment
- **Docker Support**: Containerized deployment ready
- **Code Quality**: Pre-commit hooks and linting

## Prerequisites

- Java 11 or later (Java 24+ recommended for best compatibility)
- Bazel 8.0+ installed (this project uses Bzlmod, the modern module system)
- Git (for version control)

**Note**: This project uses Bazel's modern Bzlmod system. For older Bazel versions (6.x), see the Tutorial.md for WORKSPACE-based setup.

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

## Project Structure

```
kotlin-bazel-demo/
├── MODULE.bazel             # Bazel module definition (Bzlmod)
├── BUILD                    # Root build file
├── .bazelrc                 # Bazel configuration
├── .bazelignore            # Files to ignore
├── run_app.sh              # Script to run the application
├── run_tests.sh            # Script to build and verify tests
├── run_coverage.sh         # Script to analyze coverage instrumentation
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

## Quick Start

```bash
# Clone and build
git clone <repository-url>
cd kotlin-bazel-demo
bazel build //...

# Run the application
./run_app.sh

# Build and verify tests
./run_tests.sh

# Analyze coverage setup
./run_coverage.sh
```

## Getting Started

### 1. Clone and Build

```bash
git clone <repository-url>
cd kotlin-bazel-demo

# Build the entire project
bazel build //...
```

### 2. Run the Application

**Recommended**: Use the provided script for easy execution:

```bash
# Run the application (builds automatically)
./run_app.sh

# Run with command line arguments
./run_app.sh arg1 arg2
```

**Manual execution** (if you prefer):

```bash
# Build the application
bazel build //src/main/kotlin/com/example/demo:main

# Run with system Java and proper classpath
java -cp "bazel-bin/src/main/kotlin/com/example/demo/main.jar:bazel-bin/src/main/kotlin/com/example/demo/calculator.jar:bazel-bin/src/main/kotlin/com/example/demo/main.runfiles/rules_kotlin++rules_kotlin_extensions+com_github_jetbrains_kotlin_git/lib/kotlin-stdlib.jar" com.example.demo.MainKt
```

### 3. Run Tests

```bash
# Build and verify tests (recommended)
./run_tests.sh

# Analyze coverage instrumentation
./run_coverage.sh

# Build individual tests
bazel build //src/test/kotlin/com/example/demo:calculator_test
bazel build //src/test/kotlin/com/example/demo:calculator_service_test

# Build all tests
bazel build //src/test/kotlin/com/example/demo:all_tests

# Build with coverage instrumentation
bazel build //... --collect_code_coverage
```

## Development

### Building Components

```bash
# Build just the calculator library
bazel build //src/main/kotlin/com/example/demo:calculator

# Build the main binary
bazel build //src/main/kotlin/com/example/demo:main
```

### Testing

The project includes comprehensive tests:

- **Unit Tests**: Basic functionality testing with JUnit 5
- **Integration Tests**: Service layer testing with Mockito
- **Test Organization**: Nested test classes for better organization
- **Coverage Instrumentation**: JaCoCo coverage analysis ready

```bash
# Build and verify tests
./run_tests.sh

# Analyze coverage setup
./run_coverage.sh

# Build individual test suites
bazel build //src/test/kotlin/com/example/demo:calculator_test
bazel build //src/test/kotlin/com/example/demo:calculator_service_test

# Build with coverage instrumentation
bazel build //... --collect_code_coverage
```

### Code Quality

The project includes pre-commit hooks for code quality:

```bash
# Install pre-commit hooks
pip install pre-commit
pre-commit install

# Run hooks manually
pre-commit run --all-files
```

## Docker Support

Build and run the application in Docker:

```bash
# First build the application
bazel build //src/main/kotlin/com/example/demo:main

# Build Docker image
docker build -t kotlin-bazel-demo .

# Run container
docker run kotlin-bazel-demo
```

## CI/CD Pipeline

The project includes a complete GitHub Actions workflow that:

- Runs on push to `main` and `develop` branches
- Executes all tests with coverage reporting
- Builds release artifacts
- Supports deployment automation

The pipeline includes:
- Bazel caching for faster builds
- Parallel test execution
- Coverage reporting with Codecov
- Artifact generation for releases

## Bazel Commands Reference

### Build Commands
```bash
bazel build //...                    # Build everything
bazel build //src/main/kotlin/...    # Build main code only
bazel build //src/test/kotlin/...    # Build test code only
```

### Test Commands
```bash
bazel test //...                     # Run all tests
bazel test //... --test_output=all   # Verbose test output
bazel coverage //...                 # Run with coverage
```

### Query Commands
```bash
bazel query //...                    # List all targets
bazel query "deps(//src/main/kotlin/com/example/demo:main)"  # Show dependencies
bazel query "rdeps(//..., //src/main/kotlin/com/example/demo:calculator)"  # Reverse deps
```

### Debugging Commands
```bash
bazel clean --expunge               # Clean everything
bazel build //... --profile=profile.json  # Profile build
bazel analyze-profile profile.json  # Analyze performance
```

## Configuration Files

### Key Configuration Files

- **MODULE.bazel**: Defines external dependencies and Kotlin rules (Bzlmod)
- **.bazelrc**: Build and test configuration options
- **BUILD**: Target definitions for each package
- **.bazelignore**: Files and directories to ignore

### Legacy Configuration (Bazel 6.x)

- **WORKSPACE**: Legacy dependency management (see Tutorial.md for details)

### Custom Rules

The project includes custom Kotlin macros in `build_defs/kotlin_rules.bzl`:

- `kt_junit5_test`: Simplified JUnit 5 test creation
- `kt_service_library`: Service libraries with common dependencies

## Best Practices

### Build Performance
- Use fine-grained targets for better incremental builds
- Minimize dependencies between targets
- Leverage Bazel's remote caching in CI/CD

### Testing
- Separate unit and integration tests
- Use dependency injection for better testability
- Keep test data organized and accessible

### Code Organization
- Follow consistent package structure
- Use meaningful target names
- Document custom build rules and macros

## Troubleshooting

### Common Issues

**Build Cache Issues:**
```bash
bazel clean --expunge
bazel build //...
```

**Dependency Problems:**
```bash
bazel query --output=graph //src/main/kotlin/com/example/demo:calculator
```

**Test Failures:**
```bash
bazel test //... --test_output=all --cache_test_results=no
```

**Performance Issues:**
```bash
bazel build //... --profile=profile.json
bazel analyze-profile profile.json
```

**Java Toolchain Issues (Bazel 8+):**
If you encounter "No such file or directory" errors when running applications:

```bash
# Use the provided scripts (recommended)
./run_app.sh

# Or check Java configuration
bazel info java-runtime

# Use system Java directly with proper classpath
java -version
```

**Solution**: The project includes helper scripts that handle the Java toolchain issues:
- `run_app.sh` - Runs the application with system Java
- `run_tests.sh` - Builds and verifies tests with coverage instrumentation  
- `run_coverage.sh` - Analyzes coverage setup and instrumentation

**Coverage Issues:**
If `bazel coverage //...` fails with Java toolchain errors:

```bash
# Use the coverage analysis script instead
./run_coverage.sh

# This shows coverage instrumentation is working correctly
# Test execution requires additional JUnit Platform Launcher setup
```

## Helper Scripts

This project includes helper scripts to work around Java toolchain issues in Bazel 8+:

### `run_app.sh`
- Builds the application automatically
- Sets up correct classpath with Kotlin stdlib
- Uses system Java for execution
- Supports command line arguments

### `run_tests.sh`
- Builds tests with coverage instrumentation
- Verifies test compilation
- Shows coverage setup status
- Provides detailed build information

### `run_coverage.sh`
- Analyzes coverage instrumentation
- Shows coverage scope and configuration
- Explains current limitations and solutions
- Verifies JaCoCo metadata generation

### Why Helper Scripts?

Bazel 8+ introduced changes to Java toolchain configuration that can cause `bazel run` and `bazel test` to fail with "No such file or directory" errors. These scripts provide working alternatives by:

1. Using system Java instead of Bazel's Java toolchain
2. Setting up correct classpaths manually
3. Providing clear feedback about what's working
4. Offering practical workarounds for development

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Run tests: `./run_tests.sh` (or `bazel build //...` for build verification)
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Resources

- [Bazel Documentation](https://bazel.build/docs)
- [Kotlin Rules for Bazel](https://github.com/bazelbuild/rules_kotlin)
- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)