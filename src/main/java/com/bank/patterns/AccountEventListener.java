package com.bank.patterns;

import com.bank.abstraction.AccountEvent;

/**
 * Observer Pattern listener subscribing to sealed {@link AccountEvent} domain broadcasts.
 */
@FunctionalInterface
public interface AccountEventListener {

    void onEvent(AccountEvent event);
}
