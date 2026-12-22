package com.bank.abstraction;

import com.bank.inheritance.Account;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Thread-safe in-memory {@link AccountRepository} preserving insertion order.
 */
public class InMemoryAccountRepository implements AccountRepository {

    private final Map<String, Account> store = new LinkedHashMap<>();

    @Override
    public synchronized void save(Account account) {
        Objects.requireNonNull(account, "Account must not be null");
        store.put(account.getAccountId(), account);
    }

    @Override
    public synchronized Optional<Account> findById(String accountId) {
        if (accountId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(store.get(accountId));
    }

    @Override
    public synchronized List<Account> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public synchronized boolean deleteById(String accountId) {
        return store.remove(accountId) != null;
    }
}
