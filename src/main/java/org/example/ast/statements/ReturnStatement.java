package org.example.ast.statements;

import org.example.ast.ASTNode;

public final class ReturnStatement extends ASTNode {
    private final ASTNode argument;

    public ReturnStatement(ASTNode argument) {
        this.argument = argument;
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
