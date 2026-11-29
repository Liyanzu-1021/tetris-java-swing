package com.tetris.tools;

import com.tetris.app.Options;
import com.tetris.core.GameEngine;
import com.tetris.core.SevenBagRandomizer;
import com.tetris.model.GameSnapshot;
import com.tetris.model.GameStatus;
import com.tetris.ui.GamePanel;
import com.tetris.ui.SidePanel;
import com.tetris.ui.theme.Theme;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/**
 * 离屏渲染演示截图。
 *
 * <p>不依赖窗口系统，可在无头环境（CI）中运行；种子固定，因此每次生成的
 * 截图完全一致，方便文档引用与回归对比。</p>
 */
public final class DemoRenderer {

    private DemoRenderer() {
    }

    public static void render(Options options) throws IOException {
        Path directory = options.demoDir;
        Files.createDirectories(directory);

        GameEngine engine = new GameEngine(new SevenBagRandomizer(options.seed));
        engine.startNewGame();

        // 用启发式机器人正常游玩一段，得到“像真实对局”的棋盘
        SimpleBot bot = new SimpleBot();
        for (int i = 0; i < 45 && engine.status() == GameStatus.RUNNING; i++) {
            bot.playOnePiece(engine, engine.snapshot());
        }
        // 展示暂存区
        engine.hold();

        GameSnapshot midGame = engine.snapshot();
        int best = Math.max(12_400, midGame.score() + 3_600);
        write(renderSnapshot(midGame, best, 2.0), directory.resolve("gameplay.png"));

        // 随后只往中间硬降，快速堆到顶，得到结束画面
        int guard = 0;
        while (engine.status() == GameStatus.RUNNING && guard++ < 300) {
            engine.hardDrop();
        }

        GameSnapshot gameOver = engine.snapshot();
        write(renderSnapshot(gameOver, best, 2.0), directory.resolve("game-over.png"));

        System.out.println("[Tetris] 演示截图已生成: " + directory.toAbsolutePath());
    }

    /**
     * 把“棋盘 + 侧栏”渲染成一张图片。
     *
     * @param snapshot 游戏快照
     * @param best     最高分（仅用于显示）
     * @param scale    放大倍数（2.0 适合文档）
     */
    public static BufferedImage renderSnapshot(GameSnapshot snapshot, int best, double scale) {
        GamePanel board = new GamePanel();
        board.setSnapshot(snapshot);
        board.setSize(board.getPreferredSize());

        SidePanel side = new SidePanel();
        side.setBest(best);
        side.setSnapshot(snapshot);
        side.setSize(side.getPreferredSize());

        int width = board.getWidth() + side.getWidth();
        int height = Math.max(board.getHeight(), side.getHeight());

        BufferedImage image = new BufferedImage(
                (int) Math.round(width * scale),
                (int) Math.round(height * scale),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.scale(scale, scale);
            g2.setColor(Theme.WINDOW_BACKGROUND);
            g2.fillRect(0, 0, width, height);
            board.paint(g2);
            g2.translate(board.getWidth(), 0);
            side.paint(g2);
            g2.translate(-board.getWidth(), 0);
        } finally {
            g2.dispose();
        }
        return image;
    }

    private static void write(BufferedImage image, Path file) throws IOException {
        ImageIO.write(image, "png", file.toFile());
    }
}
