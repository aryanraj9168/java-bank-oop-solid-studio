package com.bank.ui;

import com.bank.abstraction.InterestPolicy;
import com.bank.abstraction.LoanEligible;
import com.bank.encapsulation.AccountStatus;
import com.bank.encapsulation.BankException;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.patterns.AccountFactory;
import com.bank.polymorphism.CurrentInterestPolicy;
import com.bank.polymorphism.FixedDepositInterestPolicy;
import com.bank.polymorphism.SalaryInterestPolicy;
import com.bank.polymorphism.SavingsInterestPolicy;
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Clean Banking Dashboard with live KPIs, polymorphic accounts table, Undo/Redo Command support,
 * Live Financial Charts (PieChart + BarChart), and CSV/TXT statement export.
 */
public final class DashboardView {

    private final StudioState state;
    private final VBox root;

    private final Label totalAssetsValue = new Label();
    private final Label totalAssetsMeta = new Label();
    private final Label accountCountValue = new Label();
    private final Label accountCountMeta = new Label();
    private final Label atmCashValue = new Label();
    private final Label atmCashMeta = new Label();
    private final Label diWiringValue = new Label();
    private final Label diWiringMeta = new Label();

    private final TableView<Account> accountTable = new TableView<>();
    private TabPane actionTabs;
    private final ComboBox<String> fromAccountBox = new ComboBox<>();
    private final ComboBox<String> toAccountBox = new ComboBox<>();
    private final Button undoBtn = new Button("Undo");
    private final Button redoBtn = new Button("Redo");
    private final Label statusFeedback = new Label("Tip: Click any account in the table, then try an action below.");

    private final PieChart distributionPie = new PieChart();
    private final BarChart<String, Number> balanceBarChart;

    public DashboardView(StudioState state) {
        this.state = state;
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Account");
        yAxis.setLabel("Balance ($)");
        this.balanceBarChart = new BarChart<>(xAxis, yAxis);
        this.balanceBarChart.setLegendVisible(false);
        this.balanceBarChart.setAnimated(false);
        this.distributionPie.setAnimated(false);

        this.root = buildView();
        state.addChangeListener(this::refreshMetrics);
        refreshMetrics();
    }

    public Node getNode() {
        return root;
    }

    private VBox buildView() {
        VBox container = new VBox(15);
        container.getStyleClass().add("workspace-pane");

        VBox k1 = UiComponents.kpiCard("Total Balance", totalAssetsValue, totalAssetsMeta, "kpi-emerald");
        VBox k2 = UiComponents.kpiCard("Open Accounts", accountCountValue, accountCountMeta, "kpi-blue");
        VBox k3 = UiComponents.kpiCard("ATM Cash", atmCashValue, atmCashMeta, "kpi-amber");
        VBox k4 = UiComponents.kpiCard("Active Setup", diWiringValue, diWiringMeta, "kpi-purple");
        for (VBox kpi : java.util.List.of(k1, k2, k3, k4)) {
            UiAnimations.attachHoverLift(kpi);
        }
        UiAnimations.staggeredEntrance(java.util.List.of(k1, k2, k3, k4));

        HBox kpiRow = new HBox(12, k1, k2, k3, k4);

        container.getChildren().addAll(kpiRow, buildAccountsCard(), buildTabbedActionsCard());
        return container;
    }

