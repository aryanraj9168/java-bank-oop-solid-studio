package com.bank.polymorphism;

import com.bank.abstraction.NotificationService;
import com.bank.abstraction.Withdrawable;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import java.util.List;

/**
 * Showcases both Compile-Time Polymorphism (method overloading) and
 * Runtime Polymorphism (dynamic method dispatch across inheritance &amp; interface hierarchies).
 */
public final class BankingOperations {

    private BankingOperations() {}

    // ------------------------------------------------------------------
    // COMPILE-TIME POLYMORPHISM (Method Overloading)
    // ------------------------------------------------------------------

    public static void deposit(Account account, double dollarAmount) {
        account.deposit(Money.usd(dollarAmount));
    }

    public static void deposit(Account account, Money amount) {
        account.deposit(amount);
    }

    public static void deposit(Account account, Money amount, String description) {
        account.deposit(amount, description);
    }

    public static List<Account> findAccounts(List<Account> accounts, String ownerEmail) {
        return accounts.stream()
                .filter(a -> a.getOwnerEmail().equalsIgnoreCase(ownerEmail))
                .toList();
    }

    public static List<Account> findAccounts(
            List<Account> accounts, Class<? extends Account> accountType) {
        return accounts.stream()
                .filter(accountType::isInstance)
                .toList();
    }

    public static List<Account> findAccounts(List<Account> accounts, Money minimumBalance) {
        return accounts.stream()
                .filter(a -> a.getBalance().isGreaterThanOrEqual(minimumBalance))
                .toList();
    }

    // ------------------------------------------------------------------
    // RUNTIME POLYMORPHISM (Dynamic Method Dispatch)
    // ------------------------------------------------------------------

    /** Dispatches overridden {@code calculateInterest()} / {@code calculateFee()} per concrete subtype. */
    public static void runPeriodicCycleForAll(List<Account> accounts) {
        for (Account account : accounts) {
            account.applyPeriodicCycle();
        }
    }

    /** Polymorphic interface dispatch across unrelated types (e.g., Accounts and ATMs). */
    public static void withdrawFromAll(List<Withdrawable> withdrawables, Money amount) {
        for (Withdrawable withdrawable : withdrawables) {
            withdrawable.withdraw(amount);
        }
    }

    /** Dispatches notifications dynamically across all configured channels. */
    public static void broadcast(List<NotificationService> channels, String message) {
        for (NotificationService channel : channels) {
            channel.send(message);
        }
    }
}
