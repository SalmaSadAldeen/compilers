package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ImportExpression extends ASTNode {
    private final ASTNode source;
    private final ASTNode options;

    public ImportExpression(ASTNode source, ASTNode options) {
        this.source = Objects.requireNonNull(source, "source");
        this.options = options;
    }

    public ASTNode source() {
        return source;
    }

    public ASTNode options() {
        return options;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("source", source)
                .child("options", options)
                .toString();
    }
}
