import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import it.crafting.Token;
import it.crafting.TokenType;

public class TokenTest {

	@Test
	@DisplayName("should emit true when passing two object with the same attributes")
	void tokensEquals() {
		Token t1 = new Token(TokenType.BANG, "!", null, 0);
		Token t2 = new Token(TokenType.BANG, "!", null, 0);

		assertEquals(t1, t2);
	}

	@Test
	@DisplayName("should emit false when some attributes are differents")
	void tokensNotEquals() {
		Token t1 = new Token(TokenType.BANG, "!", null, 0);
		Token t2 = new Token(TokenType.EQUAL, "=", null, 0);

		assertNotEquals(t1, t2);
	}

	@Test
	@DisplayName("should emits true when passed the same object")
	void sameObject() {
		Token t1 = new Token(TokenType.BANG, "!", null, 0);

		assertEquals(t1, t1);
	}

	@Test
	@DisplayName("should emits false when passed null")
	void nullObject() {
		Token t1 = new Token(TokenType.BANG, "!", null, 0);

		assertNotEquals(t1, null);
	}

	@Test
	@DisplayName("should emits false when passed an object with a different class")
	void differentClassObject() {
		Token t1 = new Token(TokenType.BANG, "!", null, 0);

		assertNotEquals(t1, new String("a string"));
	}

	@Test
	@DisplayName("should emits false when lexem values are different")
	void differentLexemes() {
		Token t1 = new Token(TokenType.EOF, null, null, 0);
		Token t2 = new Token(TokenType.EOF, "!", null, 0);

		assertFalse(t1.equals(t2));

		Token t3 = new Token(TokenType.EOF, "and", null, 0);
		assertFalse(t3.equals(t1));
	}

	@Test
	@DisplayName("should emits false when literals values are different")
	void differentLiterals() {
		Token t1 = new Token(TokenType.NUMBER, "3.10", 3.10, 0);
		Token t2 = new Token(TokenType.NUMBER, "3.10", null, 0);

		assertFalse(t1.equals(t2));

		Token t3 = new Token(TokenType.NUMBER, "3.10", null, 0);
		assertFalse(t3.equals(t1));
	}

	@Test
	@DisplayName("should emits false when tokens were found on different lines")
	void differentLines() {
		Token t1 = new Token(TokenType.NUMBER, "3.10", 3.10, 0);
		Token t2 = new Token(TokenType.NUMBER, "3.10", 3.10, 1);

		assertFalse(t1.equals(t2));
	}
}
