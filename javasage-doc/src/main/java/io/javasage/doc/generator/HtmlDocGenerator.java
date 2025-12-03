package io.javasage.doc.generator;

import io.javasage.api.exception.GenerationException;
import io.javasage.api.model.AnalysisResult;
import io.javasage.api.service.DocumentationGenerator;
import io.javasage.doc.template.SimpleTemplateEngine;
import io.javasage.doc.template.TemplateEngine;
import io.javasage.doc.viewmodel.ClassViewModel;
import io.javasage.doc.viewmodel.PackageViewModel;
import io.javasage.doc.viewmodel.ProjectViewModel;
import io.javasage.doc.writer.DocumentWriter;
import io.javasage.doc.writer.FileDocumentWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Generates HTML documentation from analysis results.
 *
 * <p>Creates a complete HTML documentation site with navigation,
 * class pages, package indexes, and search functionality.
 *
 * @since 1.0.0
 */
public class HtmlDocGenerator implements DocumentationGenerator {

    private static final Logger log = LoggerFactory.getLogger(HtmlDocGenerator.class);

    private final TemplateEngine templateEngine;
    private final boolean includePrivate;
    private final boolean generateSearch;
    private final String title;

    /**
     * Creates an HtmlDocGenerator with default settings.
     */
    public HtmlDocGenerator() {
        this(new SimpleTemplateEngine(), false, true, "API Documentation");
    }

    /**
     * Creates an HtmlDocGenerator with custom settings.
     *
     * @param templateEngine the template engine to use
     * @param includePrivate whether to include private members
     * @param generateSearch whether to generate search index
     * @param title          the documentation title
     */
    public HtmlDocGenerator(TemplateEngine templateEngine, boolean includePrivate,
                            boolean generateSearch, String title) {
        this.templateEngine = templateEngine;
        this.includePrivate = includePrivate;
        this.generateSearch = generateSearch;
        this.title = title;
        registerTemplates();
    }

    @Override
    public String getName() {
        return "html";
    }

    @Override
    public void generate(AnalysisResult result, Path outputPath) {
        log.info("Generating HTML documentation to: {}", outputPath);

        try {
            DocumentWriter writer = new FileDocumentWriter(outputPath);
            ProjectViewModel project = new ProjectViewModel(result);

            // Generate index page
            generateIndexPage(writer, project);

            // Generate package pages
            for (PackageViewModel pkg : project.getPackages()) {
                generatePackagePage(writer, project, pkg);

                // Generate class pages
                for (ClassViewModel cls : pkg.getClasses()) {
                    generateClassPage(writer, project, cls);
                }
            }

            // Generate static assets
            generateStaticAssets(writer);

            // Generate search index
            if (generateSearch) {
                generateSearchIndex(writer, project);
            }

            writer.close();
            log.info("HTML documentation generated successfully");

        } catch (IOException e) {
            log.error("Failed to generate HTML documentation", e);
            throw new GenerationException("Documentation generation failed", e);
        }
    }

    private void generateIndexPage(DocumentWriter writer, ProjectViewModel project) throws IOException {
        Map<String, Object> context = new HashMap<>();
        context.put("title", title);
        context.put("project", project.toMap());
        context.put("packages", project.getPackages());
        context.put("statistics", project.getStatistics());

        String html = templateEngine.render("index", context);
        writer.write(html, "index.html");
        log.debug("Generated index.html");
    }

    private void generatePackagePage(DocumentWriter writer, ProjectViewModel project,
                                     PackageViewModel pkg) throws IOException {
        Map<String, Object> context = new HashMap<>();
        context.put("title", title + " - " + pkg.getName());
        context.put("project", project.toMap());
        context.put("package", pkg.toMap());

        String html = templateEngine.render("package", context);
        writer.write(html, pkg.getDocFileName());
        log.debug("Generated package page: {}", pkg.getDocFileName());
    }

    private void generateClassPage(DocumentWriter writer, ProjectViewModel project,
                                   ClassViewModel cls) throws IOException {
        Map<String, Object> context = new HashMap<>();
        context.put("title", title + " - " + cls.getName());
        context.put("project", project.toMap());
        context.put("class", cls.toMap());
        context.put("includePrivate", includePrivate);

        String html = templateEngine.render("class", context);
        writer.write(html, cls.getDocFileName());
        log.debug("Generated class page: {}", cls.getDocFileName());
    }

