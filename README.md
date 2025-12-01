# JavaSage

<div align="center">

```
       ╦╔═╗╦  ╦╔═╗╔═╗╔═╗╔═╗╔═╗
       ║╠═╣╚╗╔╝╠═╣╚═╗╠═╣║ ╦║╣
      ╚╝╩ ╩ ╚╝ ╩ ╩╚═╝╩ ╩╚═╝╚═╝
```

**Wisdom for Your Java Projects**

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java](https://img.shields.io/badge/Java-21%2B-orange.svg)](https://www.oracle.com/java/)
[![Maven](https://img.shields.io/badge/Maven-3.9%2B-blue.svg)](https://maven.apache.org/)
[![Security](https://img.shields.io/badge/Security-100%25%20Local-green.svg)](#security)

*AI-powered Java code documentation and analysis tool that runs 100% locally.*

[Features](#features) • [Quick Start](#quick-start) • [Documentation](#documentation) • [Architecture](#architecture)

</div>

---

## Overview

JavaSage is a self-hosted, security-first tool that automatically analyzes your Java projects and generates comprehensive documentation. All processing happens locally - your code never leaves your machine.

### What JavaSage Does

- **Analyzes** Java source code using AST parsing
- **Generates** intelligent, AI-powered code comments and documentation
- **Creates** UML diagrams (class diagrams, package diagrams)
- **Produces** documentation in multiple formats (HTML, Markdown)
- **Calculates** code metrics and quality indicators

### Security First

```
┌─────────────────────────────────────────────────────────┐
│                YOUR MACHINE / INTRANET                   │
│                                                          │
│   JavaSage ──► Ollama (localhost) ──► Local LLM Model   │
│       │                                                  │
│       ▼                                                  │
│   Your Code ──► Documentation (local files)             │
│                                                          │
│            ❌ NO EXTERNAL CONNECTIONS ❌                  │
└─────────────────────────────────────────────────────────┘
```

- **100% Local Processing** - No cloud dependencies
- **Air-Gap Compatible** - Works completely offline
- **No Telemetry** - Zero data collection
- **Self-Hosted AI** - Ollama runs on your hardware

---

## Features

| Feature | Description | Status |
|---------|-------------|--------|
| **Code Parsing** | Deep AST-based Java analysis | Planned |
| **AI Comments** | Local LLM-powered documentation | Planned |
| **Class Diagrams** | PlantUML diagram generation | Planned |
| **Package Diagrams** | Architecture visualization | Planned |
| **Markdown Docs** | Clean, readable documentation | Planned |
| **HTML Docs** | Searchable web documentation | Planned |
| **Code Metrics** | Complexity, LOC, dependencies | Planned |
| **CLI Interface** | Developer-friendly commands | Planned |

---

## Quick Start

### Prerequisites

- **Java 21+** - [Download](https://adoptium.net/)
- **Maven 3.9+** - [Download](https://maven.apache.org/download.cgi)
- **Ollama** (for AI features) - [Download](https://ollama.com/)

### Installation

```bash
# Clone the repository
git clone https://github.com/yourusername/javasage.git
cd javasage

# Build the project
mvn clean install

# (Optional) Install AI model for enhanced documentation
ollama pull codellama:13b-instruct

# Run JavaSage
java -jar javasage-cli/target/javasage-cli-1.0.0-SNAPSHOT.jar --help
```

### Basic Usage

```bash
# Analyze a project and generate documentation
javasage analyze --source /path/to/your/project --output ./docs

# Generate only diagrams
javasage diagram --source /path/to/your/project --output ./diagrams

# Generate documentation with AI-powered comments
javasage analyze --source /path/to/your/project --output ./docs --ai-comments

# Show configuration
javasage config --show
```

---

## Documentation

| Document | Description |
|----------|-------------|
| [User Guide](docs/user-guide/README.md) | Installation, configuration, usage |
| [Architecture](docs/architecture/README.md) | System design and module structure |
| [Developer Guide](docs/developer-guide/README.md) | Building, testing, contributing |
| [API Reference](docs/api/README.md) | Public API documentation |
| [Configuration](docs/user-guide/configuration.md) | All configuration options |

---

## Architecture

JavaSage follows a **modular pipeline architecture** with clear separation of concerns:

```
┌─────────────────────────────────────────────────────────────────┐
│                      JAVASAGE PIPELINE                           │
│                                                                  │
│  ┌─────────┐    ┌──────────┐    ┌───────────┐    ┌──────────┐  │
│  │  INPUT  │───►│  PARSE   │───►│  ANALYZE  │───►│  OUTPUT  │  │
│  │         │    │          │    │           │    │          │  │
│  │ Source  │    │JavaParser│    │ Structure │    │ Diagrams │  │
│  │ Files   │    │   AST    │    │ AI Engine │    │   Docs   │  │
│  └─────────┘    └──────────┘    └───────────┘    └──────────┘  │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

### Modules

| Module | Purpose |
|--------|---------|
| `javasage-api` | Public interfaces and DTOs |
| `javasage-core` | Parsing and analysis engine |
| `javasage-ai` | AI/LLM integration (Ollama) |
| `javasage-diagram` | Diagram generation (PlantUML, Mermaid) |
| `javasage-doc` | Documentation output (HTML, Markdown) |
| `javasage-cli` | Command-line interface |

---

## Configuration

JavaSage uses YAML configuration with sensible defaults:

```yaml
# javasage.yaml
ai:
  enabled: true
  provider: ollama
  ollama:
    endpoint: "http://localhost:11434"
    model: "codellama:13b-instruct"

diagrams:
  enabled: true
  plantuml:
    output-format: "png"
    include-private: false

documentation:
  formats:
    - markdown
    - html
```

See [Configuration Guide](docs/user-guide/configuration.md) for all options.

---

## System Requirements

### Minimum (Without AI)

- **CPU**: Any modern multi-core processor
- **RAM**: 4 GB
- **Storage**: 500 MB

### Recommended (With AI)

- **CPU**: Intel i5/AMD Ryzen 5 or better
- **RAM**: 16 GB (32 GB for larger models)
- **GPU**: NVIDIA with 8GB+ VRAM (optional, for faster AI)
- **Storage**: 10 GB (including AI models)

---

## Contributing

We welcome contributions! Please see [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

### Development Setup

```bash
# Clone and build
git clone https://github.com/yourusername/javasage.git
cd javasage
mvn clean install

# Run tests
mvn test

# Run with debug logging
java -jar javasage-cli/target/javasage-cli-*.jar --verbose analyze --source ./src
```

---

## License

This project is licensed under the MIT License - see [LICENSE](LICENSE) for details.

---

## Acknowledgments

Built with these excellent open-source projects:

- [JavaParser](https://javaparser.org/) - Java AST parsing
- [PlantUML](https://plantuml.com/) - UML diagram generation
- [Ollama](https://ollama.com/) - Local LLM runtime
- [LangChain4j](https://github.com/langchain4j/langchain4j) - LLM integration
- [Picocli](https://picocli.info/) - CLI framework

---

<div align="center">

**Built with care for Java developers who value code quality and documentation.**

</div>
