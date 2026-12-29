package org.example.ast.statements;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ForOfStatement extends ASTNode {
    private final ASTNode left;
    private final ASTNode right;
    private final ASTNode body;
    private final boolean await;

    public ForOfStatement(ASTNode left, ASTNode right, ASTNode body) {
        this(left, right, body, false);
    }

    public ForOfStatement(ASTNode left, ASTNode right, ASTNode body, boolean await) {
        this.left = Objects.requireNonNull(left, "left");
        this.right = Objects.requireNonNull(right, "right");
        this.body = Objects.requireNonNull(body, "body");
        this.await = await;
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

    public boolean await() {
        return await;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("left", left)
                .child("right", right)
                .child("body", body)
                .modifier("await", await)
                .toString();
    }
}
