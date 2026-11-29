package com.tetris.model.piece;

import com.tetris.model.PieceType;
import com.tetris.util.Constants;

/**
 * 方块工厂。
 *
 * <p>集中负责两件事：</p>
 * <ol>
 *   <li>根据类型创建具体子类（简单工厂，避免调用方出现 switch）；</li>
 *   <li>把方块摆到出生位置：水平居中，最上面的格子贴住棋盘顶边。</li>
 * </ol>
 */
public final class PieceFactory {

    /**
     * 创建并定位一个新方块。
     *
     * @param type 方块类型
     * @return 已摆放在出生位置的方块
     */
    public AbstractPiece create(PieceType type) {
        AbstractPiece piece = switch (type) {
            case I -> new IPiece();
            case J -> new JPiece();
            case L -> new LPiece();
            case O -> new OPiece();
            case S -> new SPiece();
            case T -> new TPiece();
            case Z -> new ZPiece();
        };
        positionAtSpawn(piece);
        return piece;
    }

    private void positionAtSpawn(AbstractPiece piece) {
        int[][] cells = piece.cells();
        int minRow = Integer.MAX_VALUE;
        for (int[] cell : cells) {
            minRow = Math.min(minRow, cell[1]);
        }
        int x = (Constants.COLS - piece.size()) / 2;
        int y = -minRow; // 让最上面的格子恰好落在第 0 行
        piece.setTransform(0, x, y);
    }

    /**
     * 仅用于预览：返回某类型在出生旋转下的相对格子。
     *
     * @param type 方块类型
     * @return 相对坐标数组
     */
    public int[][] previewCells(PieceType type) {
        return create(type).cells();
    }
}
