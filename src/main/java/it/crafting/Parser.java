package it.crafting;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

public class Parser {
  private static class ParseError extends RuntimeException {
  }

  private static final int MAX_ARGUMENTS_SIZE = 255;
  private final List<Token> tokens;
  private int current = 0;
  private int loopDepth = 0;

  public Parser(List<Token> tokens) {
    this.tokens = tokens;
  }

  public List<Stmt> parse() {
    List<Stmt> statements = new ArrayList<>();
    while (!this.isAtEnd()) {
      statements.add(this.declaration());
    }

    return statements;
  }

  private Stmt declaration() {
    try {

      if (this.check(TokenType.FUN) && this.checkNext(TokenType.IDENTIFIER)) {
        this.consume(TokenType.FUN, null);
        return this.function("function");
      }

      if (this.match(TokenType.VAR)) {
        return this.varDeclaration();
      }

      return this.statement();
    } catch (ParseError e) {
      this.synchronize();
      return null;
    }
  }

  private Stmt varDeclaration() {
    Token idName = this.consume(TokenType.IDENTIFIER, "Expected variable name");
    Expr initializer = null;

    if (this.match(TokenType.EQUAL)) {
      initializer = this.expression();
    }

    this.consume(TokenType.SEMICOLON, "Expected ; after variable declaration");
    return new Stmt.Var(idName, initializer);
  }

  private Stmt statement() {
    if (this.match(TokenType.PRINT)) {
      return this.printStatement();
    }

    if (this.match(TokenType.LEFT_BRACE)) {
      List<Stmt> statements = this.block();
      return new Stmt.Block(statements);
    }

    if (this.match(TokenType.RETURN)) {
      return this.returnStatement();
    }

    if (this.match(TokenType.IF)) {
      return this.ifStatement();
    }

    if (this.match(TokenType.FOR)) {
      return this.forStatement();
    }

    if (this.match(TokenType.WHILE)) {
      return this.whileStatement();
    }

    if (this.match(TokenType.BREAK)) {
      return this.breakStatement();
    }

    if (this.match(TokenType.CONTINUE)) {
      return this.continueStatement();
    }

    return this.expressionStatement();
  }

  private Stmt returnStatement() {
    Token returnKeyword = this.previous();
    Expr returnValue = null;

    if (!this.check(TokenType.SEMICOLON)) {
      returnValue = this.expression();
    }

    this.consume(TokenType.SEMICOLON, "Expected ';' after return value");
    return new Stmt.Return(returnKeyword, returnValue);
  }

  private Stmt continueStatement() {
    if (this.loopDepth == 0) {
      this.error(this.previous(), "Must be inside a loop to use 'continue'");
    }

    this.consume(TokenType.SEMICOLON, "Expected ';' after 'continue'");
    return new Stmt.Continue();
  }

  private Stmt breakStatement() {
    if (this.loopDepth == 0) {
      this.error(this.previous(), "Must be inside a loop to use 'break'");
    }

    this.consume(TokenType.SEMICOLON, "Expected ';' after 'break'");
    return new Stmt.Break();
  }

  private List<Stmt> block() {
    List<Stmt> statements = new ArrayList<>();

    while (!this.check(TokenType.RIGHT_BRACE) && !this.isAtEnd()) {
      Stmt statement = this.declaration();
      statements.add(statement);
    }

    this.consume(TokenType.RIGHT_BRACE, "Expected '}' after block");
    return statements;
  }

  private Stmt printStatement() {
    Expr expression = this.expression();
    this.consume(TokenType.SEMICOLON, "Expected ; after value");

    return new Stmt.Print(expression);
  }

  private Stmt ifStatement() {
    this.consume(TokenType.LEFT_PAREN, "Expected '(' after 'if'");
    Expr condition = this.expression();
    this.consume(TokenType.RIGHT_PAREN, "Expected ')' after condition");

    Stmt thenBranch = this.statement();
    Stmt elseBranch = null;

    if (this.match(TokenType.ELSE)) {
      elseBranch = this.statement();
    }

    return new Stmt.If(condition, thenBranch, elseBranch);
  }

  private Stmt whileStatement() {
    this.consume(TokenType.LEFT_PAREN, "Expected '(' after 'while'");
    Expr condition = this.expression();
    this.consume(TokenType.RIGHT_PAREN, "Expected ')' after condition");

    try {
      this.loopDepth++;
      Stmt body = this.statement();

      return new Stmt.While(condition, body);
    } finally {
      this.loopDepth--;
    }
  }

