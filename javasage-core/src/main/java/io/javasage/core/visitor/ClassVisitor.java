package io.javasage.core.visitor;

import com.github.javaparser.ast.body.AnnotationDeclaration;
import com.github.javaparser.ast.body.AnnotationMemberDeclaration;
import com.github.javaparser.ast.body.BodyDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.EnumConstantDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.RecordDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.comments.JavadocComment;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import io.javasage.api.model.ClassInfo;
import io.javasage.api.model.ClassType;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.Modifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * AST visitor for extracting class information from Java source files.
 *
 * <p>This visitor traverses a CompilationUnit and extracts all class,
 * interface, enum, record, and annotation type declarations.
 *
 * @since 1.0.0
 */
public class ClassVisitor extends VoidVisitorAdapter<List<ClassInfo>> {

    private static final Logger log = LoggerFactory.getLogger(ClassVisitor.class);

    private final String packageName;
    private final MethodVisitor methodVisitor;
    private final FieldVisitor fieldVisitor;

    /**
     * Creates a new ClassVisitor.
     *
     * @param packageName the package name for classes found
     */
    public ClassVisitor(String packageName) {
        this.packageName = packageName != null ? packageName : "";
        this.methodVisitor = new MethodVisitor();
        this.fieldVisitor = new FieldVisitor();
    }

    @Override
    public void visit(ClassOrInterfaceDeclaration n, List<ClassInfo> collector) {
        ClassInfo classInfo = buildClassInfo(n);
        collector.add(classInfo);
        super.visit(n, collector);
    }

    @Override
    public void visit(EnumDeclaration n, List<ClassInfo> collector) {
        ClassInfo classInfo = buildEnumInfo(n);
        collector.add(classInfo);
        super.visit(n, collector);
    }

    @Override
    public void visit(RecordDeclaration n, List<ClassInfo> collector) {
        ClassInfo classInfo = buildRecordInfo(n);
        collector.add(classInfo);
        super.visit(n, collector);
    }

    @Override
    public void visit(AnnotationDeclaration n, List<ClassInfo> collector) {
        ClassInfo classInfo = buildAnnotationInfo(n);
        collector.add(classInfo);
        super.visit(n, collector);
    }

    private ClassInfo buildClassInfo(ClassOrInterfaceDeclaration n) {
        String name = n.getNameAsString();
        String qualifiedName = packageName.isEmpty() ? name : packageName + "." + name;
        ClassType classType = n.isInterface() ? ClassType.INTERFACE : ClassType.CLASS;

        List<MethodInfo> methods = new ArrayList<>();
        n.getMethods().forEach(m -> methodVisitor.visit(m, methods));

        List<MethodInfo> constructors = new ArrayList<>();
        n.getConstructors().forEach(c -> {
            MethodInfo constructor = methodVisitor.visitConstructor(c);
            constructors.add(constructor);
        });

        List<FieldInfo> fields = new ArrayList<>();
        n.getFields().forEach(f -> fieldVisitor.visit(f, fields));

        return ClassInfo.builder()
                .name(name)
                .qualifiedName(qualifiedName)
                .packageName(packageName)
                .classType(classType)
                .modifiers(extractModifiers(n.getModifiers()))
                .annotations(extractAnnotations(n))
                .superClass(n.getExtendedTypes().stream().findFirst().map(Object::toString).orElse(null))
                .interfaces(n.getImplementedTypes().stream().map(Object::toString).collect(Collectors.toList()))
                .typeParameters(n.getTypeParameters().stream().map(Object::toString).collect(Collectors.toList()))
                .fields(fields)
                .methods(methods)
                .constructors(constructors)
                .innerClasses(extractInnerClasses(n))
                .javadoc(extractJavadoc(n))
                .sourceCode(n.toString())
                .build();
    }

    private ClassInfo buildEnumInfo(EnumDeclaration n) {
        String name = n.getNameAsString();
        String qualifiedName = packageName.isEmpty() ? name : packageName + "." + name;

        List<MethodInfo> methods = new ArrayList<>();
        n.getMethods().forEach(m -> methodVisitor.visit(m, methods));

        List<MethodInfo> constructors = new ArrayList<>();
        n.getConstructors().forEach(c -> {
            MethodInfo constructor = methodVisitor.visitConstructor(c);
            constructors.add(constructor);
        });

        List<FieldInfo> fields = new ArrayList<>();
        n.getFields().forEach(f -> fieldVisitor.visit(f, fields));

        // Add enum constants as fields
        for (EnumConstantDeclaration constant : n.getEntries()) {
            FieldInfo enumConstant = FieldInfo.builder()
                    .name(constant.getNameAsString())
                    .type(name)
                    .modifiers(Set.of(Modifier.PUBLIC, Modifier.STATIC, Modifier.FINAL))
                    .javadoc(constant.getJavadocComment().map(JavadocComment::getContent).orElse(null))
                    .build();
            fields.add(enumConstant);
        }

        return ClassInfo.builder()
                .name(name)
                .qualifiedName(qualifiedName)
                .packageName(packageName)
                .classType(ClassType.ENUM)
                .modifiers(extractModifiers(n.getModifiers()))
                .annotations(extractAnnotations(n))
                .interfaces(n.getImplementedTypes().stream().map(Object::toString).collect(Collectors.toList()))
                .fields(fields)
                .methods(methods)
                .constructors(constructors)
                .javadoc(extractJavadoc(n))
                .sourceCode(n.toString())
                .build();
    }

