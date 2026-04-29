package it.crafting;

public class Interpreter implements Expr.Visitor<Object> {

  public void interpret(Expr expression) {
    Object value = this.evaluate(expression);
    System.out.println(this.stringify(value));
  }

  @Override
  @SuppressWarnings("incomplete-switch")
  public Object visitBinaryExpr(Expr.Binary expr) {
    Object left = this.evaluate(expr.left);
    Object right = this.evaluate(expr.right);

    switch (expr.operator.type) {
      case PLUS: {
        return this.handlePlusOperator(left, right);
      }
      case MINUS: {
        return (double) left - (double) right;
      }
      case STAR: {
        return this.handleStarOperator(left, right);
      }
      case SLASH: {
        return (double) left / (double) right;
      }
      case GREATER: {
        return (double) left > (double) right;
      }
      case GREATER_EQUAL: {
        return (double) left >= (double) right;
      }
      case LESS: {
        return (double) left < (double) right;
      }
      case LESS_EQUAL: {
        return (double) left <= (double) right;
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
  public Object visitGroupingExpr(Expr.Grouping expr) {
    return this.evaluate(expr.expression);
  }

  @Override
  public Object visitLiteralExpr(Expr.Literal expr) {
    return expr.value;
  }

  @Override
  @SuppressWarnings("incomplete-switch")
  public Object visitUnaryExpr(Expr.Unary expr) {
    Object right = this.evaluate(expr.right);

    switch (expr.operator.type) {
      case MINUS: {
        return -(double) right;
      }
      case BANG: {
        return !this.isTruthy(right);
      }
    }

    return null;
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
      return number != 0.0D;
    }

    if (obj instanceof String) {
      String str = (String) obj;
      return str.length() != 0;
    }

    return true;
  }

  private Object handlePlusOperator(Object left, Object right) {
    if (left instanceof Double && right instanceof Double) {
      return (double) left + (double) right;
    }

    if (left instanceof String && right instanceof String) {
      return (String) left + (String) right;
    }

    return null;
  }

  private Object handleStarOperator(Object left, Object right) {
    if (left instanceof Double && right instanceof Double) {
      return (double) left * (double) right;
    }

    if (left instanceof String && right instanceof Double) {
      String text = right.toString();

      if (!text.endsWith(".0")) {
        // Should generate an error "hi" * 3.14 is not valid
        return null;
      }

      text = text.substring(0, text.length() - 2);
      return ((String) left).repeat(Integer.valueOf(text));
    }

    return null;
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
}
