package org.example.visitor;

import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;
import org.example.MiniJS;
import org.example.MiniJSParser.*;
import org.example.MiniJSParserBaseVisitor;
import org.example.ast.ASTNode;
import org.example.ast.Program;
import org.example.ast.declarations.*;
import org.example.ast.expressions.*;
import org.example.ast.literals.*;
import org.example.ast.members.*;
import org.example.ast.modules.*;
import org.example.ast.patterns.*;
import org.example.ast.statements.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Builds a MiniJS AST bottom-up from a successfully parsed program. */
public final class ASTBuilder extends MiniJSParserBaseVisitor<ASTNode> {
    private ASTNode optional(ParseTree tree) {
        return tree == null ? null : visit(tree);
    }

    private List<ASTNode> nodes(List<? extends ParseTree> trees) {
        return trees.stream().map(this::visit).toList();
    }

    private List<ASTNode> nodesWithTail(List<? extends ParseTree> trees, ParseTree tail) {
        var result = new ArrayList<ASTNode>();
        for (var tree : trees) result.add(visit(tree));
        if (tail != null) result.add(visit(tail));
        return result;
    }

    // ANTLR has one visitor return type. List rules temporarily carry their
    // results together until the enclosing node takes the list as a field.
    private static final class NodeList extends ASTNode {
        private final List<ASTNode> items;

        NodeList(List<ASTNode> items) {
            this.items = items;
        }

        @Override
        public String prettyPrint(String indent) {
            return items.stream().map(item -> item.prettyPrint(indent)).collect(Collectors.joining("\n"));
        }
    }

    private List<ASTNode> items(ParseTree listRule) {
        return listRule == null ? List.of() : ((NodeList) visit(listRule)).items;
    }

    private Identifier id(TerminalNode token) {
        return token == null ? null : new Identifier(token.getText());
    }

    private PrivateIdentifier privateId(TerminalNode token) {
        return new PrivateIdentifier(token.getText().substring(1));
    }

    private ASTNode withDefault(ASTNode target, ExpressionContext value) {
        return value == null ? target : new AssignmentPattern(target, visit(value));
    }

    // The parser reads assignment targets as expressions. Reinterpret only
    // target positions, leaving keys, member lookups and default values intact.
    private ASTNode asPattern(ASTNode node) {
        return switch (node) {
            case null -> null; // array hole
            case ArrayExpression array ->
                    new ArrayPattern(array.elements().stream().map(this::asPattern).toList());
            case ObjectExpression object ->
                    new ObjectPattern(object.properties().stream().map(this::asPattern).toList());
            case Property property -> new Property(property.kind(), property.key(), asPattern(property.value()),
                    property.computed(), property.method(), property.shorthand());
            case SpreadElement spread -> new RestElement(asPattern(spread.argument()));
            case AssignmentExpression assignment -> new AssignmentPattern(assignment.left(), assignment.right());
            default -> node;
        };
    }

    // Only commas at the array's own level count. A trailing comma after a
    // value ends its slot, but a comma in an empty slot denotes a hole.
    private List<ASTNode> arraySlots(List<ParseTree> children) {
        var elements = new ArrayList<ASTNode>();
        boolean empty = true;
        for (var child : children) {
            if (child instanceof ArrayElementContext || child instanceof BindingElementContext
                    || child instanceof RestBindingContext) {
                elements.add(visit(child));
                empty = false;
            } else if (child instanceof TerminalNode token && token.getSymbol().getType() == MiniJS.COMMA) {
                if (empty) elements.add(null);
                empty = true;
            }
        }
        return elements;
    }

    // Programs, declarations and binding patterns

    @Override
    public Program visitProgram(ProgramContext ctx) {
        return new Program(nodes(ctx.statement()));
    }

    @Override
    public ASTNode visitStmtBlock(StmtBlockContext ctx) {
        return visit(ctx.block());
    }

    @Override
    public ASTNode visitStmtEmpty(StmtEmptyContext ctx) {
        return visit(ctx.emptyStmt());
    }

    @Override
    public ASTNode visitStmtVariable(StmtVariableContext ctx) {
        return visit(ctx.variableStatement());
    }

    @Override
    public ASTNode visitStmtFunction(StmtFunctionContext ctx) {
        return visit(ctx.functionDecl());
    }

    @Override
    public ASTNode visitStmtClass(StmtClassContext ctx) {
        return visit(ctx.classDecl());
    }

    @Override
    public ASTNode visitStmtIf(StmtIfContext ctx) {
        return visit(ctx.ifStmt());
    }

    @Override
    public ASTNode visitStmtWhile(StmtWhileContext ctx) {
        return visit(ctx.whileStmt());
    }

    @Override
    public ASTNode visitStmtDoWhile(StmtDoWhileContext ctx) {
        return visit(ctx.doWhileStmt());
    }

    @Override
    public ASTNode visitStmtFor(StmtForContext ctx) {
        return visit(ctx.forStmt());
    }

    @Override
    public ASTNode visitStmtSwitch(StmtSwitchContext ctx) {
        return visit(ctx.switchStmt());
    }

