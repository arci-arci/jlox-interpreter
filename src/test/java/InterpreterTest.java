import static org.junit.jupiter.api.Assertions.assertEquals;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import it.crafting.Expr;
import it.crafting.Interpreter;
import it.crafting.Parser;
import it.crafting.Scanner;
import it.crafting.Token;

public class InterpreterTest {
  private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
  private final PrintStream originalOut = System.out;
  private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
  private final PrintStream originalErr = System.err;
  private final Interpreter interpreter = new Interpreter();

  Expr getExpr(String source) {
    Scanner scanner = new Scanner(source);
    List<Token> tokens = scanner.scanTokens();
    Parser parser = new Parser(tokens);

    return parser.parse();
  }

  @BeforeEach
  void setUpStreams() {
    System.setErr(new PrintStream(this.errContent));
    System.setOut(new PrintStream(this.outContent));
  }

  @AfterEach
  void restoreStreams() {
    System.setErr(this.originalErr);
    System.setErr(this.originalOut);
  }

  @ParameterizedTest
  @DisplayName("should evaluate simple math expression")
  @CsvSource(textBlock = """
            EXPECTED,  SOURCE
            2,          1 + 1
            6,          2 * 3
            5,          10 / 2
            8,          2 + (2 * 3)
            1,          10 - 9
            -8,         10 - 9 * 2
            20,         10 + 9 + 2 / 2
            -27,        3 * 3 * -3
            27,         3 * 3 * 3
      """, useHeadersInDisplayName = true)
  void simpleMath(String expected, String source) {
    this.interpreter.interpret(this.getExpr(source));
    assertEquals(expected, this.outContent.toString().trim());
  }

  @ParameterizedTest
  @DisplayName("should evaluate simple math expression including decimal values")
  @CsvSource(textBlock = """
            IDX,   SOURCE
            0,     5 / 2
            1,     0.1 + 0.2
            2,     10 * 2 / 3
            3,     10.2 - 0.02
            4,     -10 / -12
            5,     (-5 / 3) * -3
            6,     (-5 - -4) / 3
            7,     (20 / 7) + 0.9
            8,     -4 * 0.10
      """, useHeadersInDisplayName = true)
  void simpleMathWithDecimals(int idx, String source) {
    double[] res = {
        5.0 / 2.0,
        0.1 + 0.2,
        10.0 * 2.0 / 3.0,
        10.2 - 0.02,
        -10.0 / -12.0,
        (-5.0 / 3.0) * -3.0,
        (-5.0 - -4.0) / 3.0,
        (20.0 / 7.0) + 0.9,
        -4.0 * 0.10
    };

    this.interpreter.interpret(this.getExpr(source));
    double expected = res[idx];
    double actual = Double.valueOf(this.outContent.toString().trim());

    assertEquals(expected, actual);
  }

  @Test
  @DisplayName("should handle a complex math expression")
  void complextMathExpression() {
    String source = "(10.0 * 2.0) / (3.14 + 0.1) + (7.3 - 0.45)";
    this.interpreter.interpret(this.getExpr(source));

    double expected = (10.0 * 2.0) / (3.14 + 0.1) + (7.3 - 0.45);
    double actual = Double.valueOf(this.outContent.toString().trim());

    assertEquals(expected, actual);
  }

  @ParameterizedTest
  @DisplayName("should handle string concatenation")
  @CsvSource(textBlock = """
            EXPECTED,         SOURCE
            'Hello, World!',  '"Hello, " + "World" + "!"'
            'Hello, Mario',   '"Hello" + ", " + "Mario"'
            'FirstSecond',    '"First" + "Second"'
            'Items: 4',       '"Items" + ": " + "4"'
            'UserId: 4001',   '"UserId" + ": " + 4001'
            '20px => Size',   '20 + "px" + " => " + "Size"'
      """, useHeadersInDisplayName = true)
  void stringConcatenation(String expected, String source) {
    this.interpreter.interpret(this.getExpr(source));
    String actual = this.outContent.toString().trim();

    assertEquals(expected, actual);
  }

  @ParameterizedTest
  @DisplayName("should be capable of repeate 'n' times a string")
  @CsvSource(textBlock = """
            EXPECTED,     SOURCE
            'Hi!Hi!Hi!',  '"Hi!" * 3'
            '11',         '"1" * 2'
            '11222',      '("1" * 2) + ("2" * 3)'
      """, useHeadersInDisplayName = true)
  void stringRepeate(String expected, String source) {
    this.interpreter.interpret(this.getExpr(source));
    String actual = this.outContent.toString().trim();

    assertEquals(expected, actual);
  }

  @ParameterizedTest
  @DisplayName("should be capable of repeate 'n' times a string")
  @CsvSource(textBlock = """
            EXPECTED,     SOURCE
            true,         '"apple" < "banana"'
            false,        '"A" > "B"'
            true,         '"A" >= "A"'
            true,         '"apple" > "Banana"'
            true,         '"Apple" >= "Apple"'
            false,        '"ORANGE" <= "BANANA"'
      """, useHeadersInDisplayName = true)
  void stringCompare(String expected, String source) {
    this.interpreter.interpret(this.getExpr(source));
    String actual = this.outContent.toString().trim();

    assertEquals(expected, actual);
  }

