package com.tetris.core;

import com.tetris.input.InputAction;
import com.tetris.input.InputState;
import com.tetris.model.GameSnapshot;
import com.tetris.util.Constants;

import java.util.List;
import java.util.concurrent.locks.LockSupport;

/**
 * 游戏循环线程。
 *
 * <p>以约 60 FPS 推进：</p>
 * <ol>
 *   <li>取一次性动作（旋转/硬降/暂存）；</li>
 *   <li>根据按住方向计算 DAS 连续移动；</li>
 *   <li>把时间步长交给引擎推进重力与锁定计时；</li>
 *   <li>生成快照并回调界面。</li>
 * </ol>
 *
 * <p>把“时间推进”放在独立线程，而不是 Swing 定时器里，
 * 可以避免界面卡顿影响游戏节奏；界面只负责按快照绘制。</p>
 */
public final class GameLoop implements Runnable {

    /** 每帧回调。 */
    public interface Listener {
        /**
         * @param snapshot 本帧快照
         * @param events   本帧产生的事件
         */
        void onFrame(GameSnapshot snapshot, List<GameEvent> events);
    }

    private final GameEngine engine;
    private final InputState input;
    private final Listener listener;
    private final Thread thread;

    private volatile boolean running;

    private int lastDirection;
    private long repeatTimer;

    public GameLoop(GameEngine engine, InputState input, Listener listener) {
        this.engine = engine;
        this.input = input;
        this.listener = listener;
        this.thread = new Thread(this, "tetris-game-loop");
        this.thread.setDaemon(true);
    }

    public void start() {
        if (running) {
            return;
        }
        running = true;
        thread.start();
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        long previous = System.nanoTime();
        while (running) {
            long frameStart = System.nanoTime();
            int delta = (int) Math.min(Constants.MAX_FRAME_DELTA_MS,
                    (frameStart - previous) / 1_000_000L);
            previous = frameStart;

            try {
                processActions();
                processHorizontal(delta);
                engine.setSoftDrop(input.softDropHeld());
                engine.tick(delta);
                listener.onFrame(engine.snapshot(), engine.drainEvents());
            } catch (RuntimeException ex) {
                // 单帧异常不应让整个游戏静默退出；打印后继续下一帧。
                ex.printStackTrace();
            }

            long elapsed = System.nanoTime() - frameStart;
            long sleepNanos = Constants.FRAME_INTERVAL_MS * 1_000_000L - elapsed;
            if (sleepNanos > 0) {
                LockSupport.parkNanos(sleepNanos);
            }
        }
    }

    private void processActions() {
        List<InputAction> actions = input.drainActions();
        for (InputAction action : actions) {
            switch (action) {
                case ROTATE_CW -> engine.rotate(1);
                case ROTATE_CCW -> engine.rotate(-1);
                case HARD_DROP -> engine.hardDrop();
                case HOLD -> engine.hold();
            }
        }
    }

    /**
     * DAS：刚按下立即移动一格，按住超过延迟后按固定间隔重复。
     */
    private void processHorizontal(int delta) {
        int direction = input.horizontalDirection();
        if (direction == 0) {
            lastDirection = 0;
            repeatTimer = 0;
            return;
        }
        if (direction != lastDirection) {
            engine.move(direction);
            lastDirection = direction;
            repeatTimer = Constants.DAS_DELAY_MS;
            return;
        }
        repeatTimer -= delta;
        if (repeatTimer <= 0) {
            engine.move(direction);
            repeatTimer = Constants.DAS_REPEAT_MS;
        }
    }
}