    @Override
    public ASTNode visitStmtTry(StmtTryContext ctx) {
        return visit(ctx.tryStmt());
    }

    @Override
    public ASTNode visitStmtReturn(StmtReturnContext ctx) {
        return visit(ctx.returnStmt());
    }

    @Override
    public ASTNode visitStmtThrow(StmtThrowContext ctx) {
        return visit(ctx.throwStmt());
    }

    @Override
    public ASTNode visitStmtBreak(StmtBreakContext ctx) {
        return visit(ctx.breakStmt());
    }

    @Override
    public ASTNode visitStmtContinue(StmtContinueContext ctx) {
        return visit(ctx.continueStmt());
    }

    @Override
    public ASTNode visitStmtDebugger(StmtDebuggerContext ctx) {
        return visit(ctx.debuggerStmt());
    }

    @Override
    public ASTNode visitStmtWith(StmtWithContext ctx) {
        return visit(ctx.withStmt());
    }

    @Override
    public ASTNode visitStmtImport(StmtImportContext ctx) {
        return visit(ctx.importStatement());
    }

    @Override
    public ASTNode visitStmtExport(StmtExportContext ctx) {
        return visit(ctx.exportStatement());
    }

    @Override
    public ASTNode visitStmtLabeled(StmtLabeledContext ctx) {
        return visit(ctx.labeledStmt());
    }

    @Override
    public ASTNode visitStmtExpression(StmtExpressionContext ctx) {
        return visit(ctx.expressionStmt());
    }

    @Override
    public ASTNode visitBlockStatement(BlockStatementContext ctx) {
        return new BlockStatement(nodesWithTail(ctx.statement(), ctx.blockTail()));
    }

    @Override
    public ASTNode visitTrailingLabel(TrailingLabelContext ctx) {
        return new LabeledStatement(id(ctx.IDENTIFIER()), visit(ctx.blockTail()));
    }

    @Override
    public ASTNode visitTrailingExpression(TrailingExpressionContext ctx) {
        return new ExpressionStatement(visit(ctx.sequenceExpr()));
    }

    @Override
    public ASTNode visitEmptyStatement(EmptyStatementContext ctx) {
        return new EmptyStatement();
    }

    @Override
    public ASTNode visitVariableDeclaration(VariableDeclarationContext ctx) {
        return new VariableDeclaration(ctx.kind.getText(), nodes(ctx.declarator()));
    }

    @Override
    public ASTNode visitConstDeclaration(ConstDeclarationContext ctx) {
        return new VariableDeclaration(ctx.kind.getText(), nodes(ctx.initializedDeclarator()));
    }

    @Override
    public ASTNode visitVariableDeclarator(VariableDeclaratorContext ctx) {
        return new VariableDeclarator(visit(ctx.bindingTarget()), optional(ctx.expression()));
    }

    @Override
    public ASTNode visitInitializedVariableDeclarator(InitializedVariableDeclaratorContext ctx) {
        return new VariableDeclarator(visit(ctx.bindingTarget()), visit(ctx.expression()));
    }

    @Override
    public ASTNode visitBindingIdentifier(BindingIdentifierContext ctx) {
        return id(ctx.IDENTIFIER());
    }

    @Override
    public ASTNode visitArrayBinding(ArrayBindingContext ctx) {
        return visit(ctx.arrayBindingPattern());
    }

    @Override
    public ASTNode visitObjectBinding(ObjectBindingContext ctx) {
        return visit(ctx.objectBindingPattern());
    }

    @Override
    public ASTNode visitArrayPattern(ArrayPatternContext ctx) {
        return new ArrayPattern(arraySlots(ctx.children));
    }

    @Override
    public ASTNode visitObjectPattern(ObjectPatternContext ctx) {
        return new ObjectPattern(nodesWithTail(ctx.objectBindingProperty(), ctx.objectRest()));
    }

    @Override
    public ASTNode visitRestElement(RestElementContext ctx) {
        return new RestElement(visit(ctx.bindingTarget()));
    }

    @Override
    public ASTNode visitPatternElement(PatternElementContext ctx) {
        return withDefault(visit(ctx.bindingTarget()), ctx.expression());
    }

    @Override
    public ASTNode visitRestProperty(RestPropertyContext ctx) {
        return new RestElement(id(ctx.IDENTIFIER()));
    }

    @Override
    public ASTNode visitBindingProperty(BindingPropertyContext ctx) {
        return new Property("init", visit(ctx.propertyName()), visit(ctx.bindingElement()),
                ctx.propertyName() instanceof ComputedKeyContext);
    }

    @Override
    public ASTNode visitShorthandBindingProperty(ShorthandBindingPropertyContext ctx) {
        var key = id(ctx.IDENTIFIER());
        return new Property("init", key, withDefault(key, ctx.expression()), false, false, true);
    }

    // Statements and control flow

    private ASTNode loopBinding(VariableKindContext kind, BindingTargetContext target, ExpressionContext first) {
        if (target == null) return asPattern(visit(first));
        ASTNode binding = visit(target);
        return kind == null ? binding
                : new VariableDeclaration(kind.getText(), List.of(new VariableDeclarator(binding, null)));
    }

