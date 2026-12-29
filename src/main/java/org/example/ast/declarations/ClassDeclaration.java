package org.example.ast.declarations;

import org.example.ast.ASTNode;

import java.util.Objects;

/** An anonymous default export may omit the class name. */
public final class ClassDeclaration extends ASTNode {
    private final ASTNode id;
    private final ASTNode superClass;
    private final ASTNode body;

    public ClassDeclaration(ASTNode id, ASTNode superClass, ASTNode body) {
        this.id = id;
        this.superClass = superClass;
        this.body = Objects.requireNonNull(body, "body");
    }

    public ASTNode id() {
        return id;
    }

    public ASTNode superClass() {
        return superClass;
    }

    public ASTNode body() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("id", id)
                .child("superClass", superClass)
                .child("body", body)
                .toString();
    }
}
