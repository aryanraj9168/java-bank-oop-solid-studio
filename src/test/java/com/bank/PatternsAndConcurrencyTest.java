package com.bank;

import static com.bank.TestSupport.assertEquals;
import static com.bank.TestSupport.assertFalse;
import static com.bank.TestSupport.assertTrue;

import com.bank.abstraction.AccountEvent;
import com.bank.abstraction.FileAccountRepository;
import com.bank.abstraction.InMemoryAccountRepository;
import com.bank.encapsulation.AccountStatus;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.CurrentAccount;
import com.bank.inheritance.FixedDepositAccount;
import com.bank.inheritance.SalaryAccount;
import com.bank.inheritance.SavingsAccount;
import com.bank.patterns.AccountEventPublisher;
import com.bank.patterns.AccountFactory;
import com.bank.patterns.CommandHistory;
import com.bank.patterns.ConcurrencyShowcase;
import com.bank.patterns.CurrencyConverter;
import com.bank.patterns.DepositCommand;
import com.bank.patterns.FraudMonitorListener;
import com.bank.patterns.PinAuthenticator;
import com.bank.patterns.TransferCommand;
import com.bank.patterns.WithdrawCommand;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit &amp; stress tests for Module 7: Factory, Command Undo/Redo, Observer Fraud Monitor,
 * Multi-Currency, SHA-256 PIN Lockout, Persistent Transaction Ledgers, and Concurrency.
 */
public final class PatternsAndConcurrencyTest {