    private VBox buildAccountsCard() {
        Label title = new Label("Your Bank Accounts");
        title.getStyleClass().add("card-title");
        Label subtitle = new Label(
                "Each account type follows its own OOP rules (Savings floor, Current overdraft, Salary loans, locked Fixed Deposit).");
        subtitle.getStyleClass().add("card-subtitle");

        Button newAccBtn = new Button("+ Open Account");
        newAccBtn.getStyleClass().add("btn-primary");
        newAccBtn.setMinWidth(Region.USE_PREF_SIZE);
        newAccBtn.setOnAction(e -> showOpenAccountDialog());

        Button statementBtn = new Button("View Statement");
        statementBtn.getStyleClass().add("btn-outline");
        statementBtn.setMinWidth(Region.USE_PREF_SIZE);
        statementBtn.setOnAction(e -> {
            Account selected = accountTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showFeedback("Select an account row in the table first.", true);
                return;
            }
            UiComponents.showStatementModal(
                    "Account Statement - " + selected.getAccountId(),
                    selected.generateStatement(),
                    state.isDarkMode());
        });

        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(2, title, subtitle);
        HBox.setHgrow(titleBox, Priority.ALWAYS);
        headerRow.getChildren().addAll(titleBox, statementBtn, newAccBtn);

        configureAccountTable();

