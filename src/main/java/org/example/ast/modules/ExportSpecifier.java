package org.example.ast.modules;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ExportSpecifier extends ASTNode {
    private final ASTNode local;
    private final ASTNode exported;

    public ExportSpecifier(ASTNode local, ASTNode exported) {
        this.local = Objects.requireNonNull(local, "local");
        this.exported = Objects.requireNonNull(exported, "exported");
    }

    public ASTNode local() {
        return local;
    }

    public ASTNode exported() {
        return exported;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("local", local)
                .child("exported", exported)
                .toString();
    }
}
