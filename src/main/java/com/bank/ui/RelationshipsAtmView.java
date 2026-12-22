package com.bank.ui;

import com.bank.encapsulation.BankException;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.WithdrawableAccount;
import com.bank.patterns.PinAuthenticator;
import com.bank.relationships.Address;
import com.bank.relationships.Customer;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Clean 50/50 interactive view showing Composition (Customer -> Address),
 * Aggregation (Bank -> Customers), and Association (ATM -> Account with SHA-256 PIN lockout).
 */
public final class RelationshipsAtmView {

    private final StudioState state;
    private final VBox root;

    private final ComboBox<String> atmAccountBox = new ComboBox<>();
    private final PasswordField pinField = new PasswordField();
    private final Label atmScreenLabel = new Label();
    private VBox atmScreen;
    private final Label atmCashBadge = new Label();
    private final TextField atmAmountField = new TextField("100.00");

    public RelationshipsAtmView(StudioState state) {
        this.state = state;
        this.root = buildView();
        state.addChangeListener(this::refresh);
        refresh();
    }

    public Node getNode() {
        return root;
    }

    private VBox buildView() {
        VBox container = new VBox(15);
        container.getStyleClass().add("workspace-pane");

        GridPane split = UiComponents.twoColumnGrid(16, 0);
        split.add(buildCustomersCard(), 0, 0);
        split.add(buildAtmCard(), 1, 0);

        container.getChildren().addAll(
                UiComponents.sectionBanner(
                        "OBJECT RELATIONSHIPS",
                        "pill-amber",
                        "How Objects Connect: Composition, Aggregation & Association",
                        "Composition = strong ownership (Customer owns Address). Aggregation = loose collection (Bank manages Customers). Association = uses-a collaboration (ATM serves an Account with SHA-256 PIN security)."),
                split);
        return container;
    }

