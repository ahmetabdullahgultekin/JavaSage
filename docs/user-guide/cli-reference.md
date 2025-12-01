# JavaSage CLI Reference

Complete command-line interface reference for JavaSage.

## Synopsis

```
javasage <command> [options]
```

## Commands

| Command               | Description                                           |
|-----------------------|-------------------------------------------------------|
| [`analyze`](#analyze) | Full project analysis with documentation and diagrams |
| [`diagram`](#diagram) | Generate only UML diagrams                            |
| [`doc`](#doc)         | Generate only documentation                           |
| [`config`](#config)   | Configuration utilities                               |

---

## analyze

Performs complete project analysis including parsing, AI enhancement, diagram generation, and documentation output.

### Usage

```bash
javasage analyze [options]
```

### Options

| Option            | Short | Type   | Default           | Description                                      |
|-------------------|-------|--------|-------------------|--------------------------------------------------|
| `--source`        | `-s`  | path   | (required)        | Source directory containing Java files           |
| `--output`        | `-o`  | path   | `./javasage-docs` | Output directory for generated files             |
| `--config`        | `-c`  | path   | `./javasage.yaml` | Path to configuration file                       |
| `--ai-comments`   |       | flag   | `false`           | Enable AI-powered comment generation             |
| `--model-profile` |       | string | `balanced`        | Model profile to use                             |
| `--model`         |       | string |                   | Direct model name (overrides profile)            |
| `--no-ai`         |       | flag   | `false`           | Disable all AI features                          |
| `--formats`       |       | string | `all`             | Output formats: `html`, `markdown`, `all`        |
| `--diagrams`      |       | string | `all`             | Diagram types: `class`, `package`, `all`, `none` |
| `--packages`      |       | string |                   | Specific packages to analyze (comma-separated)   |
| `--verbose`       | `-v`  | flag   | `false`           | Enable verbose output                            |
| `--help`          | `-h`  | flag   |                   | Show help message                                |

### Examples

```bash
# Basic analysis
javasage analyze --source ./src/main/java --output ./docs

# With AI comments using default model
javasage analyze -s ./project -o ./docs --ai-comments

# With specific model profile
javasage analyze -s ./project -o ./docs --ai-comments --model-profile high-quality

# With specific model
javasage analyze -s ./project -o ./docs --model qwen2.5-coder:14b

# Markdown only, no HTML
javasage analyze -s ./project -o ./docs --formats markdown

# Without diagrams
javasage analyze -s ./project -o ./docs --diagrams none

# Specific packages only
javasage analyze -s ./project -o ./docs --packages "com.example.api,com.example.service"

# Verbose output for debugging
javasage analyze -s ./project -o ./docs --verbose
```

### Output

Creates the following structure:

```
<output>/
├── index.html
├── README.md
├── packages/
│   └── <package-name>/
│       ├── package-summary.md
│       ├── package-summary.html
│       └── <ClassName>.md
├── diagrams/
│   ├── class-overview.png
│   └── package-*.png
└── assets/
    ├── css/
    └── js/
```

---

## diagram

Generates only UML diagrams without full documentation.

### Usage

```bash
javasage diagram [options]
```

### Options

| Option       | Short | Type   | Default      | Description                                           |
|--------------|-------|--------|--------------|-------------------------------------------------------|
| `--source`   | `-s`  | path   | (required)   | Source directory containing Java files                |
| `--output`   | `-o`  | path   | `./diagrams` | Output directory for diagrams                         |
| `--type`     | `-t`  | string | `all`        | Diagram type: `class`, `package`, `dependency`, `all` |
| `--format`   | `-f`  | string | `png`        | Output format: `png`, `svg`, `eps`, `pdf`             |
| `--packages` |       | string |              | Specific packages (comma-separated)                   |
| `--verbose`  | `-v`  | flag   | `false`      | Enable verbose output                                 |
| `--help`     | `-h`  | flag   |              | Show help message                                     |

### Examples

```bash
# All diagrams as PNG
javasage diagram --source ./src/main/java --output ./diagrams

# Only class diagrams as SVG
javasage diagram -s ./project -o ./diagrams --type class --format svg

# Package dependency diagram
javasage diagram -s ./project -o ./diagrams --type dependency

# Specific packages only
javasage diagram -s ./project --packages "com.example.core"
```

### Output

```
<output>/
├── class-overview.<format>
├── class-<package-name>.<format>
├── package-overview.<format>
├── package-<package-name>.<format>
└── dependency-graph.<format>
```

---

## doc

Generates only documentation without diagrams.

### Usage

```bash
javasage doc [options]
```

### Options

| Option            | Short | Type   | Default    | Description                            |
|-------------------|-------|--------|------------|----------------------------------------|
| `--source`        | `-s`  | path   | (required) | Source directory containing Java files |
| `--output`        | `-o`  | path   | `./docs`   | Output directory for documentation     |
| `--format`        | `-f`  | string | `markdown` | Output format: `html`, `markdown`      |
| `--ai-comments`   |       | flag   | `false`    | Enable AI-powered comments             |
| `--model-profile` |       | string | `balanced` | Model profile to use                   |
| `--packages`      |       | string |            | Specific packages (comma-separated)    |
| `--verbose`       | `-v`  | flag   | `false`    | Enable verbose output                  |
| `--help`          | `-h`  | flag   |            | Show help message                      |

### Examples

```bash
# Markdown documentation only
javasage doc --source ./src/main/java --output ./docs

# HTML documentation with AI comments
javasage doc -s ./project -o ./docs --format html --ai-comments

# Specific packages
javasage doc -s ./project --packages "com.example.api"
```

---

## config

Configuration management utilities.

### Usage

```bash
javasage config [options]
```

### Options

| Option              | Type | Description                              |
|---------------------|------|------------------------------------------|
| `--init`            | flag | Generate default configuration file      |
| `--show`            | flag | Display current configuration            |
| `--validate <file>` | path | Validate a configuration file            |
| `--list-profiles`   | flag | List available model profiles            |
| `--list-models`     | flag | List all supported models                |
| `--detect-models`   | flag | Detect models installed in Ollama        |
| `--recommend-model` | flag | Show recommended model for your hardware |
| `--help`            | flag | Show help message                        |

### Examples

```bash
# Generate default javasage.yaml
javasage config --init

# Show current configuration
javasage config --show

# Validate configuration file
javasage config --validate ./javasage.yaml

# List model profiles
javasage config --list-profiles

# Show installed Ollama models
javasage config --detect-models

# Get model recommendation
javasage config --recommend-model
```

### Output: --list-profiles

```
Available Model Profiles:

  Profile       Model                VRAM      Quality   Description
  ─────────────────────────────────────────────────────────────────────
  lightweight   qwen2.5-coder:3b     ~3 GB     ★★★☆☆     Fast, low resources
  balanced      qwen2.5-coder:7b     ~6 GB     ★★★★☆     Default, best balance
  high-quality  qwen2.5-coder:14b    ~12 GB    ★★★★★     Better documentation
  high-end      qwen3-coder:30b      ~18 GB    ★★★★★     MoE, agentic tasks
  maximum       qwen2.5-coder:32b    ~24 GB    ★★★★★+    Best possible quality
```

### Output: --detect-models

```
Installed Ollama Models:

  Model               Size      Status
  ─────────────────────────────────────
  qwen2.5-coder:7b    4.7 GB    ✓ Supported
  llama3:8b           4.7 GB    ✗ Not optimized for code

Recommendation: Use 'qwen2.5-coder:7b' (balanced profile)
```

---

## Global Options

These options are available for all commands:

| Option       | Short | Description                   |
|--------------|-------|-------------------------------|
| `--help`     | `-h`  | Show help message             |
| `--version`  | `-V`  | Show version information      |
| `--verbose`  | `-v`  | Enable verbose/debug output   |
| `--quiet`    | `-q`  | Suppress non-essential output |
| `--no-color` |       | Disable colored output        |

---

## Exit Codes

| Code | Meaning                |
|------|------------------------|
| `0`  | Success                |
| `1`  | General error          |
| `2`  | Invalid arguments      |
| `3`  | Source not found       |
| `4`  | Output not writable    |
| `5`  | Configuration error    |
| `6`  | Parse error            |
| `7`  | AI service unavailable |
| `8`  | Generation error       |

---

## Environment Variables

Override configuration via environment variables:

| Variable                             | Description                                  |
|--------------------------------------|----------------------------------------------|
| `JAVASAGE_AI_ENABLED`                | Enable/disable AI (`true`/`false`)           |
| `JAVASAGE_AI_OLLAMA_ENDPOINT`        | Ollama API endpoint                          |
| `JAVASAGE_AI_MODELS_DEFAULT_PROFILE` | Default model profile                        |
| `JAVASAGE_LOGGING_LEVEL`             | Log level (`DEBUG`, `INFO`, `WARN`, `ERROR`) |

### Example

```bash
# Override Ollama endpoint
export JAVASAGE_AI_OLLAMA_ENDPOINT="http://192.168.1.100:11434"

# Disable AI
export JAVASAGE_AI_ENABLED=false

# Run JavaSage
javasage analyze -s ./project -o ./docs
```

---

## Configuration File

JavaSage looks for configuration in this order:

1. `--config` command line argument
2. `./javasage.yaml` (current directory)
3. `~/.javasage/config.yaml` (user home)
4. Built-in defaults

See [Configuration Reference](configuration.md) for all options.

---

## Examples by Use Case

### Document a Legacy Project

```bash
# Generate comprehensive documentation for understanding legacy code
javasage analyze \
  --source ./legacy-project/src \
  --output ./legacy-docs \
  --ai-comments \
  --model-profile high-quality \
  --formats all \
  --diagrams all
```

### Quick API Documentation

```bash
# Fast documentation for API package only
javasage doc \
  --source ./project/src/main/java \
  --output ./api-docs \
  --packages "com.example.api" \
  --format markdown
```

### Architecture Visualization

```bash
# Only diagrams for architecture review
javasage diagram \
  --source ./project/src/main/java \
  --output ./architecture \
  --type all \
  --format svg
```

### CI/CD Pipeline

```bash
# Deterministic output for CI
java -jar javasage-cli.jar analyze \
  --source ./src/main/java \
  --output ./docs \
  --no-ai \
  --formats markdown \
  --diagrams class
```

### Low-Resource Environment

```bash
# Minimal resource usage
javasage analyze \
  --source ./project \
  --output ./docs \
  --model-profile lightweight \
  --diagrams none \
  --formats markdown
```

---

## See Also

- [Quick Start Guide](quick-start.md)
- [User Guide](README.md)
- [Configuration Reference](configuration.md)
