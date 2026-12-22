package com.bank.ui;

import com.bank.abstraction.AccountEvent;
import com.bank.abstraction.InterestPolicy;
import com.bank.abstraction.NotificationService;
import com.bank.abstraction.StatementFormatter;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import java.time.Instant;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Clean 2x2 symmetric lab explaining Abstraction &amp; Modern Java 21 OOP:
 * Functional interfaces, interface default/static helpers, sealed events, and Builder.
 */
public final class AbstractionLabView {

    private final StudioState state;
    private final VBox root;
    private final ComboBox<String> statementAccountBox = new ComboBox<>();
    private final TextField footerField = new TextField("Built with StatementFormatter.Builder");
    private final TextArea statementPreview = UiComponents.codeArea("", 9);

    public AbstractionLabView(StudioState state) {
        this.state = state;
        this.root = buildView();
        state.addChangeListener(this::refreshAccounts);
        refreshAccounts();
    }

    public Node getNode() {
        return root;
    }

    private VBox buildView() {
        VBox container = new VBox(15);
        container.getStyleClass().add("workspace-pane");

        GridPane grid = UiComponents.twoColumnGrid(14, 14);
        grid.add(buildFunctionalInterfaceCard(), 0, 0);
        grid.add(buildInterfaceDefaultStaticCard(), 1, 0);
        grid.add(buildSealedEventCard(), 0, 1);
        grid.add(buildBuilderCard(), 1, 1);

        container.getChildren().addAll(
                UiComponents.sectionBanner(
                        "PILLAR 2",
                        "pill-purple",
                        "What is Abstraction?",
                        "Hide implementation details behind clear contracts (interfaces & builders) so callers only care about WHAT an operation does, not HOW it is built."),
                grid);
        return container;
    }

    private VBox buildFunctionalInterfaceCard() {
        Label title = new Label("1. Functional Interface & Lambdas");
        title.getStyleClass().add("card-title");
        Label sub = new Label("Drag the slider to compute interest via a live Java lambda.");
        sub.getStyleClass().add("card-subtitle");

        TextField balanceField = new TextField("2500.00");
        balanceField.setPrefWidth(115);
        Slider rateSlider = new Slider(0.5, 15.0, 6.5);
        rateSlider.setShowTickLabels(true);
        rateSlider.setShowTickMarks(true);
        rateSlider.setMajorTickUnit(3.5);

        Label output = new Label();
        output.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #047857;");
        output.setWrapText(true);

        Runnable recalc = () -> {
            try {
                Money bal = Money.usd(balanceField.getText().trim());
                double rate = rateSlider.getValue() / 100.0;
                InterestPolicy lambda = b -> b.multiply(rate);
                InterestPolicy factory = InterestPolicy.fixedRate("Promo", rate);
                output.setText(String.format(
                        "Rate: %.1f%%  ->  Lambda: %s  |  Factory: %s",
                        rate * 100.0, lambda.calculate(bal), factory.calculate(bal)));
            } catch (Exception ex) {
                output.setText("Enter a valid numeric balance.");
            }
        };
        recalc.run();

        balanceField.textProperty().addListener((o, a, b) -> recalc.run());
        rateSlider.valueProperty().addListener((o, a, b) -> recalc.run());

        HBox balRow = new HBox(8, UiComponents.fieldLabel("Balance ($):"), balanceField);
        balRow.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(10, title, sub, balRow, rateSlider, output);
        card.getStyleClass().add("card");
        return card;
    }

