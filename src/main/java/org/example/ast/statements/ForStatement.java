package org.example.ast.statements;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ForStatement extends ASTNode {
    private final ASTNode init;
    private final ASTNode test;
    private final ASTNode update;
    private final ASTNode body;

    public ForStatement(ASTNode init, ASTNode test, ASTNode update, ASTNode body) {
        this.init = init;
        this.test = test;
        this.update = update;
        this.body = Objects.requireNonNull(body, "body");
    }

    public ASTNode init() {
        return init;
    }

    public ASTNode test() {
        return test;
    }

    public ASTNode update() {
        return update;
    }

    public ASTNode body() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("init", init)
                .child("test", test)
                .child("update", update)
                .child("body", body)
                .toString();
    }
}
