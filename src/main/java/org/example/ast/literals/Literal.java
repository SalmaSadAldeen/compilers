package org.example.ast.literals;

import org.example.ast.ASTNode;

import java.util.Objects;

/** The token spelling includes quotes and escapes for strings, and preserves numeric formats. */
public final class Literal extends ASTNode {
    private final String value;

    public Literal(String value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public String value() {
        return value;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent).detail(value).toString();
    }
}