    private VBox buildInterfaceDefaultStaticCard() {
        Label title = new Label("2. Default & Static Interface Methods");
        title.getStyleClass().add("card-title");
        Label sub = new Label("NotificationService provides shared masking and alert formatting.");
        sub.getStyleClass().add("card-subtitle");

        TextField emailField = new TextField("alice.johnson@bank.com");
        TextField msgField = new TextField("Wire transfer verified");
        Label maskedPreview = new Label();
        maskedPreview.setStyle("-fx-font-family: Consolas, monospace; -fx-font-size: 13px; -fx-text-fill: #1E40AF; -fx-font-weight: bold;");

        Runnable updateMask = () -> maskedPreview.setText(
                "Masked Privacy Output: " + NotificationService.maskEmail(emailField.getText()));
        updateMask.run();
        emailField.textProperty().addListener((o, a, b) -> updateMask.run());

        Button sendBtn = new Button("Send Formatted Alert");
        sendBtn.getStyleClass().add("btn-blue");
        sendBtn.setOnAction(e -> state.getNotificationService()
                .sendFormattedAlert(emailField.getText(), "Alert", msgField.getText()));

        VBox card = new VBox(9, title, sub, emailField, maskedPreview, msgField, sendBtn);
        card.getStyleClass().add("card");
        return card;
    }

    private VBox buildSealedEventCard() {
        Label title = new Label("3. Sealed Events & Switch Matching (Java 21)");
        title.getStyleClass().add("card-title");
        Label sub = new Label("Only 4 event record types are permitted by AccountEvent.");
        sub.getStyleClass().add("card-subtitle");

        Button emitDep = new Button("+ Deposit");
        emitDep.getStyleClass().add("btn-primary");
        emitDep.setOnAction(e -> state.recordEvent(
                new AccountEvent.DepositEvent("SAV-001", Money.usd(250), Instant.now())));

        Button emitTrf = new Button("+ Transfer");
        emitTrf.getStyleClass().add("btn-blue");
        emitTrf.setOnAction(e -> state.recordEvent(
                new AccountEvent.TransferEvent("SAV-001", "SAL-001", Money.usd(100), Instant.now())));

        Button emitInt = new Button("+ Interest");
        emitInt.getStyleClass().add("btn-purple");
        emitInt.setOnAction(e -> state.recordEvent(
                new AccountEvent.InterestEvent("FD-001", Money.usd(350), "FD 7.0%", Instant.now())));

        HBox btnRow = new HBox(8, emitDep, emitTrf, emitInt);

        ListView<AccountEvent> eventList = new ListView<>(state.getSealedEvents());
        eventList.setPrefHeight(175);
        eventList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(AccountEvent item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(AccountEvent.describe(item));
                }
            }
        });

        VBox card = new VBox(10, title, sub, btnRow, eventList);
        card.getStyleClass().add("card");
        return card;
    }

    private VBox buildBuilderCard() {
        Label title = new Label("4. Static Nested Builder Pattern");
        title.getStyleClass().add("card-title");
        Label sub = new Label("Customize an account statement step by step.");
        sub.getStyleClass().add("card-subtitle");

        statementAccountBox.setMaxWidth(Double.MAX_VALUE);
        statementAccountBox.setOnAction(e -> updateStatementPreview());
        footerField.textProperty().addListener((o, a, b) -> updateStatementPreview());

        HBox row = new HBox(8, UiComponents.fieldLabel("Account:"), statementAccountBox);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(statementAccountBox, Priority.ALWAYS);

        statementPreview.setWrapText(false);

        VBox card = new VBox(9, title, sub, row, footerField, statementPreview);
        card.getStyleClass().add("card");
        return card;
    }

    private void refreshAccounts() {
        String current = statementAccountBox.getValue();
        var ids = state.getAccounts().stream().map(Account::getAccountId).toList();
        statementAccountBox.getItems().setAll(ids);
        if (current != null && ids.contains(current)) {
            statementAccountBox.setValue(current);
        } else if (!ids.isEmpty()) {
            statementAccountBox.setValue(ids.get(0));
        }
        updateStatementPreview();
    }

    private void updateStatementPreview() {
        String id = statementAccountBox.getValue();
        if (id == null) {
            statementPreview.setText("");
            return;
        }
        state.getRepository().findById(id).ifPresent(acc -> {
            String formatted = StatementFormatter.builder(acc.getAccountId(), acc.getAccountType())
                    .ownerName(acc.getOwnerName())
                    .ownerEmail(acc.getOwnerEmail())
                    .status(acc.getStatus())
                    .balance(acc.getBalance())
                    .transactions(acc.getTransactions())
                    .footerNote(footerField.getText())
                    .build()
                    .format();
            statementPreview.setText(formatted);
        });
    }
}
