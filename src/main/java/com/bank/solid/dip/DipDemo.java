package com.bank.solid.dip;

import com.bank.abstraction.EmailNotificationService;
import com.bank.abstraction.FileAccountRepository;
import com.bank.abstraction.InMemoryAccountRepository;
import com.bank.abstraction.SmsNotificationService;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.CurrentAccount;
import com.bank.inheritance.SavingsAccount;
import com.bank.relationships.Bank;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Demonstrates Dependency Inversion Principle (DIP): Before vs. After.
 */
public class DipDemo {

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        System.out.println("\n--- [D] Dependency Inversion Principle (DIP) ---");
        System.out.println("BEFORE (BankBeforeDIP hardcodes InMemoryAccountRepository):");
        BankBeforeDIP rigidBank = new BankBeforeDIP();
        rigidBank.openAccount(
                new SavingsAccount("RIGID-1", "Alice", "alice@bank.com", Money.usd(500.00)));
        System.out.println("  BankBeforeDIP stored " + rigidBank.listAccounts().size()
                + " account(s) (cannot switch to File/SQL without editing class)");

        System.out.println("\nAFTER (Bank injects AccountRepository & NotificationService abstractions):");
        Bank memoryBank = new Bank(new InMemoryAccountRepository(), new EmailNotificationService());
        memoryBank.openAccount(
                new SavingsAccount("MEM-001", "Alice", "alice@bank.com", Money.usd(1000.00)));

        Path tempCsv = null;
        try {
            tempCsv = Files.createTempFile("bank-dip-demo-", ".csv");
            Bank fileBank = new Bank(new FileAccountRepository(tempCsv), new SmsNotificationService());
            fileBank.openAccount(
                    new SavingsAccount("FILE-001", "Carol", "carol@bank.com", Money.usd(3000.00)));
            fileBank.openAccount(
                    new CurrentAccount("FILE-002", "Dave", "dave@bank.com", Money.usd(1800.00)));
            System.out.println("  Reloaded polymorphic accounts from UTF-8 CSV file:");
            for (Account acc : fileBank.listAccounts()) {
                System.out.println("    " + acc.getSummary());
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to create temp file for DIP demo", e);
        } finally {
            if (tempCsv != null) {
                try {
                    Files.deleteIfExists(tempCsv);
                } catch (IOException ignored) {
                    // Best-effort cleanup of temp file
                }
            }
        }
    }
}
