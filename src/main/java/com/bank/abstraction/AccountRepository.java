package com.bank.abstraction;

import com.bank.inheritance.Account;
import java.util.List;
import java.util.Optional;

/**
 * Persistence abstraction (Repository pattern) decoupled from any concrete storage engine.
 */
public interface AccountRepository {

    void save(Account account);

    Optional<Account> findById(String accountId);

    List<Account> findAll();

    boolean deleteById(String accountId);
}
