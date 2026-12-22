# Architecture & Design Reference

This document details every Object-Oriented Programming (OOP) concept, SOLID principle, GoF design pattern, persistence format, security guard, and concurrency guarantee implemented in the repository.

---

## 1. Package Map & Responsibilities

| Package | Purpose | Dependencies |
| :--- | :--- | :--- |
| `com.bank.encapsulation` | Core value objects (`Money`), rich enums (`AccountStatus`, `TransactionType`), immutable `Transaction` record, and custom `BankException` hierarchy | JDK only |
| `com.bank.abstraction` | Capability interfaces (`Depositable`, `Withdrawable`, `Transferable`, `StatementProvider`, `LoanEligible`), `@FunctionalInterface` `InterestPolicy`, `NotificationService`, Java 21 `sealed interface AccountEvent`, static nested `StatementFormatter.Builder`, and `AccountRepository` implementations | `encapsulation`, `inheritance`, `patterns` (`AccountFactory`) |
| `com.bank.inheritance` | Abstract `Account` template base class, multilevel `WithdrawableAccount` tier, concrete subtypes (`SavingsAccount`, `CurrentAccount`, `SalaryAccount`), and locked `FixedDepositAccount` | `encapsulation`, `abstraction` |
| `com.bank.polymorphism` | Concrete `InterestPolicy` implementations and `BankingOperations` (compile-time overloads + runtime polymorphic dispatch) | `encapsulation`, `abstraction`, `inheritance`, `relationships` |
| `com.bank.relationships` | Domain entities illustrating **Composition** (`Customer` → `Address`), **Aggregation** (`Bank`), and **Association** (`ATM`) | `encapsulation`, `abstraction`, `inheritance` |
| `com.bank.patterns` | **Factory** (`AccountFactory`), **Command** (`BankCommand`, `CommandHistory`), **Observer** (`AccountEventPublisher`, `FraudMonitorListener`), **Multi-Currency** (`CurrencyConverter`), **PIN Security** (`PinAuthenticator`), and **Concurrency** (`ConcurrencyShowcase`) | `encapsulation`, `abstraction`, `inheritance` |
| `com.bank.solid.*` | Side-by-side Before (violation) vs. After (refactored) demonstrations for `srp`, `ocp`, `lsp`, `isp`, and `dip` | Core packages |
| `com.bank.app` | Terminal entry points (`BankApp`, `InteractiveBankCli`) | All non-UI packages |
| `com.bank.ui` | JavaFX 21 Desktop Studio (`BankFxApp`, `StudioState`, 7 interactive views, Light & Dark CSS) | Core packages + OpenJFX 21 (`javafx.controls`) |

---

## 2. Key Architectural Decisions

### Exact Financial Math (`Money`)
All balances, interest amounts, fees, and transaction ledger rows use an immutable `final class Money` wrapping `java.math.BigDecimal` with scale `2` and `RoundingMode.HALF_EVEN` (banker's rounding), paired with `java.util.Currency`. This prevents IEEE-754 binary floating-point drift (e.g., `0.1 + 0.2 = 0.30000000000000004`).

### Compiler-Enforced Liskov Substitution (LSP)
Instead of placing `withdraw()` on the root `Account` class (which forced `FixedDepositAccount` to throw `UnsupportedOperationException`), withdrawal and transfer capabilities live on the intermediate `abstract class WithdrawableAccount extends Account implements Withdrawable, Transferable`. `FixedDepositAccount` extends `Account` directly and exposes `withdrawAtMaturity(LocalDate)`, making early withdrawal structurally impossible at compile time.

### Auditable Undo / Redo (Command Pattern)
Financial ledgers should never erase past entries. `DepositCommand`, `WithdrawCommand`, and `TransferCommand` implement `undo()` by appending offsetting `REVERSAL_CREDIT` / `REVERSAL_DEBIT` entries via `Account.reverseCredit(...)` and `Account.reverseDebit(...)`.

### Two-File UTF-8 CSV Persistence
`FileAccountRepository` persists accounts and full transaction histories in two UTF-8 files:
1. `<name>.csv` — `# accountId,accountType,ownerName,ownerEmail,balance,status`
2. `<name>-transactions.csv` — `# accountId|transactionId|type|amount|balanceAfter|timestamp|description`

On load, `AccountFactory.createFromCode(...)` reconstructs each concrete subtype and `Account.restoreTransactions(...)` reattaches its ledger.

### Deadlock-Free Concurrency (`ConcurrencyShowcase`)
Bidirectional transfers (`A -> B` and `B -> A` running simultaneously across worker threads) avoid AB-BA deadlocks by always acquiring per-account `ReentrantLock` instances in deterministic ascending lexicographical `accountId` order.

### Salted SHA-256 PIN Lockout (`PinAuthenticator`)
ATM PINs are hashed with SHA-256 plus an application salt and `accountId` binding. Three consecutive failed verification attempts automatically invoke `account.freeze()`.
