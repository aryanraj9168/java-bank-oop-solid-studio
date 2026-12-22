package com.bank.abstraction;

import com.bank.encapsulation.AccountStatus;
import com.bank.encapsulation.Money;
import com.bank.encapsulation.Transaction;
import com.bank.encapsulation.TransactionType;
import com.bank.inheritance.Account;
import com.bank.patterns.AccountFactory;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * File-backed UTF-8 CSV {@link AccountRepository} using Java NIO ({@link Path}/{@link Files}).
 *
 * <p>Persists both polymorphic account subtypes (reconstructed via {@link AccountFactory})
 * and each account's full {@link Transaction} ledger in a companion {@code -transactions.csv} file.
 */
public class FileAccountRepository implements AccountRepository {

    private final Path filePath;
    private final Path ledgerFilePath;

    public FileAccountRepository(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath, "File path must not be null");
        String fileName = filePath.getFileName().toString();
        String baseName = fileName.endsWith(".csv")
                ? fileName.substring(0, fileName.length() - 4)
                : fileName;
        this.ledgerFilePath = filePath.resolveSibling(baseName + "-transactions.csv");
    }

    public FileAccountRepository(String filePath) {
        this(Path.of(Objects.requireNonNull(filePath, "File path must not be null")));
    }

    @Override
    public synchronized void save(Account account) {
        Objects.requireNonNull(account, "Account must not be null");
        Map<String, Account> accounts = loadAsMap();
        accounts.put(account.getAccountId(), account);
        writeAll(accounts.values());
    }

    @Override
    public synchronized Optional<Account> findById(String accountId) {
        if (accountId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(loadAsMap().get(accountId));
    }

    @Override
    public synchronized List<Account> findAll() {
        return new ArrayList<>(loadAsMap().values());
    }

    @Override
    public synchronized boolean deleteById(String accountId) {
        Map<String, Account> accounts = loadAsMap();
        boolean removed = accounts.remove(accountId) != null;
        if (removed) {
            writeAll(accounts.values());
        }
        return removed;
    }

    public Path getFilePath() {
        return filePath;
    }

    public Path getLedgerFilePath() {
        return ledgerFilePath;
    }

    private Map<String, Account> loadAsMap() {
        Map<String, Account> result = new LinkedHashMap<>();
        if (Files.notExists(filePath)) {
            return result;
        }
        Map<String, List<Transaction>> ledgersByAccount = loadLedgers();
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                Account account = deserializeAccount(line);
                List<Transaction> txns = ledgersByAccount.get(account.getAccountId());
                if (txns != null && !txns.isEmpty()) {
                    account.restoreTransactions(txns);
                }
                result.put(account.getAccountId(), account);
            }
            return result;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read accounts from " + filePath, e);
        }
    }

    private Map<String, List<Transaction>> loadLedgers() {
        Map<String, List<Transaction>> map = new LinkedHashMap<>();
        if (Files.notExists(ledgerFilePath)) {
            return map;
        }
        try {
            List<String> lines = Files.readAllLines(ledgerFilePath, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                if (parts.length < 7) {
                    continue;
                }
                String accountId = parts[0];
                Transaction txn = new Transaction(
                        parts[1],
                        TransactionType.valueOf(parts[2]),
                        Money.usd(parts[3]),
                        Money.usd(parts[4]),
                        parts[6],
                        Instant.parse(parts[5]));
                map.computeIfAbsent(accountId, k -> new ArrayList<>()).add(txn);
            }
            return map;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read transaction ledger from " + ledgerFilePath, e);
        }
    }

    private void writeAll(Iterable<Account> accounts) {
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            List<String> accountLines = new ArrayList<>();
            accountLines.add("# accountId,accountType,ownerName,ownerEmail,balance,status");

            List<String> ledgerLines = new ArrayList<>();
            ledgerLines.add("# accountId|transactionId|type|amount|balanceAfter|timestamp|description");

            for (Account account : accounts) {
                accountLines.add(serializeAccount(account));
                for (Transaction txn : account.getTransactions()) {
                    ledgerLines.add(serializeTransaction(account.getAccountId(), txn));
                }
            }
            Files.write(filePath, accountLines, StandardCharsets.UTF_8);
            Files.write(ledgerFilePath, ledgerLines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write accounts to " + filePath, e);
        }
    }

    private String serializeAccount(Account account) {
        return String.join(
                ",",
                sanitizeCsv(account.getAccountId()),
                sanitizeCsv(account.getAccountType()),
                sanitizeCsv(account.getOwnerName()),
                sanitizeCsv(account.getOwnerEmail()),
                account.getBalance().getAmount().toPlainString(),
                account.getStatus().name());
    }

    private String serializeTransaction(String accountId, Transaction txn) {
        return String.join(
                "|",
                sanitizePipe(accountId),
                sanitizePipe(txn.transactionId()),
                txn.type().name(),
                txn.amount().getAmount().toPlainString(),
                txn.balanceAfter().getAmount().toPlainString(),
                txn.timestamp().toString(),
                sanitizePipe(txn.description()));
    }

    private Account deserializeAccount(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length < 6) {
            throw new IllegalStateException("Malformed CSV account row: " + line);
        }
        String id = parts[0];
        String type = parts[1];
        String ownerName = parts[2];
        String ownerEmail = parts[3];
        Money balance = Money.usd(parts[4]);
        AccountStatus status = AccountStatus.valueOf(parts[5]);

        Account account = AccountFactory.createFromCode(type, id, ownerName, ownerEmail, balance, 12);

        if (status == AccountStatus.FROZEN) {
            account.freeze();
        } else if (status == AccountStatus.CLOSED && balance.isZero()) {
            account.close();
        }
        return account;
    }

    private String sanitizeCsv(String value) {
        return value == null ? "" : value.replace(",", " ").replace("\n", " ").trim();
    }

    private String sanitizePipe(String value) {
        return value == null ? "" : value.replace("|", "/").replace("\n", " ").trim();
    }
}
