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

Configure AI/LLM integration.

```yaml
ai:
  # Enable/disable AI features entirely
  enabled: true

  # AI provider (currently only 'ollama' supported)
  provider: ollama

  # Ollama-specific settings
  ollama:
    # Ollama API endpoint
    endpoint: "http://localhost:11434"

    # Model to use for generation
    # Options: codellama:7b-instruct, codellama:13b-instruct,
    #          deepseek-coder:6.7b, mistral:7b, etc.
    model: "codellama:13b-instruct"

    # Model parameters
    parameters:
      # Temperature (0.0-1.0)
      # Lower = more deterministic, higher = more creative
      temperature: 0.1

      # Top-p sampling (nucleus sampling)
      top-p: 0.9

      # Top-k sampling
      top-k: 40

      # Maximum tokens to generate per request
      num-predict: 1024

      # Repeat penalty (reduces repetition)
      repeat-penalty: 1.1

    # Connection timeouts
    connection-timeout-seconds: 30
    read-timeout-seconds: 300  # 5 minutes for large responses

    # Retry configuration
    retry:
      max-attempts: 3
      backoff-seconds: 2

  # Prompt configuration
  prompts:
    # Directory containing prompt templates
    template-directory: "prompts"

    # Individual prompt file paths (relative to template-directory)
    method-comment: "method-comment.txt"
    class-summary: "class-summary.txt"
    code-explanation: "code-explanation.txt"
    package-overview: "package-overview.txt"
```

### Model Selection Guide

| Model | VRAM | Quality | Speed | Best For |
|-------|------|---------|-------|----------|
| `codellama:7b-instruct` | 8GB | Good | Fast | Quick docs, low resources |
| `codellama:13b-instruct` | 16GB | Very Good | Medium | **Recommended default** |
| `codellama:34b-instruct` | 40GB | Excellent | Slow | Best quality |
| `deepseek-coder:6.7b` | 8GB | Very Good | Fast | Code-focused |
| `mistral:7b` | 8GB | Good | Fast | General text |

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

| Environment Variable | Config Equivalent |
|---------------------|-------------------|
| `JAVASAGE_AI_ENABLED` | `ai.enabled` |
| `JAVASAGE_AI_OLLAMA_ENDPOINT` | `ai.ollama.endpoint` |
| `JAVASAGE_AI_OLLAMA_MODEL` | `ai.ollama.model` |
| `JAVASAGE_LOGGING_LEVEL` | `logging.level` |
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
# javasage.yaml - Full Example

security:
  allowed-hosts:
    - localhost
    - 127.0.0.1
  allow-external-connections: false
  telemetry-enabled: false

ai:
  enabled: true
  provider: ollama
  ollama:
    endpoint: "http://localhost:11434"
    model: "codellama:13b-instruct"
    parameters:
      temperature: 0.1
      num-predict: 1024
    connection-timeout-seconds: 30
    read-timeout-seconds: 300
    retry:
      max-attempts: 3
      backoff-seconds: 2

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
