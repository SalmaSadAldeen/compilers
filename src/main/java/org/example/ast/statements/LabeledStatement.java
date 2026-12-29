package org.example.ast.statements;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class LabeledStatement extends ASTNode {
    private final ASTNode label;
    private final ASTNode body;

    public LabeledStatement(ASTNode label, ASTNode body) {
        this.label = Objects.requireNonNull(label, "label");
        this.body = Objects.requireNonNull(body, "body");
    }

    public ASTNode label() {
        return label;
    }

    public ASTNode body() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("label", label)
                .child("body", body)
                .toString();
    }
}
