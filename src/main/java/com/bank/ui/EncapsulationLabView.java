package com.bank.ui;

import com.bank.encapsulation.BankException;
import com.bank.encapsulation.EncapsulatedAccount;
import com.bank.encapsulation.Money;
import com.bank.encapsulation.Transaction;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Clean, intuitive lab explaining Encapsulation: exact Money value objects,
 * private state guards, custom exceptions, and immutable defensive ledger copies.
 */
public final class EncapsulationLabView {

    private final StudioState state;
    private final EncapsulatedAccount sandboxAccount;
    private final Label sandboxSummary = new Label();
    private final Label stressOutput = new Label("Click any button below to test how Encapsulation protects the account.");
    private final TextArea ledgerArea = UiComponents.codeArea("", 6);
    private final VBox root;

    public EncapsulationLabView(StudioState state) {
        this.state = state;
        this.sandboxAccount =
                new EncapsulatedAccount("ENC-DEMO", "alice@bank.com", Money.usd(500.00));
        this.sandboxAccount.deposit(Money.usd(125.50));
        this.root = buildView();
        refreshSandbox();
    }

    public Node getNode() {
        return root;
    }

    private VBox buildView() {
        VBox container = new VBox(15);
        container.getStyleClass().add("workspace-pane");

        container.getChildren().addAll(
                UiComponents.sectionBanner(
                        "PILLAR 1",
                        "pill-emerald",
                        "What is Encapsulation?",
                        "Keep internal data private and only allow changes through safe, validated methods — so nobody can corrupt a balance or tamper with transaction history."),
                buildMoneyPrecisionCard(),
                buildInvariantStressTesterCard());
        return container;
    }

    private VBox buildMoneyPrecisionCard() {
        Label title = new Label("1. Why We Wrap Money in an Immutable Class (BigDecimal vs. double)");
        title.getStyleClass().add("card-title");

        TextField aField = new TextField("0.10");
        aField.setPrefWidth(95);
        TextField bField = new TextField("0.20");
        bField.setPrefWidth(95);

        Label doubleResult = new Label();
        doubleResult.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #B91C1C;");
        Label moneyResult = new Label();
        moneyResult.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #047857;");

        Runnable compute = () -> {
            try {
                double da = Double.parseDouble(aField.getText().trim());
                double db = Double.parseDouble(bField.getText().trim());
                Money ma = Money.usd(aField.getText().trim());
                Money mb = Money.usd(bField.getText().trim());
                doubleResult.setText(da + " + " + db + "  =  " + (da + db));
                moneyResult.setText(ma + " + " + mb + "  =  " + ma.add(mb));
            } catch (Exception ex) {
                doubleResult.setText("Enter valid decimal numbers.");
                moneyResult.setText("");
            }
        };
        compute.run();

        Button compareBtn = new Button("Compare");
        compareBtn.getStyleClass().add("btn-primary");
        compareBtn.setOnAction(e -> compute.run());

        HBox controls = new HBox(
                10, UiComponents.fieldLabel("First ($):"), aField,
                UiComponents.fieldLabel("Second ($):"), bField, compareBtn);
        controls.setAlignment(Pos.CENTER_LEFT);

        VBox doubleBox = new VBox(6, UiComponents.pill("RAW DOUBLE (PRECISION BUG)", "pill-red"), doubleResult);
        doubleBox.getStyleClass().add("before-card");

        VBox moneyBox = new VBox(6, UiComponents.pill("IMMUTABLE MONEY (EXACT)", "pill-emerald"), moneyResult);
        moneyBox.getStyleClass().add("after-card");

        GridPane results = UiComponents.twoColumnGrid(14, 0);
        results.add(doubleBox, 0, 0);
        results.add(moneyBox, 1, 0);

        VBox card = new VBox(12, title, controls, results);
        card.getStyleClass().add("card");
        return card;
    }

