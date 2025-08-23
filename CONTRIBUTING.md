# Contributing to Kotlin Bazel Demo

Thank you for your interest in contributing to this project! This document provides guidelines for contributing to our modern Kotlin + Bazel demonstration project.

## Getting Started

1. Fork the repository
2. Clone your fork locally
3. Create a new branch for your feature or bug fix
4. Make your changes
5. Test your changes thoroughly
6. Submit a pull request

## Development Setup

### Prerequisites

- Java 11 or later (Java 24+ recommended for best compatibility)
- Bazel 8.0+ installed (this project uses Bzlmod, the modern module system)
- Git for version control

### Quick Setup

```bash
# Clone the repository
git clone https://github.com/your-username/kotlin-bazel-demo.git
cd kotlin-bazel-demo

# Build the entire project
make build

# Run the application
make run

# Build and verify tests
make test

# Show all available commands
make help
```

### Alternative Commands

```bash
# Manual Bazel commands (if preferred)
bazel build //...
bazel build //src/main/kotlin/com/example/demo:main

# Use helper scripts for Bazel 8+ compatibility
./run_app.sh
./run_tests.sh
./run_coverage.sh
```

## Development Workflow

### Using Make Commands (Recommended)

The project includes a comprehensive Makefile for convenient development:

```bash
make help           # Show all available commands
make build          # Build the application
make run            # Build and run the application
make test           # Build tests with coverage instrumentation
make coverage       # Analyze coverage setup
make clean          # Clean Bazel outputs
make generate-lock  # Generate Maven dependency lock file
make all            # Build everything (app + tests)
```

### Code Style

- Follow [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use meaningful variable and function names
- Add KDoc comments for public APIs
- Keep functions small and focused
- Use data classes for simple data containers
- Prefer immutable data structures

### Testing Standards

- Write comprehensive unit tests for new functionality
- Use JUnit 5 with nested test classes for organization
- Include both positive and negative test cases
- Use Mockito for mocking dependencies
- Ensure all existing tests pass before submitting
- Add integration tests for complex workflows
- Follow the existing test structure and naming conventions

### Test Organization

```kotlin
@DisplayName("Feature Name Tests")
class FeatureTest {
    
    @Nested
    @DisplayName("Happy Path Scenarios")
    inner class HappyPath {
        // Positive test cases
    }
    
    @Nested
    @DisplayName("Error Handling")
    inner class ErrorHandling {
        // Negative test cases and edge cases
    }
}

## Dependency Management

### Adding New Dependencies

1. Edit `MODULE.bazel` and add to the `artifacts` list
2. Regenerate the lock file: `make generate-lock`
3. Verify the build: `bazel build //... --config=ci`
4. Commit both `MODULE.bazel` and the lock file

### Updating Dependencies

```bash
# Update versions in MODULE.bazel
vim MODULE.bazel

# Regenerate lock file
make generate-lock

# Test the changes
make test

# Commit if successful
git add MODULE.bazel rules_jvm_external++maven+maven_install.json
git commit -m "Update dependencies: describe changes"
```

## Submitting Changes

### Pull Request Process

1. Ensure your branch is up to date with main
2. Run the full test suite: `make test`
3. Verify the build works: `make build`
4. Update documentation for any new features
5. Update the README.md if the API or usage changes
6. Write clear commit messages following our format
7. Submit a pull request with a detailed description

### Pre-submission Checklist

- [ ] All tests pass (`make test`)
- [ ] Code builds successfully (`make build`)
- [ ] New features have comprehensive tests
- [ ] Documentation is updated
- [ ] Commit messages follow the format
- [ ] No unnecessary files are included

### Commit Message Format

```
type(scope): brief description

Longer description if needed

Fixes #issue-number
```

Types:
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes
- `refactor`: Code refactoring
- `test`: Adding or updating tests
- `chore`: Maintenance tasks

### Example

```
feat(calculator): add power operation

Add exponentiation functionality to the Calculator class
with proper error handling for negative exponents.

Fixes #123
```

## Build Configuration

### Bazel Configuration

The project uses modern Bzlmod (Bazel 8+) configuration:

- `MODULE.bazel`: Dependency management with version locking
- `.bazelrc`: Build optimizations and configurations
- `.bazelrc.user.template`: Personal configuration template

### Personal Configuration

Copy the template and customize for your environment:

```bash
cp .bazelrc.user.template .bazelrc.user
# Edit .bazelrc.user for your preferences
```

## Troubleshooting

### Common Issues

**Java Toolchain Issues (Bazel 8+):**
- Use `make run` instead of `bazel run`
- Use helper scripts: `./run_app.sh`, `./run_tests.sh`

**Build Cache Issues:**
```bash
make clean
make build
```

**Dependency Problems:**
```bash
make generate-lock
bazel build //...
```

## Reporting Issues

When reporting issues, please include:

- Clear description of the problem
- Steps to reproduce the issue
- Expected vs actual behavior
- Environment details:
  - Operating System
  - Java version (`java -version`)
  - Bazel version (`bazel version`)
- Complete error messages or logs
- Relevant configuration files

### Issue Template

```
**Description:**
Brief description of the issue

**Steps to Reproduce:**
1. Step one
2. Step two
3. Step three

**Expected Behavior:**
What should happen

**Actual Behavior:**
What actually happens

**Environment:**
- OS: [e.g., macOS 14.0, Ubuntu 22.04]
- Java: [e.g., OpenJDK 21.0.1]
- Bazel: [e.g., 8.0.0]

**Error Messages:**
```
Paste error messages here
```
```

## Code of Conduct

- Be respectful and inclusive to all contributors
- Focus on constructive feedback and solutions
- Help others learn and grow in their development journey
- Maintain a positive and welcoming environment
- Respect different perspectives and experience levels

## Resources

### Documentation
- [Bazel Documentation](https://bazel.build/docs)
- [Kotlin Rules for Bazel](https://github.com/bazelbuild/rules_kotlin)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)

### Project Structure
- `src/main/kotlin/`: Application source code
- `src/test/kotlin/`: Test source code
- `MODULE.bazel`: Dependency configuration
- `BUILD` files: Build target definitions
- `Makefile`: Development commands

## Questions?

If you have questions about contributing:

- Check existing issues and pull requests
- Review the README.md and Tutorial.md
- Open a discussion issue for general questions
- Look at the project's commit history for examples

Thank you for contributing to Kotlin Bazel Demo!