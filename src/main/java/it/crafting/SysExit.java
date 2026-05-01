package it.crafting;

public enum SysExit {
  USAGE_ERROR(64),
  DATA_ERROR(65),
  INTERNAL_ERROR(70);

  private final int exitCode;

  SysExit(int exitCode) {
    this.exitCode = exitCode;
  }

  public int exitCode() {
    return this.exitCode;
  }
}
