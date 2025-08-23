# Kotlin Bazel Demo

A complete example project demonstrating how to build Kotlin applications with Bazel, featuring modern build configuration, comprehensive testing, and practical development workflows.

## Features

- **Fast Incremental Builds**: Bazel only rebuilds what changed, with intelligent dependency tracking
- **Modern Bzlmod Configuration**: Uses Bazel's new module system (Bazel 8+ compatible) with dependency locking
- **Comprehensive Testing**: Unit tests with JUnit 5, Mockito, and coverage instrumentation
- **CI/CD Pipeline**: GitHub Actions with automated testing and caching
- **Development Tools**: Makefile commands for convenient development workflow
- **Cross-platform Support**: Works on macOS, Linux, and Windows

## Prerequisites

- Java 11 or later (Java 24+ recommended for best compatibility)
- Bazel 8.0+ installed (this project uses Bzlmod, the modern module system)
- Git (for version control)

**Note**: This project uses Bazel's modern Bzlmod system (Bazel 8+). For the best experience, use the latest Bazel version.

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
├── MODULE.bazel                           # Bazel module definition (Bzlmod)
├── BUILD                                  # Root build file
├── Makefile                               # Convenient build commands
├── .bazelrc                               # Bazel configuration
├── .bazelrc.user.template                 # Personal config template
├── .bazelignore                           # Files to ignore
├── rules_jvm_external++maven+maven_install.json  # Maven dependency lock file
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
├── README.md
├── Tutorial.md
└── LICENSE
```

## Quick Start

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

# Analyze coverage setup
make coverage

# Show all available commands
make help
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

**Recommended**: Use the Makefile for easy execution:

```bash
# Run the application (builds automatically)
make run

# Run with command line arguments
make run ARGS="arg1 arg2"
```



**Manual execution** (if you prefer):

```bash
# Build the application
bazel build //src/main/kotlin/com/example/demo:main

# Run with system Java and proper classpath
java -cp "bazel-bin/src/main/kotlin/com/example/demo/main.jar:bazel-bin/src/main/kotlin/com/example/demo/calculator.jar:bazel-bin/src/main/kotlin/com/example/demo/main.runfiles/rules_kotlin++rules_kotlin_extensions+com_github_jetbrains_kotlin_git/lib/kotlin-stdlib.jar" com.example.demo.MainKt
```

### 3. Run Tests

**Recommended**: Use the Makefile:

```bash
# Build and verify tests with detailed output
make test

# Analyze coverage instrumentation
make coverage

# Build everything (app + tests)
make all
```



**Manual commands**:

```bash
# Build individual tests
bazel build //src/test/kotlin/com/example/demo:calculator_test
bazel build //src/test/kotlin/com/example/demo:calculator_service_test

# Build all tests
bazel build //src/test/kotlin/com/example/demo:all_tests

# Build with coverage instrumentation
bazel build //... --collect_code_coverage
```

## Development

### Available Commands

The project includes a comprehensive Makefile with organized commands:

```bash
# Show all available commands
make help

# Build commands
make build          # Build the application
make test           # Build tests with coverage instrumentation
make coverage       # Analyze coverage instrumentation

# Run commands
make run            # Build and run the application
make run ARGS='...' # Run with arguments

# Maintenance commands
make clean          # Clean Bazel outputs
make generate-lock  # Generate Maven dependency lock file
make prepare-github # Prepare project for GitHub publication
make all            # Build everything (app + tests)
```

### Building Components

```bash
# Build just the calculator library
bazel build //src/main/kotlin/com/example/demo:calculator

# Build the main binary
bazel build //src/main/kotlin/com/example/demo:main

# Or use the convenient make command
make build
```

### Testing

The project includes comprehensive tests with modern tooling:

- **Unit Tests**: Basic functionality testing with JUnit 5 and nested test classes
- **Integration Tests**: Service layer testing with Mockito and Kotlin extensions
- **Test Organization**: Nested test classes with descriptive names for better organization
- **Coverage Instrumentation**: JaCoCo coverage analysis with detailed reporting
- **Modern Dependencies**: Latest JUnit 5, Mockito 5.x, and AssertJ for fluent assertions

```bash
# Recommended: Use make commands for detailed output
make test           # Build tests with comprehensive reporting
make coverage       # Analyze coverage instrumentation with detailed analysis

# Alternative: Use scripts
./run_tests.sh      # Build and verify tests
./run_coverage.sh   # Analyze coverage setup

# Manual commands
bazel build //src/test/kotlin/com/example/demo:calculator_test
bazel build //src/test/kotlin/com/example/demo:calculator_service_test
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

### Modern Configuration

- **MODULE.bazel**: Modern dependency management with Bzlmod
- **Lock Files**: Reproducible builds with dependency version locking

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
4. Run tests: `make test` (or `./run_tests.sh` for script-based testing)
5. Verify build: `make build` (or `bazel build //...` for manual verification)
6. Submit a pull request

See [CONTRIBUTING.md](CONTRIBUTING.md) for detailed contribution guidelines.

## Architecture

### Project Design

This project demonstrates several key architectural decisions:

**Modern Build System**:
- Bzlmod for dependency management (Bazel 8+ compatible)
- Maven dependency locking for reproducible builds
- Custom build macros for simplified configuration

**Testing Strategy**:
- Comprehensive unit tests with JUnit 5
- Integration tests with Mockito and Kotlin extensions
- Coverage instrumentation with JaCoCo
- Nested test organization for better structure

**Development Experience**:
- Makefile for convenient command access
- Helper scripts for complex operations
- Detailed progress reporting and error handling
- Cross-platform compatibility

**Code Organization**:
- Clear separation of concerns (Calculator logic vs Main application)
- Proper package structure following Java conventions
- Build files co-located with source code
- Custom build rules for common patterns

### Design Decisions

**Why Bzlmod?**
- Modern dependency management with better version resolution
- Cleaner syntax and better error messages
- Built-in support for dependency locking and reproducible builds
- Better support for transitive dependencies and conflict resolution

**Why Helper Scripts?**
- Work around Java toolchain issues in Bazel 8+
- Provide consistent experience across platforms
- Detailed progress reporting for better developer experience
- Easy integration with CI/CD pipelines

**Why Makefile Integration?**
- Familiar interface for developers from other ecosystems
- Organized command structure with built-in documentation
- Consistent error handling and reporting
- Easy to extend for project-specific needs

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Recent Updates

### Version 2.1 Features
- **Streamlined Documentation**: Concise Tutorial.md focused on practical implementation
- **Enhanced Contributing Guide**: Updated CONTRIBUTING.md with modern workflow
- **Improved Project Organization**: Cleaned up documentation structure
- **Makefile Integration**: Comprehensive make commands for all development tasks
- **Modern Dependencies**: Latest Kotlin 1.9.24, JUnit 5.10.2, Mockito 5.11.0
- **Development Workflow**: Streamlined development process with clear guidelines

### What's New
- Reorganized tutorial content for better learning flow
- Updated contribution guidelines with current project setup
- Enhanced troubleshooting documentation
- Improved cross-platform compatibility
- Better error handling and progress reporting

## Resources

### Official Documentation
- [Bazel Documentation](https://bazel.build/docs)
- [Kotlin Rules for Bazel](https://github.com/bazelbuild/rules_kotlin)
- [Bzlmod Migration Guide](https://bazel.build/external/migration)

### Testing and Quality
- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [AssertJ Documentation](https://assertj.github.io/doc/)

### Build Tools
- [JVM External Rules](https://github.com/bazelbuild/rules_jvm_external)
- [Bazel Best Practices](https://bazel.build/concepts/best-practices)
- [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)