# JavaSage Project Structure

## Directory Tree

```
JavaSage/
├── pom.xml                          # Parent POM (multi-module)
├── README.md                        # Project overview
├── CHANGELOG.md                     # Version history
├── CONTRIBUTING.md                  # Contribution guidelines
├── se-checklist.md                  # SE principles checklist
│
├── config/
│   └── javasage.yaml                # Main configuration file
│
├── docs/
│   ├── SE-COMPLIANCE.md             # SE checklist compliance document
│   ├── PROJECT-STRUCTURE.md         # This file
│   ├── architecture/
│   │   ├── README.md                # Architecture overview
│   │   └── modules.md               # Module descriptions
│   └── user-guide/
│       ├── README.md                # User guide index
│       ├── quick-start.md           # Getting started
│       ├── cli-reference.md         # CLI commands reference
│       └── configuration.md         # Configuration options
│
├── javasage-api/                    # API Module (interfaces & models)
│   ├── pom.xml
│   └── src/main/java/io/javasage/api/
│       ├── package-info.java
│       ├── config/                  # Configuration DTOs
│       │   ├── package-info.java
│       │   ├── JavaSageConfig.java      # Main configuration
│       │   ├── AnalysisConfig.java      # Analysis settings
│       │   ├── AIConfig.java            # AI service settings
│       │   └── OutputConfig.java        # Output settings
│       ├── exception/               # Exception hierarchy
│       │   ├── JavaSageException.java   # Base exception
│       │   ├── ParseException.java      # Parsing errors
│       │   ├── AnalysisException.java   # Analysis errors
│       │   ├── AIServiceException.java  # AI service errors
│       │   ├── GenerationException.java # Generation errors
│       │   └── ConfigurationException.java
│       ├── model/                   # Immutable data models
│       │   ├── ClassInfo.java           # Class metadata
│       │   ├── MethodInfo.java          # Method metadata
│       │   ├── FieldInfo.java           # Field metadata
│       │   ├── ParameterInfo.java       # Parameter metadata
│       │   ├── PackageInfo.java         # Package metadata
│       │   ├── ProjectInfo.java         # Project metadata
│       │   ├── AnalysisResult.java      # Analysis output
│       │   ├── CodeMetrics.java         # Code metrics
│       │   ├── SourceLocation.java      # Code location tracking
│       │   ├── Relationship.java        # UML relationships
│       │   ├── ClassType.java           # Class/Interface/Enum/Record
│       │   ├── Modifier.java            # Java modifiers
│       │   ├── DiagramType.java         # Diagram types
│       │   └── DocumentationFormat.java # Output formats
│       ├── service/                 # Service interfaces
│       │   ├── CodeAnalyzer.java        # Source analysis
│       │   ├── CommentGenerator.java    # AI comments
│       │   ├── DiagramGenerator.java    # UML diagrams
│       │   ├── DocumentationGenerator.java # Documentation
│       │   ├── LLMProvider.java         # AI/LLM abstraction
│       │   └── ProgressCallback.java    # Progress reporting
│       └── spi/                     # Plugin SPI
│           ├── package-info.java
│           ├── Plugin.java              # Plugin interface
│           ├── PluginContext.java       # Runtime context
│           └── PluginException.java     # Plugin errors
│
├── javasage-core/                   # Core Module (parsing & analysis)
│   ├── pom.xml
│   └── src/main/java/io/javasage/core/
│       ├── parser/                  # (To implement)
│       │   └── JavaSourceParser.java    # JavaParser integration
│       ├── analyzer/                # (To implement)
│       │   └── DefaultCodeAnalyzer.java # CodeAnalyzer impl
│       └── config/                  # (To implement)
│           └── ConfigurationLoader.java # YAML config loader
│
├── javasage-ai/                     # AI Module (Ollama integration)
│   ├── pom.xml
│   └── src/main/
│       ├── java/io/javasage/ai/    # (To implement)
│       │   ├── OllamaProvider.java      # LLMProvider impl
│       │   └── DefaultCommentGenerator.java
│       └── resources/prompts/       # AI prompt templates
│           ├── method-comment.txt       # Method documentation
│           ├── class-summary.txt        # Class documentation
│           ├── package-overview.txt     # Package documentation
│           └── code-explanation.txt     # Code explanation
│
├── javasage-diagram/                # Diagram Module (PlantUML/Mermaid)
│   ├── pom.xml
│   └── src/main/java/io/javasage/diagram/  # (To implement)
│       ├── PlantUmlGenerator.java       # PlantUML impl
│       └── MermaidGenerator.java        # Mermaid impl
│
├── javasage-doc/                    # Documentation Module
│   ├── pom.xml
│   └── src/main/java/io/javasage/doc/   # (To implement)
│       ├── MarkdownGenerator.java       # Markdown impl
│       └── HtmlGenerator.java           # HTML impl
│
└── javasage-cli/                    # CLI Module (Picocli)
    ├── pom.xml
    └── src/main/
        ├── java/io/javasage/cli/   # (To implement)
        │   ├── JavaSageCli.java         # Main entry point
        │   └── commands/                # CLI commands
        │       ├── AnalyzeCommand.java
        │       ├── GenerateCommand.java
        │       └── ConfigCommand.java
        └── resources/messages/
            └── messages.properties      # i18n messages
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

## Package Summary

| Module | Package | Purpose | Status |
|--------|---------|---------|--------|
| `javasage-api` | `io.javasage.api.model` | Immutable data models (14 classes) | ✅ Complete |
| `javasage-api` | `io.javasage.api.service` | Service interfaces (6 interfaces) | ✅ Complete |
| `javasage-api` | `io.javasage.api.config` | Configuration DTOs (4 classes) | ✅ Complete |
| `javasage-api` | `io.javasage.api.spi` | Plugin SPI (3 classes) | ✅ Complete |
| `javasage-api` | `io.javasage.api.exception` | Exception hierarchy (6 classes) | ✅ Complete |
| `javasage-core` | `io.javasage.core.*` | Parsing & analysis | ⏳ Pending |
| `javasage-ai` | `io.javasage.ai.*` | Ollama integration | ⏳ Pending |
| `javasage-diagram` | `io.javasage.diagram.*` | Diagram generation | ⏳ Pending |
| `javasage-doc` | `io.javasage.doc.*` | Documentation output | ⏳ Pending |
| `javasage-cli` | `io.javasage.cli.*` | Command-line interface | ⏳ Pending |

## File Count Summary

| Category | Count |
|----------|-------|
| Java source files | 33 |
| Configuration files | 2 |
| Documentation files | 10 |
| POM files | 7 |
| Resource files | 5 |
| **Total** | **57** |

## API Module Details (Complete)

### Models (14 classes)
- `ClassInfo` - Class/interface/enum metadata with Builder
- `MethodInfo` - Method metadata with parameters, return type
- `FieldInfo` - Field metadata with type, modifiers
- `ParameterInfo` - Method parameter with varargs support
- `PackageInfo` - Package metadata with classes list
- `ProjectInfo` - Project-level aggregation
- `AnalysisResult` - Analysis output with metrics
- `CodeMetrics` - LOC, complexity, comment ratio
- `SourceLocation` - File/line/column tracking
- `Relationship` - UML relationships (inheritance, etc.)
- `ClassType` - Enum: CLASS, INTERFACE, ENUM, RECORD, ANNOTATION
- `Modifier` - Enum: PUBLIC, PRIVATE, STATIC, FINAL, etc.
- `DiagramType` - Enum: CLASS, PACKAGE, SEQUENCE, DEPENDENCY
- `DocumentationFormat` - Enum: MARKDOWN, HTML, TEXT, etc.

### Services (6 interfaces)
- `CodeAnalyzer` - Source code analysis
- `CommentGenerator` - AI-powered documentation
- `DiagramGenerator` - UML diagram generation
- `DocumentationGenerator` - Documentation output
- `LLMProvider` - AI/LLM service abstraction
- `ProgressCallback` - Progress reporting

### Configuration (4 classes)
- `JavaSageConfig` - Main configuration root
- `AnalysisConfig` - Analysis settings
- `AIConfig` - AI service settings
- `OutputConfig` - Output settings

### SPI (3 classes)
- `Plugin` - Plugin lifecycle interface
- `PluginContext` - Runtime context for plugins
- `PluginException` - Plugin error handling

### Exceptions (6 classes)
- `JavaSageException` - Base exception
- `ParseException` - Parsing errors with location
- `AnalysisException` - Analysis failures
- `AIServiceException` - AI service errors (retriable flag)
- `GenerationException` - Output generation errors
- `ConfigurationException` - Configuration errors
