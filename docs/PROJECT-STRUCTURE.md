# JavaSage Project Structure

## Directory Tree

```
JavaSage/
├── pom.xml                              # Parent POM (multi-module)
├── README.md                            # Project overview
├── CHANGELOG.md                         # Version history
├── CONTRIBUTING.md                      # Contribution guidelines
├── se-checklist.md                      # SE principles checklist
├── .gitignore                           # Git ignore rules
│
├── config/
│   └── javasage.yaml                    # Main configuration file
│
├── docs/
│   ├── SE-COMPLIANCE.md                 # SE checklist compliance
│   ├── PROJECT-STRUCTURE.md             # This file
│   ├── architecture/
│   │   ├── README.md                    # Architecture overview
│   │   └── modules.md                   # Module descriptions
│   └── user-guide/
│       ├── README.md                    # User guide index
│       ├── quick-start.md               # Getting started
│       ├── cli-reference.md             # CLI commands reference
│       └── configuration.md             # Configuration options
│
├── javasage-api/                        # API Module (interfaces & models)
│   ├── pom.xml
│   └── src/
│       ├── main/java/io/javasage/api/
│       │   ├── package-info.java
│       │   ├── config/                  # Configuration DTOs
│       │   │   ├── package-info.java
│       │   │   ├── JavaSageConfig.java
│       │   │   ├── AnalysisConfig.java
│       │   │   ├── AIConfig.java
│       │   │   └── OutputConfig.java
│       │   ├── exception/               # Exception hierarchy
│       │   │   ├── package-info.java
│       │   │   ├── JavaSageException.java
│       │   │   ├── ParseException.java
│       │   │   ├── AnalysisException.java
│       │   │   ├── AIServiceException.java
│       │   │   ├── GenerationException.java
│       │   │   └── ConfigurationException.java
│       │   ├── model/                   # Immutable data models
│       │   │   ├── package-info.java
│       │   │   ├── ClassInfo.java
│       │   │   ├── MethodInfo.java
│       │   │   ├── FieldInfo.java
│       │   │   ├── ParameterInfo.java
│       │   │   ├── PackageInfo.java
│       │   │   ├── ProjectInfo.java
│       │   │   ├── AnalysisResult.java
│       │   │   ├── CodeMetrics.java
│       │   │   ├── SourceLocation.java
│       │   │   ├── Relationship.java
│       │   │   ├── ClassType.java
│       │   │   ├── Modifier.java
│       │   │   ├── DiagramType.java
│       │   │   └── DocumentationFormat.java
│       │   ├── service/                 # Service interfaces
│       │   │   ├── package-info.java
│       │   │   ├── CodeAnalyzer.java
│       │   │   ├── CommentGenerator.java
│       │   │   ├── DiagramGenerator.java
│       │   │   ├── DocumentationGenerator.java
│       │   │   ├── LLMProvider.java
│       │   │   └── ProgressCallback.java
│       │   └── spi/                     # Plugin SPI
│       │       ├── package-info.java
│       │       ├── Plugin.java
│       │       ├── PluginContext.java
│       │       └── PluginException.java
│       └── test/
│           ├── java/io/javasage/api/   # Unit tests (to implement)
│           │   ├── model/
│           │   ├── service/
│           │   └── config/
│           └── resources/
│
├── javasage-core/                       # Core Module (parsing & analysis)
│   ├── pom.xml
│   └── src/
│       ├── main/java/io/javasage/core/
│       │   ├── package-info.java
│       │   ├── parser/                  # Java source parsing
│       │   │   └── JavaSourceParser.java    # (to implement)
│       │   ├── analyzer/                # Code analysis
│       │   │   └── DefaultCodeAnalyzer.java # (to implement)
│       │   └── config/                  # Configuration
│       │       └── ConfigurationLoader.java # (to implement)
│       └── test/
│           ├── java/io/javasage/core/  # Unit tests
│           └── resources/
│
├── javasage-ai/                         # AI Module (Ollama integration)
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/io/javasage/ai/
│       │   │   ├── package-info.java
│       │   │   ├── OllamaProvider.java      # (to implement)
│       │   │   └── DefaultCommentGenerator.java # (to implement)
│       │   └── resources/prompts/       # AI prompt templates
│       │       ├── method-comment.txt
│       │       ├── class-summary.txt
│       │       ├── package-overview.txt
│       │       └── code-explanation.txt
│       └── test/
│           ├── java/io/javasage/ai/    # Unit tests
│           └── resources/
│
├── javasage-diagram/                    # Diagram Module (PlantUML/Mermaid)
│   ├── pom.xml
│   └── src/
│       ├── main/java/io/javasage/diagram/
│       │   ├── package-info.java
│       │   ├── PlantUmlGenerator.java       # (to implement)
│       │   └── MermaidGenerator.java        # (to implement)
│       └── test/
│           ├── java/io/javasage/diagram/   # Unit tests
│           └── resources/
│
├── javasage-doc/                        # Documentation Module
│   ├── pom.xml
│   └── src/
│       ├── main/java/io/javasage/doc/
│       │   ├── package-info.java
│       │   ├── MarkdownGenerator.java       # (to implement)
│       │   └── HtmlGenerator.java           # (to implement)
│       └── test/
│           ├── java/io/javasage/doc/   # Unit tests
│           └── resources/
│
└── javasage-cli/                        # CLI Module (Picocli)
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/io/javasage/cli/
        │   │   ├── package-info.java
        │   │   ├── JavaSageCli.java         # (to implement)
        │   │   └── commands/
        │   │       ├── AnalyzeCommand.java  # (to implement)
        │   │       ├── GenerateCommand.java # (to implement)
        │   │       └── ConfigCommand.java   # (to implement)
        │   └── resources/
        │       ├── logback.xml              # Logging configuration
        │       └── messages/
        │           └── messages.properties  # i18n messages
        └── test/
            ├── java/io/javasage/cli/   # Unit tests
            └── resources/
```

