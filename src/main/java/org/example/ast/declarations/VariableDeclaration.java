package org.example.ast.declarations;

import org.example.ast.ASTNode;

import java.util.List;
import java.util.Objects;

public final class VariableDeclaration extends ASTNode {
    private final String kind;
    private final List<ASTNode> declarations;

    public VariableDeclaration(String kind, List<? extends ASTNode> declarations) {
        this.kind = Objects.requireNonNull(kind, "kind");
        this.declarations = List.copyOf(declarations);
    }

    public String kind() {
        return kind;
    }

    public List<ASTNode> declarations() {
        return declarations;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent).detail(kind)
                .children("declarations", declarations)
                .toString();
    }
}
