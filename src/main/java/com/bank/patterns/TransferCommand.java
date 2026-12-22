package com.bank.patterns;

import com.bank.abstraction.AccountRepository;
import com.bank.encapsulation.AccountNotFoundException;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.WithdrawableAccount;
import java.util.Objects;

/**
 * Reversible account-to-account transfer command recording paired reversal entries on {@link #undo()}.
 */
public final class TransferCommand implements BankCommand {

    private final AccountRepository repository;
    private final String fromAccountId;
    private final String toAccountId;
    private final Money amount;
    private final String note;

    public TransferCommand(
            AccountRepository repository,
            String fromAccountId,
            String toAccountId,
            Money amount,
            String note) {
        this.repository = Objects.requireNonNull(repository, "Repository must not be null");
        this.fromAccountId = Objects.requireNonNull(fromAccountId, "Source account ID must not be null");
        this.toAccountId = Objects.requireNonNull(toAccountId, "Target account ID must not be null");
        this.amount = Objects.requireNonNull(amount, "Amount must not be null");
        this.note = (note == null || note.isBlank()) ? "Transfer" : note;
    }

    @Override
    public void execute() {
        Account source = repository
                .findById(fromAccountId)
                .orElseThrow(() -> new AccountNotFoundException(fromAccountId));
        Account target = repository
                .findById(toAccountId)
                .orElseThrow(() -> new AccountNotFoundException(toAccountId));
        if (!(source instanceof WithdrawableAccount withdrawable)) {
            throw new IllegalStateException(
                    source.getAccountType() + " account " + fromAccountId + " cannot initiate transfers");
        }
        withdrawable.transferTo(target, amount, note);
        repository.save(source);
        repository.save(target);
    }

    @Override
    public void undo() {
        Account source = repository
                .findById(fromAccountId)
                .orElseThrow(() -> new AccountNotFoundException(fromAccountId));
        Account target = repository
                .findById(toAccountId)
                .orElseThrow(() -> new AccountNotFoundException(toAccountId));
        target.reverseCredit(amount, "Undo transfer from " + fromAccountId);
        source.reverseDebit(amount, "Undo transfer to " + toAccountId);
        repository.save(source);
        repository.save(target);
    }

    @Override
    public String getDescription() {
        return "Transfer " + amount + " (" + fromAccountId + " -> " + toAccountId + ")";
    }
}
