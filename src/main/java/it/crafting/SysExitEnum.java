package it.crafting;

public enum SysExitEnum {
  UsageError(64),
  DataError(65);

  private final int exitCode;

  SysExitEnum(int exitCode) {
    this.exitCode = exitCode;
  }

  int exitCode() {
    return this.exitCode;
  }
}
