package org.example.ast.members;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class MethodDefinition extends ASTNode {
    private final String kind;
    private final ASTNode key;
    private final ASTNode value;
    private final boolean computed;
    private final boolean isStatic;

    public MethodDefinition(String kind, ASTNode key, ASTNode value, boolean computed) {
        this(kind, key, value, computed, false);
    }

    public MethodDefinition(
            String kind,
            ASTNode key,
            ASTNode value,
            boolean computed,
            boolean isStatic) {
        this.kind = Objects.requireNonNull(kind, "kind");
        this.key = Objects.requireNonNull(key, "key");
        this.value = Objects.requireNonNull(value, "value");
        this.computed = computed;
        this.isStatic = isStatic;
    }

    public String kind() {
        return kind;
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
        return node(indent).detail(kind)
                .child("key", key)
                .child("value", value)
                .field("computed", computed)
                .modifier("static", isStatic)
                .toString();
    }
}
