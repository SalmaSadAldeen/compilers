package org.example;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SemanticAnalyzerTest {
    private List<String> diagnostics(String source) {
        var result = Main.parse(source, true);
        assertTrue(result.isValid(), () -> result.lexicalErrors() + " " + result.syntaxErrors());
        assertNotNull(result.ast());
        return result.semanticErrors();
    }

    @Test
    void checksAreOptionalAndDoNotChangeTheTree() {
        String source = "let x = y;\nlet y = 2;\nlet x = 3;";
        var plain = Main.parse(source);
        var checked = Main.parse(source, true);
        assertTrue(plain.semanticErrors().isEmpty());
        assertEquals(plain.ast().prettyPrint(""), checked.ast().prettyPrint(""));
        assertEquals(List.of("Semantic error at 1:8 - 'y' not declared",
                "Semantic error at 3:4 - 'x' already declared in this scope"), checked.semanticErrors());
    }

    @Test
    void functionsCaptureOuterNamesButDoNotLeakParametersOrLocals() {
        assertEquals(List.of("Semantic error at 7:0 - 'local' not declared",
                "Semantic error at 8:0 - 'arg' not declared"), diagnostics("""
                let value = 2;
                function outer(arg) {
                    let local = arg + value;
                    function inner(value) { return value + local; }
                    return inner(arg);
                }
                local;
                arg;
                """));
        assertTrue(diagnostics("function fact(n) { return n ? n * fact(n - 1) : 1; }").isEmpty());
    }

    @Test
    void isolatesArrowAndMethodScopesAndRejectsDuplicateParameters() {
        assertTrue(diagnostics("let f = x => x; let g = (x) => { let y = x; return y; };"
                + "class C { f(x) { return x; } g(x) { return x; } }").isEmpty());
        assertEquals(List.of("Semantic error at 1:14 - 'x' already declared in this scope"),
                diagnostics("function f(x, x) {}"));
        assertEquals(1, diagnostics("const f = (a) => { let a = 0; };").size());
    }

    @Test
    void checksBindingsInPatternsComputedKeysAndShorthandValues() {
        assertTrue(diagnostics("let o = {a: 1}; const {a: x, ...rest} = o; let y = {x, [x]: o.a};").isEmpty());
        assertEquals(2, diagnostics("let o = {missing, [key]: 1}; o.name;").size());
        assertEquals(1, diagnostics("const [n = n] = [];").size());
        assertEquals(1, diagnostics("const f = (x = x) => x;").size());
    }

    @Test
    void distinguishesRestDeclarationsFromAssignmentsAndChecksDefaults() {
        assertTrue(diagnostics("const {x, ...other} = {x: 1}; other.x;").isEmpty());
        assertTrue(diagnostics("function f(x, ...args) { return args[x]; }").isEmpty());
        assertTrue(diagnostics("let x, tail; ({x = 0, ...tail} = {});").isEmpty());
        var errors = diagnostics("({x = missing, ...tail} = {});");
        assertEquals(3, errors.size());
        assertTrue(errors.get(1).contains("'missing' not declared"));
        assertEquals(1, diagnostics("for ({...r} of []) {}").size());
    }

    @Test
    void distinguishesBlockAndFunctionBindings() {
        assertEquals(List.of("Semantic error at 3:0 - 'x' not declared"), diagnostics("""
                { let x = 1; var y = x; }
                y;
                x;
                """));
        assertTrue(diagnostics("let x = 0; { let x = 1; } x;").isEmpty());
        assertEquals(1, diagnostics("try {} catch (e) { e; } e;").size());
        assertEquals(1, diagnostics("let a = []; for (let x of a) { x; } x;").size());
        assertEquals(1, diagnostics("let a = []; for (x of a) {}").size());
    }

    @Test
    void recognizesImportedNamesAndReexports() {
        assertTrue(diagnostics("import a, {x as b} from 'pkg'; export {b as c}; export {z} from 'pkg'; a(b);").isEmpty());
        assertEquals(1, diagnostics("import {x as y} from 'pkg'; x;").size());
    }

    @Test
    void skipsChecksAfterLexicalOrSyntaxErrors() {
        for (String source : List.of("missing; let b = @;", "missing; const x;")) {
            var result = Main.parse(source, true);
            assertFalse(result.isValid());
            assertNull(result.ast());
            assertTrue(result.semanticErrors().isEmpty());
        }
    }
}
