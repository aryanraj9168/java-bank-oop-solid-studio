package com.bank.ui;

import com.bank.abstraction.EmailNotificationService;
import com.bank.abstraction.FileAccountRepository;
import com.bank.abstraction.InMemoryAccountRepository;
import com.bank.abstraction.InterestPolicy;
import com.bank.abstraction.LoanEligible;
import com.bank.abstraction.SmsNotificationService;
import com.bank.abstraction.Withdrawable;
import com.bank.encapsulation.Money;
import com.bank.inheritance.Account;
import com.bank.inheritance.CurrentAccount;
import com.bank.inheritance.FixedDepositAccount;
import com.bank.inheritance.SalaryAccount;
import com.bank.inheritance.SavingsAccount;
import com.bank.inheritance.WithdrawableAccount;
import com.bank.polymorphism.CurrentInterestPolicy;
import com.bank.polymorphism.SalaryInterestPolicy;
import com.bank.polymorphism.SavingsInterestPolicy;
import com.bank.relationships.ATM;
import com.bank.relationships.Bank;
import com.bank.solid.dip.BankBeforeDIP;
import com.bank.solid.isp.ATMBefore;
import com.bank.solid.lsp.BrokenFixedDepositAccount;
import com.bank.solid.lsp.ImmutableRectangle;
import com.bank.solid.lsp.ImmutableSquare;
import com.bank.solid.lsp.Rectangle;
import com.bank.solid.lsp.Shape;
import com.bank.solid.lsp.Square;
import com.bank.solid.ocp.InterestCalculatorOld;
import com.bank.solid.srp.BankAccountMessy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Clean 5-tab SOLID Principles Studio with plain-English takeaways, symmetric 50/50
 * Before vs. After comparisons, live execution buttons, and an LSP visual canvas.
 */
public final class SolidStudioView {

    private final StudioState state;
    private final VBox root;
    private TabPane solidTabs;
    private Button lspRunButton;

    public SolidStudioView(StudioState state) {
        this.state = state;
        this.root = buildView();
    }

    public Node getNode() {
        return root;
    }

    private VBox buildView() {
        VBox container = new VBox(14);
        container.getStyleClass().add("workspace-pane");

        solidTabs = new TabPane(
                buildSrpTab(),
                buildOcpTab(),
                buildLspTab(),
                buildIspTab(),
                buildDipTab());
        solidTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        container.getChildren().addAll(
                UiComponents.sectionBanner(
                        "SOLID DESIGN",
                        "pill-emerald",
                        "SOLID Principles: Before vs. After",
                        "Pick any of the 5 principles below to see the problem in messy code (red) next to the clean SOLID fix (green), and run both live."),
                solidTabs);
        return container;
    }

    public void showLspComparison() {
        if (solidTabs != null) {
            solidTabs.getSelectionModel().select(2);
        }
        if (lspRunButton != null) {
            lspRunButton.fire();
        }
    }

    private Tab buildSrpTab() {
        TextArea beforeOut = UiComponents.codeArea(
                """
                BankAccountMessy does 4 unrelated jobs:
                  1. Balance & validation
                  2. Database saving (saveToDatabase)
                  3. Sending emails & printing logs
                  4. Formatting statements

                Editing email text can accidentally break withdraw().""",
                8);
        TextArea afterOut = UiComponents.codeArea(
                """
                Split into 4 focused classes:
                  1. Account -> balance rules only
                  2. AccountRepository -> storage
                  3. NotificationService -> alerts
                  4. StatementFormatter -> statement layout

                Each class has exactly one reason to change.""",
                8);

        Button runBtn = new Button("Run Live Comparison");
        runBtn.getStyleClass().add("btn-primary");
        runBtn.setOnAction(e -> {
            BankAccountMessy messy = new BankAccountMessy("MESSY-1", "jane@bank.com", 500.0);
            messy.deposit(150.0);
            messy.withdraw(75.0);
            beforeOut.setText(
                    "RAN BankAccountMessy:\n"
                            + "  deposit(150) & withdraw(75) secretly triggered:\n"
                            + "   - DB save + Email send + Console log\n"
                            + "  Balance: $" + messy.getBalance() + "\n"
                            + "  Hard to unit test without hitting DB/Email.");

            SavingsAccount clean =
                    new SavingsAccount("ACC-1001", "Jane Doe", "jane@bank.com", Money.usd(500.00));
            InMemoryAccountRepository repo = new InMemoryAccountRepository();
            clean.deposit(Money.usd(150.00), "Paycheck");
            clean.withdraw(Money.usd(75.00), "Groceries");
            repo.save(clean);
            afterOut.setText(
                    "RAN Refactored SRP Classes:\n"
                            + "  SavingsAccount handled balance cleanly (no hidden I/O)\n"
                            + "  InMemoryAccountRepository saved it separately\n"
                            + "  Balance: " + clean.getBalance()
                            + " (" + clean.getTransactions().size() + " ledger entries)\n"
                            + "  Easy to test and modify independently!");
            state.appendLog("[SOLID-SRP] Ran Before vs. After SRP comparison.");
        });

        return wrapComparisonTab(
                "S - SRP",
                "Single Responsibility: A class should have only one job and one reason to change.",
                "BankAccountMessy (4 Jobs Mixed)", beforeOut,
                "4 Focused Collaborator Classes", afterOut,
                runBtn, null);
    }

