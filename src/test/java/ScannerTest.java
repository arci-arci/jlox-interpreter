import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import it.crafting.Scanner;
import it.crafting.Token;
import it.crafting.TokenType;

public class ScannerTest {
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

  @Test
  @DisplayName("should generate simple operator correctly")
  void simpleOperators() {
    Scanner scanner = new Scanner("< > !\n + \n\n -*  /");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 8);
    assertEquals(tokens.get(0), new Token(TokenType.LESS, "<", null, 1));
    assertEquals(tokens.get(1), new Token(TokenType.GREATER, ">", null, 1));
    assertEquals(tokens.get(2), new Token(TokenType.BANG, "!", null, 1));

    assertEquals(tokens.get(3), new Token(TokenType.PLUS, "+", null, 2));

    assertEquals(tokens.get(4), new Token(TokenType.MINUS, "-", null, 4));
    assertEquals(tokens.get(5), new Token(TokenType.STAR, "*", null, 4));
    assertEquals(tokens.get(6), new Token(TokenType.SLASH, "/", null, 4));

    assertEquals(tokens.get(7), new Token(TokenType.EOF, "", null, 4));
  }

  @Test
  @DisplayName("should generate only the EOF token")
  void onlyEOF() {
    Scanner scanner = new Scanner("");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 1);
    assertEquals(tokens.get(0), new Token(TokenType.EOF, "", null, 1));
  }

  @Test
  @DisplayName("should generate operators composed by two symbols")
  void operatorsWithTwoSymbols() {
    Scanner scanner = new Scanner("<= >= != ==");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 5);
    assertEquals(tokens.get(0), new Token(TokenType.LESS_EQUAL, "<=", null, 1));
    assertEquals(tokens.get(1), new Token(TokenType.GREATER_EQUAL, ">=", null, 1));
    assertEquals(tokens.get(2), new Token(TokenType.BANG_EQUAL, "!=", null, 1));
    assertEquals(tokens.get(3), new Token(TokenType.EQUAL_EQUAL, "==", null, 1));
  }

  @Test
  @DisplayName("should emits different tokens for = and ==")
  void differentTokensForEqualAndAssignOperator() {
    Scanner scanner = new Scanner("= ==");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 3);
    assertEquals(tokens.get(0), new Token(TokenType.EQUAL, "=", null, 1));
    assertEquals(tokens.get(1), new Token(TokenType.EQUAL_EQUAL, "==", null, 1));
    assertEquals(tokens.get(2), new Token(TokenType.EOF, "", null, 1));
  }

  @Test
  @DisplayName("should igore comments")
  void ignoreComments() {
    Scanner scanner = new Scanner("// Compare two numbers\n 1 == 2 ");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 4);
    assertEquals(tokens.get(0), new Token(TokenType.NUMBER, "1", 1.0, 2));
    assertEquals(tokens.get(1), new Token(TokenType.EQUAL_EQUAL, "==", null, 2));
    assertEquals(tokens.get(2), new Token(TokenType.NUMBER, "2", 2.0, 2));

    assertEquals(tokens.get(3), new Token(TokenType.EOF, "", null, 2));
  }

  @Test
  @DisplayName("should emits tokens for () and {} brackets types")
  void handleBrackets() {
    Scanner scanner = new Scanner("{()}");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 5);
    assertEquals(tokens.get(0), new Token(TokenType.LEFT_BRACE, "{", null, 1));
    assertEquals(tokens.get(1), new Token(TokenType.LEFT_PAREN, "(", null, 1));

    assertEquals(tokens.get(2), new Token(TokenType.RIGHT_PAREN, ")", null, 1));
    assertEquals(tokens.get(3), new Token(TokenType.RIGHT_BRACE, "}", null, 1));

    assertEquals(tokens.get(4), new Token(TokenType.EOF, "", null, 1));
  }

  @Test
  @DisplayName("should emits tokens for punctuation symbols")
  void punctuationTokens() {
    Scanner scanner = new Scanner(". , ;");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 4);
    assertEquals(tokens.get(0), new Token(TokenType.DOT, ".", null, 1));
    assertEquals(tokens.get(1), new Token(TokenType.COMMA, ",", null, 1));
    assertEquals(tokens.get(2), new Token(TokenType.SEMICOLON, ";", null, 1));
    assertEquals(tokens.get(3), new Token(TokenType.EOF, "", null, 1));
  }

  @Test
  @DisplayName("should emit a token for a string")
  void handleString() {
    Scanner scanner = new Scanner("\"I am a string\"");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 2);
    assertEquals(tokens.get(0), new Token(TokenType.STRING, "\"I am a string\"", "I am a string", 1));
    assertEquals(tokens.get(1), new Token(TokenType.EOF, "", null, 1));
  }

  @Test
  @DisplayName("should emit a token for a multi-line string")
  void handleMultiLineString() {
    Scanner scanner = new Scanner("\"I am a string\nsplitted on\nmultiple lines\"");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 2);
    assertEquals(tokens.get(0),
        new Token(TokenType.STRING, "\"I am a string\nsplitted on\nmultiple lines\"",
            "I am a string\nsplitted on\nmultiple lines", 3));
    assertEquals(tokens.get(1), new Token(TokenType.EOF, "", null, 3));
  }

  @Test
  @DisplayName("should catch unterminated string")
  void catchUnterminatedSting() {
    System.setErr(new PrintStream(this.errContent));

    Scanner scanner = new Scanner("\"I am a string");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 1);
    assertEquals(tokens.get(0), new Token(TokenType.EOF, "", null, 1));
    assertEquals("[line 1] Error: Unterminated string\n", this.errContent.toString());
  }

  @Test
  @DisplayName("should emit tokens for numbers")
  void numberTokens() {
    Scanner scanner = new Scanner("10.2\n2.00001\n-10.01\n+0.23\n-10 +10 5");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 12);
    assertEquals(tokens.get(0), new Token(TokenType.NUMBER, "10.2", Double.valueOf("10.2"), 1));
    assertEquals(tokens.get(1), new Token(TokenType.NUMBER, "2.00001", Double.valueOf("2.00001"), 2));

    assertEquals(tokens.get(2), new Token(TokenType.MINUS, "-", null, 3));
    assertEquals(tokens.get(3), new Token(TokenType.NUMBER, "10.01", Double.valueOf("10.01"), 3));

    assertEquals(tokens.get(4), new Token(TokenType.PLUS, "+", null, 4));
    assertEquals(tokens.get(5), new Token(TokenType.NUMBER, "0.23", Double.valueOf("0.23"), 4));

    assertEquals(tokens.get(6), new Token(TokenType.MINUS, "-", null, 5));
    assertEquals(tokens.get(7), new Token(TokenType.NUMBER, "10", Double.valueOf("10"), 5));
    assertEquals(tokens.get(8), new Token(TokenType.PLUS, "+", null, 5));
    assertEquals(tokens.get(9), new Token(TokenType.NUMBER, "10", Double.valueOf("10"), 5));
    assertEquals(tokens.get(10), new Token(TokenType.NUMBER, "5", Double.valueOf("5"), 5));

    assertEquals(tokens.get(11), new Token(TokenType.EOF, "", null, 5));
  }

  @Test
  @DisplayName("should show an error message for an invalid number, with a leading decimal point")
  void numberWithLeadingDecimalPoint() {
    Scanner scanner = new Scanner(".1234");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 1);
    assertEquals(tokens.get(0), new Token(TokenType.EOF, "", null, 1));
    assertEquals("[line 1] Error: .1234 is an invalid number\n", this.errContent.toString());
  }

  @Test
  @DisplayName("should show an error message for an invalid number with a leading decimal point")
  void numberWithTrailingDecimalPoint() {
    Scanner scanner = new Scanner("1234.");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 1);
    assertEquals(tokens.get(0), new Token(TokenType.EOF, "", null, 1));
    assertEquals("[line 1] Error: 1234. is an invalid number\n", this.errContent.toString());
  }

  @Test
  @DisplayName("invalid number should not influence the creation of other tokens")
  void checkTokenCreationWithAnInvalidNumber() {
    Scanner scanner = new Scanner("10 >= 1234. // Check\n\"A string\"\n .1234 20 ");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 5);

    assertEquals(tokens.get(0), new Token(TokenType.NUMBER, "10", Double.valueOf("10"), 1));
    assertEquals(tokens.get(1), new Token(TokenType.GREATER_EQUAL, ">=", null, 1));
    assertEquals(tokens.get(2), new Token(TokenType.STRING, "\"A string\"", "A string", 2));
    assertEquals(tokens.get(3), new Token(TokenType.NUMBER, "20", Double.valueOf("20"), 3));
    assertEquals(tokens.get(4), new Token(TokenType.EOF, "", null, 3));

    String stdErr = "[line 1] Error: 1234. is an invalid number\n" + "[line 3] Error: .1234 is an invalid number\n";
    assertEquals(stdErr, this.errContent.toString());
  }

  @Test
  @DisplayName("should emit tokens for identifiers")
  void identifiersTokens() {
    Scanner scanner = new Scanner("var number = 10;\nprint number;");
    List<Token> tokens = scanner.scanTokens();

    assertEquals(tokens.size(), 9);

    assertEquals(tokens.get(0), new Token(TokenType.VAR, "var", null, 1));
    assertEquals(tokens.get(1), new Token(TokenType.IDENTIFIER, "number", null, 1));
    assertEquals(tokens.get(2), new Token(TokenType.EQUAL, "=", null, 1));
    assertEquals(tokens.get(3), new Token(TokenType.NUMBER, "10", Double.valueOf(10), 1));
    assertEquals(tokens.get(4), new Token(TokenType.SEMICOLON, ";", null, 1));

    assertEquals(tokens.get(5), new Token(TokenType.PRINT, "print", null, 2));
    assertEquals(tokens.get(6), new Token(TokenType.IDENTIFIER, "number", null, 2));
    assertEquals(tokens.get(7), new Token(TokenType.SEMICOLON, ";", null, 2));

    assertEquals(tokens.get(8), new Token(TokenType.EOF, "", null, 2));
  }

  @Test
  @DisplayName("should emit an error for an invalid symbol")
  void invalidSymbol() {
    Scanner scanner = new Scanner("# A comment?");
    List<Token> tokens = scanner.scanTokens();
    String stdErr = "[line 1] Error: Unexpected character\n[line 1] Error: Unexpected character\n";

    assertEquals(tokens.size(), 3);

    assertEquals(tokens.get(0), new Token(TokenType.IDENTIFIER, "A", null, 1));
    assertEquals(tokens.get(1), new Token(TokenType.IDENTIFIER, "comment", null, 1));
    assertEquals(tokens.get(2), new Token(TokenType.EOF, "", null, 1));

    assertEquals(this.errContent.toString(), stdErr);
  }

  @Test
  @DisplayName("should emit a 'break' token")
  void breakKeword() {
    Scanner scanner = new Scanner("break");
    Token t = new Token(TokenType.BREAK, "break", null, 1);

    assertEquals(t, scanner.scanTokens().get(0));
  }

  @Test
  @DisplayName("should emit a 'continue' token")
  void continueKeword() {
    Scanner scanner = new Scanner("continue");
    Token t = new Token(TokenType.CONTINUE, "continue", null, 1);

    assertEquals(t, scanner.scanTokens().get(0));
  }
}
