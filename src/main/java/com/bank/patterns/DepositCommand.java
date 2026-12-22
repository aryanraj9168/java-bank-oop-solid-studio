package com.bank.patterns;

import com.bank.abstraction.AccountRepository;
import com.bank.encapsulation.AccountNotFoundException;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import java.util.Objects;

/**
 * Reversible deposit command using auditable offsetting reversal entries on {@link #undo()}.
 */
public final class DepositCommand implements BankCommand {

    private final AccountRepository repository;
    private final String accountId;
    private final Money amount;
    private final String note;

    public DepositCommand(AccountRepository repository, String accountId, Money amount, String note) {
        this.repository = Objects.requireNonNull(repository, "Repository must not be null");
        this.accountId = Objects.requireNonNull(accountId, "Account ID must not be null");
        this.amount = Objects.requireNonNull(amount, "Amount must not be null");
        this.note = (note == null || note.isBlank()) ? "Deposit" : note;
    }

    @Override
    public void execute() {
        Account account = repository
                .findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        account.deposit(amount, note);
        repository.save(account);
    }

    @Override
    public void undo() {
        Account account = repository
                .findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        account.reverseCredit(amount, "Undo deposit: " + note);
        repository.save(account);
    }

    @Override
    public String getDescription() {
        return "Deposit " + amount + " -> " + accountId;
    }
}
