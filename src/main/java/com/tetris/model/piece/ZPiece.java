package com.tetris.model.piece;

import com.tetris.model.PieceType;

/** Z 形方块。 */
public final class ZPiece extends AbstractPiece {

    private static final int[][] SHAPE = {
            {1, 1, 0},
            {0, 1, 1},
            {0, 0, 0}
    };

    public ZPiece() {
        super(PieceType.Z, SHAPE);
    }
}
