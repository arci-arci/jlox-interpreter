package it.crafting;

public class Token {
  final TokenType type;
  final String lexeme;
  final Object literal;
  final int line;

  public Token(TokenType type, String lexeme, Object literal, int line) {
    this.type = type;
    this.lexeme = lexeme;
    this.literal = literal;
    this.line = line;
  }

  @Override
  public String toString() {
    return "Token[type=" + this.type
        + ", lexeme='" + this.lexeme
        + "', literal=" + this.literal
        + ", line=" + this.line
        + "]";
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null)
      return false;
    if (getClass() != obj.getClass())
      return false;
    Token other = (Token) obj;
    if (type != other.type)
      return false;
    if (lexeme == null) {
      if (other.lexeme != null)
        return false;
    } else if (!lexeme.equals(other.lexeme))
      return false;
    if (literal == null) {
      if (other.literal != null)
        return false;
    } else if (!literal.equals(other.literal))
      return false;
    if (line != other.line)
      return false;
    return true;
  }

}
