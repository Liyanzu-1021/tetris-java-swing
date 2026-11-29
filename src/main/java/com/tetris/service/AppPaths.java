package com.tetris.service;

import java.nio.file.Path;

/**
 * 应用数据目录解析。
 */
public final class AppPaths {

    private AppPaths() {
    }

    /**
     * @param override 命令行指定的目录，可为 null
     * @return 存档目录
     */
    public static Path dataDir(String override) {
        if (override != null && !override.isBlank()) {
            return Path.of(override);
        }
        String home = System.getProperty("user.home", ".");
        return Path.of(home, ".tetris");
    }
}
