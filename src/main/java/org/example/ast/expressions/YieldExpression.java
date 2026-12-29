package org.example.ast.expressions;

import org.example.ast.ASTNode;

public final class YieldExpression extends ASTNode {
    private final ASTNode argument;
    private final boolean delegate;

    public YieldExpression(ASTNode argument) {
        this(argument, false);
    }

    public YieldExpression(ASTNode argument, boolean delegate) {
        this.argument = argument;
        this.delegate = delegate;
    }

    public ASTNode argument() {
        return argument;
    }

    public boolean delegate() {
        return delegate;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("argument", argument)
                .modifier("delegate", delegate)
                .toString();
    }
}
