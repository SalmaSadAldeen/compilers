package org.example.ast.modules;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ExportAllDeclaration extends ASTNode {
    private final ASTNode source;
    private final ASTNode exported;

    public ExportAllDeclaration(ASTNode source, ASTNode exported) {
        this.source = Objects.requireNonNull(source, "source");
        this.exported = exported;
    }

    public ASTNode source() {
        return source;
    }

    public ASTNode exported() {
        return exported;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("source", source)
                .child("exported", exported)
                .toString();
    }
}
