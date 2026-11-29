package com.tetris.model.piece;

import com.tetris.model.PieceType;

/** T 形方块。 */
public final class TPiece extends AbstractPiece {

    private static final int[][] SHAPE = {
            {0, 1, 0},
            {1, 1, 1},
            {0, 0, 0}
    };

    public TPiece() {
        super(PieceType.T, SHAPE);
    }
}