        VBox card = new VBox(12, headerRow, accountTable);
        card.getStyleClass().add("card");
        return card;
    }

    @SuppressWarnings("unchecked")
    private void configureAccountTable() {
        accountTable.setItems(state.getAccounts());
        accountTable.setPrefHeight(200);
        accountTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Account, String> idCol = new TableColumn<>("Account ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAccountId()));
        idCol.setPrefWidth(95);
        idCol.setStyle("-fx-font-family: Consolas, monospace; -fx-font-weight: bold;");

        TableColumn<Account, String> typeCol = new TableColumn<>("Account Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAccountType()));
        typeCol.setPrefWidth(125);
        typeCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    setGraphic(UiComponents.pill(item, UiComponents.accountTypePillStyle(item)));
                }
            }
        });

        TableColumn<Account, String> ownerCol = new TableColumn<>("Owner");
        ownerCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOwnerName()));
        ownerCol.setPrefWidth(145);

        TableColumn<Account, String> balCol = new TableColumn<>("Balance");
        balCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBalance().toString()));
        balCol.setPrefWidth(115);
        balCol.setStyle("-fx-font-family: Consolas, monospace; -fx-font-weight: bold;");

        TableColumn<Account, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getLabel()));
        statusCol.setPrefWidth(88);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    String css = switch (item) {
                        case "Active" -> "pill-emerald";
                        case "Frozen" -> "pill-amber";
                        default -> "pill-red";
                    };
                    setGraphic(UiComponents.pill(item, css));
                }
            }
        });

        TableColumn<Account, String> capCol = new TableColumn<>("Allowed Actions");
        capCol.setCellValueFactory(c -> new SimpleStringProperty(UiComponents.capabilitiesSummary(c.getValue())));
        capCol.setPrefWidth(230);

        accountTable.getColumns().setAll(idCol, typeCol, ownerCol, balCol, statusCol, capCol);
        accountTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                fromAccountBox.setValue(newVal.getAccountId());
            }
        });
    }

    private VBox buildTabbedActionsCard() {
        actionTabs = new TabPane(
                buildMoveMoneyTab(),
                buildInterestLoanTab(),
                buildAccountToolsTab(),
                buildLiveChartsTab());
        actionTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        statusFeedback.setWrapText(true);
        statusFeedback.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748B; -fx-font-weight: 600;");

        VBox card = new VBox(10, actionTabs, statusFeedback);
        card.getStyleClass().add("card");
        return card;
    }

    public void selectActionTab(int index) {
        if (actionTabs != null && index >= 0 && index < actionTabs.getTabs().size()) {
            actionTabs.getSelectionModel().select(index);
        }
    }

    private Tab buildMoveMoneyTab() {
        fromAccountBox.setPrefWidth(130);
        toAccountBox.setPrefWidth(130);

        TextField amountField = new TextField("150.00");
        amountField.setPrefWidth(110);
        TextField noteField = new TextField("Online transfer");
        noteField.setPrefWidth(170);

        HBox fieldsRow = new HBox(
                10,
                UiComponents.fieldLabel("From:"), fromAccountBox,
                UiComponents.fieldLabel("To:"), toAccountBox,
                UiComponents.fieldLabel("Amount ($):"), amountField,
                UiComponents.fieldLabel("Note:"), noteField);
        fieldsRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(noteField, Priority.ALWAYS);

        Button depositBtn = new Button("Deposit");
        depositBtn.getStyleClass().add("btn-primary");
        depositBtn.setOnAction(e -> runSafe(() -> {
            String id = requireSelected(fromAccountBox, "account");
            Money amt = Money.usd(amountField.getText());
            state.deposit(id, amt, noteField.getText());
            showFeedback("Deposited " + amt + " into " + id + " (Undo available).", false);
        }));

        Button withdrawBtn = new Button("Withdraw");
        withdrawBtn.getStyleClass().add("btn-amber");
        withdrawBtn.setOnAction(e -> runSafe(() -> {
            String id = requireSelected(fromAccountBox, "account");
            Money amt = Money.usd(amountField.getText());
            state.withdraw(id, amt, noteField.getText());
            showFeedback("Withdrew " + amt + " from " + id + " (Undo available).", false);
        }));

        Button transferBtn = new Button("Transfer (From -> To)");
        transferBtn.getStyleClass().add("btn-blue");
        transferBtn.setOnAction(e -> runSafe(() -> {
            String fromId = requireSelected(fromAccountBox, "source account");
            String toId = requireSelected(toAccountBox, "target account");
            Money amt = Money.usd(amountField.getText());
            state.transfer(fromId, toId, amt, noteField.getText());
            showFeedback("Transferred " + amt + " from " + fromId + " to " + toId + " (Undo available).", false);
        }));

        undoBtn.getStyleClass().add("btn-outline");
        undoBtn.setOnAction(e -> runSafe(() -> state.undoLastCommand()
                .ifPresentOrElse(
                        desc -> showFeedback("Undid command: " + desc, false),
                        () -> showFeedback("Nothing to undo yet.", true))));

        redoBtn.getStyleClass().add("btn-outline");
        redoBtn.setOnAction(e -> runSafe(() -> state.redoLastCommand()
                .ifPresentOrElse(
                        desc -> showFeedback("Redid command: " + desc, false),
                        () -> showFeedback("Nothing to redo.", true))));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox btnRow = new HBox(10, depositBtn, withdrawBtn, transferBtn, spacer, undoBtn, redoBtn);
        btnRow.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(12, fieldsRow, btnRow);
        content.setPadding(new Insets(14, 4, 6, 4));
        return new Tab("Move Money", content);
    }

    private Tab buildInterestLoanTab() {
        ComboBox<String> policyBox = new ComboBox<>();
        policyBox.getItems().addAll(
                "Savings Policy (4.0%)",
                "Current Policy (1.0%)",
                "Salary Policy (5.0%)",
                "Fixed Deposit Policy (7.0%)",
                "Custom Rate (%)");
        policyBox.setValue("Savings Policy (4.0%)");

        TextField customRateField = new TextField("6.5");
        customRateField.setPrefWidth(72);
        customRateField.setDisable(true);
        policyBox.setOnAction(e -> customRateField.setDisable(!"Custom Rate (%)".equals(policyBox.getValue())));

        Button applyInterestBtn = new Button("Apply Interest");
        applyInterestBtn.getStyleClass().add("btn-purple");
        applyInterestBtn.setOnAction(e -> runSafe(() -> {
            String id = requireSelected(fromAccountBox, "account");
            Account account = state.getBank().getAccount(id);
            InterestPolicy policy = switch (policyBox.getValue()) {
                case "Savings Policy (4.0%)" -> new SavingsInterestPolicy();
                case "Current Policy (1.0%)" -> new CurrentInterestPolicy();
                case "Salary Policy (5.0%)" -> new SalaryInterestPolicy();
                case "Fixed Deposit Policy (7.0%)" -> new FixedDepositInterestPolicy();
                default -> {
                    double pct = Double.parseDouble(customRateField.getText().trim());
                    yield InterestPolicy.fixedRate("Custom Promo", pct / 100.0);
                }
            };
            Money credited = state.applyInterest(account, policy);
            showFeedback("Credited " + credited + " interest to " + id + " using " + policy.describe() + ".", false);
        }));

        TextField loanField = new TextField("5000.00");
        loanField.setPrefWidth(110);
        Button loanBtn = new Button("Apply for Loan");
        loanBtn.getStyleClass().add("btn-outline");
        loanBtn.setOnAction(e -> runSafe(() -> {
            String id = requireSelected(fromAccountBox, "account");
            Account account = state.getBank().getAccount(id);
            if (!(account instanceof LoanEligible eligible)) {
                String msg = id + " (" + account.getAccountType()
                        + ") is not Loan Eligible (ISP). Select SAL-001 (SalaryAccount) to apply!";
                state.appendLog("[ISP-GUARD] " + msg);
                showFeedback(msg, true);
                return;
            }
            String result = eligible.applyForLoan(Money.usd(loanField.getText()));
            state.appendLog("[LOAN] " + result);
            showFeedback(result, false);
        }));

        HBox row1 = new HBox(10, UiComponents.fieldLabel("Interest Policy:"), policyBox, customRateField, applyInterestBtn);
        row1.setAlignment(Pos.CENTER_LEFT);

        HBox row2 = new HBox(10, UiComponents.fieldLabel("Loan Amount ($):"), loanField, loanBtn,
                new Label("(Only SalaryAccount implements LoanEligible)"));
        row2.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(12, row1, row2);
        content.setPadding(new Insets(14, 4, 6, 4));
        return new Tab("Interest & Loans", content);
    }

    private Tab buildAccountToolsTab() {
        Button cycleBtn = new Button("Run Monthly Cycle (All Accounts)");
        cycleBtn.getStyleClass().add("btn-blue");
        cycleBtn.setOnAction(e -> runSafe(() -> {
            state.runPeriodicCycleForAll();
            showFeedback("Applied interest & fees across every account using Account.applyPeriodicCycle().", false);
        }));

        Button freezeBtn = new Button("Freeze / Unfreeze Selected");
        freezeBtn.getStyleClass().add("btn-outline");
        freezeBtn.setOnAction(e -> toggleAccountStatus());

        Button exportCsvBtn = new Button("Export Accounts (.csv)");
        exportCsvBtn.getStyleClass().add("btn-primary");
        exportCsvBtn.setOnAction(e -> runSafe(() -> {
            String exported = UiComponents.exportAccountsToCsv(
                    root.getScene().getWindow(), state.getBank().listAccounts());
            if (exported != null) {
                state.appendLog("[EXPORT] " + exported);
                showFeedback(exported, false);
            }
        }));

        Label hint = new Label("Includes Template Method (applyPeriodicCycle), AccountStatus freeze/unfreeze, and CSV export.");
        hint.getStyleClass().add("card-subtitle");

        HBox row = new HBox(10, cycleBtn, freezeBtn, exportCsvBtn);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(10, row, hint);
        content.setPadding(new Insets(14, 4, 6, 4));
        return new Tab("Account Tools", content);
    }

    private Tab buildLiveChartsTab() {
        distributionPie.setTitle("Balance Share by Account Type");
        distributionPie.setPrefHeight(230);
        distributionPie.setLabelsVisible(true);

        balanceBarChart.setTitle("Balance Comparison per Account");
        balanceBarChart.setPrefHeight(230);

        GridPane chartGrid = UiComponents.twoColumnGrid(14, 0);
        chartGrid.add(distributionPie, 0, 0);
        chartGrid.add(balanceBarChart, 1, 0);
        chartGrid.setPadding(new Insets(10, 4, 4, 4));

        return new Tab("Live Charts", chartGrid);
    }

    private void toggleAccountStatus() {
        Account selected = accountTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showFeedback("Click an account row in the table first.", true);
            return;
        }
        runSafe(() -> {
            if (selected.getStatus() == AccountStatus.ACTIVE) {
                selected.freeze();
                state.saveAccount(selected);
                state.appendLog("[STATUS] Froze account " + selected.getAccountId());
                showFeedback(selected.getAccountId() + " is now FROZEN (withdrawals blocked).", false);
            } else if (selected.getStatus() == AccountStatus.FROZEN) {
                selected.activate();
                state.resetPinAttempts(selected.getAccountId());
                state.saveAccount(selected);
                state.appendLog("[STATUS] Reactivated account " + selected.getAccountId());
                showFeedback(selected.getAccountId() + " is now ACTIVE again (PIN attempts reset).", false);
            } else {
                showFeedback(selected.getAccountId() + " is CLOSED and cannot be reactivated.", true);
            }
        });
    }

    private void showOpenAccountDialog() {
        Dialog<Account> dialog = new Dialog<>();
        dialog.setTitle("Open a New Account");
        dialog.setHeaderText("Select an Account Type (Created via AccountFactory)");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        var css = UiComponents.class.getResource(UiComponents.stylesheetPath(state.isDarkMode()));
        if (css != null) {
            dialog.getDialogPane().getStylesheets().add(css.toExternalForm());
        }

        ComboBox<AccountFactory.AccountType> typeBox = new ComboBox<>();
        typeBox.getItems().addAll(AccountFactory.AccountType.values());
        typeBox.setValue(AccountFactory.AccountType.SAVINGS);

        TextField idField = new TextField("SAV-0" + (state.getAccounts().size() + 10));
        TextField nameField = new TextField("Elena Vance");
        TextField emailField = new TextField("elena@bank.com");
        TextField balField = new TextField("1500.00");
        TextField termField = new TextField("12");
        termField.setDisable(true);
        typeBox.setOnAction(e -> {
            AccountFactory.AccountType selectedType = typeBox.getValue();
            termField.setDisable(selectedType != AccountFactory.AccountType.FIXED_DEPOSIT);
            idField.setText(selectedType.getIdPrefix() + String.format("%03d", state.getAccounts().size() + 10));
        });

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));
        grid.add(UiComponents.fieldLabel("Type:"), 0, 0);
        grid.add(typeBox, 1, 0);
        grid.add(UiComponents.fieldLabel("Account ID:"), 0, 1);
        grid.add(idField, 1, 1);
        grid.add(UiComponents.fieldLabel("Owner Name:"), 0, 2);
        grid.add(nameField, 1, 2);
        grid.add(UiComponents.fieldLabel("Email:"), 0, 3);
        grid.add(emailField, 1, 3);
        grid.add(UiComponents.fieldLabel("Opening Balance ($):"), 0, 4);
        grid.add(balField, 1, 4);
        grid.add(UiComponents.fieldLabel("FD Term (Months):"), 0, 5);
        grid.add(termField, 1, 5);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn != ButtonType.OK) {
                return null;
            }
            Money initial = Money.usd(balField.getText());
            int months = termField.isDisable() ? 12 : Integer.parseInt(termField.getText().trim());
            return AccountFactory.create(
                    typeBox.getValue(), idField.getText(), nameField.getText(), emailField.getText(), initial, months);
        });

        runSafe(() -> dialog.showAndWait().ifPresent(acc -> {
            state.openAccount(acc);
            showFeedback("Opened " + acc.getAccountType() + " account " + acc.getAccountId()
                    + " (default ATM PIN: 1234).", false);
        }));
    }

    private void refreshMetrics() {
        String prevTotal = totalAssetsValue.getText();
        String nextTotal = state.getTotalAssets().toString();
        totalAssetsValue.setText(nextTotal);
        if (prevTotal != null && !prevTotal.isEmpty() && !prevTotal.equals(nextTotal)) {
            UiAnimations.pulse(totalAssetsValue);
        }
        totalAssetsMeta.setText("Exact BigDecimal Money");

        accountCountValue.setText(String.valueOf(state.getAccounts().size()));
        accountCountMeta.setText("4 account subtypes ready");

        atmCashValue.setText(state.getAtm().getCashOnHand().toString());
        atmCashMeta.setText("Terminal " + state.getAtm().getTerminalId());

        diWiringValue.setText(state.getStorageLabel());
        diWiringMeta.setText("Alerts: " + state.getNotificationChannelName());

        // Undo / Redo button state & dynamic tooltips
        boolean canUndo = state.getCommandHistory().canUndo();
        boolean canRedo = state.getCommandHistory().canRedo();
        undoBtn.setDisable(!canUndo);
        redoBtn.setDisable(!canRedo);
        undoBtn.setTooltip(new Tooltip(
                state.getCommandHistory().peekUndoDescription()
                        .map(d -> "Undo: " + d)
                        .orElse("No actions to undo")));
        redoBtn.setTooltip(new Tooltip(
                state.getCommandHistory().peekRedoDescription()
                        .map(d -> "Redo: " + d)
                        .orElse("No actions to redo")));

        String prevFrom = fromAccountBox.getValue();
        String prevTo = toAccountBox.getValue();
        var ids = state.getAccounts().stream().map(Account::getAccountId).toList();
        fromAccountBox.getItems().setAll(ids);
        toAccountBox.getItems().setAll(ids);
        if (prevFrom != null && ids.contains(prevFrom)) {
            fromAccountBox.setValue(prevFrom);
        } else if (!ids.isEmpty()) {
            fromAccountBox.setValue(ids.get(0));
        }
        if (prevTo != null && ids.contains(prevTo)) {
            toAccountBox.setValue(prevTo);
        } else if (ids.size() > 1) {
            toAccountBox.setValue(ids.get(1));
        }

        refreshCharts();
        accountTable.refresh();
    }

    private void refreshCharts() {
        Map<String, Double> totalsByType = new LinkedHashMap<>();
        XYChart.Series<String, Number> barSeries = new XYChart.Series<>();
        for (Account acc : state.getAccounts()) {
            double val = Math.max(0.0, acc.getBalance().getAmount().doubleValue());
            totalsByType.merge(acc.getAccountType(), val, Double::sum);
            barSeries.getData().add(new XYChart.Data<>(acc.getAccountId(), acc.getBalance().getAmount().doubleValue()));
        }

        distributionPie.getData().clear();
        for (Map.Entry<String, Double> entry : totalsByType.entrySet()) {
            if (entry.getValue() > 0) {
                distributionPie.getData().add(new PieChart.Data(entry.getKey(), entry.getValue()));
            }
        }

        balanceBarChart.getData().clear();
        balanceBarChart.getData().add(barSeries);
    }

    private String requireSelected(ComboBox<String> box, String label) {
        String value = box.getValue();
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Please select a " + label + ".");
        }
        return value;
    }

    private void runSafe(Runnable action) {
        try {
            action.run();
        } catch (BankException ex) {
            String msg = "[" + ex.getErrorCode() + "] " + ex.getMessage();
            state.appendLog("[EXCEPTION] " + msg);
            showFeedback(msg, true);
        } catch (Exception ex) {
            String msg = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
            state.appendLog("[ERROR] " + msg);
            showFeedback(msg, true);
        }
    }

    private void showFeedback(String message, boolean isError) {
        statusFeedback.setText(message);
        statusFeedback.setStyle(isError
                ? "-fx-font-size: 13px; -fx-text-fill: #EF4444; -fx-font-weight: bold;"
                : "-fx-font-size: 13px; -fx-text-fill: #10B981; -fx-font-weight: bold;");
        if (isError) {
            UiAnimations.shakeError(statusFeedback);
        } else {
            UiAnimations.pulse(statusFeedback);
        }
    }
}
