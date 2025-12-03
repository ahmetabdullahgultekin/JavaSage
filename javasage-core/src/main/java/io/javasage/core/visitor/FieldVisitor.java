package io.javasage.core.visitor;

import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.comments.JavadocComment;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import io.javasage.api.model.FieldInfo;
import io.javasage.api.model.Modifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * AST visitor for extracting field information from Java source files.
 *
 * <p>This visitor extracts field declarations including their types,
 * modifiers, initializers, and documentation.
 *
 * @since 1.0.0
 */
public class FieldVisitor extends VoidVisitorAdapter<List<FieldInfo>> {

    private static final Logger log = LoggerFactory.getLogger(FieldVisitor.class);

    @Override
    public void visit(FieldDeclaration n, List<FieldInfo> collector) {
        Set<Modifier> modifiers = extractModifiers(n.getModifiers());

        List<String> annotations = n.getAnnotations().stream()
                .map(a -> "@" + a.getNameAsString())
                .collect(Collectors.toList());

        String javadoc = n.getJavadocComment()
                .map(JavadocComment::getContent)
                .map(String::trim)
                .orElse(null);

        // A field declaration can declare multiple variables (e.g., int a, b, c;)
        for (VariableDeclarator var : n.getVariables()) {
            String initializer = var.getInitializer()
                    .map(Object::toString)
                    .orElse(null);

            FieldInfo fieldInfo = FieldInfo.builder()
                    .name(var.getNameAsString())
                    .type(var.getTypeAsString())
                    .modifiers(modifiers)
                    .annotations(annotations)
                    .initializer(initializer)
                    .javadoc(javadoc)
                    .build();

            collector.add(fieldInfo);
        }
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
