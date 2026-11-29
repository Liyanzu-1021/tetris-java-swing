package com.tetris.test;

import java.util.ArrayList;
import java.util.List;

/**
 * 极简测试运行器（零依赖）。
 *
 * <p>不引入 JUnit，保证在任何只装了 JDK 的机器上都能直接编译运行：
 * {@code java -cp out/test-classes;out/classes com.tetris.test.TestRunner}</p>
 */
public final class TestRunner {

    private static int checks;
    private static final List<String> failures = new ArrayList<>();

    private TestRunner() {
    }

    public static void main(String[] args) {
        long start = System.nanoTime();

        runSuite("BoardTest", BoardTest::run);
        runSuite("RotationTest", RotationTest::run);
        runSuite("ScoringTest", ScoringTest::run);
        runSuite("SevenBagTest", SevenBagTest::run);
        runSuite("HighScoreTest", HighScoreTest::run);
        runSuite("EngineTest", EngineTest::run);
        runSuite("SnapshotTest", SnapshotTest::run);
        runSuite("GravityTest", GravityTest::run);

        double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
        System.out.printf("%n断言总数 %d，失败 %d，耗时 %.1f ms%n",
                checks, failures.size(), elapsedMs);

        if (!failures.isEmpty()) {
            System.out.println("失败项：");
            for (String failure : failures) {
                System.out.println("  - " + failure);
            }
            System.exit(1);
        }
        System.out.println("全部测试通过 ✔");
    }

    private static void runSuite(String name, Runnable suite) {
        int checksBefore = checks;
        int failuresBefore = failures.size();
        long start = System.nanoTime();
        suite.run();
        double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
        System.out.printf("%-14s 断言 %4d  失败 %d  %6.1f ms%n",
                name, checks - checksBefore, failures.size() - failuresBefore, elapsedMs);
    }

    static void check(String name, boolean condition) {
        checks++;
        if (!condition) {
            failures.add(name);
            System.err.println("[FAIL] " + name);
        }
    }

    static void equal(String name, long expected, long actual) {
        checks++;
        if (expected != actual) {
            failures.add(name + "（期望 " + expected + "，实际 " + actual + "）");
            System.err.println("[FAIL] " + name + "（期望 " + expected + "，实际 " + actual + "）");
        }
    }

    static void equal(String name, Object expected, Object actual) {
        checks++;
        boolean same = expected == null ? actual == null : expected.equals(actual);
        if (!same) {
            failures.add(name + "（期望 " + expected + "，实际 " + actual + "）");
            System.err.println("[FAIL] " + name + "（期望 " + expected + "，实际 " + actual + "）");
        }
    }

    static void notNull(String name, Object value) {
        checks++;
        if (value == null) {
            failures.add(name);
            System.err.println("[FAIL] " + name);
        }
    }
}