    public static void run(TestSupport runner) {
        System.out.println("\n[Suite] PatternsAndConcurrencyTest");

        runner.runTest("AccountFactory creates all 4 concrete account subtypes", () -> {
            assertTrue(
                    AccountFactory.create(AccountFactory.AccountType.SAVINGS, "F1", "A", "a@b.com", Money.usd(500))
                            instanceof SavingsAccount,
                    "Creates SavingsAccount");
            assertTrue(
                    AccountFactory.create(AccountFactory.AccountType.CURRENT, "F2", "B", "b@b.com", Money.usd(500))
                            instanceof CurrentAccount,
                    "Creates CurrentAccount");
            assertTrue(
                    AccountFactory.create(AccountFactory.AccountType.SALARY, "F3", "C", "c@b.com", Money.usd(500))
                            instanceof SalaryAccount,
                    "Creates SalaryAccount");
            assertTrue(
                    AccountFactory.create(AccountFactory.AccountType.FIXED_DEPOSIT, "F4", "D", "d@b.com", Money.usd(500), 24)
                            instanceof FixedDepositAccount,
                    "Creates FixedDepositAccount");
        });

        runner.runTest("CommandHistory supports auditable Undo and Redo across Deposit, Withdraw, Transfer", () -> {
            InMemoryAccountRepository repo = new InMemoryAccountRepository();
            Account a = AccountFactory.create(AccountFactory.AccountType.SAVINGS, "U1", "Alice", "a@b.com", Money.usd(1000));
            Account b = AccountFactory.create(AccountFactory.AccountType.CURRENT, "U2", "Bob", "b@b.com", Money.usd(500));
            repo.save(a);
            repo.save(b);

            CommandHistory history = new CommandHistory();
            history.execute(new DepositCommand(repo, "U1", Money.usd(200), "Bonus"));
            assertEquals(Money.usd(1200), a.getBalance(), "After deposit");

            history.execute(new WithdrawCommand(repo, "U1", Money.usd(100), "Bills"));
            assertEquals(Money.usd(1100), a.getBalance(), "After withdraw");

            history.execute(new TransferCommand(repo, "U1", "U2", Money.usd(300), "Rent"));
            assertEquals(Money.usd(800), a.getBalance(), "After transfer source");
            assertEquals(Money.usd(800), b.getBalance(), "After transfer target");

            history.undo();
            assertEquals(Money.usd(1100), a.getBalance(), "Undo transfer restores source");
            assertEquals(Money.usd(500), b.getBalance(), "Undo transfer restores target");

            history.redo();
            assertEquals(Money.usd(800), a.getBalance(), "Redo transfer re-applies source");
            assertEquals(Money.usd(800), b.getBalance(), "Redo transfer re-applies target");
            assertTrue(a.getTransactions().size() >= 5, "Immutable ledger preserves reversals");
        });

        runner.runTest("Observer AccountEventPublisher + FraudMonitorListener flags >= $2,000 events", () -> {
            AccountEventPublisher bus = new AccountEventPublisher();
            List<String> captured = new ArrayList<>();
            FraudMonitorListener monitor = new FraudMonitorListener(Money.usd(2000.00), captured::add);
            bus.subscribe(monitor);

            bus.publish(new AccountEvent.DepositEvent("S1", Money.usd(5000), Instant.now()));
            bus.publish(new AccountEvent.WithdrawalEvent("S1", Money.usd(500), Instant.now()));
            assertEquals(0, captured.size(), "Deposits and small withdrawals do not trigger fraud alerts");

            bus.publish(new AccountEvent.WithdrawalEvent("S1", Money.usd(2500), Instant.now()));
            bus.publish(new AccountEvent.TransferEvent("S1", "S2", Money.usd(3000), Instant.now()));
            assertEquals(2, captured.size(), "High-value withdrawal & transfer flagged");
        });

        runner.runTest("CurrencyConverter converts accurately with BigDecimal", () -> {
            Money usd = Money.usd(100.00);
            assertEquals(Money.of(java.math.BigDecimal.valueOf(92.00), "EUR"), CurrencyConverter.convert(usd, "EUR"), "USD->EUR");
            assertEquals(Money.of(java.math.BigDecimal.valueOf(8350.00), "INR"), CurrencyConverter.convert(usd, "INR"), "USD->INR");
            assertEquals(usd, CurrencyConverter.convert(usd, "USD"), "Same currency identity");
        });

        runner.runTest("PinAuthenticator verifies SHA-256 PIN and freezes account on 3rd failure", () -> {
            Account acc = AccountFactory.create(AccountFactory.AccountType.SAVINGS, "PIN-1", "Alice", "a@b.com", Money.usd(500));
            PinAuthenticator auth = new PinAuthenticator();
            auth.setPin("PIN-1", "9876");

            assertTrue(auth.verify(acc, "9876"), "Correct PIN accepted");
            assertFalse(auth.verify(acc, "0000"), "Wrong PIN #1");
            assertEquals(AccountStatus.ACTIVE, acc.getStatus(), "Still active after 1 failure");
            assertFalse(auth.verify(acc, "1111"), "Wrong PIN #2");
            assertFalse(auth.verify(acc, "2222"), "Wrong PIN #3");
            assertEquals(AccountStatus.FROZEN, acc.getStatus(), "Auto-frozen after 3 failed PIN attempts");
        });

        runner.runTest("FileAccountRepository persists and restores full Transaction ledgers", () -> {
            Path tempDir = null;
            try {
                tempDir = Files.createTempDirectory("bank-ledger-test-");
                Path csv = tempDir.resolve("accounts.csv");
                FileAccountRepository repo = new FileAccountRepository(csv);

                SavingsAccount sav = new SavingsAccount("LDG-1", "Alice", "alice@bank.com", Money.usd(1000));
                sav.deposit(Money.usd(250), "Salary bonus");
                sav.withdraw(Money.usd(100), "Utilities");
                repo.save(sav);

                Account reloaded = repo.findById("LDG-1").orElseThrow();
                assertEquals(Money.usd(1150), reloaded.getBalance(), "Reloaded balance matches");
                assertEquals(2, reloaded.getTransactions().size(), "Both ledger entries survived CSV round-trip");
                assertEquals("Salary bonus", reloaded.getTransactions().get(0).description(), "First txn description");
                assertEquals("Utilities", reloaded.getTransactions().get(1).description(), "Second txn description");
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                if (tempDir != null) {
                    try {
                        Files.deleteIfExists(tempDir.resolve("accounts.csv"));
                        Files.deleteIfExists(tempDir.resolve("accounts-transactions.csv"));
                        Files.deleteIfExists(tempDir);
                    } catch (IOException ignored) {
                        // Best-effort cleanup
                    }
                }
            }
        });

        runner.runTest("ConcurrencyShowcase completes 500 bidirectional concurrent transfers deadlock-free", () -> {
            ConcurrencyShowcase.ConcurrencyReport report =
                    new ConcurrencyShowcase().runBidirectionalStressTest(250);
            assertEquals(500, report.totalTransfersExecuted(), "All 500 transfers executed");
            assertTrue(report.conservedExactTotal(), "Combined balance conserved exactly across 4 threads");
            assertEquals(Money.usd(10000.00), report.finalTotal(), "Exact total $10,000.00 preserved");
        });
    }
}