    private ClassInfo buildRecordInfo(RecordDeclaration n) {
        String name = n.getNameAsString();
        String qualifiedName = packageName.isEmpty() ? name : packageName + "." + name;

        List<MethodInfo> methods = new ArrayList<>();
        n.getMethods().forEach(m -> methodVisitor.visit(m, methods));

        List<MethodInfo> constructors = new ArrayList<>();
        n.getConstructors().forEach(c -> {
            MethodInfo constructor = methodVisitor.visitConstructor(c);
            constructors.add(constructor);
        });

        // Record components become fields
        List<FieldInfo> fields = n.getParameters().stream()
                .map(p -> FieldInfo.builder()
                        .name(p.getNameAsString())
                        .type(p.getTypeAsString())
                        .modifiers(Set.of(Modifier.PRIVATE, Modifier.FINAL))
                        .build())
                .collect(Collectors.toList());

        return ClassInfo.builder()
                .name(name)
                .qualifiedName(qualifiedName)
                .packageName(packageName)
                .classType(ClassType.RECORD)
                .modifiers(extractModifiers(n.getModifiers()))
                .annotations(extractAnnotations(n))
                .interfaces(n.getImplementedTypes().stream().map(Object::toString).collect(Collectors.toList()))
                .typeParameters(n.getTypeParameters().stream().map(Object::toString).collect(Collectors.toList()))
                .fields(fields)
                .methods(methods)
                .constructors(constructors)
                .javadoc(extractJavadoc(n))
                .sourceCode(n.toString())
                .build();
    }

    private ClassInfo buildAnnotationInfo(AnnotationDeclaration n) {
        String name = n.getNameAsString();
        String qualifiedName = packageName.isEmpty() ? name : packageName + "." + name;

        // Annotation members become methods
        List<MethodInfo> methods = n.getMembers().stream()
                .filter(m -> m instanceof AnnotationMemberDeclaration)
                .map(m -> (AnnotationMemberDeclaration) m)
                .map(this::buildAnnotationMemberMethod)
                .collect(Collectors.toList());

        return ClassInfo.builder()
                .name(name)
                .qualifiedName(qualifiedName)
                .packageName(packageName)
                .classType(ClassType.ANNOTATION)
                .modifiers(extractModifiers(n.getModifiers()))
                .annotations(extractAnnotations(n))
                .methods(methods)
                .javadoc(extractJavadoc(n))
                .sourceCode(n.toString())
                .build();
    }

    private MethodInfo buildAnnotationMemberMethod(AnnotationMemberDeclaration m) {
        return MethodInfo.builder()
                .name(m.getNameAsString())
                .returnType(m.getTypeAsString())
                .modifiers(Set.of(Modifier.PUBLIC, Modifier.ABSTRACT))
                .javadoc(m.getJavadocComment().map(JavadocComment::getContent).orElse(null))
                .constructor(false)
                .build();
    }

    private Set<Modifier> extractModifiers(com.github.javaparser.ast.NodeList<com.github.javaparser.ast.Modifier> modifiers) {
        Set<Modifier> result = new HashSet<>();
        for (com.github.javaparser.ast.Modifier mod : modifiers) {
            mapModifier(mod.getKeyword()).ifPresent(result::add);
        }
        return result;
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

    private List<String> extractAnnotations(TypeDeclaration<?> n) {
        return n.getAnnotations().stream()
                .map(a -> "@" + a.getNameAsString())
                .collect(Collectors.toList());
    }

    private String extractJavadoc(TypeDeclaration<?> n) {
        return n.getJavadocComment()
                .map(JavadocComment::getContent)
                .map(String::trim)
                .orElse(null);
    }

    private List<ClassInfo> extractInnerClasses(TypeDeclaration<?> n) {
        List<ClassInfo> innerClasses = new ArrayList<>();
        String parentQualifiedName = packageName.isEmpty() ? n.getNameAsString() :
                packageName + "." + n.getNameAsString();

        ClassVisitor innerVisitor = new ClassVisitor(parentQualifiedName);

        for (BodyDeclaration<?> member : n.getMembers()) {
            if (member instanceof TypeDeclaration<?> inner) {
                List<ClassInfo> result = new ArrayList<>();
                if (inner instanceof ClassOrInterfaceDeclaration coid) {
                    innerVisitor.visit(coid, result);
                } else if (inner instanceof EnumDeclaration ed) {
                    innerVisitor.visit(ed, result);
                } else if (inner instanceof RecordDeclaration rd) {
                    innerVisitor.visit(rd, result);
                }
                innerClasses.addAll(result);
            }
        }

        return innerClasses;
    }
}
