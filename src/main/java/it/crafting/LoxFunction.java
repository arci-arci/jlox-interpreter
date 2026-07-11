package it.crafting;

import java.util.List;

public class LoxFunction implements LoxCallable {
  private final Stmt.Function declaration;
  private final Environment closure;

  public LoxFunction(Stmt.Function declaration, Environment closure) {
    this.declaration = declaration;
    this.closure = closure;
  }

  @Override
  public int arity() {
    return this.declaration.params.size();
  }

  @Override
  public String toString() {
    return "<fn " + this.declaration.name.lexem + ">";
  }

  @Override
  public Object call(Interpreter interpreter, List<Object> arguments) {
    Environment fnEnv = new Environment(this.closure);
    int parameterAmount = this.declaration.params.size();

    for (int i = 0; i < parameterAmount; i++) {
      Token parameter = this.declaration.params.get(i);
      fnEnv.define(parameter.lexem, arguments.get(i));
    }

    try {
      interpreter.executeBlock(declaration.body, fnEnv);
    } catch (ReturnException returnValue) {
      return returnValue.value;
    }

    return null;
  }

}
