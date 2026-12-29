package org.example.ast.statements;

import org.example.ast.ASTNode;

import java.util.List;
import java.util.Objects;

public final class SwitchStatement extends ASTNode {
    private final ASTNode discriminant;
    private final List<ASTNode> cases;

    public SwitchStatement(ASTNode discriminant, List<? extends ASTNode> cases) {
        this.discriminant = Objects.requireNonNull(discriminant, "discriminant");
        this.cases = List.copyOf(cases);
    }

    public ASTNode discriminant() {
        return discriminant;
    }

    public List<ASTNode> cases() {
        return cases;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("discriminant", discriminant)
                .children("cases", cases)
                .toString();
    }
}
