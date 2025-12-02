package io.javasage.core.parser;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.AnnotationDeclaration;
import com.github.javaparser.ast.body.BodyDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.RecordDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.comments.JavadocComment;
import io.javasage.api.exception.ParseException;
import io.javasage.api.model.AnalysisResult;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.ClassType;
import io.javasage.api.model.CodeMetrics;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.Modifier;
import io.javasage.api.model.PackageInfo;
import io.javasage.api.model.ParameterInfo;
import io.javasage.api.model.ProjectInfo;
import io.javasage.api.service.CodeAnalyzer;
import io.javasage.core.cache.ParseCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Parses Java source files and extracts structural information.
 *
 * <p>This implementation uses JavaParser to build an AST and extract
 * class, method, and field information for documentation generation.
 *
 * @since 1.0.0
 */
public class JavaSourceParser implements CodeAnalyzer {

    private static final Logger log = LoggerFactory.getLogger(JavaSourceParser.class);

    private final JavaParser javaParser;
    private final Set<String> excludePatterns;
    private final ParseCache cache;
    private final boolean continueOnError;

    /**
     * Creates a new JavaSourceParser with default configuration.
     */
    public JavaSourceParser() {
        this(ParserConfiguration.LanguageLevel.JAVA_21, Set.of(), null, true);
    }

    /**
     * Creates a new JavaSourceParser with specified language level.
     *
     * @param languageLevel   the Java language level to parse
     * @param excludePatterns patterns of files to exclude
     */
    public JavaSourceParser(ParserConfiguration.LanguageLevel languageLevel, Set<String> excludePatterns) {
        this(languageLevel, excludePatterns, null, true);
    }

    /**
     * Creates a new JavaSourceParser with full configuration.
     *
     * @param languageLevel   the Java language level to parse
     * @param excludePatterns patterns of files to exclude
     * @param cache           optional parse cache for incremental analysis
     * @param continueOnError whether to continue parsing other files if one fails
     */
    public JavaSourceParser(ParserConfiguration.LanguageLevel languageLevel,
                           Set<String> excludePatterns,
                           ParseCache cache,
                           boolean continueOnError) {
        ParserConfiguration config = new ParserConfiguration();
        config.setLanguageLevel(languageLevel);
        this.javaParser = new JavaParser(config);
        this.excludePatterns = excludePatterns != null ? Set.copyOf(excludePatterns) : Set.of();
        this.cache = cache;
        this.continueOnError = continueOnError;
    }

    /**
     * Gets the parse cache, if any.
     *
     * @return the cache, or null if caching is disabled
     */
    public ParseCache getCache() {
        return cache;
    }

