package com.tetris.util;

/**
 * 全局常量。
 *
 * <p>把“棋盘多大、每格多少像素、锁定延迟多长”这类参数集中在一处，
 * 既方便调参，也避免魔法数字散落在各处。</p>
 */
public final class Constants {

    /** 棋盘列数（固定为 10，遵循现代俄罗斯方块标准）。 */
    public static final int COLS = 10;

    /** 可见行数。 */
    public static final int ROWS = 20;

    /** 每格像素大小（逻辑坐标，实际渲染可按窗口缩放）。 */
    public static final int CELL_SIZE = 30;

    /** “下一个”预览数量。 */
    public static final int NEXT_COUNT = 5;

    /** 触底后到真正锁定之间的宽限时间（毫秒）。 */
    public static final int LOCK_DELAY_MS = 500;

    /** 触底后允许因移动/旋转而重置锁定计时的最大次数。 */
    public static final int MAX_LOCK_RESETS = 15;

    /** 按住方向键开始连续移动前的延迟（DAS，毫秒）。 */
    public static final int DAS_DELAY_MS = 160;

    /** 连续移动的重复间隔（毫秒）。 */
    public static final int DAS_REPEAT_MS = 40;

    /** 按住下键时的软降间隔（毫秒）。 */
    public static final int SOFT_DROP_MS = 40;

    /** 最高等级。 */
    public static final int MAX_LEVEL = 20;

    /** 每升一级需要的消行数。 */
    public static final int LINES_PER_LEVEL = 10;

    /** 游戏主循环目标帧间隔（毫秒，约 60 FPS）。 */
    public static final int FRAME_INTERVAL_MS = 16;

    /** 单帧允许的最大时间步长，防止窗口卡顿后“瞬移”。 */
    public static final int MAX_FRAME_DELTA_MS = 50;

    private Constants() {
        // 常量类不允许实例化
    }
}