    private void generateStaticAssets(DocumentWriter writer) throws IOException {
        // Generate CSS
        String css = generateStylesheet();
        writer.write(css, "style.css");

        // Generate JavaScript
        String js = generateJavaScript();
        writer.write(js, "script.js");
    }

    private void generateSearchIndex(DocumentWriter writer, ProjectViewModel project) throws IOException {
        StringBuilder json = new StringBuilder();
        json.append("var searchIndex = [\n");

        boolean first = true;
        for (ClassViewModel cls : project.getAllClasses()) {
            if (!first) json.append(",\n");
            first = false;
            json.append("  {\"name\":\"").append(cls.getName())
                .append("\",\"package\":\"").append(cls.getPackageName())
                .append("\",\"type\":\"").append(cls.getType())
                .append("\",\"url\":\"").append(cls.getDocFileName())
                .append("\"}");
        }

        json.append("\n];");
        writer.write(json.toString(), "search-index.js");
    }

    private void registerTemplates() {
        // Index template
        templateEngine.registerTemplate("index", """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>{{title}}</title>
                <link rel="stylesheet" href="style.css">
            </head>
            <body>
                <header>
                    <h1>{{title}}</h1>
                    <input type="search" id="search" placeholder="Search...">
                </header>
                <nav>
                    <h2>Packages</h2>
                    <ul>
                    {{#packages}}
                        <li><a href="{{docFileName}}">{{name}}</a> ({{classCount}})</li>
                    {{/packages}}
                    </ul>
                </nav>
                <main>
                    <section class="overview">
                        <h2>Overview</h2>
                        <p>{{project.description}}</p>
                        <div class="statistics">
                            <div class="stat">
                                <span class="value">{{project.packageCount}}</span>
                                <span class="label">Packages</span>
                            </div>
                            <div class="stat">
                                <span class="value">{{project.classCount}}</span>
                                <span class="label">Classes</span>
                            </div>
                            <div class="stat">
                                <span class="value">{{project.interfaceCount}}</span>
                                <span class="label">Interfaces</span>
                            </div>
                            <div class="stat">
                                <span class="value">{{project.methodCount}}</span>
                                <span class="label">Methods</span>
                            </div>
                        </div>
                    </section>
                    <section class="all-packages">
                        <h2>All Packages</h2>
                        <table>
                            <thead><tr><th>Package</th><th>Description</th></tr></thead>
                            <tbody>
                            {{#packages}}
                                <tr>
                                    <td><a href="{{docFileName}}">{{name}}</a></td>
                                    <td>{{description}}</td>
                                </tr>
                            {{/packages}}
                            </tbody>
                        </table>
                    </section>
                </main>
                <footer>
                    <p>Generated by JavaSage on {{project.generatedAt}}</p>
                </footer>
                <script src="search-index.js"></script>
                <script src="script.js"></script>
            </body>
            </html>
            """);

        // Package template
        templateEngine.registerTemplate("package", """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <title>{{title}}</title>
                <link rel="stylesheet" href="style.css">
            </head>
            <body>
                <header>
                    <h1>{{package.name}}</h1>
                    <a href="index.html">Back to Index</a>
                </header>
                <main>
                    {{#package.hasInterfaces}}
                    <section class="interfaces">
                        <h2>Interfaces</h2>
                        <ul>
                        {{#package.interfaces}}
                            <li><a href="{{docFileName}}">{{name}}</a> - {{shortDescription}}</li>
                        {{/package.interfaces}}
                        </ul>
                    </section>
                    {{/package.hasInterfaces}}

                    <section class="classes">
                        <h2>Classes</h2>
                        <ul>
                        {{#package.regularClasses}}
                            <li><a href="{{docFileName}}">{{name}}</a> - {{shortDescription}}</li>
                        {{/package.regularClasses}}
                        </ul>
                    </section>

                    {{#package.hasEnums}}
                    <section class="enums">
                        <h2>Enums</h2>
                        <ul>
                        {{#package.enums}}
                            <li><a href="{{docFileName}}">{{name}}</a> - {{shortDescription}}</li>
                        {{/package.enums}}
                        </ul>
                    </section>
                    {{/package.hasEnums}}
                </main>
            </body>
            </html>
            """);

        // Class template
        templateEngine.registerTemplate("class", """
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <title>{{title}}</title>
                <link rel="stylesheet" href="style.css">
            </head>
            <body>
                <header>
                    <h1>{{class.type}} {{class.name}}</h1>
                    <p class="package">{{class.packageName}}</p>
                </header>
                <main>
                    <section class="signature">
                        <pre>{{class.visibility}} {{class.type}} {{class.name}}</pre>
                    </section>

                    <section class="description">
                        <h2>Description</h2>
                        <p>{{class.javadoc}}</p>
                    </section>

                    {{#class.constructors}}
                    <section class="constructors">
                        <h2>Constructors</h2>
                        <dl>
                        {{#items}}
                            <dt><code>{{signature}}</code></dt>
                            <dd>{{javadoc}}</dd>
                        {{/items}}
                        </dl>
                    </section>
                    {{/class.constructors}}

                    {{#class.fields}}
                    <section class="fields">
                        <h2>Fields</h2>
                        <dl>
                        {{#items}}
                            <dt><code>{{visibility}} {{type}} {{name}}</code></dt>
                            <dd>{{javadoc}}</dd>
                        {{/items}}
                        </dl>
                    </section>
                    {{/class.fields}}

                    {{#class.methods}}
                    <section class="methods">
                        <h2>Methods</h2>
                        <dl>
                        {{#items}}
                            <dt><code>{{signature}}</code></dt>
                            <dd>{{javadoc}}</dd>
                        {{/items}}
                        </dl>
                    </section>
                    {{/class.methods}}
                </main>
            </body>
            </html>
            """);
    }

