package org.example;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class MiniJSParserTest {

    private MiniJSParser.ProgramContext parseTree(String source, MiniJSParser[] outParser) {
        MiniJS lexer = new MiniJS(CharStreams.fromString(source));
        lexer.removeErrorListeners();
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        MiniJSParser parser = new MiniJSParser(tokens);
        parser.removeErrorListeners();
        outParser[0] = parser;
        MiniJSParser.ProgramContext tree = parser.program();
        assertEquals(0, parser.getNumberOfSyntaxErrors(), "Unexpected syntax error for: " + source);
        return tree;
    }

    private void assertValid(String source) {
        Main.ParseResult result = Main.parse(source);
        assertTrue(result.lexicalErrors().isEmpty(), () -> "Lexical errors: " + result.lexicalErrors());
        assertTrue(result.syntaxErrors().isEmpty(), () -> "Syntax errors: " + result.syntaxErrors());
    }

    private void assertInvalidSyntax(String source) {
        Main.ParseResult result = Main.parse(source);
        assertFalse(result.syntaxErrors().isEmpty(), "Expected syntax error for: " + source);
    }

    @Test
    void validExampleFileParsesCleanly() throws Exception {
        String validJs = Files.readString(Path.of("examples/valid.js"), StandardCharsets.UTF_8);
        assertValid(validJs);
    }

    @Test
    void commentsAreIgnoredByParserInAllContexts() {
        assertValid("""
                #!/usr/bin/env node
                // header comment
                let x = /* inline */ 10;
                const add = (a, b) => a + /* middle */ 10 + b;
                let s = `${/* in template */ x + 1}`;
                let r = /* before regex */ x = /abc/g;
                """);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "let x = 1; const y = 2; var z;",
            "let [a, , b = 10, ...rest] = arr;",
            "const { a, b: renamed = 1, ...others } = obj;",
            "if (a > b) { x = 1; } else if (a == b) { x = 2; } else { x = 3; }",
            "for (let i = 0, j = 10; i < j, j > 0; i++, j--) { continue; }",
            "for (const key in obj) { break; }",
            "for (const item of items) { }",
            "async function f() { for await (const chunk of stream) { } }",
            "while (ok) { ok = false; } do { x++; } while (x < 3);",
            "switch (v) { case 1: break; default: return; case 2: throw new Error('e'); }",
            "try { risky(); } catch (e) { handle(e); } finally { cleanup(); }",
            "try { risky(); } catch { }"
    })
    void statementsAndControlFlowParse(String source) {
        assertValid(source);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "function sum(a, b = 0, ...rest) { return a + b; }",
            "const anon = function(x) { return x * 2; };",
            "const arrow1 = x => x + 1;",
            "const arrow2 = (a, b) => { return a + b; };",
            "async function fetchUser(id) { return await load(id); }",
            "const asyncArrow = async (url) => await fetch(url);",
            "const hof = fn => x => fn(fn(x));",
            "(function() { return 42; })();",
            "(() => console.log('IIFE'))();",
            "(function(x) { return x + 1; }(5));",
            "function* gen() { yield; yield 1 + 2; yield* other(); }",
            "async function* asyncGen() { yield await next(); }"
    })
    void allRequiredFunctionFormsParse(String source) {
        assertValid(source);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "class Counter extends Base { static total = 0; #count = 0; static { Counter.total++; } get value() { return this.#count; } static async load() {} hasCount(o) { return #count in o; } }",
            "let obj = { a: 1, b, async fetch() {}, get prop() { return 1; }, [key]: 2, ...spread };",
            "let val = a.b[0](1).c;",
            "let opt = user?.profile?.['name'] ?? fn?.(1, 2);",
            "let d = 1..toString() + 1.5.toFixed();",
            "let tpl = `sum=${1 + 2} ${`nested=${{k: 1}.k}`}`;",
            "import def, * as ns from 'pkg';",
            "import { a, default as d } from 'pkg';",
            "export default async function() {}",
            "export * as all from 'other';"
    })
    void classesModulesTemplatesAndMemberAccessParse(String source) {
        assertValid(source);
    }

    @Test
    void precedenceMatchesJavaScriptSpecification() {
        MiniJSParser[] p = new MiniJSParser[1];

        // 1 + 2 * 3 => 1 + (2 * 3)
        var addTree = parseTree("1 + 2 * 3;", p);
        var addExpr = addTree.statement(0).expressionStatement()
                .sequenceExpression().expression(0);
        assertInstanceOf(MiniJSParser.AdditiveExpressionContext.class, addExpr);
        var addCtx = (MiniJSParser.AdditiveExpressionContext) addExpr;
        assertInstanceOf(MiniJSParser.MultiplicativeExpressionContext.class, addCtx.expression(1));

        // a && !b => a && (!b)
        var andTree = parseTree("a && !b;", p);
        var andExpr = andTree.statement(0).expressionStatement()
                .sequenceExpression().expression(0);
        var andCtx = assertInstanceOf(MiniJSParser.LogicalAndExpressionContext.class, andExpr);
        assertInstanceOf(MiniJSParser.UnaryExpressionContext.class, andCtx.expression(1));

        // a || b && c => a || (b && c)
        var orTree = parseTree("a || b && c;", p);
        var orExpr = orTree.statement(0).expressionStatement()
                .sequenceExpression().expression(0);
        var orCtx = assertInstanceOf(MiniJSParser.LogicalOrExpressionContext.class, orExpr);
        assertInstanceOf(MiniJSParser.LogicalAndExpressionContext.class, orCtx.expression(1));

        // yield 1 + 2 => yield (1 + 2)
        var yieldTree = parseTree("function* g() { yield 1 + 2; }", p);
        var fnDecl = yieldTree.statement(0).functionDeclaration();
        var yieldStmt = fnDecl.block().statement(0).expressionStatement();
        var yieldExpr = assertInstanceOf(
                MiniJSParser.YieldExpressionContext.class,
                yieldStmt.sequenceExpression().expression(0));
        assertInstanceOf(MiniJSParser.AdditiveExpressionContext.class, yieldExpr.yieldOperand().expression());
    }

    @Test
    void associativityMatchesJavaScriptSpecification() {
        MiniJSParser[] p = new MiniJSParser[1];

        // 2 ** 3 ** 2 => right-associative: 2 ** (3 ** 2)
        var powTree = parseTree("2 ** 3 ** 2;", p);
        var powExpr = assertInstanceOf(
                MiniJSParser.PowerExpressionContext.class,
                powTree.statement(0).expressionStatement().sequenceExpression().expression(0));
        assertEquals("2", powExpr.expression(0).getText());
        assertInstanceOf(MiniJSParser.PowerExpressionContext.class, powExpr.expression(1));

        // 8 / 4 / 2 => left-associative: (8 / 4) / 2
        var divTree = parseTree("8 / 4 / 2;", p);
        var divExpr = assertInstanceOf(
                MiniJSParser.MultiplicativeExpressionContext.class,
                divTree.statement(0).expressionStatement().sequenceExpression().expression(0));
        assertInstanceOf(MiniJSParser.MultiplicativeExpressionContext.class, divExpr.expression(0));
        assertEquals("2", divExpr.expression(1).getText());

        // 10 - 4 - 3 => left-associative: (10 - 4) - 3
        var subTree = parseTree("10 - 4 - 3;", p);
        var subExpr = assertInstanceOf(
                MiniJSParser.AdditiveExpressionContext.class,
                subTree.statement(0).expressionStatement().sequenceExpression().expression(0));
        assertInstanceOf(MiniJSParser.AdditiveExpressionContext.class, subExpr.expression(0));
        assertEquals("3", subExpr.expression(1).getText());

        // a ? 1 : b ? 2 : 3 => right-associative
        var condTree = parseTree("a ? 1 : b ? 2 : 3;", p);
        var condExpr = assertInstanceOf(
                MiniJSParser.ConditionalExpressionContext.class,
                condTree.statement(0).expressionStatement().sequenceExpression().expression(0));
        assertInstanceOf(MiniJSParser.ConditionalExpressionContext.class, condExpr.conditionalAlternate().expression());

        // a = b = 3 => right-associative
        var assignTree = parseTree("a = b = 3;", p);
        var assignExpr = assertInstanceOf(
                MiniJSParser.AssignmentExpressionContext.class,
                assignTree.statement(0).expressionStatement().sequenceExpression().expression(0));
        assertEquals("a", assignExpr.expression(0).getText());
        assertInstanceOf(MiniJSParser.AssignmentExpressionContext.class, assignExpr.expression(1));
    }

    @Test
    void danglingElseBindsToNearestIf() {
        MiniJSParser[] p = new MiniJSParser[1];
        ParseTree tree = parseTree("if (a) if (b) x = 1; else x = 2;", p);
        var outerIf = ((MiniJSParser.ProgramContext) tree).statement(0).ifStatement();
        assertNull(outerIf.ELSE(), "Outer if must not claim the else");
        var innerIf = outerIf.statement(0).ifStatement();
        assertNotNull(innerIf.ELSE(), "Inner if must claim the else");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "let = 5;",
            "if (x) } {",
            "const x;",
            "let x = 1 + ;",
            "banana function f() {}",
            "hello x => x + 1;",
            "for (let x foo arr) {}",
            "async function f() { for await (let x in obj) {} }",
            "import x hello 'mod';",
            "class A { foo bar = 1; }",
            "let o = { #x: 1 };",
            "try { f(); }",
            "switch (x) { default: break; default: break; }",
            "let x = 5"
    })
    void invalidProgramsAreRejected(String source) {
        assertInvalidSyntax(source);
    }
}
