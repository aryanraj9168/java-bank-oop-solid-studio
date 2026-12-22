package com.bank.ui;

import com.bank.abstraction.Withdrawable;
import com.bank.encapsulation.AccountStateException;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.CurrentAccount;
import com.bank.inheritance.FixedDepositAccount;
import com.bank.inheritance.SalaryAccount;
import com.bank.inheritance.SavingsAccount;
import com.bank.polymorphism.BankingOperations;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Clean interactive explorer for Inheritance (Multilevel &amp; Hierarchical) and
 * Polymorphism (Compile-Time Overloading &amp; Runtime Dynamic Dispatch).
 */
public final class InheritancePolymorphismView {

    private final StudioState state;
    private final VBox root;
    private final TextArea classInspector = UiComponents.codeArea("", 7);
    private final TextArea polyOutput = UiComponents.codeArea("", 7);
    private final List<VBox> umlNodes = new ArrayList<>();

    public InheritancePolymorphismView(StudioState state) {
        this.state = state;
        this.root = buildView();
    }

    public Node getNode() {
        return root;
    }

    private VBox buildView() {
        VBox container = new VBox(15);
        container.getStyleClass().add("workspace-pane");

        container.getChildren().addAll(
                UiComponents.sectionBanner(
                        "PILLARS 3 & 4",
                        "pill-blue",
                        "What are Inheritance & Polymorphism?",
                        "Inheritance lets account types share common code cleanly; Polymorphism lets one method name work across different inputs (overloading) and different account types (overriding)."),
                buildHierarchyCard(),
                buildPolymorphismCard());
        return container;
    }

    private VBox buildHierarchyCard() {
        Label title = new Label("1. Click Any Class to Inspect How Inheritance Works");
        title.getStyleClass().add("card-title");

        VBox accountNode = createUmlNode(
                "Account (abstract)",
                "Base class for all accounts",
                "pill-slate",
                """
                Account (abstract base class)
                - Implements: Depositable, StatementProvider
                - Shared state: accountId, ownerName, ownerEmail, balance, status, transactions
                - final Template Methods: deposit(), applyPeriodicCycle() (subclasses cannot skip validation)
                - Access modifiers: private fields, protected helper hooks, package-private receiveTransfer()
                - Subclasses override: getAccountType(), calculateInterest(), calculateFee()""");

        VBox withdrawableNode = createUmlNode(
                "WithdrawableAccount (abstract)",
                "Multilevel tier -> adds withdraw & transfer",
                "pill-blue",
                """
                WithdrawableAccount (extends Account)
                - Implements: Withdrawable, Transferable
                - Why a middle tier? Only withdrawable accounts inherit withdraw() and transferTo().
                - FixedDepositAccount skips this tier completely -> prevents invalid early withdrawals at compile time!
                - Subclasses override: getAvailableForWithdrawal()""");

        VBox fdNode = createUmlNode(
                "FixedDepositAccount",
                "Direct child of Account (Locked Term)",
                "pill-amber",
                """
                FixedDepositAccount (extends Account directly)
                - Does NOT implement Withdrawable (locked until maturityDate!)
                - Earns 7.0% interest, $0 fee
                - Special method: withdrawAtMaturity(LocalDate) releases payout on or after maturity""");

        VBox savNode = createUmlNode(
                "SavingsAccount",
                "Min Balance $100 | 4% Interest",
                "pill-emerald",
                """
                SavingsAccount (Account -> WithdrawableAccount -> SavingsAccount)
                - Constructor chaining via this(...) sets default $100.00 minimum balance
                - Overrides getAvailableForWithdrawal() to keep $100.00 protected
                - 4.0% interest, $0.00 monthly fee""");

        VBox curNode = createUmlNode(
                "CurrentAccount",
                "$500 Overdraft | 1% Interest",
                "pill-blue",
                """
                CurrentAccount (Account -> WithdrawableAccount -> CurrentAccount)
                - Constructor chaining via this(...) sets default $500.00 overdraft limit
                - Overrides getAvailableForWithdrawal() to allow balance + $500.00 overdraft
                - 1.0% interest, $10.00 monthly fee (waived at >= $2,500.00)""");

        VBox salNode = createUmlNode(
                "SalaryAccount",
                "5% Interest | + LoanEligible",
                "pill-purple",
                """
                SalaryAccount (Account -> WithdrawableAccount -> SalaryAccount)
                - Also implements LoanEligible (up to 5x current balance)
                - $0 minimum balance, 5.0% interest, $0 monthly fee""");

        HBox tier1 = new HBox(accountNode);
        tier1.setAlignment(Pos.CENTER);

        Label down1 = UiComponents.pill("extends (Hierarchical)", "pill-slate");
        HBox sep1 = new HBox(down1);
        sep1.setAlignment(Pos.CENTER);

        HBox tier2 = new HBox(18, withdrawableNode, fdNode);
        tier2.setAlignment(Pos.CENTER);

        Label down2 = UiComponents.pill("extends WithdrawableAccount (Multilevel)", "pill-blue");
        HBox sep2 = new HBox(down2);
        sep2.setAlignment(Pos.CENTER);

        FlowPane tier3 = new FlowPane(12, 10, savNode, curNode, salNode);
        tier3.setAlignment(Pos.CENTER);

        VBox tree = new VBox(8, tier1, sep1, tier2, sep2, tier3);
        tree.setAlignment(Pos.CENTER);

        selectNode(accountNode, """
                Account (abstract base class)
                - Implements: Depositable, StatementProvider
                - Shared state: accountId, ownerName, ownerEmail, balance, status, transactions
                - final Template Methods: deposit(), applyPeriodicCycle() (subclasses cannot skip validation)
                - Access modifiers: private fields, protected helper hooks, package-private receiveTransfer()
                - Subclasses override: getAccountType(), calculateInterest(), calculateFee()""");

        VBox card = new VBox(12, title, tree, UiComponents.fieldLabel("Class Details:"), classInspector);
        card.getStyleClass().add("card");
        return card;
    }

