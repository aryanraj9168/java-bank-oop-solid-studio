package com.bank.ui;

import com.bank.abstraction.AccountEvent;
import com.bank.abstraction.AccountRepository;
import com.bank.abstraction.EmailNotificationService;
import com.bank.abstraction.FileAccountRepository;
import com.bank.abstraction.InMemoryAccountRepository;
import com.bank.abstraction.InterestPolicy;
import com.bank.abstraction.NotificationService;
import com.bank.abstraction.SmsNotificationService;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.WithdrawableAccount;
import com.bank.patterns.AccountEventPublisher;
import com.bank.patterns.AccountFactory;
import com.bank.patterns.BankCommand;
import com.bank.patterns.CommandHistory;
import com.bank.patterns.DepositCommand;
import com.bank.patterns.FraudMonitorListener;
import com.bank.patterns.PinAuthenticator;
import com.bank.patterns.TransferCommand;
import com.bank.patterns.WithdrawCommand;
import com.bank.relationships.ATM;
import com.bank.relationships.Address;
import com.bank.relationships.Bank;
import com.bank.relationships.Customer;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Shared reactive application state for the JavaFX studio.
 *
 * <p>Integrates:
 * <ul>
 *   <li><b>Decorator Pattern</b> ({@link ObservingNotificationService})</li>
 *   <li><b>Command Pattern</b> ({@link CommandHistory} for Undo / Redo)</li>
 *   <li><b>Observer Pattern</b> ({@link AccountEventPublisher} + {@link FraudMonitorListener})</li>
 *   <li><b>Factory Pattern</b> ({@link AccountFactory})</li>
 *   <li><b>PIN Security</b> ({@link PinAuthenticator} with 3-strike auto-freeze)</li>
 * </ul>
 */
public final class StudioState {

    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");

    private AccountRepository repository;
    private NotificationService rawNotifier;
    private NotificationService observingNotifier;
    private Bank bank;
    private final ATM atm;
    private String storageLabel;
    private boolean darkMode = false;

    private final CommandHistory commandHistory = new CommandHistory();
    private final AccountEventPublisher eventPublisher = new AccountEventPublisher();
    private final FraudMonitorListener fraudMonitor;
    private final PinAuthenticator pinAuthenticator = new PinAuthenticator();

    private final ObservableList<Account> accounts = FXCollections.observableArrayList();
    private final ObservableList<Customer> customers = FXCollections.observableArrayList();
    private final ObservableList<String> consoleLogs = FXCollections.observableArrayList();
    private final ObservableList<AccountEvent> sealedEvents = FXCollections.observableArrayList();
    private final ObservableList<String> fraudAlerts = FXCollections.observableArrayList();
    private final ObservableList<String> undoDescriptions = FXCollections.observableArrayList();
    private final List<Runnable> changeListeners = new ArrayList<>();

    public StudioState() {
        this.repository = new InMemoryAccountRepository();
        this.rawNotifier = new EmailNotificationService();
        this.observingNotifier = new ObservingNotificationService(rawNotifier, this::appendLog);
        this.storageLabel = "In-Memory";
        this.bank = new Bank("Bank", repository, observingNotifier);
        this.atm = new ATM("ATM-GUI-01", Money.usd(10000.00));

        // Wire Observer Pattern Event Bus subscribers
        this.fraudMonitor = new FraudMonitorListener(Money.usd(2000.00), warning -> {
            fraudAlerts.add(0, "[" + LocalTime.now().format(CLOCK) + "] " + warning);
            appendLog("[FRAUD-ALERT] " + warning);
        });
        eventPublisher.subscribe(event -> {
            sealedEvents.add(0, event);
            appendLog("[SEALED-EVENT] " + AccountEvent.describe(event));
        });
        eventPublisher.subscribe(fraudMonitor);

        seedInitialData();
    }

