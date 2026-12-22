package com.bank.solid.isp;

import com.bank.abstraction.LoanEligible;
import com.bank.encapsulation.Money;
import com.bank.inheritance.SalaryAccount;
import com.bank.inheritance.SavingsAccount;
import com.bank.relationships.ATM;

/**
 * Demonstrates Interface Segregation Principle (ISP): Before vs. After.
 */
public class IspDemo {

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        System.out.println("\n--- [I] Interface Segregation Principle (ISP) ---");
        System.out.println("BEFORE (ATMBefore forced to stub transfer/printStatement/applyForLoan):");
        ATMBefore messyAtm = new ATMBefore(2000.00);
        try {
            messyAtm.applyForLoan(5000.00);
        } catch (UnsupportedOperationException e) {
            System.out.println("  ATMBefore.applyForLoan() crashed -> " + e.getMessage());
        }

        System.out.println("\nAFTER (Segregated interfaces: Depositable, Withdrawable, Transferable, StatementProvider, LoanEligible):");
        ATM cleanAtm = new ATM("ATM-ISP-01", Money.usd(2000.00));
        cleanAtm.deposit(Money.usd(500.00));
        cleanAtm.withdraw(Money.usd(200.00));
        System.out.println("  ATM implements ONLY Depositable & Withdrawable -> " + cleanAtm);

        SavingsAccount savings =
                new SavingsAccount("SAV-ISP", "Alice", "alice@bank.com", Money.usd(1000.00));
        SalaryAccount salary =
                new SalaryAccount("SAL-ISP", "Carol", "carol@bank.com", Money.usd(2500.00));
        System.out.println("  SavingsAccount LoanEligible? " + (savings instanceof LoanEligible));
        System.out.println("  SalaryAccount  LoanEligible? " + (salary instanceof LoanEligible)
                + " -> " + salary.applyForLoan(Money.usd(5000.00)));
    }
}
