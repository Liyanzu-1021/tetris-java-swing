package com.tetris.model.piece;

import com.tetris.model.PieceType;

/** I 形方块：4×4 包围盒，旋转后只有两种不同形态。 */
public final class IPiece extends AbstractPiece {

    private static final int[][] SHAPE = {
            {0, 0, 0, 0},
            {1, 1, 1, 1},
            {0, 0, 0, 0},
            {0, 0, 0, 0}
    };

    public IPiece() {
        super(PieceType.I, SHAPE);
    }
}
