package com.bank.patterns;

import com.bank.abstraction.AccountEvent;
import com.bank.abstraction.InMemoryAccountRepository;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import java.time.Instant;

/**
 * Runnable showcase for Module 7: GoF Design Patterns (Factory, Command Undo/Redo, Observer),
 * Multi-Currency Conversion, SHA-256 PIN Security, and Deadlock-Free Concurrency.
 */
public final class PatternsDemo {

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        System.out.println("\n============================================================");
        System.out.println("  MODULE 7: DESIGN PATTERNS, SECURITY & CONCURRENCY");
        System.out.println("============================================================");

        // 1. Factory Pattern
        Account sav = AccountFactory.create(
                AccountFactory.AccountType.SAVINGS, "FAC-001", "Alice", "alice@bank.com", Money.usd(1000.00));
        Account cur = AccountFactory.create(
                AccountFactory.AccountType.CURRENT, "FAC-002", "Bob", "bob@bank.com", Money.usd(2000.00));
        System.out.println("1) Factory Pattern (AccountFactory):");
        System.out.println("   " + sav.getSummary());
        System.out.println("   " + cur.getSummary());

        // 2. Command Pattern (Execute -> Undo -> Redo)
        InMemoryAccountRepository repo = new InMemoryAccountRepository();
        repo.save(sav);
        repo.save(cur);
        CommandHistory history = new CommandHistory();

        System.out.println("\n2) Command Pattern (Auditable Undo / Redo):");
        history.execute(new TransferCommand(repo, "FAC-001", "FAC-002", Money.usd(300.00), "Rent"));
        System.out.println("   After Transfer $300 -> FAC-001: " + sav.getBalance() + " | FAC-002: " + cur.getBalance());
        history.undo();
        System.out.println("   After UNDO          -> FAC-001: " + sav.getBalance() + " | FAC-002: " + cur.getBalance());
        history.redo();
        System.out.println("   After REDO          -> FAC-001: " + sav.getBalance() + " | FAC-002: " + cur.getBalance());

        // 3. Observer Pattern (Event Bus + Fraud Monitor)
        System.out.println("\n3) Observer Pattern (AccountEventPublisher + FraudMonitorListener):");
        AccountEventPublisher bus = new AccountEventPublisher();
        FraudMonitorListener fraudMonitor = new FraudMonitorListener(
                Money.usd(2000.00), msg -> System.out.println("   [FRAUD-MONITOR] " + msg));
        bus.subscribe(fraudMonitor);
        bus.publish(new AccountEvent.WithdrawalEvent("FAC-002", Money.usd(2500.00), Instant.now()));

        // 4. Multi-Currency Conversion
        System.out.println("\n4) Multi-Currency Conversion (BigDecimal):");
        Money usd = Money.usd(1000.00);
        System.out.println("   " + usd + " -> " + CurrencyConverter.convert(usd, "EUR")
                + " | " + CurrencyConverter.convert(usd, "GBP")
                + " | " + CurrencyConverter.convert(usd, "INR"));

        // 5. SHA-256 PIN Auth + 3-Strike Auto-Freeze
        System.out.println("\n5) SHA-256 Salted PIN Auth (3-Strike Lockout):");
        PinAuthenticator auth = new PinAuthenticator();
        auth.setPin("FAC-001", "4321");
        System.out.println("   Verify correct PIN '4321' -> " + auth.verify(sav, "4321"));

        // 6. Deadlock-Free Concurrency Stress Test
        System.out.println("\n6) Deadlock-Free Concurrent Transfers (Ordered ReentrantLocks):");
        ConcurrencyShowcase.ConcurrencyReport report = new ConcurrencyShowcase().runBidirectionalStressTest(250);
        System.out.println("   Executed " + report.totalTransfersExecuted()
                + " bidirectional transfers in " + report.elapsedMillis() + " ms");
        System.out.println("   Initial Total: " + report.initialTotal()
                + " | Final Total: " + report.finalTotal()
                + " | Conserved: " + report.conservedExactTotal());
    }
}
