package com.bank.relationships;

import com.bank.abstraction.AccountRepository;
import com.bank.abstraction.InterestPolicy;
import com.bank.abstraction.NotificationService;
import com.bank.encapsulation.AccountNotFoundException;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.WithdrawableAccount;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Central Bank service orchestrating customers, accounts, storage, and notifications.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li><b>Dependency Inversion (DIP)</b>: depends strictly on {@link AccountRepository}
 *       and {@link NotificationService} abstractions injected via constructor.</li>
 *   <li><b>Aggregation</b>: manages {@link Customer} and {@link Account} collections whose
 *       lifecycles exist independently of this service instance.</li>
 *   <li><b>Association</b>: collaborates with {@link InterestPolicy} and {@link NotificationService}.</li>
 * </ul>
 */
public class Bank {

    private final String bankName;
    private final AccountRepository accountRepository;
    private final NotificationService notificationService;
    private final Map<String, Customer> customers = new LinkedHashMap<>();

    public Bank(AccountRepository accountRepository, NotificationService notificationService) {
        this("Bank", accountRepository, notificationService);
    }

    public Bank(
            String bankName,
            AccountRepository accountRepository,
            NotificationService notificationService) {
        this.bankName = (bankName == null || bankName.isBlank()) ? "Bank" : bankName.trim();
        this.accountRepository =
                Objects.requireNonNull(accountRepository, "AccountRepository must not be null");
        this.notificationService =
                Objects.requireNonNull(notificationService, "NotificationService must not be null");
    }

    public void registerCustomer(Customer customer) {
        Objects.requireNonNull(customer, "Customer must not be null");
        customers.put(customer.getCustomerId(), customer);
    }

    public List<Customer> listCustomers() {
        return new ArrayList<>(customers.values());
    }

    public void openAccount(Account account) {
        Objects.requireNonNull(account, "Account must not be null");
        accountRepository.save(account);
        notificationService.sendFormattedAlert(
                account.getOwnerEmail(),
                "Account Opened",
                account.getAccountType() + " " + account.getAccountId()
                        + " opened with balance " + account.getBalance());
    }

    public Account getAccount(String accountId) {
        return accountRepository
                .findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    public List<Account> listAccounts() {
        return accountRepository.findAll();
    }

    public void deposit(String accountId, Money amount, String note) {
        Account account = getAccount(accountId);
        account.deposit(amount, note);
        accountRepository.save(account);
        notificationService.sendFormattedAlert(
                account.getOwnerEmail(),
                "Deposit",
                "Deposited " + amount + " into " + accountId + ". Balance: " + account.getBalance());
    }

    public void withdraw(String accountId, Money amount, String note) {
        Account account = getAccount(accountId);
        if (!(account instanceof WithdrawableAccount withdrawable)) {
            throw new IllegalStateException(
                    account.getAccountType() + " account " + accountId + " does not permit regular withdrawals");
        }
        withdrawable.withdraw(amount, note);
        accountRepository.save(withdrawable);
        notificationService.sendFormattedAlert(
                account.getOwnerEmail(),
                "Withdrawal",
                "Withdrew " + amount + " from " + accountId + ". Balance: " + account.getBalance());
    }

    public void transfer(String fromAccountId, String toAccountId, Money amount, String note) {
        Account source = getAccount(fromAccountId);
        Account target = getAccount(toAccountId);
        if (!(source instanceof WithdrawableAccount withdrawable)) {
            throw new IllegalStateException(
                    source.getAccountType() + " account " + fromAccountId + " cannot initiate transfers");
        }
        withdrawable.transferTo(target, amount, note);
        accountRepository.save(source);
        accountRepository.save(target);
        notificationService.sendFormattedAlert(
                source.getOwnerEmail(),
                "Transfer",
                "Transferred " + amount + " from " + fromAccountId + " to " + toAccountId);
    }

    public Money applyInterest(Account account, InterestPolicy policy) {
        Objects.requireNonNull(account, "Account must not be null");
        Objects.requireNonNull(policy, "InterestPolicy must not be null");
        Money interest = account.applyInterestPolicy(policy);
        accountRepository.save(account);
        notificationService.sendFormattedAlert(
                account.getOwnerEmail(),
                "Interest Applied",
                "Applied " + interest + " via " + policy.describe()
                        + " to " + account.getAccountId() + ". Balance: " + account.getBalance());
        return interest;
    }

    public void runPeriodicCycleForAll() {
        for (Account account : accountRepository.findAll()) {
            account.applyPeriodicCycle();
            accountRepository.save(account);
        }
        notificationService.send(
                "[" + bankName + "] Periodic interest & fee cycle completed for "
                        + accountRepository.findAll().size() + " accounts.");
    }

    public String getBankName() {
        return bankName;
    }

    public String getNotificationChannel() {
        return notificationService.getChannelName();
    }
}
