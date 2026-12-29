package org.example.ast.statements;

import org.example.ast.ASTNode;

import java.util.List;

/** A null test denotes the default clause. */
public final class SwitchCase extends ASTNode {
    private final ASTNode test;
    private final List<ASTNode> consequent;

    public SwitchCase(ASTNode test, List<? extends ASTNode> consequent) {
        this.test = test;
        this.consequent = List.copyOf(consequent);
    }

    public ASTNode test() {
        return test;
    }

    public List<ASTNode> consequent() {
        return consequent;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("test", test)
                .children("consequent", consequent)
                .toString();
    }
}
