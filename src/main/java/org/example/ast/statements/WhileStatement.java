package org.example.ast.statements;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class WhileStatement extends ASTNode {
    private final ASTNode test;
    private final ASTNode body;

    public WhileStatement(ASTNode test, ASTNode body) {
        this.test = Objects.requireNonNull(test, "test");
        this.body = Objects.requireNonNull(body, "body");
    }

    public ASTNode test() {
        return test;
    }

    public ASTNode body() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("test", test)
                .child("body", body)
                .toString();
    }
}
