import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import it.crafting.AstPrinter;
import it.crafting.Expr;
import it.crafting.Parser;
import it.crafting.Scanner;
import it.crafting.Stmt;
import it.crafting.Token;
import it.crafting.TokenType;

public class ParserTest {
  private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
  private final PrintStream originalErr = System.err;

  @BeforeEach
  void setUpStreams() {
    System.setErr(new PrintStream(errContent));
  }

  @AfterEach
  void restoreStreams() {
    System.setErr(originalErr);
  }

  List<Stmt> parse(String source) {
    Scanner scanner = new Scanner(source);
    List<Token> tokens = scanner.scanTokens();
    Parser parser = new Parser(tokens);
    List<Stmt> statements = parser.parse();

    if (statements == null) {
      return null;
    }

    return statements;
  }

  String get(List<Stmt> list, int idx) {
    Stmt stmt = list.get(idx);

    AstPrinter printer = new AstPrinter();
    return printer.print(stmt);
  }

  @Test
  @DisplayName("should generate a chain of equality operators")
  public void equalityChain() {
    String ast = get(parse("1 == 2 != 3 == 4 != 5;"), 0);
    assertEquals("(!= (== (!= (== 1.0 2.0) 3.0) 4.0) 5.0)", ast);
  }

  @ParameterizedTest
  @CsvSource(textBlock = """
      EXPECTED,        SOURCE
      (! true),        !true;
      (- 10.0),        -10;
      (! (! false)),   !!false;
      """, useHeadersInDisplayName = true)
  @DisplayName("should generate an unary operation")
  public void unary(String expected, String source) {
    String ast = get(parse(source), 0);
    assertEquals(expected, ast);
  }

  @ParameterizedTest
  @DisplayName("should generate an expression with numeric terms")
  @CsvSource(textBlock = """
      EXPECTED,                                                SOURCE
      (- 6.0 2.0),                                             6 - 2;
      (+ (- 10.0) 20.0),                                       -10 + 20;
      (- (+ (+ 5.0 3.0) 4.0) 10.0),                            5 + 3 + 4 - 10;
      (- (group (- 5.0 3.0)) 2.0),                             (5 - 3) - 2;
      (== (group (!= 5.0 3.0)) (group (> (- 2.0 3.0) 2.0))),   (5 != 3) == (2 - 3 > 2);
      """, useHeadersInDisplayName = true)
  public void terms(String expected, String source) {
    String ast = get(parse(source), 0);
    assertEquals(expected, ast);
  }

  @ParameterizedTest
  @DisplayName("should generate an expression with numeric factors")
  @CsvSource(textBlock = """
      EXPECTED,                                                SOURCE
      (* 6.0 2.0),                                             6 * 2;
      (/ (- 10.0) 20.0),                                       -10 / 20;
      (- (+ 5.0 (/ 3.0 4.0)) 10.0),                            5 + 3 / 4 - 10;
      """, useHeadersInDisplayName = true)
  public void factors(String expected, String source) {
    String ast = get(parse(source), 0);
    assertEquals(expected, ast);
  }

  @Test
  @DisplayName("should parse nil")
  public void nil() {
    String actual = get(parse("5 != nil;"), 0);
    assertEquals("(!= 5.0 nil)", actual);
  }

  @Test
  @DisplayName("should return null in case of a parsing error caused by an invalid group")
  public void invalidParenthesis() {
    assertThrows(RuntimeException.class, () -> {
      get(parse("var a != nil;"), 0);
    });
  }

  @Test
  @DisplayName("should return null in case of a parsing error caused by an invalid expression")
  public void invalidExpression() {
    assertThrows(RuntimeException.class, () -> {
      get(parse("var a != nil;"), 0);
    });
  }

  @Test
  @DisplayName("should generate a print statement")
  public void printStatement() {
    String ast = get(parse("print 1 + 2 + 3;"), 0);
    assertEquals("[print (+ (+ 1.0 2.0) 3.0)]", ast);
  }

