package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ClassExpression extends ASTNode {
    private final ASTNode id;
    private final ASTNode superClass;
    private final ASTNode body;

    public ClassExpression(ASTNode id, ASTNode superClass, ASTNode body) {
        this.id = id;
        this.superClass = superClass;
        this.body = Objects.requireNonNull(body, "body");
    }

    public ASTNode id() {
        return id;
    }

    public ASTNode superClass() {
        return superClass;
    }

    public ASTNode body() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("id", id)
                .child("superClass", superClass)
                .child("body", body)
                .toString();
    }
}
