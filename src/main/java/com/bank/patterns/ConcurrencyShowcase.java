package com.bank.patterns;

import com.bank.encapsulation.Money;
import com.bank.inheritance.SavingsAccount;
import com.bank.inheritance.WithdrawableAccount;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Demonstrates thread-safe, deadlock-free concurrent transfers using deterministic
 * lock ordering by {@code accountId} ({@link ReentrantLock}).
 */
public final class ConcurrencyShowcase {

    private final Map<String, ReentrantLock> accountLocks = new ConcurrentHashMap<>();

    public record ConcurrencyReport(
            int totalTransfersExecuted,
            Money initialTotal,
            Money finalAccountA,
            Money finalAccountB,
            Money finalTotal,
            long elapsedMillis,
            boolean conservedExactTotal) {}

    /**
     * Transfers funds between two accounts while preventing AB-BA deadlocks by always
     * acquiring locks in ascending {@code accountId} lexicographical order.
     */
    public void safeTransfer(WithdrawableAccount from, WithdrawableAccount to, Money amount, String note) {
        Objects.requireNonNull(from, "Source account must not be null");
        Objects.requireNonNull(to, "Target account must not be null");
        if (from.getAccountId().equals(to.getAccountId())) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        String firstKey = from.getAccountId().compareTo(to.getAccountId()) < 0
                ? from.getAccountId()
                : to.getAccountId();
        String secondKey = firstKey.equals(from.getAccountId())
                ? to.getAccountId()
                : from.getAccountId();

        ReentrantLock firstLock = accountLocks.computeIfAbsent(firstKey, k -> new ReentrantLock());
        ReentrantLock secondLock = accountLocks.computeIfAbsent(secondKey, k -> new ReentrantLock());

        firstLock.lock();
        try {
            secondLock.lock();
            try {
                from.transferTo(to, amount, note);
            } finally {
                secondLock.unlock();
            }
        } finally {
            firstLock.unlock();
        }
    }

    /**
     * Runs bidirectional concurrent transfers ({@code A -> B} and {@code B -> A} simultaneously)
     * across 4 worker threads and verifies zero deadlocks and 100% balance conservation.
     */
    public ConcurrencyReport runBidirectionalStressTest(int pairsOfTransfers) {
        SavingsAccount accA = new SavingsAccount("CONC-A", "Alice", "alice@bank.com", Money.usd(5000.00), Money.ZERO);
        SavingsAccount accB = new SavingsAccount("CONC-B", "Bob", "bob@bank.com", Money.usd(5000.00), Money.ZERO);
        Money initialTotal = accA.getBalance().add(accB.getBalance());

        ExecutorService pool = Executors.newFixedThreadPool(4);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(pairsOfTransfers * 2);

        long startNanos = System.nanoTime();
        for (int i = 0; i < pairsOfTransfers; i++) {
            pool.submit(() -> {
                try {
                    startGate.await();
                    safeTransfer(accA, accB, Money.usd(10.00), "A->B concurrent");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneGate.countDown();
                }
            });
            pool.submit(() -> {
                try {
                    startGate.await();
                    safeTransfer(accB, accA, Money.usd(10.00), "B->A concurrent");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneGate.countDown();
                }
            });
        }

        startGate.countDown();
        try {
            boolean finished = doneGate.await(15, TimeUnit.SECONDS);
            if (!finished) {
                throw new IllegalStateException("Concurrent stress test timed out");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted during stress test", e);
        } finally {
            pool.shutdownNow();
        }

        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
        Money finalTotal = accA.getBalance().add(accB.getBalance());
        return new ConcurrencyReport(
                pairsOfTransfers * 2,
                initialTotal,
                accA.getBalance(),
                accB.getBalance(),
                finalTotal,
                elapsedMs,
                initialTotal.equals(finalTotal));
    }
}
