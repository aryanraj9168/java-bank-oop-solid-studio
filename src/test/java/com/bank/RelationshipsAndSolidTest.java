package com.bank;

import static com.bank.TestSupport.assertEquals;
import static com.bank.TestSupport.assertThrows;
import static com.bank.TestSupport.assertTrue;

import com.bank.abstraction.InMemoryAccountRepository;
import com.bank.abstraction.InterestPolicy;
import com.bank.abstraction.NotificationService;
import com.bank.encapsulation.InsufficientFundsException;
import com.bank.encapsulation.InvalidAmountException;
import com.bank.encapsulation.Money;
import com.bank.inheritance.SavingsAccount;
import com.bank.relationships.ATM;
import com.bank.relationships.Address;
import com.bank.relationships.Bank;
import com.bank.relationships.Customer;
import com.bank.solid.isp.ATMBefore;
import com.bank.solid.lsp.BrokenFixedDepositAccount;
import com.bank.solid.lsp.ImmutableRectangle;
import com.bank.solid.lsp.ImmutableSquare;
import com.bank.solid.lsp.Rectangle;
import com.bank.solid.lsp.Square;
import com.bank.solid.ocp.InterestCalculatorOld;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for Modules 5 &amp; 6: Relationships (Composition/Aggregation/Association)
 * and SOLID Before/After guarantees (including DIP spy-notifier testability).
 */
public final class RelationshipsAndSolidTest {

    /** In-memory test spy proving DIP enables pure unit tests without real email/SMS calls. */
    private static final class SpyNotificationService implements NotificationService {

        private final List<String> sentMessages = new ArrayList<>();

        @Override
        public void send(String message) {
            sentMessages.add(message);
        }

        @Override
        public String getChannelName() {
            return "Spy";
        }

        public List<String> getSentMessages() {
            return sentMessages;
        }
    }

    public static void run(TestSupport runner) {
        System.out.println("\n[Suite] RelationshipsAndSolidTest");

        runner.runTest("Customer owns Address (Composition) and supports constructor chaining", () -> {
            Address addr = new Address("12 Maple St", "Boston", "02101", "USA");
            Customer c1 = new Customer("CUST-1", "Alice", "alice@b.com", addr);
            Customer c2 = new Customer("CUST-2", "Bob", "bob@b.com");
            assertEquals("Boston", c1.getAddress().getCity(), "Explicit address preserved");
            assertEquals("Austin", c2.getAddress().getCity(), "Default chained address set");
        });

        runner.runTest("ATM enforces validation and collaborates with accounts (Association)", () -> {
            ATM atm = new ATM("ATM-1", Money.usd(500.00));
            SavingsAccount sav = new SavingsAccount("ATM-S1", "Alice", "a@b.com", Money.usd(1000.00));

            atm.dispenseCashFor(sav, Money.usd(200.00));
            assertEquals(Money.usd(300.00), atm.getCashOnHand(), "ATM cash reduced");
            assertEquals(Money.usd(800.00), sav.getBalance(), "Account debited");

            atm.acceptCashFor(sav, Money.usd(100.00));
            assertEquals(Money.usd(400.00), atm.getCashOnHand(), "ATM cash increased");
            assertEquals(Money.usd(900.00), sav.getBalance(), "Account credited");

            assertThrows(InvalidAmountException.class, () -> atm.deposit(Money.usd(-10)), "Negative ATM deposit");
            assertThrows(
                    InsufficientFundsException.class,
                    () -> atm.dispenseCashFor(sav, Money.usd(600.00)),
                    "ATM out of cash");
        });

        runner.runTest("Bank DIP allows injecting SpyNotificationService and swapping InterestPolicy (OCP)", () -> {
            SpyNotificationService spy = new SpyNotificationService();
            Bank bank = new Bank(new InMemoryAccountRepository(), spy);

            SavingsAccount sav = new SavingsAccount("DIP-1", "Alice", "alice@bank.com", Money.usd(1000.00));
            bank.openAccount(sav);
            bank.deposit("DIP-1", Money.usd(500.00), "Bonus");
            Money interest = bank.applyInterest(sav, InterestPolicy.fixedRate("VIP", 0.10));

            assertEquals(Money.usd(150.00), interest, "10% VIP interest on $1500");
            assertEquals(Money.usd(1650.00), sav.getBalance(), "Final balance");
            assertEquals(3, spy.getSentMessages().size(), "3 alerts captured by spy notifier");
            assertTrue(spy.getSentMessages().get(2).contains("VIP"), "Interest alert mentions VIP policy");
        });

        runner.runTest("SOLID BEFORE smells exhibit expected violations vs AFTER fixes", () -> {
            // OCP violation: old calculator rejects SALARY
            InterestCalculatorOld oldCalc = new InterestCalculatorOld();
            assertThrows(
                    IllegalArgumentException.class,
                    () -> oldCalc.calculateInterest("SALARY", 1000.0),
                    "Old calculator rejects new SALARY type");

            // LSP violation vs fix (geometry)
            Rectangle broken = new Square();
            broken.setWidth(10);
            broken.setHeight(20);
            assertEquals(400, broken.getArea(), "Mutable Square breaks 10x20=200 expectation");
            assertEquals(200, new ImmutableRectangle(10, 20).getArea(), "ImmutableRectangle preserves 200");
            assertEquals(100, new ImmutableSquare(10).getArea(), "ImmutableSquare preserves 100");

            // LSP violation (banking)
            BrokenFixedDepositAccount badFd = new BrokenFixedDepositAccount("BAD-FD", Money.usd(5000));
            assertThrows(
                    UnsupportedOperationException.class,
                    () -> badFd.withdraw(Money.usd(100)),
                    "Broken FD throws UnsupportedOperationException");

            // ISP violation
            ATMBefore fatAtm = new ATMBefore(1000.0);
            assertThrows(
                    UnsupportedOperationException.class,
                    () -> fatAtm.applyForLoan(500.0),
                    "Fat ATM throws on unsupported applyForLoan");
        });
    }
}
