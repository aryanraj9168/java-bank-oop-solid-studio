package com.bank.app;

import com.bank.abstraction.AccountRepository;
import com.bank.abstraction.EmailNotificationService;
import com.bank.abstraction.FileAccountRepository;
import com.bank.abstraction.InMemoryAccountRepository;
import com.bank.abstraction.InterestPolicy;
import com.bank.abstraction.LoanEligible;
import com.bank.abstraction.NotificationService;
import com.bank.abstraction.SmsNotificationService;
import com.bank.encapsulation.BankException;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.CurrentAccount;
import com.bank.inheritance.FixedDepositAccount;
import com.bank.inheritance.SalaryAccount;
import com.bank.inheritance.SavingsAccount;
import com.bank.inheritance.WithdrawableAccount;
import com.bank.patterns.AccountFactory;
import com.bank.polymorphism.CurrentInterestPolicy;
import com.bank.polymorphism.FixedDepositInterestPolicy;
import com.bank.polymorphism.SalaryInterestPolicy;
import com.bank.polymorphism.SavingsInterestPolicy;
import com.bank.relationships.ATM;
import com.bank.relationships.Bank;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Interactive console banking interface allowing hands-on exploration of Bank's
 * OOP &amp; SOLID design (account subtypes, transfers, interest strategies, loans, ATM,
 * statements, and live DI swapping of storage &amp; notifications).
 */
public class InteractiveBankCli {

    private AccountRepository repository;
    private NotificationService notificationService;
    private Bank bank;
    private final ATM atm;
    private String storageLabel;

    public InteractiveBankCli() {
        this.repository = new InMemoryAccountRepository();
        this.notificationService = new EmailNotificationService();
        this.storageLabel = "In-Memory";
        this.bank = new Bank("Bank", repository, notificationService);
        this.atm = new ATM("ATM-CLI-01", Money.usd(10000.00));
        seedSampleAccounts();
    }

    private void seedSampleAccounts() {
        repository.save(new SavingsAccount("SAV-001", "Alice Johnson", "alice@bank.com", Money.usd(1200.00)));
        repository.save(new CurrentAccount("CUR-001", "Bob Smith", "bob@bank.com", Money.usd(2000.00)));
        repository.save(new SalaryAccount("SAL-001", "Carol Davis", "carol@bank.com", Money.usd(3000.00)));
        repository.save(new FixedDepositAccount("FD-001", "Dave Wilson", "dave@bank.com", Money.usd(5000.00), 12));
    }

