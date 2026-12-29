package org.example.ast.modules;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ExportDefaultDeclaration extends ASTNode {
    private final ASTNode declaration;

    public ExportDefaultDeclaration(ASTNode declaration) {
        this.declaration = Objects.requireNonNull(declaration, "declaration");
    }

    public ASTNode declaration() {
        return declaration;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("declaration", declaration)
                .toString();
    }
}