    @Override
    public AnalysisResult analyze(Path sourcePath) {
        Objects.requireNonNull(sourcePath, "sourcePath must not be null");

        long startTime = System.currentTimeMillis();
        log.info("Starting analysis of: {}", sourcePath);

        if (!Files.exists(sourcePath)) {
            throw new ParseException("Source path does not exist: " + sourcePath);
        }

        try {
            List<Path> javaFiles = findJavaFiles(sourcePath);
            log.info("Found {} Java files to analyze", javaFiles.size());

            Map<String, List<ClassInfo>> classessByPackage = new LinkedHashMap<>();

            int cachedCount = 0;
            int parsedCount = 0;
            int errorCount = 0;

            for (Path file : javaFiles) {
                try {
                    // Check cache first
                    if (cache != null) {
                        List<ClassInfo> cachedClasses = cache.get(file);
                        if (cachedClasses != null) {
                            for (ClassInfo cls : cachedClasses) {
                                classessByPackage.computeIfAbsent(cls.getPackageName(), k -> new ArrayList<>())
                                        .add(cls);
                            }
                            cachedCount++;
                            continue;
                        }
                    }

                    // Parse the file
                    ParseResult<CompilationUnit> parseResult = javaParser.parse(file);

                    if (parseResult.isSuccessful() && parseResult.getResult().isPresent()) {
                        CompilationUnit cu = parseResult.getResult().get();
                        List<ClassInfo> parsedClasses = processCompilationUnitWithCache(cu, file, classessByPackage);

                        // Store in cache
                        if (cache != null && !parsedClasses.isEmpty()) {
                            cache.put(file, parsedClasses);
                        }
                        parsedCount++;
                    } else {
                        errorCount++;
                        String errorMsg = parseResult.getProblems().stream()
                                .map(Object::toString)
                                .collect(Collectors.joining(", "));
                        log.warn("Failed to parse {}: {}", file, errorMsg);

                        if (!continueOnError) {
                            throw new ParseException("Failed to parse " + file + ": " + errorMsg);
                        }
                    }
                } catch (IOException e) {
                    errorCount++;
                    log.warn("Error reading file {}: {}", file, e.getMessage());

                    if (!continueOnError) {
                        throw new ParseException("Error reading file: " + file, e);
                    }
                }
            }

            // Log cache statistics
            if (cache != null) {
                log.info("Parse statistics: {} cached, {} parsed, {} errors. {}",
                        cachedCount, parsedCount, errorCount, cache.getStatistics());
            } else {
                log.info("Parse statistics: {} parsed, {} errors", parsedCount, errorCount);
            }

            // Build package structure
            List<PackageInfo> packages = buildPackageStructure(classessByPackage);

            // Calculate metrics
            CodeMetrics metrics = calculateMetrics(packages);

            // Build project info
            String projectName = sourcePath.getFileName() != null
                    ? sourcePath.getFileName().toString()
                    : "project";

            ProjectInfo projectInfo = ProjectInfo.builder()
                    .name(projectName)
                    .basePath(sourcePath)
                    .packages(packages)
                    .build();

            long duration = System.currentTimeMillis() - startTime;
            log.info("Analysis complete: {} classes in {} packages, took {}ms",
                    projectInfo.getTotalClassCount(), projectInfo.getTotalPackageCount(), duration);

            return AnalysisResult.builder()
                    .project(projectInfo)
                    .metrics(metrics)
                    .analysisTime(Instant.now())
                    .durationMillis(duration)
                    .build();

        } catch (IOException e) {
            throw new ParseException("Failed to scan source directory: " + sourcePath, e);
        }
    }

    @Override
    public boolean supports(Path path) {
        if (path == null) {
            return false;
        }
        if (Files.isDirectory(path)) {
            return true;
        }
        String fileName = path.getFileName().toString().toLowerCase();
        return fileName.endsWith(".java");
    }

