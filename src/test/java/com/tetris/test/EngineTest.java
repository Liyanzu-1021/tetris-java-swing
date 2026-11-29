package com.tetris.test;

import com.tetris.core.GameEngine;
import com.tetris.core.PieceSupplier;
import com.tetris.core.SevenBagRandomizer;
import com.tetris.model.GameSnapshot;
import com.tetris.model.GameStatus;
import com.tetris.model.PieceType;

/** 规则引擎集成测试：生成、移动、旋转、暂存、暂停、游戏结束。 */
final class EngineTest {

    private EngineTest() {
    }

    static void run() {
        GameEngine engine = new GameEngine(
                new FixedSupplier(PieceType.T, PieceType.I, PieceType.O));
        engine.startNewGame();

        TestRunner.equal("开始后状态为 RUNNING", GameStatus.RUNNING, engine.status());
        GameSnapshot initial = engine.snapshot();
        TestRunner.equal("首个方块为 T", PieceType.T, initial.pieceType());
        TestRunner.equal("预览队列长度为 5", 5, initial.nextQueue().size());
        TestRunner.equal("初始得分为 0", 0, engine.score());

        // 左边界
        for (int i = 0; i < 20; i++) {
            engine.move(-1);
        }
        TestRunner.equal("左移不越过边界", 0, minX(engine.snapshot().pieceCells()));

        // 右边界
        for (int i = 0; i < 20; i++) {
            engine.move(1);
        }
        TestRunner.equal("右移不越过边界", 9, maxX(engine.snapshot().pieceCells()));

        // 回到中间后旋转四次应回到原状态
        for (int i = 0; i < 4; i++) {
            engine.move(-1);
        }
        int[][] beforeRotation = engine.snapshot().pieceCells();
        for (int i = 0; i < 4; i++) {
            TestRunner.check("第 " + (i + 1) + " 次顺时针旋转成功", engine.rotate(1));
        }
        TestRunner.check("旋转四次回到原形态",
                sameCells(beforeRotation, engine.snapshot().pieceCells()));

        // 硬降
        int scoreBeforeDrop = engine.score();
        engine.hardDrop();
        TestRunner.equal("硬降后锁定 4 格", 4, occupiedCells(engine.snapshot()));
        TestRunner.check("硬降获得分数", engine.score() > scoreBeforeDrop);
        TestRunner.equal("硬降后进入下一个方块", PieceType.I, engine.snapshot().pieceType());

        // 暂存
        TestRunner.equal("暂存前为空", null, engine.snapshot().heldType());
        engine.hold();
        GameSnapshot afterHold = engine.snapshot();
        TestRunner.equal("暂存后持有 I", PieceType.I, afterHold.heldType());
        TestRunner.equal("暂存后当前为 O", PieceType.O, afterHold.pieceType());

        // 同一个方块只能暂存一次
        engine.hold();
        TestRunner.equal("连续暂存无效（仍持有 I）", PieceType.I, engine.snapshot().heldType());
        TestRunner.equal("连续暂存无效（当前仍为 O）", PieceType.O, engine.snapshot().pieceType());

        engine.hardDrop();
        engine.hold();
        GameSnapshot swapped = engine.snapshot();
        TestRunner.equal("锁定后可再次暂存，持有 T", PieceType.T, swapped.heldType());
        TestRunner.equal("交换后当前为 I", PieceType.I, swapped.pieceType());

        // 暂停
        GameSnapshot beforePause = engine.snapshot();
        int scoreBeforePause = engine.score();
        engine.togglePause();
        TestRunner.equal("暂停状态", GameStatus.PAUSED, engine.status());
        engine.tick(1000);
        TestRunner.check("暂停时方块不移动",
                sameCells(beforePause.pieceCells(), engine.snapshot().pieceCells()));
        TestRunner.equal("暂停时得分不变", scoreBeforePause, engine.score());
        engine.togglePause();
        TestRunner.equal("恢复运行", GameStatus.RUNNING, engine.status());

        // 游戏结束
        GameEngine over = new GameEngine(new SevenBagRandomizer(7L));
        over.startNewGame();
        int guard = 0;
        while (over.status() == GameStatus.RUNNING && guard++ < 300) {
            over.hardDrop();
        }
        TestRunner.equal("持续硬降最终游戏结束", GameStatus.GAME_OVER, over.status());
        TestRunner.check("结束后不能再移动", !over.move(1));
        TestRunner.check("结束后不能再旋转", !over.rotate(1));
        over.tick(1000);
        TestRunner.equal("结束后状态不再变化", GameStatus.GAME_OVER, over.status());
    }

    private static int minX(int[][] cells) {
        int min = Integer.MAX_VALUE;
        for (int[] cell : cells) {
            min = Math.min(min, cell[0]);
        }
        return min;
    }

    private static int maxX(int[][] cells) {
        int max = Integer.MIN_VALUE;
        for (int[] cell : cells) {
            max = Math.max(max, cell[0]);
        }
        return max;
    }

    private static int occupiedCells(GameSnapshot snapshot) {
        int count = 0;
        for (byte[] row : snapshot.grid()) {
            for (byte value : row) {
                if (value != 0) {
                    count++;
                }
            }
        }
        return count;
    }

    private static boolean sameCells(int[][] a, int[][] b) {
        if (a == null || b == null) {
            return a == b;
        }
        if (a.length != b.length) {
            return false;
        }
        for (int i = 0; i < a.length; i++) {
            if (a[i][0] != b[i][0] || a[i][1] != b[i][1]) {
                return false;
            }
        }
        return true;
    }

    /** 固定序列方块来源，便于断言。 */
    private static final class FixedSupplier implements PieceSupplier {
        private final PieceType[] types;
        private int index;

        private FixedSupplier(PieceType... types) {
            this.types = types;
        }

        @Override
        public PieceType next() {
            return types[index++ % types.length];
        }
    }
}
