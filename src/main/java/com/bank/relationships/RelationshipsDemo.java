package com.bank.relationships;

import com.bank.abstraction.EmailNotificationService;
import com.bank.abstraction.InMemoryAccountRepository;
import com.bank.encapsulation.Money;
import com.bank.inheritance.SavingsAccount;

/**
 * Runnable showcase for Module 5: Object Relationships
 * (Composition, Aggregation, and Association).
 */
public class RelationshipsDemo {

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        System.out.println("\n============================================================");
        System.out.println("  MODULE 5: OBJECT RELATIONSHIPS (COMPOSITION / AGGREGATION / ASSOCIATION)");
        System.out.println("============================================================");

        // 1. Composition: Customer owns Address; Account owns Transaction ledger
        Address address = new Address("42 Oak Avenue", "Seattle", "98101", "USA");
        Customer alice = new Customer("CUST-01", "Alice Johnson", "alice@bank.com", address);
        Customer bob = new Customer("CUST-02", "Bob Smith", "bob@bank.com"); // constructor chaining

        System.out.println("1) Composition (Strong Part-Of Ownership):");
        System.out.println("   Customer owns Address -> " + alice);
        System.out.println("   Chained constructor   -> " + bob);

        // 2. Aggregation: Bank aggregates Customers and Accounts (independent lifecycles)
        Bank bank = new Bank(new InMemoryAccountRepository(), new EmailNotificationService());
        bank.registerCustomer(alice);
        bank.registerCustomer(bob);

        SavingsAccount aliceSav =
                new SavingsAccount("SAV-301", alice.getFullName(), alice.getEmail(), Money.usd(1500.00));
        SavingsAccount bobSav =
                new SavingsAccount("SAV-302", bob.getFullName(), bob.getEmail(), Money.usd(800.00));

        System.out.println("\n2) Aggregation (Has-A with Independent Lifecycles):");
        bank.openAccount(aliceSav);
        bank.openAccount(bobSav);
        System.out.println("   Registered customers: " + bank.listCustomers().size()
                + " | Managed accounts: " + bank.listAccounts().size());

        // 3. Association: ATM interacts with Alice's account ("uses-a")
        System.out.println("\n3) Association (Uses-A Collaboration: ATM <-> Account):");
        ATM atm = new ATM("ATM-MAIN-01", Money.usd(5000.00));
        atm.dispenseCashFor(aliceSav, Money.usd(200.00));
        atm.acceptCashFor(bobSav, Money.usd(150.00));
        System.out.println("   " + atm);
        System.out.println("   " + aliceSav.getSummary());
        System.out.println("   " + bobSav.getSummary());

        // Account-to-account transfer updates both ledgers (Composition: Account owns its Transactions)
        System.out.println("\n4) Transfer & Owned Transaction Ledger (Composition):");
        bank.transfer("SAV-301", "SAV-302", Money.usd(300.00), "Rent split");
        System.out.println("   Alice ledger entries: " + aliceSav.getTransactions().size());
        System.out.println("   Bob   ledger entries: " + bobSav.getTransactions().size());
    }
}
