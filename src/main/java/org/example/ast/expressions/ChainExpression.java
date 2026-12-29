package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ChainExpression extends ASTNode {
    private final ASTNode expression;

    public ChainExpression(ASTNode expression) {
        this.expression = Objects.requireNonNull(expression, "expression");
    }

    public ASTNode expression() {
        return expression;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("expression", expression)
                .toString();
    }
}
