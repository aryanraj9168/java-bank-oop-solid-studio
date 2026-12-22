package com.bank;

/**
 * Master test runner executing every test suite in the Bank project.
 * Exits with code 0 when all tests pass, or code 1 on any failure (CI-ready).
 */
public final class AllTests {

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("  BANK - AUTOMATED TEST SUITE");
        System.out.println("============================================================");

        TestSupport runner = new TestSupport();
        EncapsulationTest.run(runner);
        AbstractionTest.run(runner);
        InheritanceAndPolymorphismTest.run(runner);
        RelationshipsAndSolidTest.run(runner);
        PatternsAndConcurrencyTest.run(runner);

        int total = runner.getPassed() + runner.getFailed();
        System.out.println("\n============================================================");
        System.out.printf("  SUMMARY: %d/%d passed, %d failed%n", runner.getPassed(), total, runner.getFailed());
        System.out.println("============================================================");

        if (runner.getFailed() > 0) {
            System.exit(1);
        }
    }
}
