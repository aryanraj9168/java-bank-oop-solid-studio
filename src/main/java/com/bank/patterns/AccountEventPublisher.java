package com.bank.patterns;

import com.bank.abstraction.AccountEvent;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe Observer Pattern Event Bus broadcasting {@link AccountEvent}s to decoupled subscribers
 * (e.g., fraud monitors, audit loggers, notification adapters, and GUI views).
 */
public final class AccountEventPublisher {

    private final List<AccountEventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(AccountEventListener listener) {
        Objects.requireNonNull(listener, "Listener must not be null");
        listeners.add(listener);
    }

    public void unsubscribe(AccountEventListener listener) {
        listeners.remove(listener);
    }

    public void publish(AccountEvent event) {
        Objects.requireNonNull(event, "Event must not be null");
        for (AccountEventListener listener : listeners) {
            listener.onEvent(event);
        }
    }

    public int subscriberCount() {
        return listeners.size();
    }
}
