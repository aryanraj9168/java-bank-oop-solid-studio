package com.bank.ui;

import com.bank.abstraction.AccountEvent;
import com.bank.encapsulation.Money;
import com.bank.patterns.ConcurrencyShowcase;
import com.bank.patterns.CurrencyConverter;
import java.math.BigDecimal;
import java.time.Instant;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Interactive lab showcasing Module 7: Design Patterns (Command Undo/Redo, Observer Event Bus &amp;
 * Fraud Monitor), Multi-Currency Conversion, and Deadlock-Free Concurrency (Ordered ReentrantLocks).
 */
public final class PatternsConcurrencyView {

    private final StudioState state;
    private final VBox root;
    private Button fraudSimBtn;
    private Button concurrencyStressBtn;
    private final Button undoBtn = new Button("Undo Last");
    private final Button redoBtn = new Button("Redo");
    private final Label cmdFeedback = new Label("Deposit, withdraw, or transfer on the Dashboard to fill the Undo stack.");

    public PatternsConcurrencyView(StudioState state) {
        this.state = state;
        this.root = buildView();
        state.addChangeListener(this::refreshCommandButtons);
        refreshCommandButtons();
    }

    public Node getNode() {
        return root;
    }

    private VBox buildView() {
        VBox container = new VBox(15);
        container.getStyleClass().add("workspace-pane");

        GridPane grid = UiComponents.twoColumnGrid(14, 14);
        grid.add(buildCommandHistoryCard(), 0, 0);
        grid.add(buildObserverFraudCard(), 1, 0);
        grid.add(buildCurrencyConverterCard(), 0, 1);
        grid.add(buildConcurrencyCard(), 1, 1);

        container.getChildren().addAll(
                UiComponents.sectionBanner(
                        "PATTERNS & CONCURRENCY",
                        "pill-purple",
                        "Design Patterns, Multi-Currency & Thread Safety",
                        "Hands-on Command Pattern (auditable Undo/Redo), Observer Pattern (Fraud Monitor), exact BigDecimal Multi-Currency conversion, and deadlock-free multi-threaded transfers."),
                grid);
        return container;
    }

    private VBox buildCommandHistoryCard() {
        Label title = new Label("1. Command Pattern (Auditable Undo / Redo)");
        title.getStyleClass().add("card-title");
        Label sub = new Label("Every undo appends an auditable REVERSAL entry instead of erasing history.");
        sub.getStyleClass().add("card-subtitle");
        sub.setWrapText(true);

        undoBtn.getStyleClass().add("btn-amber");
        undoBtn.setOnAction(e -> state.undoLastCommand().ifPresentOrElse(
                d -> cmdFeedback.setText("Undid: " + d),
                () -> cmdFeedback.setText("Undo stack is empty.")));

        redoBtn.getStyleClass().add("btn-blue");
        redoBtn.setOnAction(e -> state.redoLastCommand().ifPresentOrElse(
                d -> cmdFeedback.setText("Redid: " + d),
                () -> cmdFeedback.setText("Redo stack is empty.")));

        HBox controls = new HBox(10, undoBtn, redoBtn);
        cmdFeedback.setWrapText(true);
        cmdFeedback.setStyle("-fx-font-size: 12.5px; -fx-font-weight: 600;");

        ListView<String> historyList = new ListView<>(state.getUndoDescriptions());
        historyList.setPrefHeight(95);

        VBox card = new VBox(10, title, sub, controls, cmdFeedback, historyList);
        card.getStyleClass().add("card");
        return card;
    }

    private VBox buildObserverFraudCard() {
        Label title = new Label("2. Observer Pattern (Event Bus + Fraud Monitor)");
        title.getStyleClass().add("card-title");
        Label sub = new Label("Subscribers: " + state.getEventPublisher().subscriberCount()
                + " | Flags withdrawals/transfers >= " + state.getFraudMonitor().getAlertThreshold());
        sub.getStyleClass().add("card-subtitle");

        Button simulateBtn = new Button("Simulate $2,500 High-Value Withdrawal Event");
        this.fraudSimBtn = simulateBtn;
        simulateBtn.getStyleClass().add("btn-danger");
        simulateBtn.setOnAction(e -> state.recordEvent(
                new AccountEvent.WithdrawalEvent("SAL-001", Money.usd(2500.00), Instant.now())));

        ListView<String> alertsList = new ListView<>(state.getFraudAlerts());
        alertsList.setPrefHeight(105);

        VBox card = new VBox(10, title, sub, simulateBtn, alertsList);
        card.getStyleClass().add("card");
        return card;
    }

