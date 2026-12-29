package org.example;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;
import org.example.ast.Program;
import org.example.semantic.SemanticAnalyzer;
import org.example.visitor.ASTBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class Main {
    public record ParseResult(
            List<String> lexicalErrors,
            List<String> syntaxErrors,
            List<String> semanticErrors,
            String parseTree,
            Program ast) {
        /** Semantic diagnostics do not prevent construction of a valid syntax tree. */
        public boolean isValid() {
            return lexicalErrors.isEmpty() && syntaxErrors.isEmpty();
        }
    }

    public static void main(String[] args) throws IOException {
        boolean checkNames = false;
        String filePath = null;
        for (String arg : args) {
            if (arg.equals("--semantic")) checkNames = true;
            else if (filePath == null) filePath = arg;
            else throw new IllegalArgumentException("Usage: Main [--semantic] [file.js]");
        }
        if (filePath == null) filePath = "src/input.js";

        CharStream input = CharStreams.fromPath(
                Paths.get(filePath), StandardCharsets.UTF_8);
        ParseResult result = parseCharStream(input, true, checkNames);
        if (result.isValid()) {
            if (checkNames) {
                System.out.println("\n--- Semantic Errors: " + result.semanticErrors().size() + " ---");
                result.semanticErrors().forEach(System.out::println);
            }
            System.out.println("\n--- Abstract Syntax Tree (AST) ---");
            System.out.println(result.ast().prettyPrint(""));
        }
    }

    public static ParseResult parse(String source) {
        return parse(source, false);
    }

    public static ParseResult parse(String source, boolean checkNames) {
        return parseCharStream(CharStreams.fromString(source), false, checkNames);
    }

    private static ParseResult parseCharStream(CharStream input, boolean report, boolean checkNames) {
        List<String> errors = new ArrayList<>();
        Deque<Token> openTemplates = new ArrayDeque<>();
        Deque<Token> openExpressions = new ArrayDeque<>();
        MiniJS lexer = new MiniJS(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(
                    Recognizer<?, ?> recognizer,
                    Object offendingSymbol,
                    int line,
                    int column,
                    String message,
                    RecognitionException exception) {
                errors.add("Error at " + line + ":" + column
                        + " - " + message);
            }
        });

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill();
        for (Token token : tokens.getTokens()) {
            int type = token.getType();
            if (type == Token.EOF)
                break;

            // Keep track of delimiters for reporting unfinished templates.
            if (type == MiniJS.TEMPLATE_START) {
                openTemplates.push(token);
            } else if (type == MiniJS.TEMPLATE_END) {
                if (!openTemplates.isEmpty())
                    openTemplates.pop();
            } else if (type == MiniJS.TEMPLATE_EXPR_START) {
                openExpressions.push(token);
            } else if (type == MiniJS.TEMPLATE_EXPR_END) {
                if (!openExpressions.isEmpty())
                    openExpressions.pop();
            }

            if (isErrorToken(type)) {
                errors.add("Error at " + token.getLine() + ":"
                        + token.getCharPositionInLine() + " - "
                        + lexer.getVocabulary().getSymbolicName(type)
                        + ": " + printable(token.getText()));
            }
        }

        for (Token token : openExpressions) {
            errors.add("Error at " + token.getLine() + ":"
                    + token.getCharPositionInLine()
                    + " - Unclosed template interpolation");
        }
        for (Token token : openTemplates) {
            errors.add("Error at " + token.getLine() + ":"
                    + token.getCharPositionInLine()
                    + " - Unclosed template literal");
        }

        if (report) {
            printTokens(lexer, tokens.getTokens());
            System.out.println("\n--- Lexical Errors: " + errors.size() + " ---");
            errors.forEach(System.out::println);
        }
        if (!errors.isEmpty()) {
            if (report) {
                System.out.println("\n--- Syntax Analysis Skipped (fix lexical errors first) ---");
            }
            return new ParseResult(List.copyOf(errors), List.of(), List.of(), "", null);
        }

        List<String> syntaxErrors = new ArrayList<>();
        MiniJSParser parser = new MiniJSParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(
                    Recognizer<?, ?> recognizer,
                    Object offendingSymbol,
                    int line,
                    int column,
                    String message,
                    RecognitionException exception) {
                String tokenText = offendingSymbol instanceof Token t
                        ? printable(t.getText())
                        : String.valueOf(offendingSymbol);
                syntaxErrors.add("Syntax error at " + line + ":" + column
                        + " near [" + tokenText + "] - " + message);
            }
        });

        var tree = parser.prog();
        if (report) {
            System.out.println("\n--- Syntax Errors: " + syntaxErrors.size() + " ---");
            syntaxErrors.forEach(System.out::println);
        }
        if (!syntaxErrors.isEmpty()) {
            return new ParseResult(List.of(), List.copyOf(syntaxErrors), List.of(), "", null);
        }

        Program ast = (Program) new ASTBuilder().visit(tree);
        List<String> semanticErrors = checkNames ? SemanticAnalyzer.analyze(tree) : List.of();
        return new ParseResult(List.of(), List.of(), semanticErrors, tree.toStringTree(parser), ast);
    }

    private static void printTokens(MiniJS lexer, List<Token> tokens) {
        System.out.println("--- Tokens Found ---");
        for (Token token : tokens) {
            if (token.getType() == Token.EOF || isErrorToken(token.getType())) continue;
            String typeName = lexer.getVocabulary()
                    .getSymbolicName(token.getType());
            if (typeName == null) {
                typeName = lexer.getVocabulary()
                        .getDisplayName(token.getType());
            }
            System.out.printf(
                    "Text: [%s] -> Type: %s (%d:%d)%n",
                    printable(token.getText()),
                    typeName,
                    token.getLine(),
                    token.getCharPositionInLine());
        }
    }

    private static boolean isErrorToken(int type) {
        return type == MiniJS.INVALID_CHAR
                || type == MiniJS.INVALID_NUMBER
                || type == MiniJS.INVALID_EXPONENT
                || type == MiniJS.INVALID_STRING
                || type == MiniJS.UNCLOSED_STRING
                || type == MiniJS.UNCLOSED_BLOCK_COMMENT;
    }

    private static String printable(String text) {
        if (text == null)
            return "";
        return text.replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t")
                .replace(String.valueOf((char) 0x2028), "\\u2028")
                .replace(String.valueOf((char) 0x2029), "\\u2029");
    }
}
