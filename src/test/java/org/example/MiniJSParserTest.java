package org.example;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MiniJSParserTest {

    private MiniJSParser.ProgramContext parseTree(String source) {
        MiniJS lexer = new MiniJS(CharStreams.fromString(source));
        lexer.removeErrorListeners();
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        MiniJSParser parser = new MiniJSParser(tokens);
        parser.removeErrorListeners();
        var tree = parser.prog();
        assertEquals(0, parser.getNumberOfSyntaxErrors(), "Unexpected syntax error for: " + source);
        return assertInstanceOf(MiniJSParser.ProgramContext.class, tree);
    }

    private MiniJSParser.ExpressionContext firstExpression(MiniJSParser.StatementContext statement) {
        var stmt = assertInstanceOf(MiniJSParser.StmtExpressionContext.class, statement);
        var expr = assertInstanceOf(MiniJSParser.ExpressionStatementContext.class, stmt.expressionStmt());
        var sequence = assertInstanceOf(MiniJSParser.SequenceExpressionContext.class, expr.sequenceExpr());
        return sequence.expression(0);
    }

    private MiniJSParser.ExpressionContext parseExpression(String source) {
        return firstExpression(parseTree(source).statement(0));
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
    void generatedVisitorVisitsProgramAndLeftAssociativeAddition() {
        var visited = new ArrayList<String>();
        var visitor = new MiniJSParserBaseVisitor<Void>() {
            @Override
            public Void visitProgram(MiniJSParser.ProgramContext ctx) {
                visited.add("Program");
                return visitChildren(ctx);
            }

            @Override
            public Void visitAdditiveExpression(MiniJSParser.AdditiveExpressionContext ctx) {
                visited.add(ctx.op.getText());
                return visitChildren(ctx);
            }

            @Override
            public Void visitLiteral(MiniJSParser.LiteralContext ctx) {
                visited.add(ctx.getText());
                return null;
            }
        };
        visitor.visit(parseTree("1 + 2 + 3;"));
        assertEquals(List.of("Program", "+", "+", "1", "2", "3"), visited);
    }

    @Test
    void precedenceMatchesJavaScriptSpecification() {
        // 1 + 2 * 3 => 1 + (2 * 3)
        var addCtx = assertInstanceOf(MiniJSParser.AdditiveExpressionContext.class,
                parseExpression("1 + 2 * 3;"));
        assertInstanceOf(MiniJSParser.MultiplicativeExpressionContext.class, addCtx.expression(1));

        // a && !b => a && (!b)
        var andCtx = assertInstanceOf(MiniJSParser.LogicalAndExpressionContext.class,
                parseExpression("a && !b;"));
        assertInstanceOf(MiniJSParser.UnaryExpressionContext.class, andCtx.expression(1));

        // a || b && c => a || (b && c)
        var orCtx = assertInstanceOf(MiniJSParser.LogicalOrExpressionContext.class,
                parseExpression("a || b && c;"));
        assertInstanceOf(MiniJSParser.LogicalAndExpressionContext.class, orCtx.expression(1));

        // await f() + 1 => (await f()) + 1
        var sum = assertInstanceOf(MiniJSParser.AdditiveExpressionContext.class,
                parseExpression("await f() + 1;"));
        var awaited = assertInstanceOf(MiniJSParser.AwaitExpressionContext.class, sum.expression(0));
        assertInstanceOf(MiniJSParser.CallExpressionContext.class, awaited.expression());

        // yield 1 + 2 => yield (1 + 2)
        var yieldTree = parseTree("function* g() { yield 1 + 2; }");
        var fn = assertInstanceOf(MiniJSParser.StmtFunctionContext.class, yieldTree.statement(0));
        var decl = assertInstanceOf(MiniJSParser.FunctionDeclarationContext.class, fn.functionDecl());
        var body = assertInstanceOf(MiniJSParser.BlockStatementContext.class, decl.block());
        var yieldExpr = assertInstanceOf(MiniJSParser.YieldExpressionContext.class,
                firstExpression(body.statement(0)));
        var operand = assertInstanceOf(MiniJSParser.YieldArgumentContext.class, yieldExpr.yieldOperand());
        assertInstanceOf(MiniJSParser.AdditiveExpressionContext.class, operand.expression());
    }

    @Test
    void associativityMatchesJavaScriptSpecification() {
        // 2 ** 3 ** 2 => right-associative: 2 ** (3 ** 2)
        var powExpr = assertInstanceOf(MiniJSParser.PowerExpressionContext.class,
                parseExpression("2 ** 3 ** 2;"));
        assertEquals("2", powExpr.expression(0).getText());
        assertInstanceOf(MiniJSParser.PowerExpressionContext.class, powExpr.expression(1));

        // 8 / 4 / 2 => left-associative: (8 / 4) / 2
        var divExpr = assertInstanceOf(MiniJSParser.MultiplicativeExpressionContext.class,
                parseExpression("8 / 4 / 2;"));
        assertInstanceOf(MiniJSParser.MultiplicativeExpressionContext.class, divExpr.expression(0));
        assertEquals("2", divExpr.expression(1).getText());

        // 10 - 4 - 3 => left-associative: (10 - 4) - 3
        var subExpr = assertInstanceOf(MiniJSParser.AdditiveExpressionContext.class,
                parseExpression("10 - 4 - 3;"));
        assertInstanceOf(MiniJSParser.AdditiveExpressionContext.class, subExpr.expression(0));
        assertEquals("3", subExpr.expression(1).getText());

        // a ? 1 : b ? 2 : 3 => right-associative
        var condExpr = assertInstanceOf(MiniJSParser.ConditionalExpressionContext.class,
                parseExpression("a ? 1 : b ? 2 : 3;"));
        var alternate = assertInstanceOf(MiniJSParser.AlternateExpressionContext.class,
                condExpr.conditionalAlternate());
        assertInstanceOf(MiniJSParser.ConditionalExpressionContext.class, alternate.expression());

        // a = b = 3 => right-associative
        var assignExpr = assertInstanceOf(MiniJSParser.AssignmentExpressionContext.class,
                parseExpression("a = b = 3;"));
        assertEquals("a", assignExpr.expression(0).getText());
        assertInstanceOf(MiniJSParser.AssignmentExpressionContext.class, assignExpr.expression(1));
    }

    @Test
    void danglingElseBindsToNearestIf() {
        var tree = parseTree("if (a) if (b) x = 1; else x = 2;");
        var outer = assertInstanceOf(MiniJSParser.StmtIfContext.class, tree.statement(0));
        var outerIf = assertInstanceOf(MiniJSParser.IfStatementContext.class, outer.ifStmt());
        assertNull(outerIf.ELSE(), "Outer if must not claim the else");
        var inner = assertInstanceOf(MiniJSParser.StmtIfContext.class, outerIf.consequent);
        var innerIf = assertInstanceOf(MiniJSParser.IfStatementContext.class, inner.ifStmt());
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

    @ParameterizedTest
    @ValueSource(strings = {
            "let [x];", "var {x};", "let x, {y = 2};", "for (let [x]; ; ) {}",
            "{x} = obj;", "{x: obj.y} = obj;", "if (ok) {x} = obj;",
            "const f = () => {x} = obj;", "const f = () => {x: 1, y: 2};", "() => {...obj};",
            "a && b ?? c;", "a || b ?? c;", "a ?? b && c;", "a ?? b || c;", "x = a ?? b ?? c && d;",
            "obj.'name';", "obj.[key];", "obj?.'name';", "new obj.[key]();", "obj. 12;", "import.foo;",
            "x++.p = 2;", "x++[0] = 2;", "x--.p;", "x++?.y;", "x++();",
            "-2 ** 2;", "!x ** y;", "typeof x ** 2;", "a ** -b ** c;",
            "async function f() { return await x ** 2; }"
    })
    void rejectsInvalidContextsAndOperators(String source) {
        var result = Main.parse(source);
        assertFalse(result.syntaxErrors().isEmpty(), source);
        assertNull(result.ast());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "let x, [a] = arr, {b} = obj;", "for (let [x] of arr) {}", "for (var {y} in t) {}",
            "({x} = obj);", "const f = () => ({x} = obj);", "const f = () => ({x: 1, y: 2});",
            "const f = () => {x: 1;};", "const f = () => {x, y};", "let x = {a: 1}.a;",
            "a ?? (b || c);", "(a ?? b) && c;", "(a && b) ?? c;", "a || (b ?? c);", "a ?? b ?? c;",
            "obj['x'];", "obj.default = 1;", "obj?.return;", "obj?.[i];", "1..toString();",
            "(x++).p = 2;", "(x--)[0] = 2;", "x++ + y;", "++x ** 2;", "x++ ** 2;",
            "(-2) ** 2;", "2 ** -2;", "-(2 ** 2);", "async function f() { return (await x) ** 2; }"
    })
    void acceptsGroupedExpressionsAndValidBindings(String source) {
        assertValid(source);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "let [...a, b] = arr;", "const [x, ...a,] = arr;", "let [...a,,] = arr;",
            "let {...r, x} = obj;", "const {x, ...r,} = obj;", "let {x: ...r} = obj;",
            "let {...[a]} = obj;", "const [{...x, y}] = arr;", "try {} catch ([...x, y]) {}",
            "function f(...args, x) {}", "function f(...args,) {}", "(...a, b) => b;",
            "const f = (a, ...args,) => a;", "class C { f(...args, x) {} }",
            "for ([...x, y] of arr) {}", "for (let {...r, x} in obj) {}",
            "async function f() { for await ([...x,] of arr) {} }",
            "[...r,] = arr;", "({ ...r, x } = obj);", "const value = {x = 1};",
            "({x = 1});", "({x = {y = 2}} = obj);"
    })
    void rejectsMisplacedRestAndDefaultsOutsidePatterns(String source) {
        var result = Main.parse(source);
        assertTrue(result.lexicalErrors().isEmpty());
        assertFalse(result.syntaxErrors().isEmpty(), source);
        assertNull(result.ast());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "let [, a, , ...tail] = arr;", "let [...[x, y]] = arr;", "const {x, ...others} = obj;",
            "let [a, ,] = arr;", "let {x,} = obj;", "function f(x,) {}", "function f(...[a,b]) {}",
            "let f = (x, ...rest) => rest;", "for ([...items] of rows) {}",
            "const xs = [...arr, 1, ...tail,];", "let v = {...obj, x, ...more,};", "f(...xs, x, ...ys);",
            "([{x = 1}, ...rest] = rows);", "({x = 1, ...obj.rest} = value);"
    })
    void acceptsFinalRestAndAllowsSpreadBeforeOtherValues(String source) {
        assertValid(source);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "1 = 2;", "a + b = c;", "(a + b)++;", "++1;", "f() = x;",
            "true += 1;", "(a, b) = x;", "obj?.x = 2;", "obj?.x.y += 1;",
            "obj?.f().x++;", "--f();", "a++ = b;", "++(x = 2);", "x = 3 = y;",
            "x && y ||= z;", "this = x;", "obj?.[i]--;", "++[x];", "[x] += y;",
            "[x, 1] = values;", "({a: f()} = obj);", "[...rest, x] = arr;",
            "({a, ...rest,} = obj);", "for (1 of items) {}", "for (f() in obj) {}"
    })
    void invalidWriteTargetsAreSyntaxErrors(String source) {
        var result = Main.parse(source);
        assertTrue(result.lexicalErrors().isEmpty());
        assertFalse(result.syntaxErrors().isEmpty(), source);
        assertNull(result.ast());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "x = y = 2;", "obj.x += 1;", "arr[i]++;", "--obj.count;", "++(i);",
            "getObj().value = 1;", "(obj?.nested).value = 1;", "obj[key?.name]--;",
            "a &&= b;", "a ??= b;", "a **= b;", "a = b ? c : d = e;",
            "x = ++i + j--;", "++i * 3;", "-(x + y);", "!f();",
            "[a, , b = 1, ...tail] = values;", "({x, y: obj.z, ...rest} = record);",
            "[{x: [a, b]}, obj.key] = values;", "for (getObj().key in obj) {}",
            "for (obj[i] of list) {}", "class C { #n; inc() { return ++this.#n; } }"
    })
    void validWriteTargetsAndOrdinaryUnaryExpressionsStillParse(String source) {
        assertValid(source);
    }

    @Test
    void reportsInvalidTargetLocationsAndSkipsNameChecks() {
        var result = Main.parse("let x;\n  1 = x;\n  ++f();", true);
        assertEquals(2, result.syntaxErrors().size());
        assertTrue(result.syntaxErrors().get(0).contains("2:2"));
        assertTrue(result.syntaxErrors().get(1).contains("3:4"));
        assertTrue(result.semanticErrors().isEmpty());
        assertNull(result.ast());
    }
}