    @Override
    public ASTNode visitIfStatement(IfStatementContext ctx) {
        return new IfStatement(visit(ctx.test), visit(ctx.consequent), optional(ctx.alternate));
    }

    @Override
    public ASTNode visitWhileStatement(WhileStatementContext ctx) {
        return new WhileStatement(visit(ctx.expression()), visit(ctx.statement()));
    }

    @Override
    public ASTNode visitDoWhileStatement(DoWhileStatementContext ctx) {
        return new DoWhileStatement(visit(ctx.statement()), visit(ctx.expression()));
    }

    @Override
    public ASTNode visitForAwaitOfStatement(ForAwaitOfStatementContext ctx) {
        var head = (ForOfBindingContext) ctx.forOfHead();
        return new ForOfStatement(visit(head), visit(head.expression().getLast()), visit(ctx.statement()), true);
    }

    @Override
    public ASTNode visitForInOrOfStatement(ForInOrOfStatementContext ctx) {
        var head = (ForIteratorBindingContext) ctx.forIteratorHead();
        ASTNode left = visit(head);
        ASTNode right = visit(head.expression().getLast());
        ASTNode body = visit(ctx.statement());
        return head.IN() != null ? new ForInStatement(left, right, body) : new ForOfStatement(left, right, body);
    }

    @Override
    public ASTNode visitForStatement(ForStatementContext ctx) {
        return new ForStatement(optional(ctx.init), optional(ctx.test), optional(ctx.update), visit(ctx.statement()));
    }

    @Override
    public ASTNode visitForVariableDeclaration(ForVariableDeclarationContext ctx) {
        return new VariableDeclaration(ctx.kind.getText(), nodes(ctx.declarator()));
    }

    @Override
    public ASTNode visitForConstDeclaration(ForConstDeclarationContext ctx) {
        return new VariableDeclaration(ctx.kind.getText(), nodes(ctx.initializedDeclarator()));
    }

    @Override
    public ASTNode visitForExpression(ForExpressionContext ctx) {
        return visit(ctx.sequenceExpr());
    }

    @Override
    public ASTNode visitForOfBinding(ForOfBindingContext ctx) {
        return loopBinding(ctx.variableKind(), ctx.bindingTarget(), ctx.expression(0));
    }

    @Override
    public ASTNode visitForIteratorBinding(ForIteratorBindingContext ctx) {
        return loopBinding(ctx.variableKind(), ctx.bindingTarget(), ctx.expression(0));
    }

    @Override
    public ASTNode visitSwitchStatement(SwitchStatementContext ctx) {
        ASTNode discriminant = visit(ctx.expression());
        var cases = new ArrayList<ASTNode>();
        // The default clause may occur between two case clauses.
        for (var child : ctx.children) {
            if (child instanceof CaseClauseContext || child instanceof DefaultClauseContext) {
                cases.add(visit(child));
            }
        }
        return new SwitchStatement(discriminant, cases);
    }

    @Override
    public ASTNode visitSwitchCase(SwitchCaseContext ctx) {
        return new SwitchCase(visit(ctx.expression()), nodes(ctx.statement()));
    }

    @Override
    public ASTNode visitSwitchDefault(SwitchDefaultContext ctx) {
        return new SwitchCase(null, nodes(ctx.statement()));
    }

    @Override
    public ASTNode visitTryStatement(TryStatementContext ctx) {
        return new TryStatement(visit(ctx.block()), optional(ctx.catchHandler()), optional(ctx.finallyClause()));
    }

    @Override
    public ASTNode visitCatchClause(CatchClauseContext ctx) {
        return new CatchClause(optional(ctx.bindingTarget()), visit(ctx.block()));
    }

    @Override
    public ASTNode visitFinallyBlock(FinallyBlockContext ctx) {
        return visit(ctx.block());
    }

    @Override
    public ASTNode visitReturnStatement(ReturnStatementContext ctx) {
        return new ReturnStatement(optional(ctx.expression()));
    }

    @Override
    public ASTNode visitThrowStatement(ThrowStatementContext ctx) {
        return new ThrowStatement(visit(ctx.expression()));
    }

    @Override
    public ASTNode visitBreakStatement(BreakStatementContext ctx) {
        return new BreakStatement(id(ctx.IDENTIFIER()));
    }

    @Override
    public ASTNode visitContinueStatement(ContinueStatementContext ctx) {
        return new ContinueStatement(id(ctx.IDENTIFIER()));
    }

    @Override
    public ASTNode visitDebuggerStatement(DebuggerStatementContext ctx) {
        return new DebuggerStatement();
    }

    @Override
    public ASTNode visitWithStatement(WithStatementContext ctx) {
        return new WithStatement(visit(ctx.expression()), visit(ctx.statement()));
    }

    @Override
    public ASTNode visitLabeledStatement(LabeledStatementContext ctx) {
        return new LabeledStatement(id(ctx.IDENTIFIER()), visit(ctx.statement()));
    }

    @Override
    public ASTNode visitExpressionStatement(ExpressionStatementContext ctx) {
        return new ExpressionStatement(visit(ctx.sequenceExpr()));
    }

