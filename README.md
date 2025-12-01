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

JavaSage is a self-hosted, security-first tool that automatically analyzes your Java projects and generates
comprehensive documentation. All processing happens locally - your code never leaves your machine.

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

| Feature              | Description                     | Status  |
|----------------------|---------------------------------|---------|
| **Code Parsing**     | Deep AST-based Java analysis    | Planned |
| **AI Comments**      | Local LLM-powered documentation | Planned |
| **Class Diagrams**   | PlantUML diagram generation     | Planned |
| **Package Diagrams** | Architecture visualization      | Planned |
| **Markdown Docs**    | Clean, readable documentation   | Planned |
| **HTML Docs**        | Searchable web documentation    | Planned |
| **Code Metrics**     | Complexity, LOC, dependencies   | Planned |
| **CLI Interface**    | Developer-friendly commands     | Planned |

---

## Quick Start

### Prerequisites

| Requirement | Version | Download                                       |
|-------------|---------|------------------------------------------------|
| Java        | 21+     | [Adoptium](https://adoptium.net/)              |
| Maven       | 3.9+    | [Maven](https://maven.apache.org/download.cgi) |
| Ollama      | Latest  | [Ollama](https://ollama.com/download)          |

### Installation (One-Time Setup)

```bash
# 1. Clone and build JavaSage
git clone https://github.com/yourusername/javasage.git
cd javasage
mvn clean package -DskipTests

# 2. Install Ollama (download from https://ollama.com/download)
# Then pull the AI model:
ollama pull qwen2.5-coder:7b
```

### Usage: Document Any Java Project

```bash
# Basic: Generate documentation for your project
java -jar javasage-cli/target/javasage-cli-1.0.0-SNAPSHOT.jar \
  analyze --source /path/to/your/java/project --output ./docs

# With AI-powered comments (recommended)
java -jar javasage-cli/target/javasage-cli-1.0.0-SNAPSHOT.jar \
  analyze --source ./my-project/src/main/java --output ./docs --ai-comments

# Short form (after setting up alias)
javasage analyze -s ./my-project -o ./docs --ai-comments
```

### Real-World Example

```bash
# You have a Spring Boot project at: C:/Projects/my-app
# Generate full documentation:

java -jar javasage-cli/target/javasage-cli-1.0.0-SNAPSHOT.jar \
  analyze \
  --source C:/Projects/my-app/src/main/java \
  --output C:/Projects/my-app/documentation \
  --ai-comments \
  --model-profile balanced

# Result: Open C:/Projects/my-app/documentation/index.html
```

### What Gets Generated

```
documentation/
├── index.html              # Main page (open this!)
├── README.md               # Project overview
├── packages/               # Per-package docs
│   └── com.example.*/
│       ├── *.md            # Class documentation
│       └── *.html
└── diagrams/               # UML diagrams
    ├── class-overview.png
    └── package-*.png
```

### Quick Reference

```bash
# Full documentation with AI
javasage analyze -s ./project -o ./docs --ai-comments

# Only diagrams
javasage diagram -s ./project -o ./diagrams

# Markdown only (no HTML)
javasage analyze -s ./project -o ./docs --formats markdown

# List model profiles
javasage config --list-profiles
```

For complete usage guide, see [Quick Start Guide](docs/user-guide/quick-start.md).

---

## Documentation

| Document                                            | Description                |
|-----------------------------------------------------|----------------------------|
| [Quick Start Guide](docs/user-guide/quick-start.md) | Get started in 5 minutes   |
| [CLI Reference](docs/user-guide/cli-reference.md)   | Complete command reference |
| [User Guide](docs/user-guide/README.md)             | Detailed usage guide       |
| [Configuration](docs/user-guide/configuration.md)   | All configuration options  |
| [Architecture](docs/architecture/README.md)         | System design and roadmap  |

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

| Module             | Purpose                                |
|--------------------|----------------------------------------|
| `javasage-api`     | Public interfaces and DTOs             |
| `javasage-core`    | Parsing and analysis engine            |
| `javasage-ai`      | AI/LLM integration (Ollama)            |
| `javasage-diagram` | Diagram generation (PlantUML, Mermaid) |
| `javasage-doc`     | Documentation output (HTML, Markdown)  |
| `javasage-cli`     | Command-line interface                 |

---

## Model Selection

JavaSage features a **flexible model selection system** with hardware-optimized profiles:

### Model Profiles

| Profile        | Model             | VRAM   | RAM   | Quality | Best For                       |
|----------------|-------------------|--------|-------|---------|--------------------------------|
| `lightweight`  | qwen2.5-coder:3b  | ~3 GB  | 8 GB  | ★★★☆☆   | Low-end hardware, fast results |
| `balanced`     | qwen2.5-coder:7b  | ~6 GB  | 16 GB | ★★★★☆   | **Default** - Most users       |
| `high-quality` | qwen2.5-coder:14b | ~12 GB | 32 GB | ★★★★★   | Better documentation quality   |
| `high-end`     | qwen3-coder:30b   | ~18 GB | 32 GB | ★★★★★   | Latest MoE, agentic tasks      |
| `maximum`      | qwen2.5-coder:32b | ~24 GB | 64 GB | ★★★★★+  | Best possible quality          |

### Quick Model Setup

```bash
# Install model for your hardware tier
ollama pull qwen2.5-coder:7b    # balanced (default)
ollama pull qwen2.5-coder:14b   # high-quality
ollama pull qwen3-coder:30b     # high-end (MoE)
```

### Using Model Profiles

```bash
# Use a profile (recommended)
javasage analyze --source ./project --model-profile balanced

# Or specify model directly
javasage analyze --source ./project --model qwen2.5-coder:14b

# Auto-detect best available model
javasage analyze --source ./project --auto-detect-model
```

---

## Configuration

JavaSage uses YAML configuration with sensible defaults:

```yaml
# javasage.yaml
ai:
  enabled: true
  provider: ollama
  models:
    # Use a profile name (recommended)
    default-profile: "balanced"
    # Or specify model directly
    # default-model: "qwen2.5-coder:14b"

    # Fallback if preferred model unavailable
    fallback-order:
      - "qwen2.5-coder:7b"
      - "qwen2.5-coder:3b"

diagrams:
  enabled: true
  plantuml:
    output-format: "png"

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

Choose based on your hardware:

| Profile        | Model             | RAM   | VRAM   | Quality |
|----------------|-------------------|-------|--------|---------|
| `lightweight`  | qwen2.5-coder:3b  | 8 GB  | ~3 GB  | ★★★☆☆   |
| `balanced`     | qwen2.5-coder:7b  | 16 GB | ~6 GB  | ★★★★☆   |
| `high-quality` | qwen2.5-coder:14b | 32 GB | ~12 GB | ★★★★★   |
| `high-end`     | qwen3-coder:30b   | 32 GB | ~18 GB | ★★★★★   |
| `maximum`      | qwen2.5-coder:32b | 64 GB | ~24 GB | ★★★★★+  |

- **CPU**: Intel i5/AMD Ryzen 5 or better
- **GPU**: NVIDIA/AMD with sufficient VRAM (see table above)
- **Storage**: 5-20 GB (depending on model size)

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
