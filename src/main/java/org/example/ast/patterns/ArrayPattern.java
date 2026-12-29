package org.example.ast.patterns;

import org.example.ast.ASTNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Null entries skip positions during destructuring. */
public final class ArrayPattern extends ASTNode {
    private final List<ASTNode> elements;

    public ArrayPattern(List<? extends ASTNode> elements) {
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
