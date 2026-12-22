package com.bank.app;

import com.bank.abstraction.AbstractionDemo;
import com.bank.encapsulation.EncapsulationDemo;
import com.bank.inheritance.InheritanceDemo;
import com.bank.patterns.PatternsDemo;
import com.bank.polymorphism.PolymorphismDemo;
import com.bank.relationships.RelationshipsDemo;
import com.bank.solid.SolidDemo;
import java.util.Locale;
import java.util.Scanner;

/**
 * Main CLI entry point for the Bank Java OOP, SOLID &amp; Design Patterns Showcase.
 *
 * <p>Usage:
 * <ul>
 *   <li>{@code --demo} — runs all 7 showcase modules non-interactively.</li>
 *   <li>{@code --cli} — launches the interactive banking CLI directly.</li>
 *   <li>{@code --module <name>} — runs one module
 *       ({@code encapsulation}, {@code abstraction}, {@code inheritance},
 *       {@code polymorphism}, {@code relationships}, {@code solid}, {@code patterns}).</li>
 *   <li>(no args) — opens the interactive launcher menu.</li>
 * </ul>
 */
public class BankApp {

    public static void main(String[] args) {
        if (args.length > 0) {
            handleCliArgs(args);
            return;
        }
        runLauncherMenu();
    }

    private static void handleCliArgs(String[] args) {
        String flag = args[0].toLowerCase(Locale.ROOT);
        switch (flag) {
            case "--demo", "-d" -> runAllDemos();
            case "--cli", "-c" -> {
                try (Scanner scanner = new Scanner(System.in)) {
                    new InteractiveBankCli().start(scanner);
                }
            }
            case "--module", "-m" -> {
                if (args.length < 2) {
                    System.err.println(
                            "Specify a module: encapsulation | abstraction | inheritance | polymorphism | relationships | solid | patterns");
                    System.exit(1);
                }
                runModule(args[1]);
            }
            case "--help", "-h" -> printUsage();
            default -> {
                System.err.println("Unknown option: " + args[0]);
                printUsage();
                System.exit(1);
            }
        }
    }

    public static void runAllDemos() {
        System.out.println("############################################################");
        System.out.println("#      BANK - COMPLETE JAVA OOP, SOLID & PATTERNS DEMO     #");
        System.out.println("############################################################");
        EncapsulationDemo.run();
        AbstractionDemo.run();
        InheritanceDemo.run();
        PolymorphismDemo.run();
        RelationshipsDemo.run();
        SolidDemo.run();
        PatternsDemo.run();
        System.out.println("\n############################################################");
        System.out.println("#               ALL 7 SHOWCASE MODULES PASSED              #");
        System.out.println("############################################################");
    }

    private static void runModule(String moduleName) {
        switch (moduleName.toLowerCase(Locale.ROOT)) {
            case "encapsulation" -> EncapsulationDemo.run();
            case "abstraction" -> AbstractionDemo.run();
            case "inheritance" -> InheritanceDemo.run();
            case "polymorphism" -> PolymorphismDemo.run();
            case "relationships" -> RelationshipsDemo.run();
            case "solid" -> SolidDemo.run();
            case "patterns" -> PatternsDemo.run();
            default -> {
                System.err.println("Unknown module: " + moduleName);
                printUsage();
                System.exit(1);
            }
        }
    }

    private static void runLauncherMenu() {
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                System.out.println("\n============================================================");
                System.out.println("  BANK - JAVA OOP, SOLID & PATTERNS SHOWCASE");
                System.out.println("============================================================");
                System.out.println("  1. Run Complete Showcase (All 7 Modules)");
                System.out.println("  2. Module 1 - Encapsulation, Immutability, Enums & Exceptions");
                System.out.println("  3. Module 2 - Abstraction, Interfaces, Sealed Types & Builder");
                System.out.println("  4. Module 3 - Inheritance, Template Method & Access Modifiers");
                System.out.println("  5. Module 4 - Polymorphism (Overloading & Dynamic Dispatch)");
                System.out.println("  6. Module 5 - Relationships (Composition, Aggregation, Association)");
                System.out.println("  7. Module 6 - SOLID Principles (Before vs. After)");
                System.out.println("  8. Module 7 - Design Patterns, Security & Concurrency");
                System.out.println("  9. Launch Interactive Bank CLI");
                System.out.println("  0. Exit");
                System.out.print("Select option: ");

                if (!scanner.hasNextLine()) {
                    break;
                }
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> runAllDemos();
                    case "2" -> EncapsulationDemo.run();
                    case "3" -> AbstractionDemo.run();
                    case "4" -> InheritanceDemo.run();
                    case "5" -> PolymorphismDemo.run();
                    case "6" -> RelationshipsDemo.run();
                    case "7" -> SolidDemo.run();
                    case "8" -> PatternsDemo.run();
                    case "9" -> new InteractiveBankCli().start(scanner);
                    case "0" -> {
                        running = false;
                        System.out.println("Goodbye!");
                    }
                    default -> System.out.println("Please enter a valid number (0-9).");
                }
            }
        }
    }

    private static void printUsage() {
        System.out.println("Usage: java com.bank.app.BankApp [option]");
        System.out.println("  --demo             Run all 7 OOP, SOLID & Pattern showcase modules");
        System.out.println("  --cli              Launch the interactive Bank CLI");
        System.out.println("  --module <name>    Run one module (encapsulation|abstraction|inheritance|polymorphism|relationships|solid|patterns)");
        System.out.println("  --help             Show this help message");
    }
}
