package org.example.ast.patterns;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class AssignmentPattern extends ASTNode {
    private final ASTNode left;
    private final ASTNode right;

    public AssignmentPattern(ASTNode left, ASTNode right) {
        this.left = Objects.requireNonNull(left, "left");
        this.right = Objects.requireNonNull(right, "right");
    }

    public ASTNode left() {
        return left;
    }

    public ASTNode right() {
        return right;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("left", left)
                .child("right", right)
                .toString();
    }
}
