package com.tetris.model.piece;

import com.tetris.model.PieceType;

/** S 形方块。 */
public final class SPiece extends AbstractPiece {

    private static final int[][] SHAPE = {
            {0, 1, 1},
            {1, 1, 0},
            {0, 0, 0}
    };

    public SPiece() {
        super(PieceType.S, SHAPE);
    }
}
