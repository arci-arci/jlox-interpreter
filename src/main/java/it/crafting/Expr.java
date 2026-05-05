package it.crafting;

import java.util.List;

public abstract class Expr {
  abstract <R> R accept(Visitor<R> visitor);

  interface Visitor<R> {
    R visitAssignExpr(Assign expr);

    R visitBinaryExpr(Binary expr);

    R visitGroupingExpr(Grouping expr);

    R visitLiteralExpr(Literal expr);

    R visitUnaryExpr(Unary expr);

    R visitVariableExpr(Variable expr);
  }

  public static class Assign extends Expr {
    final Token name;
    final Expr value;

    public Assign(Token name, Expr value) {
      this.name = name;
      this.value = value;
    }

    public Token getName() {
      return this.name;
    }

    public Expr getValue() {
      return this.value;
    }


    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitAssignExpr(this);
    }
  }

  public static class Binary extends Expr {
    final Expr left;
    final Token operator;
    final Expr right;

    public Binary(Expr left, Token operator, Expr right) {
      this.left = left;
      this.operator = operator;
      this.right = right;
    }

    public Expr getLeft() {
      return this.left;
    }

    public Token getOperator() {
      return this.operator;
    }

    public Expr getRight() {
      return this.right;
    }


    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitBinaryExpr(this);
    }
  }

  public static class Grouping extends Expr {
    final Expr expression;

    public Grouping(Expr expression) {
      this.expression = expression;
    }

    public Expr getExpression() {
      return this.expression;
    }


    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitGroupingExpr(this);
    }
  }

  public static class Literal extends Expr {
    final Object value;

    public Literal(Object value) {
      this.value = value;
    }

    public Object getValue() {
      return this.value;
    }


    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitLiteralExpr(this);
    }
  }

  public static class Unary extends Expr {
    final Token operator;
    final Expr right;

    public Unary(Token operator, Expr right) {
      this.operator = operator;
      this.right = right;
    }

    public Token getOperator() {
      return this.operator;
    }

    public Expr getRight() {
      return this.right;
    }


    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitUnaryExpr(this);
    }
  }

  public static class Variable extends Expr {
    final Token name;

    public Variable(Token name) {
      this.name = name;
    }

    public Token getName() {
      return this.name;
    }


    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitVariableExpr(this);
    }
  }

}
