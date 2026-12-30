package org.example.semantic;

import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.RuleNode;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.example.MiniJS;
import org.example.MiniJSParser.*;
import org.example.MiniJSParserBaseVisitor;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Source-order name checks on a successful parse. No hoisting or implicit globals. */
public final class SemanticAnalyzer extends MiniJSParserBaseVisitor<Void> {
    private final Deque<Set<String>> scopes = new ArrayDeque<>();
    private final List<String> errors = new ArrayList<>();
    private Set<String> functionScope;

    private SemanticAnalyzer() {
        functionScope = new HashSet<>();
        scopes.push(functionScope);
    }

    public static List<String> analyze(ProgContext tree) {
        var analyzer = new SemanticAnalyzer();
        analyzer.visit(tree);
        return List.copyOf(analyzer.errors);
    }

    private void error(Token token, String message) {
        errors.add("Semantic error at " + token.getLine() + ":" + token.getCharPositionInLine()
                + " - '" + token.getText() + "' " + message);
    }

    private void declare(Token token, Set<String> scope) {
        if (!scope.add(token.getText())) error(token, "already declared in this scope");
    }

    private void declare(TerminalNode name) {
        if (name != null) declare(name.getSymbol(), scopes.peek());
    }

    private void use(Token name) {
        for (var scope : scopes) {
            if (scope.contains(name.getText())) return;
        }
        error(name, "not declared");
    }

    @Override
    public Void visitIdentifier(IdentifierContext ctx) {
        use(ctx.IDENTIFIER().getSymbol());
        return null;
    }

    @Override
    public Void visitShorthandProperty(ShorthandPropertyContext ctx) {
        // In {x} the value is a reference. In {x: 1} the key is just a name.
        use(ctx.IDENTIFIER().getSymbol());
        if (ctx.expression() != null) visit(ctx.expression());
        return null;
    }

    private static boolean isFunction(ParseTree ctx) {
        return ctx instanceof FunctionDeclarationContext || ctx instanceof DefaultFunctionDeclarationContext
                || ctx instanceof FunctionExpressionContext || ctx instanceof ArrowFunctionExpressionContext
                || ctx instanceof ObjectMethodContext || ctx instanceof MethodDefinitionContext;
    }

    private static boolean needsBlockScope(RuleNode ctx) {
        if (ctx instanceof BlockStatementContext) {
            // The outermost body shares the parameter scope.
            var parent = ctx.getParent();
            return !isFunction(parent) && !(parent instanceof ArrowBlockBodyContext)
                    && !(parent instanceof CatchClauseContext);
        }
        return ctx instanceof ForStmtContext || ctx instanceof SwitchStatementContext
                || ctx instanceof CatchClauseContext || ctx instanceof ClassExpressionContext;
    }

    @Override
    public Void visitChildren(RuleNode ctx) {
        boolean function = isFunction(ctx) || ctx instanceof StaticBlockContext;
        if (!function && !needsBlockScope(ctx)) return super.visitChildren(ctx);
        var enclosingFunction = functionScope;
        scopes.push(new HashSet<>());
        if (function) functionScope = scopes.peek();
        try {
            if (ctx instanceof FunctionExpressionContext fn) declare(fn.IDENTIFIER());
            if (ctx instanceof ClassExpressionContext cls) declare(cls.IDENTIFIER());
            return super.visitChildren(ctx);
        } finally {
            scopes.pop();
            functionScope = enclosingFunction;
        }
    }

    @Override
    public Void visitFunctionDeclaration(FunctionDeclarationContext ctx) {
        declare(ctx.IDENTIFIER());
        return visitChildren(ctx);
    }

    @Override
    public Void visitDefaultFunctionDeclaration(DefaultFunctionDeclarationContext ctx) {
        declare(ctx.IDENTIFIER());
        return visitChildren(ctx);
    }

    @Override
    public Void visitClassDeclaration(ClassDeclarationContext ctx) {
        declare(ctx.IDENTIFIER());
        return visitChildren(ctx);
    }

    @Override
    public Void visitDefaultClassDeclaration(DefaultClassDeclarationContext ctx) {
        declare(ctx.IDENTIFIER());
        return visitChildren(ctx);
    }

