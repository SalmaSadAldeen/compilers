package org.example.ast.statements;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class TryStatement extends ASTNode {
    private final ASTNode block;
    private final ASTNode handler;
    private final ASTNode finalizer;

    public TryStatement(ASTNode block, ASTNode handler, ASTNode finalizer) {
        this.block = Objects.requireNonNull(block, "block");
        this.handler = handler;
        this.finalizer = finalizer;
        if (handler == null && finalizer == null) {
            throw new IllegalArgumentException("A try statement needs a catch or finally block");
        }
    }

    public ASTNode block() {
        return block;
    }

    public ASTNode handler() {
        return handler;
    }

    public ASTNode finalizer() {
        return finalizer;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("block", block)
                .child("handler", handler)
                .child("finalizer", finalizer)
                .toString();
    }
}