    // Functions and parameters

    @Override
    public ASTNode visitFunctionDeclaration(FunctionDeclarationContext ctx) {
        return new FunctionDeclaration(id(ctx.IDENTIFIER()), items(ctx.formalParameters()), visit(ctx.block()),
                ctx.asyncKeyword() != null, ctx.MULTIPLY() != null);
    }

    @Override
    public ASTNode visitFunctionExpression(FunctionExpressionContext ctx) {
        return new FunctionExpression(id(ctx.IDENTIFIER()), items(ctx.formalParameters()), visit(ctx.block()),
                ctx.asyncKeyword() != null, ctx.MULTIPLY() != null);
    }

    @Override
    public ASTNode visitParameters(ParametersContext ctx) {
        return new NodeList(items(ctx.formalParameterList()));
    }

    @Override
    public ASTNode visitParameterList(ParameterListContext ctx) {
        return new NodeList(nodesWithTail(ctx.formalParameter(), ctx.restBinding()));
    }

    @Override
    public ASTNode visitParameter(ParameterContext ctx) {
        return withDefault(visit(ctx.bindingTarget()), ctx.expression());
    }

    @Override
    public ASTNode visitArrowFunctionExpression(ArrowFunctionExpressionContext ctx) {
        return new ArrowFunctionExpression(items(ctx.arrowParameters()), visit(ctx.arrowBody()),
                ctx.asyncKeyword() != null);
    }

    @Override
    public ASTNode visitSingleArrowParameter(SingleArrowParameterContext ctx) {
        return new NodeList(List.of(id(ctx.IDENTIFIER())));
    }

    @Override
    public ASTNode visitParenthesizedArrowParameters(ParenthesizedArrowParametersContext ctx) {
        return visit(ctx.formalParameters());
    }

    @Override
    public ASTNode visitArrowBlockBody(ArrowBlockBodyContext ctx) {
        return visit(ctx.block());
    }

    @Override
    public ASTNode visitArrowExpressionBody(ArrowExpressionBodyContext ctx) {
        return visit(ctx.expression());
    }

    // Classes and methods

    private boolean computed(ClassElementNameContext name) {
        return name instanceof PublicElementNameContext key && key.propertyName() instanceof ComputedKeyContext;
    }

    private FunctionExpression method(FormalParametersContext params, BlockContext body,
                                      AsyncKeywordContext async, TerminalNode star) {
        return new FunctionExpression(null, items(params), visit(body), async != null, star != null);
    }

    @Override
    public ASTNode visitClassDeclaration(ClassDeclarationContext ctx) {
        return new ClassDeclaration(id(ctx.IDENTIFIER()), optional(ctx.expression()), visit(ctx.classMembers()));
    }

    @Override
    public ASTNode visitClassExpression(ClassExpressionContext ctx) {
        return new ClassExpression(id(ctx.IDENTIFIER()), optional(ctx.expression()), visit(ctx.classMembers()));
    }

    @Override
    public ASTNode visitClassBody(ClassBodyContext ctx) {
        var members = new ArrayList<ASTNode>();
        for (var element : ctx.classElement()) {
            if (!(element instanceof EmptyClassElementContext)) members.add(visit(element));
        }
        return new ClassBody(members);
    }

    @Override
    public ASTNode visitStaticBlock(StaticBlockContext ctx) {
        return new StaticBlock(((BlockStatement) visit(ctx.block())).body());
    }

    private boolean isConstructor(ASTNode key) {
        return key instanceof Identifier id && id.name().equals("constructor")
                || key instanceof Literal literal && (literal.value().equals("'constructor'")
                || literal.value().equals("\"constructor\""));
    }

    @Override
    public ASTNode visitMethodDefinition(MethodDefinitionContext ctx) {
        ASTNode key = visit(ctx.classElementName());
        boolean isStatic = ctx.staticKeyword() != null;
        boolean computed = computed(ctx.classElementName());
        String kind = "method";
        if (ctx.getOrSetKeyword() != null) {
            kind = ctx.getOrSetKeyword().getText();
        } else if (!isStatic && !computed && isConstructor(key)) {
            kind = "constructor";
        }
        var value = method(ctx.formalParameters(), ctx.block(), ctx.asyncKeyword(), ctx.MULTIPLY());
        return new MethodDefinition(kind, key, value, computed, isStatic);
    }

    @Override
    public ASTNode visitPropertyDefinition(PropertyDefinitionContext ctx) {
        return new PropertyDefinition(visit(ctx.classElementName()), optional(ctx.expression()),
                computed(ctx.classElementName()), ctx.staticKeyword() != null);
    }

    @Override
    public ASTNode visitPrivateIdentifier(PrivateIdentifierContext ctx) {
        return privateId(ctx.PRIVATE_IDENTIFIER());
    }

    @Override
    public ASTNode visitPublicElementName(PublicElementNameContext ctx) {
        return visit(ctx.propertyName());
    }

    // Modules. Each specifier has a single-token name on either side of an optional alias.