    private List<Path> findJavaFiles(Path sourcePath) throws IOException {
        if (Files.isRegularFile(sourcePath)) {
            return List.of(sourcePath);
        }

        try (Stream<Path> walk = Files.walk(sourcePath)) {
            return walk
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> !isExcluded(p))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    private boolean isExcluded(Path path) {
        String pathStr = path.toString().replace('\\', '/');
        for (String pattern : excludePatterns) {
            if (matchesPattern(pathStr, pattern)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesPattern(String path, String pattern) {
        // Simple pattern matching for **/ and */ patterns
        String regex = pattern
                .replace(".", "\\.")
                .replace("**/", ".*")
                .replace("*", "[^/]*");
        return path.matches(".*" + regex + ".*");
    }

    private void processCompilationUnit(CompilationUnit cu, Path file,
                                        Map<String, List<ClassInfo>> classessByPackage) {
        processCompilationUnitWithCache(cu, file, classessByPackage);
    }

    private List<ClassInfo> processCompilationUnitWithCache(CompilationUnit cu, Path file,
                                                            Map<String, List<ClassInfo>> classessByPackage) {
        String packageName = cu.getPackageDeclaration()
                .map(pd -> pd.getName().asString())
                .orElse("");

        List<ClassInfo> classesInFile = new ArrayList<>();

        for (TypeDeclaration<?> type : cu.getTypes()) {
            ClassInfo classInfo = parseTypeDeclaration(type, packageName);
            if (classInfo != null) {
                classesInFile.add(classInfo);
            }
        }

        classessByPackage.computeIfAbsent(packageName, k -> new ArrayList<>())
                .addAll(classesInFile);

        return classesInFile;
    }

    private ClassInfo parseTypeDeclaration(TypeDeclaration<?> type, String packageName) {
        String name = type.getNameAsString();
        String qualifiedName = packageName.isEmpty() ? name : packageName + "." + name;

        ClassType classType = determineClassType(type);
        Set<Modifier> modifiers = extractModifiers(type);
        List<String> annotations = extractAnnotations(type);
        String javadoc = extractJavadoc(type);

        String superClass = null;
        List<String> interfaces = new ArrayList<>();
        List<String> typeParameters = new ArrayList<>();

        if (type instanceof ClassOrInterfaceDeclaration coid) {
            superClass = coid.getExtendedTypes().stream()
                    .findFirst()
                    .map(t -> t.asString())
                    .orElse(null);
            interfaces = coid.getImplementedTypes().stream()
                    .map(t -> t.asString())
                    .collect(Collectors.toList());
            typeParameters = coid.getTypeParameters().stream()
                    .map(tp -> tp.asString())
                    .collect(Collectors.toList());
        } else if (type instanceof EnumDeclaration ed) {
            interfaces = ed.getImplementedTypes().stream()
                    .map(t -> t.asString())
                    .collect(Collectors.toList());
        } else if (type instanceof RecordDeclaration rd) {
            interfaces = rd.getImplementedTypes().stream()
                    .map(t -> t.asString())
                    .collect(Collectors.toList());
            typeParameters = rd.getTypeParameters().stream()
                    .map(tp -> tp.asString())
                    .collect(Collectors.toList());
        }

        List<FieldInfo> fields = parseFields(type);
        List<MethodInfo> methods = parseMethods(type);
        List<MethodInfo> constructors = parseConstructors(type);
        List<ClassInfo> innerClasses = parseInnerClasses(type, qualifiedName);

        return ClassInfo.builder()
                .name(name)
                .qualifiedName(qualifiedName)
                .packageName(packageName)
                .classType(classType)
                .modifiers(modifiers)
                .annotations(annotations)
                .superClass(superClass)
                .interfaces(interfaces)
                .typeParameters(typeParameters)
                .fields(fields)
                .methods(methods)
                .constructors(constructors)
                .innerClasses(innerClasses)
                .javadoc(javadoc)
                .sourceCode(type.toString())
                .build();
    }

    private ClassType determineClassType(TypeDeclaration<?> type) {
        if (type instanceof ClassOrInterfaceDeclaration coid) {
            return coid.isInterface() ? ClassType.INTERFACE : ClassType.CLASS;
        } else if (type instanceof EnumDeclaration) {
            return ClassType.ENUM;
        } else if (type instanceof RecordDeclaration) {
            return ClassType.RECORD;
        } else if (type instanceof AnnotationDeclaration) {
            return ClassType.ANNOTATION;
        }
        return ClassType.CLASS;
    }

    private Set<Modifier> extractModifiers(TypeDeclaration<?> type) {
        Set<Modifier> modifiers = new HashSet<>();
        for (com.github.javaparser.ast.Modifier mod : type.getModifiers()) {
            mapModifier(mod.getKeyword()).ifPresent(modifiers::add);
        }
        return modifiers;
    }

    private Optional<Modifier> mapModifier(com.github.javaparser.ast.Modifier.Keyword keyword) {
        return switch (keyword) {
            case PUBLIC -> Optional.of(Modifier.PUBLIC);
            case PROTECTED -> Optional.of(Modifier.PROTECTED);
            case PRIVATE -> Optional.of(Modifier.PRIVATE);
            case STATIC -> Optional.of(Modifier.STATIC);
            case FINAL -> Optional.of(Modifier.FINAL);
            case ABSTRACT -> Optional.of(Modifier.ABSTRACT);
            case SYNCHRONIZED -> Optional.of(Modifier.SYNCHRONIZED);
            case VOLATILE -> Optional.of(Modifier.VOLATILE);
            case TRANSIENT -> Optional.of(Modifier.TRANSIENT);
            case NATIVE -> Optional.of(Modifier.NATIVE);
            case STRICTFP -> Optional.of(Modifier.STRICTFP);
            case DEFAULT -> Optional.of(Modifier.DEFAULT);
            case SEALED -> Optional.of(Modifier.SEALED);
            case NON_SEALED -> Optional.of(Modifier.NON_SEALED);
        };
    }

    private List<String> extractAnnotations(TypeDeclaration<?> type) {
        return type.getAnnotations().stream()
                .map(a -> "@" + a.getNameAsString())
                .collect(Collectors.toList());
    }

    private String extractJavadoc(TypeDeclaration<?> type) {
        return type.getJavadocComment()
                .map(JavadocComment::getContent)
                .map(String::trim)
                .orElse(null);
    }

    private List<FieldInfo> parseFields(TypeDeclaration<?> type) {
        List<FieldInfo> fields = new ArrayList<>();
        for (FieldDeclaration fd : type.getFields()) {
            for (VariableDeclarator var : fd.getVariables()) {
                Set<Modifier> modifiers = new HashSet<>();
                for (com.github.javaparser.ast.Modifier mod : fd.getModifiers()) {
                    mapModifier(mod.getKeyword()).ifPresent(modifiers::add);
                }

                List<String> annotations = fd.getAnnotations().stream()
                        .map(a -> "@" + a.getNameAsString())
                        .collect(Collectors.toList());

                String initializer = var.getInitializer()
                        .map(e -> e.toString())
                        .orElse(null);

                String javadoc = fd.getJavadocComment()
                        .map(JavadocComment::getContent)
                        .map(String::trim)
                        .orElse(null);

                FieldInfo field = FieldInfo.builder()
                        .name(var.getNameAsString())
                        .type(var.getTypeAsString())
                        .modifiers(modifiers)
                        .annotations(annotations)
                        .initializer(initializer)
                        .javadoc(javadoc)
                        .build();

                fields.add(field);
            }
        }
        return fields;
    }

    private List<MethodInfo> parseMethods(TypeDeclaration<?> type) {
        List<MethodInfo> methods = new ArrayList<>();
        for (MethodDeclaration md : type.getMethods()) {
            methods.add(parseMethod(md));
        }
        return methods;
    }

    private MethodInfo parseMethod(MethodDeclaration md) {
        Set<Modifier> modifiers = new HashSet<>();
        for (com.github.javaparser.ast.Modifier mod : md.getModifiers()) {
            mapModifier(mod.getKeyword()).ifPresent(modifiers::add);
        }

        List<ParameterInfo> parameters = md.getParameters().stream()
                .map(p -> new ParameterInfo(
                        p.getNameAsString(),
                        p.getTypeAsString(),
                        p.getAnnotations().stream()
                                .map(a -> "@" + a.getNameAsString())
                                .collect(Collectors.toList()),
                        p.isVarArgs()))
                .collect(Collectors.toList());

        List<String> annotations = md.getAnnotations().stream()
                .map(a -> "@" + a.getNameAsString())
                .collect(Collectors.toList());

        List<String> thrownExceptions = md.getThrownExceptions().stream()
                .map(t -> t.asString())
                .collect(Collectors.toList());

        List<String> typeParameters = md.getTypeParameters().stream()
                .map(tp -> tp.asString())
                .collect(Collectors.toList());

        String body = md.getBody()
                .map(b -> b.toString())
                .orElse(null);

        String javadoc = md.getJavadocComment()
                .map(JavadocComment::getContent)
                .map(String::trim)
                .orElse(null);

        return MethodInfo.builder()
                .name(md.getNameAsString())
                .returnType(md.getTypeAsString())
                .parameters(parameters)
                .modifiers(modifiers)
                .annotations(annotations)
                .thrownExceptions(thrownExceptions)
                .typeParameters(typeParameters)
                .body(body)
                .javadoc(javadoc)
                .constructor(false)
                .build();
    }

    private List<MethodInfo> parseConstructors(TypeDeclaration<?> type) {
        List<MethodInfo> constructors = new ArrayList<>();

        if (type instanceof ClassOrInterfaceDeclaration coid) {
            for (ConstructorDeclaration cd : coid.getConstructors()) {
                constructors.add(parseConstructor(cd));
            }
        } else if (type instanceof EnumDeclaration ed) {
            for (ConstructorDeclaration cd : ed.getConstructors()) {
                constructors.add(parseConstructor(cd));
            }
        } else if (type instanceof RecordDeclaration rd) {
            for (ConstructorDeclaration cd : rd.getConstructors()) {
                constructors.add(parseConstructor(cd));
            }
        }

        return constructors;
    }

    private MethodInfo parseConstructor(ConstructorDeclaration cd) {
        Set<Modifier> modifiers = new HashSet<>();
        for (com.github.javaparser.ast.Modifier mod : cd.getModifiers()) {
            mapModifier(mod.getKeyword()).ifPresent(modifiers::add);
        }

        List<ParameterInfo> parameters = cd.getParameters().stream()
                .map(p -> new ParameterInfo(
                        p.getNameAsString(),
                        p.getTypeAsString(),
                        p.getAnnotations().stream()
                                .map(a -> "@" + a.getNameAsString())
                                .collect(Collectors.toList()),
                        p.isVarArgs()))
                .collect(Collectors.toList());

        List<String> annotations = cd.getAnnotations().stream()
                .map(a -> "@" + a.getNameAsString())
                .collect(Collectors.toList());

        List<String> thrownExceptions = cd.getThrownExceptions().stream()
                .map(t -> t.asString())
                .collect(Collectors.toList());

        List<String> typeParameters = cd.getTypeParameters().stream()
                .map(tp -> tp.asString())
                .collect(Collectors.toList());

        String body = cd.getBody().toString();

        String javadoc = cd.getJavadocComment()
                .map(JavadocComment::getContent)
                .map(String::trim)
                .orElse(null);

        return MethodInfo.builder()
                .name(cd.getNameAsString())
                .returnType(null)
                .parameters(parameters)
                .modifiers(modifiers)
                .annotations(annotations)
                .thrownExceptions(thrownExceptions)
                .typeParameters(typeParameters)
                .body(body)
                .javadoc(javadoc)
                .constructor(true)
                .build();
    }

    private List<ClassInfo> parseInnerClasses(TypeDeclaration<?> type, String parentQualifiedName) {
        List<ClassInfo> innerClasses = new ArrayList<>();

        for (BodyDeclaration<?> member : type.getMembers()) {
            if (member instanceof TypeDeclaration<?> inner) {
                String packageName = "";
                int lastDot = parentQualifiedName.lastIndexOf('.');
                if (lastDot >= 0) {
                    packageName = parentQualifiedName.substring(0, lastDot);
                }
                ClassInfo innerClass = parseTypeDeclaration(inner, packageName);
                if (innerClass != null) {
                    innerClasses.add(innerClass);
                }
            }
        }

        return innerClasses;
    }

    private List<PackageInfo> buildPackageStructure(Map<String, List<ClassInfo>> classessByPackage) {
        Map<String, PackageInfo.Builder> packageBuilders = new LinkedHashMap<>();

        // Create package builders for each package
        for (Map.Entry<String, List<ClassInfo>> entry : classessByPackage.entrySet()) {
            String packageName = entry.getKey();
            List<ClassInfo> classes = entry.getValue();

            packageBuilders.put(packageName, PackageInfo.builder()
                    .name(packageName.isEmpty() ? "(default)" : packageName)
                    .classes(classes));
        }

        // Build all packages
        List<PackageInfo> allPackages = packageBuilders.values().stream()
                .map(PackageInfo.Builder::build)
                .collect(Collectors.toList());

        // Sort by name
        allPackages.sort(Comparator.comparing(PackageInfo::getName));

        return allPackages;
    }

    private CodeMetrics calculateMetrics(List<PackageInfo> packages) {
        int totalClasses = 0;
        int totalInterfaces = 0;
        int totalEnums = 0;
        int totalRecords = 0;
        int totalMethods = 0;
        int totalFields = 0;

        for (PackageInfo pkg : packages) {
            for (ClassInfo cls : pkg.getClasses()) {
                switch (cls.getClassType()) {
                    case CLASS -> totalClasses++;
                    case INTERFACE -> totalInterfaces++;
                    case ENUM -> totalEnums++;
                    case RECORD -> totalRecords++;
                    case ANNOTATION -> totalInterfaces++;
                }
                totalMethods += cls.getMethods().size() + cls.getConstructors().size();
                totalFields += cls.getFields().size();
            }
        }

        int totalTypes = totalClasses + totalInterfaces + totalEnums + totalRecords;
        double avgMethods = totalTypes > 0 ? (double) totalMethods / totalTypes : 0;
        double avgFields = totalTypes > 0 ? (double) totalFields / totalTypes : 0;

        return CodeMetrics.builder()
                .totalClasses(totalClasses)
                .totalInterfaces(totalInterfaces)
                .totalEnums(totalEnums)
                .totalRecords(totalRecords)
                .totalMethods(totalMethods)
                .totalFields(totalFields)
                .averageMethodsPerClass(avgMethods)
                .averageFieldsPerClass(avgFields)
                .build();
    }
}
