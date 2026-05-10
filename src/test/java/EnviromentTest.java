import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import it.crafting.Environment;
import it.crafting.Token;
import it.crafting.TokenType;

public class EnviromentTest {

  @Test
  @DisplayName("should declear a global variable")
  public void globalVariable() {
    Environment env = new Environment();
    env.define("global", 1);

    Token variable = new Token(TokenType.IDENTIFIER, "global", 1, 1);
    Object content = env.get(variable);

    assertTrue(content instanceof Integer);
    assertTrue(Integer.compare((Integer) content, 1) == 0);
  }

  @Test
  @DisplayName("should assign a new value to a global variable")
  public void assignmentToGlobalVariable() {
    Environment env = new Environment();
    env.define("id", 100);

    Token variable = new Token(TokenType.IDENTIFIER, "id", 100, 1);
    Object content = env.get(variable);

    assertTrue(content instanceof Integer);
    assertTrue(Integer.compare((Integer) content, 100) == 0);

    env.assign(variable, "ID100");
    content = env.get(variable);
    assertTrue(content instanceof String);

    assertTrue(((String) content).equals("ID100"));
  }

  @Test
  @DisplayName("should raise an error when a global variable is not defined")
  public void globalVariableNotFound() {
    Environment env = new Environment();
    env.define("id", 100);

    assertThrows(RuntimeException.class, () -> {
      Token variable = new Token(TokenType.IDENTIFIER, "name", "Mario", 1);
      env.get(variable);
    });
  }

  @Test
  @DisplayName("should create a local variable")
  public void localVariable() {
    Environment global = new Environment();
    Environment local = new Environment(global);
    local.define("id", 100);

    Token variable = new Token(TokenType.IDENTIFIER, "id", 100, 1);
    Object content = local.get(variable);

    assertTrue(content instanceof Integer);
    assertTrue(Integer.compare((Integer) content, 100) == 0);

    assertThrows(RuntimeException.class, () -> {
      global.get(variable);
    });
  }

  @Test
  @DisplayName("should create multiple scopes")
  public void multipleScopes() {
    Environment global = new Environment();
    Token counterVar = new Token(TokenType.IDENTIFIER, "counter", 10, 1);
    global.define("counter", 10);

    Environment first = new Environment(global);
    Token idVar = new Token(TokenType.IDENTIFIER, "id", 100, 2);
    Token nameVar = new Token(TokenType.IDENTIFIER, "name", "Sam", 3);
    first.define("id", 100);
    first.define("name", "Sam");

    Environment second = new Environment(global);
    Token countryVar = new Token(TokenType.IDENTIFIER, "country", "US", 5);
    Token idVarSecond = new Token(TokenType.IDENTIFIER, "id", 200, 7);
    second.define("country", "US");
    second.define("id", 200);

    Object content = second.get(counterVar);
    assertTrue(content instanceof Integer);
    assertTrue(Integer.compare((Integer) content, 10) == 0);

    content = second.get(countryVar);
    assertTrue(content instanceof String);
    assertTrue(((String) content).equals("US"));

    content = second.get(idVarSecond);
    assertTrue(content instanceof Integer);
    assertTrue(Integer.compare((Integer) content, 200) == 0);

    content = first.get(nameVar);
    assertTrue(content instanceof String);
    assertTrue(((String) content).equals("Sam"));

    content = first.get(idVar);
    assertTrue(content instanceof Integer);
    assertTrue(Integer.compare((Integer) content, 100) == 0);

    content = first.get(counterVar);
    assertTrue(content instanceof Integer);
    assertTrue(Integer.compare((Integer) content, 10) == 0);

    content = global.get(counterVar);
    assertTrue(content instanceof Integer);
    assertTrue(Integer.compare((Integer) content, 10) == 0);
  }

  @Test
  @DisplayName("should raise an error when searching for an undefined variable from different scopes")
  public void variableNotFoundOnDifferentScope() {
    Token aVariable = new Token(TokenType.IDENTIFIER, "undefined", 100, 2);

    Environment global = new Environment();
    Environment first = new Environment(global);
    Environment second = new Environment(first);

    assertThrows(RuntimeException.class, () -> {
      second.get(aVariable);
    });

    assertThrows(RuntimeException.class, () -> {
      first.get(aVariable);
    });
  }

  @Test
  @DisplayName("should assign a value to a variable inside an inner scope")
  public void assignToAVariableFromInnerScope() {
    Environment global = new Environment();

    Environment first = new Environment(global);
    Token idVar = new Token(TokenType.IDENTIFIER, "id", 100, 2);
    first.define("id", 100);

    Environment second = new Environment(global);
    Token idVarSecond = new Token(TokenType.IDENTIFIER, "id", 200, 7);
    second.define("id", 200);

    Object content = second.get(idVarSecond);
    assertTrue(content instanceof Integer);
    assertTrue(Integer.compare((Integer) content, 200) == 0);

    second.assign(idVarSecond, 300);
    content = second.get(idVarSecond);
    assertTrue(content instanceof Integer);
    assertTrue(Integer.compare((Integer) content, 300) == 0);

    content = first.get(idVar);
    assertTrue(content instanceof Integer);
    assertTrue(Integer.compare((Integer) content, 100) == 0);
  }

  @Test
  @DisplayName("should raise an error when assign a value to an undefined variable")
  public void assignToAnUndefinedVariable() {
    Environment env = new Environment();

    assertThrows(RuntimeException.class, () -> {
      Token idVar = new Token(TokenType.IDENTIFIER, "id", 100, 2);
      env.assign(idVar, 100);
    });
  }

  @Test
  @DisplayName("should search and assign a value to a variable starting from the inner most scope")
  public void assignStartingFromInnermostScope() {
    Environment global = new Environment();
    Token counterVar = new Token(TokenType.IDENTIFIER, "counter", 10, 1);
    global.define("counter", 10);

    Environment first = new Environment(global);
    Environment second = new Environment(first);

    second.assign(counterVar, 100);
    Object content = second.get(counterVar);
    assertTrue(content instanceof Integer);
    assertTrue(Integer.compare((Integer) content, 100) == 0);
  }
}