    private VBox buildInvariantStressTesterCard() {
        Label title = new Label("2. Try Breaking the Account Rules");
        title.getStyleClass().add("card-title");

        sandboxSummary.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 13.5px; -fx-font-weight: bold;");

        FlowPane buttons = new FlowPane(9, 9);

        Button validDep = new Button("Valid Deposit +$100");
        validDep.getStyleClass().add("btn-primary");
        validDep.setOnAction(e -> trigger(() -> {
            sandboxAccount.deposit(Money.usd(100.00));
            return "ALLOWED: Deposited $100.00 -> New Balance: " + sandboxAccount.getBalance();
        }));

        Button negDep = new Button("Deposit -$50 (Invalid)");
        negDep.getStyleClass().add("btn-danger");
        negDep.setOnAction(e -> trigger(() -> {
            sandboxAccount.deposit(Money.usd(-50.00));
            return "Unexpected";
        }));

        Button overdraw = new Button("Withdraw $99,999 (Overdraw)");
        overdraw.getStyleClass().add("btn-danger");
        overdraw.setOnAction(e -> trigger(() -> {
            sandboxAccount.withdraw(Money.usd(99999.00));
            return "Unexpected";
        }));

        Button freezeTest = new Button("Withdraw While Frozen");
        freezeTest.getStyleClass().add("btn-amber");
        freezeTest.setOnAction(e -> trigger(() -> {
            sandboxAccount.freeze();
            try {
                sandboxAccount.withdraw(Money.usd(10.00));
                return "Unexpected";
            } finally {
                sandboxAccount.activate();
            }
        }));

        Button closeTest = new Button("Close Non-Zero Account");
        closeTest.getStyleClass().add("btn-amber");
        closeTest.setOnAction(e -> trigger(() -> {
            sandboxAccount.close();
            return "Unexpected";
        }));

        Button tamperTest = new Button("Tamper: Clear Ledger");
        tamperTest.getStyleClass().add("btn-purple");
        tamperTest.setOnAction(e -> trigger(() -> {
            sandboxAccount.getTransactions().clear();
            return "Unexpected";
        }));

        buttons.getChildren().addAll(validDep, negDep, overdraw, freezeTest, closeTest, tamperTest);

        stressOutput.setWrapText(true);
        stressOutput.setStyle("-fx-font-size: 13px; -fx-font-weight: 600; -fx-text-fill: #475569;");

        VBox card = new VBox(
                12, title, sandboxSummary, buttons, stressOutput,
                UiComponents.fieldLabel("Read-Only Transaction Ledger (protected by List.copyOf):"),
                ledgerArea);
        card.getStyleClass().add("card");
        return card;
    }

    @FunctionalInterface
    private interface ActionSupplier {
        String execute();
    }

    private void trigger(ActionSupplier action) {
        try {
            String msg = action.execute();
            stressOutput.setText(msg);
            stressOutput.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #047857;");
            state.appendLog("[ENCAPSULATION] " + msg);
        } catch (BankException ex) {
            String msg = "BLOCKED by " + ex.getClass().getSimpleName()
                    + " [" + ex.getErrorCode() + "] -> " + ex.getMessage();
            stressOutput.setText(msg);
            stressOutput.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #B91C1C;");
            state.appendLog("[GUARD] " + msg);
        } catch (UnsupportedOperationException ex) {
            String msg = "BLOCKED by Defensive Copy -> External code cannot clear() the private ledger!";
            stressOutput.setText(msg);
            stressOutput.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #5B21B6;");
            state.appendLog("[DEFENSIVE-COPY] " + msg);
        }
        refreshSandbox();
    }

    private void refreshSandbox() {
        sandboxSummary.setText("Account: " + sandboxAccount);
        StringBuilder sb = new StringBuilder();
        for (Transaction txn : sandboxAccount.getTransactions()) {
            sb.append(txn.formatLine()).append("\n");
        }
        ledgerArea.setText(sb.toString());
    }
}
