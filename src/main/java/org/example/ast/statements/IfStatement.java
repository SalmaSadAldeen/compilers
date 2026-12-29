package org.example.ast.statements;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class IfStatement extends ASTNode {
    private final ASTNode test;
    private final ASTNode consequent;
    private final ASTNode alternate;

    public IfStatement(ASTNode test, ASTNode consequent, ASTNode alternate) {
        this.test = Objects.requireNonNull(test, "test");
        this.consequent = Objects.requireNonNull(consequent, "consequent");
        this.alternate = alternate;
    }

    public ASTNode test() {
        return test;
    }

    public ASTNode consequent() {
        return consequent;
    }

    public ASTNode alternate() {
        return alternate;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("test", test)
                .child("consequent", consequent)
                .child("alternate", alternate)
                .toString();
    }
}
