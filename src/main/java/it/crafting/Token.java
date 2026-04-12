package it.crafting;

public class Token {
  final TokenType type;
  final String lexem;
  final Object literal;
  final int line;

  public Token(TokenType type, String lexem, Object literal, int line) {
    this.type = type;
    this.lexem = lexem;
    this.literal = literal;
    this.line = line;
  }

  public String toString() {
    return "Token[type=" + this.type
        + ", lexem='" + this.lexem
        + "', literal=" + this.literal
        + "]";
  }
}
