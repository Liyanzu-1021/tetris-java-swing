package com.tetris.model.piece;

import com.tetris.model.PieceType;

/** J 形方块。 */
public final class JPiece extends AbstractPiece {

    private static final int[][] SHAPE = {
            {1, 0, 0},
            {1, 1, 1},
            {0, 0, 0}
    };

    public JPiece() {
        super(PieceType.J, SHAPE);
    }
}