    private Tab buildOcpTab() {
        TextArea beforeOut = UiComponents.codeArea(
                """
                InterestCalculatorOld uses hardcoded if/else checks:
                  if ("SAVINGS") ... else if ("CURRENT") ...

                Adding 'SALARY' or a promo rate requires editing
                and retesting the existing calculator class.""",
                8);
        TextArea afterOut = UiComponents.codeArea(
                """
                Bank.applyInterest(Account, InterestPolicy) accepts any
                policy class or lambda.

                Add SalaryPolicy or a 6% Festive Bonus without ever
                modifying Bank.java!""",
                8);

        Button runBtn = new Button("Run Live Comparison");
        runBtn.getStyleClass().add("btn-primary");
        runBtn.setOnAction(e -> {
            InterestCalculatorOld oldCalc = new InterestCalculatorOld();
            StringBuilder b = new StringBuilder("RAN InterestCalculatorOld:\n");
            b.append("  SAVINGS ($1000) -> $").append(oldCalc.calculateInterest("SAVINGS", 1000.0)).append("\n");
            b.append("  CURRENT ($2000) -> $").append(oldCalc.calculateInterest("CURRENT", 2000.0)).append("\n");
            try {
                oldCalc.calculateInterest("SALARY", 3000.0);
            } catch (IllegalArgumentException ex) {
                b.append("  SALARY  ($3000) -> CRASH: ").append(ex.getMessage());
            }
            beforeOut.setText(b.toString());

            Bank bank = new Bank(new InMemoryAccountRepository(), new EmailNotificationService());
            SavingsAccount sav = new SavingsAccount("SAV-O", "Alice", "alice@bank.com", Money.usd(1000));
            CurrentAccount cur = new CurrentAccount("CUR-O", "Bob", "bob@bank.com", Money.usd(2000));
            SalaryAccount sal = new SalaryAccount("SAL-O", "Carol", "carol@bank.com", Money.usd(3000));

            Money i1 = bank.applyInterest(sav, new SavingsInterestPolicy());
            Money i2 = bank.applyInterest(cur, new CurrentInterestPolicy());
            Money i3 = bank.applyInterest(sal, new SalaryInterestPolicy());
            Money i4 = bank.applyInterest(sal, InterestPolicy.fixedRate("Festive Promo", 0.06));

            afterOut.setText(
                    "RAN Bank + InterestPolicy Strategies (0 edits to Bank):\n"
                            + "  Savings (4%) -> +" + i1 + "  |  Current (1%) -> +" + i2 + "\n"
                            + "  Salary  (5%) -> +" + i3 + "  |  NEW Festive (6%) -> +" + i4 + "\n"
                            + "  Final Salary balance: " + sal.getBalance());
            state.appendLog("[SOLID-OCP] Ran InterestCalculatorOld vs. InterestPolicy strategies.");
        });

        return wrapComparisonTab(
                "O - OCP",
                "Open/Closed: Open for adding new features, closed for editing working code.",
                "InterestCalculatorOld (Rigid if/else)", beforeOut,
                "Pluggable InterestPolicy Strategies", afterOut,
                runBtn, null);
    }

