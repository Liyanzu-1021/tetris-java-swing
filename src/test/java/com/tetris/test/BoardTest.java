package com.tetris.test;

import com.tetris.model.Board;
import com.tetris.model.PieceType;
import com.tetris.model.piece.AbstractPiece;
import com.tetris.model.piece.PieceFactory;

/** 棋盘几何与消行测试。 */
final class BoardTest {

    private BoardTest() {
    }

    static void run() {
        Board board = new Board();
        TestRunner.equal("棋盘行数", 20, board.rows());
        TestRunner.equal("棋盘列数", 10, board.cols());
        TestRunner.check("新棋盘为空", board.isRowEmpty(19));
        TestRunner.equal("新棋盘高度", 0, board.stackHeight());

        PieceFactory factory = new PieceFactory();
        AbstractPiece t = factory.create(PieceType.T);
        TestRunner.equal("T 形格子数", 4, t.cells().length);
        TestRunner.check("T 可放在底部", board.canPlace(t.cells(), 3, 17));
        TestRunner.check("T 不能越过底部", !board.canPlace(t.cells(), 3, 19));
        TestRunner.check("T 不能越过左边界", !board.canPlace(t.cells(), -1, 17));
        TestRunner.check("T 不能越过右边界", !board.canPlace(t.cells(), 8, 17));
        TestRunner.check("允许暂时位于棋盘上方", board.canPlace(t.cells(), 3, -1));

        // 锁定
        t.setTransform(0, 3, 17);
        TestRunner.check("锁定成功", board.lock(t));
        byte tId = (byte) (PieceType.T.id() + 1);
        TestRunner.equal("锁定的格子数", tId, board.cell(18, 3));
        TestRunner.equal("锁定的格子数", tId, board.cell(18, 4));
        TestRunner.equal("锁定的格子数", tId, board.cell(18, 5));
        TestRunner.equal("锁定的格子数", tId, board.cell(17, 4));
        TestRunner.equal("重复读取同一格内容一致", tId, board.cell(18, 4));

        // 单行消除
        Board single = new Board();
        for (int col = 0; col < 9; col++) {
            single.setCell(19, col, (byte) 1);
        }
        single.setCell(18, 0, (byte) 2);
        TestRunner.equal("缺一格不消除", 0, single.clearFullRows());
        single.setCell(19, 9, (byte) 1);
        TestRunner.equal("满行消除一行", 1, single.clearFullRows());
        TestRunner.equal("上方内容整体下移", 2, single.cell(19, 0));
        TestRunner.equal("原位置清空", 0, single.cell(18, 0));

        // 双行消除
        Board doubleBoard = new Board();
        for (int row = 18; row <= 19; row++) {
            for (int col = 0; col < 9; col++) {
                doubleBoard.setCell(row, col, (byte) 3);
            }
        }
        TestRunner.equal("缺格时不消除", 0, doubleBoard.clearFullRows());
        for (int row = 18; row <= 19; row++) {
            doubleBoard.setCell(row, 9, (byte) 3);
        }
        TestRunner.equal("满两行消除两行", 2, doubleBoard.clearFullRows());
        TestRunner.check("消除后棋盘为空", doubleBoard.isRowEmpty(18) && doubleBoard.isRowEmpty(19));

        // 上方内容在多行消除后的落位
        Board shift = new Board();
        for (int col = 0; col < 10; col++) {
            shift.setCell(19, col, (byte) 4);
            shift.setCell(18, col, (byte) 4);
        }
        shift.setCell(17, 3, (byte) 5);
        TestRunner.equal("消除两行", 2, shift.clearFullRows());
        TestRunner.equal("上方方块下落两行", 5, shift.cell(19, 3));
    }
}
