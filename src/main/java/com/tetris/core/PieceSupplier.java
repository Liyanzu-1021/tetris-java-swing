package com.tetris.core;

import com.tetris.model.PieceType;

/**
 * 方块来源抽象。
 *
 * <p>引擎只依赖这个接口，因此可以方便地替换为固定序列（测试）、
 * 7-bag（正式游戏）或“下一个必为 I”的调试模式。</p>
 */
public interface PieceSupplier {

    /** 取下一个方块类型。 */
    PieceType next();
}
