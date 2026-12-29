package org.example.ast;

import java.util.List;

public final class Program extends ASTNode {
    private final List<ASTNode> body;

    public Program(List<? extends ASTNode> body) {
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
