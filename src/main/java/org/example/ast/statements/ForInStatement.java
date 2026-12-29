package org.example.ast.statements;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ForInStatement extends ASTNode {
    private final ASTNode left;
    private final ASTNode right;
    private final ASTNode body;

    public ForInStatement(ASTNode left, ASTNode right, ASTNode body) {
        this.left = Objects.requireNonNull(left, "left");
        this.right = Objects.requireNonNull(right, "right");
        this.body = Objects.requireNonNull(body, "body");
    }

    public ASTNode left() {
        return left;
    }

    public ASTNode right() {
        return right;
    }

    public ASTNode body() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("left", left)
                .child("right", right)
                .child("body", body)
                .toString();
    }
}