    private String generateStylesheet() {
        return """
            :root {
                --primary-color: #2563eb;
                --text-color: #1f2937;
                --bg-color: #ffffff;
                --code-bg: #f3f4f6;
                --border-color: #e5e7eb;
            }

            * { box-sizing: border-box; margin: 0; padding: 0; }

            body {
                font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                line-height: 1.6;
                color: var(--text-color);
                max-width: 1200px;
                margin: 0 auto;
                padding: 20px;
            }

            header {
                border-bottom: 2px solid var(--primary-color);
                padding-bottom: 20px;
                margin-bottom: 30px;
            }

            header h1 { color: var(--primary-color); }

            nav {
                background: var(--code-bg);
                padding: 15px;
                border-radius: 8px;
                margin-bottom: 30px;
            }

            nav ul { list-style: none; }
            nav li { padding: 5px 0; }

            a { color: var(--primary-color); text-decoration: none; }
            a:hover { text-decoration: underline; }

            code, pre {
                font-family: 'JetBrains Mono', 'Fira Code', monospace;
                background: var(--code-bg);
                padding: 2px 6px;
                border-radius: 4px;
            }

            pre { padding: 15px; overflow-x: auto; }

            section { margin-bottom: 30px; }
            section h2 { color: var(--primary-color); margin-bottom: 15px; }

            .statistics {
                display: flex;
                gap: 30px;
                margin-top: 20px;
            }

            .stat {
                text-align: center;
                padding: 20px;
                background: var(--code-bg);
                border-radius: 8px;
            }

            .stat .value {
                font-size: 2em;
                font-weight: bold;
                color: var(--primary-color);
                display: block;
            }

            table {
                width: 100%;
                border-collapse: collapse;
            }

            th, td {
                padding: 12px;
                text-align: left;
                border-bottom: 1px solid var(--border-color);
            }

            th { background: var(--code-bg); }

            dl dt {
                font-weight: bold;
                margin-top: 15px;
            }

            dl dd {
                margin-left: 20px;
                color: #6b7280;
            }

            footer {
                margin-top: 50px;
                padding-top: 20px;
                border-top: 1px solid var(--border-color);
                text-align: center;
                color: #9ca3af;
            }

            #search {
                padding: 10px 15px;
                border: 1px solid var(--border-color);
                border-radius: 6px;
                width: 300px;
                font-size: 14px;
            }
            """;
    }

    private String generateJavaScript() {
        return """
            document.addEventListener('DOMContentLoaded', function() {
                const searchInput = document.getElementById('search');
                if (searchInput && typeof searchIndex !== 'undefined') {
                    searchInput.addEventListener('input', function() {
                        const query = this.value.toLowerCase();
                        if (query.length < 2) return;

                        const results = searchIndex.filter(item =>
                            item.name.toLowerCase().includes(query) ||
                            item.package.toLowerCase().includes(query)
                        ).slice(0, 10);

                        // Display results (implement as needed)
                        console.log('Search results:', results);
                    });
                }
            });
            """;
    }
}
