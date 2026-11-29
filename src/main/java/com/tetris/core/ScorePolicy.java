package com.tetris.core;

/**
 * 计分策略。
 *
 * <p>把“消几行得多少分”抽象成接口，而不是写死在引擎里：
 * 想换成“无连击奖励”或“经典 FC 计分”只需提供另一个实现。</p>
 */
public interface ScorePolicy {

    /**
     * 一次消行的得分。
     *
     * @param lines 本次消除行数（1..4）
     * @param level 当前等级（从 1 开始）
     * @param combo 连续消行次数（&gt;=1）
     * @return 本次得分
     */
    int lineClear(int lines, int level, int combo);

    /**
     * 软降得分（每下落一格）。
     *
     * @param cells 下落格数
     * @return 得分
     */
    int softDrop(int cells);

    /**
     * 硬降得分（每下落一格）。
     *
     * @param cells 下落格数
     * @return 得分
     */
    int hardDrop(int cells);
}
