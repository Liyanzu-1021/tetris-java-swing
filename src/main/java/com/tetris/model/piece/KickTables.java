package com.tetris.model.piece;

import com.tetris.model.PieceType;

import java.util.HashMap;
import java.util.Map;

/**
 * SRS（Super Rotation System）踢墙偏移表。
 *
 * <p>方块贴着墙或贴着堆叠时，直接旋转会碰撞；此时依次尝试一组候选偏移，
 * 只要有一个位置合法就完成旋转。I 形与 J/L/S/T/Z 使用不同的表，O 形不参与旋转。</p>
 *
 * <p>官方表的 y 轴向上为正，本项目屏幕坐标 y 向下，故所有 y 分量取反。</p>
 */
public final class KickTables {

    /** 无偏移（O 形、同一旋转状态）。 */
    private static final int[][] NONE = {{0, 0}};

    /** J/L/S/T/Z 的踢墙表，key = from * 4 + to。 */
    private static final Map<Integer, int[][]> JLSTZ = new HashMap<>();

    /** I 形的踢墙表。 */
    private static final Map<Integer, int[][]> I = new HashMap<>();

    static {
        // ---- J/L/S/T/Z：顺时针 ----
        put(JLSTZ, 0, 1, cell(0, 0), cell(-1, 0), cell(-1, -1), cell(0, 2), cell(-1, 2));
        put(JLSTZ, 1, 2, cell(0, 0), cell(1, 0), cell(1, 1), cell(0, -2), cell(1, -2));
        put(JLSTZ, 2, 3, cell(0, 0), cell(1, 0), cell(1, -1), cell(0, 2), cell(1, 2));
        put(JLSTZ, 3, 0, cell(0, 0), cell(-1, 0), cell(-1, 1), cell(0, -2), cell(-1, -2));
        // ---- J/L/S/T/Z：逆时针 ----
        put(JLSTZ, 1, 0, cell(0, 0), cell(1, 0), cell(1, 1), cell(0, -2), cell(1, -2));
        put(JLSTZ, 2, 1, cell(0, 0), cell(-1, 0), cell(-1, -1), cell(0, 2), cell(-1, 2));
        put(JLSTZ, 3, 2, cell(0, 0), cell(-1, 0), cell(-1, 1), cell(0, -2), cell(-1, -2));
        put(JLSTZ, 0, 3, cell(0, 0), cell(1, 0), cell(1, -1), cell(0, 2), cell(1, 2));

        // ---- I：顺时针 ----
        put(I, 0, 1, cell(0, 0), cell(-2, 0), cell(1, 0), cell(-2, 1), cell(1, -2));
        put(I, 1, 2, cell(0, 0), cell(-1, 0), cell(2, 0), cell(-1, -2), cell(2, 1));
        put(I, 2, 3, cell(0, 0), cell(2, 0), cell(-1, 0), cell(2, -1), cell(-1, 2));
        put(I, 3, 0, cell(0, 0), cell(1, 0), cell(-2, 0), cell(1, 2), cell(-2, -1));
        // ---- I：逆时针 ----
        put(I, 1, 0, cell(0, 0), cell(2, 0), cell(-1, 0), cell(2, -1), cell(-1, 2));
        put(I, 2, 1, cell(0, 0), cell(1, 0), cell(-2, 0), cell(1, 2), cell(-2, -1));
        put(I, 3, 2, cell(0, 0), cell(-2, 0), cell(1, 0), cell(-2, 1), cell(1, -2));
        put(I, 0, 3, cell(0, 0), cell(-1, 0), cell(2, 0), cell(-1, -2), cell(2, 1));
    }

    private KickTables() {
    }

    private static int[] cell(int dx, int dy) {
        return new int[]{dx, dy};
    }

    private static void put(Map<Integer, int[][]> table, int from, int to, int[]... offsets) {
        table.put(from * 4 + to, offsets);
    }

    /**
     * 查询踢墙候选偏移。
     *
     * @param type 方块类型
     * @param from 起始旋转状态 0..3
     * @param to   目标旋转状态 0..3
     * @return 偏移数组，按尝试顺序排列
     */
    public static int[][] offsets(PieceType type, int from, int to) {
        if (type == PieceType.O || from == to) {
            return NONE;
        }
        Map<Integer, int[][]> table = (type == PieceType.I) ? I : JLSTZ;
        int[][] offsets = table.get(from * 4 + to);
        return offsets != null ? offsets : NONE;
    }
}
