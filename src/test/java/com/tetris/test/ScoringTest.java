package com.tetris.test;

import com.tetris.core.StandardScorePolicy;

/** 计分策略测试。 */
final class ScoringTest {

    private ScoringTest() {
    }

    static void run() {
        StandardScorePolicy policy = new StandardScorePolicy();

        TestRunner.equal("单行 1 级", 100, policy.lineClear(1, 1, 1));
        TestRunner.equal("双行 1 级", 300, policy.lineClear(2, 1, 1));
        TestRunner.equal("三行 1 级", 500, policy.lineClear(3, 1, 1));
        TestRunner.equal("四行 1 级", 800, policy.lineClear(4, 1, 1));
        TestRunner.equal("四行 2 级", 1600, policy.lineClear(4, 2, 1));
        TestRunner.equal("单行 5 级", 500, policy.lineClear(1, 5, 1));

        TestRunner.equal("首次连击无加成", 300, policy.lineClear(2, 1, 1));
        TestRunner.equal("二连击加成 50", 350, policy.lineClear(2, 1, 2));
        TestRunner.equal("三连击加成 100", 400, policy.lineClear(2, 1, 3));

        TestRunner.equal("软降 1 分/格", 5, policy.softDrop(5));
        TestRunner.equal("硬降 2 分/格", 10, policy.hardDrop(5));
        TestRunner.equal("零距离硬降", 0, policy.hardDrop(0));
        TestRunner.equal("无效行数", 0, policy.lineClear(0, 3, 2));
    }
}
