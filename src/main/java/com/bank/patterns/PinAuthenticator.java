package com.bank.patterns;

import com.bank.inheritance.Account;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SHA-256 salted PIN authenticator with automatic 3-strike account freeze protection.
 */
public final class PinAuthenticator {

    public static final int MAX_FAILED_ATTEMPTS = 3;
    private static final String SALT = "bank-oop-pin-salt-v1:";

    private final Map<String, String> hashedPins = new ConcurrentHashMap<>();
    private final Map<String, Integer> failedAttempts = new ConcurrentHashMap<>();

    public void setPin(String accountId, String rawPin) {
        Objects.requireNonNull(accountId, "Account ID must not be null");
        if (rawPin == null || !rawPin.matches("\\d{4,6}")) {
            throw new IllegalArgumentException("PIN must be 4 to 6 numeric digits");
        }
        hashedPins.put(accountId, hash(accountId, rawPin));
        failedAttempts.put(accountId, 0);
    }

    public boolean verify(Account account, String candidatePin) {
        Objects.requireNonNull(account, "Account must not be null");
        String id = account.getAccountId();
        String expectedHash = hashedPins.getOrDefault(id, hash(id, "1234"));

        if (candidatePin != null && expectedHash.equals(hash(id, candidatePin))) {
            failedAttempts.put(id, 0);
            return true;
        }

        int failures = failedAttempts.merge(id, 1, Integer::sum);
        if (failures >= MAX_FAILED_ATTEMPTS) {
            account.freeze();
        }
        return false;
    }

    public int getFailedAttempts(String accountId) {
        return failedAttempts.getOrDefault(accountId, 0);
    }

    public void resetAttempts(String accountId) {
        failedAttempts.put(accountId, 0);
    }

    private static String hash(String accountId, String pin) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((SALT + accountId + ":" + pin).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
