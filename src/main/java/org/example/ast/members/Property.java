package org.example.ast.members;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class Property extends ASTNode {
    private final String kind;
    private final ASTNode key;
    private final ASTNode value;
    private final boolean computed;
    private final boolean method;
    private final boolean shorthand;

    public Property(String kind, ASTNode key, ASTNode value, boolean computed) {
        this(kind, key, value, computed, false, false);
    }

    public Property(
            String kind,
            ASTNode key,
            ASTNode value,
            boolean computed,
            boolean method,
            boolean shorthand) {
        this.kind = Objects.requireNonNull(kind, "kind");
        this.key = Objects.requireNonNull(key, "key");
        this.value = Objects.requireNonNull(value, "value");
        this.computed = computed;
        this.method = method;
        this.shorthand = shorthand;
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

    public boolean method() {
        return method;
    }

    public boolean shorthand() {
        return shorthand;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent).detail(kind)
                .child("key", key)
                .child("value", value)
                .field("computed", computed)
                .modifier("method", method)
                .modifier("shorthand", shorthand)
                .toString();
    }
}
