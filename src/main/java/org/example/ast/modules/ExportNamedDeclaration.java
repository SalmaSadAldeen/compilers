package org.example.ast.modules;

import org.example.ast.ASTNode;

import java.util.List;

public final class ExportNamedDeclaration extends ASTNode {
    private final ASTNode declaration;
    private final List<ASTNode> specifiers;
    private final ASTNode source;

    public ExportNamedDeclaration(
            ASTNode declaration,
            List<? extends ASTNode> specifiers,
            ASTNode source) {
        this.declaration = declaration;
        this.specifiers = List.copyOf(specifiers);
        this.source = source;
    }

    public ASTNode declaration() {
        return declaration;
    }

    public List<ASTNode> specifiers() {
        return specifiers;
    }

    public ASTNode source() {
        return source;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("declaration", declaration)
                .children("specifiers", specifiers)
                .child("source", source)
                .toString();
    }
}
