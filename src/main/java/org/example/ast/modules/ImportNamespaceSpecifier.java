package org.example.ast.modules;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ImportNamespaceSpecifier extends ASTNode {
    private final ASTNode local;

    public ImportNamespaceSpecifier(ASTNode local) {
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
