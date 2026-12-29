package org.example.ast.statements;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class CatchClause extends ASTNode {
    private final ASTNode param;
    private final ASTNode body;

    public CatchClause(ASTNode param, ASTNode body) {
        this.param = param;
        this.body = Objects.requireNonNull(body, "body");
    }

    public ASTNode param() {
        return param;
    }

    public ASTNode body() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("param", param)
                .child("body", body)
                .toString();
    }
}
