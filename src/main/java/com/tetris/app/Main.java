package com.tetris.app;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * 程序入口：根据命令行参数选择运行模式。
 */
public final class Main {

    private static final String VERSION = "1.0.0";

    private Main() {
    }

    public static void main(String[] args) {
        Options options;
        try {
            options = Options.parse(args);
        } catch (IllegalArgumentException ex) {
            System.err.println("参数错误：" + ex.getMessage());
            System.err.println();
            Options.printHelp();
            System.exit(2);
            return;
        }

        // 让 Swing 文本渲染更接近系统效果
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        switch (options.mode) {
            case HELP -> Options.printHelp();
            case VERSION -> System.out.println(
                    "Tetris " + VERSION + " (Java " + System.getProperty("java.version") + ")");
            case DEMO -> runDemo(options);
            case SIMULATE -> com.tetris.tools.Simulation.run(options.count);
            case BENCH -> com.tetris.tools.Benchmark.run();
            case GUI -> startGui(options);
        }
    }

    private static void runDemo(Options options) {
        try {
            com.tetris.tools.DemoRenderer.render(options);
        } catch (Exception ex) {
            System.err.println("生成演示截图失败: " + ex.getMessage());
            ex.printStackTrace();
            System.exit(1);
        }
    }

    private static void startGui(Options options) {
        SwingUtilities.invokeLater(() -> {
            try {
                new GameApplication(options).start();
            } catch (RuntimeException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "启动失败：" + ex.getMessage(),
                        "Tetris", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
