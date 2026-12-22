package com.bank;

import java.util.Objects;

/**
 * Lightweight zero-dependency test assertion and execution harness for pure JDK 21 environments.
 */
public final class TestSupport {

    private int passed;
    private int failed;

    public void runTest(String name, Runnable testBody) {
        try {
            testBody.run();
            passed++;
            System.out.println("  [PASS] " + name);
        } catch (Throwable t) {
            failed++;
            System.err.println("  [FAIL] " + name + " -> " + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
    }

    public int getPassed() {
        return passed;
    }

    public int getFailed() {
        return failed;
    }

    public static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " | expected=<" + expected + "> actual=<" + actual + ">");
        }
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    public static <T extends Throwable> T assertThrows(
            Class<T> expectedType, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable thrown) {
            if (expectedType.isInstance(thrown)) {
                return expectedType.cast(thrown);
            }
            throw new AssertionError(
                    message + " | expected exception " + expectedType.getSimpleName()
                            + " but caught " + thrown.getClass().getSimpleName(),
                    thrown);
        }
        throw new AssertionError(
                message + " | expected exception " + expectedType.getSimpleName() + " was not thrown");
    }
}
