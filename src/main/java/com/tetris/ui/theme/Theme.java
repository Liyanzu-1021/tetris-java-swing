package com.tetris.ui.theme;

import com.tetris.model.PieceType;

import java.awt.Color;
import java.awt.Font;

/**
 * 视觉主题：颜色、字体、尺寸集中定义，界面代码只引用这里的常量。
 *
 * <p>采用深色配色，方块颜色与常见俄罗斯方块配色一致（I 青、J 蓝、L 橙、
 * O 黄、S 绿、T 紫、Z 红），便于玩家快速辨认。</p>
 */
public final class Theme {

    /** 窗口整体背景。 */
    public static final Color WINDOW_BACKGROUND = new Color(0x0B0D14);

    /** 侧栏背景。 */
    public static final Color PANEL_BACKGROUND = new Color(0x121522);

    /** 棋盘背景。 */
    public static final Color BOARD_BACKGROUND = new Color(0x0E1018);

    /** 网格线。 */
    public static final Color GRID_LINE = new Color(0x20253A);

    /** 主文字。 */
    public static final Color TEXT = new Color(0xE9EDF9);

    /** 次要文字。 */
    public static final Color TEXT_MUTED = new Color(0x8B94AF);

    /** 强调色。 */
    public static final Color ACCENT = new Color(0x5AD1FF);

    /** 遮罩层。 */
    public static final Color OVERLAY = new Color(0, 0, 0, 168);

    /** 方块颜色表，下标与 {@link PieceType#id()} 一致。 */
    private static final Color[] BLOCK_COLORS = {
            new Color(0x2FC7EF), // I
            new Color(0x5A6CF0), // J
            new Color(0xF0A23A), // L
            new Color(0xF2D64B), // O
            new Color(0x4BD675), // S
            new Color(0xB45BE6), // T
            new Color(0xEF4F6C)  // Z
    };

    public static final Font FONT_TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 30);
    public static final Font FONT_SUBTITLE = new Font(Font.SANS_SERIF, Font.PLAIN, 11);
    public static final Font FONT_LABEL = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    public static final Font FONT_VALUE = new Font(Font.SANS_SERIF, Font.BOLD, 26);
    public static final Font FONT_MEDIUM = new Font(Font.SANS_SERIF, Font.BOLD, 17);
    public static final Font FONT_SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 11);
    public static final Font FONT_OVERLAY_TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 26);
    public static final Font FONT_OVERLAY_TEXT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);

    private Theme() {
    }

    /** 方块主色。 */
    public static Color blockColor(PieceType type) {
        return BLOCK_COLORS[type.id()];
    }
}
