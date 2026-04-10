package it.crafting;

import java.util.ArrayList;
import java.util.List;

public class Scanner {
  private final String source;
  private final List<Token> tokens = new ArrayList<>();
  private int start = 0;
  private int current = 0;
  private int line = 1;

  public Scanner(String source) {
    this.source = source;
  }

  List<Token> scanTokens() {
    while (!this.isAtEnd()) {
      this.start = this.current;
      this.scanToken();
    }

    Token eof = new Token(TokenType.EOF, "", null, this.line);
    this.tokens.add(eof);

    return this.tokens;
  }

  private void scanToken() {
    char c = this.advance();
    switch (c) {
      case '(': {
        this.addToken(TokenType.LEFT_PAREN);
        break;
      }
      case ')': {
        this.addToken(TokenType.RIGHT_PAREN);
        break;
      }
      case '{': {
        this.addToken(TokenType.LEFT_BRACE);
        break;
      }
      case '}': {
        this.addToken(TokenType.RIGHT_PAREN);
        break;
      }
      case ',': {
        this.addToken(TokenType.COMMA);
        break;
      }
      case '.': {
        this.addToken(TokenType.DOT);
        break;
      }
      case '-': {
        this.addToken(TokenType.MINUS);
        break;
      }
      case '+': {
        this.addToken(TokenType.PLUS);
        break;
      }
      case '*': {
        this.addToken(TokenType.STAR);
        break;
      }
      case ';': {
        this.addToken(TokenType.SEMICOLON);
        break;
      }
      case '!': {
        if (this.match('=')) {
          this.addToken(TokenType.BANG_EQUAL);
        } else {
          this.addToken(TokenType.BANG);
        }

        break;
      }
      case '=': {
        if (this.match('=')) {
          this.addToken(TokenType.EQUAL_EQUAL);
        } else {
          this.addToken(TokenType.EQUAL);
        }

        break;
      }
      case '<': {
        if (this.match('=')) {
          this.addToken(TokenType.LESS_EQUAL);
        } else {
          this.addToken(TokenType.LESS);
        }

        break;
      }
      case '>': {
        if (this.match('=')) {
          this.addToken(TokenType.GREATER_EQUAL);
        } else {
          this.addToken(TokenType.GREATER);
        }

        break;
      }
      case '/': {
        if (this.match('/')) {

          // One comment goes until the end of the line
          while (this.peek() != '\n' && !this.isAtEnd()) {
            this.advance();
          }

        } else {
          this.addToken(TokenType.SLASH);
        }

        break;
      }

      case ' ':
      case '\r':
      case '\t': {
        // Ignore all whitespaces
        break;
      }

      case '\n': {
        this.line += 1;
        break;
      }

      default: {
        Lox.error(this.line, "Unexpected character.");
        break;
      }
    }
  }

  private boolean match(char expected) {
    if (this.isAtEnd()) {
      return false;
    }

    if (this.source.charAt(this.current) != expected) {
      return false;
    }

    this.current += 1;
    return true;
  }

  private char advance() {
    char consumed = this.source.charAt(this.current);
    this.current += 1;

    return consumed;
  }

  private char peek() {
    if (this.isAtEnd()) {
      return '\0';
    }

    return this.source.charAt(this.current);
  }

  private void addToken(TokenType type) {
    this.addToken(type, null);
  }

  private void addToken(TokenType type, Object literal) {
    String text = this.source.substring(this.start, this.current);
    Token token = new Token(type, text, literal, this.line);
    this.tokens.add(token);
  }

  private boolean isAtEnd() {
    return this.current >= this.source.length();
  }
}
