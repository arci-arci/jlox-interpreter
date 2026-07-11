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
  public String visitFunctionStmt(Stmt.Function stmt) {
    String name = stmt.name.lexem;
    int parametersAmount = stmt.function.params.size();
    StringBuilder content = new StringBuilder();
    content
        .append("[ fun ")
        .append(name)
        .append("(");

    for (int i = 0; i < parametersAmount; i++) {
      content.append(stmt.function.params.get(i).lexem);

      if (i < parametersAmount - 1) {
        content.append(", ");
      }
    }

    content.append(") ");

    String body = new Stmt.Block(stmt.function.body).accept(this);
    content.append(body).append(" ]");

    return content.toString();
  }

  @Override
  public String visitFunctionExpr(Expr.Function expr) {
    String name = "lambda";
    int parametersAmount = expr.params.size();
    StringBuilder content = new StringBuilder();
    content
        .append("[ fun ")
        .append(name)
        .append("(");

    for (int i = 0; i < parametersAmount; i++) {
      content.append(expr.params.get(i).lexem);

      if (i < parametersAmount - 1) {
        content.append(", ");
      }
    }

    content.append(") ");

    String body = new Stmt.Block(expr.body).accept(this);
    content.append(body).append(" ]");

    return content.toString();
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

  @Override
  public String visitCallExpr(Expr.Call expr) {
    StringBuilder str = new StringBuilder();

    str.append("[ call ").append(expr.callee.accept(this)).append("(");
    int argsAmount = expr.arguments.size();

    for (int i = 0; i < argsAmount; i++) {
      Expr arg = expr.arguments.get(i);
      str.append(arg.accept(this));

      if (i < argsAmount - 1) {
        str.append(", ");
      }
    }

    str.append(")");
    str.append(" ]");

    return str.toString();
  }

  @Override
  public String visitVarStmt(Stmt.Var stmt) {
    String initializer = "nil";

    if (stmt.initializer != null) {
      initializer = stmt.initializer.accept(this);
    }

    return "[var " + stmt.name.lexem + " = " + initializer + "]";
  }

  @Override
  public String visitIfStmt(Stmt.If stmt) {
    String condition = this.print(stmt.condition);
    String thenBranch = this.print(stmt.thenBranch);
    String ifClause = "if " + condition + " " + thenBranch + ";";

    if (stmt.elseBranch != null) {
      String elseBranch = this.print(stmt.elseBranch);
      String elseClause = "else " + elseBranch + ";";

      return "[" + ifClause + " " + elseClause + "]";
    }

    return "[" + ifClause + "]";
  }

  @Override
  public String visitVariableExpr(Expr.Variable expr) {
    return "[var (" + expr.name.toString() + ")]";
  }

  @Override
  public String visitAssignExpr(Expr.Assign expr) {
    String v = expr.value.accept(this);
    return "[assign " + expr.name.lexem + " = " + v + "]";
  }

  @Override
  public String visitBlockStmt(Stmt.Block stmt) {
    StringBuilder builder = new StringBuilder();

    builder.append("{");

    for (Stmt statement : stmt.statements) {

      // I pass "this" (the AstPrinter instance) to accept
      // because I want to recursively print the tree
      builder.append(" ").append(statement.accept(this));
    }

    if (stmt.statements.size() > 0) {
      builder.append(" ");
    }

    builder.append("}");
    return builder.toString();
  }

  @Override
  public String visitLogicalExpr(Expr.Logical expr) {
    String left = this.print(expr.left);
    String right = this.print(expr.right);
    String operator = expr.operator.lexem;

    return "[" + operator + " " + left + " " + right + "]";
  }

  @Override
  public String visitWhileStmt(Stmt.While stmt) {
    String condition = this.print(stmt.condition);
    String body = this.print(stmt.body);

    return "[while " + condition + " " + body + "]";
  }

  @Override
  public String visitBreakStmt(Stmt.Break stmt) {
    return "[break]";
  }

  @Override
  public String visitContinueStmt(Stmt.Continue stmt) {
    return "[continue]";
  }

  @Override
  public String visitReturnStmt(Stmt.Return stmt) {
    if (stmt.value == null) {
      return "[return ]";
    }

    Object returnObj = stmt.value.accept(this);
    return "[return " + returnObj + "]";
  }

}
