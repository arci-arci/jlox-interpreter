import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import it.crafting.AstPrinter;
import it.crafting.Expr;
import it.crafting.Stmt;
import it.crafting.Token;
import it.crafting.TokenType;

public class AstPrinterTest {

  static String genExpression(Expr tree) {
    return new AstPrinter().print(tree);
  }

  static String genStatement(Stmt tree) {
    return new AstPrinter().print(tree);
  }

  @Test
  @DisplayName("should print a literal")
  void literal() {
    String treeNumber = genExpression(new Expr.Literal(45.67));
    String treeString = genExpression(new Expr.Literal("a string"));
    String treeNil = genExpression(new Expr.Literal(null));
    String treeBoolean = genExpression(new Expr.Literal(true));

    assertEquals("45.67", treeNumber);
    assertEquals("nil", treeNil);
    assertEquals("true", treeBoolean);
    assertEquals("a string", treeString);
  }

  @Test
  @DisplayName("should print a simple math expression")
  void math() {
    // (10 + 2) * ((-6) / 2)

    Expr tree = new Expr.Binary(
        new Expr.Grouping(
            new Expr.Binary(
                new Expr.Literal(10),
                new Token(TokenType.PLUS, "+", null, 1),
                new Expr.Literal(2))),
        new Token(TokenType.STAR, "*", null, 1),
        new Expr.Grouping(
            new Expr.Binary(
                new Expr.Unary(
                    new Token(TokenType.MINUS, "-", null, 1),
                    new Expr.Literal(6)),
                new Token(TokenType.SLASH, "/", null, 1),
                new Expr.Literal(2))));

    String expression = genExpression(tree);
    assertEquals("(* (group (+ 10 2)) (group (/ (- 6) 2)))", expression);
  }

  @Test
  @DisplayName("should generate a simple ast")
  void simpleAst() {
    Expr tree = new Expr.Binary(
        new Expr.Unary(
            new Token(TokenType.MINUS, "-", null, 1),
            new Expr.Literal(123)),
        new Token(TokenType.STAR, "*", null, 1),
        new Expr.Grouping(
            new Expr.Literal(45.67)));

    String expression = genExpression(tree);
    assertEquals("(* (- 123) (group 45.67))", expression);
  }

  @Test
  @DisplayName("should generate a string for the break statement")
  void breakAst() {
    Stmt tree = new Stmt.Break();

    String expression = genStatement(tree);
    assertEquals("[break]", expression);
  }

  @Test
  @DisplayName("should generate a string for the continue statement")
  void continueAst() {
    Stmt tree = new Stmt.Continue();

    String expression = genStatement(tree);
    assertEquals("[continue]", expression);
  }

  @Test
  @DisplayName("should generate a function call")
  void fnCall() {
    Token paren = new Token(TokenType.RIGHT_PAREN, ")", null, 1);
    Expr fn = new Expr.Call(new Expr.Literal("average"), paren,
        Arrays.asList(
            new Expr.Literal(1),
            new Expr.Literal(2),
            new Expr.Literal(3)));

    String expected = "[ call average(1, 2, 3) ]";
    assertEquals(expected, genExpression(fn));
  }

  @Test
  @DisplayName("should generate a function call without arguments")
  void fnCallWithoutArgs() {
    Token paren = new Token(TokenType.RIGHT_PAREN, ")", null, 1);
    Expr fn = new Expr.Call(new Expr.Literal("noop"), paren, Arrays.asList());

    String expected = "[ call noop() ]";
    assertEquals(expected, genExpression(fn));
  }

}
