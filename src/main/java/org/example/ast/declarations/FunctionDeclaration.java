package org.example.ast.declarations;

import org.example.ast.ASTNode;

import java.util.List;
import java.util.Objects;

/** An anonymous default export may omit the function name. */
public final class FunctionDeclaration extends ASTNode {
    private final ASTNode id;
    private final List<ASTNode> params;
    private final ASTNode body;
    private final boolean async;
    private final boolean generator;

    public FunctionDeclaration(ASTNode id, List<? extends ASTNode> params, ASTNode body) {
        this(id, params, body, false, false);
    }

    public FunctionDeclaration(ASTNode id, List<? extends ASTNode> params, ASTNode body, boolean async) {
        this(id, params, body, async, false);
    }

    public FunctionDeclaration(
            ASTNode id,
            List<? extends ASTNode> params,
            ASTNode body,
            boolean async,
            boolean generator) {
        this.id = id;
        this.params = List.copyOf(params);
        this.body = Objects.requireNonNull(body, "body");
        this.async = async;
        this.generator = generator;
    }

    public ASTNode id() {
        return id;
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

    public boolean generator() {
        return generator;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("id", id)
                .children("params", params)
                .child("body", body)
                .modifier("async", async)
                .modifier("generator", generator)
                .toString();
    }
}
