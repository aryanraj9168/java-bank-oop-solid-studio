package com.bank;

import static com.bank.TestSupport.assertEquals;
import static com.bank.TestSupport.assertFalse;
import static com.bank.TestSupport.assertThrows;
import static com.bank.TestSupport.assertTrue;

import com.bank.encapsulation.AccountStateException;
import com.bank.encapsulation.AccountStatus;
import com.bank.encapsulation.EncapsulatedAccount;
import com.bank.encapsulation.InsufficientFundsException;
import com.bank.encapsulation.InvalidAmountException;
import com.bank.encapsulation.Money;
import java.math.BigDecimal;

/**
 * Unit tests for Module 1: Encapsulation, Money, Enums, Records, and Custom Exceptions.
 */
public final class EncapsulationTest {

    public static void run(TestSupport runner) {
        System.out.println("\n[Suite] EncapsulationTest");

        runner.runTest("Money avoids floating-point rounding drift", () -> {
            Money sum = Money.usd("0.10").add(Money.usd("0.20"));
            assertEquals(Money.usd("0.30"), sum, "0.10 + 0.20 should equal exactly $0.30");
            assertEquals("$0.30", sum.toString(), "Formatted USD string");
        });

        runner.runTest("Money rejects mismatched currencies", () -> {
            Money usd = Money.usd(10.00);
            Money eur = Money.of(BigDecimal.TEN, "EUR");
            assertThrows(IllegalArgumentException.class, () -> usd.add(eur), "Currency mismatch");
        });

        runner.runTest("EncapsulatedAccount validates deposits and withdrawals", () -> {
            EncapsulatedAccount acc =
                    new EncapsulatedAccount("ENC-1", "a@b.com", Money.usd(200.00));
            acc.deposit(Money.usd(50.00));
            acc.withdraw(Money.usd(75.00));
            assertEquals(Money.usd(175.00), acc.getBalance(), "Balance after deposit & withdraw");
            assertEquals(2, acc.getTransactions().size(), "Ledger records 2 transactions");

            assertThrows(InvalidAmountException.class, () -> acc.deposit(Money.ZERO), "Zero deposit");
            assertThrows(InvalidAmountException.class, () -> acc.withdraw(Money.usd(-5)), "Negative withdraw");
            assertThrows(
                    InsufficientFundsException.class,
                    () -> acc.withdraw(Money.usd(500.00)),
                    "Overdraw rejected");
        });

        runner.runTest("EncapsulatedAccount status guards freeze and close invariants", () -> {
            EncapsulatedAccount acc =
                    new EncapsulatedAccount("ENC-2", "a@b.com", Money.usd(100.00));
            acc.freeze();
            assertEquals(AccountStatus.FROZEN, acc.getStatus(), "Status should be FROZEN");
            assertFalse(acc.getStatus().allowsWithdrawals(), "Frozen blocks withdrawals");
            assertThrows(
                    AccountStateException.class,
                    () -> acc.withdraw(Money.usd(10.00)),
                    "Cannot withdraw while frozen");
            assertThrows(
                    AccountStateException.class,
                    acc::close,
                    "Cannot close with non-zero balance");

            acc.activate();
            acc.withdraw(Money.usd(100.00));
            acc.close();
            assertEquals(AccountStatus.CLOSED, acc.getStatus(), "Status should be CLOSED");
            assertThrows(
                    AccountStateException.class,
                    () -> acc.deposit(Money.usd(10.00)),
                    "Cannot deposit to closed account");
        });

        runner.runTest("EncapsulatedAccount returns defensive copy of ledger", () -> {
            EncapsulatedAccount acc =
                    new EncapsulatedAccount("ENC-3", "a@b.com", Money.usd(100.00));
            acc.deposit(Money.usd(25.00));
            assertThrows(
                    UnsupportedOperationException.class,
                    () -> acc.getTransactions().clear(),
                    "External mutation must be blocked");
            assertEquals(1, acc.getTransactions().size(), "Internal list remains intact");
        });

        runner.runTest("EncapsulatedAccount equals and hashCode rely on accountId", () -> {
            EncapsulatedAccount a1 = new EncapsulatedAccount("SAME-ID", "x@y.com", Money.usd(10));
            EncapsulatedAccount a2 = new EncapsulatedAccount("SAME-ID", "z@y.com", Money.usd(99));
            assertTrue(a1.equals(a2), "Same accountId should be equal");
            assertEquals(a1.hashCode(), a2.hashCode(), "Equal accounts must have identical hashCode");
        });
    }
}