    private ASTNode moduleName(Token token) {
        return token.getType() == MiniJS.STRING ? new Literal(token.getText()) : new Identifier(token.getText());
    }

    @Override
    public ASTNode visitSideEffectImport(SideEffectImportContext ctx) {
        return new ImportDeclaration(List.of(), new Literal(ctx.STRING().getText()));
    }

    @Override
    public ASTNode visitImportDeclaration(ImportDeclarationContext ctx) {
        return new ImportDeclaration(items(ctx.importClause()), new Literal(ctx.STRING().getText()));
    }

    @Override
    public ASTNode visitDefaultImport(DefaultImportContext ctx) {
        var specifiers = new ArrayList<ASTNode>();
        specifiers.add(new ImportDefaultSpecifier(id(ctx.IDENTIFIER())));
        if (ctx.namespaceImport() != null) specifiers.add(visit(ctx.namespaceImport()));
        specifiers.addAll(items(ctx.namedImports()));
        return new NodeList(specifiers);
    }

    @Override
    public ASTNode visitNamespaceImportClause(NamespaceImportClauseContext ctx) {
        return new NodeList(List.of(visit(ctx.namespaceImport())));
    }

    @Override
    public ASTNode visitNamedImportClause(NamedImportClauseContext ctx) {
        return visit(ctx.namedImports());
    }

    @Override
    public ASTNode visitImportNamespaceSpecifier(ImportNamespaceSpecifierContext ctx) {
        return new ImportNamespaceSpecifier(id(ctx.IDENTIFIER()));
    }

    @Override
    public ASTNode visitImportSpecifiers(ImportSpecifiersContext ctx) {
        return new NodeList(nodes(ctx.importSpec()));
    }

    @Override
    public ASTNode visitImportSpecifier(ImportSpecifierContext ctx) {
        return new ImportSpecifier(moduleName(ctx.getStart()), moduleName(ctx.getStop()));
    }

    @Override
    public ASTNode visitExportDefaultDeclaration(ExportDefaultDeclarationContext ctx) {
        ASTNode value;
        if (ctx.defaultExportFunction() != null) value = visit(ctx.defaultExportFunction());
        else if (ctx.defaultExportClass() != null) value = visit(ctx.defaultExportClass());
        else value = visit(ctx.expression());
        return new ExportDefaultDeclaration(value);
    }

    @Override
    public ASTNode visitExportDeclaration(ExportDeclarationContext ctx) {
        ASTNode declaration;
        if (ctx.variableStatement() != null) declaration = visit(ctx.variableStatement());
        else if (ctx.functionDecl() != null) declaration = visit(ctx.functionDecl());
        else declaration = visit(ctx.classDecl());
        return new ExportNamedDeclaration(declaration, List.of(), null);
    }

    @Override
    public ASTNode visitExportAllDeclaration(ExportAllDeclarationContext ctx) {
        ASTNode alias = ctx.keywordAsName() != null ? visit(ctx.keywordAsName()) : id(ctx.IDENTIFIER());
        return new ExportAllDeclaration(new Literal(ctx.STRING().getText()), alias);
    }

    @Override
    public ASTNode visitExportNamedDeclaration(ExportNamedDeclarationContext ctx) {
        ASTNode source = ctx.STRING() == null ? null : new Literal(ctx.STRING().getText());
        return new ExportNamedDeclaration(null, items(ctx.namedExports()), source);
    }

    @Override
    public ASTNode visitDefaultFunctionDeclaration(DefaultFunctionDeclarationContext ctx) {
        return new FunctionDeclaration(id(ctx.IDENTIFIER()), items(ctx.formalParameters()), visit(ctx.block()),
                ctx.asyncKeyword() != null, ctx.MULTIPLY() != null);
    }

    @Override
    public ASTNode visitDefaultClassDeclaration(DefaultClassDeclarationContext ctx) {
        return new ClassDeclaration(id(ctx.IDENTIFIER()), optional(ctx.expression()), visit(ctx.classMembers()));
    }

    @Override
    public ASTNode visitExportSpecifiers(ExportSpecifiersContext ctx) {
        return new NodeList(nodes(ctx.exportSpec()));
    }

    @Override
    public ASTNode visitExportSpecifier(ExportSpecifierContext ctx) {
        return new ExportSpecifier(moduleName(ctx.getStart()), moduleName(ctx.getStop()));
    }

    // Expressions. Keep one ChainExpression around a continuous optional chain.
    // Parentheses start a new chain, so (a?.b).c differs from a?.b.c.
    private ASTNode access(ExpressionContext base, boolean optional, Function<ASTNode, ASTNode> extend) {
        ASTNode object = visit(base);
        if (object instanceof ChainExpression chain && !(base instanceof PrimaryExpressionNodeContext)) {
            return new ChainExpression(extend.apply(chain.expression()));
        }
        ASTNode result = extend.apply(object);
        return optional ? new ChainExpression(result) : result;
    }

    @Override
    public ASTNode visitMemberName(MemberNameContext ctx) {
        return ctx.PRIVATE_IDENTIFIER() != null ? privateId(ctx.PRIVATE_IDENTIFIER()) : new Identifier(ctx.getText());
    }