    private void seedInitialData() {
        Customer alice = new Customer(
                "CUST-01", "Alice Johnson", "alice@bank.com",
                new Address("42 Oak Avenue", "Seattle", "98101", "USA"));
        Customer bob = new Customer(
                "CUST-02", "Bob Smith", "bob@bank.com",
                new Address("88 Pine Street", "Austin", "78701", "USA"));
        Customer carol = new Customer("CUST-03", "Carol Davis", "carol@bank.com");
        Customer dave = new Customer(
                "CUST-04", "Dave Wilson", "dave@bank.com",
                new Address("15 Cedar Blvd", "Denver", "80202", "USA"));

        bank.registerCustomer(alice);
        bank.registerCustomer(bob);
        bank.registerCustomer(carol);
        bank.registerCustomer(dave);

        Account sav = AccountFactory.create(
                AccountFactory.AccountType.SAVINGS, "SAV-001", alice.getFullName(), alice.getEmail(), Money.usd(1200.00));
        Account cur = AccountFactory.create(
                AccountFactory.AccountType.CURRENT, "CUR-001", bob.getFullName(), bob.getEmail(), Money.usd(2000.00));
        Account sal = AccountFactory.create(
                AccountFactory.AccountType.SALARY, "SAL-001", carol.getFullName(), carol.getEmail(), Money.usd(3000.00));
        Account fd = AccountFactory.create(
                AccountFactory.AccountType.FIXED_DEPOSIT, "FD-001", dave.getFullName(), dave.getEmail(), Money.usd(5000.00), 12);

        repository.save(sav);
        repository.save(cur);
        repository.save(sal);
        repository.save(fd);

        for (Account acc : List.of(sav, cur, sal, fd)) {
            pinAuthenticator.setPin(acc.getAccountId(), "1234");
        }

        appendLog("[SYSTEM] Bank Studio ready (4 accounts, default ATM PIN: 1234, Fraud Monitor >= $2,000).");
        refreshAll();
    }

    public void addChangeListener(Runnable listener) {
        changeListeners.add(listener);
    }

    public void refreshAll() {
        accounts.setAll(bank.listAccounts());
        customers.setAll(bank.listCustomers());
        undoDescriptions.setAll(commandHistory.getUndoHistoryDescriptions());
        for (Runnable listener : changeListeners) {
            listener.run();
        }
    }

    public void appendLog(String line) {
        String entry = "[" + LocalTime.now().format(CLOCK) + "] " + line;
        consoleLogs.add(0, entry);
        if (consoleLogs.size() > 150) {
            consoleLogs.remove(150, consoleLogs.size());
        }
    }

    public void recordEvent(AccountEvent event) {
        eventPublisher.publish(event);
    }

    public void openAccount(Account account) {
        bank.openAccount(account);
        pinAuthenticator.setPin(account.getAccountId(), "1234");
        refreshAll();
    }

    public void deposit(String accountId, Money amount, String note) {
        BankCommand cmd = new DepositCommand(repository, accountId, amount, note);
        commandHistory.execute(cmd);
        Account updated = bank.getAccount(accountId);
        observingNotifier.sendFormattedAlert(
                updated.getOwnerEmail(),
                "Deposit",
                "Deposited " + amount + " into " + accountId + ". Balance: " + updated.getBalance());
        recordEvent(new AccountEvent.DepositEvent(accountId, amount, Instant.now()));
        refreshAll();
    }

    public void withdraw(String accountId, Money amount, String note) {
        BankCommand cmd = new WithdrawCommand(repository, accountId, amount, note);
        commandHistory.execute(cmd);
        Account updated = bank.getAccount(accountId);
        observingNotifier.sendFormattedAlert(
                updated.getOwnerEmail(),
                "Withdrawal",
                "Withdrew " + amount + " from " + accountId + ". Balance: " + updated.getBalance());
        recordEvent(new AccountEvent.WithdrawalEvent(accountId, amount, Instant.now()));
        refreshAll();
    }

    public void transfer(String fromId, String toId, Money amount, String note) {
        BankCommand cmd = new TransferCommand(repository, fromId, toId, amount, note);
        commandHistory.execute(cmd);
        Account source = bank.getAccount(fromId);
        observingNotifier.sendFormattedAlert(
                source.getOwnerEmail(),
                "Transfer",
                "Transferred " + amount + " from " + fromId + " to " + toId);
        recordEvent(new AccountEvent.TransferEvent(fromId, toId, amount, Instant.now()));
        refreshAll();
    }

    public Optional<String> undoLastCommand() {
        Optional<BankCommand> undone = commandHistory.undo();
        undone.ifPresent(cmd -> {
            appendLog("[COMMAND-UNDO] Reversed: " + cmd.getDescription());
            refreshAll();
        });
        return undone.map(BankCommand::getDescription);
    }

    public Optional<String> redoLastCommand() {
        Optional<BankCommand> redone = commandHistory.redo();
        redone.ifPresent(cmd -> {
            appendLog("[COMMAND-REDO] Re-applied: " + cmd.getDescription());
            refreshAll();
        });
        return redone.map(BankCommand::getDescription);
    }

    public Money applyInterest(Account account, InterestPolicy policy) {
        Money interest = bank.applyInterest(account, policy);
        if (interest.isPositive()) {
            recordEvent(new AccountEvent.InterestEvent(
                    account.getAccountId(), interest, policy.describe(), Instant.now()));
        }
        refreshAll();
        return interest;
    }

    public void runPeriodicCycleForAll() {
        bank.runPeriodicCycleForAll();
        refreshAll();
    }

    public void registerCustomer(Customer customer) {
        bank.registerCustomer(customer);
        appendLog("[AGGREGATION] Registered customer " + customer.getFullName() + " (" + customer.getCustomerId() + ")");
        refreshAll();
    }

