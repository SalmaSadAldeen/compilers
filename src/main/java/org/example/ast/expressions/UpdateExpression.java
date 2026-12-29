package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class UpdateExpression extends ASTNode {
    private final String operator;
    private final ASTNode argument;
    private final boolean prefix;

    public UpdateExpression(String operator, ASTNode argument, boolean prefix) {
        this.operator = Objects.requireNonNull(operator, "operator");
        this.argument = Objects.requireNonNull(argument, "argument");
        this.prefix = prefix;
    }

    public String operator() {
        return operator;
    }

    public ASTNode argument() {
        return argument;
    }

    public boolean prefix() {
        return prefix;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent).detail(operator)
                .child("argument", argument)
                .field("prefix", prefix)
                .toString();
    }
}
