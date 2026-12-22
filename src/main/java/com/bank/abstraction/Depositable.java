package com.bank.abstraction;

import com.bank.encapsulation.Money;

/**
 * Capability interface for any entity that accepts monetary deposits.
 */
public interface Depositable {

    void deposit(Money amount);
}
