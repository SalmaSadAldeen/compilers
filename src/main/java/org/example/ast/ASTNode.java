package org.example.ast;

import java.util.List;

/** Common component for leaves and composite nodes. */
public abstract class ASTNode {
    /** Indent every line, including the first. The result has no trailing newline. */
    public abstract String prettyPrint(String indent);

    protected final Printer node(String indent) {
        return new Printer(indent, getClass().getSimpleName());
    }

    /** Formats a single node. Children control their own representation. */
    protected static final class Printer {
        private static final String STEP = "  ";
        private final StringBuilder output = new StringBuilder();
        private final String fieldIndent;

        private Printer(String indent, String name) {
            output.append(indent).append(name);
            fieldIndent = indent + STEP;
        }

        public Printer detail(String text) {
            output.append(" [").append(text.replace("\r", "\\r").replace("\n", "\\n")
                    .replace("\u2028", "\\u2028").replace("\u2029", "\\u2029")).append(']');
            return this;
        }

        public Printer field(String name, boolean value) {
            output.append('\n').append(fieldIndent).append(name).append(": ").append(value);
            return this;
        }

        public Printer modifier(String name, boolean enabled) {
            return enabled ? field(name, true) : this;
        }

        public Printer child(String name, ASTNode child) {
            output.append('\n').append(fieldIndent).append(name).append(": ");
            if (child == null) {
                output.append("null");
            } else {
                // The field label already supplied the first line's indentation.
                String subtree = child.prettyPrint(fieldIndent);
                output.append(subtree, fieldIndent.length(), subtree.length());
            }
            return this;
        }

        public Printer children(String name, List<ASTNode> children) {
            output.append('\n').append(fieldIndent).append(name).append(':');
            if (children.isEmpty()) {
                output.append(" []");
            }
            String itemIndent = fieldIndent + STEP;
            for (ASTNode child : children) {
                // A missing array element occupies a position, as in [a, , b].
                output.append('\n').append(child == null ? itemIndent + "null" : child.prettyPrint(itemIndent));
            }
            return this;
        }

        @Override
        public String toString() {
            return output.toString();
        }
    }
}