    @Override
    public ASTNode visitMemberExpression(MemberExpressionContext ctx) {
        return access(ctx.expression(), false, object -> new MemberExpression(object, visit(ctx.dotName()), false));
    }

    @Override
    public ASTNode visitOptionalChainExpression(OptionalChainExpressionContext ctx) {
        if (ctx.LPAREN() != null) {
            return access(ctx.expression(), true, call -> new CallExpression(call, items(ctx.argumentList()), true));
        }
        boolean computed = ctx.sequenceExpr() != null;
        return access(ctx.expression(), true, object -> {
            ASTNode property = computed ? visit(ctx.sequenceExpr()) : visit(ctx.dotName());
            return new MemberExpression(object, property, computed, true);
        });
    }

    @Override
    public ASTNode visitComputedMemberExpression(ComputedMemberExpressionContext ctx) {
        return access(ctx.expression(), false,
                object -> new MemberExpression(object, visit(ctx.sequenceExpr()), true));
    }

    @Override
    public ASTNode visitCallExpression(CallExpressionContext ctx) {
        return access(ctx.expression(), false, call -> new CallExpression(call, items(ctx.argumentList())));
    }

    @Override
    public ASTNode visitTaggedTemplateExpression(TaggedTemplateExpressionContext ctx) {
        return new TaggedTemplateExpression(visit(ctx.expression()), visit(ctx.templateString()));
    }

    @Override
    public ASTNode visitPostfixUpdateExpression(PostfixUpdateExpressionContext ctx) {
        return new UpdateExpression(ctx.op.getText(), visit(ctx.expression()), false);
    }

    @Override
    public ASTNode visitUnaryExpression(UnaryExpressionContext ctx) {
        ASTNode argument = visit(ctx.expression());
        return switch (ctx.op.getType()) {
            case MiniJS.INCREMENT, MiniJS.DECREMENT -> new UpdateExpression(ctx.op.getText(), argument, true);
            default -> new UnaryExpression(ctx.op.getText(), argument);
        };
    }

    @Override
    public ASTNode visitAwaitExpression(AwaitExpressionContext ctx) {
        return new AwaitExpression(visit(ctx.expression()));
    }

    @Override
    public ASTNode visitNewExpression(NewExpressionContext ctx) {
        return new NewExpression(visit(ctx.constructorTarget()), items(ctx.argumentList()));
    }

    @Override
    public ASTNode visitPowerExpression(PowerExpressionContext ctx) {
        return new BinaryExpression(ctx.op.getText(), visit(ctx.expression(0)), visit(ctx.expression(1)));
    }

    @Override
    public ASTNode visitMultiplicativeExpression(MultiplicativeExpressionContext ctx) {
        return new BinaryExpression(ctx.op.getText(), visit(ctx.expression(0)), visit(ctx.expression(1)));
    }

    @Override
    public ASTNode visitAdditiveExpression(AdditiveExpressionContext ctx) {
        return new BinaryExpression(ctx.op.getText(), visit(ctx.expression(0)), visit(ctx.expression(1)));
    }

    @Override
    public ASTNode visitShiftExpression(ShiftExpressionContext ctx) {
        return new BinaryExpression(ctx.op.getText(), visit(ctx.expression(0)), visit(ctx.expression(1)));
    }

    @Override
    public ASTNode visitPrivateInExpression(PrivateInExpressionContext ctx) {
        return new BinaryExpression(ctx.op.getText(), privateId(ctx.PRIVATE_IDENTIFIER()), visit(ctx.expression()));
    }

    @Override
    public ASTNode visitRelationalExpression(RelationalExpressionContext ctx) {
        return new BinaryExpression(ctx.op.getText(), visit(ctx.expression(0)), visit(ctx.expression(1)));
    }

    @Override
    public ASTNode visitEqualityExpression(EqualityExpressionContext ctx) {
        return new BinaryExpression(ctx.op.getText(), visit(ctx.expression(0)), visit(ctx.expression(1)));
    }

    @Override
    public ASTNode visitBitwiseAndExpression(BitwiseAndExpressionContext ctx) {
        return new BinaryExpression(ctx.op.getText(), visit(ctx.expression(0)), visit(ctx.expression(1)));
    }

    @Override
    public ASTNode visitBitwiseXorExpression(BitwiseXorExpressionContext ctx) {
        return new BinaryExpression(ctx.op.getText(), visit(ctx.expression(0)), visit(ctx.expression(1)));
    }

    @Override
    public ASTNode visitBitwiseOrExpression(BitwiseOrExpressionContext ctx) {
        return new BinaryExpression(ctx.op.getText(), visit(ctx.expression(0)), visit(ctx.expression(1)));
    }

    @Override
    public ASTNode visitLogicalAndExpression(LogicalAndExpressionContext ctx) {
        return new LogicalExpression(ctx.op.getText(), visit(ctx.expression(0)), visit(ctx.expression(1)));
    }

    @Override
    public ASTNode visitLogicalOrExpression(LogicalOrExpressionContext ctx) {
        return new LogicalExpression(ctx.op.getText(), visit(ctx.expression(0)), visit(ctx.expression(1)));
    }

