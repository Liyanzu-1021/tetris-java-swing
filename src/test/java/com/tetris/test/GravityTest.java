package com.tetris.test;

import com.tetris.core.Gravity;

/** 重力曲线测试。 */
final class GravityTest {

    private GravityTest() {
    }

    static void run() {
        TestRunner.equal("1 级下落间隔", 800, Gravity.intervalMs(1));
        TestRunner.equal("10 级下落间隔", 100, Gravity.intervalMs(10));
        TestRunner.equal("20 级下落间隔", 33, Gravity.intervalMs(20));
        TestRunner.equal("等级 0 截断为 1 级", 800, Gravity.intervalMs(0));
        TestRunner.equal("超过上限截断为最快", 33, Gravity.intervalMs(99));
        TestRunner.equal("重力表等级数", 20, Gravity.maxLevel());

        boolean monotonic = true;
        for (int level = 2; level <= 20; level++) {
            if (Gravity.intervalMs(level) > Gravity.intervalMs(level - 1)) {
                monotonic = false;
            }
        }
        TestRunner.check("等级越高下落越快（单调不增）", monotonic);
    }
}
