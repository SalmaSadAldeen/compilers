package org.example.ast.declarations;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class VariableDeclarator extends ASTNode {
    private final ASTNode id;
    private final ASTNode init;

    public VariableDeclarator(ASTNode id, ASTNode init) {
        this.id = Objects.requireNonNull(id, "id");
        this.init = init;
    }

    public ASTNode id() {
        return id;
    }

    public ASTNode init() {
        return init;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("id", id)
                .child("init", init)
                .toString();
    }
}
