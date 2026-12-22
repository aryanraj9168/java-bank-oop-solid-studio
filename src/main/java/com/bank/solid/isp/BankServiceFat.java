package com.bank.solid.isp;

/**
 * BEFORE (ISP Violation): A "fat" interface forcing clients like ATMs to implement
 * methods they do not support.
 */
public interface BankServiceFat {

    void deposit(double amount);

    void withdraw(double amount);

    void transfer(double amount, String targetAccountId);

    String printStatement();

    void applyForLoan(double amount);
}