    private Tab buildLspTab() {
        TextArea beforeOut = UiComponents.codeArea(
                """
                1) Square extends mutable Rectangle:
                   setWidth(10); setHeight(20) gives area 400 (not 200!).
                2) BrokenFixedDepositAccount implements Withdrawable
                   and crashes at runtime when withdraw() is called.""",
                7);
        TextArea afterOut = UiComponents.codeArea(
                """
                1) ImmutableRectangle & ImmutableSquare both implement Shape.
                2) FixedDepositAccount extends Account directly (never
                   assignable to WithdrawableAccount -> safe at compile time).""",
                7);

        Canvas lspCanvas = new Canvas(600, 112);
        drawLspGeometry(lspCanvas, 0.0, false);

        Button runBtn = new Button("Run Live Comparison");
        this.lspRunButton = runBtn;
        runBtn.getStyleClass().add("btn-primary");
        runBtn.setOnAction(e -> {
            Rectangle brokenRect = new Square();
            brokenRect.setWidth(10);
            brokenRect.setHeight(20);

            StringBuilder b = new StringBuilder();
            b.append("Geometry: Rectangle r = new Square(); setWidth(10); setHeight(20)\n");
            b.append("  Expected 200 -> Actual ").append(brokenRect.getArea()).append(" (CONTRACT BROKEN)\n\n");
            b.append("Banking: List<Withdrawable> with BrokenFixedDepositAccount:\n");
            List<Withdrawable> badList = List.of(
                    new SavingsAccount("SAV-B", "Alice", "a@b.com", Money.usd(1000)),
                    new BrokenFixedDepositAccount("FD-BAD", Money.usd(5000)));
            for (Withdrawable w : badList) {
                try {
                    w.withdraw(Money.usd(100));
                    b.append("  [OK] ").append(w.getClass().getSimpleName()).append("\n");
                } catch (UnsupportedOperationException ex) {
                    b.append("  [CRASH] ").append(ex.getMessage()).append("\n");
                }
            }
            beforeOut.setText(b.toString());

            Shape cleanRect = new ImmutableRectangle(10, 20);
            Shape cleanSq = new ImmutableSquare(10);
            List<WithdrawableAccount> safeList = List.of(
                    new SavingsAccount("SAV-OK", "Alice", "a@b.com", Money.usd(1000)),
                    new CurrentAccount("CUR-OK", "Bob", "b@b.com", Money.usd(2000)));

            StringBuilder a = new StringBuilder();
            a.append("Geometry: ImmutableRectangle(10,20)=").append(cleanRect.getArea())
                    .append(" | ImmutableSquare(10)=").append(cleanSq.getArea()).append("\n\n");
            a.append("Banking: List<WithdrawableAccount> (all succeed cleanly):\n");
            for (WithdrawableAccount acc : safeList) {
                acc.withdraw(Money.usd(100));
                a.append("  [OK] ").append(acc.getAccountId()).append(" -> ").append(acc.getBalance()).append("\n");
            }
            FixedDepositAccount fd = new FixedDepositAccount("FD-SAFE", "Dave", "d@b.com", Money.usd(5000), 12);
            a.append("  [LOCKED] ").append(fd.getAccountId()).append(" stays safely out of Withdrawable.");
            afterOut.setText(a.toString());

            drawLspGeometry(lspCanvas, 0.0, false);
            animateLspExpansion(lspCanvas);
            UiAnimations.pulse(beforeOut);
            UiAnimations.pulse(afterOut);
            state.appendLog("[SOLID-LSP] Ran Geometry & Banking LSP comparison.");
        });

        HBox canvasWrap = new HBox(lspCanvas);
        canvasWrap.setAlignment(Pos.CENTER);
        canvasWrap.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 10; -fx-padding: 6; -fx-border-color: #CBD5E1; -fx-border-radius: 10;");

        return wrapComparisonTab(
                "L - LSP",
                "Liskov Substitution: A subclass must safely replace its parent without surprising crashes.",
                "Mutable Square & BrokenFixedDeposit", beforeOut,
                "Immutable Shape & WithdrawableAccount", afterOut,
                runBtn, canvasWrap);
    }