    private VBox buildCustomersCard() {
        Label title = new Label("Customers & Addresses (Composition + Aggregation)");
        title.getStyleClass().add("card-title");

        ListView<Customer> customerList = new ListView<>(state.getCustomers());
        customerList.setPrefHeight(180);
        customerList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Customer c, boolean empty) {
                super.updateItem(c, empty);
                if (empty || c == null) {
                    setText(null);
                } else {
                    setText(c.getFullName() + " (" + c.getCustomerId() + ")  -  " + c.getEmail()
                            + "\nAddress: " + c.getAddress());
                }
            }
        });

        TextField idField = new TextField("CUST-05");
        TextField nameField = new TextField("Maya Lin");
        TextField emailField = new TextField("maya@bank.com");
        TextField streetField = new TextField("700 Emerald Park");
        TextField cityField = new TextField("San Francisco");

        CheckBox chainedCheck = new CheckBox("Use default branch address (3-arg constructor chaining)");
        chainedCheck.setOnAction(e -> {
            boolean chained = chainedCheck.isSelected();
            streetField.setDisable(chained);
            cityField.setDisable(chained);
        });

        GridPane form = UiComponents.twoColumnGrid(10, 8);
        form.add(new VBox(4, UiComponents.fieldLabel("Customer ID"), idField), 0, 0);
        form.add(new VBox(4, UiComponents.fieldLabel("Full Name"), nameField), 1, 0);
        form.add(new VBox(4, UiComponents.fieldLabel("Email"), emailField), 0, 1, 2, 1);
        form.add(new VBox(4, UiComponents.fieldLabel("Street"), streetField), 0, 2);
        form.add(new VBox(4, UiComponents.fieldLabel("City"), cityField), 1, 2);

        Label formMsg = new Label();
        formMsg.setWrapText(true);

        Button addBtn = new Button("Register Customer in Bank");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> {
            try {
                Customer customer = chainedCheck.isSelected()
                        ? new Customer(idField.getText(), nameField.getText(), emailField.getText())
                        : new Customer(
                                idField.getText(),
                                nameField.getText(),
                                emailField.getText(),
                                new Address(streetField.getText(), cityField.getText(), "94105", "USA"));
                state.registerCustomer(customer);
                formMsg.setText("Added " + customer.getFullName() + " (" + customer.getAddress() + ")");
                formMsg.setStyle("-fx-text-fill: #10B981; -fx-font-weight: bold;");
                idField.setText("CUST-0" + (state.getCustomers().size() + 1));
            } catch (Exception ex) {
                formMsg.setText("Error: " + ex.getMessage());
                formMsg.setStyle("-fx-text-fill: #EF4444; -fx-font-weight: bold;");
            }
        });

        VBox card = new VBox(11, title, customerList, chainedCheck, form, addBtn, formMsg);
        card.getStyleClass().add("card");
        return card;
    }

    private VBox buildAtmCard() {
        Label title = new Label("Bank ATM (" + state.getAtm().getTerminalId() + ")");
        title.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 16px;");

        Label subtitle = new Label("Association + ISP + SHA-256 PIN Security (Demo PIN: 1234 — 3 wrong tries freeze account)");
        subtitle.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");
        subtitle.setWrapText(true);

        atmCashBadge.getStyleClass().addAll("pill", "pill-emerald");

        HBox topRow = new HBox(10, title, atmCashBadge);
        topRow.setAlignment(Pos.CENTER_LEFT);

        atmScreenLabel.getStyleClass().add("atm-screen-text");
        atmScreenLabel.setWrapText(true);
        atmScreenLabel.setText("WELCOME TO BANK ATM.\nSelect an account, verify PIN (1234), and transact.");

        atmScreen = new VBox(atmScreenLabel);
        atmScreen.getStyleClass().add("atm-screen");
        atmScreen.setMinHeight(100);

        Label accLbl = new Label("Select Account:");
        accLbl.setStyle("-fx-text-fill: #E2E8F0; -fx-font-weight: bold;");
        atmAccountBox.setMaxWidth(Double.MAX_VALUE);

        Label pinLbl = new Label("Security PIN (Demo: 1234):");
        pinLbl.setStyle("-fx-text-fill: #E2E8F0; -fx-font-weight: bold;");
        pinField.setText("1234");
        pinField.setPromptText("Enter 4-digit PIN");

        Label amtLbl = new Label("Cash Amount ($):");
        amtLbl.setStyle("-fx-text-fill: #E2E8F0; -fx-font-weight: bold;");

        FlowPane presets = new FlowPane(8, 8);
        for (String preset : new String[] {"50.00", "100.00", "200.00", "500.00"}) {
            Button chip = new Button("$" + preset.replace(".00", ""));
            chip.getStyleClass().add("btn-outline");
            chip.setOnAction(e -> atmAmountField.setText(preset));
            presets.getChildren().add(chip);
        }

        Button withdrawBtn = new Button("Withdraw Cash");
        withdrawBtn.getStyleClass().add("btn-primary");
        withdrawBtn.setMaxWidth(Double.MAX_VALUE);
        withdrawBtn.setOnAction(e -> executeAtmAction(true));

        Button depositBtn = new Button("Deposit Cash");
        depositBtn.getStyleClass().add("btn-blue");
        depositBtn.setMaxWidth(Double.MAX_VALUE);
        depositBtn.setOnAction(e -> executeAtmAction(false));

        HBox buttons = new HBox(10, withdrawBtn, depositBtn);
        HBox.setHgrow(withdrawBtn, Priority.ALWAYS);
        HBox.setHgrow(depositBtn, Priority.ALWAYS);

        VBox card = new VBox(
                10, topRow, subtitle, atmScreen, accLbl, atmAccountBox,
                pinLbl, pinField, amtLbl, atmAmountField, presets, buttons);
        card.getStyleClass().add("atm-card");
        return card;
    }

    private void executeAtmAction(boolean isWithdrawal) {
        String id = atmAccountBox.getValue();
        if (id == null) {
            atmScreenLabel.setText("Please select an account first.");
            return;
        }
        try {
            Account acc = state.getBank().getAccount(id);
            if (!state.verifyAtmPin(acc, pinField.getText())) {
                UiAnimations.shakeError(pinField);
                UiAnimations.shakeError(atmScreen);
                int fails = state.getPinFailedAttempts(id);
                if (fails >= PinAuthenticator.MAX_FAILED_ATTEMPTS) {
                    String msg = "SECURITY LOCKOUT: 3 failed PIN attempts!\nAccount " + id
                            + " has been automatically FROZEN.\nUnfreeze it from Dashboard -> Account Tools.";
                    atmScreenLabel.setText(msg);
                    state.appendLog("[GUARD] ATM PIN lockout automatically FROZE account " + id);
                } else {
                    String msg = "INVALID PIN (" + fails + "/" + PinAuthenticator.MAX_FAILED_ATTEMPTS
                            + " attempts). Account will freeze on 3rd failure!";
                    atmScreenLabel.setText(msg);
                    state.appendLog("[ATM-ERROR] " + msg);
                }
                return;
            }

            Money amt = Money.usd(atmAmountField.getText().trim());
            if (isWithdrawal) {
                if (!(acc instanceof WithdrawableAccount withdrawable)) {
                    String msg = "DENIED: " + acc.getAccountType() + " (" + id
                            + ") does not allow ATM withdrawals (LSP / ISP).";
                    atmScreenLabel.setText(msg);
                    state.appendLog("[ATM] " + msg);
                    return;
                }
                state.atmWithdraw(withdrawable, amt);
                UiAnimations.pulse(atmScreen);
                atmScreenLabel.setText("PIN VERIFIED | DISPENSED: " + amt
                        + "\nAccount: " + id + "  ->  Balance: " + acc.getBalance()
                        + "\nATM Cash Left: " + state.getAtm().getCashOnHand());
            } else {
                state.atmDeposit(acc, amt);
                UiAnimations.pulse(atmScreen);
                atmScreenLabel.setText("PIN VERIFIED | DEPOSITED: " + amt
                        + "\nAccount: " + id + "  ->  Balance: " + acc.getBalance()
                        + "\nATM Cash Total: " + state.getAtm().getCashOnHand());
            }
        } catch (BankException ex) {
            atmScreenLabel.setText("DECLINED [" + ex.getErrorCode() + "]\n" + ex.getMessage());
            state.appendLog("[ATM-ERROR] " + ex.getMessage());
        } catch (Exception ex) {
            atmScreenLabel.setText("ERROR: " + ex.getMessage());
        }
    }

    private void refresh() {
        atmCashBadge.setText("Cash: " + state.getAtm().getCashOnHand());
        String prev = atmAccountBox.getValue();
        var ids = state.getAccounts().stream().map(Account::getAccountId).toList();
        atmAccountBox.getItems().setAll(ids);
        if (prev != null && ids.contains(prev)) {
            atmAccountBox.setValue(prev);
        } else if (!ids.isEmpty()) {
            atmAccountBox.setValue(ids.get(0));
        }
    }
}
