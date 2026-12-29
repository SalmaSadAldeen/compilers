package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.List;

public final class SequenceExpression extends ASTNode {
    private final List<ASTNode> expressions;

    public SequenceExpression(List<? extends ASTNode> expressions) {
        this.expressions = List.copyOf(expressions);
    }

    public List<ASTNode> expressions() {
        return expressions;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .children("expressions", expressions)
                .toString();
    }
}
