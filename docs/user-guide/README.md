# JavaSage User Guide

Complete guide for installing, configuring, and using JavaSage.

## Table of Contents

- [Installation](#installation)
- [Quick Start](#quick-start)
- [Commands](#commands)
- [Configuration](#configuration)
- [AI Features](#ai-features)
- [Output Formats](#output-formats)
- [Troubleshooting](#troubleshooting)

---

## Installation

### Prerequisites

| Requirement | Minimum | Recommended |
|-------------|---------|-------------|
| Java | 21+ | 21+ |
| Maven | 3.9+ | 3.9+ |
| RAM | 4 GB | 16 GB (with AI) |
| Ollama | - | Latest (for AI) |

### Install from Source

```bash
# Clone repository
git clone https://github.com/yourusername/javasage.git
cd javasage

# Build
mvn clean install -DskipTests

# The CLI JAR is in javasage-cli/target/
```

### Install Ollama (for AI Features)

```bash
# Linux/macOS
curl -fsSL https://ollama.com/install.sh | sh

# Windows - Download from https://ollama.com/download

# Pull a code model
ollama pull codellama:13b-instruct

# Verify it's running
curl http://localhost:11434/api/tags
```

### Verify Installation

```bash
# Run JavaSage
java -jar javasage-cli/target/javasage-cli-1.0.0-SNAPSHOT.jar --version

# Expected output:
# JavaSage 1.0.0
```

---

## Quick Start

### Analyze a Project

```bash
# Basic analysis (no AI)
javasage analyze --source /path/to/your/project --output ./docs

# With AI-powered comments
javasage analyze --source /path/to/your/project --output ./docs --ai-comments

# Generate only diagrams
javasage diagram --source /path/to/your/project --output ./diagrams
```

### View Generated Documentation

```bash
# Open HTML documentation
open ./docs/index.html

# Or view Markdown
cat ./docs/README.md
```

---

## Commands

### `analyze` - Full Analysis

Performs complete project analysis including parsing, diagrams, and documentation.

```bash
javasage analyze [OPTIONS]
```

| Option | Description | Default |
|--------|-------------|---------|
| `-s, --source` | Source directory (required) | - |
| `-o, --output` | Output directory | `./javasage-docs` |
| `--ai-comments` | Enable AI comment generation | `false` |
| `--diagrams` | Diagram types: `all`, `class`, `package`, `none` | `all` |
| `--formats` | Output formats: `html`, `markdown`, `all` | `all` |
| `-c, --config` | Configuration file path | `./javasage.yaml` |
| `-v, --verbose` | Verbose output | `false` |

**Examples:**

```bash
# Analyze with all features
javasage analyze -s ./my-project -o ./docs --ai-comments --diagrams all

# Analyze specific packages
javasage analyze -s ./my-project -o ./docs --packages "com.myapp.core,com.myapp.api"

# Markdown only, no diagrams
javasage analyze -s ./my-project -o ./docs --formats markdown --diagrams none
```

### `diagram` - Diagram Generation Only

Generates only diagrams without full documentation.

```bash
javasage diagram [OPTIONS]
```

| Option | Description | Default |
|--------|-------------|---------|
| `-s, --source` | Source directory (required) | - |
| `-o, --output` | Output directory | `./diagrams` |
| `--type` | Diagram type: `class`, `package`, `all` | `all` |
| `--format` | Image format: `png`, `svg` | `png` |

**Examples:**

```bash
# Generate all diagrams as SVG
javasage diagram -s ./my-project -o ./diagrams --format svg

# Only class diagrams
javasage diagram -s ./my-project -o ./diagrams --type class
```

### `doc` - Documentation Only

Generates documentation without diagrams.

```bash
javasage doc [OPTIONS]
```

| Option | Description | Default |
|--------|-------------|---------|
| `-s, --source` | Source directory (required) | - |
| `-o, --output` | Output directory | `./docs` |
| `--format` | Output format: `html`, `markdown` | `markdown` |
| `--ai-comments` | Enable AI comments | `false` |

### `config` - Configuration Utilities

Manage configuration settings.

```bash
# Show current configuration
javasage config --show

# Generate example configuration file
javasage config --init

# Validate configuration
javasage config --validate ./javasage.yaml
```

---

## Configuration

JavaSage uses YAML configuration. See [Configuration Reference](configuration.md) for all options.

### Configuration File Locations

1. `./javasage.yaml` - Project-specific (highest priority)
2. `~/.javasage/config.yaml` - User defaults
3. Built-in defaults (lowest priority)

### Minimal Configuration

```yaml
# javasage.yaml
ai:
  enabled: true
  ollama:
    endpoint: "http://localhost:11434"
    model: "codellama:13b-instruct"

documentation:
  formats:
    - markdown
    - html
```

### Full Configuration Example

See [configuration.md](configuration.md) for complete reference.

---

## AI Features

### How AI Documentation Works

1. JavaSage parses your code into an AST
2. For each class/method, it builds a prompt
3. The prompt is sent to your local Ollama instance
4. AI generates human-readable documentation
5. Generated comments are included in output

### Supported AI Tasks

| Task | Description |
|------|-------------|
| Method Comments | Generate JavaDoc for methods |
| Class Summaries | Describe class purpose and responsibilities |
| Package Overviews | Summarize package contents |
| Code Explanations | Explain complex code blocks |

### Model Recommendations

| Model | Size | Quality | Speed |
|-------|------|---------|-------|
| `codellama:7b-instruct` | 4GB | Good | Fast |
| `codellama:13b-instruct` | 8GB | Very Good | Medium |
| `deepseek-coder:6.7b` | 4GB | Very Good | Fast |

### Disable AI Features

```bash
# Via command line
javasage analyze -s ./project --ai-comments=false

# Via configuration
ai:
  enabled: false
```

---

## Output Formats

### Markdown

Clean, readable Markdown documentation.

```
docs/
├── README.md           # Project overview
├── packages/
│   └── com.myapp/
│       ├── README.md   # Package overview
│       └── MyClass.md  # Class documentation
└── diagrams/
    └── *.png           # Embedded diagrams
```

### HTML

Searchable web documentation.

```
docs/
├── index.html          # Main page
├── search.html         # Search page
├── packages/
│   └── com.myapp/
│       └── MyClass.html
├── css/
│   └── style.css
└── js/
    └── search.js
```

### Diagrams

PlantUML class and package diagrams.

```
diagrams/
├── class-com.myapp.core.png
├── class-com.myapp.api.png
└── package-overview.png
```

---

## Troubleshooting

### Common Issues

#### "Cannot connect to Ollama"

```
Error: Cannot connect to Ollama at http://localhost:11434
```

**Solution:**
1. Check if Ollama is running: `ollama list`
2. Start Ollama: `ollama serve`
3. Verify endpoint in config matches Ollama port

#### "Model not found"

```
Error: Model 'codellama:13b-instruct' not found
```

**Solution:**
```bash
ollama pull codellama:13b-instruct
```

#### "Out of memory"

**Solution:**
1. Use a smaller model (`codellama:7b-instruct`)
2. Increase Java heap: `java -Xmx4g -jar javasage-cli.jar ...`
3. Process fewer files at once with `--packages`

#### "Parse error"

```
Error: Failed to parse file: MyClass.java
```

**Solution:**
1. Check Java version in config matches source code
2. Ensure file is valid Java syntax
3. Check for unsupported language features

### Debug Mode

```bash
# Enable verbose logging
javasage analyze -s ./project --verbose

# Or set log level in config
logging:
  level: DEBUG
```

### Getting Help

```bash
# Show help
javasage --help
javasage analyze --help

# Show version
javasage --version
```

---

## Related Documentation

- [Configuration Reference](configuration.md)
- [CLI Reference](cli-reference.md)
- [Architecture](../architecture/README.md)
