package org.example.ast.patterns;

import org.example.ast.ASTNode;

import java.util.List;

public final class ObjectPattern extends ASTNode {
    private final List<ASTNode> properties;

    public ObjectPattern(List<? extends ASTNode> properties) {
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
