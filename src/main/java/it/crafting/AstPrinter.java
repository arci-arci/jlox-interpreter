package it.crafting;

public class AstPrinter implements Expr.Visitor<String>, Stmt.Visitor<String> {

  public String print(Expr expr) {
    // I pass "this" (the AstPrinter instance) to accept
    // because I want to recursively print the tree
    return expr.accept(this);
  }

  public String print(Stmt stmt) {
    // I pass "this" (the AstPrinter instance) to accept
    // because I want to recursively print the tree
    return stmt.accept(this);
  }

  @Override
  public String visitBinaryExpr(Expr.Binary expr) {
    return this.parenthesize(expr.operator.lexem, expr.left, expr.right);
  }

  @Override
  public String visitGroupingExpr(Expr.Grouping expr) {
    return this.parenthesize("group", expr.expression);
  }

  @Override
  public String visitLiteralExpr(Expr.Literal expr) {
    if (expr.value == null) {
      return "nil";
    }

    return expr.value.toString();
  }

  @Override
  public String visitUnaryExpr(Expr.Unary expr) {
    return this.parenthesize(expr.operator.lexem, expr.right);
  }

  @Override
  public String visitExpressionStmt(Stmt.Expression stmt) {
    return stmt.expression.accept(this);
  }

  @Override
  public String visitPrintStmt(Stmt.Print stmt) {
    return "[print " + stmt.expression.accept(this) + "]";
  }

  private String parenthesize(String name, Expr... exprs) {
    StringBuilder builder = new StringBuilder();

    builder.append("(").append(name);

    for (Expr expr : exprs) {

      // I pass "this" (the AstPrinter instance) to accept
      // because I want to recursively print the tree
      builder.append(" ").append(expr.accept(this));
    }

    builder.append(")");
    return builder.toString();
  }
}
