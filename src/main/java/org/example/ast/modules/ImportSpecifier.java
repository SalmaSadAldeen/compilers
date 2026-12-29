package org.example.ast.modules;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ImportSpecifier extends ASTNode {
    private final ASTNode imported;
    private final ASTNode local;

    public ImportSpecifier(ASTNode imported, ASTNode local) {
        this.imported = Objects.requireNonNull(imported, "imported");
        this.local = Objects.requireNonNull(local, "local");
    }

    public ASTNode imported() {
        return imported;
    }

    public ASTNode local() {
        return local;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("imported", imported)
                .child("local", local)
                .toString();
    }
}
