package it.crafting;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

public class Resolver implements Expr.Visitor<Void>, Stmt.Visitor<Void> {
  private enum FunctionType {
    NONE,
    FUNCTION
  }

  private final Interpreter interpreter;
  private final Stack<Map<String, Boolean>> scopes = new Stack<>();
  private FunctionType currentFunction = FunctionType.NONE;

  public Resolver(Interpreter interpreter) {
    this.interpreter = interpreter;
  }

  @Override
  public Void visitBlockStmt(Stmt.Block stmt) {
    this.beginScope();
    this.resolve(stmt.statements);
    this.endScope();

    return null;
  }

  @Override
  public Void visitBreakStmt(Stmt.Break stmt) {
    return null;
  }

  @Override
  public Void visitContinueStmt(Stmt.Continue stmt) {
    return null;
  }

  @Override
  public Void visitExpressionStmt(Stmt.Expression stmt) {
    this.resolve(stmt.expression);
    return null;
  }

  @Override
  public Void visitFunctionStmt(Stmt.Function stmt) {
    this.declare(stmt.name);
    this.define(stmt.name);

    this.resolveFunction(stmt, FunctionType.FUNCTION);
    return null;
  }

  @Override
  public Void visitIfStmt(Stmt.If stmt) {
    this.resolve(stmt.condition);
    this.resolve(stmt.thenBranch);

    if (stmt.elseBranch != null) {
      this.resolve(stmt.elseBranch);
    }

    return null;
  }

  @Override
  public Void visitPrintStmt(Stmt.Print stmt) {
    this.resolve(stmt.expression);
    return null;
  }

  @Override
  public Void visitReturnStmt(Stmt.Return stmt) {
    if (this.currentFunction == FunctionType.NONE) {
      Lox.error(stmt.keyword, "Can't return from top-level code");
    }

    if (stmt.value != null) {
      this.resolve(stmt.value);
    }

    return null;
  }

  @Override
  public Void visitVarStmt(Stmt.Var stmt) {
    this.declare(stmt.name);

    if (stmt.initializer != null) {
      this.resolve(stmt.initializer);
    }

    this.define(stmt.name);
    return null;
  }

  @Override
  public Void visitWhileStmt(Stmt.While stmt) {
    this.resolve(stmt.condition);
    this.resolve(stmt.body);

    return null;
  }

  @Override
  public Void visitAssignExpr(Expr.Assign expr) {
    this.resolve(expr);
    this.resolveLocal(expr, expr.name);

    return null;
  }

  @Override
  public Void visitBinaryExpr(Expr.Binary expr) {
    this.resolve(expr.left);
    this.resolve(expr.right);

    return null;
  }

  @Override
  public Void visitCallExpr(Expr.Call expr) {
    this.resolve(expr.callee);

    for (Expr argument : expr.arguments) {
      this.resolve(argument);
    }

    return null;
  }

  @Override
  public Void visitGroupingExpr(Expr.Grouping expr) {
    this.resolve(expr.expression);
    return null;
  }

  @Override
  public Void visitLiteralExpr(Expr.Literal expr) {
    return null;
  }

  @Override
  public Void visitLogicalExpr(Expr.Logical expr) {
    this.resolve(expr.left);
    this.resolve(expr.right);

    return null;
  }

  @Override
  public Void visitUnaryExpr(Expr.Unary expr) {
    this.resolve(expr.right);
    return null;
  }

  @Override
  public Void visitVariableExpr(Expr.Variable expr) {
    if (!this.scopes.isEmpty() &&
        this.scopes.peek().get(expr.name.lexem) == Boolean.FALSE) {
      Lox.error(expr.name, "Can't read local variable in its own initializer");
    }

    this.resolveLocal(expr, expr.name);
    return null;
  }

  private void resolveLocal(Expr expression, Token name) {
    int start = this.scopes.size() - 1;

    for (int i = start; i >= 0; i--) {
      Map<String, Boolean> scope = this.scopes.get(i);

      if (scope.containsKey(name.lexem)) {
        this.interpreter.resolve(expression, start - i);
        return;
      }
    }
  }

  private void resolveFunction(Stmt.Function function, FunctionType type) {
    FunctionType enclosingFunction = this.currentFunction;
    this.currentFunction = type;
    this.beginScope();

    for (Token parameter : function.params) {
      this.declare(parameter);
      this.define(parameter);
    }

    this.resolve(function.body);
    this.endScope();
    this.currentFunction = enclosingFunction;
  }

  private void declare(Token name) {
    if (this.scopes.isEmpty()) {
      // This is a global variable
      return;
    }

    Map<String, Boolean> scope = this.scopes.peek();
    if (scope.containsKey(name.lexem)) {
      Lox.error(name, "Already a variable with this name in this scope");
    }

    scope.put(name.lexem, false);
  }

  private void define(Token name) {
    if (this.scopes.isEmpty()) {
      // This is a global variable
      return;
    }

    this.scopes.peek().put(name.lexem, true);
  }

  private void beginScope() {
    this.scopes.push(new HashMap<String, Boolean>());
  }

  private void endScope() {
    this.scopes.pop();
  }

  public void resolve(List<Stmt> statements) {
    for (Stmt statement : statements) {
      this.resolve(statement);
    }
  }

  private void resolve(Stmt statement) {
    statement.accept(this);
  }

  private void resolve(Expr expression) {
    expression.accept(this);
  }
}
