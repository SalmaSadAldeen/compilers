package org.example.ast.statements;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class WithStatement extends ASTNode {
    private final ASTNode object;
    private final ASTNode body;

    public WithStatement(ASTNode object, ASTNode body) {
        this.object = Objects.requireNonNull(object, "object");
        this.body = Objects.requireNonNull(body, "body");
    }

    public ASTNode object() {
        return object;
    }

    public ASTNode body() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("object", object)
                .child("body", body)
                .toString();
    }
}
