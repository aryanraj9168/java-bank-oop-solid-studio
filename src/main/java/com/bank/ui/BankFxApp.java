package com.bank.ui;

import com.bank.app.BankApp;
import com.bank.encapsulation.Money;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import javax.imageio.ImageIO;

/**
 * Main JavaFX 21 desktop application for Bank - Java OOP &amp; SOLID Studio.
 *
 * <p>Features screen-fit sizing, smooth view transitions, Light/Dark theme switching,
 * live DIP storage/notifier swaps, collapsible color-coded activity log, and Close controls.
 */
public class BankFxApp extends Application {

    private final StudioState state = new StudioState();
    private final Map<String, Button> navButtons = new LinkedHashMap<>();
    private final Map<String, Node> views = new LinkedHashMap<>();

    private final BorderPane mainArea = new BorderPane();
    private final ScrollPane centerScroll = new ScrollPane();
    private final Label headerTitle = new Label("Overview & Accounts");
    private final Label headerSubtitle = new Label("Manage accounts and explore Java OOP & SOLID concepts step by step");
    private final Button storageToggleBtn = new Button();
    private final Button notifierToggleBtn = new Button();
    private final Button themeToggleBtn = new Button("Dark Mode");
    private final Button logToggleBtn = new Button("Show Activity Log");

    private DashboardView dashboardView;
    private SolidStudioView solidStudioView;
    private PatternsConcurrencyView patternsView;
    private VBox consoleDock;
    private boolean consoleVisible = false;
    private Stage primaryStage;
    private Scene mainScene;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        dashboardView = new DashboardView(state);
        solidStudioView = new SolidStudioView(state);
        patternsView = new PatternsConcurrencyView(state);

        views.put("dashboard", dashboardView.getNode());
        views.put("encapsulation", new EncapsulationLabView(state).getNode());
        views.put("abstraction", new AbstractionLabView(state).getNode());
        views.put("inheritance", new InheritancePolymorphismView(state).getNode());
        views.put("relationships", new RelationshipsAtmView(state).getNode());
        views.put("solid", solidStudioView.getNode());
        views.put("patterns", patternsView.getNode());

        centerScroll.setFitToWidth(true);
        centerScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        centerScroll.getStyleClass().add("workspace-scroll");

        consoleDock = buildConsoleDock();

        mainArea.setTop(buildTopBar());
        mainArea.setCenter(centerScroll);
        mainArea.setBottom(null);

        BorderPane root = new BorderPane();
        root.setLeft(buildSidebar());
        root.setCenter(mainArea);

        state.addChangeListener(this::refreshHeaderPills);
        refreshHeaderPills();
        switchView("dashboard", "Overview & Accounts",
                "Try banking actions below or pick any OOP / SOLID topic from the left menu", false);

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double width = Math.min(1200, Math.max(900, screen.getWidth() * 0.90));
        double height = Math.min(750, Math.max(600, screen.getHeight() * 0.88));

        mainScene = new Scene(root, width, height);
        applyThemeStylesheet();

        stage.setTitle("Bank - Java OOP & SOLID Studio");
        stage.setMinWidth(Math.min(860, screen.getWidth() * 0.80));
        stage.setMinHeight(Math.min(580, screen.getHeight() * 0.78));
        stage.setScene(mainScene);
        stage.setX(screen.getMinX() + (screen.getWidth() - width) / 2.0);
        stage.setY(screen.getMinY() + (screen.getHeight() - height) / 2.0);
        stage.show();

