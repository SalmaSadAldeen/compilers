parser grammar MiniJSParser;

options { tokenVocab=MiniJS; }

// =====================================
// 1.PROGRAM AND STATEMENTS
// =====================================

program
    : statement* EOF
    ;

statement
    : block
    | emptyStatement
    | variableStatement
    | functionDeclaration
    | classDeclaration
    | ifStatement
    | whileStatement
    | doWhileStatement
    | forStatement
    | switchStatement
    | tryStatement
    | returnStatement
    | throwStatement
    | breakStatement
    | continueStatement
    | debuggerStatement
    | withStatement
    | importStatement
    | exportStatement
    | labeledStatement
    | expressionStatement
    ;

block
    : LBRACE statement* RBRACE
    ;

emptyStatement
    : SEMI
    ;

variableStatement
    : (VAR | LET) variableDeclarator
      (COMMA variableDeclarator)* SEMI
    | CONST initializedDeclarator
      (COMMA initializedDeclarator)* SEMI
    ;

variableKind
    : VAR | LET | CONST
    ;

variableDeclarator
    : bindingTarget (ASSIGN expression)?
    ;

initializedDeclarator
    : bindingTarget ASSIGN expression
    ;

bindingTarget
    : IDENTIFIER
    | arrayBindingPattern
    | objectBindingPattern
    ;

arrayBindingPattern
    : LBRACKET
      (COMMA* bindingElement
       (COMMA+ bindingElement)* COMMA* | COMMA*)
      RBRACKET
    ;

objectBindingPattern
    : LBRACE
      (objectBindingProperty
       (COMMA objectBindingProperty)* COMMA?)?
      RBRACE
    ;

bindingElement
    : ELLIPSIS bindingTarget
    | bindingTarget (ASSIGN expression)?
    ;

objectBindingProperty
    : ELLIPSIS bindingTarget
    | propertyName COLON bindingElement
    | IDENTIFIER (ASSIGN expression)?
    ;

// =====================================
// 2.CONTROL FLOW
// =====================================

ifStatement
    : IF LPAREN expression RPAREN
      statement (ELSE statement)?
    ;

whileStatement
    : WHILE LPAREN expression RPAREN statement
    ;

doWhileStatement
    : DO statement WHILE LPAREN expression RPAREN SEMI
    ;

forStatement
    : FOR AWAIT LPAREN forOfHead RPAREN statement
    | FOR LPAREN forIteratorHead RPAREN statement
    | FOR LPAREN forInitializer? SEMI
      sequenceExpression? SEMI sequenceExpression? RPAREN statement
    ;

forInitializer
    : (VAR | LET) variableDeclarator
      (COMMA variableDeclarator)*
    | CONST initializedDeclarator
      (COMMA initializedDeclarator)*
    | sequenceExpression
    ;

forOfHead
    : (variableKind bindingTarget
      | bindingTarget
      | expression)
      ofKeyword expression
    ;

forIteratorHead
    : (variableKind bindingTarget
      | bindingTarget
      | expression)
      (IN | ofKeyword) expression
    ;

switchStatement
    : SWITCH LPAREN expression RPAREN
      LBRACE caseClause* defaultClause? caseClause* RBRACE
    ;

caseClause
    : CASE expression COLON statement*
    ;

defaultClause
    : DEFAULT COLON statement*
    ;

tryStatement
    : TRY block
      (catchClause finallyClause? | finallyClause)
    ;

catchClause
    : CATCH (LPAREN bindingTarget RPAREN)? block
    ;

finallyClause
    : FINALLY block
    ;

returnStatement
    : RETURN expression? SEMI
    ;

throwStatement
    : THROW expression SEMI
    ;

breakStatement
    : BREAK IDENTIFIER? SEMI
    ;

continueStatement
    : CONTINUE IDENTIFIER? SEMI
    ;

debuggerStatement
    : DEBUGGER SEMI
    ;

withStatement
    : WITH LPAREN expression RPAREN statement
    ;

labeledStatement
    : IDENTIFIER COLON statement
    ;

expressionStatement
    : sequenceExpression SEMI
    ;

// =====================================
// 3.FUNCTIONS
// =====================================

functionDeclaration
    : asyncKeyword? FUNCTION MULTIPLY?
      IDENTIFIER formalParameters block
    ;

functionExpression
    : asyncKeyword? FUNCTION MULTIPLY?
      IDENTIFIER? formalParameters block
    ;

formalParameters
    : LPAREN formalParameterList? RPAREN
    ;

formalParameterList
    : formalParameter
      (COMMA formalParameter)* COMMA?
    ;

formalParameter
    : ELLIPSIS bindingTarget
    | bindingTarget (ASSIGN expression)?
    ;

