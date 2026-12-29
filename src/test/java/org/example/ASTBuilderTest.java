package org.example;

import org.example.ast.ASTNode;
import org.example.ast.Program;
import org.example.ast.declarations.VariableDeclaration;
import org.example.ast.declarations.VariableDeclarator;
import org.example.ast.expressions.*;
import org.example.ast.literals.Identifier;
import org.example.ast.literals.Literal;
import org.example.ast.patterns.ArrayPattern;
import org.example.ast.patterns.AssignmentPattern;
import org.example.ast.patterns.RestElement;
import org.example.ast.statements.*;
import org.example.visitor.ASTBuilder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ASTBuilderTest {
    private Program parse(String source) {
        var result = Main.parse(source);
        assertTrue(result.isValid(), () -> result.lexicalErrors() + " " + result.syntaxErrors());
        assertNotNull(result.ast());
        assertFalse(result.parseTree().isEmpty());
        return result.ast();
    }

    private ASTNode expression(String source) {
        var statement = assertInstanceOf(ExpressionStatement.class, parse(source + ";").body().getFirst());
        return statement.expression();
    }

    @Test
    void overridesEveryGeneratedVisitorMethod() throws ReflectiveOperationException {
        for (var method : MiniJSParserVisitor.class.getDeclaredMethods()) {
            ASTBuilder.class.getDeclaredMethod(method.getName(), method.getParameterTypes());
        }
    }

    @Test
    void buildsAssignmentExampleFromSource() {
        assertEquals("""
                Program
                  body:
                    VariableDeclaration [let]
                      declarations:
                        VariableDeclarator
                          id: Identifier [s]
                          init: BinaryExpression [+]
                            left: Identifier [a]
                            right: Identifier [b]
                    FunctionDeclaration
                      id: Identifier [add]
                      params:
                        Identifier [a]
                        Identifier [b]
                      body: BlockStatement
                        body:
                          VariableDeclaration [let]
                            declarations:
                              VariableDeclarator
                                id: Identifier [s]
                                init: BinaryExpression [+]
                                  left: Identifier [a]
                                  right: Identifier [b]
                          ReturnStatement
                            argument: Identifier [s]""", parse("""
                let s = a + b;
                function add(a, b) {
                    let s = a + b;
                    return s;
                }
                """).prettyPrint(""));
    }

    @Test
    void appliesPrecedenceAssociativityAndGrouping() {
        var sum = assertInstanceOf(BinaryExpression.class, expression("1 + 2 + 3 * 4"));
        assertEquals("+", assertInstanceOf(BinaryExpression.class, sum.left()).operator());
        assertEquals("*", assertInstanceOf(BinaryExpression.class, sum.right()).operator());
        var assignment = assertInstanceOf(AssignmentExpression.class, expression("a = b += (1 + 2) * 3"));
        var nested = assertInstanceOf(AssignmentExpression.class, assignment.right());
        assertEquals("+=", nested.operator());
        var product = assertInstanceOf(BinaryExpression.class, nested.right());
        assertEquals("*", product.operator());
        assertEquals("+", assertInstanceOf(BinaryExpression.class, product.left()).operator());
        var logical = assertInstanceOf(LogicalExpression.class, expression("a || b && !c"));
        var and = assertInstanceOf(LogicalExpression.class, logical.right());
        assertEquals("!", assertInstanceOf(UnaryExpression.class, and.right()).operator());
    }

    @Test
    void distinguishesMissingInitializerFromEmptyProgram() {
        assertTrue(parse("// no statements").body().isEmpty());
        var declaration = assertInstanceOf(VariableDeclaration.class, parse("let a = 1, b;").body().getFirst());
        assertEquals("let", declaration.kind());
        assertEquals(2, declaration.declarations().size());
        assertNull(assertInstanceOf(VariableDeclarator.class, declaration.declarations().getLast()).init());
    }

    @Test
    void retainsAsyncAndParameterStructure() {
        var arrow = assertInstanceOf(ArrowFunctionExpression.class,
                expression("async (a = 1, ...xs) => await api[a](...xs)"));
        assertTrue(arrow.async());
        assertInstanceOf(AssignmentPattern.class, arrow.params().getFirst());
        assertInstanceOf(RestElement.class, arrow.params().getLast());
        var awaited = assertInstanceOf(AwaitExpression.class, arrow.body());
        var call = assertInstanceOf(CallExpression.class, awaited.argument());
        assertTrue(assertInstanceOf(MemberExpression.class, call.call()).computed());
        assertInstanceOf(SpreadElement.class, call.arguments().getFirst());
    }

    @Test
    void keepsLoopSlotsAndSwitchCasesInSourceOrder() {
        var statements = parse("""
                for (;;i++) { if (x) break; }
                for (const x of arr) {}
                for (obj.key in table) {}
                switch (x) { case 1: break; default: f(); case 2: g(); }
                """).body();
        var loop = assertInstanceOf(ForStatement.class, statements.get(0));
        assertNull(loop.init());
        assertNull(loop.test());
        assertFalse(assertInstanceOf(UpdateExpression.class, loop.update()).prefix());
        var of = assertInstanceOf(ForOfStatement.class, statements.get(1));
        assertEquals("const", assertInstanceOf(VariableDeclaration.class, of.left()).kind());
        var in = assertInstanceOf(ForInStatement.class, statements.get(2));
        assertInstanceOf(MemberExpression.class, in.left());
        assertEquals("table", assertInstanceOf(Identifier.class, in.right()).name());
        var cases = assertInstanceOf(SwitchStatement.class, statements.get(3)).cases();
        assertEquals(3, cases.size());
        assertNull(assertInstanceOf(SwitchCase.class, cases.get(1)).test());
    }

    @Test
    void preservesHolesButNotTrailingCommas() {
        var statement = parse("let [, x,, y] = [1,, f(2, 3), null,];").body().getFirst();
        var declaration = assertInstanceOf(VariableDeclaration.class, statement);
        var binding = assertInstanceOf(VariableDeclarator.class, declaration.declarations().getFirst());
        var pattern = assertInstanceOf(ArrayPattern.class, binding.id()).elements();
        assertEquals(4, pattern.size());
        assertNull(pattern.get(0));
        assertNull(pattern.get(2));
        var values = assertInstanceOf(ArrayExpression.class, binding.init()).elements();
        assertEquals(4, values.size());
        assertNull(values.get(1));
        assertInstanceOf(CallExpression.class, values.get(2));
        assertEquals("null", assertInstanceOf(Literal.class, values.get(3)).value());
    }

    @Test
    void keepsOptionalChainsWithinParentheses() {
        var chain = assertInstanceOf(ChainExpression.class, expression("obj?.a.b()"));
        var call = assertInstanceOf(CallExpression.class, chain.expression());
        var member = assertInstanceOf(MemberExpression.class, call.call());
        assertTrue(assertInstanceOf(MemberExpression.class, member.object()).optional());
        var grouped = assertInstanceOf(MemberExpression.class, expression("(obj?.a).b"));
        assertInstanceOf(ChainExpression.class, grouped.object());
    }

    @Test
    void preservesEmptyAndAdjacentTemplateSegments() {
        var template = assertInstanceOf(TemplateLiteral.class, expression("`${x}${`nested`}$c`"));
        assertEquals(3, template.quasis().size());
        assertEquals("", assertInstanceOf(TemplateElement.class, template.quasis().get(1)).value());
        assertInstanceOf(TemplateLiteral.class, template.expressions().getLast());
        var tail = assertInstanceOf(TemplateElement.class, template.quasis().getLast());
        assertTrue(tail.tail());
        assertEquals("$c", tail.value());
    }

    @Test
    void rejectsErrorsBeforeVisitingRecoveredTrees() {
        var syntax = Main.parse("let ok = 0;\nlet x = 1 + ;");
        assertTrue(syntax.syntaxErrors().getFirst().contains("2:12"));
        assertNull(syntax.ast());
        assertTrue(syntax.parseTree().isEmpty());
        for (String source : new String[]{"let x = @;", "let x = `unfinished ${name"}) {
            var lexical = Main.parse(source);
            assertFalse(lexical.lexicalErrors().isEmpty());
            assertTrue(lexical.syntaxErrors().isEmpty());
            assertNull(lexical.ast());
        }
    }
}
