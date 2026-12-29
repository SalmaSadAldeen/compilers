package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class AssignmentExpression extends ASTNode {
    private final String operator;
    private final ASTNode left;
    private final ASTNode right;

    public AssignmentExpression(String operator, ASTNode left, ASTNode right) {
        this.operator = Objects.requireNonNull(operator, "operator");
        this.left = Objects.requireNonNull(left, "left");
        this.right = Objects.requireNonNull(right, "right");
    }

    public String operator() {
        return operator;
    }

    public ASTNode left() {
        return left;
    }

    public ASTNode right() {
        return right;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent).detail(operator)
                .child("left", left)
                .child("right", right)
                .toString();
    }
}