arrowFunction
    : asyncKeyword? arrowParameters ARROW arrowBody
    ;

arrowParameters
    : IDENTIFIER
    | formalParameters
    ;

arrowBody
    : block
    | expression
    ;

// =====================================
// CLASSES
// =====================================

classDeclaration
    : CLASS IDENTIFIER (EXTENDS expression)? classBody
    ;

classExpression
    : CLASS IDENTIFIER? (EXTENDS expression)? classBody
    ;

classBody
    : LBRACE classElement* RBRACE
    ;

classElement
    : SEMI
    | staticKeyword block
    | staticKeyword? (asyncKeyword | getOrSetKeyword)? MULTIPLY?
      classElementName formalParameters block
    | staticKeyword? classElementName (ASSIGN expression)? SEMI
    ;

classElementName
    : PRIVATE_IDENTIFIER
    | propertyName
    ;

// =====================================
// IMPORT AND EXPORT
// =====================================

importStatement
    : IMPORT STRING SEMI
    | IMPORT importClause fromKeyword STRING SEMI
    ;

importClause
    : IDENTIFIER
      (COMMA (namespaceImport | namedImports))?
    | namespaceImport
    | namedImports
    ;

namespaceImport
    : MULTIPLY asKeyword IDENTIFIER
    ;

namedImports
    : LBRACE
      (importSpecifier (COMMA importSpecifier)* COMMA?)?
      RBRACE
    ;

importSpecifier
    : (IDENTIFIER | keywordAsName | STRING)
      (asKeyword (IDENTIFIER | keywordAsName))?
    ;

exportStatement
    : EXPORT DEFAULT
      (defaultExportFunction | defaultExportClass
      | expression SEMI)
    | EXPORT
      (variableStatement | functionDeclaration
      | classDeclaration)
    | EXPORT MULTIPLY
      (asKeyword (IDENTIFIER | keywordAsName))?
      fromKeyword STRING SEMI
    | EXPORT namedExports
      (fromKeyword STRING)? SEMI
    ;

defaultExportFunction
    : asyncKeyword? FUNCTION MULTIPLY?
      IDENTIFIER? formalParameters block
    ;

defaultExportClass
    : CLASS IDENTIFIER? (EXTENDS expression)? classBody
    ;

namedExports
    : LBRACE
      (exportSpecifier (COMMA exportSpecifier)* COMMA?)?
      RBRACE
    ;

exportSpecifier
    : (IDENTIFIER | keywordAsName | STRING)
      (asKeyword (IDENTIFIER | keywordAsName | STRING))?
    ;

// =====================================
// CONTEXTUAL KEYWORDS
// =====================================

asyncKeyword
    : {_input.LT(1).getText().equals("async")}? IDENTIFIER
    ;

ofKeyword
    : {_input.LT(1).getText().equals("of")}? IDENTIFIER
    ;

fromKeyword
    : {_input.LT(1).getText().equals("from")}? IDENTIFIER
    ;

asKeyword
    : {_input.LT(1).getText().equals("as")}? IDENTIFIER
    ;

staticKeyword
    : {_input.LT(1).getText().equals("static")}? IDENTIFIER
    ;

getOrSetKeyword
    : {_input.LT(1).getText().equals("get") || _input.LT(1).getText().equals("set")}? IDENTIFIER
    ;

// =====================================
// 4.EXPRESSIONS AND PRECEDENCE
// =====================================

// Single directly left-recursive expression rule.
// Stronger operators appear before weaker operators.

expression
    : expression DOT (propertyName | PRIVATE_IDENTIFIER)
        # dotAccessExpression

    | expression OPTIONAL_CHAIN
      (propertyName
       | PRIVATE_IDENTIFIER
       | LBRACKET sequenceExpression RBRACKET
       | LPAREN argumentList? RPAREN)
        # optionalChainExpression

    | expression LBRACKET sequenceExpression RBRACKET
        # bracketAccessExpression

    | expression LPAREN argumentList? RPAREN
        # functionCallExpression

    | expression templateLiteral
        # taggedTemplateExpression

    | expression (INCREMENT | DECREMENT)
        # postfixUpdateExpression

    | (INCREMENT | DECREMENT
       | PLUS | MINUS | NOT | BIT_NOT
       | TYPEOF | VOID | DELETE | AWAIT)
      expression
        # unaryExpression

    | NEW constructorTarget
      (LPAREN argumentList? RPAREN)?
        # newExpression

    | <assoc=right> expression POWER expression
        # powerExpression

    | expression (MULTIPLY | DIVIDE | MOD) expression
        # multiplicativeExpression

    | expression (PLUS | MINUS) expression
        # additiveExpression

    | expression
      (LEFT_SHIFT | RIGHT_SHIFT | UNSIGNED_RIGHT_SHIFT)
      expression
        # shiftExpression

    | PRIVATE_IDENTIFIER IN expression
        # privateInExpression

    | expression
      (LESS | GREATER | LESS_EQUAL | GREATER_EQUAL
       | IN | INSTANCEOF)
      expression
        # relationalExpression

    | expression
      (EQUAL | NOT_EQUAL | STRICT_EQUAL | STRICT_NOT_EQUAL)
      expression
        # equalityExpression

    | expression BIT_AND expression
        # bitwiseAndExpression

    | expression BIT_XOR expression
        # bitwiseXorExpression

    | expression BIT_OR expression
        # bitwiseOrExpression

    | expression LOGICAL_AND expression
        # logicalAndExpression

    | expression LOGICAL_OR expression
        # logicalOrExpression

    | expression NULLISH expression
        # nullishExpression

    | <assoc=right>
      expression QUESTION expression COLON conditionalAlternate
        # conditionalExpression

    | <assoc=right>
      expression assignmentOperator expression
        # assignmentExpression

    | YIELD MULTIPLY yieldOperand
        # yieldDelegationExpression

    | YIELD yieldOperand?
        # yieldExpression

    | arrowFunction
        # arrowFunctionExpression

    | primaryExpression
        # primaryExpressionNode
    ;

