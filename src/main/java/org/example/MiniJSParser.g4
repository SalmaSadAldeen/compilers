parser grammar MiniJSParser;

options { tokenVocab=MiniJS; }

// =====================================
// 1.PROGRAM AND STATEMENTS
// =====================================

prog
    : statement* EOF  # Program
    ;

statement
    : block              # StmtBlock
    | emptyStmt          # StmtEmpty
    | variableStatement  # StmtVariable
    | functionDecl       # StmtFunction
    | classDecl          # StmtClass
    | ifStmt             # StmtIf
    | whileStmt          # StmtWhile
    | doWhileStmt        # StmtDoWhile
    | forStmt            # StmtFor
    | switchStmt         # StmtSwitch
    | tryStmt            # StmtTry
    | returnStmt         # StmtReturn
    | throwStmt          # StmtThrow
    | breakStmt          # StmtBreak
    | continueStmt       # StmtContinue
    | debuggerStmt       # StmtDebugger
    | withStmt           # StmtWith
    | importStatement    # StmtImport
    | exportStatement    # StmtExport
    | labeledStmt        # StmtLabeled
    | expressionStmt     # StmtExpression
    ;

block
    : LBRACE statement* RBRACE  # BlockStatement
    ;

emptyStmt
    : SEMI  # EmptyStatement
    ;

variableStatement
    : kind=(VAR | LET) declarator
      (COMMA declarator)* SEMI             # VariableDeclaration
    | kind=CONST initializedDeclarator
      (COMMA initializedDeclarator)* SEMI  # ConstDeclaration
    ;

variableKind
    : (VAR | LET | CONST)  # DeclarationKind
    ;

declarator
    : bindingTarget (ASSIGN expression)?  # VariableDeclarator
    ;

initializedDeclarator
    : bindingTarget ASSIGN expression  # InitializedVariableDeclarator
    ;

bindingTarget
    : IDENTIFIER            # BindingIdentifier
    | arrayBindingPattern   # ArrayBinding
    | objectBindingPattern  # ObjectBinding
    ;

arrayBindingPattern
    : LBRACKET
      (COMMA* bindingElement
       (COMMA+ bindingElement)* COMMA* | COMMA*)
      RBRACKET  # ArrayPattern
    ;

objectBindingPattern
    : LBRACE
      (objectBindingProperty
       (COMMA objectBindingProperty)* COMMA?)?
      RBRACE  # ObjectPattern
    ;

bindingElement
    : ELLIPSIS bindingTarget              # RestElement
    | bindingTarget (ASSIGN expression)?  # PatternElement
    ;

objectBindingProperty
    : ELLIPSIS bindingTarget             # RestProperty
    | propertyName COLON bindingElement  # BindingProperty
    | IDENTIFIER (ASSIGN expression)?    # ShorthandBindingProperty
    ;

// =====================================
// 2.CONTROL FLOW
// =====================================

ifStmt
    : IF LPAREN test=expression RPAREN
      consequent=statement (ELSE alternate=statement)?  # IfStatement
    ;

whileStmt
    : WHILE LPAREN expression RPAREN statement  # WhileStatement
    ;

doWhileStmt
    : DO statement WHILE LPAREN expression RPAREN SEMI  # DoWhileStatement
    ;

forStmt
    : FOR AWAIT LPAREN forOfHead RPAREN statement  # ForAwaitOfStatement
    | FOR LPAREN forIteratorHead RPAREN statement  # ForInOrOfStatement
    | FOR LPAREN init=forInitializer? SEMI
      test=sequenceExpr? SEMI update=sequenceExpr?
      RPAREN statement                             # ForStatement
    ;

forInitializer
    : kind=(VAR | LET) declarator
      (COMMA declarator)*             # ForVariableDeclaration
    | kind=CONST initializedDeclarator
      (COMMA initializedDeclarator)*  # ForConstDeclaration
    | sequenceExpr                    # ForExpression
    ;

forOfHead
    : (variableKind bindingTarget
      | bindingTarget
      | expression)
      ofKeyword expression  # ForOfBinding
    ;

forIteratorHead
    : (variableKind bindingTarget
      | bindingTarget
      | expression)
      (IN | ofKeyword) expression  # ForIteratorBinding
    ;

switchStmt
    : SWITCH LPAREN expression RPAREN
      LBRACE caseClause* defaultClause? caseClause* RBRACE  # SwitchStatement
    ;

