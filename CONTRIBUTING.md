# Contributing & Local Development Guide

## Prerequisites
* **JDK 21+** (`java` and `javac` available via `JAVA_HOME` or `PATH`)
* No Maven or Gradle installation is required—build, test, CLI, and JavaFX GUI scripts are included under `scripts/`.

## Running Locally

### Windows (PowerShell)
```powershell
.\scripts\test.ps1          # Compile core + UI (if OpenJFX present) and run all 29 tests
.\scripts\run.ps1 --demo    # Run all 7 OOP, SOLID & Pattern showcase modules
.\scripts\run.ps1 --cli     # Launch interactive terminal banking CLI
.\scripts\run-gui.ps1       # Auto-download OpenJFX 21 (first run) and launch JavaFX Studio
```

### macOS / Linux (Bash)
```bash
chmod +x scripts/*.sh
./scripts/test.sh
./scripts/run.sh --demo
./scripts/run-gui.sh
```

## Extending the Project (OCP Example)
To add a new account type (for example, `StudentAccount`):
1. Create `StudentAccount extends WithdrawableAccount` in `src/main/java/com/bank/inheritance/`.
2. Add `STUDENT` to `AccountFactory.AccountType` and wire its constructor in `AccountFactory.create(...)`.
3. Optionally add a dedicated `StudentInterestPolicy implements InterestPolicy` in `src/main/java/com/bank/polymorphism/`.
4. Add unit tests in `src/test/java/com/bank/` and verify `./scripts/test.ps1` (or `./scripts/test.sh`) passes with 0 failures.

## Code Conventions
* Keep domain classes under `com.bank.*` free of JavaFX imports so the core engine and automated test suite remain 100% pure JDK 21.
* Use `Money` (`BigDecimal`) for all monetary fields and arithmetic.
* Ensure `.sh` scripts keep LF line endings (enforced automatically by `.gitattributes`).