  private Stmt forStatement() {
    this.consume(TokenType.LEFT_PAREN, "Expected '(' after 'for'");

    // initializer
    Stmt initializer;
    if (this.match(TokenType.SEMICOLON)) {
      initializer = null;
    } else if (this.match(TokenType.VAR)) {
      initializer = this.varDeclaration();
    } else {
      initializer = this.expressionStatement();
    }

    // condition
    Expr condition = null;
    if (!this.check(TokenType.SEMICOLON)) {
      condition = this.expression();
    }

    this.consume(TokenType.SEMICOLON, "Expected ';' after loop condition");

    // increment
    Expr increment = null;
    if (!this.check(TokenType.RIGHT_PAREN)) {
      increment = this.expression();
    }

    this.consume(TokenType.RIGHT_PAREN, "Expected ')' after 'for' clauses");

    try {
      this.loopDepth++;

      // body
      Stmt body = this.statement();

      // desugaring process
      if (increment != null) {
        body = new Stmt.Block(
            Arrays.asList(
                body,
                new Stmt.Expression(increment)));
      }

      if (condition == null) {
        condition = new Expr.Literal(true);
      }

      body = new Stmt.While(condition, body);

      if (initializer != null) {
        body = new Stmt.Block(
            Arrays.asList(
                initializer,
                body));
      }

      return body;
    } finally {
      this.loopDepth--;
    }
  }

  private Stmt expressionStatement() {
    Expr expression = this.expression();
    this.consume(TokenType.SEMICOLON, "Expected ; after value");
    return new Stmt.Expression(expression);
  }

  private Stmt function(String kind) {
    Token name = this.consume(TokenType.IDENTIFIER, "Expect " + kind + " name");
    return new Stmt.Function(name, functionBody(kind));
  }

  private Expr.Function functionBody(String kind) {
    this.consume(TokenType.LEFT_PAREN, "Expect '(' after " + kind + " name");
    List<Token> parameters = new ArrayList<>();

    if (!this.check(TokenType.RIGHT_PAREN)) {
      do {

        if (parameters.size() >= MAX_ARGUMENTS_SIZE) {
          this.error(this.peek(), "Can't have more than 255 parameters");
        }

        parameters.add(this.consume(TokenType.IDENTIFIER, "Expected parameter name"));
      } while (this.match(TokenType.COMMA));
    }

    this.consume(TokenType.RIGHT_PAREN, "Expect ')' after parameters");
    this.consume(TokenType.LEFT_BRACE, "Expect '{' before " + kind + " body");
    List<Stmt> body = this.block();

    return new Expr.Function(parameters, body);
  }

  private Expr expression() {
    return this.assignment();
  }

  private Expr assignment() {
    Expr expr = this.or();

    if (this.match(TokenType.EQUAL)) {
      Token equals = this.previous();
      Expr value = this.assignment();

      if (expr instanceof Expr.Variable) {
        Token varName = ((Expr.Variable) expr).name;
        return new Expr.Assign(varName, value);
      }

      this.error(equals, "Invalid assignment");
    }

    return expr;
  }

  private Expr or() {
    Expr expr = this.and();

    while (this.match(TokenType.OR)) {
      Token orOperator = this.previous();
      Expr right = this.and();
      expr = new Expr.Logical(expr, orOperator, right);
    }

    return expr;
  }

  private Expr and() {
    Expr expr = this.equality();

    while (this.match(TokenType.AND)) {
      Token andOperator = this.previous();
      Expr right = this.equality();
      expr = new Expr.Logical(expr, andOperator, right);
    }

    return expr;
  }

  private Expr equality() {
    Expr expr = this.comparison();

    while (this.match(TokenType.BANG_EQUAL, TokenType.EQUAL_EQUAL)) {
      Token operator = this.previous();
      Expr rightOperand = this.comparison();
      expr = new Expr.Binary(expr, operator, rightOperand);
    }

    return expr;
  }

  private Expr comparison() {
    Expr expr = this.term();

    while (this.match(TokenType.LESS, TokenType.LESS_EQUAL, TokenType.GREATER, TokenType.GREATER_EQUAL)) {
      Token operator = this.previous();
      Expr rightOperand = this.term();
      expr = new Expr.Binary(expr, operator, rightOperand);
    }

    return expr;
  }

