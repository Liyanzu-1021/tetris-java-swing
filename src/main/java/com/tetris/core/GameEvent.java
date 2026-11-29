package com.tetris.core;

/**
 * 游戏过程中产生的一次性事件，供界面播放音效、弹出提示等。
 */
public enum GameEvent {

    /** 旋转成功。 */
    ROTATE,

    /** 硬降。 */
    HARD_DROP,

    /** 暂存/交换。 */
    HOLD,

    /** 方块落地锁定。 */
    LOCK,

    /** 消行（1..3 行）。 */
    LINE_CLEAR,

    /** 一次消四行。 */
    TETRIS,

    /** 升级。 */
    LEVEL_UP,

    /** 游戏结束。 */
    GAME_OVER
}
