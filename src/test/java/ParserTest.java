import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import it.crafting.AstPrinter;
import it.crafting.Parser;
import it.crafting.Scanner;
import it.crafting.Stmt;
import it.crafting.Token;

public class ParserTest {

  String parse(String source) {
    Scanner scanner = new Scanner(source);
    List<Token> tokens = scanner.scanTokens();
    Parser parser = new Parser(tokens);
    List<Stmt> statements = parser.parse();

    if (statements == null) {
      return null;
    }

    AstPrinter printer = new AstPrinter();
    return printer.print(statements.get(0));
  }

  @Test
  @DisplayName("should generate a chain of equality operators")
  public void equalityChain() {
    String ast = parse("1 == 2 != 3 == 4 != 5;");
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
    String ast = parse(source);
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
    String ast = parse(source);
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
    String ast = parse(source);
    assertEquals(expected, ast);
  }

  @Test
  @DisplayName("should parse nil")
  public void nil() {
    String actual = parse("5 != nil;");
    assertEquals("(!= 5.0 nil)", actual);
  }

  @Test
  @DisplayName("should return null in case of a parsing error caused by an invalid group")
  public void invalidParenthesis() {
    assertThrows(RuntimeException.class, () -> {
      parse("var a != nil;");
    });
  }

  @Test
  @DisplayName("should return null in case of a parsing error caused by an invalid expression")
  public void invalidExpression() {
    assertThrows(RuntimeException.class, () -> {
      parse("var a != nil;");
    });
  }

  @Test
  @DisplayName("should generate a print statement")
  public void printStatement() {
    String ast = parse("print 1 + 2 + 3;");
    assertEquals("[print (+ (+ 1.0 2.0) 3.0)]", ast);
  }

}
