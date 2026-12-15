package org.example;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class Main {
    public record ParseResult(
            List<String> lexicalErrors,
            List<String> syntaxErrors,
            String parseTree) {
        public boolean isValid() {
            return lexicalErrors.isEmpty() && syntaxErrors.isEmpty();
        }
    }

    public static void main(String[] args) throws IOException {
        String filePath = args.length > 0
                ? args[0]
                : "src/input.js";

        CharStream input = CharStreams.fromPath(
                Paths.get(filePath), StandardCharsets.UTF_8);
        MiniJS lexer = new MiniJS(input);

        List<Token> validTokens = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        Deque<Token> openTemplates = new ArrayDeque<>();
        Deque<Token> openExpressions = new ArrayDeque<>();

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

        while (true) {
            Token token = lexer.nextToken();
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
            } else {
                validTokens.add(token);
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

        System.out.println("--- Tokens Found ---");
        for (Token token : validTokens) {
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

        System.out.println("\n--- Lexical Errors: " + errors.size() + " ---");
        for (String error : errors)
            System.out.println(error);

        if (!errors.isEmpty()) {
            System.out.println("\n--- Syntax Analysis Skipped (fix lexical errors first) ---");
            return;
        }

        CharStream parserInput = CharStreams.fromPath(
                Paths.get(filePath), StandardCharsets.UTF_8);
        Path htmlOutput = Paths.get("target/parse-tree.html").toAbsolutePath();
        ParseResult parseResult = parseCharStream(parserInput, filePath, htmlOutput);

        System.out.println("\n--- Syntax Errors: " + parseResult.syntaxErrors().size() + " ---");
        for (String error : parseResult.syntaxErrors()) {
            System.out.println(error);
        }

        if (parseResult.isValid()) {
            System.out.println("\n--- Visual Parse Tree HTML ---");
            System.out.println(htmlOutput.toUri());
        }
    }

    public static ParseResult parse(String source) {
        return parseCharStream(CharStreams.fromString(source), "<input>", null);
    }

    private static ParseResult parseCharStream(
            CharStream input,
            String sourceName,
            Path htmlOutput) {
        List<String> lexicalErrors = new ArrayList<>();
        List<String> syntaxErrors = new ArrayList<>();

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
                lexicalErrors.add("Lexical error at " + line + ":" + column + " - " + message);
            }
        });

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill();
        for (Token token : tokens.getTokens()) {
            if (isErrorToken(token.getType())) {
                lexicalErrors.add("Lexical error at " + token.getLine() + ":"
                        + token.getCharPositionInLine() + " - "
                        + lexer.getVocabulary().getSymbolicName(token.getType())
                        + ": " + printable(token.getText()));
            }
        }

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

        ParseTree tree = parser.program();
        String treeText = syntaxErrors.isEmpty() ? tree.toStringTree(parser) : "";
        if (lexicalErrors.isEmpty() && syntaxErrors.isEmpty() && htmlOutput != null) {
            try {
                ParseTreeVisualizer.writeHtmlTree(tree, parser, sourceName, htmlOutput);
            } catch (IOException e) {
                System.out.println("Warning: could not write HTML tree: " + e.getMessage());
            }
        }
        return new ParseResult(lexicalErrors, syntaxErrors, treeText);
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
