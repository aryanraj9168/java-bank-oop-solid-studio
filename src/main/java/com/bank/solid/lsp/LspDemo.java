package com.bank.solid.lsp;

import com.bank.abstraction.Withdrawable;
import com.bank.encapsulation.Money;
import com.bank.inheritance.CurrentAccount;
import com.bank.inheritance.FixedDepositAccount;
import com.bank.inheritance.SavingsAccount;
import com.bank.inheritance.WithdrawableAccount;
import java.util.List;

/**
 * Demonstrates Liskov Substitution Principle (LSP): Before vs. After (Geometry + Banking).
 */
public class LspDemo {

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        System.out.println("\n--- [L] Liskov Substitution Principle (LSP) ---");

        // 1. Geometry Before vs. After
        Rectangle brokenRect = new Square();
        brokenRect.setWidth(10);
        brokenRect.setHeight(20);
        System.out.println("BEFORE (Mutable Square extends Rectangle):");
        System.out.println("  Expected area (10 x 20) = 200 | Actual area = " + brokenRect.getArea()
                + " (BROKEN CONTRACT!)");

        List<Shape> shapes = List.of(new ImmutableRectangle(10, 20), new ImmutableSquare(10));
        System.out.println("AFTER (Immutable Shape interface):");
        System.out.println("  ImmutableRectangle(10, 20) area = " + shapes.get(0).getArea()
                + " | ImmutableSquare(10) area = " + shapes.get(1).getArea());

        // 2. Banking Before vs. After
        System.out.println("\nBEFORE (BrokenFixedDepositAccount throws on Withdrawable.withdraw()):");
        List<Withdrawable> brokenList = List.of(
                new SavingsAccount("SAV-L1", "Alice", "alice@bank.com", Money.usd(1000.00)),
                new BrokenFixedDepositAccount("FD-BAD", Money.usd(5000.00)));
        for (Withdrawable w : brokenList) {
            try {
                w.withdraw(Money.usd(100.00));
                System.out.println("  Withdrew $100.00 cleanly from " + w.getClass().getSimpleName());
            } catch (UnsupportedOperationException e) {
                System.out.println("  LSP Crash on " + w.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }

        System.out.println("AFTER (Only WithdrawableAccount subtypes enter List<WithdrawableAccount>):");
        List<WithdrawableAccount> safeAccounts = List.of(
                new SavingsAccount("SAV-L2", "Alice", "alice@bank.com", Money.usd(1000.00)),
                new CurrentAccount("CUR-L2", "Carol", "carol@bank.com", Money.usd(2000.00)));
        for (WithdrawableAccount acc : safeAccounts) {
            acc.withdraw(Money.usd(100.00));
            System.out.println("  " + acc.getAccountId() + " new balance: " + acc.getBalance());
        }
        FixedDepositAccount fixedDeposit =
                new FixedDepositAccount("FD-SAFE", "Bob", "bob@bank.com", Money.usd(5000.00), 12);
        System.out.println("  " + fixedDeposit.getAccountId()
                + " extends Account directly (never assignable to Withdrawable) -> Balance safely locked: "
                + fixedDeposit.getBalance());
    }
}
