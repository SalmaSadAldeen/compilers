package org.example.ast;

import org.example.ast.declarations.FunctionDeclaration;
import org.example.ast.declarations.VariableDeclaration;
import org.example.ast.declarations.VariableDeclarator;
import org.example.ast.expressions.ArrayExpression;
import org.example.ast.expressions.ArrowFunctionExpression;
import org.example.ast.expressions.AssignmentExpression;
import org.example.ast.expressions.AwaitExpression;
import org.example.ast.expressions.BinaryExpression;
import org.example.ast.expressions.CallExpression;
import org.example.ast.expressions.LogicalExpression;
import org.example.ast.expressions.MemberExpression;
import org.example.ast.expressions.TemplateElement;
import org.example.ast.expressions.TemplateLiteral;
import org.example.ast.expressions.UnaryExpression;
import org.example.ast.literals.Identifier;
import org.example.ast.literals.Literal;
import org.example.ast.patterns.ArrayPattern;
import org.example.ast.statements.BlockStatement;
import org.example.ast.statements.ExpressionStatement;
import org.example.ast.statements.ForStatement;
import org.example.ast.statements.IfStatement;
import org.example.ast.statements.ReturnStatement;
import org.example.ast.statements.TryStatement;
import org.example.ast.statements.WhileStatement;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ASTNodeTest {
    @Test
    void printsDeclarationAndFunctionFromAssignment() {
        var a = new Identifier("a");
        var b = new Identifier("b");
        var s = new Identifier("s");
        var declaration = new VariableDeclaration("let", List.of(
                new VariableDeclarator(s, new BinaryExpression("+", a, b))));
        var function = new FunctionDeclaration(new Identifier("add"), List.of(a, b),
                new BlockStatement(List.of(declaration, new ReturnStatement(s))));
        ASTNode program = new Program(List.of(declaration, function));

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
                            argument: Identifier [s]""", program.prettyPrint(""));
    }

    @Test
    void preservesNestedOperandsAndInitialIndentation() {
        var sum = new BinaryExpression("+",
                new BinaryExpression("+", new Literal("1"), new Literal("2")), new Literal("3"));
        assertEquals("""
                  BinaryExpression [+]
                    left: BinaryExpression [+]
                      left: Literal [1]
                      right: Literal [2]
                    right: Literal [3]
                """.stripTrailing(), sum.prettyPrint("  "));
    }

    @Test
    void distinguishesEmptyListsAbsentChildrenAndNullLiterals() {
        var loop = new ForStatement(null, null, null, new BlockStatement(List.of()));
        assertEquals("""
                ForStatement
                  init: null
                  test: null
                  update: null
                  body: BlockStatement
                    body: []""", loop.prettyPrint(""));
        assertEquals("Program\n  body: []", new Program(List.of()).prettyPrint(""));
        assertEquals("ReturnStatement\n  argument: null", new ReturnStatement(null).prettyPrint(""));
        assertEquals("ReturnStatement\n  argument: Literal [null]",
                new ReturnStatement(new Literal("null")).prettyPrint(""));
        assertEquals("VariableDeclarator\n  id: Identifier [x]\n  init: null",
                new VariableDeclarator(new Identifier("x"), null).prettyPrint(""));
    }

    @Test
    void printsAsyncCallsAndComputedMemberAccess() {
        var key = new Identifier("key");
        var member = new MemberExpression(new Identifier("api"), key, true);
        var call = new CallExpression(member, List.of(new Literal("42")));
        var arrow = new ArrowFunctionExpression(List.of(key), new AwaitExpression(call), true);

        assertEquals("""
                ArrowFunctionExpression
                  params:
                    Identifier [key]
                  body: AwaitExpression
                    argument: CallExpression
                      call: MemberExpression
                        object: Identifier [api]
                        property: Identifier [key]
                        computed: true
                      arguments:
                        Literal [42]
                  async: true""", arrow.prettyPrint(""));
        var fn = new FunctionDeclaration(new Identifier("f"), List.of(), new BlockStatement(List.of()), true);
        assertTrue(fn.async());
        assertFalse(fn.generator());
        assertTrue(fn.prettyPrint("").contains("async: true"));
        assertTrue(new MemberExpression(new Identifier("api"), key, false, true)
                .prettyPrint("").endsWith("computed: false\n  optional: true"));
    }

    @Test
    void printsNestedControlFlowAndOperators() {
        var x = new Identifier("x");
        var enabled = new Identifier("enabled");
        var condition = new LogicalExpression("&&", enabled, new UnaryExpression("!", x));
        var change = new AssignmentExpression("+=", x, new Literal("1"));
        var loop = new WhileStatement(condition, new IfStatement(enabled, new ExpressionStatement(change), null));
        assertEquals("""
                WhileStatement
                  test: LogicalExpression [&&]
                    left: Identifier [enabled]
                    right: UnaryExpression [!]
                      argument: Identifier [x]
                  body: IfStatement
                    test: Identifier [enabled]
                    consequent: ExpressionStatement
                      expression: AssignmentExpression [+=]
                        left: Identifier [x]
                        right: Literal [1]
                    alternate: null""", loop.prettyPrint(""));
    }

    @Test
    void copiesChildListsAndRetainsArrayHoles() {
        var values = new ArrayList<ASTNode>(Arrays.asList(new Identifier("a"), null, new Identifier("b")));
        var array = new ArrayExpression(values);
        var pattern = new ArrayPattern(values);
        values.clear();
        assertEquals("""
                ArrayExpression
                  elements:
                    Identifier [a]
                    null
                    Identifier [b]""", array.prettyPrint(""));
        assertEquals(array.elements(), pattern.elements());
        assertThrows(UnsupportedOperationException.class, () -> array.elements().clear());
        assertThrows(UnsupportedOperationException.class, () -> pattern.elements().clear());

        values.add(new ExpressionStatement(array));
        var program = new Program(values);
        values.clear();
        assertEquals(1, program.body().size());
        assertThrows(UnsupportedOperationException.class, () -> program.body().clear());
    }

    @Test
    void preservesSourceSpellingAndKeepsTemplateTextOnOneLine() {
        assertEquals("Literal [0xAB_CD]", new Literal("0xAB_CD").prettyPrint(""));
        assertEquals("Literal ['abc']", new Literal("'abc'").prettyPrint(""));
        var template = new TemplateLiteral(
                List.of(new TemplateElement("Hello\n", false), new TemplateElement("", true)),
                List.of(new Identifier("name")));
        assertEquals("""
                TemplateLiteral
                  quasis:
                    TemplateElement [Hello\\n]
                      tail: false
                    TemplateElement []
                      tail: true
                  expressions:
                    Identifier [name]""", template.prettyPrint(""));
    }

    @Test
    void rejectsMissingRequiredChildrenAndMalformedComposites() {
        assertThrows(NullPointerException.class, () -> new BinaryExpression("+", new Literal("1"), null));
        assertThrows(IllegalArgumentException.class, () -> new TemplateLiteral(List.of(), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new TryStatement(new BlockStatement(List.of()), null, null));
    }
}
