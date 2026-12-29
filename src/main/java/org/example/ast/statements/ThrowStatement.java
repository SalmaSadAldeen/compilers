package org.example.ast.statements;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ThrowStatement extends ASTNode {
    private final ASTNode argument;

    public ThrowStatement(ASTNode argument) {
        this.argument = Objects.requireNonNull(argument, "argument");
    }

    public ASTNode argument() {
        return argument;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("argument", argument)
                .toString();
    }
}
