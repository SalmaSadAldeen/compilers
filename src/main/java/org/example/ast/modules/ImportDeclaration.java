package org.example.ast.modules;

import org.example.ast.ASTNode;

import java.util.List;
import java.util.Objects;

public final class ImportDeclaration extends ASTNode {
    private final List<ASTNode> specifiers;
    private final ASTNode source;

    public ImportDeclaration(List<? extends ASTNode> specifiers, ASTNode source) {
        this.specifiers = List.copyOf(specifiers);
        this.source = Objects.requireNonNull(source, "source");
    }

    public List<ASTNode> specifiers() {
        return specifiers;
    }

    public ASTNode source() {
        return source;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .children("specifiers", specifiers)
                .child("source", source)
                .toString();
    }
}