  @Test
  @DisplayName("should generate a variable declaration")
  public void varDeclaration() {
    String ast = get(parse("var alpha;"), 0);
    assertEquals("[var alpha = nil]", ast);

    ast = get(parse("var alpha = 0.01;"), 0);
    assertEquals("[var alpha = 0.01]", ast);
  }

  @Test
  @DisplayName("should raise an error for invalid variable declaration")
  public void invalidVarDeclaration() {
    assertThrows(RuntimeException.class, () -> {
      get(parse("var alpha"), 0);
    });

    assertThrows(RuntimeException.class, () -> {
      get(parse("var alpha = 0.01"), 0);
    });

    assertThrows(RuntimeException.class, () -> {
      get(parse("let alpha = 0.01;"), 0);
    });
  }

  @Test
  @DisplayName("should create a variable expression")
  public void identifierCreation() {
    Token t = new Token(TokenType.IDENTIFIER, "alpha", null, 1);
    String ast = get(parse("alpha;"), 0);
    assertEquals("[var (" + t.toString() + ")]", ast);
  }

  @Test
  @DisplayName("should create an assign expression")
  public void assignExpr() {
    List<Stmt> stmt = parse("var alpha;\nalpha = 42;\nalpha = true;\nalpha = \"hello!\";");
    String ast = get(stmt, 1);
    assertEquals("[assign alpha = 42.0]", ast);

    ast = get(stmt, 2);
    assertEquals("[assign alpha = true]", ast);

    ast = get(stmt, 3);
    assertEquals("[assign alpha = hello!]", ast);
  }

