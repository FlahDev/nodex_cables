package com.nodex.cables.block.entity;

public enum RedstoneMode {
  ALWAYS_ACTIVE,    // Sempre ativo
  ACTIVE_WITH_SIGNAL, // Só com sinal
  ACTIVE_WITHOUT_SIGNAL, // Só sem sinal
  NEVER_ACTIVE;     // Nunca ativo

  public RedstoneMode next() {
    return values()[(this.ordinal() + 1) % values().length];
  }
}