package org.example.ast.statements;

import org.example.ast.ASTNode;

public final class DebuggerStatement extends ASTNode {

    @Override
    public String prettyPrint(String indent) {
        return node(indent).toString();
    }
}
