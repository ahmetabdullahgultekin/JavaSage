# JavaSage Quick Start Guide

Get started with JavaSage in 5 minutes.

## Prerequisites

Before using JavaSage, ensure you have:

| Requirement | Version       | Check Command      |
|-------------|---------------|--------------------|
| Java        | 21+           | `java --version`   |
| Maven       | 3.9+          | `mvn --version`    |
| Ollama      | Latest        | `ollama --version` |
| AI Model    | Any supported | `ollama list`      |

---

## Installation

### Step 1: Build JavaSage

```bash
# Clone the repository
git clone https://github.com/yourusername/javasage.git
cd javasage

# Build the project (creates executable JAR)
mvn clean package -DskipTests

# Verify the JAR was created
ls javasage-cli/target/javasage-cli-*.jar
```

### Step 2: Install Ollama (for AI features)

```bash
# Windows: Download from https://ollama.com/download
# Run the installer

# Verify installation
ollama --version
```

### Step 3: Download AI Model

```bash
# Download recommended model (~4GB)
ollama pull qwen2.5-coder:7b

# Verify model is available
ollama list
```

### Step 4: Create Convenient Alias (Optional)

**Windows (PowerShell profile):**

```powershell
# Add to $PROFILE
function javasage { java -jar "C:\path\to\javasage-cli\target\javasage-cli-1.0.0-SNAPSHOT.jar" $args }
```

**Linux/macOS:**

```bash
# Add to ~/.bashrc or ~/.zshrc
alias javasage="java -jar /path/to/javasage-cli/target/javasage-cli-1.0.0-SNAPSHOT.jar"
```

---

## Basic Usage

### Analyze a Java Project

```bash
# Minimal command - just source and output
javasage analyze --source /path/to/your/project --output ./docs

# Short form
javasage analyze -s ./my-project -o ./docs
```

### Real-World Examples

#### Example 1: Document a Spring Boot Project

```bash
# Your project structure:
# C:/Projects/my-spring-app/
# ├── src/main/java/com/example/...
# ├── pom.xml
# └── ...

# Generate documentation
javasage analyze \
  --source C:/Projects/my-spring-app/src/main/java \
  --output C:/Projects/my-spring-app/docs \
  --ai-comments

# Result: Documentation at C:/Projects/my-spring-app/docs/
```

#### Example 2: Document with High-Quality AI Model

```bash
# Use better model for higher quality documentation
javasage analyze \
  --source ./my-project/src/main/java \
  --output ./my-project/docs \
  --ai-comments \
  --model-profile high-quality
```

#### Example 3: Generate Only Diagrams

```bash
# Just class and package diagrams, no documentation
javasage diagram \
  --source ./my-project/src/main/java \
  --output ./my-project/diagrams \
  --format svg
```

#### Example 4: Markdown Only (No HTML)

```bash
javasage analyze \
  --source ./my-project \
  --output ./docs \
  --formats markdown
```

#### Example 5: Analyze Specific Packages

```bash
# Only document certain packages
javasage analyze \
  --source ./my-project \
  --output ./docs \
  --packages "com.example.api,com.example.service"
```

---

## Output Structure

After running JavaSage, you'll get:

```
output-directory/
│
├── index.html                      # Main HTML documentation
├── README.md                       # Project overview (Markdown)
│
├── packages/                       # Per-package documentation
│   ├── com.example.controller/
│   │   ├── package-summary.md      # Package overview
│   │   ├── package-summary.html
│   │   ├── UserController.md       # Class documentation
│   │   └── UserController.html
│   │
│   ├── com.example.service/
│   │   ├── package-summary.md
│   │   ├── UserService.md
│   │   └── ...
│   │
│   └── com.example.model/
│       ├── User.md
│       └── ...
│
├── diagrams/                       # Generated UML diagrams
│   ├── class-overview.png          # Full class diagram
│   ├── class-overview.svg
│   ├── package-com.example.controller.png
│   ├── package-com.example.service.png
│   └── package-dependencies.png    # Package dependency graph
│
└── assets/                         # Static assets (HTML only)
    ├── css/
    │   └── style.css
    └── js/
        └── search.js
```

---

## Configuration File

For repeated use, create a `javasage.yaml` in your project root:

```yaml
# javasage.yaml - Project configuration

ai:
  enabled: true
  models:
    default-profile: "balanced"

analysis:
  parser:
    java-version: 21
    exclude-patterns:
      - "**/test/**"
      - "**/generated/**"

diagrams:
  enabled: true
  plantuml:
    output-format: "png"

documentation:
  output-directory: "docs"
  formats:
    - markdown
    - html
```

Then simply run:

```bash
# Uses javasage.yaml from current directory
javasage analyze --source ./src/main/java
```

---

## Common Workflows

### Workflow 1: First-Time Project Documentation

```bash
# 1. Navigate to your project
cd /path/to/your/java/project

# 2. Create configuration file
javasage config --init

# 3. Edit javasage.yaml if needed (optional)

# 4. Generate documentation
javasage analyze --source ./src/main/java --output ./docs --ai-comments

# 5. Open documentation
# Windows:
start docs/index.html
# macOS:
open docs/index.html
# Linux:
xdg-open docs/index.html
```

### Workflow 2: Update Documentation After Code Changes

```bash
# Re-run analysis (overwrites previous docs)
javasage analyze --source ./src/main/java --output ./docs --ai-comments
```

### Workflow 3: CI/CD Integration

```bash
# In your CI pipeline (e.g., GitHub Actions)
- name: Generate Documentation
  run: |
    java -jar javasage-cli.jar analyze \
      --source ./src/main/java \
      --output ./docs \
      --formats markdown \
      --diagrams all

- name: Upload Documentation
  uses: actions/upload-artifact@v3
  with:
    name: documentation
    path: ./docs
```

---

## Command Reference

### Main Commands

| Command            | Description                                  |
|--------------------|----------------------------------------------|
| `javasage analyze` | Full analysis: docs + diagrams + AI comments |
| `javasage diagram` | Generate only diagrams                       |
| `javasage doc`     | Generate only documentation (no diagrams)    |
| `javasage config`  | Configuration utilities                      |

### Global Options

| Option                | Description                                   |
|-----------------------|-----------------------------------------------|
| `-s, --source <path>` | Source directory to analyze (required)        |
| `-o, --output <path>` | Output directory (default: `./javasage-docs`) |
| `-c, --config <file>` | Configuration file path                       |
| `-v, --verbose`       | Enable verbose output                         |
| `--help`              | Show help message                             |
| `--version`           | Show version                                  |

### AI Options

| Option                   | Description                                                                     |
|--------------------------|---------------------------------------------------------------------------------|
| `--ai-comments`          | Enable AI-powered comment generation                                            |
| `--model-profile <name>` | Model profile: `lightweight`, `balanced`, `high-quality`, `high-end`, `maximum` |
| `--model <name>`         | Direct model name (e.g., `qwen2.5-coder:14b`)                                   |
| `--no-ai`                | Disable AI features entirely                                                    |

### Output Options

| Option              | Description                                      |
|---------------------|--------------------------------------------------|
| `--formats <list>`  | Output formats: `html`, `markdown`, `all`        |
| `--diagrams <type>` | Diagram types: `class`, `package`, `all`, `none` |
| `--packages <list>` | Specific packages to analyze (comma-separated)   |

---

## Troubleshooting

### "Ollama not running"

```bash
# Start Ollama
ollama serve

# Or check if it's already running
ollama list
```

### "Model not found"

```bash
# Download the model
ollama pull qwen2.5-coder:7b

# Verify
ollama list
```

### "Out of memory"

```bash
# Use a smaller model profile
javasage analyze --source ./project --model-profile lightweight

# Or increase Java heap
java -Xmx4g -jar javasage-cli.jar analyze --source ./project
```

### "Parse error on file"

```bash
# Check Java version in config matches your source code
# Edit javasage.yaml:
analysis:
  parser:
    java-version: 17  # Match your project's Java version
```

---

## Next Steps

- [Configuration Reference](configuration.md) - All configuration options
- [User Guide](README.md) - Detailed usage guide
- [Architecture](../architecture/README.md) - System design

---

## Quick Reference Card

```bash
# Basic analysis
javasage analyze -s ./src/main/java -o ./docs

# With AI comments
javasage analyze -s ./src/main/java -o ./docs --ai-comments

# High-quality model
javasage analyze -s ./project --model-profile high-quality

# Only diagrams
javasage diagram -s ./project -o ./diagrams

# Only markdown
javasage analyze -s ./project -o ./docs --formats markdown

# Specific packages
javasage analyze -s ./project --packages "com.api,com.service"

# Show help
javasage --help
javasage analyze --help
```
