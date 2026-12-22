package com.bank.ui;

import com.bank.abstraction.LoanEligible;
import com.bank.abstraction.Transferable;
import com.bank.abstraction.Withdrawable;
import com.bank.inheritance.Account;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Shared styled UI helper factory for cards, badges, symmetric grids, modals, and file exports.
 */
public final class UiComponents {

    private UiComponents() {}

    public static VBox kpiCard(String title, Label valueLabel, Label metaLabel, String accentClass) {
        Label titleLbl = new Label(title.toUpperCase());
        titleLbl.getStyleClass().add("kpi-label");

        valueLabel.getStyleClass().add("kpi-value");
        metaLabel.getStyleClass().add("kpi-meta");
        metaLabel.setWrapText(true);

        VBox card = new VBox(5, titleLbl, valueLabel, metaLabel);
        card.getStyleClass().addAll("kpi-card", accentClass);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    public static VBox sectionBanner(String badgeText, String badgeStyle, String title, String plainExplanation) {
        Label badge = pill(badgeText, badgeStyle);
        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("concept-title");

        Label descLbl = new Label(plainExplanation);
        descLbl.getStyleClass().add("concept-desc");
        descLbl.setWrapText(true);

        HBox topRow = new HBox(10, badge, titleLbl);
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(5, topRow, descLbl);
        box.getStyleClass().add("concept-banner");
        return box;
    }

    public static GridPane twoColumnGrid(double hgap, double vgap) {
        GridPane grid = new GridPane();
        grid.setHgap(hgap);
        grid.setVgap(vgap);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        col1.setHgrow(Priority.ALWAYS);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        col2.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(col1, col2);
        return grid;
    }

    public static Label fieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.getStyleClass().add("field-label");
        return lbl;
    }

    public static Label pill(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().addAll("pill", styleClass);
        return label;
    }

    public static String accountTypePillStyle(String accountType) {
        return switch (accountType) {
            case "SAVINGS" -> "pill-emerald";
            case "CURRENT" -> "pill-blue";
            case "SALARY" -> "pill-purple";
            case "FIXED_DEPOSIT" -> "pill-amber";
            default -> "pill-slate";
        };
    }

    public static String capabilitiesSummary(Account account) {
        List<String> caps = new ArrayList<>();
        caps.add("Deposit");
        if (account instanceof Withdrawable) {
            caps.add("Withdraw");
        } else {
            caps.add("Locked Term");
        }
        if (account instanceof Transferable) {
            caps.add("Transfer");
        }
        if (account instanceof LoanEligible) {
            caps.add("Loan Eligible");
        }
        return String.join(" • ", caps);
    }

    public static TextArea codeArea(String text, int prefRows) {
        TextArea area = new TextArea(text);
        area.setEditable(false);
        area.setWrapText(true);
        area.setPrefRowCount(prefRows);
        area.getStyleClass().add("code-box");
        return area;
    }

    public static String stylesheetPath(boolean darkMode) {
        return darkMode ? "/com/bank/ui/styles-dark.css" : "/com/bank/ui/styles.css";
    }

    public static void showStatementModal(String title, String statementText, boolean darkMode) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(title);

        TextArea area = codeArea(statementText, 18);
        area.setWrapText(false);
        VBox.setVgrow(area, Priority.ALWAYS);

        Label exportStatus = new Label();
        exportStatus.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #10B981;");

        Button exportBtn = new Button("Export (.txt)");
        exportBtn.getStyleClass().add("btn-primary");
        exportBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Export Statement");
            chooser.setInitialFileName("bank-statement.txt");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files (*.txt)", "*.txt"));
            File chosen = chooser.showSaveDialog(dialog);
            if (chosen != null) {
                try {
                    Files.writeString(chosen.toPath(), statementText, StandardCharsets.UTF_8);
                    exportStatus.setText("Saved to " + chosen.getName());
                } catch (IOException ex) {
                    exportStatus.setText("Export failed: " + ex.getMessage());
                }
            }
        });

        Button closeBtn = new Button("Close");
        closeBtn.getStyleClass().add("btn-close-header");
        closeBtn.setOnAction(e -> dialog.close());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox footer = new HBox(10, exportStatus, spacer, exportBtn, closeBtn);
        footer.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(12, area, footer);
        root.setPadding(new Insets(16));
        root.getStyleClass().add("workspace-pane");

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double w = Math.min(760, screen.getWidth() * 0.80);
        double h = Math.min(500, screen.getHeight() * 0.78);

        Scene scene = new Scene(root, w, h);
        var cssUrl = UiComponents.class.getResource(stylesheetPath(darkMode));
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        dialog.setScene(scene);
        dialog.centerOnScreen();
        dialog.showAndWait();
    }

    public static String exportAccountsToCsv(Window ownerWindow, List<Account> accounts) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Accounts Portfolio to CSV");
        chooser.setInitialFileName("bank-accounts-export.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
        File chosen = chooser.showSaveDialog(ownerWindow);
        if (chosen == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("AccountId,AccountType,OwnerName,OwnerEmail,Balance,Status,Transactions\n");
        for (Account acc : accounts) {
            sb.append(acc.getAccountId()).append(",")
                    .append(acc.getAccountType()).append(",")
                    .append(acc.getOwnerName().replace(",", " ")).append(",")
                    .append(acc.getOwnerEmail()).append(",")
                    .append(acc.getBalance().getAmount().toPlainString()).append(",")
                    .append(acc.getStatus().name()).append(",")
                    .append(acc.getTransactions().size()).append("\n");
        }
        try {
            Files.writeString(chosen.toPath(), sb.toString(), StandardCharsets.UTF_8);
            return "Exported " + accounts.size() + " accounts to " + chosen.getAbsolutePath();
        } catch (IOException ex) {
            throw new IllegalStateException("CSV export failed: " + ex.getMessage(), ex);
        }
    }
}