    @Override
    public ASTNode visitNullishExpression(NullishExpressionContext ctx) {
        return new LogicalExpression(ctx.op.getText(), visit(ctx.expression(0)), visit(ctx.expression(1)));
    }

    @Override
    public ASTNode visitConditionalExpression(ConditionalExpressionContext ctx) {
        return new ConditionalExpression(visit(ctx.expression(0)), visit(ctx.expression(1)),
                visit(ctx.conditionalAlternate()));
    }

    @Override
    public ASTNode visitAssignmentExpression(AssignmentExpressionContext ctx) {
        return new AssignmentExpression(ctx.op.getText(), asPattern(visit(ctx.expression(0))), visit(ctx.expression(1)));
    }

    @Override
    public ASTNode visitYieldDelegationExpression(YieldDelegationExpressionContext ctx) {
        return new YieldExpression(visit(ctx.yieldOperand()), true);
    }

    @Override
    public ASTNode visitYieldExpression(YieldExpressionContext ctx) {
        return new YieldExpression(optional(ctx.yieldOperand()));
    }

    @Override
    public ASTNode visitArrowExpression(ArrowExpressionContext ctx) {
        return visit(ctx.arrowFunction());
    }

    @Override
    public ASTNode visitPrimaryExpressionNode(PrimaryExpressionNodeContext ctx) {
        return visit(ctx.primaryExpression());
    }

    @Override
    public ASTNode visitYieldArgument(YieldArgumentContext ctx) {
        return visit(ctx.expression());
    }

    @Override
    public ASTNode visitConstructorReference(ConstructorReferenceContext ctx) {
        ASTNode target = visit(ctx.primaryExpression());
        // Preserve interleaved dot and bracket lookups in new ns.table[i].Type().
        for (var child : ctx.children) {
            if (child instanceof DotNameContext key) {
                target = new MemberExpression(target, visit(key), false);
            } else if (child instanceof ExpressionContext index) {
                target = new MemberExpression(target, visit(index), true);
            }
        }
        return target;
    }

    @Override
    public ASTNode visitNestedConstructor(NestedConstructorContext ctx) {
        return new NewExpression(visit(ctx.constructorTarget()), items(ctx.argumentList()));
    }

    @Override
    public ASTNode visitAlternateExpression(AlternateExpressionContext ctx) {
        return visit(ctx.expression());
    }

    @Override
    public ASTNode visitSequenceExpression(SequenceExpressionContext ctx) {
        var expressions = nodes(ctx.expression());
        return expressions.size() == 1 ? expressions.getFirst() : new SequenceExpression(expressions);
    }

    @Override
    public ASTNode visitArguments(ArgumentsContext ctx) {
        return new NodeList(nodes(ctx.argument()));
    }

    @Override
    public ASTNode visitSpreadArgument(SpreadArgumentContext ctx) {
        return new SpreadElement(visit(ctx.expression()));
    }

    @Override
    public ASTNode visitExpressionArgument(ExpressionArgumentContext ctx) {
        return visit(ctx.expression());
    }

    // Primary expressions, arrays and objects

    @Override
    public ASTNode visitPrimaryLiteral(PrimaryLiteralContext ctx) {
        return visit(ctx.literalValue());
    }

    @Override
    public ASTNode visitIdentifier(IdentifierContext ctx) {
        return id(ctx.IDENTIFIER());
    }

    @Override
    public ASTNode visitThisExpression(ThisExpressionContext ctx) {
        return new ThisExpression();
    }

    @Override
    public ASTNode visitSuper(SuperContext ctx) {
        return new Super();
    }

    @Override
    public ASTNode visitPrimaryArray(PrimaryArrayContext ctx) {
        return visit(ctx.arrayLiteral());
    }

    @Override
    public ASTNode visitPrimaryObject(PrimaryObjectContext ctx) {
        return visit(ctx.objectLiteral());
    }

    @Override
    public ASTNode visitPrimaryFunction(PrimaryFunctionContext ctx) {
        return visit(ctx.functionExpr());
    }

    @Override
    public ASTNode visitPrimaryClass(PrimaryClassContext ctx) {
        return visit(ctx.classExpr());
    }

    @Override
    public ASTNode visitPrimaryTemplate(PrimaryTemplateContext ctx) {
        return visit(ctx.templateString());
    }

    @Override
    public ASTNode visitMetaProperty(MetaPropertyContext ctx) {
        return new MetaProperty(new Identifier(ctx.IMPORT().getText()), id(ctx.IDENTIFIER()));
    }

    @Override
    public ASTNode visitImportExpression(ImportExpressionContext ctx) {
        var args = items(ctx.argumentList());
        return switch (args.size()) {
            case 1 -> new ImportExpression(args.getFirst(), null);
            case 2 -> new ImportExpression(args.getFirst(), args.getLast());
            // MiniJS also accepts other arities. Preserve all arguments in that case.
            default -> new CallExpression(new Identifier(ctx.IMPORT().getText()), args);
        };
    }