## Module Dependency Graph

```
                    ┌─────────────────┐
                    │  javasage-cli   │
                    │   (Picocli)     │
                    └────────┬────────┘
                             │
         ┌───────────────────┼───────────────────┐
         │                   │                   │
         ▼                   ▼                   ▼
┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
│  javasage-doc   │ │javasage-diagram │ │  javasage-ai    │
│  (Markdown/HTML)│ │ (PlantUML/Mmd)  │ │   (Ollama)      │
└────────┬────────┘ └────────┬────────┘ └────────┬────────┘
         │                   │                   │
         └───────────────────┼───────────────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │  javasage-core  │
                    │  (JavaParser)   │
                    └────────┬────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │  javasage-api   │
                    │ (Interfaces)    │
                    └─────────────────┘
```

## SE-Checklist Compliance Status

### Structural Compliance

| Requirement | Status | Notes |
|-------------|--------|-------|
| Standard Maven layout | ✅ | `src/main/java`, `src/test/java` in all modules |
| Package naming | ✅ | `io.javasage.<module>.*` |
| Package documentation | ✅ | All packages have `package-info.java` |
| Test structure | ✅ | Mirror of main structure in test folders |
| Configuration externalized | ✅ | `config/javasage.yaml` |
| Logging configured | ✅ | `logback.xml` in CLI module |
| i18n messages | ✅ | `messages.properties` in CLI |

### Code Organization

| Principle | Implementation |
|-----------|----------------|
| **Separation of Concerns** | Each module has single responsibility |
| **High Cohesion** | Related classes grouped in packages |
| **Low Coupling** | Dependencies flow downward only |
| **API Stability** | All public contracts in `javasage-api` |

## Package Summary

| Module | Package | Purpose | Classes | Status |
|--------|---------|---------|---------|--------|
| `javasage-api` | `io.javasage.api.model` | Data models | 14 | ✅ Complete |
| `javasage-api` | `io.javasage.api.service` | Service interfaces | 6 | ✅ Complete |
| `javasage-api` | `io.javasage.api.config` | Config DTOs | 4 | ✅ Complete |
| `javasage-api` | `io.javasage.api.spi` | Plugin SPI | 3 | ✅ Complete |
| `javasage-api` | `io.javasage.api.exception` | Exceptions | 6 | ✅ Complete |
| `javasage-core` | `io.javasage.core.parser` | Parsing | 0 | ⏳ Pending |
| `javasage-core` | `io.javasage.core.analyzer` | Analysis | 0 | ⏳ Pending |
| `javasage-core` | `io.javasage.core.config` | Config loading | 0 | ⏳ Pending |
| `javasage-ai` | `io.javasage.ai` | Ollama | 0 | ⏳ Pending |
| `javasage-diagram` | `io.javasage.diagram` | Diagrams | 0 | ⏳ Pending |
| `javasage-doc` | `io.javasage.doc` | Documentation | 0 | ⏳ Pending |
| `javasage-cli` | `io.javasage.cli` | CLI | 0 | ⏳ Pending |

