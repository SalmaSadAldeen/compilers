package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class MemberExpression extends ASTNode {
    private final ASTNode object;
    private final ASTNode property;
    private final boolean computed;
    private final boolean optional;

    public MemberExpression(ASTNode object, ASTNode property, boolean computed) {
        this(object, property, computed, false);
    }

    public MemberExpression(ASTNode object, ASTNode property, boolean computed, boolean optional) {
        this.object = Objects.requireNonNull(object, "object");
        this.property = Objects.requireNonNull(property, "property");
        this.computed = computed;
        this.optional = optional;
    }

    public ASTNode object() {
        return object;
    }

    public ASTNode property() {
        return property;
    }

    public boolean computed() {
        return computed;
    }

    public boolean optional() {
        return optional;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("object", object)
                .child("property", property)
                .field("computed", computed)
                .modifier("optional", optional)
                .toString();
    }
}
