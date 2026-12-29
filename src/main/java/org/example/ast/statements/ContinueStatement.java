package org.example.ast.statements;

import org.example.ast.ASTNode;

public final class ContinueStatement extends ASTNode {
    private final ASTNode label;

    public ContinueStatement(ASTNode label) {
        this.label = label;
    }

    public ASTNode label() {
        return label;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("label", label)
                .toString();
    }
}
