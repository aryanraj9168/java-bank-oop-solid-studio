package com.bank.solid.dip;

import com.bank.abstraction.InMemoryAccountRepository;
import com.bank.inheritance.Account;
import java.util.ArrayList;
import java.util.List;

/**
 * BEFORE (DIP Violation): High-level bank logic instantiates a concrete
 * {@link InMemoryAccountRepository} directly—impossible to swap storage without modifying this class.
 */
public class BankBeforeDIP {

    private final InMemoryAccountRepository accountRepository = new InMemoryAccountRepository();

    public void openAccount(Account account) {
        accountRepository.save(account);
    }

    public List<Account> listAccounts() {
        return new ArrayList<>(accountRepository.findAll());
    }
}
