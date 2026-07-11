package it.crafting;

import java.util.List;

public class LoxFunction implements LoxCallable {
  private final String name;
  private final Expr.Function declaration;
  private final Environment closure;

  public LoxFunction(String name, Expr.Function declaration, Environment closure) {
    this.name = name;
    this.declaration = declaration;
    this.closure = closure;
  }

  @Override
  public int arity() {
    return this.declaration.params.size();
  }

  @Override
  public String toString() {
    if (this.name == null) {
      return "<fn>";
    }

    return "<fn " + this.name + ">";
  }

  @Override
  public Object call(Interpreter interpreter, List<Object> arguments) {
    Environment fnEnv = new Environment(this.closure);
    int parameterAmount = this.declaration.params.size();

    for (int i = 0; i < parameterAmount; i++) {
      Token parameter = this.declaration.params.get(i);
      fnEnv.define(parameter.lexeme, arguments.get(i));
    }

    try {
      interpreter.executeBlock(declaration.body, fnEnv);
    } catch (ReturnException returnValue) {
      return returnValue.value;
    }

    return null;
  }

}
