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

| Principle                 | Application                                |
|---------------------------|--------------------------------------------|
| **Single Responsibility** | Each module/class has one reason to change |
| **Open/Closed**           | Extend via plugins without modifying core  |
| **Liskov Substitution**   | All implementations are interchangeable    |
| **Interface Segregation** | Small, focused interfaces                  |
| **Dependency Inversion**  | Depend on abstractions (interfaces)        |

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

| Module                  | Responsibility                      | Dependencies            |
|-------------------------|-------------------------------------|-------------------------|
| `javasage-api`          | Public interfaces, DTOs, exceptions | None                    |
| `javasage-core`         | Parsing, analysis, configuration    | api, JavaParser         |
| `javasage-ai`           | LLM integration, prompt management  | api, LangChain4j/OkHttp |
| `javasage-diagram`      | Diagram generation                  | api, PlantUML           |
| `javasage-doc`          | Documentation output                | api, Mustache           |
| `javasage-cli`          | Command-line interface              | All above, Picocli      |
| `javasage-distribution` | Assembly and packaging              | All above               |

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

| Host        | Port  | Purpose           |
|-------------|-------|-------------------|
| `localhost` | 11434 | Ollama API        |
| `127.0.0.1` | 11434 | Ollama API        |
| `::1`       | 11434 | Ollama API (IPv6) |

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

| Category      | File/Section      | Purpose                          |
|---------------|-------------------|----------------------------------|
| Security      | `security.*`      | Allowed hosts, telemetry         |
| AI            | `ai.*`            | Ollama settings, model, prompts  |
| Analysis      | `analysis.*`      | Parser settings, include/exclude |
| Diagrams      | `diagrams.*`      | PlantUML, Mermaid settings       |
| Documentation | `documentation.*` | Output formats, templates        |
| CLI           | `cli.*`           | Verbosity, colors                |
| Logging       | `logging.*`       | Log levels, file paths           |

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

| Type        | Interface                | Purpose                 |
|-------------|--------------------------|-------------------------|
| Analyzer    | `CodeAnalyzer`           | Custom code analysis    |
| Generator   | `DiagramGenerator`       | Custom diagram types    |
| Formatter   | `DocumentationGenerator` | Custom output formats   |
| AI Provider | `LLMProvider`            | Alternative AI backends |

---

## Development Roadmap

### Phase 1: Core Documentation Engine (Current)

The initial release focuses on the core documentation pipeline:

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         PHASE 1 - CORE FEATURES                          │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  ✅ Code Parsing           - JavaParser AST analysis                     │
│  ✅ Documentation Gen      - Markdown, HTML output                       │
│  ✅ Diagram Generation     - PlantUML, Mermaid class/package diagrams    │
│  ✅ AI-Powered Comments    - Ollama integration with model selection     │
│  ✅ Flexible Model System  - Profiles, fallback, auto-detection          │
│  ✅ CLI Interface          - Full command-line support                   │
│  ✅ Configuration System   - YAML-based, externalized                    │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

### Phase 2: SE-Checklist Analysis (Planned)

Intelligent code quality analysis based on Software Engineering best practices.

