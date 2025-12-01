# JavaSage Module Documentation

Detailed documentation for each module in the JavaSage project.

## Table of Contents

- [javasage-api](#javasage-api)
- [javasage-core](#javasage-core)
- [javasage-ai](#javasage-ai)
- [javasage-diagram](#javasage-diagram)
- [javasage-doc](#javasage-doc)
- [javasage-cli](#javasage-cli)
- [javasage-distribution](#javasage-distribution)

---

## javasage-api

**Purpose**: Public interfaces, DTOs, and exception hierarchy.

**Dependencies**: None (pure Java)

### Package Structure

```
io.javasage.api
├── model/                  # Data Transfer Objects
│   ├── ProjectInfo         # Project container
│   ├── PackageInfo         # Package information
│   ├── ClassInfo           # Class/interface/enum details
│   ├── MethodInfo          # Method details
│   ├── FieldInfo           # Field details
│   ├── ParameterInfo       # Method parameters
│   ├── AnnotationInfo      # Annotation details
│   ├── AnalysisResult      # Analysis output
│   ├── CodeMetrics         # Code quality metrics
│   └── DiagramType         # Enum of diagram types
├── service/                # Service Interfaces
│   ├── CodeAnalyzer        # Code analysis contract
│   ├── DiagramGenerator    # Diagram generation contract
│   ├── DocumentationGenerator  # Doc generation contract
│   └── CommentGenerator    # AI comment contract
├── plugin/                 # Plugin SPI
│   ├── JavaSagePlugin      # Base plugin interface
│   ├── PluginMetadata      # Plugin information
│   └── PluginContext       # Plugin runtime context
└── exception/              # Exception Hierarchy
    ├── JavaSageException   # Base exception
    ├── ParseException      # Parsing errors
    ├── AnalysisException   # Analysis errors
    ├── ConfigurationException  # Config errors
    └── GenerationException # Output generation errors
```

### Key Interfaces

```java
public interface CodeAnalyzer {
    AnalysisResult analyze(Path sourcePath, AnalysisConfiguration config);

    boolean supports(Path path);
}

public interface DiagramGenerator {
    void generate(AnalysisResult result, DiagramConfiguration config, Path outputPath);

    Set<DiagramType> supportedTypes();
}

public interface DocumentationGenerator {
    void generate(AnalysisResult result, DocumentationConfiguration config, Path outputPath);

    String getFormat(); // "html", "markdown", etc.
}

public interface CommentGenerator {
    String generateMethodComment(MethodInfo method);

    String generateClassComment(ClassInfo classInfo);

    String generatePackageComment(PackageInfo packageInfo);
}
```

---

## javasage-core

**Purpose**: Core parsing and analysis engine.

**Dependencies**: `javasage-api`, JavaParser

### Package Structure

```
io.javasage.core
├── parser/                 # Code Parsing
│   ├── JavaSourceParser    # Main parser implementation
│   ├── ProjectScanner      # Directory scanning
│   ├── SymbolResolver      # Type resolution
│   └── visitor/            # AST visitors
│       ├── ClassVisitor
│       ├── MethodVisitor
│       └── FieldVisitor
├── analyzer/               # Code Analysis
│   ├── StructureAnalyzer   # Structure extraction
│   ├── DependencyAnalyzer  # Dependency graph
│   ├── MetricsCalculator   # Code metrics
│   └── PatternDetector     # Design pattern detection
├── config/                 # Configuration
│   ├── ConfigurationLoader # YAML loading
│   ├── JavaSageConfiguration   # Main config class
│   ├── AIConfiguration     # AI settings
│   ├── DiagramConfiguration    # Diagram settings
│   ├── DocumentationConfiguration  # Doc settings
│   └── SecurityConfiguration   # Security settings
├── registry/               # Plugin Management
│   ├── PluginRegistry      # Plugin container
│   └── ServiceLoaderPluginLoader   # SPI loader
└── util/                   # Utilities
    ├── FileUtils           # File operations
    ├── PathUtils           # Path handling
    └── ValidationUtils     # Input validation
```

### Key Classes

```java
public class JavaSourceParser implements CodeAnalyzer {
    private final ParserConfiguration parserConfig;
    private final SymbolResolver symbolResolver;

    @Override
    public AnalysisResult analyze(Path sourcePath, AnalysisConfiguration config) {
        // 1. Scan for Java files
        // 2. Parse each file to AST
        // 3. Extract structural information
        // 4. Build ProjectInfo model
        // 5. Return AnalysisResult
    }
}

public class ConfigurationLoader {
    public JavaSageConfiguration load(Path configPath);

    public JavaSageConfiguration loadWithDefaults();

    public JavaSageConfiguration merge(JavaSageConfiguration... configs);
}
```

---

## javasage-ai

**Purpose**: AI/LLM integration for intelligent documentation.

**Dependencies**: `javasage-api`, LangChain4j or OkHttp

### Package Structure

```
io.javasage.ai
├── provider/               # LLM Providers
│   ├── LLMProvider         # Provider interface
│   ├── OllamaProvider      # Ollama implementation
│   ├── MockProvider        # Testing mock
│   └── LLMProviderFactory  # Provider factory
├── service/                # AI Services
│   ├── AICommentService    # Comment generation
│   ├── AISummaryService    # Summarization
│   └── AIExplanationService    # Code explanation
├── prompt/                 # Prompt Management
│   ├── PromptTemplate      # Template model
│   ├── PromptBuilder       # Builder pattern
│   └── PromptRepository    # Template loading
├── client/                 # HTTP Client
│   ├── OllamaClient        # Ollama HTTP client
│   ├── OllamaRequest       # Request model
│   └── OllamaResponse      # Response model
└── security/               # Security
    └── EndpointValidator   # Host validation
```

### Key Classes

```java
public interface LLMProvider {
    String generate(String prompt);

    String generate(String prompt, GenerationOptions options);

    boolean isAvailable();

    String getModelName();
}

public class OllamaProvider implements LLMProvider {
    private final OllamaClient client;
    private final AIConfiguration config;

    @Override
    public String generate(String prompt) {
        validateEndpoint(); // Security check
        return client.generate(prompt, config.getModelName());
    }
}

public class AICommentService implements CommentGenerator {
    private final LLMProvider provider;
    private final PromptRepository prompts;

    @Override
    public String generateMethodComment(MethodInfo method) {
        String prompt = prompts.get("method-comment")
                .with("methodName", method.getName())
                .with("body", method.getBody())
                .build();
        return provider.generate(prompt);
    }
}
```

---

## javasage-diagram

**Purpose**: UML and diagram generation.

**Dependencies**: `javasage-api`, PlantUML

### Package Structure

```
io.javasage.diagram
├── plantuml/               # PlantUML Generation
│   ├── PlantUmlGenerator   # Main generator
│   ├── ClassDiagramBuilder # Class diagrams
│   ├── PackageDiagramBuilder   # Package diagrams
│   └── PlantUmlRenderer    # PNG/SVG rendering
├── mermaid/                # Mermaid Generation
│   ├── MermaidGenerator    # Main generator
│   ├── FlowchartBuilder    # Flowcharts
│   └── SequenceDiagramBuilder  # Sequence diagrams
└── common/                 # Shared
    ├── DiagramBuilder      # Base builder
    └── DiagramExporter     # Export utilities
```

### Key Classes

```java
public class PlantUmlGenerator implements DiagramGenerator {
    private final DiagramConfiguration config;

    @Override
    public void generate(AnalysisResult result,
                         DiagramConfiguration config,
                         Path outputPath) {
        for (PackageInfo pkg : result.getProject().getPackages()) {
            String uml = new ClassDiagramBuilder(config)
                    .addPackage(pkg)
                    .build();
            render(uml, outputPath.resolve(pkg.getName() + ".png"));
        }
    }
}
```

---

## javasage-doc

**Purpose**: Documentation output generation.

**Dependencies**: `javasage-api`, Mustache

### Package Structure

```
io.javasage.doc
├── generator/              # Doc Generators
│   ├── HtmlDocGenerator    # HTML output
│   ├── MarkdownDocGenerator    # Markdown output
│   └── DocumentationAssembler  # Combines all outputs
├── template/               # Template Engine
│   ├── TemplateEngine      # Template interface
│   └── MustacheTemplateEngine  # Mustache implementation
├── writer/                 # Output Writers
│   ├── DocumentWriter      # Writer interface
│   └── FileDocumentWriter  # File system writer
└── model/                  # View Models
    ├── ProjectViewModel    # Project view data
    ├── ClassViewModel      # Class view data
    └── PackageViewModel    # Package view data
```

### Key Classes

```java
public class MarkdownDocGenerator implements DocumentationGenerator {
    private final TemplateEngine templateEngine;
    private final DocumentWriter writer;

    @Override
    public void generate(AnalysisResult result,
                         DocumentationConfiguration config,
                         Path outputPath) {
        ProjectViewModel viewModel = createViewModel(result);
        String content = templateEngine.render("project.mustache", viewModel);
        writer.write(outputPath.resolve("README.md"), content);

        for (ClassInfo cls : result.getAllClasses()) {
            ClassViewModel classVm = createClassViewModel(cls);
            String classContent = templateEngine.render("class.mustache", classVm);
            writer.write(outputPath.resolve(cls.getQualifiedName() + ".md"), classContent);
        }
    }
}
```

---

## javasage-cli

**Purpose**: Command-line interface.

**Dependencies**: All modules, Picocli

### Package Structure

```
io.javasage.cli
├── JavaSageCli             # Main entry point
├── command/                # CLI Commands
│   ├── AnalyzeCommand      # Main analysis command
│   ├── DiagramCommand      # Diagram-only command
│   ├── DocCommand          # Documentation-only command
│   ├── ConfigCommand       # Configuration utilities
│   └── VersionCommand      # Version information
├── output/                 # Console Output
│   ├── ConsoleOutput       # Formatted console output
│   └── ProgressReporter    # Progress indicators
├── validation/             # Input Validation
│   └── InputValidator      # Validate user input
└── converter/              # Type Converters
    └── PathConverter       # Path argument conversion
```

### Key Classes

```java

@Command(name = "javasage",
        description = "AI-powered Java documentation tool",
        mixinStandardHelpOptions = true,
        version = "1.0.0")
public class JavaSageCli implements Runnable {

    @Option(names = {"-v", "--verbose"})
    private boolean verbose;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new JavaSageCli())
                .addSubcommand("analyze", new AnalyzeCommand())
                .addSubcommand("diagram", new DiagramCommand())
                .addSubcommand("doc", new DocCommand())
                .addSubcommand("config", new ConfigCommand())
                .execute(args);
        System.exit(exitCode);
    }
}

@Command(name = "analyze", description = "Analyze Java project")
public class AnalyzeCommand implements Callable<Integer> {

    @Option(names = {"-s", "--source"}, required = true)
    private Path sourcePath;

    @Option(names = {"-o", "--output"}, defaultValue = "./javasage-docs")
    private Path outputPath;

    @Option(names = {"--ai-comments"})
    private boolean aiComments;

    @Override
    public Integer call() {
        // Execute analysis pipeline
    }
}
```

---

## javasage-distribution

**Purpose**: Final assembly and distribution packaging.

**Dependencies**: All modules

### Structure

```
javasage-distribution/
├── pom.xml                 # Assembly configuration
└── src/
    └── assembly/
        ├── distribution.xml    # Assembly descriptor
        └── bin/
            ├── javasage        # Unix launcher script
            └── javasage.bat    # Windows launcher script
```

### Distribution Contents

```
javasage-1.0.0/
├── bin/
│   ├── javasage            # Unix launcher
│   └── javasage.bat        # Windows launcher
├── lib/
│   └── *.jar               # All dependencies
├── config/
│   └── javasage.example.yaml   # Example configuration
├── prompts/
│   └── *.txt               # Default prompt templates
├── templates/
│   ├── html/               # HTML templates
│   └── markdown/           # Markdown templates
├── LICENSE
└── README.md
```

---

## Module Build Order

Maven reactor builds modules in this order:

1. `javasage-api` (no dependencies)
2. `javasage-core` (depends on api)
3. `javasage-ai` (depends on api)
4. `javasage-diagram` (depends on api)
5. `javasage-doc` (depends on api)
6. `javasage-cli` (depends on all above)
7. `javasage-distribution` (depends on all above)

---

## Testing Strategy

| Module  | Test Focus                          |
|---------|-------------------------------------|
| api     | Model serialization, equality       |
| core    | Parsing accuracy, config loading    |
| ai      | Provider mocking, prompt building   |
| diagram | Output format validation            |
| doc     | Template rendering                  |
| cli     | Command execution, argument parsing |
