package com.bank.abstraction;

import com.bank.encapsulation.Money;

/**
 * Capability interface for accounts that can transfer funds to another {@link Depositable} target.
 */
public interface Transferable {

    void transferTo(Depositable target, Money amount, String note);

    /** Default overload providing a standard transfer note. */
    default void transferTo(Depositable target, Money amount) {
        transferTo(target, amount, "Funds transfer");
    }
}
