package com.bank.inheritance;

import com.bank.encapsulation.AccountStateException;
import com.bank.encapsulation.InsufficientFundsException;
import com.bank.encapsulation.Money;
import java.time.LocalDate;

/**
 * Runnable showcase for Module 3: Single, Multilevel &amp; Hierarchical Inheritance,
 * {@code super}, {@code protected} hooks, {@code final} Template Methods, and LSP-safe subtypes.
 */
public class InheritanceDemo {

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        System.out.println("\n============================================================");
        System.out.println("  MODULE 3: INHERITANCE, TEMPLATE METHODS & ACCESS MODIFIERS");
        System.out.println("============================================================");

        SavingsAccount savings =
                new SavingsAccount("SAV-101", "Alice", "alice@bank.com", Money.usd(500.00));
        CurrentAccount current =
                new CurrentAccount("CUR-101", "Bob", "bob@bank.com", Money.usd(300.00));
        SalaryAccount salary =
                new SalaryAccount("SAL-101", "Carol", "carol@bank.com", Money.usd(2000.00));
        FixedDepositAccount fd =
                new FixedDepositAccount(
                        "FD-101", "Dave", "dave@bank.com", Money.usd(5000.00), 12);

        System.out.println("1) Multilevel & Hierarchical Account Family:");
        System.out.println("   " + savings.getSummary());
        System.out.println("   " + current.getSummary());
        System.out.println("   " + salary.getSummary());
        System.out.println("   " + fd.getSummary());
        System.out.println("   Static counter -> Total accounts created: " + Account.getTotalAccountsCreated());

        // Savings minimum balance rule ($100 floor)
        System.out.println("\n2) Subclass-Specific Withdrawal Rules (protected/abstract hooks):");
        try {
            savings.withdraw(Money.usd(450.00));
        } catch (InsufficientFundsException e) {
            System.out.println("   Savings ($100 min balance): " + e.getMessage());
        }

        // Current account overdraft rule ($500 overdraft buffer)
        current.withdraw(Money.usd(600.00), "Vendor invoice");
        System.out.println("   Current ($500 overdraft) withdrew $600 -> New balance: " + current.getBalance());

        // Salary account LoanEligible capability
        System.out.println("   " + salary.applyForLoan(Money.usd(8000.00)));

        // FixedDepositAccount maturity protection
        System.out.println("\n3) FixedDepositAccount (Extends Account directly, NOT WithdrawableAccount):");
        try {
            fd.withdrawAtMaturity(LocalDate.now());
        } catch (AccountStateException e) {
            System.out.println("   Early maturity withdrawal blocked: " + e.getMessage());
        }
        Money maturedPayout = fd.withdrawAtMaturity(fd.getMaturityDate());
        System.out.println("   Matured payout released on " + fd.getMaturityDate() + ": " + maturedPayout
                + " (Status: " + fd.getStatus().getLabel() + ")");

        // Final Template Method applyPeriodicCycle()
        System.out.println("\n4) Final Template Method (Account.applyPeriodicCycle()):");
        savings.applyPeriodicCycle();
        current.applyPeriodicCycle();
        salary.applyPeriodicCycle();
        System.out.println("   Savings after 4% interest, $0 fee  : " + savings.getBalance());
        System.out.println("   Current after $10 maintenance fee  : " + current.getBalance());
        System.out.println("   Salary  after 5% interest, $0 fee  : " + salary.getBalance());
    }
}
