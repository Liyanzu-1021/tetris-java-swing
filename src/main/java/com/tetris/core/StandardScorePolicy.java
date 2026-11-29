package com.tetris.core;

/**
 * 标准计分规则（参考现代俄罗斯方块 Guideline 的简化版）。
 *
 * <ul>
 *   <li>1/2/3/4 行：100 / 300 / 500 / 800，再乘以等级；</li>
 *   <li>连续消行（combo）从第二次起，每次额外 50 × (combo-1) × 等级；</li>
 *   <li>软降 1 分/格，硬降 2 分/格。</li>
 * </ul>
 */
public final class StandardScorePolicy implements ScorePolicy {

    @Override
    public int lineClear(int lines, int level, int combo) {
        if (lines <= 0 || level <= 0) {
            return 0;
        }
        int base = switch (lines) {
            case 1 -> 100;
            case 2 -> 300;
            case 3 -> 500;
            case 4 -> 800;
            default -> 0;
        };
        if (base == 0) {
            return 0;
        }
        int score = base * level;
        if (combo > 1) {
            score += 50 * (combo - 1) * level;
        }
        return score;
    }

    @Override
    public int softDrop(int cells) {
        return cells;
    }

    @Override
    public int hardDrop(int cells) {
        return cells * 2;
    }
}
