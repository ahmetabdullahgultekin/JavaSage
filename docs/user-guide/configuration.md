# JavaSage Configuration Reference

Complete reference for all configuration options.

## Table of Contents

- [Configuration Files](#configuration-files)
- [Security Settings](#security-settings)
- [AI Settings](#ai-settings)
- [Analysis Settings](#analysis-settings)
- [Diagram Settings](#diagram-settings)
- [Documentation Settings](#documentation-settings)
- [CLI Settings](#cli-settings)
- [Logging Settings](#logging-settings)
- [Environment Variables](#environment-variables)

---

## Configuration Files

### File Locations (Priority Order)

1. Command line arguments (highest priority)
2. Environment variables
3. `./javasage.yaml` (project directory)
4. `~/.javasage/config.yaml` (user home)
5. Built-in defaults (lowest priority)

### Generate Default Configuration

```bash
javasage config --init
```

---

## Security Settings

Control network access and security features.

```yaml
security:
  # Hosts allowed for AI connections
  # Only these hosts can be contacted
  allowed-hosts:
    - localhost
    - 127.0.0.1
    - "::1"
    # Add intranet hosts as needed:
    # - 192.168.1.100
    # - ai-server.internal

  # Block all external connections (default: true)
  # When true, only allowed-hosts can be contacted
  allow-external-connections: false

  # Disable telemetry (always false, we never collect data)
  telemetry-enabled: false

  # Disable update checks (default: false)
  # Set to true for air-gapped environments
  update-check-enabled: false
```

### Security Best Practices

- Keep `allow-external-connections: false`
- Only add trusted hosts to `allowed-hosts`
- For air-gapped environments, set `update-check-enabled: false`

---

## AI Settings

Configure AI/LLM integration with flexible model selection.

### Basic AI Configuration

```yaml
ai:
  # Enable/disable AI features entirely
  enabled: true

  # AI provider (currently only 'ollama' supported)
  provider: ollama
```

### Model Selection

JavaSage provides a flexible model selection system with hardware-optimized profiles.

```yaml
ai:
  models:
    # Option 1: Use a profile (recommended)
    # Profiles are optimized for different hardware tiers
    default-profile: "balanced"

    # Option 2: Specify model directly (overrides profile)
    # default-model: "qwen2.5-coder:14b"

    # Auto-detect best available model from Ollama
    auto-detect: false

    # Fallback chain if preferred model unavailable
    fallback-order:
      - "qwen2.5-coder:7b"
      - "qwen2.5-coder:3b"
      - "qwen3-coder:30b"
      - "deepseek-coder-v2:16b"
      - "codellama:13b-instruct"
```

### Model Profiles

Hardware-optimized presets for easy selection:

| Profile        | Model             | VRAM   | RAM   | Quality | Description                |
|----------------|-------------------|--------|-------|---------|----------------------------|
| `lightweight`  | qwen2.5-coder:3b  | ~3 GB  | 8 GB  | ★★★☆☆   | Fast, low resource usage   |
| `balanced`     | qwen2.5-coder:7b  | ~6 GB  | 16 GB | ★★★★☆   | **Default** - Best balance |
| `high-quality` | qwen2.5-coder:14b | ~12 GB | 32 GB | ★★★★★   | Higher quality output      |
| `high-end`     | qwen3-coder:30b   | ~18 GB | 32 GB | ★★★★★   | MoE, agentic tasks         |
| `maximum`      | qwen2.5-coder:32b | ~24 GB | 64 GB | ★★★★★+  | Best possible quality      |

**Profile Configuration Example:**

```yaml
ai:
  models:
    profiles:
      balanced:
        model: "qwen2.5-coder:7b"
        description: "Best balance of quality and speed"
        min-vram-gb: 6
        min-ram-gb: 16
        parameters:
          temperature: 0.1
          top-p: 0.9
          num-predict: 2048
          num-ctx: 8192
```

### Supported Models Registry

Complete list of tested and supported models:

| Model                    | Family    | Parameters        | VRAM   | Context | HumanEval |
|--------------------------|-----------|-------------------|--------|---------|-----------|
| `qwen2.5-coder:3b`       | Qwen2.5   | 3B                | ~3 GB  | 32K     | 75%       |
| `qwen2.5-coder:7b`       | Qwen2.5   | 7B                | ~6 GB  | 128K    | **88.4%** |
| `qwen2.5-coder:14b`      | Qwen2.5   | 14B               | ~12 GB | 128K    | 89%       |
| `qwen2.5-coder:32b`      | Qwen2.5   | 32B               | ~24 GB | 128K    | 92%       |
| `qwen3-coder:30b`        | Qwen3     | 30B (3.3B active) | ~18 GB | 256K    | -         |
| `deepseek-coder-v2:16b`  | DeepSeek  | 16B               | ~12 GB | 128K    | -         |
| `codellama:7b-instruct`  | CodeLlama | 7B                | ~5 GB  | 16K     | 45%       |
| `codellama:13b-instruct` | CodeLlama | 13B               | ~8 GB  | 16K     | 50%       |

### Ollama Connection Settings

```yaml
ai:
  ollama:
    # Ollama API endpoint
    endpoint: "http://localhost:11434"

    # Timeouts (in seconds)
    connection-timeout-seconds: 30
    read-timeout-seconds: 300  # 5 minutes for large responses

    # Retry configuration
    retry:
      max-attempts: 3
      backoff-seconds: 2

    # Health check settings
    health-check:
      enabled: true
      timeout-seconds: 5
```

### Prompt Configuration

```yaml
ai:
  prompts:
    # Directory containing prompt templates
    template-directory: "prompts"

    # Individual prompt file paths
    templates:
      method-comment: "method-comment.txt"
      class-summary: "class-summary.txt"
      code-explanation: "code-explanation.txt"
      package-overview: "package-overview.txt"
```

### CLI Model Selection

Override model via command line:

```bash
# Use a profile
javasage analyze --source ./project --model-profile high-quality

# Specify model directly
javasage analyze --source ./project --model qwen2.5-coder:14b

# List available profiles
javasage config --list-profiles

# Detect installed models
javasage config --detect-models
```

---

## Analysis Settings

Configure source code analysis.

```yaml
analysis:
  # Parser settings
  parser:
    # Java version to parse as
    # Determines which language features are supported
    java-version: 21

    # File patterns to include
    include-patterns:
      - "**/*.java"

    # File patterns to exclude
    exclude-patterns:
      - "**/test/**"
      - "**/tests/**"
      - "**/*Test.java"
      - "**/*Tests.java"
      - "**/generated/**"
      - "**/generated-sources/**"
      - "**/build/**"
      - "**/target/**"
      - "**/node_modules/**"

  # Analysis depth (max directory depth to traverse)
  max-depth: 10

  # What elements to analyze
  include:
    classes: true
    interfaces: true
    enums: true
    records: true
    methods: true
    fields: true
    constructors: true
    inner-classes: true
    anonymous-classes: false

  # Code metrics to calculate
  metrics:
    cyclomatic-complexity: true
    lines-of-code: true
    method-count: true
    field-count: true
    dependency-count: true
    comment-ratio: true

  # Symbol resolution (for accurate type information)
  symbol-resolution:
    enabled: true
    # Additional source paths for resolving types
    additional-source-paths: []
    # JARs to include in classpath for resolution
    classpath-jars: []
```

---

## Diagram Settings

Configure diagram generation.

```yaml
diagrams:
  # Enable/disable diagram generation
  enabled: true

  # Output directory for diagrams (relative to main output)
  output-directory: "diagrams"

  # PlantUML settings
  plantuml:
    enabled: true

    # Output format: png, svg, eps, pdf
    output-format: "png"

    # Image quality (DPI)
    dpi: 150

    # What to include in class diagrams
    include-fields: true
    include-methods: true
    include-constructors: false
    include-private: false
    include-protected: true
    include-package-private: false

    # Layout settings
    max-classes-per-diagram: 20
    group-by-package: true

    # Styling
    theme: "plain"  # plain, sketchy, blueprint

  # Mermaid settings
  mermaid:
    enabled: true

    # Output format: svg, png
    output-format: "svg"

    # Theme: default, dark, forest, neutral
    theme: "default"

  # Which diagram types to generate
  generate:
    class-diagrams: true
    package-diagrams: true
    dependency-graphs: true
    sequence-diagrams: false  # Requires deeper analysis
```

---

## Documentation Settings

Configure documentation output.

```yaml
documentation:
  # Output directory
  output-directory: "docs"

  # Output formats to generate
  formats:
    - markdown
    - html
    # - pdf  # Requires wkhtmltopdf or similar

  # Template configuration
  templates:
    # Template directory (for custom templates)
    directory: "templates"

    # Specific template files
    html-index: "html/index.mustache"
    html-class: "html/class.mustache"
    html-package: "html/package.mustache"
    markdown-readme: "markdown/README.mustache"
    markdown-class: "markdown/class.mustache"
    markdown-package: "markdown/package.mustache"

  # Content options
  include:
    table-of-contents: true
    source-links: true
    diagrams: true
    metrics: true
    ai-generated-comments: true
    method-signatures: true
    field-details: true
    inheritance-info: true
    annotation-details: true

  # Organization
  structure:
    # How to organize output: flat, by-package, by-module
    organization: "by-package"

    # Include package hierarchy in paths
    nested-packages: true

  # Styling (HTML only)
  html:
    theme: "default"  # default, dark, minimal
    syntax-highlighting: true
    highlight-theme: "github"
    include-search: true
    responsive: true

  # Markdown options
  markdown:
    # Heading style: atx (#) or setext (underlines)
    heading-style: "atx"

    # Code fence style: backticks or tildes
    code-fence-style: "backticks"

    # Link style: inline or reference
    link-style: "inline"
```

---

## CLI Settings

Configure command-line interface behavior.

```yaml
cli:
  # Output verbosity: quiet, normal, verbose, debug
  verbosity: normal

  # Show progress indicators
  show-progress: true

  # Progress style: bar, spinner, dots
  progress-style: "bar"

  # Color output: auto, always, never
  color: auto

  # Output encoding
  encoding: "UTF-8"

  # Interactive mode (prompt for missing options)
  interactive: false

  # Default values for commands
  defaults:
    output-directory: "./javasage-docs"
    diagram-format: "png"
    doc-formats:
      - markdown
```

---

## Logging Settings

Configure logging behavior.

```yaml
logging:
  # Log level: TRACE, DEBUG, INFO, WARN, ERROR
  level: INFO

  # File logging
  file:
    enabled: true
    path: "logs/javasage.log"

    # Log rotation
    max-size: "10MB"
    max-history: 5
    total-size-cap: "100MB"

  # Console logging
  console:
    enabled: true
    # Pattern with: %d=date, %level, %logger, %msg, %n=newline
    pattern: "%d{HH:mm:ss.SSS} [%level] %logger{36} - %msg%n"

  # Log specific components at different levels
  loggers:
    io.javasage.core.parser: DEBUG
    io.javasage.ai: INFO
    io.javasage.diagram: INFO
```

---

## Environment Variables

All configuration can be overridden via environment variables.

### Naming Convention

`JAVASAGE_<SECTION>_<KEY>`

### Examples

| Environment Variable                      | Config Equivalent                |
|-------------------------------------------|----------------------------------|
| `JAVASAGE_AI_ENABLED`                     | `ai.enabled`                     |
| `JAVASAGE_AI_OLLAMA_ENDPOINT`             | `ai.ollama.endpoint`             |
| `JAVASAGE_AI_OLLAMA_MODEL`                | `ai.ollama.model`                |
| `JAVASAGE_LOGGING_LEVEL`                  | `logging.level`                  |
| `JAVASAGE_DOCUMENTATION_OUTPUT_DIRECTORY` | `documentation.output-directory` |

### Usage

```bash
# Override Ollama endpoint
export JAVASAGE_AI_OLLAMA_ENDPOINT="http://192.168.1.100:11434"

# Disable AI features
export JAVASAGE_AI_ENABLED=false

# Run JavaSage
javasage analyze -s ./project
```

---

## Complete Example Configuration

```yaml
# javasage.yaml - Full Example with Model Selection

security:
  allowed-hosts:
    - localhost
    - 127.0.0.1
  allow-external-connections: false
  telemetry-enabled: false

ai:
  enabled: true
  provider: ollama

  # Model Selection (flexible system)
  models:
    # Use a profile (recommended)
    default-profile: "balanced"

    # Or specify model directly (overrides profile)
    # default-model: "qwen2.5-coder:14b"

    # Auto-detect best available
    auto-detect: false

    # Fallback chain
    fallback-order:
      - "qwen2.5-coder:7b"
      - "qwen2.5-coder:3b"

  # Ollama connection
  ollama:
    endpoint: "http://localhost:11434"
    connection-timeout-seconds: 30
    read-timeout-seconds: 300
    retry:
      max-attempts: 3
      backoff-seconds: 2

  # Prompts
  prompts:
    template-directory: "prompts"

analysis:
  parser:
    java-version: 21
    include-patterns:
      - "**/*.java"
    exclude-patterns:
      - "**/test/**"
      - "**/target/**"
  max-depth: 10
  include:
    classes: true
    interfaces: true
    enums: true
    records: true
    methods: true
    fields: true
  metrics:
    cyclomatic-complexity: true
    lines-of-code: true

diagrams:
  enabled: true
  output-directory: "diagrams"
  plantuml:
    enabled: true
    output-format: "png"
    include-fields: true
    include-methods: true
    include-private: false
  generate:
    class-diagrams: true
    package-diagrams: true

documentation:
  output-directory: "docs"
  formats:
    - markdown
    - html
  include:
    table-of-contents: true
    diagrams: true
    metrics: true
    ai-generated-comments: true

cli:
  verbosity: normal
  show-progress: true
  color: auto

logging:
  level: INFO
  file:
    enabled: true
    path: "logs/javasage.log"
  console:
    enabled: true
```

---

## Related Documentation

- [User Guide](README.md)
- [CLI Reference](cli-reference.md)
