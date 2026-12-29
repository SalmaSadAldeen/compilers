package org.example.ast.expressions;

import org.example.ast.ASTNode;

import java.util.List;
import java.util.Objects;

/** The call field holds the invoked expression (callee in ESTree). */
public final class CallExpression extends ASTNode {
    private final ASTNode call;
    private final List<ASTNode> arguments;
    private final boolean optional;

    public CallExpression(ASTNode call, List<? extends ASTNode> arguments) {
        this(call, arguments, false);
    }

    public CallExpression(ASTNode call, List<? extends ASTNode> arguments, boolean optional) {
        this.call = Objects.requireNonNull(call, "call");
        this.arguments = List.copyOf(arguments);
        this.optional = optional;
    }

    public ASTNode call() {
        return call;
    }

    public List<ASTNode> arguments() {
        return arguments;
    }

    public boolean optional() {
        return optional;
    }

    @Override
    public String prettyPrint(String indent) {
        return node(indent)
                .child("call", call)
                .children("arguments", arguments)
                .modifier("optional", optional)
                .toString();
    }
}
