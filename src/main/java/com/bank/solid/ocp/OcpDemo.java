package com.bank.solid.ocp;

import com.bank.abstraction.EmailNotificationService;
import com.bank.abstraction.InMemoryAccountRepository;
import com.bank.abstraction.InterestPolicy;
import com.bank.abstraction.SmsNotificationService;
import com.bank.encapsulation.Money;
import com.bank.inheritance.CurrentAccount;
import com.bank.inheritance.SalaryAccount;
import com.bank.inheritance.SavingsAccount;
import com.bank.polymorphism.CurrentInterestPolicy;
import com.bank.polymorphism.SalaryInterestPolicy;
import com.bank.polymorphism.SavingsInterestPolicy;
import com.bank.relationships.Bank;

/**
 * Demonstrates Open/Closed Principle (OCP): Before vs. After.
 */
public class OcpDemo {

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        System.out.println("\n--- [O] Open/Closed Principle (OCP) ---");
        System.out.println("BEFORE (InterestCalculatorOld fails on new 'SALARY' type unless edited):");
        InterestCalculatorOld oldCalc = new InterestCalculatorOld();
        System.out.println("  SAVINGS on $1000 -> $" + oldCalc.calculateInterest("SAVINGS", 1000.00));
        try {
            oldCalc.calculateInterest("SALARY", 3000.00);
        } catch (IllegalArgumentException e) {
            System.out.println("  SALARY failed -> " + e.getMessage());
        }

        System.out.println("\nAFTER (Open for extension via InterestPolicy & NotificationService, Bank untouched):");
        Bank emailBank = new Bank(new InMemoryAccountRepository(), new EmailNotificationService());
        SavingsAccount sav = new SavingsAccount("SAV-001", "Alice", "alice@bank.com", Money.usd(1000.00));
        CurrentAccount cur = new CurrentAccount("CUR-001", "Bob", "bob@bank.com", Money.usd(2000.00));
        SalaryAccount sal = new SalaryAccount("SAL-001", "Carol", "carol@bank.com", Money.usd(3000.00));

        emailBank.applyInterest(sav, new SavingsInterestPolicy());
        emailBank.applyInterest(cur, new CurrentInterestPolicy());
        emailBank.applyInterest(sal, new SalaryInterestPolicy());

        // Extend with a brand-new policy without modifying Bank or any existing policy
        Bank smsBank = new Bank(new InMemoryAccountRepository(), new SmsNotificationService());
        InterestPolicy festiveBonusPolicy = InterestPolicy.fixedRate("Festive Bonus", 0.06);
        smsBank.applyInterest(sal, festiveBonusPolicy);
    }
}
