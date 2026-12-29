package org.example.ast.expressions;

import org.example.ast.ASTNode;

public final class ThisExpression extends ASTNode {

    @Override
    public String prettyPrint(String indent) {
        return node(indent).toString();
    }
}
