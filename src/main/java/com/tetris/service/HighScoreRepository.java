package com.tetris.service;

/**
 * 最高分存取抽象。
 *
 * <p>正式运行使用文件实现；单元测试可注入内存实现，避免污染真实存档。</p>
 */
public interface HighScoreRepository {

    /** 读取当前最高分（不存在时返回 0）。 */
    int load();

    /**
     * 若新分数更高则保存，并返回更新后的最高分。
     *
     * @param score 本局得分
     * @return 最高分
     */
    int updateIfHigher(int score);
}
