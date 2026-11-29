package com.tetris.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 不可变渲染快照。
 *
 * <p>游戏线程每帧生成一份快照，Swing 的 EDT 只读快照绘图，
 * 从而避免“边改边画”导致的并发问题，也不需要在绘制期间加锁。</p>
 */
public final class GameSnapshot {

    private final byte[][] grid;
    private final int[][] pieceCells;
    private final PieceType pieceType;
    private final int pieceRotation;
    private final int[][] ghostCells;
    private final PieceType heldType;
    private final List<PieceType> nextQueue;
    private final int score;
    private final int level;
    private final int lines;
    private final int combo;
    private final GameStatus status;

    /**
     * @param grid       棋盘深拷贝
     * @param pieceCells 当前方块绝对坐标（无则为 null）
     * @param pieceType  当前方块类型（无则为 null）
     * @param pieceRotation 当前旋转状态（0..3）
     * @param ghostCells 幽灵落点绝对坐标（无则为 null）
     * @param heldType   暂存方块类型（无则为 null）
     * @param nextQueue  后续方块列表
     */
    public GameSnapshot(byte[][] grid,
                        int[][] pieceCells,
                        PieceType pieceType,
                        int pieceRotation,
                        int[][] ghostCells,
                        PieceType heldType,
                        List<PieceType> nextQueue,
                        int score,
                        int level,
                        int lines,
                        int combo,
                        GameStatus status) {
        this.grid = grid;
        this.pieceCells = pieceCells;
        this.pieceType = pieceType;
        this.pieceRotation = pieceRotation;
        this.ghostCells = ghostCells;
        this.heldType = heldType;
        this.nextQueue = Collections.unmodifiableList(new ArrayList<>(nextQueue));
        this.score = score;
        this.level = level;
        this.lines = lines;
        this.combo = combo;
        this.status = status;
    }

    public byte[][] grid() {
        return grid;
    }

    public int[][] pieceCells() {
        return pieceCells;
    }

    public PieceType pieceType() {
        return pieceType;
    }

    /** 当前旋转状态 0..3；无方块时为 0。 */
    public int pieceRotation() {
        return pieceRotation;
    }

    public int[][] ghostCells() {
        return ghostCells;
    }

    public PieceType heldType() {
        return heldType;
    }

    public List<PieceType> nextQueue() {
        return nextQueue;
    }

    public int score() {
        return score;
    }

    public int level() {
        return level;
    }

    public int lines() {
        return lines;
    }

    public int combo() {
        return combo;
    }

    public GameStatus status() {
        return status;
    }
}
