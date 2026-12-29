package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.List;

public final class ObjectExpression extends ASTNode {
    private final List<ASTNode> properties;

    public ObjectExpression(List<? extends ASTNode> properties) {
        this.properties = List.copyOf(properties);
    }

    public List<ASTNode> properties() {
        return properties;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .children("properties", properties)
                .toString();
    }
}
