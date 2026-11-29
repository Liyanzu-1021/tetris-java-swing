package com.tetris.tools;

import com.tetris.core.GameEngine;
import com.tetris.model.GameSnapshot;
import com.tetris.model.PieceType;
import com.tetris.model.piece.AbstractPiece;
import com.tetris.model.piece.PieceFactory;
import com.tetris.util.Constants;

/**
 * 极简启发式机器人，仅用于统计模拟。
 *
 * <p>对当前方块的 4 种旋转 × 每个可放置列进行试落，用
 * “空洞、总高度、最大高度、崎岖度、消行数”的加权代价挑选最优点位。</p>
 *
 * <p>它不是游戏的一部分，放在 tools 包中，避免污染规则层；
 * 同时也能证明引擎的公开 API 足以支撑自动化测试与 AI 扩展。</p>
 */
public final class SimpleBot {

    private static final int INVALID = Integer.MIN_VALUE;

    private final PieceFactory factory = new PieceFactory();

    /**
     * 为当前方块选择并执行一个落点（旋转 → 平移 → 硬降）。
     */
    public void playOnePiece(GameEngine engine, GameSnapshot snapshot) {
        PieceType type = snapshot.pieceType();
        if (type == null) {
            return;
        }
        Plan plan = chooseBest(snapshot, type);
        if (plan == null) {
            engine.hardDrop();
            return;
        }

        int rotations = (plan.rotation() - snapshot.pieceRotation() + 4) % 4;
        for (int i = 0; i < rotations; i++) {
            if (!engine.rotate(1)) {
                break;
            }
        }

        GameSnapshot rotated = engine.snapshot();
        if (rotated.pieceCells() == null) {
            return;
        }
        int originX = originX(rotated, type);
        int delta = plan.x() - originX;
        while (delta != 0) {
            int step = Integer.signum(delta);
            if (!engine.move(step)) {
                break;
            }
            delta -= step;
        }
        engine.hardDrop();
    }

    private Plan chooseBest(GameSnapshot snapshot, PieceType type) {
        AbstractPiece prototype = factory.create(type);
        byte[][] grid = snapshot.grid();

        double bestCost = Double.MAX_VALUE;
        Plan best = null;

        for (int rotation = 0; rotation < 4; rotation++) {
            int[][] cells = prototype.cellsAt(rotation);
            for (int x = -3; x < Constants.COLS; x++) {
                int y = findDropY(grid, cells, x);
                if (y == INVALID) {
                    continue;
                }
                byte[][] copy = copy(grid);
                if (!place(copy, cells, x, y, type)) {
                    continue;
                }
                double cost = evaluate(copy);
                if (cost < bestCost) {
                    bestCost = cost;
                    best = new Plan(rotation, x);
                }
            }
        }
        return best;
    }

    private int findDropY(byte[][] grid, int[][] cells, int x) {
        int y = -4;
        while (canPlace(grid, cells, x, y + 1)) {
            y++;
        }
        return canPlace(grid, cells, x, y) ? y : INVALID;
    }

    private static boolean canPlace(byte[][] grid, int[][] cells, int px, int py) {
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

    private static boolean place(byte[][] grid, int[][] cells, int px, int py, PieceType type) {
        for (int[] cell : cells) {
            int x = px + cell[0];
            int y = py + cell[1];
            if (y < 0) {
                return false;
            }
            grid[y][x] = (byte) (type.id() + 1);
        }
        return true;
    }

    private static double evaluate(byte[][] grid) {
        int[] heights = new int[Constants.COLS];
        int holes = 0;
        int lines = 0;

        for (int col = 0; col < Constants.COLS; col++) {
            int top = -1;
            for (int row = 0; row < Constants.ROWS; row++) {
                if (grid[row][col] != 0) {
                    top = row;
                    break;
                }
            }
            heights[col] = top < 0 ? 0 : Constants.ROWS - top;
            if (top >= 0) {
                for (int row = top + 1; row < Constants.ROWS; row++) {
                    if (grid[row][col] == 0) {
                        holes++;
                    }
                }
            }
        }

        for (int row = 0; row < Constants.ROWS; row++) {
            boolean full = true;
            for (int col = 0; col < Constants.COLS; col++) {
                if (grid[row][col] == 0) {
                    full = false;
                    break;
                }
            }
            if (full) {
                lines++;
            }
        }

        int aggregate = 0;
        int maxHeight = 0;
        int bumpiness = 0;
        for (int col = 0; col < Constants.COLS; col++) {
            aggregate += heights[col];
            maxHeight = Math.max(maxHeight, heights[col]);
            if (col > 0) {
                bumpiness += Math.abs(heights[col] - heights[col - 1]);
            }
        }

        return holes * 7.0 + aggregate * 0.55 + maxHeight * 1.1
                + bumpiness * 0.35 - lines * 14.0;
    }

    private static byte[][] copy(byte[][] grid) {
        byte[][] copy = new byte[grid.length][];
        for (int row = 0; row < grid.length; row++) {
            copy[row] = grid[row].clone();
        }
        return copy;
    }

    private int originX(GameSnapshot snapshot, PieceType type) {
        AbstractPiece piece = factory.create(type);
        int rotation = snapshot.pieceRotation();
        int[][] relative = piece.cellsAt(rotation);
        return snapshot.pieceCells()[0][0] - relative[0][0];
    }

    private record Plan(int rotation, int x) {
    }
}