  @Test
  @DisplayName("should show an error when creating a wrong assignmet expression")
  public void wrongAssignmentExpr() {
    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("var alpha =;");
      get(stmt, 0);
    });

    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("\"alpha\" =;");
      get(stmt, 0);
    });

    this.errContent.reset();
    String expectedError = "[line 1] Error at '=': Invalid assignment";
    List<Stmt> stmt = parse("\"alpha\" = 1.0;");

    get(stmt, 0);
    assertEquals(expectedError, this.errContent.toString().trim());
  }

  @Test
  @DisplayName("should handle empty block statement")
  public void emptyBlock() {
    List<Stmt> stmt = parse("{}");
    String ast = get(stmt, 0);
    assertEquals("{}", ast);
  }

  @Test
  @DisplayName("should handle a block with one statement")
  public void blockWithOneStatemet() {
    List<Stmt> stmt = parse("{print 1.0;}");
    String ast = get(stmt, 0);
    assertEquals("{ [print 1.0] }", ast);
  }

  @Test
  @DisplayName("should handle a block with multiple statements")
  public void blockWithMultipleStatement() {
    List<Stmt> stmt = parse("{print 1.0;\nvar a = 1.0;}");
    String ast = get(stmt, 0);
    assertEquals("{ [print 1.0] [var a = 1.0] }", ast);
  }

  @Test
  @DisplayName("should handle a block with multiple blocks")
  public void blockWithMultipleBlocks() {
    List<Stmt> stmt = parse("{print 1.0;\n{var a = 1.0;}}");
    String ast = get(stmt, 0);
    assertEquals("{ [print 1.0] { [var a = 1.0] } }", ast);
  }

  @Test
  @DisplayName("should raise an error when")
  public void blockNotClosed() {
    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("{print 1.0;\n{var a = 1.0;}");
      get(stmt, 0);
    });

    String expectedError = "[line 2] Error at end: Expected '}' after block";
    assertEquals(expectedError, this.errContent.toString().trim());
  }

  @Test
  @DisplayName("should parse a simple if statement")
  void ifClause() {
    List<Stmt> stmt = parse("if (1 == 1) print true;");
    String ast = get(stmt, 0);
    assertEquals("[if (== 1.0 1.0) [print true];]", ast);
  }

  @Test
  @DisplayName("should parse a simple if statement with an else")
  void ifThenElse() {
    List<Stmt> stmt = parse("if (1 == 1) print true; else print false;");
    String ast = get(stmt, 0);
    assertEquals("[if (== 1.0 1.0) [print true]; else [print false];]", ast);
  }

  @Test
  @DisplayName("should raise an error for an invalid if clause")
  void invalidIfClause() {
    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("if (1 == 1 print true;");
      get(stmt, 0);
    });

    String expectedError = "[line 1] Error at 'print': Expected ')' after condition";
    assertEquals(expectedError, this.errContent.toString().trim());
    this.errContent.reset();

    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("if 1 == 1) print true;");
      get(stmt, 0);
    });

    expectedError = "[line 1] Error at '1': Expected '(' after 'if'";
    assertEquals(expectedError, this.errContent.toString().trim());
    this.errContent.reset();
  }

  @Test
  @DisplayName("should display a boolean expression with logical operators")
  void logicalExpression() {
    List<Stmt> stmt = parse("1 and 1;\ntrue or false;");
    String ast = get(stmt, 0);
    assertEquals("[and 1.0 1.0]", ast);

    ast = get(stmt, 1);
    assertEquals("[or true false]", ast);
  }

  @Test
  @DisplayName("should create a simple while loop")
  void whileLoop() {
    List<Stmt> stmt = parse("while (counter < 2) { print counter; \n counter = counter + 1; }");
    String ast = get(stmt, 0);

    String whileCondition = "(< [var (Token[type=IDENTIFIER, lexeme='counter', literal=null, line=1])] 2.0)";
    String printStmt = "[print [var (Token[type=IDENTIFIER, lexeme='counter', literal=null, line=1])]]";
    String assignmentStmt = "[assign counter = (+ [var (Token[type=IDENTIFIER, lexeme='counter', literal=null, line=2])] 1.0)]";

    assertEquals("[while " + whileCondition + " { " + printStmt + " " + assignmentStmt + " }]", ast);
  }

  @Test
  @DisplayName("should raise an error for an invalid while statement")
  void invalidWhileStatement() {
    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("while (1 == 1 print true;");
      get(stmt, 0);
    });

    String expectedError = "[line 1] Error at 'print': Expected ')' after condition";
    assertEquals(expectedError, this.errContent.toString().trim());
    this.errContent.reset();

    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("while 1 == 1) print true;");
      get(stmt, 0);
    });

    expectedError = "[line 1] Error at '1': Expected '(' after 'while'";
    assertEquals(expectedError, this.errContent.toString().trim());
    this.errContent.reset();
  }

  @Test
  @DisplayName("should create a for loop")
  void forLoop() {
    List<Stmt> stmt = parse("for (var i = 0; i < 2; i = i + 1) print i;");
    Stmt.Block loop = (Stmt.Block) stmt.get(0);

    Stmt.Var initializer = (Stmt.Var) loop.statements.get(0);
    Stmt.While body = (Stmt.While) loop.statements.get(1);

    assertEquals("0.0", new AstPrinter().print(initializer.initializer));
    assertEquals(new Token(TokenType.IDENTIFIER, "i", null, 1), initializer.name);

    Expr.Binary condition = (Expr.Binary) body.condition;
    assertEquals(new Token(TokenType.IDENTIFIER, "i", null, 1), ((Expr.Variable) condition.left).name);
    assertEquals(new Token(TokenType.LESS, "<", null, 1), condition.operator);
    assertEquals("2.0", new AstPrinter().print(condition.right));

    Stmt.Print printStmt = (Stmt.Print) ((Stmt.Block) body.body).statements.get(0);
    assertEquals("[print [var (Token[type=IDENTIFIER, lexeme='i', literal=null, line=1])]]",
        new AstPrinter().print(printStmt));

    Stmt.Expression increment = (Stmt.Expression) ((Stmt.Block) body.body).statements.get(1);
    assertEquals("[assign i = (+ [var (Token[type=IDENTIFIER, lexeme='i', literal=null, line=1])] 1.0)]",
        new AstPrinter().print(increment));
  }

  @Test
  @DisplayName("should raise an error for an invalid for loop")
  void invalidForLoop() {
    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("for var i = 0; i < 2; i = i + 1) print i;");
      get(stmt, 0);
    });

    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("for (var i = 0; i < 2; i = i + 1 print i;");
      get(stmt, 0);
    });

    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("for (var i = 0 i < 2; i = i + 1) print i;");
      get(stmt, 0);
    });

    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("for (var i = 0; i < 2 i = i + 1) print i;");
      get(stmt, 0);
    });

    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("for (var i = 0; i < 2; i = i + 1 print i;");
      get(stmt, 0);
    });

    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("for (var i = 0; i < 2; i = i + 1)");
      get(stmt, 0);
    });
  }

  @Test
  @DisplayName("should create a for loop when some of its clauses are omitted")
  void omittedForLoopClauses() {
    assertDoesNotThrow(() -> {
      List<Stmt> stmt = parse("for (var i = 0; i < 2; i = i + 1) print i;");
      get(stmt, 0);
    });

    assertDoesNotThrow(() -> {
      List<Stmt> stmt = parse("for (; ; i = i + 1) print i;");
      get(stmt, 0);
    });

    assertDoesNotThrow(() -> {
      List<Stmt> stmt = parse("for (; i < 2; i = i + 1) print i;");
      get(stmt, 0);
    });

    assertDoesNotThrow(() -> {
      List<Stmt> stmt = parse("for (var i = 0; ; i = i + 1) print i;");
      get(stmt, 0);
    });

    assertDoesNotThrow(() -> {
      List<Stmt> stmt = parse("for (var i = 0; i < 2; ) print i;");
      get(stmt, 0);
    });

    assertDoesNotThrow(() -> {
      List<Stmt> stmt = parse("for (; i < 2; ) print i;");
      get(stmt, 0);
    });

    assertDoesNotThrow(() -> {
      List<Stmt> stmt = parse("for ( ; ; ) print i;");
      get(stmt, 0);
    });
  }

  @Test
  @DisplayName("should correctly create a 'break' statement")
  void breakStatement() {
    List<Stmt> stmt = parse("while(1 != 2){ break; }");
    Stmt.While loop = (Stmt.While) stmt.get(0);
    Stmt.Block body = (Stmt.Block) loop.body;
    Stmt breakNode = body.statements.get(0);

    assertEquals("[break]", new AstPrinter().print(breakNode));
  }

  @Test
  @DisplayName("should raise an error for an invalid 'break' statement")
  void invalidBreakStmt() {
    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("while(1 != 2){\n break\n var i = 0;}");
      get(stmt, 0);
    });

    String expectedError = "[line 3] Error at 'var': Expected ';' after 'break'";
    assertEquals(expectedError, this.errContent.toString().trim());
  }

  @Test
  @DisplayName("should display an error if 'break' is used outside a loop")
  void breakOutsideALoop() {
    List<Stmt> stmt = parse("break;");
    get(stmt, 0);

    String expectedError = "[line 1] Error at 'break': Must be inside a loop to use 'break'";
    assertEquals(expectedError, this.errContent.toString().trim());
  }

  @Test
  @DisplayName("should correctly create a 'continue' statement")
  void continueStmt() {
    List<Stmt> stmt = parse("while(1 != 2){ continue; }");
    Stmt.While loop = (Stmt.While) stmt.get(0);
    Stmt.Block body = (Stmt.Block) loop.body;
    Stmt continueNode = body.statements.get(0);

    assertEquals("[continue]", new AstPrinter().print(continueNode));
  }

  @Test
  @DisplayName("should raise an error for an invalid 'continue' statement")
  void invalidContinueStmt() {
    assertThrows(RuntimeException.class, () -> {
      List<Stmt> stmt = parse("while(1 != 2){\n continue\n var i = 0;}");
      get(stmt, 0);
    });

    String expectedError = "[line 3] Error at 'var': Expected ';' after 'continue'";
    assertEquals(expectedError, this.errContent.toString().trim());
  }

  @Test
  @DisplayName("should display an error if 'continue' is used outside a loop")
  void continueOutsideALoop() {
    List<Stmt> stmt = parse("continue;");
    get(stmt, 0);

    String expectedError = "[line 1] Error at 'continue': Must be inside a loop to use 'continue'";
    assertEquals(expectedError, this.errContent.toString().trim());
  }
}
