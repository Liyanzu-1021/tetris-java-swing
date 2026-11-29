package com.tetris.model.piece;

import com.tetris.model.PieceType;

/**
 * 所有方块的抽象基类。
 *
 * <p>子类只负责提供“初始形状矩阵”，旋转的四种状态由基类在构造时预先算好。
 * 这样新增一种方块只需要写一个 {@code int[][]}，渲染和规则代码完全不用改动
 * ——这正是课程中“继承 + 多态 + 开闭原则”的落点。</p>
 *
 * <p>坐标约定：{@code cells()} 返回的是相对包围盒左上角的 (列, 行) 偏移，
 * 行方向向下为正。方块自身不判断碰撞，碰撞判断由 {@code Board} 完成。</p>
 */
public abstract class AbstractPiece {

    private final PieceType type;
    private final int size;

    /** shapes[rotation] = { {dx, dy}, ... } */
    private final int[][][] shapes;

    private int rotation;
    private int x;
    private int y;

    /**
     * @param type   方块类型
     * @param matrix 正方形形状矩阵，非 0 表示实心
     */
    protected AbstractPiece(PieceType type, int[][] matrix) {
        if (matrix == null || matrix.length == 0) {
            throw new IllegalArgumentException("形状矩阵不能为空");
        }
        this.type = type;
        this.size = matrix.length;
        this.shapes = buildShapes(matrix);
    }

    /**
     * 预计算四个旋转状态。
     *
     * <p>旋转公式（屏幕坐标，y 向下）：{@code (x, y) -> (n-1-y, x)}，
     * 对应矩阵写法 {@code out[c][n-1-r] = m[r][c]}。</p>
     */
    private static int[][][] buildShapes(int[][] base) {
        int[][][] result = new int[4][][];
        int[][] current = base;
        for (int rotation = 0; rotation < 4; rotation++) {
            result[rotation] = extractCells(current);
            current = rotateClockwise(current);
        }
        return result;
    }

    private static int[][] rotateClockwise(int[][] matrix) {
        int n = matrix.length;
        int[][] rotated = new int[n][n];
        for (int row = 0; row < n; row++) {
            for (int col = 0; col < n; col++) {
                rotated[col][n - 1 - row] = matrix[row][col];
            }
        }
        return rotated;
    }

    private static int[][] extractCells(int[][] matrix) {
        int count = 0;
        for (int[] row : matrix) {
            for (int value : row) {
                if (value != 0) {
                    count++;
                }
            }
        }
        int[][] cells = new int[count][2];
        int index = 0;
        for (int row = 0; row < matrix.length; row++) {
            for (int col = 0; col < matrix.length; col++) {
                if (matrix[row][col] != 0) {
                    cells[index][0] = col;
                    cells[index][1] = row;
                    index++;
                }
            }
        }
        return cells;
    }

    public PieceType type() {
        return type;
    }

    /** 包围盒边长（3 或 4 或 2）。 */
    public int size() {
        return size;
    }

    public int rotation() {
        return rotation;
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    /**
     * 当前旋转状态下的相对格子。
     *
     * <p>返回内部数组，调用方必须只读，不得修改。</p>
     */
    public int[][] cells() {
        return shapes[rotation];
    }

    /** 指定旋转状态下的相对格子（只读）。 */
    public int[][] cellsAt(int rotation) {
        return shapes[((rotation % 4) + 4) % 4];
    }

    /** 平移。 */
    public void move(int dx, int dy) {
        this.x += dx;
        this.y += dy;
    }

    /** 直接设置变换（引擎在尝试踢墙后调用）。 */
    public void setTransform(int rotation, int x, int y) {
        this.rotation = ((rotation % 4) + 4) % 4;
        this.x = x;
        this.y = y;
    }

    /** 回到出生旋转状态。 */
    public void resetRotation() {
        this.rotation = 0;
    }

    @Override
    public String toString() {
        return type.label() + "[" + rotation + "]@" + x + "," + y;
    }
}
