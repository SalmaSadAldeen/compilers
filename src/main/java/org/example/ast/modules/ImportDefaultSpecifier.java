package org.example.ast.modules;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ImportDefaultSpecifier extends ASTNode {
    private final ASTNode local;

    public ImportDefaultSpecifier(ASTNode local) {
        this.local = Objects.requireNonNull(local, "local");
    }

    public ASTNode local() {
        return local;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("local", local)
                .toString();
    }
}