yieldOperand
    : expression
    ;

constructorTarget
    : primaryExpression
      (DOT propertyName | LBRACKET expression RBRACKET)*
    | NEW constructorTarget
      (LPAREN argumentList? RPAREN)?
    ;

assignmentOperator
    : ASSIGN
    | PLUS_ASSIGN
    | MINUS_ASSIGN
    | MULTIPLY_ASSIGN
    | DIVIDE_ASSIGN
    | MOD_ASSIGN
    | POWER_ASSIGN
    | LEFT_SHIFT_ASSIGN
    | RIGHT_SHIFT_ASSIGN
    | UNSIGNED_RIGHT_SHIFT_ASSIGN
    | BIT_AND_ASSIGN
    | BIT_OR_ASSIGN
    | BIT_XOR_ASSIGN
    | AND_ASSIGN
    | OR_ASSIGN
    | NULLISH_ASSIGN
    ;

conditionalAlternate
    : expression
    ;

sequenceExpression
    : expression (COMMA expression)*
    ;

argumentList
    : argument (COMMA argument)* COMMA?
    ;

argument
    : ELLIPSIS expression
    | expression
    ;

// =====================================
// 5.PRIMARY EXPRESSIONS
// =====================================

primaryExpression
    : literal
    | IDENTIFIER
    | THIS
    | SUPER
    | arrayLiteral
    | objectLiteral
    | functionExpression
    | classExpression
    | templateLiteral
    | IMPORT DOT propertyName
    | IMPORT LPAREN argumentList? RPAREN
    | LPAREN sequenceExpression RPAREN
    ;

literal
    : INTEGER
    | FLOAT
    | BIGINT
    | HEX_NUMBER
    | OCTAL_NUMBER
    | BINARY_NUMBER
    | STRING
    | TRUE
    | FALSE
    | NULL
    | REGEX
    ;

arrayLiteral
    : LBRACKET
      (COMMA* arrayElement
       (COMMA+ arrayElement)* COMMA* | COMMA*)
      RBRACKET
    ;

arrayElement
    : ELLIPSIS expression
    | expression
    ;

objectLiteral
    : LBRACE
      (objectProperty (COMMA objectProperty)* COMMA?)?
      RBRACE
    ;

objectProperty
    : ELLIPSIS expression
    | propertyName COLON expression
    | (asyncKeyword | getOrSetKeyword)? MULTIPLY?
      propertyName formalParameters block
    | IDENTIFIER
    ;

propertyName
    : IDENTIFIER
    | STRING
    | INTEGER
    | FLOAT
    | LBRACKET expression RBRACKET
    | keywordAsName
    ;

keywordAsName
    : LET | CONST | VAR | IF | ELSE | FOR | WHILE | DO
    | FUNCTION | RETURN | BREAK | CONTINUE | CLASS
    | EXTENDS | NEW | THIS | SUPER | IMPORT | EXPORT
    | DEFAULT | SWITCH | CASE | TRY | CATCH | FINALLY
    | THROW | TYPEOF | INSTANCEOF | IN | VOID | DELETE
    | DEBUGGER | WITH | YIELD | AWAIT | ENUM
    | TRUE | FALSE | NULL
    ;

// =====================================
// TEMPLATE LITERALS
// =====================================

templateLiteral
    : TEMPLATE_START templatePart* TEMPLATE_END
    ;

templatePart
    : TEMPLATE_TEXT
    | TEMPLATE_EXPR_START expression TEMPLATE_EXPR_END
    ;
