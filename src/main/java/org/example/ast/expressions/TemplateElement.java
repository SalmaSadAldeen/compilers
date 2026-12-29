package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.Objects;

/** A literal segment between interpolations. The last segment has tail set to true. */
public final class TemplateElement extends ASTNode {
    private final String value;
    private final boolean tail;

    public TemplateElement(String value, boolean tail) {
        this.value = Objects.requireNonNull(value, "value");
        this.tail = tail;
    }

    public String value() {
        return value;
    }

    public boolean tail() {
        return tail;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent).detail(value)
                .field("tail", tail)
                .toString();
    }
}
