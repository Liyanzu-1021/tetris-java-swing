package com.tetris.core;

import com.tetris.model.Board;
import com.tetris.model.GameSnapshot;
import com.tetris.model.GameStatus;
import com.tetris.model.PieceType;
import com.tetris.model.piece.AbstractPiece;
import com.tetris.model.piece.KickTables;
import com.tetris.model.piece.PieceFactory;
import com.tetris.util.Constants;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * 游戏规则引擎：方块生成、移动、旋转、锁定、消行、计分、升级。
 *
 * <p>本类不依赖 Swing，可在无界面环境下被测试与批量模拟。
 * 所有公开方法都声明为 {@code synchronized}，因为游戏循环线程与
 * 界面线程（快照、事件）会并发访问它。</p>
 *
 * <p>时间推进采用“由外部传入 dt”的方式（{@link #tick(int)}），
 * 便于测试时用确定的时间步长驱动，而不必真的等待。</p>
 */
public final class GameEngine {

    private final Board board = new Board();
    private final PieceFactory factory = new PieceFactory();
    private final PieceSupplier supplier;
    private final ScorePolicy scorePolicy;
    private final Deque<PieceType> nextQueue = new ArrayDeque<>();
    private final List<GameEvent> events = new ArrayList<>();

    private AbstractPiece current;
    private PieceType held;
    private boolean holdUsed;

    private int score;
    private int level;
    private int lines;
    private int combo;

    private GameStatus status = GameStatus.READY;

    private long gravityMs;
    private long lockMs;
    private int lockResets;
    private boolean softDrop;

    public GameEngine(PieceSupplier supplier) {
        this(supplier, new StandardScorePolicy());
    }

    public GameEngine(PieceSupplier supplier, ScorePolicy scorePolicy) {
        this.supplier = Objects.requireNonNull(supplier, "supplier");
        this.scorePolicy = Objects.requireNonNull(scorePolicy, "scorePolicy");
        for (int i = 0; i < Constants.NEXT_COUNT + 1; i++) {
            nextQueue.add(this.supplier.next());
        }
    }

    // ------------------------------------------------------------------
    // 生命周期
    // ------------------------------------------------------------------

    /** 重新开始一局。 */
    public synchronized void startNewGame() {
        board.clear();
        score = 0;
        level = 1;
        lines = 0;
        combo = 0;
        held = null;
        holdUsed = false;
        current = null;
        gravityMs = 0;
        lockMs = 0;
        lockResets = 0;
        softDrop = false;
        events.clear();
        status = GameStatus.RUNNING;

        nextQueue.clear();
        for (int i = 0; i < Constants.NEXT_COUNT + 1; i++) {
            nextQueue.add(supplier.next());
        }
        spawn();
    }

    /** 暂停/继续。 */
    public synchronized void togglePause() {
        if (status == GameStatus.RUNNING) {
            status = GameStatus.PAUSED;
        } else if (status == GameStatus.PAUSED) {
            status = GameStatus.RUNNING;
        }
    }

    // ------------------------------------------------------------------
    // 操作
    // ------------------------------------------------------------------

    /**
     * 水平移动一格。
     *
     * @param direction -1 左，+1 右
     * @return 是否成功
     */
    public synchronized boolean move(int direction) {
        if (status != GameStatus.RUNNING || current == null) {
            return false;
        }
        int dx = Integer.signum(direction);
        if (dx == 0 || !board.canPlace(current.cells(), current.x() + dx, current.y())) {
            return false;
        }
        current.move(dx, 0);
        afterAction();
        return true;
    }

    /**
     * 旋转。
     *
     * @param direction +1 顺时针，-1 逆时针
     * @return 是否成功（含踢墙成功）
     */
    public synchronized boolean rotate(int direction) {
        if (status != GameStatus.RUNNING || current == null) {
            return false;
        }
        int from = current.rotation();
        int to = (from + (direction > 0 ? 1 : 3)) % 4;
        for (int[] offset : KickTables.offsets(current.type(), from, to)) {
            int nx = current.x() + offset[0];
            int ny = current.y() + offset[1];
            if (board.canPlace(current.cellsAt(to), nx, ny)) {
                current.setTransform(to, nx, ny);
                afterAction();
                emit(GameEvent.ROTATE);
                return true;
            }
        }
        return false;
    }

    /** 硬降：直接落到底并立即锁定。 */
    public synchronized void hardDrop() {
        if (status != GameStatus.RUNNING || current == null) {
            return;
        }
        int distance = 0;
        while (board.canPlace(current.cells(), current.x(), current.y() + 1)) {
            current.move(0, 1);
            distance++;
        }
        if (distance > 0) {
            score += scorePolicy.hardDrop(distance);
        }
        emit(GameEvent.HARD_DROP);
        lockCurrent();
    }

    /** 暂存/交换当前方块（每个方块只能暂存一次）。 */
    public synchronized void hold() {
        if (status != GameStatus.RUNNING || current == null || holdUsed) {
            return;
        }
        PieceType currentType = current.type();
        holdUsed = true;
        emit(GameEvent.HOLD);

        if (held == null) {
            held = currentType;
            spawn();
        } else {
            PieceType swap = held;
            held = currentType;
            spawnPiece(swap);
        }
    }

    /** 设置是否按住软降键（由游戏循环每帧同步）。 */
    public synchronized void setSoftDrop(boolean softDrop) {
        this.softDrop = softDrop;
    }

    // ------------------------------------------------------------------
    // 时间推进
    // ------------------------------------------------------------------

    /**
     * 推进一帧。
     *
     * @param deltaMs 距上一帧的毫秒数（调用方应截断异常大值）
     */
    public synchronized void tick(int deltaMs) {
        if (status != GameStatus.RUNNING || current == null || deltaMs <= 0) {
            return;
        }
        long interval = softDrop ? Constants.SOFT_DROP_MS : Gravity.intervalMs(level);
        gravityMs += deltaMs;

        while (gravityMs >= interval) {
            gravityMs -= interval;
            if (board.canPlace(current.cells(), current.x(), current.y() + 1)) {
                current.move(0, 1);
                lockMs = 0;
                if (softDrop) {
                    score += scorePolicy.softDrop(1);
                }
            } else {
                gravityMs = 0;
                break;
            }
        }

        if (!canMoveDown()) {
            lockMs += deltaMs;
            if (lockMs >= Constants.LOCK_DELAY_MS) {
                lockCurrent();
            }
        } else {
            lockMs = 0;
        }
    }

    // ------------------------------------------------------------------
    // 快照与事件
    // ------------------------------------------------------------------

    /**
     * 生成当前渲染快照。
     *
     * <p>棋盘与坐标均做拷贝，界面线程之后无论何时绘制都安全。</p>
     */
    public synchronized GameSnapshot snapshot() {
        int[][] pieceCells = null;
        int[][] ghostCells = null;
        PieceType pieceType = null;
        int pieceRotation = 0;

        if (current != null && status != GameStatus.GAME_OVER) {
            pieceType = current.type();
            pieceRotation = current.rotation();
            pieceCells = absoluteCells(current, current.x(), current.y());

            int ghostY = current.y();
            while (board.canPlace(current.cells(), current.x(), ghostY + 1)) {
                ghostY++;
            }
            ghostCells = absoluteCells(current, current.x(), ghostY);
        }

        List<PieceType> next = new ArrayList<>(nextQueue);
        if (next.size() > Constants.NEXT_COUNT) {
            next = next.subList(0, Constants.NEXT_COUNT);
        }

        return new GameSnapshot(
                board.copyGrid(), pieceCells, pieceType, pieceRotation, ghostCells,
                held, next, score, level, lines, combo, status);
    }

    /** 取走自上次调用以来产生的事件（线程安全，取后清空）。 */
    public synchronized List<GameEvent> drainEvents() {
        List<GameEvent> drained = new ArrayList<>(events);
        events.clear();
        return drained;
    }

    public synchronized GameStatus status() {
        return status;
    }

    public synchronized int score() {
        return score;
    }

    public synchronized int level() {
        return level;
    }

    public synchronized int lines() {
        return lines;
    }

    // ------------------------------------------------------------------
    // 内部实现
    // ------------------------------------------------------------------

    private void spawn() {
        PieceType type = nextQueue.poll();
        if (type == null) {
            type = supplier.next();
        }
        nextQueue.add(supplier.next());
        spawnPiece(type);
    }

    private void spawnPiece(PieceType type) {
        current = factory.create(type);
        gravityMs = 0;
        lockMs = 0;
        lockResets = 0;
        if (!board.canPlace(current.cells(), current.x(), current.y())) {
            current = null;
            status = GameStatus.GAME_OVER;
            emit(GameEvent.GAME_OVER);
        }
    }

    private void lockCurrent() {
        if (current == null) {
            return;
        }
        if (!board.lock(current)) {
            current = null;
            status = GameStatus.GAME_OVER;
            emit(GameEvent.GAME_OVER);
            return;
        }

        int cleared = board.clearFullRows();
        if (cleared > 0) {
            lines += cleared;
            combo++;
            score += scorePolicy.lineClear(cleared, level, combo);
            emit(cleared == 4 ? GameEvent.TETRIS : GameEvent.LINE_CLEAR);

            int newLevel = Math.min(Constants.MAX_LEVEL,
                    1 + lines / Constants.LINES_PER_LEVEL);
            if (newLevel > level) {
                level = newLevel;
                emit(GameEvent.LEVEL_UP);
            }
        } else {
            combo = 0;
        }

        emit(GameEvent.LOCK);
        holdUsed = false;
        current = null;
        spawn();
    }

    /**
     * 每次成功移动/旋转后调用：如果此时已经贴地，则重置锁定倒计时，
     * 但总重置次数受 {@link Constants#MAX_LOCK_RESETS} 限制（防止无限拖延）。
     */
    private void afterAction() {
        if (current == null) {
            return;
        }
        if (canMoveDown()) {
            lockMs = 0;
        } else if (lockResets < Constants.MAX_LOCK_RESETS) {
            lockMs = 0;
            lockResets++;
        }
    }

    private boolean canMoveDown() {
        return board.canPlace(current.cells(), current.x(), current.y() + 1);
    }

    private static int[][] absoluteCells(AbstractPiece piece, int px, int py) {
        int[][] relative = piece.cells();
        int[][] absolute = new int[relative.length][2];
        for (int i = 0; i < relative.length; i++) {
            absolute[i][0] = px + relative[i][0];
            absolute[i][1] = py + relative[i][1];
        }
        return absolute;
    }

    private void emit(GameEvent event) {
        events.add(event);
    }
}
