package com.bank;

import static com.bank.TestSupport.assertEquals;
import static com.bank.TestSupport.assertFalse;
import static com.bank.TestSupport.assertThrows;
import static com.bank.TestSupport.assertTrue;

import com.bank.abstraction.LoanEligible;
import com.bank.abstraction.Withdrawable;
import com.bank.encapsulation.AccountStateException;
import com.bank.encapsulation.AccountStatus;
import com.bank.encapsulation.InsufficientFundsException;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.CurrentAccount;
import com.bank.inheritance.FixedDepositAccount;
import com.bank.inheritance.SalaryAccount;
import com.bank.inheritance.SavingsAccount;
import com.bank.polymorphism.BankingOperations;
import java.time.LocalDate;
import java.util.List;

/**
 * Unit tests for Modules 3 &amp; 4: Inheritance, Template Methods, Overloading, and Runtime Dispatch.
 */
public final class InheritanceAndPolymorphismTest {

    public static void run(TestSupport runner) {
        System.out.println("\n[Suite] InheritanceAndPolymorphismTest");

        runner.runTest("SavingsAccount enforces $100 minimum balance floor", () -> {
            SavingsAccount sav = new SavingsAccount("S-10", "Alice", "a@b.com", Money.usd(250.00));
            sav.withdraw(Money.usd(150.00));
            assertEquals(Money.usd(100.00), sav.getBalance(), "Can withdraw down to minimum balance");
            assertThrows(
                    InsufficientFundsException.class,
                    () -> sav.withdraw(Money.usd(1.00)),
                    "Cannot breach minimum balance");
        });

        runner.runTest("CurrentAccount supports overdraft and waives fee at $2500+", () -> {
            CurrentAccount cur = new CurrentAccount("C-10", "Bob", "b@b.com", Money.usd(200.00));
            cur.withdraw(Money.usd(500.00));
            assertEquals(Money.usd(-300.00), cur.getBalance(), "Overdraft allows negative balance");
            assertEquals(Money.usd(10.00), cur.calculateFee(), "Maintenance fee applies below $2500");

            assertThrows(
                    InsufficientFundsException.class,
                    () -> cur.withdraw(Money.usd(201.00)),
                    "Cannot exceed $500 overdraft limit");

            cur.deposit(Money.usd(3000.00));
            assertEquals(Money.ZERO, cur.calculateFee(), "Fee waived at >= $2500 balance");
        });

        runner.runTest("SalaryAccount implements LoanEligible with 5x cap", () -> {
            SalaryAccount sal = new SalaryAccount("L-10", "Carol", "c@b.com", Money.usd(2000.00));
            assertTrue(sal instanceof LoanEligible, "SalaryAccount is LoanEligible");
            assertEquals(Money.usd(10000.00), sal.getMaxLoanLimit(), "Max loan is 5x balance");
            assertTrue(sal.applyForLoan(Money.usd(5000.00)).contains("APPROVED"), "Valid loan approved");
            assertThrows(
                    InsufficientFundsException.class,
                    () -> sal.applyForLoan(Money.usd(12000.00)),
                    "Loan exceeding 5x rejected");
        });

        runner.runTest("FixedDepositAccount is not Withdrawable and enforces maturity date", () -> {
            LocalDate openDate = LocalDate.of(2026, 1, 1);
            FixedDepositAccount fd =
                    new FixedDepositAccount("FD-10", "Dave", "d@b.com", Money.usd(5000.00), 12, openDate);
            assertFalse(fd instanceof Withdrawable, "FixedDepositAccount must NOT implement Withdrawable");

            assertThrows(
                    AccountStateException.class,
                    () -> fd.withdrawAtMaturity(LocalDate.of(2026, 6, 1)),
                    "Early maturity withdrawal blocked");

            Money payout = fd.withdrawAtMaturity(LocalDate.of(2027, 1, 1));
            assertEquals(Money.usd(5000.00), payout, "Full maturity payout released");
            assertEquals(AccountStatus.CLOSED, fd.getStatus(), "Account closes after maturity payout");
        });

        runner.runTest("WithdrawableAccount.transferTo debits source and credits target ledgers", () -> {
            SavingsAccount from = new SavingsAccount("T-1", "Alice", "a@b.com", Money.usd(1000.00));
            CurrentAccount to = new CurrentAccount("T-2", "Bob", "b@b.com", Money.usd(200.00));
            from.transferTo(to, Money.usd(300.00), "Invoice #42");

            assertEquals(Money.usd(700.00), from.getBalance(), "Source debited");
            assertEquals(Money.usd(500.00), to.getBalance(), "Target credited");
            assertEquals(1, from.getTransactions().size(), "Source recorded TRANSFER_OUT");
            assertEquals(1, to.getTransactions().size(), "Target recorded TRANSFER_IN");
        });

        runner.runTest("BankingOperations compile-time overloads and runtime periodic cycle dispatch", () -> {
            SavingsAccount sav = new SavingsAccount("P-1", "Alice", "alice@b.com", Money.usd(1000.00));
            CurrentAccount cur = new CurrentAccount("P-2", "Bob", "bob@b.com", Money.usd(1000.00));
            SalaryAccount sal = new SalaryAccount("P-3", "Carol", "carol@b.com", Money.usd(1000.00));
            FixedDepositAccount fd = new FixedDepositAccount("P-4", "Alice", "alice@b.com", Money.usd(1000.00), 12);

            List<Account> all = List.of(sav, cur, sal, fd);
            assertEquals(2, BankingOperations.findAccounts(all, "alice@b.com").size(), "Find by email");
            assertEquals(1, BankingOperations.findAccounts(all, SalaryAccount.class).size(), "Find by class");

            BankingOperations.runPeriodicCycleForAll(all);
            assertEquals(Money.usd(1040.00), sav.getBalance(), "Savings +4%, $0 fee");
            assertEquals(Money.usd(1000.00), cur.getBalance(), "Current +1% ($10) - $10 fee = $1000");
            assertEquals(Money.usd(1050.00), sal.getBalance(), "Salary +5%, $0 fee");
            assertEquals(Money.usd(1070.00), fd.getBalance(), "FD +7%, $0 fee");
        });
    }
}
