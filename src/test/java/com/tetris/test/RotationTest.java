package com.tetris.test;

import com.tetris.model.PieceType;
import com.tetris.model.piece.AbstractPiece;
import com.tetris.model.piece.KickTables;
import com.tetris.model.piece.PieceFactory;

import java.util.HashSet;
import java.util.Set;

/** 旋转状态与 SRS 踢墙表测试。 */
final class RotationTest {

    private RotationTest() {
    }

    static void run() {
        PieceFactory factory = new PieceFactory();
        for (PieceType type : PieceType.values()) {
            AbstractPiece piece = factory.create(type);
            TestRunner.equal(type + " 由 4 格组成", 4, piece.cells().length);

            int distinct = distinctStates(piece);
            if (type == PieceType.I) {
                // I 只有“横/竖”两种朝向，但 SRS 的 4 个状态在 4×4 包围盒中位置不同
                TestRunner.equal("I 有 4 个 SRS 状态", 4, distinct);
            } else if (type == PieceType.O) {
                TestRunner.equal("O 旋转不变", 1, distinct);
            } else {
                TestRunner.equal(type + " 有 4 种旋转形态", 4, distinct);
            }

            // 四个旋转状态都必须恰好 4 格
            for (int rotation = 0; rotation < 4; rotation++) {
                TestRunner.equal(type + " 状态 " + rotation + " 格数",
                        4, piece.cellsAt(rotation).length);
            }
        }

        // 踢墙表的基本形状
        TestRunner.equal("O 形无踢墙偏移", 1, KickTables.offsets(PieceType.O, 0, 1).length);
        TestRunner.equal("同一状态无偏移", 1, KickTables.offsets(PieceType.T, 2, 2).length);
        TestRunner.equal("J 形 0→R 第一候选", 0, KickTables.offsets(PieceType.J, 0, 1)[0][0]);
        TestRunner.equal("J 形 0→R 第一候选", 0, KickTables.offsets(PieceType.J, 0, 1)[0][1]);
        TestRunner.equal("J 形 0→R 第二候选 x", -1, KickTables.offsets(PieceType.J, 0, 1)[1][0]);
        TestRunner.equal("I 形 0→R 第二候选 x", -2, KickTables.offsets(PieceType.I, 0, 1)[1][0]);
        TestRunner.equal("I 形踢墙候选数", 5, KickTables.offsets(PieceType.I, 0, 1).length);

        // 每个有向旋转都应有表项，且第一个候选为 (0,0)
        for (PieceType type : new PieceType[]{PieceType.J, PieceType.L,
                PieceType.S, PieceType.T, PieceType.Z, PieceType.I}) {
            for (int from = 0; from < 4; from++) {
                int cw = (from + 1) % 4;
                int ccw = (from + 3) % 4;
                TestRunner.check(type + " " + from + "→" + cw + " 存在踢墙表",
                        KickTables.offsets(type, from, cw).length >= 1);
                TestRunner.equal(type + " " + from + "→" + cw + " 首选无偏移",
                        0, KickTables.offsets(type, from, cw)[0][0]);
                TestRunner.check(type + " " + from + "→" + ccw + " 存在踢墙表",
                        KickTables.offsets(type, from, ccw).length >= 1);
            }
        }
    }

    private static int distinctStates(AbstractPiece piece) {
        Set<String> seen = new HashSet<>();
        for (int rotation = 0; rotation < 4; rotation++) {
            seen.add(canonical(piece.cellsAt(rotation)));
        }
        return seen.size();
    }

    private static String canonical(int[][] cells) {
        // 旋转不保证格子顺序一致，因此先排序再比较
        java.util.List<String> keys = new java.util.ArrayList<>();
        for (int[] cell : cells) {
            keys.add(cell[0] + "," + cell[1]);
        }
        java.util.Collections.sort(keys);
        return String.join(";", keys);
    }
}
