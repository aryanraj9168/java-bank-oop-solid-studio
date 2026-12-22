package com.bank.abstraction;

import com.bank.encapsulation.Money;

/**
 * Capability interface for any entity that supports monetary withdrawals.
 */
public interface Withdrawable {

    void withdraw(Money amount);
}
