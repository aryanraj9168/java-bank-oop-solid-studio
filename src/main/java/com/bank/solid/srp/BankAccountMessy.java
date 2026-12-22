package com.bank.solid.srp;

import java.time.LocalDateTime;

/**
 * BEFORE (SRP Violation): A monolithic "god class" with four distinct reasons to change:
 * <ol>
 *   <li>Account business rules &amp; balance validation</li>
 *   <li>Database persistence ({@code saveToDatabase})</li>
 *   <li>Email notifications &amp; inline logging ({@code sendEmail})</li>
 *   <li>Statement formatting ({@code printStatement})</li>
 * </ol>
 */
public class BankAccountMessy {

    private final String accountId;
    private final String ownerEmail;
    private double balance;

    public BankAccountMessy(String accountId, String ownerEmail, double balance) {
        this.accountId = accountId;
        this.ownerEmail = ownerEmail;
        this.balance = balance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        balance += amount;
        saveToDatabase();
        sendEmail("Deposit of $" + amount + " received. New balance: $" + balance);
        System.out.println("  [LOG] Deposit processed for " + accountId);
    }

    public void withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (amount > balance) {
            throw new IllegalStateException("Insufficient funds");
        }
        balance -= amount;
        saveToDatabase();
        sendEmail("Withdrawal of $" + amount + " processed. New balance: $" + balance);
        System.out.println("  [LOG] Withdrawal processed for " + accountId);
    }

    private void saveToDatabase() {
        System.out.println("  [MESSY-DB] Saving account " + accountId + " to database");
    }

    private void sendEmail(String message) {
        System.out.println("  [MESSY-EMAIL] " + message + " (to " + ownerEmail + ")");
    }

    public String printStatement() {
        return "=== Statement for " + accountId + " ===\n"
                + "Owner email: " + ownerEmail + "\n"
                + "Balance: $" + balance + "\n"
                + "Generated at: " + LocalDateTime.now() + "\n";
    }

    public double getBalance() {
        return balance;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }
}
