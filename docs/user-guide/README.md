# JavaSage User Guide

Complete guide for installing, configuring, and using JavaSage.

## Related Documentation

| Document                                    | Description                |
|---------------------------------------------|----------------------------|
| [Quick Start Guide](quick-start.md)         | Get started in 5 minutes   |
| [CLI Reference](cli-reference.md)           | Complete command reference |
| [Configuration Reference](configuration.md) | All configuration options  |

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

| Requirement | Minimum | Recommended     |
|-------------|---------|-----------------|
| Java        | 21+     | 21+             |
| Maven       | 3.9+    | 3.9+            |
| RAM         | 4 GB    | 16 GB (with AI) |
| Ollama      | -       | Latest (for AI) |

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

# Pull a model based on your hardware (see Model Profiles below)
ollama pull qwen2.5-coder:7b     # balanced (default, 6GB VRAM)
# ollama pull qwen2.5-coder:3b   # lightweight (3GB VRAM)
# ollama pull qwen2.5-coder:14b  # high-quality (12GB VRAM)
# ollama pull qwen3-coder:30b    # high-end MoE (18GB VRAM)
# ollama pull qwen2.5-coder:32b  # maximum (24GB VRAM)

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

| Option            | Description                                                                     | Default           |
|-------------------|---------------------------------------------------------------------------------|-------------------|
| `-s, --source`    | Source directory (required)                                                     | -                 |
| `-o, --output`    | Output directory                                                                | `./javasage-docs` |
| `--ai-comments`   | Enable AI comment generation                                                    | `false`           |
| `--model-profile` | Model profile: `lightweight`, `balanced`, `high-quality`, `high-end`, `maximum` | `balanced`        |
| `--model`         | Direct model name (overrides profile)                                           | -                 |
| `--diagrams`      | Diagram types: `all`, `class`, `package`, `none`                                | `all`             |
| `--formats`       | Output formats: `html`, `markdown`, `all`                                       | `all`             |
| `-c, --config`    | Configuration file path                                                         | `./javasage.yaml` |
| `-v, --verbose`   | Verbose output                                                                  | `false`           |

**Examples:**

```bash
# Analyze with all features (uses default balanced profile)
javasage analyze -s ./my-project -o ./docs --ai-comments --diagrams all

# Use high-quality model profile for better documentation
javasage analyze -s ./my-project -o ./docs --model-profile high-quality

# Specify exact model
javasage analyze -s ./my-project -o ./docs --model qwen3-coder:30b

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

| Option         | Description                             | Default      |
|----------------|-----------------------------------------|--------------|
| `-s, --source` | Source directory (required)             | -            |
| `-o, --output` | Output directory                        | `./diagrams` |
| `--type`       | Diagram type: `class`, `package`, `all` | `all`        |
| `--format`     | Image format: `png`, `svg`              | `png`        |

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

| Option          | Description                       | Default    |
|-----------------|-----------------------------------|------------|
| `-s, --source`  | Source directory (required)       | -          |
| `-o, --output`  | Output directory                  | `./docs`   |
| `--format`      | Output format: `html`, `markdown` | `markdown` |
| `--ai-comments` | Enable AI comments                | `false`    |

### `config` - Configuration Utilities

Manage configuration settings and models.

```bash
# Show current configuration
javasage config --show

# Generate example configuration file
javasage config --init

# Validate configuration
javasage config --validate ./javasage.yaml

# List available model profiles
javasage config --list-profiles

# List all supported models
javasage config --list-models

# Detect installed Ollama models
javasage config --detect-models

# Show model recommendations for your hardware
javasage config --recommend-model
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
  models:
    # Use a profile (recommended)
    default-profile: "balanced"

documentation:
  formats:
    - markdown
    - html
```

### Model Selection Configuration

```yaml
ai:
  models:
    # Option 1: Use a profile (recommended)
    default-profile: "balanced"  # lightweight, balanced, high-quality, high-end, maximum

    # Option 2: Specify model directly (overrides profile)
    # default-model: "qwen2.5-coder:14b"

    # Auto-detect best available model
    auto-detect: false

    # Fallback chain if preferred model unavailable
    fallback-order:
      - "qwen2.5-coder:7b"
      - "qwen2.5-coder:3b"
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

| Task              | Description                                 |
|-------------------|---------------------------------------------|
| Method Comments   | Generate JavaDoc for methods                |
| Class Summaries   | Describe class purpose and responsibilities |
| Package Overviews | Summarize package contents                  |
| Code Explanations | Explain complex code blocks                 |

### Model Profiles

JavaSage provides hardware-optimized profiles for easy model selection:

| Profile        | Model             | VRAM   | RAM   | Quality | Best For                 |
|----------------|-------------------|--------|-------|---------|--------------------------|
| `lightweight`  | qwen2.5-coder:3b  | ~3 GB  | 8 GB  | ★★★☆☆   | Low-end hardware, fast   |
| `balanced`     | qwen2.5-coder:7b  | ~6 GB  | 16 GB | ★★★★☆   | **Default** - Most users |
| `high-quality` | qwen2.5-coder:14b | ~12 GB | 32 GB | ★★★★★   | Better documentation     |
| `high-end`     | qwen3-coder:30b   | ~18 GB | 32 GB | ★★★★★   | MoE, agentic tasks       |
| `maximum`      | qwen2.5-coder:32b | ~24 GB | 64 GB | ★★★★★+  | Best possible quality    |

### Supported Models

| Model                    | Family    | VRAM   | Context | Strengths                  |
|--------------------------|-----------|--------|---------|----------------------------|
| `qwen2.5-coder:3b`       | Qwen2.5   | ~3 GB  | 32K     | Fast, low-resource         |
| `qwen2.5-coder:7b`       | Qwen2.5   | ~6 GB  | 128K    | Balanced, 88.4% HumanEval  |
| `qwen2.5-coder:14b`      | Qwen2.5   | ~12 GB | 128K    | High-quality               |
| `qwen2.5-coder:32b`      | Qwen2.5   | ~24 GB | 128K    | Maximum accuracy           |
| `qwen3-coder:30b`        | Qwen3     | ~18 GB | 256K    | MoE (3.3B active), agentic |
| `deepseek-coder-v2:16b`  | DeepSeek  | ~12 GB | 128K    | Strong reasoning           |
| `codellama:7b-instruct`  | CodeLlama | ~5 GB  | 16K     | Legacy, stable             |
| `codellama:13b-instruct` | CodeLlama | ~8 GB  | 16K     | Legacy, mature             |

> **Note**: Qwen2.5-Coder achieves 88.4% on HumanEval benchmark, surpassing GPT-4 (87.1%)

### Using Model Profiles

```bash
# Use a profile (recommended)
javasage analyze --source ./project --model-profile high-quality

# Specify model directly
javasage analyze --source ./project --model qwen3-coder:30b

# List available profiles
javasage config --list-profiles
```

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
Error: Model 'qwen2.5-coder:7b' not found
```

**Solution:**

```bash
ollama pull qwen2.5-coder:7b
```

#### "Out of memory"

**Solution:**

1. Use a lighter model profile: `--model-profile lightweight`
2. Or specify a smaller model: `--model qwen2.5-coder:3b`
3. Increase Java heap: `java -Xmx4g -jar javasage-cli.jar ...`
4. Process fewer files at once with `--packages`
5. Check available profiles: `javasage config --list-profiles`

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
