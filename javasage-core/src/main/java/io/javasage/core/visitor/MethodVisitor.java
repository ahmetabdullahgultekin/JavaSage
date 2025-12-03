package io.javasage.core.visitor;

import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.comments.JavadocComment;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import io.javasage.api.model.MethodInfo;
import io.javasage.api.model.Modifier;
import io.javasage.api.model.ParameterInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * AST visitor for extracting method information from Java source files.
 *
 * <p>This visitor extracts method declarations including their signatures,
 * parameters, return types, exceptions, and documentation.
 *
 * @since 1.0.0
 */
public class MethodVisitor extends VoidVisitorAdapter<List<MethodInfo>> {

    private static final Logger log = LoggerFactory.getLogger(MethodVisitor.class);

    @Override
    public void visit(MethodDeclaration n, List<MethodInfo> collector) {
        MethodInfo methodInfo = buildMethodInfo(n);
        collector.add(methodInfo);
        // Don't call super - we don't want to visit nested methods
    }

    /**
     * Visits a constructor declaration.
     *
     * @param n the constructor declaration
     * @return the method info for the constructor
     */
    public MethodInfo visitConstructor(ConstructorDeclaration n) {
        return buildConstructorInfo(n);
    }

    private MethodInfo buildMethodInfo(MethodDeclaration n) {
        Set<Modifier> modifiers = extractModifiers(n.getModifiers());

        List<ParameterInfo> parameters = n.getParameters().stream()
                .map(p -> new ParameterInfo(
                        p.getNameAsString(),
                        p.getTypeAsString(),
                        p.getAnnotations().stream()
                                .map(a -> "@" + a.getNameAsString())
                                .collect(Collectors.toList()),
                        p.isVarArgs()))
                .collect(Collectors.toList());

        List<String> annotations = n.getAnnotations().stream()
                .map(a -> "@" + a.getNameAsString())
                .collect(Collectors.toList());

        List<String> thrownExceptions = n.getThrownExceptions().stream()
                .map(Object::toString)
                .collect(Collectors.toList());

        List<String> typeParameters = n.getTypeParameters().stream()
                .map(Object::toString)
                .collect(Collectors.toList());

        String body = n.getBody()
                .map(Object::toString)
                .orElse(null);

        String javadoc = n.getJavadocComment()
                .map(JavadocComment::getContent)
                .map(String::trim)
                .orElse(null);

        return MethodInfo.builder()
                .name(n.getNameAsString())
                .returnType(n.getTypeAsString())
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

    private MethodInfo buildConstructorInfo(ConstructorDeclaration n) {
        Set<Modifier> modifiers = extractModifiers(n.getModifiers());

        List<ParameterInfo> parameters = n.getParameters().stream()
                .map(p -> new ParameterInfo(
                        p.getNameAsString(),
                        p.getTypeAsString(),
                        p.getAnnotations().stream()
                                .map(a -> "@" + a.getNameAsString())
                                .collect(Collectors.toList()),
                        p.isVarArgs()))
                .collect(Collectors.toList());

        List<String> annotations = n.getAnnotations().stream()
                .map(a -> "@" + a.getNameAsString())
                .collect(Collectors.toList());

        List<String> thrownExceptions = n.getThrownExceptions().stream()
                .map(Object::toString)
                .collect(Collectors.toList());

        List<String> typeParameters = n.getTypeParameters().stream()
                .map(Object::toString)
                .collect(Collectors.toList());

        String body = n.getBody().toString();

        String javadoc = n.getJavadocComment()
                .map(JavadocComment::getContent)
                .map(String::trim)
                .orElse(null);

        return MethodInfo.builder()
                .name(n.getNameAsString())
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
}
