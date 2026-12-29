package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.Objects;

public final class TaggedTemplateExpression extends ASTNode {
    private final ASTNode tag;
    private final ASTNode quasi;

    public TaggedTemplateExpression(ASTNode tag, ASTNode quasi) {
        this.tag = Objects.requireNonNull(tag, "tag");
        this.quasi = Objects.requireNonNull(quasi, "quasi");
    }

    public ASTNode tag() {
        return tag;
    }

    public ASTNode quasi() {
        return quasi;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("tag", tag)
                .child("quasi", quasi)
                .toString();
    }
}
