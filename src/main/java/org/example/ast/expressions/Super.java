package org.example.ast.expressions;

import org.example.ast.ASTNode;

public final class Super extends ASTNode {

    @Override
    public String prettyPrint(String indent) {
        return node(indent).toString();
    }
}
