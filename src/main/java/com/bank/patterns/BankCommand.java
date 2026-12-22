package com.bank.patterns;

/**
 * Command Pattern contract encapsulating a reversible banking action for Undo/Redo support.
 */
public interface BankCommand {

    void execute();

    void undo();

    String getDescription();
}
