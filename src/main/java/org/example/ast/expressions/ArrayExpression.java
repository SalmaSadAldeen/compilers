package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A null element represents a hole. An explicit JavaScript null is a Literal. */
public final class ArrayExpression extends ASTNode {
    private final List<ASTNode> elements;

    public ArrayExpression(List<? extends ASTNode> elements) {
        this.elements = Collections.unmodifiableList(new ArrayList<>(elements));
    }

    public List<ASTNode> elements() {
        return elements;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .children("elements", elements)
                .toString();
    }
}
