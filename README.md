## JLox

jlox is a tree-walk interpreter made in Java for the Lox programming language.
Implementation based on the book [Crafting Interpreters](https://craftinginterpreters.com/).

- Java Version: 25;
- JUnit for writing unit tests;

#### Lox grammar

```
program        → statement* EOF ;

declaration    → funDecl | varDecl | statement ;
varDecl        → "var" IDENTIFIER ( "=" expression )? ";" ;
funDecl        → "fun" function ;
function       → IDENTIFIER "(" parameters? ")" block ;
parameters     → IDENTIFIER ( "," IDENTIFIER )* ;

statement      → exprStmt | forStmt | ifStmt | printStmt 
                | returnStmt | whileStmt | block | breakStmt 
                | continueStmt ;

exprStmt       → expression ";" ;
forStmt        → "for" "(" ( varDecl | exprStmt | ";" ) expression? ";" expression? ")" statement ;
ifStmt         → "if" "(" expression ")" statement ( "else" statement )? ;
printStmt      → "print" expression ";" ;
returnStmt     → "return" expression? ";" ;
whileStmt      → "while" "(" expression ")" statement ;
block          → "{" declaration* "}" ;

breakStmt      → "break" ";" ;
continueStmt   → "continue" ";" ;

expression     → assignment ;
assignment     → IDENTIFIER "=" assignment | logic_or ;

logic_or       → logic_and ( "or" logic_and )* ;
logic_and      → equality ( "and" equality )* ;

equality       → comparison ( ( "!=" | "==" ) comparison )* ;
comparison     → term ( ( ">" | ">=" | "<" | "<=" ) term )* ;
term           → factor ( ( "-" | "+" ) factor )* ;
factor         → unary ( ( "/" | "*" ) unary )* ;
unary          → ( "!" | "-" ) unary | call ;
call           → primary ( "(" arguments? ")" )* ;
arguments      → expression ( "," expression )* ;
primary        → NUMBER | STRING | "true" 
                | "false" | "nil" | "(" expression ")" 
                | IDENTIFIER | "fun" "(" parameters? ")" block ;
```