    private void animateLspExpansion(Canvas canvas) {
        final long durationNanos = 650_000_000L;
        final long[] startNanos = {-1L};
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (startNanos[0] < 0) {
                    startNanos[0] = now;
                }
                double raw = Math.min(1.0, (double) (now - startNanos[0]) / durationNanos);
                // Smooth cubic ease-out so the square visibly expands from 10x20 -> 20x20
                double eased = 1.0 - Math.pow(1.0 - raw, 3);
                drawLspGeometry(canvas, eased, raw >= 1.0);
                if (raw >= 1.0) {
                    stop();
                }
            }
        };
        timer.start();
    }

    private void drawLspGeometry(Canvas canvas, double progress, boolean finished) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));

        // Left: Animated Square expanding from width=36 (10) -> width=72 (20)
        double currentWidth = 36.0 + (36.0 * progress);
        int liveWidthUnits = (int) Math.round(10 + 10 * progress);
        int liveArea = liveWidthUnits * 20;

        gc.setFill(Color.web("#991B1B"));
        gc.fillText("BEFORE: Square extends Rectangle", 12, 18);
        gc.setFill(Color.web("#FEE2E2"));
        gc.fillRect(16, 28, currentWidth, 72);
        gc.setStroke(Color.web("#DC2626"));
        gc.setLineWidth(2);
        gc.strokeRect(16, 28, currentWidth, 72);
        gc.setStroke(Color.web("#475569"));
        gc.setLineDashes(4);
        gc.strokeRect(16, 28, 36, 72);
        gc.setLineDashes(0);
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        gc.setFill(Color.web("#991B1B"));
        gc.fillText(
                finished ? "Actual: 20x20 = 400! (Broken)"
                        : (progress > 0 ? "Growing: " + liveWidthUnits + "x20 = " + liveArea
                                : "Dashed = expected 10x20 (200)"),
                100, 60);
        gc.fillText("setHeight(20) overwrote width!", 100, 80);

        // Right: Clean Shape
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#065F46"));
        gc.fillText("AFTER: Immutable Shape Interface", 315, 18);
        gc.setFill(Color.web("#D1FAE5"));
        gc.fillRect(322, 28, 36, 72);
        gc.setStroke(Color.web("#059669"));
        gc.strokeRect(322, 28, 36, 72);
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12));
        gc.setFill(Color.web("#065F46"));
        gc.fillText("Rect = 200", 366, 68);

        gc.setFill(Color.web("#DBEAFE"));
        gc.fillRect(455, 46, 36, 36);
        gc.setStroke(Color.web("#2563EB"));
        gc.strokeRect(455, 46, 36, 36);
        gc.setFill(Color.web("#1E40AF"));
        gc.fillText("Square = 100", 500, 68);
    }

    private Tab buildIspTab() {
        TextArea beforeOut = UiComponents.codeArea(
                """
                BankServiceFat forces EVERY class to implement all 5 methods:
                  deposit, withdraw, transfer, printStatement, applyForLoan

                ATMBefore is forced to throw UnsupportedOperationException
                for 3 methods an ATM doesn't even do!""",
                8);
        TextArea afterOut = UiComponents.codeArea(
                """
                Split into 5 small, focused interfaces:
                  Depositable, Withdrawable, Transferable,
                  StatementProvider, LoanEligible

                ATM only implements Depositable & Withdrawable.
                Only SalaryAccount implements LoanEligible.""",
                8);

        Button runBtn = new Button("Run Live Comparison");
        runBtn.getStyleClass().add("btn-primary");
        runBtn.setOnAction(e -> {
            ATMBefore fatAtm = new ATMBefore(2000.0);
            StringBuilder b = new StringBuilder("RAN ATMBefore (implements BankServiceFat):\n");
            try {
                fatAtm.transfer(100.0, "SAV-001");
            } catch (UnsupportedOperationException ex) {
                b.append("  transfer()       -> CRASH: ").append(ex.getMessage()).append("\n");
            }
            try {
                fatAtm.printStatement();
            } catch (UnsupportedOperationException ex) {
                b.append("  printStatement() -> CRASH: ").append(ex.getMessage()).append("\n");
            }
            try {
                fatAtm.applyForLoan(5000.0);
            } catch (UnsupportedOperationException ex) {
                b.append("  applyForLoan()   -> CRASH: ").append(ex.getMessage());
            }
            beforeOut.setText(b.toString());

            ATM cleanAtm = new ATM("ATM-ISP", Money.usd(2000.0));
            cleanAtm.deposit(Money.usd(300.0));
            cleanAtm.withdraw(Money.usd(150.0));
            SavingsAccount sav = new SavingsAccount("SAV-I", "Alice", "a@b.com", Money.usd(1000));
            SalaryAccount sal = new SalaryAccount("SAL-I", "Carol", "c@b.com", Money.usd(2500));

            afterOut.setText(
                    "RAN Segregated Interfaces:\n"
                            + "  ATM (Depositable + Withdrawable) -> " + cleanAtm + "\n"
                            + "  SavingsAccount LoanEligible? " + (sav instanceof LoanEligible) + "\n"
                            + "  SalaryAccount  LoanEligible? " + (sal instanceof LoanEligible) + "\n"
                            + "  " + sal.applyForLoan(Money.usd(5000.0)));
            state.appendLog("[SOLID-ISP] Ran ATMBefore vs. segregated ATM & SalaryAccount.");
        });

        return wrapComparisonTab(
                "I - ISP",
                "Interface Segregation: Prefer small, role-specific interfaces over one giant interface.",
                "BankServiceFat & ATMBefore", beforeOut,
                "5 Small Capability Interfaces", afterOut,
                runBtn, null);
    }

    private Tab buildDipTab() {
        TextArea beforeOut = UiComponents.codeArea(
                """
                BankBeforeDIP creates its storage directly with 'new':
                  private final InMemoryAccountRepository repo = new ...();

                You cannot switch to CSV File, SQL, or a mock repository
                without editing BankBeforeDIP.""",
                8);
        TextArea afterOut = UiComponents.codeArea(
                """
                Bank accepts interfaces in its constructor:
                  new Bank(AccountRepository, NotificationService)

                Swap In-Memory <-> CSV File and Email <-> SMS freely
                (also try the top-bar Storage & Alerts pills!).""",
                8);

        Button runBtn = new Button("Run Live Comparison");
        runBtn.getStyleClass().add("btn-primary");
        runBtn.setOnAction(e -> {
            BankBeforeDIP rigid = new BankBeforeDIP();
            rigid.openAccount(new SavingsAccount("RIGID-1", "Alice", "a@b.com", Money.usd(500)));
            beforeOut.setText(
                    "RAN BankBeforeDIP:\n"
                            + "  Stored " + rigid.listAccounts().size() + " account only in memory.\n"
                            + "  Tightly locked to InMemoryAccountRepository.");

            Path tempCsv = null;
            try {
                Bank memBank = new Bank(new InMemoryAccountRepository(), new EmailNotificationService());
                memBank.openAccount(new SavingsAccount("MEM-1", "Alice", "alice@bank.com", Money.usd(1000)));

                tempCsv = Files.createTempFile("bank-fx-dip-", ".csv");
                Bank fileBank = new Bank(new FileAccountRepository(tempCsv), new SmsNotificationService());
                fileBank.openAccount(new SavingsAccount("CSV-1", "Carol", "carol@bank.com", Money.usd(3000)));
                fileBank.openAccount(new CurrentAccount("CSV-2", "Dave", "dave@bank.com", Money.usd(1800)));

                StringBuilder a = new StringBuilder("RAN Bank with Injected Dependencies (0 edits to Bank):\n");
                a.append("  1) In-Memory + Email -> ").append(memBank.listAccounts().size()).append(" account\n");
                a.append("  2) UTF-8 CSV File + SMS -> reloaded accounts:\n");
                for (Account acc : fileBank.listAccounts()) {
                    a.append("     ").append(acc.getSummary()).append("\n");
                }
                afterOut.setText(a.toString());
                state.appendLog("[SOLID-DIP] Ran In-Memory/Email vs. CSV File/SMS injection swap.");
            } catch (Exception ex) {
                afterOut.setText("Error: " + ex.getMessage());
            } finally {
                if (tempCsv != null) {
                    try {
                        Files.deleteIfExists(tempCsv);
                    } catch (Exception ignored) {
                        // Best effort cleanup
                    }
                }
            }
        });

        return wrapComparisonTab(
                "D - DIP",
                "Dependency Inversion: High-level code should depend on interfaces, not concrete classes.",
                "BankBeforeDIP (Hardcoded 'new')", beforeOut,
                "Bank (Constructor Dependency Injection)", afterOut,
                runBtn, null);
    }

    private Tab wrapComparisonTab(
            String tabLabel,
            String plainTakeaway,
            String beforeTitle,
            TextArea beforeArea,
            String afterTitle,
            TextArea afterArea,
            Button runButton,
            Node extraVisual) {

        VBox beforeCard = new VBox(
                8,
                UiComponents.pill("BEFORE (PROBLEM)", "pill-red"),
                UiComponents.fieldLabel(beforeTitle),
                beforeArea);
        beforeCard.getStyleClass().add("before-card");

        VBox afterCard = new VBox(
                8,
                UiComponents.pill("AFTER (CLEAN SOLID)", "pill-emerald"),
                UiComponents.fieldLabel(afterTitle),
                afterArea);
        afterCard.getStyleClass().add("after-card");

        GridPane sideBySide = UiComponents.twoColumnGrid(14, 0);
        sideBySide.add(beforeCard, 0, 0);
        sideBySide.add(afterCard, 1, 0);

        Label takeawayLbl = new Label(plainTakeaway);
        takeawayLbl.getStyleClass().add("card-title");
        takeawayLbl.setStyle("-fx-font-size: 13.5px;");
        takeawayLbl.setWrapText(true);
        HBox.setHgrow(takeawayLbl, Priority.ALWAYS);

        HBox topRow = new HBox(12, takeawayLbl, runButton);
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(12, topRow, sideBySide);
        if (extraVisual != null) {
            content.getChildren().add(extraVisual);
        }
        content.getStyleClass().add("card");

        return new Tab(tabLabel, content);
    }
}
