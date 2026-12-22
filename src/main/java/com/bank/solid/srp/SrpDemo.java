package com.bank.solid.srp;

import com.bank.abstraction.EmailNotificationService;
import com.bank.abstraction.InMemoryAccountRepository;
import com.bank.encapsulation.Money;
import com.bank.inheritance.SavingsAccount;

/**
 * Demonstrates Single Responsibility Principle (SRP): Before vs. After.
 */
public class SrpDemo {

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        System.out.println("\n--- [S] Single Responsibility Principle (SRP) ---");
        System.out.println("BEFORE (BankAccountMessy mixes rules + DB + email + logging + formatting):");
        BankAccountMessy messy = new BankAccountMessy("MESSY-1", "jane.doe@bank.com", 500.00);
        messy.deposit(150.00);
        messy.withdraw(75.00);

        System.out.println("\nAFTER (Four focused classes: Account + Repository + Notifier + StatementFormatter):");
        SavingsAccount clean =
                new SavingsAccount("ACC-1001", "Jane Doe", "jane.doe@bank.com", Money.usd(500.00));
        InMemoryAccountRepository repository = new InMemoryAccountRepository();
        EmailNotificationService notifier = new EmailNotificationService();

        clean.deposit(Money.usd(150.00), "Paycheck");
        repository.save(clean);
        notifier.sendFormattedAlert(clean.getOwnerEmail(), "Deposit", "New balance: " + clean.getBalance());

        clean.withdraw(Money.usd(75.00), "Groceries");
        repository.save(clean);
        notifier.sendFormattedAlert(clean.getOwnerEmail(), "Withdrawal", "New balance: " + clean.getBalance());

        System.out.println("  Account balance verified cleanly without triggering hidden side effects: "
                + clean.getBalance());
    }
}
