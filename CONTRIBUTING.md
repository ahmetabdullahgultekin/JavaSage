# Contributing to JavaSage

Thank you for your interest in contributing to JavaSage! This document provides guidelines and information for
contributors.

## Table of Contents

- [Code of Conduct](#code-of-conduct)
- [Getting Started](#getting-started)
- [Development Setup](#development-setup)
- [Coding Standards](#coding-standards)
- [Commit Guidelines](#commit-guidelines)
- [Pull Request Process](#pull-request-process)
- [Testing Requirements](#testing-requirements)
- [Documentation](#documentation)

---

## Code of Conduct

- Be respectful and inclusive
- Focus on constructive feedback
- Help others learn and grow
- Maintain a professional environment

---

## Getting Started

### Prerequisites

- Java 21 or higher
- Maven 3.9 or higher
- Git
- (Optional) Ollama for AI features

### Fork and Clone

```bash
# Fork the repository on GitHub, then:
git clone https://github.com/YOUR_USERNAME/javasage.git
cd javasage
git remote add upstream https://github.com/ORIGINAL_OWNER/javasage.git
```

### Build the Project

```bash
mvn clean install
```

### Run Tests

```bash
mvn test
```

---

## Development Setup

### IDE Configuration

We recommend IntelliJ IDEA or VS Code with Java extensions.

#### IntelliJ IDEA

1. Open the project as a Maven project
2. Import code style from `config/ide/intellij-code-style.xml`
3. Enable "Optimize imports on the fly"

#### VS Code

1. Install "Extension Pack for Java"
2. Open the project folder
3. Maven will be detected automatically

### Project Structure

```
javasage/
├── javasage-api/        # Public interfaces
├── javasage-core/       # Core engine
├── javasage-ai/         # AI integration
├── javasage-diagram/    # Diagram generation
├── javasage-doc/        # Documentation output
├── javasage-cli/        # Command-line interface
└── javasage-distribution/ # Packaging
```

---

## Coding Standards

We follow strict coding standards based on our [SE Checklist](se-checklist.md).

### SOLID Principles

- **Single Responsibility**: Each class has one reason to change
- **Open/Closed**: Open for extension, closed for modification
- **Liskov Substitution**: Subtypes must be substitutable
- **Interface Segregation**: Small, focused interfaces
- **Dependency Inversion**: Depend on abstractions

### Code Style

```java
// DO: Meaningful names
public class ProjectAnalyzer { }
public void analyzeSourceFiles(Path sourcePath) { }

// DON'T: Cryptic names
public class PA { }
public void proc(Path p) { }
```

```java
// DO: Small, focused methods
public AnalysisResult analyze(Project project) {
    List<JavaFile> files = scanFiles(project);
    List<ClassInfo> classes = parseClasses(files);
    return buildResult(classes);
}

// DON'T: Large methods doing multiple things
public AnalysisResult analyze(Project project) {
    // 200 lines of mixed responsibilities
}
```

### No Hardcoding

```java
// DO: Use configuration
private final String modelName;

public AIService(AIConfiguration config) {
    this.modelName = config.getModelName();
}

// DON'T: Hardcode values
public AIService() {
    this.modelName = "qwen2.5-coder:7b"; // Bad! Use configuration instead
}
```

### Documentation

```java
/**
 * Analyzes Java source files and extracts structural information.
 *
 * <p>This analyzer uses JavaParser to build an AST and extracts
 * class, method, and field information for documentation generation.
 *
 * @see ClassInfo
 * @see MethodInfo
 */
public class StructureAnalyzer implements CodeAnalyzer {
    // ...
}
```

---

## Commit Guidelines

### Commit Message Format

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Types

- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation only
- `style`: Code style (formatting, no code change)
- `refactor`: Code refactoring
- `test`: Adding or updating tests
- `chore`: Build, CI, or tooling changes

### Examples

```
feat(ai): add support for streaming responses

Implement streaming response handling for Ollama API to improve
perceived performance for long-running AI operations.

Closes #123
```

```
fix(parser): handle nested anonymous classes correctly

Anonymous classes inside method bodies were not being parsed
correctly, causing NPE during analysis.

Fixes #456
```

### Rules

- Use imperative mood ("add" not "added")
- First line max 72 characters
- Reference issues when applicable
- Explain "why" in body, not "what"

---

## Pull Request Process

### Before Submitting

1. **Update your fork**
   ```bash
   git fetch upstream
   git rebase upstream/main
   ```

2. **Run all checks**
   ```bash
   mvn clean verify
   ```

3. **Ensure tests pass**
   ```bash
   mvn test
   ```

4. **Check code style**
   ```bash
   mvn checkstyle:check
   ```

### PR Checklist

- [ ] Code follows project coding standards
- [ ] Tests added for new functionality
- [ ] All tests pass
- [ ] Documentation updated if needed
- [ ] Commit messages follow guidelines
- [ ] No hardcoded values
- [ ] No security vulnerabilities introduced

### Review Process

1. Submit PR with clear description
2. Automated checks must pass
3. At least one maintainer review required
4. Address feedback promptly
5. Squash commits if requested
6. Maintainer merges after approval

---

## Testing Requirements

### Unit Tests

- Test all public methods
- Use meaningful test names
- Follow AAA pattern (Arrange, Act, Assert)
- Mock external dependencies

```java
@Test
void analyzeProject_withValidSource_returnsAnalysisResult() {
    // Arrange
    Path sourcePath = Path.of("src/test/resources/sample-project");
    ProjectAnalyzer analyzer = new ProjectAnalyzer(config);

    // Act
    AnalysisResult result = analyzer.analyze(sourcePath);

    // Assert
    assertThat(result).isNotNull();
    assertThat(result.getClasses()).hasSize(5);
}
```

### Integration Tests

- Test module interactions
- Use test containers if needed
- Clean up resources after tests

### Test Coverage

- Aim for 80%+ line coverage
- Focus on business logic coverage
- Don't chase 100% blindly

---

## Documentation

### When to Update Docs

- Adding new features
- Changing configuration options
- Modifying public APIs
- Fixing unclear documentation

### Documentation Locations

| Type            | Location                |
|-----------------|-------------------------|
| User Guide      | `docs/user-guide/`      |
| Architecture    | `docs/architecture/`    |
| API Reference   | `docs/api/`             |
| Developer Guide | `docs/developer-guide/` |

### JavaDoc Requirements

- All public classes and interfaces
- All public methods
- Parameter and return descriptions
- Example usage for complex APIs

---

## Questions?

- Open an issue for questions
- Check existing issues first
- Provide context and examples

Thank you for contributing to JavaSage!
