package it.crafting;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Interpreter implements Expr.Visitor<Object>, Stmt.Visitor<Void> {
  final Environment globals = new Environment();
  private Environment environment = globals;
  private final Map<Expr, Integer> locals = new HashMap<>();

  public Interpreter() {
    globals.define("clock", new LoxCallable() {

      @Override
      public int arity() {
        return 0;
      }

      @Override
      public Object call(Interpreter interpreter, List<Object> arguments) {
        return (double) System.currentTimeMillis() / 1000.0;
      }

      @Override
      public String toString() {
        return "<native fn>";
      }
    });

    globals.define("repr", new LoxCallable() {
      @Override
      public int arity() {
        return 1;
      }

      @Override
      public Object call(Interpreter interpreter, List<Object> arguments) {
        return (String) (arguments.get(0).toString());
      }

      @Override
      public String toString() {
        return "<native fn>";
      }

    });
  }

  public void interpret(List<Stmt> statements) {
    try {
      for (Stmt statement : statements) {
        this.execute(statement);
      }
    } catch (RuntimeError error) {
      Lox.runtimeError(error);
    }
  }

  @Override
  public Void visitExpressionStmt(Stmt.Expression stmt) {
    this.evaluate(stmt.expression);
    return null;
  }

  @Override
  public Void visitPrintStmt(Stmt.Print stmt) {
    Object value = this.evaluate(stmt.expression);
    System.out.println(this.stringify(value));

    return null;
  }

  @Override
  public Void visitVarStmt(Stmt.Var stmt) {
    Object val = null;
    if (stmt.initializer != null) {
      val = this.evaluate(stmt.initializer);
    }

    this.environment.define(stmt.name.lexem, val);
    return null;
  }

  @Override
  public Void visitReturnStmt(Stmt.Return stmt) {
    Object value = null;
    if (stmt.value != null) {
      value = this.evaluate(stmt.value);
    }

    throw new ReturnException(value);
  }

  @Override
  public Void visitFunctionStmt(Stmt.Function stmt) {
    LoxFunction function = new LoxFunction(stmt, this.environment);
    this.environment.define(stmt.name.lexem, function);

    return null;
  }

  @Override
  public Void visitBlockStmt(Stmt.Block stmt) {
    this.executeBlock(stmt.statements, new Environment(this.environment));
    return null;
  }

  @Override
  public Void visitIfStmt(Stmt.If stmt) {
    Object res = this.evaluate(stmt.condition);

    if (this.isTruthy(res)) {
      this.execute(stmt.thenBranch);
    } else if (stmt.elseBranch != null) {
      this.execute(stmt.elseBranch);
    }

    return null;
  }

  @Override
  public Void visitWhileStmt(Stmt.While stmt) {
    try {
      while (this.isTruthy(this.evaluate(stmt.condition))) {
        try {
          this.execute(stmt.body);
        } catch (ContinueException e) {
          // Go to the next iteration
          List<Stmt> loopBody = ((Stmt.Block) stmt.body).statements;
          Stmt incrementClause = loopBody.get(loopBody.size() - 1);
          this.execute(incrementClause);

          continue;
        }
      }
    } catch (BreakException e) {
      // DO nothing
    }

    return null;
  }

  @Override
  public Void visitBreakStmt(Stmt.Break stmt) {
    throw new BreakException();
  }

  @Override
  public Void visitContinueStmt(Stmt.Continue stmt) {
    throw new ContinueException();
  }

  @Override
  public Object visitAssignExpr(Expr.Assign expr) {
    Object value = this.evaluate(expr.value);
    Integer distance = this.locals.get(expr);

    if (distance != null) {
      this.environment.assignAt(distance, expr.name, value);
    } else {
      this.globals.assign(expr.name, value);
    }

    return value;
  }

  @Override
  public Object visitVariableExpr(Expr.Variable expr) {
    return this.lookUpVariable(expr.name, expr);
  }

  @Override
  @SuppressWarnings("incomplete-switch")
  public Object visitBinaryExpr(Expr.Binary expr) {
    Object left = this.evaluate(expr.left);
    Object right = this.evaluate(expr.right);

    switch (expr.operator.type) {

      case PLUS: {
        this.checkNil(expr.operator, left, right);
        return this.handlePlusOperator(expr.operator, left, right);
      }
      case STAR: {
        return this.handleStarOperator(expr.operator, left, right);
      }

      case MINUS: {
        this.checkNumberOperands(expr.operator, left, right);
        return (double) left - (double) right;
      }
      case SLASH: {
        this.checkNumberOperands(expr.operator, left, right);
        return (double) left / (double) right;
      }

      case GREATER: {
        this.checkNil(expr.operator, left, right);
        return this.handleGreaterThanOperator(expr.operator, left, right);
      }
      case GREATER_EQUAL: {
        this.checkNil(expr.operator, left, right);
        return this.handleGreaterThanOrEqualOperator(expr.operator, left, right);
      }
      case LESS: {
        this.checkNil(expr.operator, left, right);
        return this.handleLessThanOperator(expr.operator, left, right);
      }
      case LESS_EQUAL: {
        this.checkNil(expr.operator, left, right);
        return this.handleLessThanOrEqualOperator(expr.operator, left, right);
      }

      case BANG_EQUAL: {
        return !this.isEqual(left, right);
      }
      case EQUAL_EQUAL: {
        return this.isEqual(left, right);
      }
    }

    return null;
  }

  @Override
  public Object visitLogicalExpr(Expr.Logical expr) {
    Object left = this.evaluate(expr.left);

    if (expr.operator.type == TokenType.OR) {
      if (this.isTruthy(left)) {
        return left;
      }
    } else {
      if (!this.isTruthy(left)) {
        return left;
      }
    }

    return this.evaluate(expr.right);
  }

  @Override
  public Object visitGroupingExpr(Expr.Grouping expr) {
    return this.evaluate(expr.expression);
  }

  @Override
  public Object visitLiteralExpr(Expr.Literal expr) {
    return expr.value;
  }

  @Override
  public Object visitCallExpr(Expr.Call expr) {
    Object callee = this.evaluate(expr.callee);
    if (!(callee instanceof LoxCallable)) {
      throw new RuntimeError(expr.paren, "Can only call functions and classes");
    }

    List<Object> arguments = new ArrayList<>();
    for (Expr arg : expr.arguments) {
      arguments.add(this.evaluate(arg));
    }

    LoxCallable fn = (LoxCallable) callee;
    if (arguments.size() != fn.arity()) {
      throw new RuntimeError(
          expr.paren,
          "Expected " + fn.arity() + " arguments but got "
              + arguments.size());
    }

    return fn.call(this, arguments);
  }

  @Override
  @SuppressWarnings("incomplete-switch")
  public Object visitUnaryExpr(Expr.Unary expr) {
    Object right = this.evaluate(expr.right);

    switch (expr.operator.type) {
      case MINUS: {
        this.checkNumberOperand(expr.operator, right);
        return -(double) right;
      }
      case BANG: {
        return !this.isTruthy(right);
      }
    }

    return null;
  }

  public void executeBlock(List<Stmt> statements, Environment environment) {
    Environment previous = this.environment;

    try {
      this.environment = environment;

      for (Stmt statement : statements) {
        this.execute(statement);
      }
    } finally {
      this.environment = previous;
    }
  }

  private void execute(Stmt statement) {
    statement.accept(this);
  }

  public void resolve(Expr expr, int depth) {
    this.locals.put(expr, depth);
  }

  private Object lookUpVariable(Token name, Expr expr) {
    Integer distance = this.locals.get(expr);
    if (distance != null) {
      return this.environment.getAt(distance, name.lexem);
    }

    return this.globals.get(name);
  }

  private void checkNumberOperand(Token operator, Object operand) {
    if (operand instanceof Double) {
      return;
    }

    throw new RuntimeError(operator, "Operand must be a number");
  }

  private void checkNumberOperands(Token operator, Object left, Object right) {
    if (left instanceof Double && right instanceof Double) {
      return;
    }

    throw new RuntimeError(operator, "Operands must be numbers");
  }

  private Object evaluate(Expr expr) {
    return expr.accept(this);
  }

  private boolean isTruthy(Object obj) {
    if (obj == null) {
      return false;
    }

    if (obj instanceof Boolean) {
      return (boolean) obj;
    }

    if (obj instanceof Double) {
      double number = (double) obj;
      return Double.compare(number, 0.0D) != 0;
    }

    if (obj instanceof String) {
      String str = (String) obj;
      return str.length() != 0;
    }

    return true;
  }

  private Object handlePlusOperator(Token operator, Object left, Object right) {
    if (left instanceof Double && right instanceof Double) {
      return (double) left + (double) right;
    }

    if (left instanceof String) {

      if (right instanceof Double) {
        String strNumber = right.toString();
        if (strNumber.endsWith(".0")) {
          right = strNumber.substring(0, strNumber.length() - 2);
        }
      }

      return (String) left + right.toString();
    }

    if (right instanceof String) {

      if (left instanceof Double) {
        String strNumber = left.toString();
        if (strNumber.endsWith(".0")) {
          left = strNumber.substring(0, strNumber.length() - 2);
        }
      }

      return left.toString() + (String) right;
    }

    throw new RuntimeError(operator, "Operands must be numbers or strings");
  }

  private Object handleStarOperator(Token operator, Object left, Object right) {
    if (left instanceof Double && right instanceof Double) {
      return (double) left * (double) right;
    }

    if (left instanceof String && right instanceof Double) {
      String text = right.toString();

      if (!text.endsWith(".0")) {
        // Should generate an error when a string
        // is multiplied with a non integer value
        throw new RuntimeError(operator, "Cannot repeat a string n times if n is not an integer");
      }

      text = text.substring(0, text.length() - 2);
      return ((String) left).repeat(Integer.valueOf(text));
    }

    throw new RuntimeError(operator, "Operands must be two numbers or one string and a number");
  }

  private boolean handleLessThanOperator(Token operator, Object left, Object right) {
    if (left instanceof Double && right instanceof Double) {
      return (double) left < (double) right;
    }

    if (left instanceof String && right instanceof String) {
      return ((String) left).compareTo((String) right) < 0;
    }

    throw new RuntimeError(operator, "Operands must be two numbers or two strings");
  }

  private Object handleLessThanOrEqualOperator(Token operator, Object left, Object right) {
    if (left instanceof Double && right instanceof Double) {
      return (double) left <= (double) right;
    }

    if (left instanceof String && right instanceof String) {
      return ((String) left).compareTo((String) right) <= 0;
    }

    throw new RuntimeError(operator, "Operands must be two numbers or two strings");
  }

  private boolean handleGreaterThanOperator(Token operator, Object left, Object right) {
    if (left instanceof Double && right instanceof Double) {
      return (double) left > (double) right;
    }

    if (left instanceof String && right instanceof String) {
      return ((String) left).compareTo((String) right) > 0;
    }

    throw new RuntimeError(operator, "Operands must be two numbers or two strings");
  }

  private Object handleGreaterThanOrEqualOperator(Token operator, Object left, Object right) {
    if (left instanceof Double && right instanceof Double) {
      return (double) left >= (double) right;
    }

    if (left instanceof String && right instanceof String) {
      return ((String) left).compareTo((String) right) >= 0;
    }

    throw new RuntimeError(operator, "Operands must be two numbers or two strings");
  }

  private boolean isEqual(Object left, Object right) {
    if (left == null && right == null) {
      return true;
    }

    if (left == null) {
      return false;
    }

    return left.equals(right);
  }

  private String stringify(Object obj) {
    if (obj == null) {
      return "nil";
    }

    if (obj instanceof Double) {
      String text = obj.toString();
      if (text.endsWith(".0")) {
        text = text.substring(0, text.length() - 2);
      }

      return text;
    }

    return obj.toString();
  }

  private void checkNil(Token operator, Object left, Object right) {
    if (left != null && right != null) {
      return;
    }

    throw new RuntimeError(operator, "Nil is not a valid value for " + operator.lexem + " operation");
  }

}
