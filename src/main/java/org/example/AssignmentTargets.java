package org.example;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.example.MiniJSParser.*;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Early syntax checks on the already parsed operand, before AST construction. */
final class AssignmentTargets {
    private final MiniJSParser parser;
    private final Set<Token> pendingDefaults = new LinkedHashSet<>();

    AssignmentTargets(MiniJSParser parser) {
        this.parser = parser;
    }

    // At '{x = 1}' we cannot yet tell if the enclosing object is a pattern.
    // Only defaults claimed by an assignment target may survive parsing.
    void recordDefault(Token name) {
        pendingDefaults.add(name);
    }

    void finish() {
        for (Token name : pendingDefaults) {
            parser.notifyErrorListeners(name, "Shorthand default requires a destructuring pattern", null);
        }
        pendingDefaults.clear();
    }

    void check(ExpressionContext target, boolean allowPattern) {
        if (!isTarget(target, allowPattern)) {
            parser.notifyErrorListeners(target.getStart(), "Invalid assignment target", null);
        }
    }

    private boolean isTarget(ExpressionContext target, boolean allowPattern) {
        if (target instanceof MemberExpressionContext member) {
            return !hasOptionalChain(member.expression());
        }
        if (target instanceof ComputedMemberExpressionContext member) {
            return !hasOptionalChain(member.expression());
        }
        if (!(target instanceof PrimaryExpressionNodeContext node)) return false;
        return switch (node.primaryExpression()) {
            case IdentifierContext id -> true;
            case ParenthesizedExpressionContext group ->
                    group.sequenceExpr() instanceof SequenceExpressionContext seq
                    && seq.expression().size() == 1 && isTarget(seq.expression(0), false);
            case PrimaryArrayContext array -> allowPattern
                    && array.arrayLiteral() instanceof ArrayExpressionContext pattern && arrayPattern(pattern);
            case PrimaryObjectContext object -> allowPattern
                    && object.objectLiteral() instanceof ObjectExpressionContext pattern && objectPattern(pattern);
            case null, default -> false;
        };
    }

    // Follow the receiver only. Parentheses end a chain, and an optional
    // lookup inside an index or argument does not make the receiver optional.
    private static boolean hasOptionalChain(ExpressionContext receiver) {
        while (true) {
            if (receiver instanceof MemberExpressionContext dot) receiver = dot.expression();
            else if (receiver instanceof ComputedMemberExpressionContext index) receiver = index.expression();
            else if (receiver instanceof CallExpressionContext call) receiver = call.expression();
            else return receiver instanceof OptionalChainExpressionContext;
        }
    }

    // An element may supply a default with '='. Its own left side has already
    // been checked by the assignment alternative in the grammar.
    private boolean patternElement(ExpressionContext element) {
        if (element instanceof AssignmentExpressionContext assignment) {
            return assignment.op.getStart().getType() == MiniJSParser.ASSIGN;
        }
        return isTarget(element, true);
    }

    private static boolean endsPattern(ParserRuleContext rest, List<TerminalNode> commas) {
        return commas.isEmpty() || commas.getLast().getSymbol().getTokenIndex() < rest.getStart().getTokenIndex();
    }

    private boolean arrayPattern(ArrayExpressionContext array) {
        for (var element : array.arrayElement()) {
            if (element instanceof SpreadElementContext rest) {
                return endsPattern(rest, array.COMMA()) && isTarget(rest.expression(), true);
            }
            if (!(element instanceof ElementExpressionContext item) || !patternElement(item.expression())) {
                return false;
            }
        }
        return true;
    }

    private boolean objectPattern(ObjectExpressionContext object) {
        for (var property : object.objectProperty()) {
            if (property instanceof ShorthandPropertyContext shorthand) {
                if (shorthand.ASSIGN() != null) pendingDefaults.remove(shorthand.IDENTIFIER().getSymbol());
                continue;
            }
            if (property instanceof SpreadPropertyContext rest) {
                return endsPattern(rest, object.COMMA()) && isTarget(rest.expression(), false);
            }
            if (!(property instanceof PropertyContext item) || !patternElement(item.expression())) {
                return false;
            }
        }
        return true;
    }
}
