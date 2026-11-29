package com.tetris.model;

import com.tetris.model.piece.AbstractPiece;
import com.tetris.util.Constants;

import java.util.Arrays;

/**
 * 棋盘：只负责“格子状态”和最基本的几何判断，不含计分、计时等规则。
 *
 * <p>每个格子保存 0（空）或 方块类型 id + 1，因此可以直接复制给渲染层。</p>
 */
public final class Board {

    private final byte[][] grid = new byte[Constants.ROWS][Constants.COLS];

    /** 清空棋盘。 */
    public void clear() {
        for (byte[] row : grid) {
            Arrays.fill(row, (byte) 0);
        }
    }

    public int rows() {
        return Constants.ROWS;
    }

    public int cols() {
        return Constants.COLS;
    }

    /**
     * 读取格子内容。
     *
     * @return 0 表示空；否则为 {@code PieceType.id() + 1}
     */
    public byte cell(int row, int col) {
        return grid[row][col];
    }

    /** 该行是否已被填满。 */
    public boolean isRowFull(int row) {
        for (int col = 0; col < Constants.COLS; col++) {
            if (grid[row][col] == 0) {
                return false;
            }
        }
        return true;
    }

    /** 该行是否为空。 */
    public boolean isRowEmpty(int row) {
        for (int col = 0; col < Constants.COLS; col++) {
            if (grid[row][col] != 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断一组相对格子能否放在指定位置。
     *
     * <p>允许格子在棋盘上方（y &lt; 0），这样踢墙到顶边之外仍然合法；
     * 但不允许越过左右边界或落到棋盘底部之外。</p>
     *
     * @param cells 相对坐标 { {dx, dy}, ... }
     * @param px    方块原点 x
     * @param py    方块原点 y
     * @return 是否可放置
     */
    public boolean canPlace(int[][] cells, int px, int py) {
        for (int[] cell : cells) {
            int x = px + cell[0];
            int y = py + cell[1];
            if (x < 0 || x >= Constants.COLS || y >= Constants.ROWS) {
                return false;
            }
            if (y >= 0 && grid[y][x] != 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * 把方块固化到棋盘。
     *
     * @return 若有格子位于棋盘上方（越界）则返回 false，表示游戏结束
     */
    public boolean lock(AbstractPiece piece) {
        int px = piece.x();
        int py = piece.y();
        // 先整体检查，避免“写了一半才发现越界”污染棋盘
        for (int[] cell : piece.cells()) {
            if (py + cell[1] < 0) {
                return false;
            }
        }
        for (int[] cell : piece.cells()) {
            int x = px + cell[0];
            int y = py + cell[1];
            grid[y][x] = (byte) (piece.type().id() + 1);
        }
        return true;
    }

    /**
     * 消除所有满行，并把上方内容整体下移。
     *
     * @return 消除的行数（0..4）
     */
    public int clearFullRows() {
        int cleared = 0;
        int writeRow = Constants.ROWS - 1;
        for (int readRow = Constants.ROWS - 1; readRow >= 0; readRow--) {
            if (!isRowFull(readRow)) {
                if (writeRow != readRow) {
                    System.arraycopy(grid[readRow], 0, grid[writeRow], 0, Constants.COLS);
                }
                writeRow--;
            } else {
                cleared++;
            }
        }
        for (int row = writeRow; row >= 0; row--) {
            Arrays.fill(grid[row], (byte) 0);
        }
        return cleared;
    }

    /** 深拷贝棋盘，供渲染快照使用。 */
    public byte[][] copyGrid() {
        byte[][] copy = new byte[Constants.ROWS][Constants.COLS];
        for (int row = 0; row < Constants.ROWS; row++) {
            System.arraycopy(grid[row], 0, copy[row], 0, Constants.COLS);
        }
        return copy;
    }

    /**
     * 直接设置某格内容。
     *
     * <p>仅用于测试与演示构造固定局面，正常游戏流程不应调用。</p>
     *
     * @param row   行
     * @param col   列
     * @param value 0 为空，1..7 对应 {@code PieceType.id() + 1}
     */
    public void setCell(int row, int col, byte value) {
        grid[row][col] = value;
    }

    /** 当前堆叠高度（最上面非空行到顶部的距离，用于测试与展示）。 */
    public int stackHeight() {
        for (int row = 0; row < Constants.ROWS; row++) {
            if (!isRowEmpty(row)) {
                return Constants.ROWS - row;
            }
        }
        return 0;
    }
}
