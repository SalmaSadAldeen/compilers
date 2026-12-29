package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class UnaryExpression extends ASTNode {
    private final String operator;
    private final ASTNode argument;

    public UnaryExpression(String operator, ASTNode argument) {
        this.operator = Objects.requireNonNull(operator, "operator");
        this.argument = Objects.requireNonNull(argument, "argument");
    }

    public String operator() {
        return operator;
    }

    public ASTNode argument() {
        return argument;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent).detail(operator)
                .child("argument", argument)
                .toString();
    }
}