## File Count Summary

| Category | Count |
|----------|-------|
| Java source files (API) | 39 |
| Java source files (other modules) | 6 package-info |
| Configuration files | 3 |
| Documentation files | 11 |
| POM files | 7 |
| Resource files | 6 |
| **Total** | **72** |

## API Module Details

### Models (14 classes)

| Class | Description | Pattern |
|-------|-------------|---------|
| `ClassInfo` | Class/interface/enum metadata | Builder, toBuilder() |
| `MethodInfo` | Method with parameters, return type | Builder, toBuilder() |
| `FieldInfo` | Field with type, modifiers | Builder, toBuilder() |
| `ParameterInfo` | Method parameter, varargs | Builder, of() |
| `PackageInfo` | Package with classes list | Builder, toBuilder() |
| `ProjectInfo` | Project-level aggregation | Builder, toBuilder() |
| `AnalysisResult` | Analysis output with metrics | Builder, toBuilder() |
| `CodeMetrics` | LOC, complexity, comment ratio | Builder, toBuilder() |
| `SourceLocation` | File/line/column tracking | Builder, of() |
| `Relationship` | UML relationships | Builder, factory methods |
| `ClassType` | CLASS, INTERFACE, ENUM, RECORD | Enum with lookup |
| `Modifier` | PUBLIC, PRIVATE, STATIC, etc. | Enum with lookup |
| `DiagramType` | CLASS, PACKAGE, SEQUENCE | Enum with lookup |
| `DocumentationFormat` | MARKDOWN, HTML, TEXT | Enum with lookup |

### Services (6 interfaces)

| Interface | Methods | Purpose |
|-----------|---------|---------|
| `CodeAnalyzer` | 3 | Source code analysis |
| `CommentGenerator` | 6 | AI-powered comments |
| `DiagramGenerator` | 7 | UML diagram generation |
| `DocumentationGenerator` | 6 | Documentation output |
| `LLMProvider` | 8 | AI/LLM abstraction |
| `ProgressCallback` | 1 | Progress reporting |

### Configuration (4 classes)

| Class | Description |
|-------|-------------|
| `JavaSageConfig` | Main configuration root |
| `AnalysisConfig` | Analysis settings (patterns, depth) |
| `AIConfig` | AI service settings (model, timeout) |
| `OutputConfig` | Output settings (formats, directories) |

### SPI (3 classes)

| Class | Description |
|-------|-------------|
| `Plugin` | Plugin lifecycle interface |
| `PluginContext` | Runtime context for plugins |
| `PluginException` | Plugin error handling |

### Exceptions (6 classes)

| Exception | When Thrown |
|-----------|-------------|
| `JavaSageException` | Base exception |
| `ParseException` | Syntax errors (with location) |
| `AnalysisException` | Analysis failures |
| `AIServiceException` | AI errors (with retriable flag) |
| `GenerationException` | Output generation errors |
| `ConfigurationException` | Config errors |

## Implementation Checklist

### Phase 1: Core (Parsing)
- [ ] `JavaSourceParser` - Parse Java files to AST
- [ ] `DefaultCodeAnalyzer` - Implement CodeAnalyzer
- [ ] `ConfigurationLoader` - Load YAML config

### Phase 2: AI Integration
- [ ] `OllamaProvider` - Implement LLMProvider for Ollama
- [ ] `DefaultCommentGenerator` - Implement CommentGenerator

### Phase 3: Output Generation
- [ ] `PlantUmlGenerator` - Generate PlantUML diagrams
- [ ] `MermaidGenerator` - Generate Mermaid diagrams
- [ ] `MarkdownGenerator` - Generate Markdown docs
- [ ] `HtmlGenerator` - Generate HTML docs

### Phase 4: CLI
- [ ] `JavaSageCli` - Main entry point
- [ ] `AnalyzeCommand` - Analyze command
- [ ] `GenerateCommand` - Generate command
- [ ] `ConfigCommand` - Config command

### Phase 5: Testing
- [ ] Unit tests for all model classes
- [ ] Unit tests for service implementations
- [ ] Integration tests for CLI
- [ ] Test coverage > 80%