    private VBox createUmlNode(String name, String subtitle, String badgeClass, String details) {
        Label tag = UiComponents.pill(name.contains("abstract") ? "ABSTRACT" : "CONCRETE", badgeClass);
        Label nameLbl = new Label(name);
        nameLbl.getStyleClass().add("card-title");
        nameLbl.setStyle("-fx-font-size: 13px;");
        Label subLbl = new Label(subtitle);
        subLbl.getStyleClass().add("card-subtitle");
        subLbl.setStyle("-fx-font-size: 11.5px;");

        VBox node = new VBox(4, tag, nameLbl, subLbl);
        node.getStyleClass().add("uml-node");
        UiAnimations.attachHoverLift(node);
        node.setOnMouseClicked(e -> {
            selectNode(node, details);
            UiAnimations.pulse(node);
            UiAnimations.fadeSlideIn(classInspector, 0);
        });
        umlNodes.add(node);
        return node;
    }

    private void selectNode(VBox selected, String details) {
        for (VBox other : umlNodes) {
            other.getStyleClass().remove("uml-node-selected");
        }
        selected.getStyleClass().add("uml-node-selected");
        classInspector.setText(details);
    }

    private VBox buildPolymorphismCard() {
        Label title = new Label("2. Try Polymorphism Live");
        title.getStyleClass().add("card-title");

        // Left: Overloading (Compile-Time)
        ComboBox<String> overloadMode = new ComboBox<>();
        overloadMode.getItems().addAll(
                "By Email  -> findAccounts(list, String)",
                "By Type   -> findAccounts(list, Class)",
                "By Min $  -> findAccounts(list, Money)");
        overloadMode.setValue("By Email  -> findAccounts(list, String)");
        overloadMode.setMaxWidth(Double.MAX_VALUE);

        TextField paramField = new TextField("alice@bank.com");
        overloadMode.setOnAction(e -> {
            String val = overloadMode.getValue();
            if (val.startsWith("By Email")) {
                paramField.setText("alice@bank.com");
            } else if (val.startsWith("By Type")) {
                paramField.setText("SAVINGS");
            } else {
                paramField.setText("2000.00");
            }
        });

        Button searchBtn = new Button("Run Overloaded Search");
        searchBtn.getStyleClass().add("btn-blue");
        searchBtn.setOnAction(e -> runOverloadSearch(overloadMode.getValue(), paramField.getText().trim()));

        VBox leftBox = new VBox(
                8,
                UiComponents.pill("COMPILE-TIME (OVERLOADING)", "pill-blue"),
                new Label("Same method name findAccounts(), 3 different parameter types:"),
                overloadMode,
                paramField,
                searchBtn);

        // Right: Dynamic Dispatch (Runtime)
        Button cycleBtn = new Button("Run Monthly Cycle on List<Account>");
        cycleBtn.getStyleClass().add("btn-primary");
        cycleBtn.setMaxWidth(Double.MAX_VALUE);
        cycleBtn.setOnAction(e -> runAccountCycleDispatch());

        Button withdrawBtn = new Button("Withdraw $50 from List<Withdrawable> (Accounts + ATM)");
        withdrawBtn.getStyleClass().add("btn-purple");
        withdrawBtn.setMaxWidth(Double.MAX_VALUE);
        withdrawBtn.setOnAction(e -> runWithdrawableDispatch());

        Button fdBtn = new Button("Test FixedDeposit Maturity Date Lock");
        fdBtn.getStyleClass().add("btn-amber");
        fdBtn.setMaxWidth(Double.MAX_VALUE);
        fdBtn.setOnAction(e -> runFixedDepositMaturityDemo());

        VBox rightBox = new VBox(
                8,
                UiComponents.pill("RUNTIME (OVERRIDING / DISPATCH)", "pill-emerald"),
                new Label("One loop runs different behavior per concrete object:"),
                cycleBtn,
                withdrawBtn,
                fdBtn);

        GridPane split = UiComponents.twoColumnGrid(18, 0);
        split.add(leftBox, 0, 0);
        split.add(rightBox, 1, 0);

        polyOutput.setText("Click any button above to see compile-time overloading or runtime dynamic dispatch in action.");

        VBox card = new VBox(12, title, split, UiComponents.fieldLabel("Result Output:"), polyOutput);
        card.getStyleClass().add("card");
        return card;
    }

