package com.tetris.test;

import com.tetris.core.SevenBagRandomizer;
import com.tetris.model.PieceType;

import java.util.EnumSet;
import java.util.Set;

/** 7-bag 随机发生器测试。 */
final class SevenBagTest {

    private SevenBagTest() {
    }

    static void run() {
        SevenBagRandomizer randomizer = new SevenBagRandomizer(20261129L);
        int bags = 100;
        Set<PieceType> all = EnumSet.noneOf(PieceType.class);

        for (int bag = 0; bag < bags; bag++) {
            Set<PieceType> current = EnumSet.noneOf(PieceType.class);
            for (int i = 0; i < 7; i++) {
                PieceType type = randomizer.next();
                TestRunner.check("每袋内不重复: " + type, current.add(type));
                all.add(type);
            }
        }
        TestRunner.equal("100 袋覆盖全部 7 种", 7, all.size());

        // 相同种子必须产生相同序列
        SevenBagRandomizer a = new SevenBagRandomizer(42L);
        SevenBagRandomizer b = new SevenBagRandomizer(42L);
        for (int i = 0; i < 70; i++) {
            TestRunner.equal("相同种子第 " + i + " 个方块", a.next(), b.next());
        }
    }
}
