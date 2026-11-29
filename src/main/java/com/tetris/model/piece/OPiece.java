package com.tetris.model.piece;

import com.tetris.model.PieceType;

/** O 形方块：旋转不变。 */
public final class OPiece extends AbstractPiece {

    private static final int[][] SHAPE = {
            {1, 1},
            {1, 1}
    };

    public OPiece() {
        super(PieceType.O, SHAPE);
    }
}
