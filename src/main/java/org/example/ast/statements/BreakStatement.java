package org.example.ast.statements;

import org.example.ast.ASTNode;

public final class BreakStatement extends ASTNode {
    private final ASTNode label;

    public BreakStatement(ASTNode label) {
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
