# Changelog

All notable changes to JavaSage will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Initial project structure with multi-module Maven setup
- Project documentation (README, CONTRIBUTING, LICENSE)
- Architecture documentation with development roadmap
- Configuration system design with YAML support
- API module with core interfaces and model classes
- SE-checklist compliance documentation
- **Flexible Model Selection System**:
    - Hardware-optimized profiles (lightweight, balanced, high-quality, high-end, maximum)
    - CLI flags: `--model-profile`, `--model`, `--auto-detect-model`
    - Fallback chain for graceful degradation
    - Supported models registry with metadata
    - Default: Qwen2.5-Coder (88.4% HumanEval benchmark)
- Prompt templates for AI-powered documentation
- i18n message properties for CLI

### Changed

- Replaced CodeLlama default with Qwen2.5-Coder (better benchmarks)

### Deprecated

- Nothing yet

### Removed

- Nothing yet

### Fixed

- Nothing yet

### Security

- 100% local processing design - no external data transmission
- Allowed hosts whitelist for AI connections
- No telemetry or data collection

---

## Version History

### Planned: [1.0.0] - Phase 1: Core Documentation Engine

#### Features

- Java source code parsing with JavaParser
- AI-powered comment generation via Ollama
- Flexible model selection with hardware profiles
- PlantUML class diagram generation
- Mermaid diagram support
- Markdown documentation output
- HTML documentation output
- Command-line interface
- YAML configuration system

### Planned: [2.0.0] - Phase 2: SE-Checklist Analysis

#### Features

- SOLID principles compliance analysis
- Code smell detection (God Object, Long Method, etc.)
- Anti-pattern identification
- Clean code metrics (cyclomatic complexity, coupling, cohesion)
- Security vulnerability hints
- AI-assisted code review suggestions
- Compliance scoring and reporting
- CI/CD integration (JSON output)

See [Architecture Roadmap](docs/architecture/README.md#development-roadmap) for details.

### Future Phases (Ideas)

| Phase   | Feature                              | Status |
|---------|--------------------------------------|--------|
| Phase 3 | IDE Integration (VS Code, IntelliJ)  | Idea   |
| Phase 4 | CI/CD Integration (GitHub Actions)   | Idea   |
| Phase 5 | Historical Analysis (Quality Trends) | Idea   |
| Phase 6 | Team Dashboards (Web UI)             | Idea   |

---

## Release Notes Format

Each release includes:

- **Added**: New features
- **Changed**: Changes in existing functionality
- **Deprecated**: Features to be removed in future
- **Removed**: Removed features
- **Fixed**: Bug fixes
- **Security**: Security-related changes
