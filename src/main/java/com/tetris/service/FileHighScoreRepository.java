package com.tetris.service;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/**
 * 基于 properties 文件的最高分存储。
 *
 * <p>写入采用“临时文件 + 原子移动”，避免程序在写盘途中退出导致存档损坏；
 * 读取失败（文件缺失、内容损坏）时安静地回退为 0，不影响游戏启动。</p>
 *
 * <p>默认位置：{@code ~/.tetris/highscore.properties}，可用 {@code --data-dir} 覆盖。</p>
 */
public final class FileHighScoreRepository implements HighScoreRepository {

    private static final String KEY = "best";

    private final Path file;

    public FileHighScoreRepository(Path dataDir) {
        this.file = dataDir.resolve("highscore.properties");
    }

    @Override
    public synchronized int load() {
        if (!Files.isRegularFile(file)) {
            return 0;
        }
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader);
            return Math.max(0, Integer.parseInt(properties.getProperty(KEY, "0").trim()));
        } catch (NumberFormatException ex) {
            // 内容损坏时按 0 处理，不影响启动
            return 0;
        } catch (IOException ex) {
            System.err.println("[Tetris] 最高分读取失败，已按 0 处理: " + ex.getMessage());
            return 0;
        }
    }

    @Override
    public synchronized int updateIfHigher(int score) {
        int best = load();
        if (score <= best) {
            return best;
        }
        Properties properties = new Properties();
        properties.setProperty(KEY, Integer.toString(score));
        try {
            Files.createDirectories(file.getParent());
            Path temp = Files.createTempFile(file.getParent(), "highscore", ".tmp");
            try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                properties.store(writer, "Tetris high score");
            }
            try {
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            return score;
        } catch (IOException ex) {
            System.err.println("[Tetris] 最高分写入失败: " + ex.getMessage());
            return best;
        }
    }
}
