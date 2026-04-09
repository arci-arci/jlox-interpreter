package it.crafting;

public enum SysExit {
  UsageError(64),
  DataError(65);

  private final int exitCode;

  SysExit(int exitCode) {
    this.exitCode = exitCode;
  }

  int exitCode() {
    return this.exitCode;
  }
}
