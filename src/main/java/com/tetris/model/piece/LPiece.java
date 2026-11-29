package com.tetris.model.piece;

import com.tetris.model.PieceType;

/** L 形方块。 */
public final class LPiece extends AbstractPiece {

    private static final int[][] SHAPE = {
            {0, 0, 1},
            {1, 1, 1},
            {0, 0, 0}
    };

    public LPiece() {
        super(PieceType.L, SHAPE);
    }
}
