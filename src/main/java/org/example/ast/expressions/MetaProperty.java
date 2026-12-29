package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class MetaProperty extends ASTNode {
    private final ASTNode meta;
    private final ASTNode property;

    public MetaProperty(ASTNode meta, ASTNode property) {
        this.meta = Objects.requireNonNull(meta, "meta");
        this.property = Objects.requireNonNull(property, "property");
    }

    public ASTNode meta() {
        return meta;
    }

    public ASTNode property() {
        return property;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("meta", meta)
                .child("property", property)
                .toString();
    }
}
