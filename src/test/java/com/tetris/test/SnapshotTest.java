package com.tetris.test;

import com.tetris.core.GameEngine;
import com.tetris.core.SevenBagRandomizer;
import com.tetris.model.GameSnapshot;

import java.util.List;

/** 快照不可变性测试：界面线程修改快照不应影响引擎。 */
final class SnapshotTest {

    private SnapshotTest() {
    }

    static void run() {
        GameEngine engine = new GameEngine(new SevenBagRandomizer(3L));
        engine.startNewGame();

        GameSnapshot first = engine.snapshot();
        first.grid()[19][0] = 9;
        first.pieceCells()[0][0] = 99;

        GameSnapshot second = engine.snapshot();
        TestRunner.equal("棋盘为深拷贝", 0, second.grid()[19][0]);
        TestRunner.check("方块坐标为新数组", second.pieceCells()[0][0] != 99);

        TestRunner.equal("预览列表长度", 5, second.nextQueue().size());
        boolean immutable = false;
        try {
            List<?> list = second.nextQueue();
            list.add(null);
        } catch (UnsupportedOperationException ex) {
            immutable = true;
        }
        TestRunner.check("预览列表不可修改", immutable);
    }
}
