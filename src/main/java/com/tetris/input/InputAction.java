package com.tetris.input;

/**
 * 一次性输入动作（与“按住”类的持续输入区分）。
 */
public enum InputAction {

    /** 顺时针旋转。 */
    ROTATE_CW,

    /** 逆时针旋转。 */
    ROTATE_CCW,

    /** 硬降。 */
    HARD_DROP,

    /** 暂存。 */
    HOLD
}
