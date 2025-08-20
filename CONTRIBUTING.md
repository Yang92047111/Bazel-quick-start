# Contributing to Kotlin Bazel Demo

Thank you for your interest in contributing to this project! This document provides guidelines for contributing.

## Getting Started

1. Fork the repository
2. Clone your fork locally
3. Create a new branch for your feature or bug fix
4. Make your changes
5. Test your changes
6. Submit a pull request

## Development Setup

### Prerequisites

- Java 11 or later
- Bazel 6.0+ installed
- Git

### Building the Project

```bash
# Clone the repository
git clone https://github.com/your-username/kotlin-bazel-demo.git
cd kotlin-bazel-demo

# Build the project
bazel build //...

# Run the application
./run_app.sh

# Build tests
./run_tests.sh
```

## Code Style

- Follow Kotlin coding conventions
- Use meaningful variable and function names
- Add comments for complex logic
- Keep functions small and focused

## Testing

- Write unit tests for new functionality
- Ensure all existing tests pass
- Add integration tests where appropriate
- Test both positive and negative cases

## Submitting Changes

### Pull Request Process

1. Update the README.md if needed
2. Update documentation for any new features
3. Ensure all tests pass
4. Make sure your code follows the project's style guidelines
5. Write a clear commit message describing your changes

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

## Reporting Issues

When reporting issues, please include:

- Clear description of the problem
- Steps to reproduce
- Expected vs actual behavior
- Environment details (OS, Java version, Bazel version)
- Error messages or logs

## Code of Conduct

- Be respectful and inclusive
- Focus on constructive feedback
- Help others learn and grow
- Maintain a positive environment

## Questions?

If you have questions about contributing, feel free to:

- Open an issue for discussion
- Check existing issues and pull requests
- Review the project documentation

Thank you for contributing!