```
┌─────────────────────────────────────────────────────────────────────────┐
│                    PHASE 2 - SE-CHECKLIST ANALYSIS                       │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                          │
│  📋 SOLID Principles Analysis                                            │
│     ├── Single Responsibility detection                                  │
│     ├── Open/Closed principle evaluation                                 │
│     ├── Liskov Substitution verification                                 │
│     ├── Interface Segregation checking                                   │
│     └── Dependency Inversion analysis                                    │
│                                                                          │
│  🔍 Code Smell Detection                                                 │
│     ├── God Object / Large Class                                         │
│     ├── Long Method                                                      │
│     ├── Feature Envy                                                     │
│     ├── Shotgun Surgery                                                  │
│     ├── Dead Code                                                        │
│     └── Magic Numbers                                                    │
│                                                                          │
│  ⚠️ Anti-Pattern Identification                                          │
│     ├── Big Ball of Mud                                                  │
│     ├── Golden Hammer                                                    │
│     ├── Copy-Paste Programming                                           │
│     ├── Hard Coding                                                      │
│     └── Premature Optimization                                           │
│                                                                          │
│  📊 Clean Code Metrics                                                   │
│     ├── Cyclomatic complexity                                            │
│     ├── Coupling metrics                                                 │
│     ├── Cohesion analysis                                                │
│     └── Naming convention checks                                         │
│                                                                          │
│  🔒 Security Hints                                                       │
│     ├── Input validation gaps                                            │
│     ├── Hardcoded credentials detection                                  │
│     ├── SQL injection risks                                              │
│     └── Sensitive data exposure                                          │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

#### Phase 2 Architecture

```
┌─────────────────────────────────────────────────────────────────────────┐
│                     SE-CHECKLIST ANALYSIS PIPELINE                       │
│                                                                          │
│  ┌────────────┐    ┌────────────┐    ┌────────────┐    ┌────────────┐  │
│  │   PARSE    │───►│  ANALYZE   │───►│  EVALUATE  │───►│   REPORT   │  │
│  │            │    │            │    │            │    │            │  │
│  │ JavaParser │    │ Structure  │    │ SE-Rules   │    │ Compliance │  │
│  │    AST     │    │  Metrics   │    │    AI      │    │   Report   │  │
│  └────────────┘    └────────────┘    └────────────┘    └────────────┘  │
│                                                                          │
│  New Module: javasage-checker                                            │
│  ├── io.javasage.checker.rules/      # Rule definitions                  │
│  ├── io.javasage.checker.solid/      # SOLID analyzers                   │
│  ├── io.javasage.checker.smells/     # Code smell detectors              │
│  ├── io.javasage.checker.security/   # Security analyzers                │
│  └── io.javasage.checker.report/     # Report generators                 │
│                                                                          │
└─────────────────────────────────────────────────────────────────────────┘
```

#### Phase 2 Configuration (Preview)

```yaml
# javasage.yaml - Phase 2 additions
analysis:
  se-checklist:
    enabled: true

    # Rule categories to enable
    checks:
      solid-principles: true
      code-smells: true
      anti-patterns: true
      clean-code: true
      security-hints: true

    # AI-assisted analysis (uses same model selection system)
    ai-analysis:
      enabled: true
      # Uses ai.models configuration from Phase 1

    # Severity levels to report
    report-levels:
      - error      # Critical issues, must fix
      - warning    # Should fix, code quality concern
      - suggestion # Nice to have, minor improvement

    # Thresholds for metrics
    thresholds:
      max-method-lines: 30
      max-class-lines: 500
      max-cyclomatic-complexity: 10
      max-method-parameters: 5
      min-comment-ratio: 0.1

    # Output configuration
    output:
      format: "markdown"          # markdown, html, json
      include-in-docs: true       # Add to main documentation
      separate-report: true       # Also create standalone report
      report-file: "se-compliance-report"
```

#### Phase 2 CLI (Preview)

```bash
# Full analysis with SE checklist
javasage analyze --source ./project --se-checklist

# Only SE checklist report (no documentation)
javasage check --source ./project --output ./report

# Check specific categories
javasage check --source ./project --checks solid,security

# Set severity threshold
javasage check --source ./project --min-severity warning

# JSON output for CI/CD integration
javasage check --source ./project --format json --output ./report.json
```

#### Phase 2 Sample Output (Preview)

```markdown
# SE Checklist Compliance Report

**Project:** my-java-project
**Analyzed:** 2024-01-15 10:30:00
**Files:** 45 | **Classes:** 62 | **Methods:** 312

## Summary

| Category | Pass | Warn | Fail |
|----------|------|------|------|
| SOLID Principles | 18 | 5 | 2 |
| Code Smells | 45 | 12 | 3 |
| Anti-Patterns | 8 | 2 | 0 |
| Security | 15 | 1 | 1 |

**Overall Score:** 78/100 ⭐⭐⭐⭐

## SOLID Principles

### ❌ Single Responsibility Violations

| Class | Issue | Suggestion |
|-------|-------|------------|
| `UserService` | Handles auth AND profiles | Split into `AuthService` and `ProfileService` |
| `OrderManager` | 15 responsibilities detected | Extract order processing, validation, notification |

### ⚠️ Dependency Inversion Issues

| Class | Issue | Suggestion |
|-------|-------|------------|
| `PaymentProcessor` | Directly depends on `StripeClient` | Inject `PaymentGateway` interface |

## Code Smells Detected

| Smell | Location | Severity | AI Suggestion |
|-------|----------|----------|---------------|
| Long Method | `OrderService:processOrder()` (120 lines) | ⚠️ Warning | Extract validation, calculation, persistence |
| God Object | `ApplicationManager` (45 dependencies) | ❌ Error | Split by domain responsibility |
| Magic Number | `PricingEngine:42` | 💡 Suggestion | Extract to `MAX_DISCOUNT_PERCENT` constant |
```

### Future Phases (Ideas)

| Phase   | Feature             | Description                       |
|---------|---------------------|-----------------------------------|
| Phase 3 | IDE Integration     | VS Code / IntelliJ plugins        |
| Phase 4 | CI/CD Integration   | GitHub Actions, GitLab CI support |
| Phase 5 | Historical Analysis | Track quality metrics over time   |
| Phase 6 | Team Dashboards     | Web UI for team code quality      |

---

## Related Documents

- [Module Details](modules.md)
- [API Reference](../api/README.md)
- [Configuration Guide](../user-guide/configuration.md)
- [Plugin Development](../developer-guide/plugin-development.md)