    private VBox buildCurrencyConverterCard() {
        Label title = new Label("3. Multi-Currency Strategy (BigDecimal)");
        title.getStyleClass().add("card-title");
        Label sub = new Label("Money carries java.util.Currency and converts cleanly without float drift.");
        sub.getStyleClass().add("card-subtitle");

        TextField amountField = new TextField("1000.00");
        amountField.setPrefWidth(115);

        ComboBox<String> fromBox = new ComboBox<>();
        fromBox.getItems().addAll(CurrencyConverter.supportedCurrencies());
        fromBox.setValue("USD");

        ComboBox<String> toBox = new ComboBox<>();
        toBox.getItems().addAll(CurrencyConverter.supportedCurrencies());
        toBox.setValue("INR");

        Label resultLbl = new Label();
        resultLbl.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #10B981;");

        Runnable convert = () -> {
            try {
                Money src = Money.of(new BigDecimal(amountField.getText().trim()), fromBox.getValue());
                Money dst = CurrencyConverter.convert(src, toBox.getValue());
                resultLbl.setText(src + "   ==>   " + dst);
            } catch (Exception ex) {
                resultLbl.setText("Enter a valid numeric amount.");
            }
        };
        convert.run();

        amountField.textProperty().addListener((o, a, b) -> convert.run());
        fromBox.setOnAction(e -> convert.run());
        toBox.setOnAction(e -> convert.run());

        HBox row = new HBox(8, amountField, fromBox, new Label("->"), toBox);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(12, title, sub, row, resultLbl);
        card.getStyleClass().add("card");
        return card;
    }

    private VBox buildConcurrencyCard() {
        Label title = new Label("4. Deadlock-Free Concurrency (Ordered ReentrantLocks)");
        title.getStyleClass().add("card-title");
        Label sub = new Label("Runs 1,000 bidirectional A<->B transfers across 4 threads with zero deadlocks.");
        sub.getStyleClass().add("card-subtitle");

        TextArea reportArea = UiComponents.codeArea(
                "Click 'Run 1,000 Concurrent Transfers' to stress-test ordered lock acquisition.", 6);

        ProgressBar progressBar = new ProgressBar(0.0);
        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.setPrefHeight(8);
        progressBar.setVisible(false);

        Button stressBtn = new Button("Run 1,000 Concurrent Transfers (4 Threads)");
        this.concurrencyStressBtn = stressBtn;
        stressBtn.getStyleClass().add("btn-primary");
        stressBtn.setOnAction(e -> {
            stressBtn.setDisable(true);
            progressBar.setVisible(true);
            progressBar.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
            reportArea.setText("Running 1,000 bidirectional transfers on 4 worker threads...");
            Thread worker = new Thread(() -> {
                ConcurrencyShowcase.ConcurrencyReport r =
                        new ConcurrencyShowcase().runBidirectionalStressTest(500);
                Platform.runLater(() -> {
                    progressBar.setProgress(1.0);
                    reportArea.setText(
                            "STRESS TEST COMPLETE (ZERO DEADLOCKS!)\n"
                                    + "  Transfers Executed : " + r.totalTransfersExecuted() + "\n"
                                    + "  Elapsed Time       : " + r.elapsedMillis() + " ms\n"
                                    + "  Initial Combined   : " + r.initialTotal() + "\n"
                                    + "  Final A / Final B  : " + r.finalAccountA() + " / " + r.finalAccountB() + "\n"
                                    + "  Final Combined     : " + r.finalTotal()
                                    + "  (Exact Conservation: " + r.conservedExactTotal() + ")");
                    UiAnimations.pulse(reportArea);
                    state.appendLog("[CONCURRENCY] Executed " + r.totalTransfersExecuted()
                            + " deadlock-free transfers in " + r.elapsedMillis() + " ms.");
                    stressBtn.setDisable(false);
                });
            }, "concurrency-stress-worker");
            worker.setDaemon(true);
            worker.start();
        });

        VBox card = new VBox(10, title, sub, stressBtn, progressBar, reportArea);
        card.getStyleClass().add("card");
        return card;
    }

    private void refreshCommandButtons() {
        undoBtn.setDisable(!state.getCommandHistory().canUndo());
        redoBtn.setDisable(!state.getCommandHistory().canRedo());
    }

    public void runDemoSimulations() {
        if (fraudSimBtn != null) {
            fraudSimBtn.fire();
        }
        if (concurrencyStressBtn != null) {
            concurrencyStressBtn.fire();
        }
    }
}
