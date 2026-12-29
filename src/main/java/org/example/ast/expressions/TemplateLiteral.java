package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.List;

public final class TemplateLiteral extends ASTNode {
    private final List<ASTNode> quasis;
    private final List<ASTNode> expressions;

    public TemplateLiteral(List<? extends ASTNode> quasis, List<? extends ASTNode> expressions) {
        this.quasis = List.copyOf(quasis);
        this.expressions = List.copyOf(expressions);
        if (this.quasis.size() != this.expressions.size() + 1) {
            throw new IllegalArgumentException("Expected one more template segment than expressions");
        }
    }

    public List<ASTNode> quasis() {
        return quasis;
    }

    public List<ASTNode> expressions() {
        return expressions;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .children("quasis", quasis)
                .children("expressions", expressions)
                .toString();
    }
}
