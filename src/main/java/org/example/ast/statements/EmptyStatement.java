package org.example.ast.statements;

import org.example.ast.ASTNode;

public final class EmptyStatement extends ASTNode {

    @Override
    public String prettyPrint(String indent) {
        return node(indent).toString();
    }
}