    public void start(Scanner scanner) {
        System.out.println("\n============================================================");
        System.out.println("  BANK - INTERACTIVE CLI (OOP & SOLID PLAYGROUND)");
        System.out.println("============================================================");
        System.out.println("Pre-loaded accounts: SAV-001, CUR-001, SAL-001, FD-001");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine(scanner, "Choose an option: ");
            try {
                switch (choice) {
                    case "1" -> listAccounts();
                    case "2" -> openAccount(scanner);
                    case "3" -> deposit(scanner);
                    case "4" -> withdraw(scanner);
                    case "5" -> transfer(scanner);
                    case "6" -> applyInterest(scanner);
                    case "7" -> runPeriodicCycle();
                    case "8" -> applyForLoan(scanner);
                    case "9" -> printStatement(scanner);
                    case "10" -> useAtm(scanner);
                    case "11" -> toggleNotificationChannel();
                    case "12" -> toggleStorageBackend();
                    case "0" -> {
                        running = false;
                        System.out.println("Returning from Interactive CLI...");
                    }
                    default -> System.out.println("Invalid option. Please enter 0-12.");
                }
            } catch (BankException | IllegalArgumentException | IllegalStateException e) {
                System.out.println("  [ERROR] " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n--- Active Config: Storage=[" + storageLabel
                + "] | Notifications=[" + notificationService.getChannelName()
                + "] | ATM Cash=[" + atm.getCashOnHand() + "] ---");
        System.out.println("  1. List all accounts");
        System.out.println("  2. Open a new account (Savings / Current / Salary / Fixed Deposit)");
        System.out.println("  3. Deposit funds");
        System.out.println("  4. Withdraw funds (polymorphic rules per account type)");
        System.out.println("  5. Transfer between accounts");
        System.out.println("  6. Apply interest policy (Strategy / OCP)");
        System.out.println("  7. Run periodic interest & fee cycle (Template Method)");
        System.out.println("  8. Apply for loan (ISP: LoanEligible check)");
        System.out.println("  9. Print account statement (Builder + Transaction Ledger)");
        System.out.println(" 10. Use ATM cash withdrawal/deposit (Association + ISP)");
        System.out.println(" 11. Switch notification channel (Email <-> SMS | DIP)");
        System.out.println(" 12. Switch repository backend (In-Memory <-> CSV File | DIP)");
        System.out.println("  0. Back / Exit");
    }

    private void listAccounts() {
        List<Account> accounts = bank.listAccounts();
        if (accounts.isEmpty()) {
            System.out.println("  No accounts found.");
            return;
        }
        System.out.println("\n  Accounts (" + accounts.size() + "):");
        for (Account account : accounts) {
            System.out.println("   " + account.getSummary());
        }
    }

    private void openAccount(Scanner scanner) {
        System.out.println("  Types: 1=Savings, 2=Current, 3=Salary, 4=Fixed Deposit");
        String typeChoice = readLine(scanner, "  Account type [1-4]: ");
        String id = readLine(scanner, "  Account ID (e.g. SAV-100): ");
        String name = readLine(scanner, "  Owner Name: ");
        String email = readLine(scanner, "  Owner Email: ");
        Money initial = readMoney(scanner, "  Initial Balance ($): ");

        Account account = switch (typeChoice) {
            case "1" -> AccountFactory.create(AccountFactory.AccountType.SAVINGS, id, name, email, initial);
            case "2" -> AccountFactory.create(AccountFactory.AccountType.CURRENT, id, name, email, initial);
            case "3" -> AccountFactory.create(AccountFactory.AccountType.SALARY, id, name, email, initial);
            case "4" -> {
                String termStr = readLine(scanner, "  Term in months (e.g. 12): ");
                int months = Integer.parseInt(termStr);
                yield AccountFactory.create(
                        AccountFactory.AccountType.FIXED_DEPOSIT, id, name, email, initial, months);
            }
            default -> throw new IllegalArgumentException("Unknown account type option: " + typeChoice);
        };
        bank.openAccount(account);
    }

    private void deposit(Scanner scanner) {
        String id = readLine(scanner, "  Account ID: ");
        Money amount = readMoney(scanner, "  Deposit Amount ($): ");
        String note = readLine(scanner, "  Description: ");
        bank.deposit(id, amount, note);
    }

    private void withdraw(Scanner scanner) {
        String id = readLine(scanner, "  Account ID: ");
        Money amount = readMoney(scanner, "  Withdrawal Amount ($): ");
        String note = readLine(scanner, "  Description: ");
        bank.withdraw(id, amount, note);
    }

    private void transfer(Scanner scanner) {
        String fromId = readLine(scanner, "  From Account ID: ");
        String toId = readLine(scanner, "  To Account ID: ");
        Money amount = readMoney(scanner, "  Transfer Amount ($): ");
        String note = readLine(scanner, "  Note: ");
        bank.transfer(fromId, toId, amount, note);
    }

    private void applyInterest(Scanner scanner) {
        String id = readLine(scanner, "  Account ID: ");
        Account account = bank.getAccount(id);
        System.out.println("  Policies: 1=Savings (4%), 2=Current (1%), 3=Salary (5%), 4=FD (7%), 5=Custom Rate");
        String choice = readLine(scanner, "  Policy [1-5]: ");
        InterestPolicy policy = switch (choice) {
            case "1" -> new SavingsInterestPolicy();
            case "2" -> new CurrentInterestPolicy();
            case "3" -> new SalaryInterestPolicy();
            case "4" -> new FixedDepositInterestPolicy();
            case "5" -> {
                double percent = Double.parseDouble(readLine(scanner, "  Custom rate % (e.g. 6.5): "));
                yield InterestPolicy.fixedRate("Custom Promo", percent / 100.0);
            }
            default -> throw new IllegalArgumentException("Unknown policy option: " + choice);
        };
        bank.applyInterest(account, policy);
    }

    private void runPeriodicCycle() {
        bank.runPeriodicCycleForAll();
        listAccounts();
    }

    private void applyForLoan(Scanner scanner) {
        String id = readLine(scanner, "  Account ID: ");
        Account account = bank.getAccount(id);
        if (!(account instanceof LoanEligible eligible)) {
            System.out.println("  Account " + id + " (" + account.getAccountType()
                    + ") does NOT implement LoanEligible (ISP).");
            return;
        }
        System.out.println("  Max loan eligibility for " + id + ": " + eligible.getMaxLoanLimit());
        Money amount = readMoney(scanner, "  Requested Loan Amount ($): ");
        System.out.println("  " + eligible.applyForLoan(amount));
    }

    private void printStatement(Scanner scanner) {
        String id = readLine(scanner, "  Account ID: ");
        Account account = bank.getAccount(id);
        System.out.println("\n" + account.generateStatement());
    }

    private void useAtm(Scanner scanner) {
        String action = readLine(scanner, "  ATM Action (1=Withdraw Cash, 2=Deposit Cash): ");
        String id = readLine(scanner, "  Account ID: ");
        Money amount = readMoney(scanner, "  Amount ($): ");
        Account account = bank.getAccount(id);
        if ("1".equals(action)) {
            if (!(account instanceof WithdrawableAccount withdrawable)) {
                throw new IllegalStateException(
                        account.getAccountType() + " account cannot withdraw cash at ATM");
            }
            atm.dispenseCashFor(withdrawable, amount);
            repository.save(withdrawable);
            System.out.println("  ATM dispensed " + amount + ". New account balance: " + withdrawable.getBalance());
        } else if ("2".equals(action)) {
            atm.acceptCashFor(account, amount);
            repository.save(account);
            System.out.println("  ATM accepted " + amount + ". New account balance: " + account.getBalance());
        } else {
            System.out.println("  Invalid ATM action.");
        }
    }

    private void toggleNotificationChannel() {
        notificationService = (notificationService instanceof EmailNotificationService)
                ? new SmsNotificationService()
                : new EmailNotificationService();
        bank = new Bank("Bank", repository, notificationService);
        System.out.println("  Switched NotificationService -> " + notificationService.getChannelName());
    }

    private void toggleStorageBackend() {
        List<Account> currentAccounts = repository.findAll();
        if (repository instanceof InMemoryAccountRepository) {
            Path csvPath = Path.of("out", "bank-accounts.csv");
            repository = new FileAccountRepository(csvPath);
            storageLabel = "CSV File (" + csvPath + ")";
        } else {
            repository = new InMemoryAccountRepository();
            storageLabel = "In-Memory";
        }
        for (Account account : currentAccounts) {
            repository.save(account);
        }
        bank = new Bank("Bank", repository, notificationService);
        System.out.println("  Switched AccountRepository -> " + storageLabel
                + " (migrated " + currentAccounts.size() + " accounts)");
    }

    private Money readMoney(Scanner scanner, String prompt) {
        String raw = readLine(scanner, prompt);
        try {
            return Money.usd(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid dollar amount: " + raw);
        }
    }

    private String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "0";
        }
        return scanner.nextLine().trim();
    }
}
