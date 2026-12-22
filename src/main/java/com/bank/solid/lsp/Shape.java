package com.bank.solid.lsp;

/**
 * AFTER (LSP Compliant): Shared geometric abstraction without contradictory mutable setters.
 */
public interface Shape {

    int getArea();
}