    public void atmWithdraw(WithdrawableAccount account, Money amount) {
        atm.dispenseCashFor(account, amount);
        repository.save(account);
        recordEvent(new AccountEvent.WithdrawalEvent(account.getAccountId(), amount, Instant.now()));
        appendLog("[ATM-ASSOC] " + atm.getTerminalId() + " dispensed " + amount + " for " + account.getAccountId());
        refreshAll();
    }

    public void atmDeposit(Account account, Money amount) {
        atm.acceptCashFor(account, amount);
        repository.save(account);
        recordEvent(new AccountEvent.DepositEvent(account.getAccountId(), amount, Instant.now()));
        appendLog("[ATM-ASSOC] " + atm.getTerminalId() + " accepted " + amount + " for " + account.getAccountId());
        refreshAll();
    }

    public boolean verifyAtmPin(Account account, String pin) {
        boolean ok = pinAuthenticator.verify(account, pin);
        if (!ok) {
            repository.save(account);
            refreshAll();
        }
        return ok;
    }

    public int getPinFailedAttempts(String accountId) {
        return pinAuthenticator.getFailedAttempts(accountId);
    }

    public void resetPinAttempts(String accountId) {
        pinAuthenticator.resetAttempts(accountId);
    }

    public void toggleNotificationChannel() {
        rawNotifier = (rawNotifier instanceof EmailNotificationService)
                ? new SmsNotificationService()
                : new EmailNotificationService();
        observingNotifier = new ObservingNotificationService(rawNotifier, this::appendLog);
        List<Customer> existingCustomers = bank.listCustomers();
        bank = new Bank("Bank", repository, observingNotifier);
        existingCustomers.forEach(bank::registerCustomer);
        appendLog("[DIP-SWAP] NotificationService switched live -> " + rawNotifier.getChannelName());
        refreshAll();
    }

    public void toggleStorageBackend() {
        List<Account> snapshot = repository.findAll();
        List<Customer> existingCustomers = bank.listCustomers();
        if (repository instanceof InMemoryAccountRepository) {
            Path csvPath = Path.of("out", "bank-studio-accounts.csv");
            repository = new FileAccountRepository(csvPath);
            storageLabel = "CSV File";
        } else {
            repository = new InMemoryAccountRepository();
            storageLabel = "In-Memory";
        }
        for (Account account : snapshot) {
            repository.save(account);
        }
        commandHistory.clear();
        bank = new Bank("Bank", repository, observingNotifier);
        existingCustomers.forEach(bank::registerCustomer);
        appendLog("[DIP-SWAP] AccountRepository switched live -> " + storageLabel
                + " (migrated " + snapshot.size() + " accounts & full ledgers)");
        refreshAll();
    }

    public void saveAccount(Account account) {
        repository.save(account);
        refreshAll();
    }

    public boolean isDarkMode() {
        return darkMode;
    }

    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
    }

    public Money getTotalAssets() {
        Money total = Money.ZERO;
        for (Account account : accounts) {
            total = total.add(account.getBalance());
        }
        return total;
    }

    public Bank getBank() {
        return bank;
    }

    public ATM getAtm() {
        return atm;
    }

    public AccountRepository getRepository() {
        return repository;
    }

    public NotificationService getNotificationService() {
        return observingNotifier;
    }

    public CommandHistory getCommandHistory() {
        return commandHistory;
    }

    public AccountEventPublisher getEventPublisher() {
        return eventPublisher;
    }

    public FraudMonitorListener getFraudMonitor() {
        return fraudMonitor;
    }

    public String getNotificationChannelName() {
        return rawNotifier.getChannelName();
    }

    public String getStorageLabel() {
        return storageLabel;
    }

    public ObservableList<Account> getAccounts() {
        return accounts;
    }

    public ObservableList<Customer> getCustomers() {
        return customers;
    }

    public ObservableList<String> getConsoleLogs() {
        return consoleLogs;
    }

    public ObservableList<AccountEvent> getSealedEvents() {
        return sealedEvents;
    }

    public ObservableList<String> getFraudAlerts() {
        return fraudAlerts;
    }

    public ObservableList<String> getUndoDescriptions() {
        return undoDescriptions;
    }

    private static final class ObservingNotificationService implements NotificationService {

        private final NotificationService delegate;
        private final Consumer<String> uiSink;

        private ObservingNotificationService(NotificationService delegate, Consumer<String> uiSink) {
            this.delegate = delegate;
            this.uiSink = uiSink;
        }

        @Override
        public void send(String message) {
            delegate.send(message);
            uiSink.accept("[" + delegate.getChannelName().toUpperCase() + "] " + message);
        }

        @Override
        public String getChannelName() {
            return delegate.getChannelName();
        }
    }
}
