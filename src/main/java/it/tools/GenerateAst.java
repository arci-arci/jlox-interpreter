package it.tools;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;
import it.crafting.SysExit;

public class GenerateAst {
  public static void main(String[] args) throws IOException {
    if (args.length != 1) {
      System.err.println("Usage: generate_ast <path/to/output/directory>");
      System.exit(SysExit.USAGE_ERROR.exitCode());
    }

    String outputDir = args[0];
    defineAst(outputDir, "Expr", Arrays.asList(
        "Assign   : Token name, Expr value",
        "Binary   : Expr left, Token operator, Expr right",
        "Call     : Expr callee, Token paren, List<Expr> arguments",
        "Grouping : Expr expression",
        "Function : List<Token> params, List<Stmt> body",
        "Literal  : Object value",
        "Logical  : Expr left, Token operator, Expr right",
        "Unary    : Token operator, Expr right",
        "Variable : Token name"));

    defineAst(outputDir, "Stmt", Arrays.asList(
        "Block        : List<Stmt> statements",
        "Break        :                      ",
        "Continue     :                      ",
        "Expression   : Expr expression",
        "Function     : Token name, Expr.Function function",
        "If           : Expr condition, Stmt thenBranch, Stmt elseBranch",
        "Print        : Expr expression",
        "Return       : Token keyword, Expr value",
        "Var          : Token name, Expr initializer",
        "While        : Expr condition, Stmt body"));
  }

  private static void defineAst(String outputDir, String baseName, List<String> types) throws IOException {
    String path = outputDir + "/" + baseName + ".java";
    PrintWriter writer = new PrintWriter(path, "UTF-8");

    writer.println("package it.crafting;");
    writer.println();
    writer.println("import java.util.List;");
    writer.println();

    // Class definition
    writer.println("public abstract class " + baseName + " {");

    // the base accept() method
    writer.println("  abstract <R> R accept(Visitor<R> visitor);");
    writer.println();

    // The base interface for the Visitor
    defineVisitor(writer, baseName, types);
    writer.println();

    // Create AST classes
    for (String type : types) {
      String[] typeData = type.split(":");
      String className = typeData[0].trim();
      String fields = typeData[1].trim();

      defineType(writer, baseName, className, fields);
    }

    writer.println("}");
    writer.close();
  }

  private static void defineType(PrintWriter writer, String baseName, String className, String fields) {
    writer.println("  public static class " + className + " extends " + baseName + " {");
    String[] fieldList;

    if (fields.isEmpty()) {
      fieldList = new String[0];
    } else {
      fieldList = fields.split(", ");
    }

    // Attributes
    for (String field : fieldList) {
      String[] fieldData = field.split(" ");
      String type = fieldData[0].trim();
      String name = fieldData[1].trim();

      writer.println("    public final " + type + " " + name + ";");
    }

    if (!fields.isEmpty()) {
      writer.println();
    }

    // Build constructor
    writer.println("    public " + className + "(" + fields + ") {");

    for (String field : fieldList) {
      String[] fieldData = field.split(" ");
      String name = fieldData[1].trim();

      writer.println("      " + "this." + name + " = " + name + ";");
    }

    writer.println("    }"); // Close constructor body

    // Visitor pattern
    writer.println();
    writer.println("    @Override");
    writer.println("    <R> R accept(Visitor<R> visitor) {");

    String visitName = "visit" + className + baseName;
    writer.println("      return visitor." + visitName + "(this);");
    writer.println("    }"); // Close visit method body

    writer.println("  }"); // Close class body

    writer.println();
  }

  private static void defineVisitor(PrintWriter writer, String baseName, List<String> fields) {
    writer.println("  interface Visitor<R> {");
    int it = 0;

    for (String type : fields) {
      String[] typeData = type.split(":");

      // type name: Binary
      String typeName = typeData[0].trim();

      // generated signature: (Binary expr)
      String signature = "(" + typeName + " " + baseName.toLowerCase() + ")";

      // generated method name: visitBinaryExpr
      String methodName = "visit" + typeName + baseName;

      writer.println("    R " + methodName + signature + ";");

      if (it != fields.size() - 1) {
        writer.println();
      }

      it += 1;
    }

    writer.println("  }");
  }
}
