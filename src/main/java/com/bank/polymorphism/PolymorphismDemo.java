package com.bank.polymorphism;

import com.bank.abstraction.EmailNotificationService;
import com.bank.abstraction.NotificationService;
import com.bank.abstraction.SmsNotificationService;
import com.bank.abstraction.Withdrawable;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.CurrentAccount;
import com.bank.inheritance.FixedDepositAccount;
import com.bank.inheritance.SalaryAccount;
import com.bank.inheritance.SavingsAccount;
import com.bank.relationships.ATM;
import java.util.List;

/**
 * Runnable showcase for Module 4: Compile-Time Polymorphism (Overloading) and
 * Runtime Polymorphism (Dynamic Dispatch via Inheritance &amp; Interfaces).
 */
public class PolymorphismDemo {

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        System.out.println("\n============================================================");
        System.out.println("  MODULE 4: POLYMORPHISM (OVERLOADING & DYNAMIC DISPATCH)");
        System.out.println("============================================================");

        SavingsAccount sav =
                new SavingsAccount("SAV-201", "Alice", "alice@bank.com", Money.usd(1000.00));
        CurrentAccount cur =
                new CurrentAccount("CUR-201", "Bob", "bob@bank.com", Money.usd(2000.00));
        SalaryAccount sal =
                new SalaryAccount("SAL-201", "Carol", "carol@bank.com", Money.usd(3000.00));
        FixedDepositAccount fd =
                new FixedDepositAccount("FD-201", "Alice", "alice@bank.com", Money.usd(5000.00), 12);

        List<Account> allAccounts = List.of(sav, cur, sal, fd);

        // 1. Compile-time polymorphism: overloaded deposit() and findAccounts()
        System.out.println("1) Compile-Time Polymorphism (Method Overloading):");
        BankingOperations.deposit(sav, 50.00);
        BankingOperations.deposit(sav, Money.usd(75.00));
        BankingOperations.deposit(sav, Money.usd(25.00), "Cashback reward");
        System.out.println("   SAV-201 balance after 3 overloaded deposit() calls: " + sav.getBalance());
        System.out.println(
                "   findAccounts(email='alice@bank.com') -> "
                        + BankingOperations.findAccounts(allAccounts, "alice@bank.com").size()
                        + " account(s)");
        System.out.println(
                "   findAccounts(type=SavingsAccount.class)    -> "
                        + BankingOperations.findAccounts(allAccounts, SavingsAccount.class).size()
                        + " account(s)");
        System.out.println(
                "   findAccounts(minBalance=$2,500.00)         -> "
                        + BankingOperations.findAccounts(allAccounts, Money.usd(2500.00)).size()
                        + " account(s)");

        // 2. Runtime polymorphism across Account hierarchy
        System.out.println("\n2) Runtime Polymorphism via Base Class Reference (List<Account>):");
        BankingOperations.runPeriodicCycleForAll(allAccounts);
        for (Account account : allAccounts) {
            System.out.println("   " + account.getSummary());
        }

        // 3. Runtime polymorphism across unrelated classes via Withdrawable interface
        System.out.println("\n3) Runtime Polymorphism via Interface (List<Withdrawable>: Accounts + ATM):");
        ATM lobbyAtm = new ATM("ATM-LOBBY-01", Money.usd(10000.00));
        List<Withdrawable> withdrawables = List.of(sav, cur, sal, lobbyAtm);
        BankingOperations.withdrawFromAll(withdrawables, Money.usd(100.00));
        System.out.println("   Withdrew $100.00 uniformly from Savings, Current, Salary, and ATM:");
        System.out.println("   SAV-201 -> " + sav.getBalance()
                + " | CUR-201 -> " + cur.getBalance()
                + " | SAL-201 -> " + sal.getBalance()
                + " | " + lobbyAtm);

        // 4. Runtime polymorphism across NotificationService strategies
        System.out.println("\n4) Runtime Polymorphism via Strategy Interface (NotificationService):");
        List<NotificationService> channels =
                List.of(new EmailNotificationService(), new SmsNotificationService());
        BankingOperations.broadcast(channels, "Monthly cycle completed for 4 Bank accounts.");
    }
}
