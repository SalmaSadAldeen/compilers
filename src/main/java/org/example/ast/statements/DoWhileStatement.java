package org.example.ast.statements;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class DoWhileStatement extends ASTNode {
    private final ASTNode body;
    private final ASTNode test;

    public DoWhileStatement(ASTNode body, ASTNode test) {
        this.body = Objects.requireNonNull(body, "body");
        this.test = Objects.requireNonNull(test, "test");
    }

    public ASTNode body() {
        return body;
    }

    public ASTNode test() {
        return test;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("body", body)
                .child("test", test)
                .toString();
    }
}
