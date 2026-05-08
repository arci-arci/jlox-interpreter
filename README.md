## JLox

jlox is a tree-walk interpreter made in Java for the Lox programming language.
Implementation based on the book [Crafting Interpreters](https://craftinginterpreters.com/).

- Java Version: 25;
- JUnit for writing unit tests;

#### Lox grammar

```
program        → statement* EOF ;

declaration    → varDecl | statement ;
varDecl        → "var" IDENTIFIER ( "=" expression )? ";" ;

statement      → exprStmt | ifStmt | printStmt | block ;
block          → "{" declaration* "}" ;

exprStmt       → expression ";" ;
ifStmt         → "if" "(" expression ")" statement ( "else" statement )? ;
printStmt      → "print" expression ";" ;

expression     → assignment ;
assignment     → IDENTIFIER "=" assignment | equality ;

equality       → comparison ( ( "!=" | "==" ) comparison )* ;
comparison     → term ( ( ">" | ">=" | "<" | "<=" ) term )* ;
term           → factor ( ( "-" | "+" ) factor )* ;
factor         → unary ( ( "/" | "*" ) unary )* ;
unary          → ( "!" | "-" ) unary | primary ;
primary        → NUMBER | STRING | "true" 
                | "false" | "nil" | "(" expression ")" 
                | IDENTIFIER ;
```