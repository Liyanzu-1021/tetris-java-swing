package com.tetris.tools;

import com.tetris.core.GameEngine;
import com.tetris.core.SevenBagRandomizer;
import com.tetris.model.GameStatus;

import java.util.Random;

/**
 * 对局模拟，输出可写进文档的统计数据。
 *
 * <p>分两阶段：</p>
 * <ol>
 *   <li><b>随机操作</b>：验证引擎在大量无意义输入下仍然稳定；</li>
 *   <li><b>启发式机器人</b>：用 {@link SimpleBot} 正常游玩，得到有意义的
 *       分数、消行与存活方块数，说明游戏机制确实可以被“玩”起来。</li>
 * </ol>
 */
public final class Simulation {

    private Simulation() {
    }

    public static void run(int games) {
        runRandom(Math.min(games, 200));
        runBot(games);
    }

    private static void runRandom(int games) {
        Random random = new Random(20261129L);
        GameEngine engine = new GameEngine(new SevenBagRandomizer(20261129L));

        long actions = 0;
        long totalScore = 0;
        long totalLines = 0;
        int maxScore = 0;
        int finished = 0;

        long start = System.nanoTime();
        for (int g = 0; g < games; g++) {
            engine.startNewGame();
            int steps = 0;
            while (engine.status() == GameStatus.RUNNING && steps < 50_000) {
                int roll = random.nextInt(100);
                if (roll < 30) {
                    engine.move(random.nextBoolean() ? 1 : -1);
                } else if (roll < 62) {
                    engine.rotate(random.nextBoolean() ? 1 : -1);
                } else if (roll < 68) {
                    engine.hold();
                } else {
                    engine.hardDrop();
                }
                steps++;
                actions++;
            }
            if (engine.status() == GameStatus.GAME_OVER) {
                finished++;
            }
            totalScore += engine.score();
            totalLines += engine.lines();
            maxScore = Math.max(maxScore, engine.score());
        }
        double seconds = (System.nanoTime() - start) / 1_000_000_000.0;

        System.out.println("== 阶段一：随机操作稳定性 ==");
        System.out.printf("模拟局数        : %d%n", games);
        System.out.printf("正常结束局数    : %d%n", finished);
        System.out.printf("总操作次数      : %,d%n", actions);
        System.out.printf("平均每局操作    : %.0f%n", actions / (double) games);
        System.out.printf("平均每局得分    : %.1f%n", totalScore / (double) games);
        System.out.printf("平均每局消行    : %.1f%n", totalLines / (double) games);
        System.out.printf("单局最高分      : %,d%n", maxScore);
        System.out.printf("总耗时          : %.2f s%n%n", seconds);
    }

    private static void runBot(int games) {
        GameEngine engine = new GameEngine(new SevenBagRandomizer(20261130L));
        SimpleBot bot = new SimpleBot();

        long pieces = 0;
        long totalScore = 0;
        long totalLines = 0;
        int maxScore = 0;
        int finished = 0;
        int maxLines = 0;
        int maxLevel = 1;

        long start = System.nanoTime();
        for (int g = 0; g < games; g++) {
            engine.startNewGame();
            int guard = 0;
            while (engine.status() == GameStatus.RUNNING && guard++ < 5_000) {
                bot.playOnePiece(engine, engine.snapshot());
                pieces++;
            }
            if (engine.status() == GameStatus.GAME_OVER) {
                finished++;
            }
            totalScore += engine.score();
            totalLines += engine.lines();
            maxScore = Math.max(maxScore, engine.score());
            maxLines = Math.max(maxLines, engine.lines());
            maxLevel = Math.max(maxLevel, engine.level());
        }
        double seconds = (System.nanoTime() - start) / 1_000_000_000.0;

        System.out.println("== 阶段二：启发式机器人对局 ==");
        System.out.printf("模拟局数        : %d%n", games);
        System.out.printf("正常结束局数    : %d%n", finished);
        System.out.printf("总方块数        : %,d%n", pieces);
        System.out.printf("平均每局方块    : %.0f%n", pieces / (double) games);
        System.out.printf("平均每局得分    : %.1f%n", totalScore / (double) games);
        System.out.printf("平均每局消行    : %.1f%n", totalLines / (double) games);
        System.out.printf("单局最高分      : %,d%n", maxScore);
        System.out.printf("单局最高消行    : %d%n", maxLines);
        System.out.printf("达到最高等级    : %d%n", maxLevel);
        System.out.printf("总耗时          : %.2f s%n", seconds);
        System.out.printf("方块吞吐        : %,.0f 个/秒%n", pieces / seconds);
    }
}
