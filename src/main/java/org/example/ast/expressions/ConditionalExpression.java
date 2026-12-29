package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class ConditionalExpression extends ASTNode {
    private final ASTNode test;
    private final ASTNode consequent;
    private final ASTNode alternate;

    public ConditionalExpression(ASTNode test, ASTNode consequent, ASTNode alternate) {
        this.test = Objects.requireNonNull(test, "test");
        this.consequent = Objects.requireNonNull(consequent, "consequent");
        this.alternate = Objects.requireNonNull(alternate, "alternate");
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