caseClause
    : CASE expression COLON statement*  # SwitchCase
    ;

defaultClause
    : DEFAULT COLON statement*  # SwitchDefault
    ;

tryStmt
    : TRY block
      (catchHandler finallyClause? | finallyClause)  # TryStatement
    ;

catchHandler
    : CATCH (LPAREN bindingTarget RPAREN)? block  # CatchClause
    ;

finallyClause
    : FINALLY block  # FinallyBlock
    ;

returnStmt
    : RETURN expression? SEMI  # ReturnStatement
    ;

throwStmt
    : THROW expression SEMI  # ThrowStatement
    ;

breakStmt
    : BREAK IDENTIFIER? SEMI  # BreakStatement
    ;

continueStmt
    : CONTINUE IDENTIFIER? SEMI  # ContinueStatement
    ;

debuggerStmt
    : DEBUGGER SEMI  # DebuggerStatement
    ;

withStmt
    : WITH LPAREN expression RPAREN statement  # WithStatement
    ;

labeledStmt
    : IDENTIFIER COLON statement  # LabeledStatement
    ;

expressionStmt
    : sequenceExpr SEMI  # ExpressionStatement
    ;

// =====================================
// 3.FUNCTIONS
// =====================================

functionDecl
    : asyncKeyword? FUNCTION MULTIPLY?
      IDENTIFIER formalParameters block  # FunctionDeclaration
    ;

functionExpr
    : asyncKeyword? FUNCTION MULTIPLY?
      IDENTIFIER? formalParameters block  # FunctionExpression
    ;

formalParameters
    : LPAREN formalParameterList? RPAREN  # Parameters
    ;

formalParameterList
    : formalParameter
      (COMMA formalParameter)* COMMA?  # ParameterList
    ;

formalParameter
    : ELLIPSIS bindingTarget              # RestParameter
    | bindingTarget (ASSIGN expression)?  # Parameter
    ;

arrowFunction
    : asyncKeyword? arrowParameters ARROW arrowBody  # ArrowFunctionExpression
    ;

arrowParameters
    : IDENTIFIER        # SingleArrowParameter
    | formalParameters  # ParenthesizedArrowParameters
    ;

arrowBody
    : block       # ArrowBlockBody
    | expression  # ArrowExpressionBody
    ;

// =====================================
// CLASSES
// =====================================

classDecl
    : CLASS IDENTIFIER (EXTENDS expression)? classMembers  # ClassDeclaration
    ;

classExpr
    : CLASS IDENTIFIER? (EXTENDS expression)? classMembers  # ClassExpression
    ;

classMembers
    : LBRACE classElement* RBRACE  # ClassBody
    ;

classElement
    : SEMI                                                       # EmptyClassElement
    | staticKeyword block                                        # StaticBlock
    | staticKeyword? (asyncKeyword | getOrSetKeyword)? MULTIPLY?
      classElementName formalParameters block                    # MethodDefinition
    | staticKeyword? classElementName (ASSIGN expression)? SEMI  # PropertyDefinition
    ;

classElementName
    : PRIVATE_IDENTIFIER  # PrivateIdentifier
    | propertyName        # PublicElementName
    ;

// =====================================
// IMPORT AND EXPORT
// =====================================

importStatement
    : IMPORT STRING SEMI                           # SideEffectImport
    | IMPORT importClause fromKeyword STRING SEMI  # ImportDeclaration
    ;

importClause
    : IDENTIFIER
      (COMMA (namespaceImport | namedImports))?  # DefaultImport
    | namespaceImport                            # NamespaceImportClause
    | namedImports                               # NamedImportClause
    ;

namespaceImport
    : MULTIPLY asKeyword IDENTIFIER  # ImportNamespaceSpecifier
    ;

namedImports
    : LBRACE
      (importSpec (COMMA importSpec)* COMMA?)?
      RBRACE  # ImportSpecifiers
    ;

importSpec
    : (IDENTIFIER | keywordAsName | STRING)
      (asKeyword (IDENTIFIER | keywordAsName))?  # ImportSpecifier
    ;

exportStatement
    : EXPORT DEFAULT
      (defaultExportFunction | defaultExportClass
      | expression SEMI)          # ExportDefaultDeclaration
    | EXPORT
      (variableStatement | functionDecl
      | classDecl)                # ExportDeclaration
    | EXPORT MULTIPLY
      (asKeyword (IDENTIFIER | keywordAsName))?
      fromKeyword STRING SEMI     # ExportAllDeclaration
    | EXPORT namedExports
      (fromKeyword STRING)? SEMI  # ExportNamedDeclaration
    ;