  @Test
  @DisplayName("should raise an error when multipling two types different from numbers or string and a number")
  void invalidMultiplicationTypes() {
    String expectedErrMessage = "Operands must be two numbers or one string and a number\n[line 1]";
    this.interpreter.interpret(this.getExpr(" \"str\" * true "));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr(" 1 * false "));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr(" \"str\" * \"0.01\" "));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr(" \"str\" * nil "));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();
  }

  @Test
  @DisplayName("should raise an error if multipling a string with a double")
  void invalidStringRepeate() {
    String expectedErrMessage = "Cannot repeat a string n times if n is not an integer\n[line 1]";
    this.interpreter.interpret(this.getExpr(" \"str\" * 3.4 "));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr(" \"str\" * 3.00014 "));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr(" \"str\" * 0.01 "));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();
  }

  @ParameterizedTest
  @DisplayName("should be capable of handling unary expressions with falsy values")
  @CsvSource(textBlock = """
            EXPECTED,  SOURCE
            'false',   '!true'
            '-10',     '-(10)'
            'false',   '!!false'
            'true',    '!0'
            'true',    '!""'
            '-0',      '- 0.0'
      """, useHeadersInDisplayName = true)
  void unaryExpr(String expected, String source) {
    this.interpreter.interpret(this.getExpr(source));
    String actual = this.outContent.toString().trim();

    assertEquals(expected, actual);
  }

  @ParameterizedTest
  @DisplayName("should be capable of handling comparison expressions")
  @CsvSource(textBlock = """
            EXPECTED,   SOURCE
            true,       10 > 2
            true,       2 >= 2
            false,      10 < 2
            false,      10 <= 2
            true,       (0.1 + 0.2) > 0.3
            false,      (10.0 + 0.1) >= 10.2
            true,       (1 + 2) - 4 < 0
            false,      10 / 4 + 3 >= 20 - 4
            true,       !(10 / 4 + 3 >= 20 - 4)
      """, useHeadersInDisplayName = true)
  void comparisonExpressions(boolean expected, String source) {
    this.interpreter.interpret(this.getExpr(source));
    String actual = this.outContent.toString().trim();

    assertEquals(expected, Boolean.valueOf(actual));
  }

  @ParameterizedTest
  @DisplayName("should be capable of handling equality expressions")
  @CsvSource(textBlock = """
            EXPECTED,    SOURCE
            true,        1 == 1
            false,       1 == 2
            true,        1 != 2
            false,       (0.1 + 0.2) == 0.3
            true,        true == true
            true,        true != false
            false,       false == true
            true,        (10 / 5) == (4 / 2)
            false,       (10 + 1 > 2) == (4 < 1)
            true,        (10 > 2) != (4 < 1)
            true,        nil == nil
            false,       nil == 10
      """, useHeadersInDisplayName = true)

  void equalityExpressions(boolean expected, String source) {
    this.interpreter.interpret(this.getExpr(source));
    String actual = this.outContent.toString().trim();

    assertEquals(expected, Boolean.valueOf(actual));
  }

  @Test
  @DisplayName("should display 'nil'")
  void nullObj() {
    this.interpreter.interpret(this.getExpr("nil"));
    String actual = this.outContent.toString().trim();

    assertEquals("nil", actual);
  }

  @Test
  @DisplayName("should raise an error when adding a number to null")
  void invalidAddition() {
    String expectedErrMessage = "Nil is not a valid value during comparison\n[line 1]";
    this.interpreter.interpret(this.getExpr("1 + nil"));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr("1 + nil"));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr("\"1\" + nil"));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr("nil + \"1\""));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();
  }

  @Test
  @DisplayName("should raise an error when adding a number to null")
  void invalid() {
    String expectedErrMessage = "Nil is not a valid value during comparison\n[line 1]";
    this.interpreter.interpret(this.getExpr("1 + nil"));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr("1 + nil"));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr("\"1\" + nil"));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr("nil + \"1\""));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();
  }

  @ParameterizedTest
  @DisplayName("should raise an error when comparing a number with another type")
  @ValueSource(strings = {
      "1 < true", "false >= true", " \"a string\" <= 1 ", "\"nil\" > 1",
      "false < true", "0 >= \"true\"", " \"a string\" <= !0 ", "(10 * 2) > \"1\"",
  })
  void invalidComparisonExprs(String source) {
    String expectedErrMessage = "Operands must be two numbers or two strings\n[line 1]";
    this.interpreter.interpret(this.getExpr(source));

    assertEquals(expectedErrMessage, this.errContent.toString().trim());
  }

  @ParameterizedTest
  @DisplayName("should raise an error when using division and subtraction without numbers")
  @ValueSource(strings = {
      "1 - true", "false - true", " \"a string\" - 1 ", "nil / 1",
      "false / true", "-0 - \"true\"", " \"a string\" / !0 ", "(10 * 2) - \"1\"",
  })
  void invalidMathExprs(String source) {
    String expectedErrMessage = "Operands must be numbers\n[line 1]";
    this.interpreter.interpret(this.getExpr(source));

    assertEquals(expectedErrMessage, this.errContent.toString().trim());
  }

  @Test
  @DisplayName("should raise an error when passing nil during comparison")
  void nilDuringComparison() {
    String expectedErrMessage = "Nil is not a valid value during comparison\n[line 1]";
    this.interpreter.interpret(this.getExpr("nil > 0"));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr("nil < 0"));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr("nil >= nil"));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr("10 > nil"));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();

    this.interpreter.interpret(this.getExpr("10 <= nil"));
    assertEquals(expectedErrMessage, this.errContent.toString().trim());
    this.errContent.reset();
  }

}