    private void runOverloadSearch(String mode, String input) {
        try {
            List<Account> all = state.getBank().listAccounts();
            List<Account> matches;
            if (mode.startsWith("By Email")) {
                matches = BankingOperations.findAccounts(all, input);
            } else if (mode.startsWith("By Type")) {
                Class<? extends Account> clazz = switch (input.toUpperCase()) {
                    case "SAVINGS" -> SavingsAccount.class;
                    case "CURRENT" -> CurrentAccount.class;
                    case "SALARY" -> SalaryAccount.class;
                    case "FIXED_DEPOSIT", "FD" -> FixedDepositAccount.class;
                    default -> throw new IllegalArgumentException(
                            "Enter SAVINGS, CURRENT, SALARY, or FIXED_DEPOSIT");
                };
                matches = BankingOperations.findAccounts(all, clazz);
            } else {
                matches = BankingOperations.findAccounts(all, Money.usd(input));
            }

            StringBuilder sb = new StringBuilder();
            sb.append("OVERLOADED METHOD: ").append(mode).append("  |  Input: ").append(input).append("\n");
            sb.append("Found ").append(matches.size()).append(" matching account(s):\n");
            for (Account acc : matches) {
                sb.append("  ").append(acc.getSummary()).append("\n");
            }
            polyOutput.setText(sb.toString());
            state.appendLog("[OVERLOADING] " + mode + " -> " + matches.size() + " match(es)");
        } catch (Exception ex) {
            polyOutput.setText("Error: " + ex.getMessage());
        }
    }

    private void runAccountCycleDispatch() {
        List<Account> accounts = state.getBank().listAccounts();
        Map<String, Money> before = new LinkedHashMap<>();
        for (Account acc : accounts) {
            before.put(acc.getAccountId(), acc.getBalance());
        }
        state.runPeriodicCycleForAll();

        StringBuilder sb = new StringBuilder();
        sb.append("RUNTIME DISPATCH: Each account ran its own calculateInterest() and calculateFee():\n");
        for (Account acc : state.getBank().listAccounts()) {
            Money prev = before.getOrDefault(acc.getAccountId(), Money.ZERO);
            sb.append(String.format(
                    "  %-8s [%-13s]  %10s  -->  %10s%n",
                    acc.getAccountId(), acc.getAccountType(), prev, acc.getBalance()));
        }
        polyOutput.setText(sb.toString());
    }

    private void runWithdrawableDispatch() {
        List<Withdrawable> targets = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (Account acc : state.getBank().listAccounts()) {
            if (acc instanceof Withdrawable w) {
                targets.add(w);
                labels.add(acc.getAccountId() + " (" + acc.getAccountType() + ")");
            }
        }
        targets.add(state.getAtm());
        labels.add(state.getAtm().getTerminalId() + " (ATM)");

        try {
            BankingOperations.withdrawFromAll(targets, Money.usd(50.00));
            for (Account acc : state.getBank().listAccounts()) {
                state.saveAccount(acc);
            }
            StringBuilder sb = new StringBuilder();
            sb.append("INTERFACE POLYMORPHISM: Withdrew $50.00 uniformly across Accounts AND ATM:\n");
            for (int i = 0; i < targets.size(); i++) {
                sb.append("  [OK] ").append(labels.get(i)).append(" -> ").append(targets.get(i)).append("\n");
            }
            sb.append("FixedDepositAccount was automatically excluded because it is not Withdrawable.");
            polyOutput.setText(sb.toString());
            state.appendLog("[POLYMORPHISM] Withdrew $50.00 across " + targets.size() + " Withdrawable objects.");
        } catch (Exception ex) {
            polyOutput.setText("Stopped by account rule: " + ex.getMessage());
        }
    }

    private void runFixedDepositMaturityDemo() {
        FixedDepositAccount demoFd = new FixedDepositAccount(
                "FD-DEMO", "Dave", "dave@bank.com", Money.usd(5000.00), 12, LocalDate.of(2026, 1, 1));
        StringBuilder sb = new StringBuilder();
        sb.append("FIXED DEPOSIT LIFECYCLE CHECK:\n");
        sb.append("  Is FixedDepositAccount Withdrawable? -> ").append(demoFd instanceof Withdrawable).append("\n");
        try {
            demoFd.withdrawAtMaturity(LocalDate.of(2026, 6, 15));
        } catch (AccountStateException e) {
            sb.append("  Attempt on 2026-06-15 -> BLOCKED: ").append(e.getMessage()).append("\n");
        }
        Money payout = demoFd.withdrawAtMaturity(LocalDate.of(2027, 1, 1));
        sb.append("  Attempt on 2027-01-01 -> RELEASED: ").append(payout)
                .append(" (AccountStatus = ").append(demoFd.getStatus().getLabel()).append(")\n");
        polyOutput.setText(sb.toString());
        state.appendLog("[INHERITANCE] Verified FixedDeposit maturity payout rule.");
    }
}