  private Expr term() {
    Expr expr = this.factor();

    while (this.match(TokenType.MINUS, TokenType.PLUS)) {
      Token operator = this.previous();
      Expr rightOperand = this.factor();
      expr = new Expr.Binary(expr, operator, rightOperand);
    }

    return expr;
  }

  private Expr factor() {
    Expr expr = this.unary();

    while (this.match(TokenType.SLASH, TokenType.STAR)) {
      Token operator = this.previous();
      Expr rightOperand = this.unary();
      expr = new Expr.Binary(expr, operator, rightOperand);
    }

    return expr;
  }

  private Expr unary() {
    if (this.match(TokenType.BANG, TokenType.MINUS)) {
      Token operator = this.previous();
      Expr operand = this.unary();

      return new Expr.Unary(operator, operand);
    }

    return this.call();
  }

  private Expr call() {
    Expr expr = this.primary();

    while (true) {
      if (this.match(TokenType.LEFT_PAREN)) {
        expr = this.finishCall(expr);
      } else {
        break;
      }
    }

    return expr;
  }

  private Expr finishCall(Expr callee) {
    List<Expr> arguments = new ArrayList<>();

    if (!this.check(TokenType.RIGHT_PAREN)) {
      do {

        if (arguments.size() >= MAX_ARGUMENTS_SIZE) {
          this.error(this.peek(), "Can't have more than 255 arguments");
        }

        arguments.add(this.expression());
      } while (this.match(TokenType.COMMA));
    }

    Token closeParen = this.consume(TokenType.RIGHT_PAREN, "Expect ')' after arguments");
    return new Expr.Call(callee, closeParen, arguments);
  }

  private Expr primary() {
    if (this.match(TokenType.NUMBER, TokenType.STRING)) {
      Token token = this.previous();
      return new Expr.Literal(token.literal);
    }

    if (this.match(TokenType.FUN)) {
      return this.functionBody("function");
    }

    if (this.match(TokenType.FALSE)) {
      return new Expr.Literal(false);
    }

    if (this.match(TokenType.TRUE)) {
      return new Expr.Literal(true);
    }

    if (this.match(TokenType.NIL)) {
      return new Expr.Literal(null);
    }

    if (this.match(TokenType.IDENTIFIER)) {
      return new Expr.Variable(this.previous());
    }

    if (this.match(TokenType.LEFT_PAREN)) {
      Expr expr = this.expression();
      this.consume(TokenType.RIGHT_PAREN, "Expected ')' after expression");
      return new Expr.Grouping(expr);
    }

    throw error(this.peek(), "Expected expression");
  }

  private Token consume(TokenType type, String errorMessage) {
    if (this.check(type)) {
      return this.advance();
    }

    throw this.error(this.peek(), errorMessage);
  }

  private boolean match(TokenType... types) {
    for (TokenType type : types) {
      if (this.check(type)) {
        this.advance();
        return true;
      }
    }

    return false;
  }

  private boolean check(TokenType type) {
    if (this.isAtEnd()) {
      return false;
    }

    Token currentToken = this.peek();
    return currentToken.type == type;
  }

  private Token advance() {
    if (!this.isAtEnd()) {
      this.current += 1;
    }

    return this.previous();
  }

  private boolean isAtEnd() {
    Token currentToken = this.peek();
    return currentToken.type == TokenType.EOF;
  }

  private Token peek() {
    return this.tokens.get(this.current);
  }

  private Token previous() {
    return this.tokens.get(this.current - 1);
  }

  private ParseError error(Token token, String message) {
    Lox.error(token, message);
    return new ParseError();
  }

  private boolean checkNext(TokenType type) {
    if (this.isAtEnd()) {
      return false;
    }

    Token next = this.tokens.get(this.current + 1);

    if (next.type == TokenType.EOF) {
      return false;
    }

    return next.type == type;
  }

  @SuppressWarnings("incomplete-switch")
  private void synchronize() {
    this.advance();

    while (!this.isAtEnd()) {
      if (this.previous().type == TokenType.SEMICOLON) {
        return;
      }

      switch (this.peek().type) {
        case CLASS:
        case FUN:
        case VAR:
        case FOR:
        case IF:
        case WHILE:
        case PRINT:
        case RETURN:
          return;
      }

      this.advance();
    }
  }

}
