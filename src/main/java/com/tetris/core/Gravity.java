package com.tetris.core;

/**
 * 重力表：等级越高，方块每下落一格所需时间越短。
 *
 * <p>数值参考现代俄罗斯方块“每 10 行升一级”的经验曲线，单位为毫秒。</p>
 */
public final class Gravity {

    private static final int[] INTERVAL_MS = {
            800, 717, 633, 550, 467, 383, 300, 217, 133, 100,
            83, 83, 83, 67, 67, 67, 50, 50, 50, 33
    };

    private Gravity() {
    }

    /**
     * 指定等级的下落间隔。
     *
     * @param level 等级（1..20），越界自动截断
     * @return 毫秒
     */
    public static int intervalMs(int level) {
        int index = Math.max(1, Math.min(level, INTERVAL_MS.length)) - 1;
        return INTERVAL_MS[index];
    }

    /** 表的最大等级。 */
    public static int maxLevel() {
        return INTERVAL_MS.length;
    }
}
