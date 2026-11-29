package com.tetris.tools;

import com.tetris.core.GameEngine;
import com.tetris.model.GameStatus;
import com.tetris.ui.GameFrame;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 截图模式：启动真实窗口、自动落子、截屏后退出。
 *
 * <p>用于在文档中展示真实运行时的窗口效果（包含菜单栏与标题栏），
 * 同时充当一次 GUI 冒烟测试。</p>
 */
public final class SmokeRunner {

    private SmokeRunner() {
    }

    public static void run(GameFrame frame, GameEngine engine, Path output) {
        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(900);
                frame.toFront();
                frame.setAlwaysOnTop(true);
                frame.requestFocus();

                SimpleBot bot = new SimpleBot();
                for (int i = 0; i < 30 && engine.status() == GameStatus.RUNNING; i++) {
                    bot.playOnePiece(engine, engine.snapshot());
                    Thread.sleep(40);
                }
                engine.hold();
                Thread.sleep(600);
                // 直接绘制窗口组件，避免高 DPI 下 Robot 截屏坐标换算问题，
                // 同时保证截图中不会混入桌面上的其他窗口。
                javax.swing.JComponent root = frame.getRootPane();
                int width = root.getWidth();
                int height = root.getHeight();
                BufferedImage image = new BufferedImage(width, height,
                        BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = image.createGraphics();
                graphics.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                try {
                    javax.swing.SwingUtilities.invokeAndWait(() -> root.paint(graphics));
                } finally {
                    graphics.dispose();
                }

                Path absolute = output.toAbsolutePath();
                if (absolute.getParent() != null) {
                    Files.createDirectories(absolute.getParent());
                }
                ImageIO.write(image, "png", absolute.toFile());
                System.out.println("[Tetris] 窗口截图已保存: " + absolute);
            } catch (Exception ex) {
                System.err.println("[Tetris] 截图失败: " + ex.getMessage());
                ex.printStackTrace();
            } finally {
                System.exit(0);
            }
        }, "tetris-smoke");
        thread.setDaemon(true);
        thread.start();
    }
}
