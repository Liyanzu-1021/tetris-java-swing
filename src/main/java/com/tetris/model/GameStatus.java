package com.tetris.model;

/**
 * 游戏状态机的四种状态。
 *
 * <pre>
 *   READY ──start()──▶ RUNNING ──pause()──▶ PAUSED
 *                         │  ◀──resume()────┘
 *                         │
 *                         └──无法生成新方块──▶ GAME_OVER ──start()──▶ RUNNING
 * </pre>
 */
public enum GameStatus {

    /** 尚未开始。 */
    READY,

    /** 正在进行。 */
    RUNNING,

    /** 已暂停，所有计时冻结。 */
    PAUSED,

    /** 顶到上限，游戏结束。 */
    GAME_OVER
}
