package com.bank.abstraction;

import com.bank.encapsulation.AccountStatus;
import com.bank.encapsulation.Money;
import java.time.Instant;
import java.util.List;

/**
 * Runnable showcase for Module 2: Abstraction (Interfaces, Default/Static Methods,
 * Functional Interfaces, Sealed Hierarchies, Pattern Matching, and Static Nested Builders).
 */
public class AbstractionDemo {

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        System.out.println("\n============================================================");
        System.out.println("  MODULE 2: ABSTRACTION, INTERFACES & MODERN JAVA 21 OOP");
        System.out.println("============================================================");

        // 1. @FunctionalInterface with lambda and static factory
        InterestPolicy lambdaPromo = balance -> balance.multiply(0.065);
        InterestPolicy fixedBonus = InterestPolicy.fixedRate("Loyalty Bonus", 0.045);

        System.out.println("1) @FunctionalInterface (Lambda + Static Factory):");
        System.out.println("   Lambda 6.5% on $2,000.00 -> " + lambdaPromo.calculate(Money.usd(2000.00)));
        System.out.println(
                "   " + fixedBonus.describe() + " on $2,000.00 -> " + fixedBonus.calculate(Money.usd(2000.00)));

        // 2. Interface default and static methods
        System.out.println("\n2) Interface Default & Static Methods (NotificationService):");
        NotificationService email = new EmailNotificationService();
        NotificationService sms = new SmsNotificationService();
        email.sendFormattedAlert("alice.johnson@bank.com", "Deposit", "Credited $400.00");
        sms.sendFormattedAlert("bob@bank.com", "Security", "Login detected from ATM #4");

        // 3. Sealed interface + Record subtypes + Exhaustive pattern matching
        System.out.println("\n3) Sealed Interface & Exhaustive Pattern Matching (AccountEvent):");
        List<AccountEvent> events = List.of(
                new AccountEvent.DepositEvent("SAV-001", Money.usd(500.00), Instant.now()),
                new AccountEvent.WithdrawalEvent("CUR-001", Money.usd(120.00), Instant.now()),
                new AccountEvent.TransferEvent("SAV-001", "SAL-001", Money.usd(250.00), Instant.now()),
                new AccountEvent.InterestEvent("FD-001", Money.usd(350.00), "Fixed Deposit 7.0%", Instant.now()));
        for (AccountEvent event : events) {
            System.out.println("   " + AccountEvent.describe(event));
        }

        // 4. Static nested Builder class
        System.out.println("\n4) Static Nested Builder Class (StatementFormatter.Builder):");
        String statement = StatementFormatter.builder("SAV-001", "SAVINGS")
                .ownerName("Alice Johnson")
                .ownerEmail("alice.johnson@bank.com")
                .status(AccountStatus.ACTIVE)
                .balance(Money.usd(1450.00))
                .footerNote("Thank you for banking with Bank.")
                .build()
                .format();
        System.out.println(statement);
    }
}
