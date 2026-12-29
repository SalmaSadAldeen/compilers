package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.List;
import java.util.Objects;

public final class NewExpression extends ASTNode {
    private final ASTNode callee;
    private final List<ASTNode> arguments;

    public NewExpression(ASTNode callee, List<? extends ASTNode> arguments) {
        this.callee = Objects.requireNonNull(callee, "callee");
        this.arguments = List.copyOf(arguments);
    }

    public ASTNode callee() {
        return callee;
    }

    public List<ASTNode> arguments() {
        return arguments;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("callee", callee)
                .children("arguments", arguments)
                .toString();
    }
}
