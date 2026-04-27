import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import it.crafting.AstPrinter;
import it.crafting.Expr;
import it.crafting.Parser;
import it.crafting.Scanner;
import it.crafting.Token;

public class ParserTest {

  String parse(String source) {
    Scanner scanner = new Scanner(source);
    List<Token> tokens = scanner.scanTokens();
    Parser parser = new Parser(tokens);
    Expr tree = parser.parse();

    AstPrinter printer = new AstPrinter();
    return printer.print(tree);
  }

  @Test
  @DisplayName("should generate a chain of equality operators")
  public void equalityChain() {
    String ast = parse("1 == 2 != 3 == 4 != 5");
    assertEquals("(!= (== (!= (== 1.0 2.0) 3.0) 4.0) 5.0)", ast);
  }

  @ParameterizedTest
  @CsvSource(textBlock = """
      EXPECTED,        SOURCE
      (! true),        !true
      (- 10.0),        -10
      (! (! false)),   !!false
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
      (- 6.0 2.0),                                             6 - 2
      (+ (- 10.0) 20.0),                                       -10 + 20
      (- (+ (+ 5.0 3.0) 4.0) 10.0),                            5 + 3 + 4 - 10
      (- (group (- 5.0 3.0)) 2.0),                             (5 - 3) - 2
      (== (group (!= 5.0 3.0)) (group (> (- 2.0 3.0) 2.0))),   (5 != 3) == (2 - 3 > 2)
      """, useHeadersInDisplayName = true)
  public void terms(String expected, String source) {
    String ast = parse(source);
    assertEquals(expected, ast);
  }

  @ParameterizedTest
  @DisplayName("should generate an expression with numeric factors")
  @CsvSource(textBlock = """
      EXPECTED,                                                SOURCE
      (* 6.0 2.0),                                             6 * 2
      (/ (- 10.0) 20.0),                                       -10 / 20
      (- (+ 5.0 (/ 3.0 4.0)) 10.0),                            5 + 3 / 4 - 10
      """, useHeadersInDisplayName = true)
  public void factors(String expected, String source) {
    String ast = parse(source);
    assertEquals(expected, ast);
  }

  @Test
  @DisplayName("should parse nil")
  public void nil() {
    String actual = parse("5 != nil");
    assertEquals("(!= 5.0 nil)", actual);
  }

  @Test
  @DisplayName("should raise an erro for an invalid expression")
  public void invalidExpression() {
    RuntimeException ex = assertThrowsExactly(RuntimeException.class, () -> {
      parse("(5 != nil");
    });

    assertEquals("Expected ')' after expression", ex.getMessage());
  }

}
