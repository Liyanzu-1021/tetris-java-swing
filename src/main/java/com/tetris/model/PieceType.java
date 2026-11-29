package com.tetris.model;

/**
 * 七种标准方块（Tetromino）。
 *
 * <p>枚举本身不携带任何界面信息（颜色、字体属于视图层），
 * 这样模型层可以被测试与复用而不依赖 AWT/Swing。</p>
 */
public enum PieceType {

    /** 长条。 */
    I(0, "I"),

    /** 左拐角。 */
    J(1, "J"),

    /** 右拐角。 */
    L(2, "L"),

    /** 方形。 */
    O(3, "O"),

    /** 左斜。 */
    S(4, "S"),

    /** 凸形。 */
    T(5, "T"),

    /** 右斜。 */
    Z(6, "Z");

    private final int id;
    private final String label;

    PieceType(int id, String label) {
        this.id = id;
        this.label = label;
    }

    public int id() {
        return id;
    }

    public String label() {
        return label;
    }

    /**
     * 由棋盘格子中保存的编号还原类型。
     *
     * @param id 0..6
     * @return 对应类型
     */
    public static PieceType byId(int id) {
        for (PieceType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知方块编号: " + id);
    }
}
