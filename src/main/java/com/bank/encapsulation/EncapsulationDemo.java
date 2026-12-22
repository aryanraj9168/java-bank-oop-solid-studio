package com.bank.encapsulation;

import java.util.List;

/**
 * Runnable showcase for Module 1: Encapsulation, Immutability, Enums, Records, and Custom Exceptions.
 */
public class EncapsulationDemo {

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        System.out.println("\n============================================================");
        System.out.println("  MODULE 1: ENCAPSULATION, IMMUTABILITY & DOMAIN INVARIANTS");
        System.out.println("============================================================");

        // 1. Immutable Money value object (BigDecimal precision vs double)
        double rawSum = 0.1 + 0.2;
        Money preciseSum = Money.usd("0.10").add(Money.usd("0.20"));
        System.out.println("1) Money Value Object Precision:");
        System.out.println("   double 0.1 + 0.2      = " + rawSum);
        System.out.println("   Money $0.10 + $0.20   = " + preciseSum);

        // 2. Validated state changes
        EncapsulatedAccount account =
                new EncapsulatedAccount("ENC-1001", "alice@bank.com", Money.usd(500.00));
        account.deposit(Money.usd(250.50));
        account.withdraw(Money.usd(100.25));
        System.out.println("\n2) Validated Operations:");
        System.out.println("   " + account);

        // 3. Domain exception hierarchy catches invalid mutations
        System.out.println("\n3) Invariant Protection via Custom Exceptions:");
        try {
            account.deposit(Money.usd(-50.00));
        } catch (BankException e) {
            System.out.println("   Caught [" + e.getErrorCode() + "]: " + e.getMessage());
        }

        try {
            account.withdraw(Money.usd(5000.00));
        } catch (InsufficientFundsException e) {
            System.out.println("   Caught [" + e.getErrorCode() + "]: " + e.getMessage());
        }

        // 4. Rich Enum state transitions
        account.freeze();
        System.out.println("\n4) Rich Enum State Guard (AccountStatus.FROZEN):");
        try {
            account.withdraw(Money.usd(10.00));
        } catch (AccountStateException e) {
            System.out.println("   Caught [" + e.getErrorCode() + "]: " + e.getMessage());
        }
        account.activate();

        // 5. Defensive copy prevents external tampering with internal transaction list
        System.out.println("\n5) Defensive Copy on Ledger (List.copyOf):");
        List<Transaction> ledgerView = account.getTransactions();
        try {
            ledgerView.clear();
        } catch (UnsupportedOperationException e) {
            System.out.println("   External clear() blocked -> UnsupportedOperationException");
        }
        System.out.println("   Ledger still intact (" + account.getTransactions().size() + " entries):");
        for (Transaction txn : account.getTransactions()) {
            System.out.println("     " + txn.formatLine());
        }
    }
}
