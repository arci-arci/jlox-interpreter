package it.crafting;

import java.util.HashMap;
import java.util.Map;

public class Environment {
  private final Map<String, Object> values = new HashMap<>();

  public void define(String name, Object value) {
    this.values.put(name, value);
  }

  public Object get(Token name) {
    if (this.values.containsKey(name.lexem)) {
      return values.get(name.lexem);
    }

    throw new RuntimeError(name, "Undefined variable '" + name.lexem + "'");
  }

  public void assign(Token name, Object value) {
    if (this.values.containsKey(name.lexem)) {
      this.values.put(name.lexem, value);
      return;
    }

    throw new RuntimeError(name, "Undefined variable '" + name.lexem + "'");
  }
}
