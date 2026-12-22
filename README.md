<p align="center">
  <img src="docs/banner.svg" alt="Bank — Java 21 OOP, SOLID &amp; JavaFX Studio Banner" width="100%"/>
</p>

# Bank — Complete Java 21 OOP, SOLID & Design Patterns Studio

[![Java CI](https://github.com/aryanraj9168/java-bank-oop-solid-studio/actions/workflows/ci.yml/badge.svg)](https://github.com/aryanraj9168/java-bank-oop-solid-studio/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![JavaFX 21](https://img.shields.io/badge/JavaFX-21.0.6-059669?logo=openjdk&logoColor=white)
![Tests: 29 Passing](https://img.shields.io/badge/Tests-29%20Passing-10B981)
![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)

A complete **Java 21** banking application featuring a modern **JavaFX 21 Desktop Studio** (with Light/Dark mode, live charts, Undo/Redo, CSV/TXT export, and smooth view transitions), an interactive **CLI playground**, an automated **7-module showcase**, and **29 zero-dependency automated tests**—demonstrating every core **OOP pillar**, all **5 SOLID principles (Before vs. After)**, **GoF design patterns**, **SHA-256 PIN security**, **persistent CSV transaction ledgers**, and **deadlock-free concurrency**.

---

## JavaFX 21 Desktop Studio Preview

| Light Mode — Overview & Accounts | Dark Mode — Live Charts & Activity Log |
| :---: | :---: |
| ![Overview & Accounts (Light Mode)](docs/screenshots/dashboard-light.png) | ![Dark Mode Live Charts & Activity Log](docs/screenshots/dashboard-dark-charts.png) |
| **SOLID Studio — Live LSP Before vs. After & Geometry Canvas** | **Patterns & Concurrency Lab — Undo, Fraud Monitor & 1,000 Transfers** |
| ![SOLID LSP Canvas](docs/screenshots/solid-lsp-canvas.png) | ![Patterns & Concurrency Lab](docs/screenshots/patterns-concurrency.png) |

---

## JavaFX 21 Desktop Studio Highlights

Launch the desktop studio with `.\scripts\run-gui.ps1` (Windows) or `./scripts/run-gui.sh` (macOS/Linux):

* **Overview & Accounts (Dashboard):** Live KPI cards, polymorphic account table with subtype/status/capability tags, `+ Open Account` (`AccountFactory`), **Undo / Redo** (`CommandHistory`), **Live Charts** (`PieChart` + `BarChart`), **Export Accounts (`.csv`)**, and **View / Export Statement (`.txt`)**.
* **Light / Dark Theme Switcher & Smooth Transitions:** Toggle seamlessly between light and dark emerald themes right from the top bar, auto-fitted to your primary display with smooth fade/slide page transitions and clean **Close** buttons.
* **Encapsulation Lab:** `BigDecimal` `Money` vs. `double` precision comparator plus interactive stress-tester buttons triggering custom `BankException` guards and `List.copyOf` defensive copy protection.
* **Abstraction & Java 21 Lab:** Live `@FunctionalInterface` lambda interest slider, `NotificationService.maskEmail` & `default` alert tester, Java 21 `sealed interface AccountEvent` stream, and live `StatementFormatter.Builder` preview.
* **Inheritance & Polymorphism Explorer:** Clickable interactive UML class hierarchy inspector, compile-time overloaded `findAccounts(...)` tester, and runtime dynamic dispatch runners across `List<Account>` and `List<Withdrawable>` (Accounts + `ATM`).
* **Relationships & ATM Terminal:** `Customer`/`Address` **Composition**, `Bank` **Aggregation**, and a dark-mode **ATM** widget with **SHA-256 PIN security** (`1234`, auto-freezes account after 3 failed attempts).
* **SOLID Studio (Before vs. After):** 5 side-by-side tabs (`SRP`, `OCP`, `LSP` with live **Geometry Canvas**, `ISP`, `DIP`) executing real anti-pattern vs. refactored classes.
* **Patterns & Concurrency Lab:** Interactive Command Undo/Redo history stack, Observer Event Bus & Fraud Monitor (`>= $2,000`), `BigDecimal` Multi-Currency converter (`USD`/`EUR`/`GBP`/`INR`/`JPY`), and a 4-thread **1,000 Concurrent Bidirectional Transfers** stress test proving deadlock-free ordered `ReentrantLock` acquisition.
* **Live Header DIP Swaps & Color-Coded Activity Log:** Swap `AccountRepository` (`In-Memory` ↔ `UTF-8 CSV File` with full persisted transaction ledgers) and `NotificationService` (`Email` ↔ `SMS`) live at runtime.

---

## Concepts Covered

| Module / Package | Concepts Demonstrated | Key Classes |
| :--- | :--- | :--- |
| **`encapsulation`** | Private fields, immutable `final` `Money` (`BigDecimal`), rich `enum`s, Java `record`, defensive copying (`List.copyOf`), custom exception hierarchy, `equals`/`hashCode`/`toString` | `Money`, `AccountStatus`, `TransactionType`, `Transaction`, `BankException` hierarchy, `EncapsulatedAccount` |
| **`abstraction`** | Role interfaces, `@FunctionalInterface` + lambdas, `default`/`static` methods, Java 21 `sealed` interfaces + exhaustive `switch`, `static` nested Builder, persistent CSV + ledger Repository | `Depositable`, `Withdrawable`, `Transferable`, `LoanEligible`, `InterestPolicy`, `NotificationService`, `AccountEvent`, `StatementFormatter`, `AccountRepository`, `FileAccountRepository` |
| **`inheritance`** | Abstract classes, multilevel & hierarchical inheritance, `super` & `this(...)` chaining, `protected` & package-private hooks, `final` Template Methods (`deposit`, `applyPeriodicCycle`), `static` counters | `Account`, `WithdrawableAccount`, `SavingsAccount`, `CurrentAccount`, `SalaryAccount`, `FixedDepositAccount` |
| **`polymorphism`** | Compile-time method/constructor overloading and runtime dynamic dispatch across `Account`, `Withdrawable` (Accounts + `ATM`), `InterestPolicy`, and `NotificationService` | `BankingOperations`, `SavingsInterestPolicy`, `CurrentInterestPolicy`, `SalaryInterestPolicy`, `FixedDepositInterestPolicy` |
| **`relationships`** | **Composition** (`Customer` owns `Address`, `Account` owns `Transaction` ledger), **Aggregation** (`Bank` manages `Customer`s/`Account`s), **Association** (`ATM` uses `Account`), Constructor DI | `Address`, `Customer`, `ATM`, `Bank` |
| **`solid`** | Before vs. After refactors for **SRP**, **OCP**, **LSP** (geometry + banking), **ISP**, and **DIP** | `BankAccountMessy`, `InterestCalculatorOld`, `Rectangle`/`Square` vs. `Shape`, `BrokenFixedDepositAccount`, `BankServiceFat`/`ATMBefore`, `BankBeforeDIP` |
| **`patterns`** | **Factory**, **Command** (auditable Undo/Redo), **Observer** (Event Bus + Fraud Monitor), **Multi-Currency**, **SHA-256 PIN Lockout**, **Deadlock-Free Concurrency** (`ReentrantLock` ordering) | `AccountFactory`, `BankCommand`, `CommandHistory`, `AccountEventPublisher`, `FraudMonitorListener`, `CurrencyConverter`, `PinAuthenticator`, `ConcurrencyShowcase` |
| **`ui`** | JavaFX 21 Light/Dark Studio, Decorator (`ObservingNotificationService`), Live Charts, File Export, ATM PIN Terminal, LSP Canvas, Concurrency Lab | `BankFxApp`, `StudioState`, `DashboardView`, `EncapsulationLabView`, `AbstractionLabView`, `InheritancePolymorphismView`, `RelationshipsAtmView`, `SolidStudioView`, `PatternsConcurrencyView` |

---

## Architecture Diagrams

### 1. Inheritance & Segregated Interface Hierarchy (LSP + ISP)

```mermaid
classDiagram
    class Depositable {
        <<interface>>
        +deposit(Money)
    }
    class Withdrawable {
        <<interface>>
        +withdraw(Money)
    }
    class Transferable {
        <<interface>>
        +transferTo(Depositable, Money, String)
    }
    class StatementProvider {
        <<interface>>
        +generateStatement() String
    }
    class LoanEligible {
        <<interface>>
        +getMaxLoanLimit() Money
        +applyForLoan(Money) String
    }

    class Account {
        <<abstract>>
        -accountId: String
        -balance: Money
        -status: AccountStatus
        -transactions: List~Transaction~
        +deposit(Money)
        +applyPeriodicCycle()
        +calculateInterest()* Money
        +calculateFee()* Money
    }

    class WithdrawableAccount {
        <<abstract>>
        +withdraw(Money)
        +transferTo(Depositable, Money, String)
        +getAvailableForWithdrawal()* Money
    }

    class SavingsAccount
    class CurrentAccount
    class SalaryAccount
    class FixedDepositAccount {
        +withdrawAtMaturity(LocalDate) Money
    }
    class ATM

    Depositable <|.. Account
    StatementProvider <|.. Account
    Account <|-- WithdrawableAccount
    Account <|-- FixedDepositAccount
    Withdrawable <|.. WithdrawableAccount
    Transferable <|.. WithdrawableAccount
    WithdrawableAccount <|-- SavingsAccount
    WithdrawableAccount <|-- CurrentAccount
    WithdrawableAccount <|-- SalaryAccount
    LoanEligible <|.. SalaryAccount
    Depositable <|.. ATM
    Withdrawable <|.. ATM
```

### 2. Object Relationships, DIP & Pattern Wiring

```mermaid
classDiagram
    class Bank {
        -accountRepository: AccountRepository
        -notificationService: NotificationService
    }
    class AccountRepository {
        <<interface>>
    }
    class NotificationService {
        <<interface>>
    }
    class AccountEventPublisher {
        +subscribe(AccountEventListener)
        +publish(AccountEvent)
    }
    class CommandHistory {
        +execute(BankCommand)
        +undo()
        +redo()
    }
    class FraudMonitorListener
    class Customer
    class Address
    class Account
    class Transaction
    class ATM

    Customer *-- Address : Composition
    Account *-- Transaction : Composition
    Bank o-- Customer : Aggregation
    Bank o-- Account : Aggregation
    Bank --> AccountRepository : DIP
    Bank --> NotificationService : DIP
    ATM ..> Account : Association
    AccountEventPublisher --> FraudMonitorListener : Observer
    CommandHistory ..> AccountRepository : Command Undo/Redo
    AccountRepository <|.. InMemoryAccountRepository
    AccountRepository <|.. FileAccountRepository
    NotificationService <|.. EmailNotificationService
    NotificationService <|.. SmsNotificationService
```

---

## Quick Start

**Prerequisites:** JDK 21+ (OpenJFX 21 JARs are fetched automatically on first GUI launch—no Maven or Gradle installation needed).

### Windows (PowerShell)

```powershell
# Launch the JavaFX 21 Desktop Studio
.\scripts\run-gui.ps1

# Run all 7 automated OOP, SOLID & Pattern demos in terminal
.\scripts\run.ps1 --demo

# Launch the interactive terminal CLI
.\scripts\run.ps1 --cli

# Build core + JavaFX UI and run all 29 automated tests
.\scripts\test.ps1
```

### macOS / Linux (Bash)

```bash
chmod +x scripts/*.sh
./scripts/run-gui.sh        # JavaFX 21 Desktop Studio
./scripts/run.sh --demo     # All 7 terminal showcase modules
./scripts/test.sh           # Automated test suite
```

---

## Documentation

* Detailed architecture, persistence schemas, concurrency design, and pattern wiring: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)
* Local development & extension guide: [CONTRIBUTING.md](CONTRIBUTING.md)
* Regenerating JavaFX screenshots automatically: [docs/screenshots/README.md](docs/screenshots/README.md)

---

## Project Structure

```text
.
├── .github/workflows/ci.yml                  # GitHub Actions CI (JDK 21 + OpenJFX build, tests & demo)
├── docs/screenshots/                         # Folder ready for GitHub README screenshots / GIFs
├── scripts/                                  # Cross-platform setup-javafx, build, run, run-gui & test scripts
├── src/
│   ├── main/
│   │   ├── java/com/bank/
│   │   │   ├── encapsulation/                # Money, Enums, Transaction record, Custom Exceptions
│   │   │   ├── abstraction/                  # Role interfaces, Functional/Sealed types, Builder, Repositories
│   │   │   ├── inheritance/                  # Account -> WithdrawableAccount -> Subtypes + FixedDeposit
│   │   │   ├── polymorphism/                 # InterestPolicy strategies, Overloading & Dynamic Dispatch
│   │   │   ├── relationships/                # Address, Customer, ATM, Bank
│   │   │   ├── solid/                        # Before vs. After packages for SRP, OCP, LSP, ISP, DIP
│   │   │   ├── patterns/                     # Factory, Command Undo/Redo, Observer, Currency, PIN, Concurrency
│   │   │   ├── ui/                           # JavaFX 21 Desktop Studio (Light/Dark, Charts, ATM, Labs)
│   │   │   └── app/                          # BankApp CLI launcher & InteractiveBankCli
│   │   └── resources/com/bank/ui/
│   │       ├── styles.css                    # Light Emerald Fintech theme
│   │       └── styles-dark.css               # Dark Emerald Fintech theme
│   └── test/java/com/bank/                   # 29 zero-dependency automated unit, integration & stress tests
├── .gitignore
├── LICENSE
└── README.md
```

---

## License

Licensed under the [MIT License](LICENSE).
