package it.crafting;

import java.util.HashMap;
import java.util.Map;

public class Environment {
  private Environment enclosing;
  private final Map<String, Object> values = new HashMap<>();

  public Environment() {
    this.enclosing = null;
  }

  public Environment(Environment enclosing) {
    this.enclosing = enclosing;
  }

  public void define(String name, Object value) {
    this.values.put(name, value);
  }

  public Object get(Token name) {

    // Check current scope
    if (this.values.containsKey(name.lexem)) {
      return values.get(name.lexem);
    }

    // Travers the chain and
    // check the enclosing scope
    if (this.enclosing != null) {
      return this.enclosing.get(name);
    }

    throw new RuntimeError(name, "Undefined variable '" + name.lexem + "'");
  }

  public Object getAt(int distance, String name) {
    Environment env = this.ancestor(distance);
    return env.values.get(name);
  }

  public void assign(Token name, Object value) {

    // Check current scope
    if (this.values.containsKey(name.lexem)) {
      this.values.put(name.lexem, value);
      return;
    }

    // Travers the chain and
    // check the enclosing scope
    if (this.enclosing != null) {
      this.enclosing.assign(name, value);
      return;
    }

    throw new RuntimeError(name, "Undefined variable '" + name.lexem + "'");
  }

  public void assignAt(int distance, Token name, Object value) {
    Environment env = this.ancestor(distance);
    env.values.put(name.lexem, value);
  }

  private Environment ancestor(int distance) {
    Environment env = this;
    for (int i = 0; i < distance; i++) {
      env = env.enclosing;
    }

    return env;
  }
}