    @Override
    public Void visitSingleArrowParameter(SingleArrowParameterContext ctx) {
        declare(ctx.IDENTIFIER());
        return null;
    }

    // Only binding occurrences declare names. A bare target in "for (x of xs)"
    // refers to an existing name, including when the target is a pattern.
    private void binding(TerminalNode name) {
        for (ParseTree parent = name.getParent(); parent != null; parent = parent.getParent()) {
            if (parent instanceof ForIteratorBindingContext head) {
                loopBinding(name, head.variableKind());
                return;
            }
            if (parent instanceof ForOfBindingContext head) {
                loopBinding(name, head.variableKind());
                return;
            }
            if (parent instanceof VariableDeclarationContext decl && decl.kind.getType() == MiniJS.VAR
                    || parent instanceof ForVariableDeclarationContext init && init.kind.getType() == MiniJS.VAR) {
                declare(name.getSymbol(), functionScope);
                return;
            }
            if (isFunction(parent) || parent instanceof CatchClauseContext
                    || parent instanceof StatementContext) break;
        }
        declare(name);
    }

    private void loopBinding(TerminalNode name, VariableKindContext kind) {
        if (kind == null) use(name.getSymbol());
        else if (kind.getStart().getType() == MiniJS.VAR) declare(name.getSymbol(), functionScope);
        else declare(name);
    }

    @Override
    public Void visitVariableDeclarator(VariableDeclaratorContext ctx) {
        if (ctx.expression() != null) visit(ctx.expression());
        return visit(ctx.bindingTarget());
    }

    @Override
    public Void visitInitializedVariableDeclarator(InitializedVariableDeclaratorContext ctx) {
        visit(ctx.expression());
        return visit(ctx.bindingTarget());
    }

    @Override
    public Void visitParameter(ParameterContext ctx) {
        if (ctx.expression() != null) visit(ctx.expression());
        return visit(ctx.bindingTarget());
    }

    @Override
    public Void visitPatternElement(PatternElementContext ctx) {
        if (ctx.expression() != null) visit(ctx.expression());
        return visit(ctx.bindingTarget());
    }

    private Void iterator(BindingTargetContext target, List<ExpressionContext> expressions) {
        if (target == null) {
            visit(expressions.getFirst());
            return visit(expressions.getLast());
        }
        visit(expressions.getLast());
        return visit(target);
    }

    @Override
    public Void visitForOfBinding(ForOfBindingContext ctx) {
        return iterator(ctx.bindingTarget(), ctx.expression());
    }

    @Override
    public Void visitForIteratorBinding(ForIteratorBindingContext ctx) {
        return iterator(ctx.bindingTarget(), ctx.expression());
    }

    @Override
    public Void visitBindingIdentifier(BindingIdentifierContext ctx) {
        binding(ctx.IDENTIFIER());
        return null;
    }

    @Override
    public Void visitRestProperty(RestPropertyContext ctx) {
        binding(ctx.IDENTIFIER());
        return null;
    }

    @Override
    public Void visitShorthandBindingProperty(ShorthandBindingPropertyContext ctx) {
        if (ctx.expression() != null) visit(ctx.expression());
        binding(ctx.IDENTIFIER());
        return null;
    }

    @Override
    public Void visitDefaultImport(DefaultImportContext ctx) {
        declare(ctx.IDENTIFIER());
        return visitChildren(ctx);
    }

    @Override
    public Void visitImportNamespaceSpecifier(ImportNamespaceSpecifierContext ctx) {
        declare(ctx.IDENTIFIER());
        return null;
    }

    @Override
    public Void visitImportSpecifier(ImportSpecifierContext ctx) {
        declare(ctx.getStop(), scopes.peek());
        return null;
    }

    @Override
    public Void visitExportNamedDeclaration(ExportNamedDeclarationContext ctx) {
        // A re-export names bindings in another module.
        return ctx.fromKeyword() == null ? visitChildren(ctx) : null;
    }

    @Override
    public Void visitExportSpecifier(ExportSpecifierContext ctx) {
        use(ctx.getStart());
        return null;
    }
}
