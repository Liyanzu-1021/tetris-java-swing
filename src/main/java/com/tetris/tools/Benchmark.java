package com.tetris.tools;

import com.tetris.core.GameEngine;
import com.tetris.core.SevenBagRandomizer;
import com.tetris.model.Board;
import com.tetris.model.GameSnapshot;
import com.tetris.model.PieceType;
import com.tetris.model.piece.PieceFactory;
import com.tetris.ui.GamePanel;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * 微基准：碰撞检测、快照生成、单帧绘制。
 *
 * <p>用于在文档中给出可复现的性能数字，而不是凭感觉描述“很流畅”。</p>
 */
public final class Benchmark {

    private Benchmark() {
    }

    public static void run() {
        collisionBenchmark();
        snapshotBenchmark();
        renderBenchmark();
    }

    private static void collisionBenchmark() {
        Board board = new Board();
        int[][] cells = new PieceFactory().create(PieceType.T).cells();
        int operations = 5_000_000;
        int hits = 0;
        long start = System.nanoTime();
        for (int i = 0; i < operations; i++) {
            if (board.canPlace(cells, 3, 0)) {
                hits++;
            }
        }
        double nsPerOperation = (System.nanoTime() - start) / (double) operations;
        System.out.printf("canPlace()      : %,10d 次  %8.1f ns/op  (命中 %,d)%n",
                operations, nsPerOperation, hits);
    }

    private static void snapshotBenchmark() {
        GameEngine engine = new GameEngine(new SevenBagRandomizer(7L));
        engine.startNewGame();
        int operations = 200_000;
        long start = System.nanoTime();
        long guard = 0;
        for (int i = 0; i < operations; i++) {
            GameSnapshot snapshot = engine.snapshot();
            guard += snapshot.grid().length;
        }
        double nsPerOperation = (System.nanoTime() - start) / (double) operations;
        System.out.printf("snapshot()      : %,10d 次  %8.1f ns/op  (guard %d)%n",
                operations, nsPerOperation, guard);
    }

    private static void renderBenchmark() {
        GameEngine engine = new GameEngine(new SevenBagRandomizer(11L));
        engine.startNewGame();
        GameSnapshot snapshot = engine.snapshot();

        GamePanel panel = new GamePanel();
        panel.setSnapshot(snapshot);
        panel.setSize(panel.getPreferredSize());
        BufferedImage image = new BufferedImage(panel.getWidth(), panel.getHeight(),
                BufferedImage.TYPE_INT_RGB);

        int frames = 300;
        long start = System.nanoTime();
        for (int i = 0; i < frames; i++) {
            Graphics2D g2 = image.createGraphics();
            panel.paint(g2);
            g2.dispose();
        }
        double msPerFrame = (System.nanoTime() - start) / 1_000_000.0 / frames;
        System.out.printf("render(GamePanel): %,9d 帧  %8.2f ms/帧  (%.0f FPS 上限)%n",
                frames, msPerFrame, 1000.0 / msPerFrame);
    }
}