defaultExportFunction
    : asyncKeyword? FUNCTION MULTIPLY?
      IDENTIFIER? formalParameters block  # DefaultFunctionDeclaration
    ;

defaultExportClass
    : CLASS IDENTIFIER? (EXTENDS expression)? classMembers  # DefaultClassDeclaration
    ;

namedExports
    : LBRACE
      (exportSpec (COMMA exportSpec)* COMMA?)?
      RBRACE  # ExportSpecifiers
    ;

exportSpec
    : (IDENTIFIER | keywordAsName | STRING)
      (asKeyword (IDENTIFIER | keywordAsName | STRING))?  # ExportSpecifier
    ;

// =====================================
// CONTEXTUAL KEYWORDS
// =====================================

asyncKeyword
    : {_input.LT(1).getText().equals("async")}? IDENTIFIER  # AsyncModifier
    ;

ofKeyword
    : {_input.LT(1).getText().equals("of")}? IDENTIFIER  # OfMarker
    ;

fromKeyword
    : {_input.LT(1).getText().equals("from")}? IDENTIFIER  # FromMarker
    ;

asKeyword
    : {_input.LT(1).getText().equals("as")}? IDENTIFIER  # AsMarker
    ;

staticKeyword
    : {_input.LT(1).getText().equals("static")}? IDENTIFIER  # StaticModifier
    ;

getOrSetKeyword
    : {_input.LT(1).getText().equals("get") || _input.LT(1).getText().equals("set")}? IDENTIFIER
        # AccessorKind
    ;

// =====================================
// 4.EXPRESSIONS AND PRECEDENCE
// =====================================

// Single directly left-recursive expression rule.
// Stronger operators appear before weaker operators.

expression
    : expression DOT (propertyName | PRIVATE_IDENTIFIER)
        # MemberExpression

    | expression OPTIONAL_CHAIN
      (propertyName
       | PRIVATE_IDENTIFIER
       | LBRACKET sequenceExpr RBRACKET
       | LPAREN argumentList? RPAREN)
        # OptionalChainExpression

    | expression LBRACKET sequenceExpr RBRACKET
        # ComputedMemberExpression

    | expression LPAREN argumentList? RPAREN
        # CallExpression

    | expression templateString
        # TaggedTemplateExpression

    | expression op=(INCREMENT | DECREMENT)
        # PostfixUpdateExpression

    | op=(INCREMENT | DECREMENT
       | PLUS | MINUS | NOT | BIT_NOT
       | TYPEOF | VOID | DELETE)
      expression
        # UnaryExpression

    | AWAIT expression
        # AwaitExpression

    | NEW constructorTarget
      (LPAREN argumentList? RPAREN)?
        # NewExpression

    | <assoc=right> expression op=POWER expression
        # PowerExpression

    | expression op=(MULTIPLY | DIVIDE | MOD) expression
        # MultiplicativeExpression

    | expression op=(PLUS | MINUS) expression
        # AdditiveExpression

    | expression
      op=(LEFT_SHIFT | RIGHT_SHIFT | UNSIGNED_RIGHT_SHIFT)
      expression
        # ShiftExpression

    | PRIVATE_IDENTIFIER op=IN expression
        # PrivateInExpression

    | expression
      op=(LESS | GREATER | LESS_EQUAL | GREATER_EQUAL
       | IN | INSTANCEOF)
      expression
        # RelationalExpression

    | expression
      op=(EQUAL | NOT_EQUAL | STRICT_EQUAL | STRICT_NOT_EQUAL)
      expression
        # EqualityExpression

    | expression op=BIT_AND expression
        # BitwiseAndExpression

    | expression op=BIT_XOR expression
        # BitwiseXorExpression

    | expression op=BIT_OR expression
        # BitwiseOrExpression

    | expression op=LOGICAL_AND expression
        # LogicalAndExpression

    | expression op=LOGICAL_OR expression
        # LogicalOrExpression

    | expression op=NULLISH expression
        # NullishExpression

    | <assoc=right>
      expression QUESTION expression COLON conditionalAlternate
        # ConditionalExpression

    | <assoc=right>
      expression op=assignmentOperator expression
        # AssignmentExpression

    | YIELD MULTIPLY yieldOperand
        # YieldDelegationExpression

    | YIELD yieldOperand?
        # YieldExpression

    | arrowFunction
        # ArrowExpression

    | primaryExpression
        # PrimaryExpressionNode
    ;

