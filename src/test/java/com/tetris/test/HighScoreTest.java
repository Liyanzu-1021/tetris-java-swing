package com.tetris.test;

import com.tetris.service.FileHighScoreRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

/** 最高分持久化测试。 */
final class HighScoreTest {

    private HighScoreTest() {
    }

    static void run() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("tetris-highscore-test");
            FileHighScoreRepository repository = new FileHighScoreRepository(dir);

            TestRunner.equal("初始最高分为 0", 0, repository.load());
            TestRunner.equal("首次提交采用新分数", 100, repository.updateIfHigher(100));
            TestRunner.equal("重新读取最高分", 100, repository.load());
            TestRunner.equal("较低分数不覆盖", 100, repository.updateIfHigher(50));
            TestRunner.equal("最高分保持不变", 100, repository.load());

            FileHighScoreRepository reopened = new FileHighScoreRepository(dir);
            TestRunner.equal("新实例读取同一文件", 100, reopened.load());

            Files.writeString(dir.resolve("highscore.properties"), "best=not-a-number");
            TestRunner.equal("损坏文件回退为 0", 0, new FileHighScoreRepository(dir).load());
        } catch (IOException ex) {
            TestRunner.check("最高分测试 IO 异常: " + ex.getMessage(), false);
        } finally {
            deleteRecursively(dir);
        }
    }

    private static void deleteRecursively(Path dir) {
        if (dir == null) {
            return;
        }
        try (var stream = Files.walk(dir)) {
            stream.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                    // 测试清理失败不影响结果
                }
            });
        } catch (IOException ignored) {
            // 同上
        }
    }
}
