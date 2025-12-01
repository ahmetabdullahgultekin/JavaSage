# JavaSage Architecture

This document describes the architecture of JavaSage, a modular, security-first Java documentation tool.

## Table of Contents

- [Overview](#overview)
- [Design Principles](#design-principles)
- [System Architecture](#system-architecture)
- [Module Structure](#module-structure)
- [Data Flow](#data-flow)
- [Security Architecture](#security-architecture)
- [Configuration Architecture](#configuration-architecture)
- [Plugin Architecture](#plugin-architecture)

---

## Overview

JavaSage follows a **Pipeline Architecture** with **Plugin Support**, designed for:

- **Modularity**: Clear separation of concerns
- **Extensibility**: Easy to add new features
- **Security**: 100% local processing
- **Testability**: Each component independently testable

### Architecture Style

We chose **Pipeline Architecture** over Hexagonal Architecture because:

1. JavaSage is fundamentally a processing pipeline (parse → analyze → generate)
2. The "domain" IS the infrastructure (parsing, file I/O)
3. This pattern is proven by similar tools (Checkstyle, PMD, SpotBugs)

---

## Design Principles

### SOLID Compliance

| Principle | Application |
|-----------|-------------|
| **Single Responsibility** | Each module/class has one reason to change |
| **Open/Closed** | Extend via plugins without modifying core |
| **Liskov Substitution** | All implementations are interchangeable |
| **Interface Segregation** | Small, focused interfaces |
| **Dependency Inversion** | Depend on abstractions (interfaces) |

### Additional Principles

- **DRY**: No code duplication, externalized configuration
- **KISS**: Simple, straightforward implementations
- **YAGNI**: Build only what's needed now
- **Composition over Inheritance**: Prefer composition
- **Fail Fast**: Validate early, fail with clear messages

---

## System Architecture

### High-Level Overview

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           JAVASAGE SYSTEM                                │
│                                                                          │
│  ┌─────────────────────────────────────────────────────────────────┐    │
│  │                        CLI INTERFACE                             │    │
│  │                      (javasage-cli)                              │    │
│  └─────────────────────────────┬───────────────────────────────────┘    │
│                                │                                         │
│  ┌─────────────────────────────▼───────────────────────────────────┐    │
│  │                     ORCHESTRATION LAYER                          │    │
│  │                                                                  │    │
│  │   ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐    │    │
│  │   │   Config    │  │   Plugin    │  │   Pipeline          │    │    │
│  │   │   Loader    │  │   Registry  │  │   Coordinator       │    │    │
│  │   └─────────────┘  └─────────────┘  └─────────────────────┘    │    │
│  │                                                                  │    │
│  └─────────────────────────────┬───────────────────────────────────┘    │
│                                │                                         │
│  ┌─────────────────────────────▼───────────────────────────────────┐    │
│  │                      PROCESSING PIPELINE                         │    │
│  │                                                                  │    │
│  │   ┌────────┐    ┌────────┐    ┌────────┐    ┌────────┐         │    │
│  │   │ PARSE  │───►│ANALYZE │───►│ENHANCE │───►│ OUTPUT │         │    │
│  │   │        │    │        │    │  (AI)  │    │        │         │    │
│  │   │  core  │    │  core  │    │   ai   │    │doc/diag│         │    │
│  │   └────────┘    └────────┘    └────────┘    └────────┘         │    │
│  │                                                                  │    │
│  └──────────────────────────────────────────────────────────────────┘    │
│                                                                          │
│  ┌──────────────────────────────────────────────────────────────────┐   │
│  │                       INFRASTRUCTURE                              │   │
│  │                                                                   │   │
│  │   ┌───────────┐  ┌───────────┐  ┌───────────┐  ┌───────────┐   │   │
│  │   │   File    │  │  Ollama   │  │ PlantUML  │  │ Template  │   │   │
│  │   │  System   │  │  Client   │  │  Engine   │  │  Engine   │   │   │
│  │   └───────────┘  └───────────┘  └───────────┘  └───────────┘   │   │
│  │                                                                   │   │
│  └───────────────────────────────────────────────────────────────────┘   │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

### Component Interaction

```
┌──────────┐     ┌──────────┐     ┌──────────┐     ┌──────────┐
│   CLI    │────►│  Config  │────►│ Pipeline │────►│  Output  │
│          │     │  Loader  │     │Coordinator│    │  Writer  │
└──────────┘     └──────────┘     └──────────┘     └──────────┘
                                        │
                      ┌─────────────────┼─────────────────┐
                      │                 │                 │
                      ▼                 ▼                 ▼
               ┌──────────┐      ┌──────────┐      ┌──────────┐
               │  Parser  │      │ Analyzer │      │    AI    │
               │          │      │          │      │ Service  │
               └──────────┘      └──────────┘      └──────────┘
```

---

## Module Structure

### Module Dependency Graph

```
                         ┌─────────────────┐
                         │   javasage-api  │
                         │   (interfaces)  │
                         └────────┬────────┘
                                  │
            ┌─────────────────────┼─────────────────────┐
            │                     │                     │
            ▼                     ▼                     ▼
    ┌──────────────┐      ┌──────────────┐      ┌──────────────┐
    │javasage-core │      │ javasage-ai  │      │javasage-     │
    │  (parsing)   │      │   (LLM)      │      │   diagram    │
    └──────┬───────┘      └──────┬───────┘      └──────┬───────┘
            │                     │                     │
            │              ┌──────┴───────┐            │
            │              ▼              │            │
            │      ┌──────────────┐       │            │
            │      │ javasage-doc │       │            │
            │      │  (output)    │       │            │
            │      └──────┬───────┘       │            │
            │             │               │            │
            └─────────────┼───────────────┼────────────┘
                          ▼               │
                  ┌──────────────┐        │
                  │ javasage-cli │◄───────┘
                  │  (command)   │
                  └──────┬───────┘
                         ▼
              ┌────────────────────┐
              │javasage-distribution│
              │   (packaging)      │
              └────────────────────┘
```

### Module Responsibilities

| Module | Responsibility | Dependencies |
|--------|----------------|--------------|
| `javasage-api` | Public interfaces, DTOs, exceptions | None |
| `javasage-core` | Parsing, analysis, configuration | api, JavaParser |
| `javasage-ai` | LLM integration, prompt management | api, LangChain4j/OkHttp |
| `javasage-diagram` | Diagram generation | api, PlantUML |
| `javasage-doc` | Documentation output | api, Mustache |
| `javasage-cli` | Command-line interface | All above, Picocli |
| `javasage-distribution` | Assembly and packaging | All above |

---

## Data Flow

### Main Processing Flow

```
                    ┌─────────────────────────────────────────┐
                    │              USER INPUT                  │
                    │  javasage analyze --source ./myproject   │
                    └─────────────────────┬───────────────────┘
                                          │
                                          ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ STAGE 1: INITIALIZATION                                                  │
│                                                                          │
│  ┌────────────────┐    ┌────────────────┐    ┌────────────────┐        │
│  │ Parse CLI Args │───►│  Load Config   │───►│ Initialize     │        │
│  │                │    │  (YAML)        │    │ Components     │        │
│  └────────────────┘    └────────────────┘    └────────────────┘        │
│                                                                          │
└─────────────────────────────────────────────┬───────────────────────────┘
                                              │
                                              ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ STAGE 2: PARSING                                                         │
│                                                                          │
│  ┌────────────────┐    ┌────────────────┐    ┌────────────────┐        │
│  │ Scan Source    │───►│ Parse Java     │───►│ Build Project  │        │
│  │ Directory      │    │ Files (AST)    │    │ Model          │        │
│  └────────────────┘    └────────────────┘    └────────────────┘        │
│                                                                          │
│  Input: Source path                                                      │
│  Output: ProjectInfo with ClassInfo, MethodInfo, etc.                   │
│                                                                          │
└─────────────────────────────────────────────┬───────────────────────────┘
                                              │
                                              ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ STAGE 3: ANALYSIS                                                        │
│                                                                          │
│  ┌────────────────┐    ┌────────────────┐    ┌────────────────┐        │
│  │ Analyze        │───►│ Calculate      │───►│ Detect         │        │
│  │ Dependencies   │    │ Metrics        │    │ Patterns       │        │
│  └────────────────┘    └────────────────┘    └────────────────┘        │
│                                                                          │
│  Input: ProjectInfo                                                      │
│  Output: AnalysisResult with metrics, dependencies, patterns            │
│                                                                          │
└─────────────────────────────────────────────┬───────────────────────────┘
                                              │
                                              ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ STAGE 4: AI ENHANCEMENT (Optional)                                       │
│                                                                          │
│  ┌────────────────┐    ┌────────────────┐    ┌────────────────┐        │
│  │ Prepare        │───►│ Call Ollama    │───►│ Parse AI       │        │
│  │ Prompts        │    │ (localhost)    │    │ Responses      │        │
│  └────────────────┘    └────────────────┘    └────────────────┘        │
│                                                                          │
│  Input: AnalysisResult + Prompt Templates                               │
│  Output: Enhanced AnalysisResult with AI-generated comments             │
│                                                                          │
└─────────────────────────────────────────────┬───────────────────────────┘
                                              │
                                              ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ STAGE 5: OUTPUT GENERATION                                               │
│                                                                          │
│  ┌────────────────┐    ┌────────────────┐    ┌────────────────┐        │
│  │ Generate       │    │ Generate       │    │ Write          │        │
│  │ Diagrams       │───►│ Documentation  │───►│ Files          │        │
│  │ (PlantUML)     │    │ (HTML/MD)      │    │                │        │
│  └────────────────┘    └────────────────┘    └────────────────┘        │
│                                                                          │
│  Input: Enhanced AnalysisResult                                         │
│  Output: Documentation files, diagram images                            │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

### Data Models

```
ProjectInfo
├── name: String
├── basePath: Path
├── packages: List<PackageInfo>
│   └── PackageInfo
│       ├── name: String
│       ├── classes: List<ClassInfo>
│       └── subPackages: List<PackageInfo>
└── metadata: ProjectMetadata

ClassInfo
├── name: String
├── qualifiedName: String
├── type: ClassType (CLASS, INTERFACE, ENUM, RECORD)
├── modifiers: Set<Modifier>
├── fields: List<FieldInfo>
├── methods: List<MethodInfo>
├── constructors: List<ConstructorInfo>
├── annotations: List<AnnotationInfo>
├── superClass: String (nullable)
├── interfaces: List<String>
└── innerClasses: List<ClassInfo>

MethodInfo
├── name: String
├── returnType: String
├── parameters: List<ParameterInfo>
├── modifiers: Set<Modifier>
├── annotations: List<AnnotationInfo>
├── body: String
├── javadoc: String (nullable)
└── generatedComment: String (nullable, AI-generated)

AnalysisResult
├── project: ProjectInfo
├── metrics: CodeMetrics
├── dependencies: DependencyGraph
├── patterns: List<DetectedPattern>
└── issues: List<CodeIssue>
```

---

## Security Architecture

### Security Principles

1. **No External Connections**: All processing local
2. **No Telemetry**: Zero data collection
3. **Configurable Restrictions**: Whitelist allowed hosts
4. **Audit Logging**: Track all operations

### Network Security

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        SECURITY BOUNDARY                                 │
│                                                                          │
│  ┌─────────────┐        ┌─────────────┐        ┌─────────────┐         │
│  │  JavaSage   │───────►│  Security   │───────►│   Ollama    │         │
│  │    CLI      │        │   Filter    │        │ (localhost) │         │
│  └─────────────┘        └─────────────┘        └─────────────┘         │
│                               │                                          │
│                               │ BLOCKED                                  │
│                               ▼                                          │
│                        ┌─────────────┐                                  │
│                        │  External   │ ❌                                │
│                        │  Networks   │                                  │
│                        └─────────────┘                                  │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

### Allowed Connections (Default)

| Host | Port | Purpose |
|------|------|---------|
| `localhost` | 11434 | Ollama API |
| `127.0.0.1` | 11434 | Ollama API |
| `::1` | 11434 | Ollama API (IPv6) |

Additional intranet hosts can be configured in `javasage.yaml`.

---

## Configuration Architecture

### Configuration Hierarchy

```
┌─────────────────────────────────────────────────────────────────────────┐
│                     CONFIGURATION LAYERS                                 │
│                                                                          │
│  Priority (highest to lowest):                                          │
│                                                                          │
│  1. ┌─────────────────────────────────────────────────────────────┐    │
│     │  Command Line Arguments                                      │    │
│     │  --source, --output, --ai-enabled, etc.                     │    │
│     └─────────────────────────────────────────────────────────────┘    │
│                                    │                                     │
│  2. ┌─────────────────────────────▼───────────────────────────────┐    │
│     │  Environment Variables                                       │    │
│     │  JAVASAGE_OLLAMA_ENDPOINT, JAVASAGE_MODEL, etc.             │    │
│     └─────────────────────────────────────────────────────────────┘    │
│                                    │                                     │
│  3. ┌─────────────────────────────▼───────────────────────────────┐    │
│     │  Project Configuration (./javasage.yaml)                     │    │
│     │  Project-specific settings                                   │    │
│     └─────────────────────────────────────────────────────────────┘    │
│                                    │                                     │
│  4. ┌─────────────────────────────▼───────────────────────────────┐    │
│     │  User Configuration (~/.javasage/config.yaml)                │    │
│     │  User-wide defaults                                          │    │
│     └─────────────────────────────────────────────────────────────┘    │
│                                    │                                     │
│  5. ┌─────────────────────────────▼───────────────────────────────┐    │
│     │  Default Configuration (bundled in JAR)                      │    │
│     │  Sensible defaults                                           │    │
│     └─────────────────────────────────────────────────────────────┘    │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

### Configuration Categories

| Category | File/Section | Purpose |
|----------|--------------|---------|
| Security | `security.*` | Allowed hosts, telemetry |
| AI | `ai.*` | Ollama settings, model, prompts |
| Analysis | `analysis.*` | Parser settings, include/exclude |
| Diagrams | `diagrams.*` | PlantUML, Mermaid settings |
| Documentation | `documentation.*` | Output formats, templates |
| CLI | `cli.*` | Verbosity, colors |
| Logging | `logging.*` | Log levels, file paths |

---

## Plugin Architecture

### Plugin System (ServiceLoader SPI)

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        PLUGIN ARCHITECTURE                               │
│                                                                          │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                      PLUGIN REGISTRY                             │   │
│  │                                                                  │   │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐             │   │
│  │  │ Analyzer    │  │ Generator   │  │ Formatter   │             │   │
│  │  │ Plugins     │  │ Plugins     │  │ Plugins     │             │   │
│  │  └─────────────┘  └─────────────┘  └─────────────┘             │   │
│  │                                                                  │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                    │                                     │
│                    ServiceLoader.load()                                  │
│                                    │                                     │
│  ┌─────────────────────────────────▼───────────────────────────────┐   │
│  │                     PLUGIN INTERFACE                             │   │
│  │                                                                  │   │
│  │  public interface JavaSagePlugin {                               │   │
│  │      String getName();                                           │   │
│  │      String getVersion();                                        │   │
│  │      void initialize(PluginContext context);                     │   │
│  │      void shutdown();                                            │   │
│  │  }                                                               │   │
│  │                                                                  │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                          │
│  META-INF/services/io.javasage.api.plugin.JavaSagePlugin               │
│  ────────────────────────────────────────────────────────               │
│  com.example.MyCustomAnalyzerPlugin                                     │
│  com.example.MyCustomFormatterPlugin                                    │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

### Plugin Types

| Type | Interface | Purpose |
|------|-----------|---------|
| Analyzer | `CodeAnalyzer` | Custom code analysis |
| Generator | `DiagramGenerator` | Custom diagram types |
| Formatter | `DocumentationGenerator` | Custom output formats |
| AI Provider | `LLMProvider` | Alternative AI backends |

---

## Related Documents

- [Module Details](modules.md)
- [API Reference](../api/README.md)
- [Configuration Guide](../user-guide/configuration.md)
- [Plugin Development](../developer-guide/plugin-development.md)