yieldOperand
    : expression  # YieldArgument
    ;

constructorTarget
    : primaryExpression
      (DOT propertyName | LBRACKET expression RBRACKET)*  # ConstructorReference
    | NEW constructorTarget
      (LPAREN argumentList? RPAREN)?                      # NestedConstructor
    ;

assignmentOperator
    : (ASSIGN | PLUS_ASSIGN | MINUS_ASSIGN | MULTIPLY_ASSIGN
       | DIVIDE_ASSIGN | MOD_ASSIGN | POWER_ASSIGN | LEFT_SHIFT_ASSIGN
       | RIGHT_SHIFT_ASSIGN | UNSIGNED_RIGHT_SHIFT_ASSIGN | BIT_AND_ASSIGN
       | BIT_OR_ASSIGN | BIT_XOR_ASSIGN | AND_ASSIGN | OR_ASSIGN
       | NULLISH_ASSIGN)  # AssignmentOp
    ;

conditionalAlternate
    : expression  # AlternateExpression
    ;

sequenceExpr
    : expression (COMMA expression)*  # SequenceExpression
    ;

argumentList
    : argument (COMMA argument)* COMMA?  # Arguments
    ;

argument
    : ELLIPSIS expression  # SpreadArgument
    | expression           # ExpressionArgument
    ;

// =====================================
// 5.PRIMARY EXPRESSIONS
// =====================================

primaryExpression
    : literalValue                        # PrimaryLiteral
    | IDENTIFIER                          # Identifier
    | THIS                                # ThisExpression
    | SUPER                               # Super
    | arrayLiteral                        # PrimaryArray
    | objectLiteral                       # PrimaryObject
    | functionExpr                        # PrimaryFunction
    | classExpr                           # PrimaryClass
    | templateString                      # PrimaryTemplate
    | IMPORT DOT propertyName             # MetaProperty
    | IMPORT LPAREN argumentList? RPAREN  # ImportExpression
    | LPAREN sequenceExpr RPAREN          # ParenthesizedExpression
    ;

literalValue
    : (INTEGER | FLOAT | BIGINT | HEX_NUMBER | OCTAL_NUMBER | BINARY_NUMBER
       | STRING | TRUE | FALSE | NULL | REGEX)  # Literal
    ;

arrayLiteral
    : LBRACKET
      (COMMA* arrayElement
       (COMMA+ arrayElement)* COMMA* | COMMA*)
      RBRACKET  # ArrayExpression
    ;

arrayElement
    : ELLIPSIS expression  # SpreadElement
    | expression           # ElementExpression
    ;

objectLiteral
    : LBRACE
      (objectProperty (COMMA objectProperty)* COMMA?)?
      RBRACE  # ObjectExpression
    ;

objectProperty
    : ELLIPSIS expression                  # SpreadProperty
    | propertyName COLON expression        # Property
    | (asyncKeyword | getOrSetKeyword)? MULTIPLY?
      propertyName formalParameters block  # ObjectMethod
    | IDENTIFIER                           # ShorthandProperty
    ;

propertyName
    : IDENTIFIER                    # IdentifierKey
    | STRING                        # StringKey
    | INTEGER                       # IntegerKey
    | FLOAT                         # FloatKey
    | LBRACKET expression RBRACKET  # ComputedKey
    | keywordAsName                 # KeywordKey
    ;

keywordAsName
    : (LET | CONST | VAR | IF | ELSE | FOR | WHILE | DO | FUNCTION | RETURN
       | BREAK | CONTINUE | CLASS | EXTENDS | NEW | THIS | SUPER | IMPORT
       | EXPORT | DEFAULT | SWITCH | CASE | TRY | CATCH | FINALLY | THROW
       | TYPEOF | INSTANCEOF | IN | VOID | DELETE | DEBUGGER | WITH | YIELD
       | AWAIT | ENUM | TRUE | FALSE | NULL)  # ReservedName
    ;

// =====================================
// TEMPLATE LITERALS
// =====================================

templateString
    : TEMPLATE_START templatePart* TEMPLATE_END  # TemplateLiteral
    ;

templatePart
    : TEMPLATE_TEXT                                     # TemplateElement
    | TEMPLATE_EXPR_START expression TEMPLATE_EXPR_END  # TemplateInterpolation
    ;
