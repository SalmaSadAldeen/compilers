package org.example.ast.members;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class PropertyDefinition extends ASTNode {
    private final ASTNode key;
    private final ASTNode value;
    private final boolean computed;
    private final boolean isStatic;

    public PropertyDefinition(ASTNode key, ASTNode value, boolean computed) {
        this(key, value, computed, false);
    }

    public PropertyDefinition(ASTNode key, ASTNode value, boolean computed, boolean isStatic) {
        this.key = Objects.requireNonNull(key, "key");
        this.value = value;
        this.computed = computed;
        this.isStatic = isStatic;
    }

    public ASTNode key() {
        return key;
    }

    public ASTNode value() {
        return value;
    }

    public boolean computed() {
        return computed;
    }

    public boolean isStatic() {
        return isStatic;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("key", key)
                .child("value", value)
                .field("computed", computed)
                .modifier("static", isStatic)
                .toString();
    }
}
