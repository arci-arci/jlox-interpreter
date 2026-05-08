package it.crafting;

import java.util.List;

public abstract class Stmt {
  abstract <R> R accept(Visitor<R> visitor);

  interface Visitor<R> {
    R visitBlockStmt(Block stmt);

    R visitExpressionStmt(Expression stmt);

    R visitIfStmt(If stmt);

    R visitPrintStmt(Print stmt);

    R visitVarStmt(Var stmt);
  }

  public static class Block extends Stmt {
    final List<Stmt> statements;

    public Block(List<Stmt> statements) {
      this.statements = statements;
    }

    public List<Stmt> getStatements() {
      return this.statements;
    }


    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitBlockStmt(this);
    }
  }

  public static class Expression extends Stmt {
    final Expr expression;

    public Expression(Expr expression) {
      this.expression = expression;
    }

    public Expr getExpression() {
      return this.expression;
    }


    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitExpressionStmt(this);
    }
  }

  public static class If extends Stmt {
    final Expr condition;
    final Stmt thenBranch;
    final Stmt elseBranch;

    public If(Expr condition, Stmt thenBranch, Stmt elseBranch) {
      this.condition = condition;
      this.thenBranch = thenBranch;
      this.elseBranch = elseBranch;
    }

    public Expr getCondition() {
      return this.condition;
    }

    public Stmt getThenBranch() {
      return this.thenBranch;
    }

    public Stmt getElseBranch() {
      return this.elseBranch;
    }


    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitIfStmt(this);
    }
  }

  public static class Print extends Stmt {
    final Expr expression;

    public Print(Expr expression) {
      this.expression = expression;
    }

    public Expr getExpression() {
      return this.expression;
    }


    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitPrintStmt(this);
    }
  }

  public static class Var extends Stmt {
    final Token name;
    final Expr initializer;

    public Var(Token name, Expr initializer) {
      this.name = name;
      this.initializer = initializer;
    }

    public Token getName() {
      return this.name;
    }

    public Expr getInitializer() {
      return this.initializer;
    }


    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitVarStmt(this);
    }
  }

}
