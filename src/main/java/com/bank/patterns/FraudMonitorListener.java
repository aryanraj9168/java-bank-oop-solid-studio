package com.bank.patterns;

import com.bank.abstraction.AccountEvent;
import com.bank.encapsulation.Money;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Concrete {@link AccountEventListener} flagging high-value withdrawals or transfers
 * exceeding a configurable threshold (Observer Pattern + Java 21 pattern matching).
 */
public final class FraudMonitorListener implements AccountEventListener {

    private final Money alertThreshold;
    private final Consumer<String> alertSink;
    private final List<String> alerts = new ArrayList<>();

    public FraudMonitorListener(Money alertThreshold, Consumer<String> alertSink) {
        this.alertThreshold = Objects.requireNonNull(alertThreshold, "Alert threshold must not be null");
        this.alertSink = Objects.requireNonNull(alertSink, "Alert sink must not be null");
    }

    @Override
    public void onEvent(AccountEvent event) {
        boolean suspicious = switch (event) {
            case AccountEvent.WithdrawalEvent e -> e.amount().isGreaterThanOrEqual(alertThreshold);
            case AccountEvent.TransferEvent e -> e.amount().isGreaterThanOrEqual(alertThreshold);
            case AccountEvent.DepositEvent ignored -> false;
            case AccountEvent.InterestEvent ignored -> false;
        };

        if (suspicious) {
            String warning = "High-value transaction flagged (>= " + alertThreshold + "): "
                    + AccountEvent.describe(event);
            alerts.add(warning);
            alertSink.accept(warning);
        }
    }

    public List<String> getAlerts() {
        return List.copyOf(alerts);
    }

    public Money getAlertThreshold() {
        return alertThreshold;
    }
}
