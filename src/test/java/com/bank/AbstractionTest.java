package com.bank;

import static com.bank.TestSupport.assertEquals;
import static com.bank.TestSupport.assertTrue;

import com.bank.abstraction.AccountEvent;
import com.bank.abstraction.FileAccountRepository;
import com.bank.abstraction.InMemoryAccountRepository;
import com.bank.abstraction.InterestPolicy;
import com.bank.abstraction.NotificationService;
import com.bank.abstraction.StatementFormatter;
import com.bank.encapsulation.AccountStatus;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.CurrentAccount;
import com.bank.inheritance.FixedDepositAccount;
import com.bank.inheritance.SalaryAccount;
import com.bank.inheritance.SavingsAccount;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

/**
 * Unit &amp; integration tests for Module 2: Abstraction, Functional Interfaces, Sealed Events,
 * Builder, and Repositories.
 */
public final class AbstractionTest {

    public static void run(TestSupport runner) {
        System.out.println("\n[Suite] AbstractionTest");

        runner.runTest("InterestPolicy supports lambdas and static fixedRate factory", () -> {
            InterestPolicy lambda = bal -> bal.multiply(0.10);
            InterestPolicy fixed = InterestPolicy.fixedRate("Promo", 0.05);
            assertEquals(Money.usd(100.00), lambda.calculate(Money.usd(1000.00)), "Lambda 10%");
            assertEquals(Money.usd(50.00), fixed.calculate(Money.usd(1000.00)), "Fixed 5%");
            assertTrue(fixed.describe().contains("Promo"), "Description includes policy name");
        });

        runner.runTest("NotificationService static maskEmail protects privacy", () -> {
            assertEquals("al***@bank.com", NotificationService.maskEmail("alice@bank.com"), "Masked email");
            assertEquals("*@a.com", NotificationService.maskEmail("ab@a.com"), "Short local part masked");
        });

        runner.runTest("Sealed AccountEvent exhaustive pattern matching formats all variants", () -> {
            AccountEvent dep = new AccountEvent.DepositEvent("SAV-1", Money.usd(100), Instant.now());
            AccountEvent trf = new AccountEvent.TransferEvent("SAV-1", "CUR-1", Money.usd(50), Instant.now());
            assertTrue(AccountEvent.describe(dep).contains("$100.00"), "Deposit event formatted");
            assertTrue(AccountEvent.describe(trf).contains("CUR-1"), "Transfer event formatted");
        });

        runner.runTest("StatementFormatter.Builder produces structured statement text", () -> {
            String text = StatementFormatter.builder("SAV-9", "SAVINGS")
                    .ownerName("Alice")
                    .ownerEmail("alice@bank.com")
                    .status(AccountStatus.ACTIVE)
                    .balance(Money.usd(750.00))
                    .footerNote("Custom Footer")
                    .build()
                    .format();
            assertTrue(text.contains("SAV-9"), "Contains account ID");
            assertTrue(text.contains("$750.00"), "Contains balance");
            assertTrue(text.contains("Custom Footer"), "Contains footer note");
        });

        runner.runTest("InMemoryAccountRepository CRUD operations work", () -> {
            InMemoryAccountRepository repo = new InMemoryAccountRepository();
            SavingsAccount sav = new SavingsAccount("MEM-1", "Alice", "a@b.com", Money.usd(500));
            repo.save(sav);
            assertTrue(repo.findById("MEM-1").isPresent(), "Account found by ID");
            assertEquals(1, repo.findAll().size(), "Size is 1");
            assertTrue(repo.deleteById("MEM-1"), "Delete returns true");
            assertTrue(repo.findById("MEM-1").isEmpty(), "Account removed");
        });

        runner.runTest("FileAccountRepository persists and reconstructs polymorphic account subtypes", () -> {
            Path tempDir = null;
            try {
                tempDir = Files.createTempDirectory("bank-test-");
                Path csv = tempDir.resolve("accounts.csv");
                FileAccountRepository repo = new FileAccountRepository(csv);

                assertEquals(0, repo.findAll().size(), "Missing file returns empty list");

                repo.save(new SavingsAccount("S-1", "Alice", "a@b.com", Money.usd(1000)));
                repo.save(new CurrentAccount("C-1", "Bob", "b@b.com", Money.usd(2000)));
                repo.save(new SalaryAccount("L-1", "Carol", "c@b.com", Money.usd(3000)));
                repo.save(new FixedDepositAccount("F-1", "Dave", "d@b.com", Money.usd(5000), 12));

                List<Account> loaded = repo.findAll();
                assertEquals(4, loaded.size(), "4 accounts reloaded from CSV");
                assertTrue(repo.findById("S-1").orElseThrow() instanceof SavingsAccount, "S-1 is SavingsAccount");
                assertTrue(repo.findById("C-1").orElseThrow() instanceof CurrentAccount, "C-1 is CurrentAccount");
                assertTrue(repo.findById("L-1").orElseThrow() instanceof SalaryAccount, "L-1 is SalaryAccount");
                assertTrue(repo.findById("F-1").orElseThrow() instanceof FixedDepositAccount, "F-1 is FixedDepositAccount");
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                if (tempDir != null) {
                    try {
                        Files.deleteIfExists(tempDir.resolve("accounts.csv"));
                        Files.deleteIfExists(tempDir);
                    } catch (IOException ignored) {
                        // Cleanup best effort
                    }
                }
            }
        });
    }
}
