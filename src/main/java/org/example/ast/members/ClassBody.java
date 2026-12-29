package org.example.ast.members;

import org.example.ast.ASTNode;

import java.util.List;

public final class ClassBody extends ASTNode {
    private final List<ASTNode> body;

    public ClassBody(List<? extends ASTNode> body) {
        this.body = List.copyOf(body);
    }

    public List<ASTNode> body() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .children("body", body)
                .toString();
    }
}
