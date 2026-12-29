package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.List;
import java.util.Objects;

public final class ArrowFunctionExpression extends ASTNode {
    private final List<ASTNode> params;
    private final ASTNode body;
    private final boolean async;

    public ArrowFunctionExpression(List<? extends ASTNode> params, ASTNode body) {
        this(params, body, false);
    }

    public ArrowFunctionExpression(List<? extends ASTNode> params, ASTNode body, boolean async) {
        this.params = List.copyOf(params);
        this.body = Objects.requireNonNull(body, "body");
        this.async = async;
    }

    public List<ASTNode> params() {
        return params;
    }

    public ASTNode body() {
        return body;
    }

    public boolean async() {
        return async;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .children("params", params)
                .child("body", body)
                .modifier("async", async)
                .toString();
    }
}
