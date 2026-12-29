package org.example.ast.literals;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class PrivateIdentifier extends ASTNode {
    private final String name;

    public PrivateIdentifier(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    public String name() {
        return name;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent).detail(name).toString();
    }
}
