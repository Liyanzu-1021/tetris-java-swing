package com.tetris.app;

import java.nio.file.Path;

/**
 * 命令行参数。
 *
 * <p>不引入第三方解析库，手工解析即可，保持零依赖。</p>
 */
public final class Options {

    /** 运行模式。 */
    public enum Mode {
        /** 启动图形界面。 */
        GUI,
        /** 离屏渲染文档截图。 */
        DEMO,
        /** 随机对局压力模拟。 */
        SIMULATE,
        /** 微基准测试。 */
        BENCH,
        /** 打印帮助。 */
        HELP,
        /** 打印版本。 */
        VERSION
    }

    public final Mode mode;
    public final Path demoDir;
    public final Path screenshot;
    public final long seed;
    public final int count;
    public final boolean mute;
    public final String dataDir;

    private Options(Mode mode, Path demoDir, Path screenshot, long seed,
                    int count, boolean mute, String dataDir) {
        this.mode = mode;
        this.demoDir = demoDir;
        this.screenshot = screenshot;
        this.seed = seed;
        this.count = count;
        this.mute = mute;
        this.dataDir = dataDir;
    }

    public static Options parse(String[] args) {
        Mode mode = Mode.GUI;
        Path demoDir = Path.of("docs", "images");
        Path screenshot = null;
        long seed = 20261129L;
        int count = 100;
        boolean mute = false;
        String dataDir = null;

        int index = 0;
        while (index < args.length) {
            String arg = args[index];
            switch (arg) {
                case "-h", "--help" -> {
                    mode = Mode.HELP;
                    index++;
                }
                case "-v", "--version" -> {
                    mode = Mode.VERSION;
                    index++;
                }
                case "--demo" -> {
                    mode = Mode.DEMO;
                    if (index + 1 < args.length && !args[index + 1].startsWith("--")) {
                        demoDir = Path.of(args[index + 1]);
                        index += 2;
                    } else {
                        index++;
                    }
                }
                case "--simulate" -> {
                    mode = Mode.SIMULATE;
                    count = parseInt(valueOf(args, ++index, "--simulate 需要对局数量"), "--simulate");
                    index++;
                }
                case "--bench" -> {
                    mode = Mode.BENCH;
                    index++;
                }
                case "--screenshot" -> {
                    screenshot = Path.of(valueOf(args, ++index, "--screenshot 需要输出文件路径"));
                    index++;
                }
                case "--seed" -> {
                    seed = parseLong(valueOf(args, ++index, "--seed 需要一个整数"), "--seed");
                    index++;
                }
                case "--mute" -> {
                    mute = true;
                    index++;
                }
                case "--data-dir" -> {
                    dataDir = valueOf(args, ++index, "--data-dir 需要目录路径");
                    index++;
                }
                default -> throw new IllegalArgumentException("未知参数: " + arg);
            }
        }
        return new Options(mode, demoDir, screenshot, seed, count, mute, dataDir);
    }

    private static String valueOf(String[] args, int index, String message) {
        if (index >= args.length) {
            throw new IllegalArgumentException(message);
        }
        return args[index];
    }

    private static int parseInt(String value, String option) {
        try {
            int parsed = Integer.parseInt(value);
            if (parsed <= 0) {
                throw new IllegalArgumentException(option + " 必须为正整数");
            }
            return parsed;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(option + " 不是合法整数: " + value);
        }
    }

    private static long parseLong(String value, String option) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(option + " 不是合法整数: " + value);
        }
    }

    public static void printHelp() {
        System.out.println("""
                俄罗斯方块 · Tetris 1.0.0

                用法:
                  java -cp out/classes com.tetris.app.Main [选项]

                选项:
                  --help, -h            显示本帮助
                  --version, -v         显示版本
                  --demo [目录]         生成文档截图（默认 docs/images）
                  --simulate <局数>     随机对局压力模拟
                  --bench               运行微基准测试
                  --screenshot <文件>   启动界面，自动演示后截图并退出
                  --seed <整数>         随机种子（默认 20261129）
                  --mute                静音启动
                  --data-dir <目录>     指定存档目录（默认 ~/.tetris）
                """);
    }
}
