package com.bank.abstraction;

/**
 * Capability interface for entities capable of producing a human-readable statement.
 */
public interface StatementProvider {

    String generateStatement();
}