    @Override
    public ASTNode visitParenthesizedExpression(ParenthesizedExpressionContext ctx) {
        return visit(ctx.sequenceExpr());
    }

    @Override
    public ASTNode visitLiteral(LiteralContext ctx) {
        return new Literal(ctx.getText());
    }

    @Override
    public ASTNode visitArrayExpression(ArrayExpressionContext ctx) {
        return new ArrayExpression(arraySlots(ctx.children));
    }

    @Override
    public ASTNode visitSpreadElement(SpreadElementContext ctx) {
        return new SpreadElement(visit(ctx.expression()));
    }

    @Override
    public ASTNode visitElementExpression(ElementExpressionContext ctx) {
        return visit(ctx.expression());
    }

    @Override
    public ASTNode visitObjectExpression(ObjectExpressionContext ctx) {
        return new ObjectExpression(nodes(ctx.objectProperty()));
    }

    @Override
    public ASTNode visitSpreadProperty(SpreadPropertyContext ctx) {
        return new SpreadElement(visit(ctx.expression()));
    }

    @Override
    public ASTNode visitProperty(PropertyContext ctx) {
        return new Property("init", visit(ctx.propertyName()), visit(ctx.expression()),
                ctx.propertyName() instanceof ComputedKeyContext);
    }

    @Override
    public ASTNode visitObjectMethod(ObjectMethodContext ctx) {
        ASTNode key = visit(ctx.propertyName());
        boolean method = ctx.getOrSetKeyword() == null;
        String kind = method ? "init" : ctx.getOrSetKeyword().getText();
        var value = method(ctx.formalParameters(), ctx.block(), ctx.asyncKeyword(), ctx.MULTIPLY());
        return new Property(kind, key, value, ctx.propertyName() instanceof ComputedKeyContext, method, false);
    }

    @Override
    public ASTNode visitShorthandProperty(ShorthandPropertyContext ctx) {
        var key = id(ctx.IDENTIFIER());
        return new Property("init", key, withDefault(key, ctx.expression()), false, false, true);
    }

    @Override
    public ASTNode visitIdentifierKey(IdentifierKeyContext ctx) {
        return id(ctx.IDENTIFIER());
    }

    @Override
    public ASTNode visitStringKey(StringKeyContext ctx) {
        return new Literal(ctx.STRING().getText());
    }

    @Override
    public ASTNode visitIntegerKey(IntegerKeyContext ctx) {
        return new Literal(ctx.INTEGER().getText());
    }

    @Override
    public ASTNode visitFloatKey(FloatKeyContext ctx) {
        return new Literal(ctx.FLOAT().getText());
    }

    @Override
    public ASTNode visitComputedKey(ComputedKeyContext ctx) {
        return visit(ctx.expression());
    }

    @Override
    public ASTNode visitKeywordKey(KeywordKeyContext ctx) {
        return visit(ctx.keywordAsName());
    }

    @Override
    public ASTNode visitReservedName(ReservedNameContext ctx) {
        return new Identifier(ctx.getText());
    }

    // Templates may have adjacent substitutions or several text tokens per segment.

    @Override
    public ASTNode visitTemplateLiteral(TemplateLiteralContext ctx) {
        var quasis = new ArrayList<ASTNode>();
        var expressions = new ArrayList<ASTNode>();
        var text = new StringBuilder();
        for (var part : ctx.templatePart()) {
            if (part instanceof TemplateElementContext segment) {
                text.append(visitTemplateElement(segment).value());
            } else {
                quasis.add(new TemplateElement(text.toString(), false));
                text.setLength(0);
                expressions.add(visit(part));
            }
        }
        quasis.add(new TemplateElement(text.toString(), true));
        return new TemplateLiteral(quasis, expressions);
    }

    @Override
    public TemplateElement visitTemplateElement(TemplateElementContext ctx) {
        return new TemplateElement(ctx.TEMPLATE_TEXT().getText(), false);
    }

    @Override
    public ASTNode visitTemplateInterpolation(TemplateInterpolationContext ctx) {
        return visit(ctx.expression());
    }

    // Syntax-only rules have no AST child. Their parents read kind, operator
    // and modifiers directly, and omit separators and empty class members.

    @Override
    public ASTNode visitDeclarationKind(DeclarationKindContext ctx) {
        return null;
    }

    @Override
    public ASTNode visitAssignmentOp(AssignmentOpContext ctx) {
        return null;
    }

    @Override
    public ASTNode visitAsyncModifier(AsyncModifierContext ctx) {
        return null;
    }

    @Override
    public ASTNode visitOfMarker(OfMarkerContext ctx) {
        return null;
    }

    @Override
    public ASTNode visitFromMarker(FromMarkerContext ctx) {
        return null;
    }

    @Override
    public ASTNode visitAsMarker(AsMarkerContext ctx) {
        return null;
    }

    @Override
    public ASTNode visitStaticModifier(StaticModifierContext ctx) {
        return null;
    }

    @Override
    public ASTNode visitAccessorKind(AccessorKindContext ctx) {
        return null;
    }

    @Override
    public ASTNode visitEmptyClassElement(EmptyClassElementContext ctx) {
        return null;
    }
}
