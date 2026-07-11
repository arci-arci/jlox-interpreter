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

  @Override
  public String toString() {
    return "Token[type=" + this.type
        + ", lexem='" + this.lexem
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
    if (lexem == null) {
      if (other.lexem != null)
        return false;
    } else if (!lexem.equals(other.lexem))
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
