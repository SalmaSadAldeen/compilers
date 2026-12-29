package org.example.ast.statements;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ExpressionStatement extends ASTNode {
    private final ASTNode expression;

    public ExpressionStatement(ASTNode expression) {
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