        List<String> rawArgs = getParameters().getRaw();
        if (rawArgs.size() >= 2 && "--capture-screenshots".equals(rawArgs.get(0))) {
            runScreenshotCaptureSequence(Path.of(rawArgs.get(1)));
        }
    }

    private void runScreenshotCaptureSequence(Path outputDir) {
        try {
            Files.createDirectories(outputDir);
        } catch (IOException e) {
            throw new RuntimeException("Unable to create screenshot directory: " + outputDir, e);
        }

        // Seed two realistic live transactions so Undo/Redo & Activity Log look rich
        state.deposit("SAV-001", Money.usd(250.00), "Paycheck");
        state.transfer("SAL-001", "CUR-001", Money.usd(400.00), "Monthly budget");

        // 1. Capture Light Mode Dashboard (after staggered KPI entrance completes)
        runAfter(800, () -> {
            saveScenePng(outputDir.resolve("dashboard-light.png"));

            // 2. Switch to Dark Mode + Live Charts + Activity Log expanded (scrolled to show Live Charts!)
            toggleTheme();
            dashboardView.selectActionTab(3);
            toggleConsole();
            runAfter(600, () -> {
                centerScroll.setVvalue(1.0);
                runAfter(250, () -> {
                    saveScenePng(outputDir.resolve("dashboard-dark-charts.png"));

                    // 3. Switch to Light Mode + SOLID Studio (L - LSP Canvas animated to completion)
                    toggleTheme();
                    toggleConsole();
                    switchView("solid", "SOLID Principles (Before vs. After)",
                            "Compare messy code vs. clean SOLID architecture across SRP, OCP, LSP, ISP, and DIP", false);
                    solidStudioView.showLspComparison();
                    runAfter(950, () -> {
                        saveScenePng(outputDir.resolve("solid-lsp-canvas.png"));

                        // 4. Switch to Dark Mode + Patterns & Concurrency Lab with Fraud Alert + 1,000 Transfers
                        toggleTheme();
                        switchView("patterns", "Design Patterns & Concurrency",
                                "Command Undo/Redo, Observer Fraud Monitor, Multi-Currency & Deadlock-Free Locks", false);
                        patternsView.runDemoSimulations();
                        runAfter(1000, () -> {
                            centerScroll.setVvalue(0.85);
                            runAfter(200, () -> {
                                saveScenePng(outputDir.resolve("patterns-concurrency.png"));
                                System.out.println("Captured 4 screenshots cleanly into " + outputDir.toAbsolutePath());
                                closeApplication();
                            });
                        });
                    });
                });
            });
        });
    }

    private void runAfter(double millis, Runnable action) {
        PauseTransition pause = new PauseTransition(Duration.millis(millis));
        pause.setOnFinished(e -> action.run());
        pause.play();
    }

    private void saveScenePng(Path targetFile) {
        WritableImage fxImage = mainScene.snapshot(null);
        int w = (int) Math.round(fxImage.getWidth());
        int h = (int) Math.round(fxImage.getHeight());
        BufferedImage awtImage = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        PixelReader reader = fxImage.getPixelReader();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                awtImage.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        try {
            ImageIO.write(awtImage, "png", targetFile.toFile());
        } catch (IOException e) {
            throw new RuntimeException("Failed to write screenshot " + targetFile, e);
        }
    }

    private VBox buildSidebar() {
        Label logo = new Label("BK");
        logo.getStyleClass().add("brand-logo");

        Label title = new Label("Bank");
        title.getStyleClass().add("brand-title");
        Label subtitle = new Label("Java OOP & SOLID Guide");
        subtitle.getStyleClass().add("brand-subtitle");

        HBox brandBox = new HBox(11, logo, new VBox(2, title, subtitle));
        brandBox.setAlignment(Pos.CENTER_LEFT);
        brandBox.getStyleClass().add("brand-box");

        Label startLbl = new Label("START HERE");
        startLbl.getStyleClass().add("nav-section-label");

        Button dashBtn = createNavButton(
                "dashboard", "Overview & Accounts",
                "Overview & Accounts",
                "Live accounts, Undo/Redo transactions, live charts & CSV/TXT export");

        Label oopLbl = new Label("JAVA OOP CONCEPTS");
        oopLbl.getStyleClass().add("nav-section-label");

        Button encBtn = createNavButton(
                "encapsulation", "1. Encapsulation",
                "Encapsulation & Data Safety",
                "Private fields, exact BigDecimal Money, status guards, and custom exceptions");
        Button absBtn = createNavButton(
                "abstraction", "2. Abstraction",
                "Abstraction & Java 21 Features",
                "Interfaces, lambdas, default/static methods, sealed events, and Builder pattern");
        Button inhBtn = createNavButton(
                "inheritance", "3. Inheritance & Poly",
                "Inheritance & Polymorphism",
                "Clickable class hierarchy, method overloading, and runtime dynamic dispatch");
        Button relBtn = createNavButton(
                "relationships", "4. Relationships & ATM",
                "Object Relationships & ATM",
                "Composition (Customer -> Address), Aggregation (Bank), and ATM with PIN security");

        Label archLbl = new Label("ARCHITECTURE & PATTERNS");
        archLbl.getStyleClass().add("nav-section-label");

        Button solidBtn = createNavButton(
                "solid", "5. SOLID Principles",
                "SOLID Principles (Before vs. After)",
                "Compare messy code vs. clean SOLID architecture across SRP, OCP, LSP, ISP, and DIP");
        Button patternsBtn = createNavButton(
                "patterns", "6. Patterns & Concurrency",
                "Design Patterns & Concurrency",
                "Command Undo/Redo, Observer Fraud Monitor, Multi-Currency & Deadlock-Free Locks");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        logToggleBtn.getStyleClass().add("sidebar-action-btn");
        logToggleBtn.setOnAction(e -> toggleConsole());

        Button sidebarCloseBtn = new Button("Close Application");
        sidebarCloseBtn.getStyleClass().add("sidebar-close-btn");
        sidebarCloseBtn.setOnAction(e -> closeApplication());

        VBox bottomControls = new VBox(8, logToggleBtn, sidebarCloseBtn);

        VBox sidebar = new VBox(
                brandBox,
                startLbl, dashBtn,
                oopLbl, encBtn, absBtn, inhBtn, relBtn,
                archLbl, solidBtn, patternsBtn,
                spacer, bottomControls);
        sidebar.getStyleClass().add("sidebar");
        return sidebar;
    }

    private Button createNavButton(String key, String label, String pageTitle, String pageSubtitle) {
        Button btn = new Button(label);
        btn.getStyleClass().add("nav-btn");
        btn.setOnAction(e -> switchView(key, pageTitle, pageSubtitle, true));
        navButtons.put(key, btn);
        return btn;
    }

    private HBox buildTopBar() {
        headerTitle.getStyleClass().add("top-bar-title");
        headerSubtitle.getStyleClass().add("top-bar-subtitle");
        VBox titleStack = new VBox(2, headerTitle, headerSubtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        storageToggleBtn.getStyleClass().add("btn-di-pill");
        storageToggleBtn.setMinWidth(Region.USE_PREF_SIZE);
        storageToggleBtn.setTooltip(new Tooltip("Swap between In-Memory and UTF-8 CSV File storage (DIP)"));
        storageToggleBtn.setOnAction(e -> state.toggleStorageBackend());

        notifierToggleBtn.getStyleClass().add("btn-di-pill");
        notifierToggleBtn.setMinWidth(Region.USE_PREF_SIZE);
        notifierToggleBtn.setTooltip(new Tooltip("Swap between Email and SMS alerts (DIP)"));
        notifierToggleBtn.setOnAction(e -> state.toggleNotificationChannel());

        themeToggleBtn.getStyleClass().add("btn-outline");
        themeToggleBtn.setMinWidth(Region.USE_PREF_SIZE);
        themeToggleBtn.setTooltip(new Tooltip("Switch between Light and Dark theme"));
        themeToggleBtn.setOnAction(e -> toggleTheme());

        Button runAllBtn = new Button("Run Demo");
        runAllBtn.getStyleClass().add("btn-outline");
        runAllBtn.setMinWidth(Region.USE_PREF_SIZE);
        runAllBtn.setTooltip(new Tooltip("Run all 7 OOP, SOLID & Pattern console demos"));
        runAllBtn.setOnAction(e -> runFullConsoleShowcaseInModal());

        Button closeBtn = new Button("Close");
        closeBtn.getStyleClass().add("btn-close-header");
        closeBtn.setMinWidth(Region.USE_PREF_SIZE);
        closeBtn.setTooltip(new Tooltip("Close Bank Studio"));
        closeBtn.setOnAction(e -> closeApplication());

        headerTitle.setMinWidth(Region.USE_PREF_SIZE);
        titleStack.setMinWidth(180);
        HBox.setHgrow(titleStack, Priority.SOMETIMES);

        HBox topBar = new HBox(
                8, titleStack, spacer, storageToggleBtn, notifierToggleBtn, themeToggleBtn, runAllBtn, closeBtn);
        topBar.getStyleClass().add("top-bar");
        return topBar;
    }

    private VBox buildConsoleDock() {
        Label consoleTitle = new Label("LIVE ACTIVITY LOG (ALERTS, EVENTS, UNDO/REDO & FRAUD MONITOR)");
        consoleTitle.setStyle("-fx-text-fill: #6EE7B7; -fx-font-size: 11.5px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button clearBtn = new Button("Clear");
        clearBtn.setStyle(
                "-fx-background-color: #1E293B; -fx-text-fill: #E2E8F0; -fx-font-size: 11.5px; -fx-padding: 3 10 3 10; -fx-background-radius: 6; -fx-cursor: hand;");
        clearBtn.setOnAction(e -> state.getConsoleLogs().clear());

        Button hideBtn = new Button("Hide");
        hideBtn.setStyle(
                "-fx-background-color: #1E293B; -fx-text-fill: #E2E8F0; -fx-font-size: 11.5px; -fx-padding: 3 10 3 10; -fx-background-radius: 6; -fx-cursor: hand;");
        hideBtn.setOnAction(e -> toggleConsole());

        HBox header = new HBox(8, consoleTitle, spacer, clearBtn, hideBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        ListView<String> logList = new ListView<>(state.getConsoleLogs());
        logList.getStyleClass().add("console-list");
        logList.setPrefHeight(115);
        logList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (isSelected()) {
                        setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold;");
                    } else if (item.contains("[ERROR]")
                            || item.contains("[EXCEPTION]")
                            || item.contains("[GUARD]")
                            || item.contains("[ISP-GUARD]")
                            || item.contains("[ATM-ERROR]")
                            || item.contains("[FRAUD-ALERT]")) {
                        setStyle("-fx-text-fill: #FCA5A5; -fx-font-weight: bold;");
                    } else if (item.contains("[EMAIL]") || item.contains("[SMS]")) {
                        setStyle("-fx-text-fill: #7DD3FC;");
                    } else if (item.contains("[DIP-SWAP]")
                            || item.contains("[SEALED-EVENT]")
                            || item.contains("[COMMAND-")) {
                        setStyle("-fx-text-fill: #C4B5FD;");
                    } else if (item.contains("[SHOWCASE]")
                            || item.contains("[SOLID-")
                            || item.contains("[LOAN]")
                            || item.contains("[CONCURRENCY]")
                            || item.contains("[EXPORT]")
                            || item.contains("[POLYMORPHISM]")
                            || item.contains("[INHERITANCE]")
                            || item.contains("[ENCAPSULATION]")) {
                        setStyle("-fx-text-fill: #6EE7B7;");
                    } else {
                        setStyle("-fx-text-fill: #E2E8F0;");
                    }
                }
            }
        });

        VBox dock = new VBox(6, header, logList);
        dock.getStyleClass().add("terminal-console");
        return dock;
    }

    private void toggleTheme() {
        state.setDarkMode(!state.isDarkMode());
        applyThemeStylesheet();
        if (mainScene != null) {
            UiAnimations.crossfade(mainScene.getRoot());
        }
        themeToggleBtn.setText(state.isDarkMode() ? "Light Mode" : "Dark Mode");
        state.appendLog("[THEME] Switched UI theme -> " + (state.isDarkMode() ? "Dark Mode" : "Light Mode"));
    }

    private void applyThemeStylesheet() {
        if (mainScene == null) {
            return;
        }
        mainScene.getStylesheets().clear();
        var css = getClass().getResource(UiComponents.stylesheetPath(state.isDarkMode()));
        if (css != null) {
            mainScene.getStylesheets().add(css.toExternalForm());
        }
    }

    private void toggleConsole() {
        consoleVisible = !consoleVisible;
        if (consoleVisible) {
            mainArea.setBottom(consoleDock);
            logToggleBtn.setText("Hide Activity Log");
            FadeTransition fade = new FadeTransition(Duration.millis(180), consoleDock);
            fade.setFromValue(0.0);
            fade.setToValue(1.0);
            fade.play();
        } else {
            mainArea.setBottom(null);
            logToggleBtn.setText("Show Activity Log");
        }
    }

    private void switchView(String key, String title, String subtitle, boolean animate) {
        Node view = views.get(key);
        if (view == null) {
            return;
        }
        centerScroll.setContent(view);
        centerScroll.setVvalue(0);
        headerTitle.setText(title);
        headerSubtitle.setText(subtitle);

        for (Map.Entry<String, Button> entry : navButtons.entrySet()) {
            entry.getValue().getStyleClass().remove("nav-btn-active");
            if (entry.getKey().equals(key)) {
                entry.getValue().getStyleClass().add("nav-btn-active");
            }
        }

        if (animate) {
            UiAnimations.fadeSlideIn(view, 0);
        }
    }

    private void refreshHeaderPills() {
        storageToggleBtn.setText("Storage: " + state.getStorageLabel());
        notifierToggleBtn.setText("Alerts: " + state.getNotificationChannelName());
    }

    private void runFullConsoleShowcaseInModal() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            BankApp.runAllDemos();
        } finally {
            System.setOut(originalOut);
        }
        String output = buffer.toString(StandardCharsets.UTF_8);
        state.appendLog("[SHOWCASE] Ran all 7 OOP, SOLID & Pattern console demos.");
        UiComponents.showStatementModal(
                "Bank - Full OOP, SOLID & Patterns Demo Output", output, state.isDarkMode());
    }

    private void closeApplication() {
        if (primaryStage != null) {
            primaryStage.close();
        }
        Platform.exit();
    }
}
