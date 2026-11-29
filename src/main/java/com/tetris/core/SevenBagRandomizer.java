package com.tetris.core;

import com.tetris.model.PieceType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * 7-bag 随机发生器：把 7 种方块打乱成一袋依次发放，发完再洗下一袋。
 *
 * <p>相比逐次独立随机，7-bag 能保证任意 7 个连续方块恰好各出现一次，
 * 避免长时间不出 I 形（“旱灾”）的糟糕体验，是现代俄罗斯方块的标准做法。</p>
 */
public final class SevenBagRandomizer implements PieceSupplier {

    private final Random random;
    private final Deque<PieceType> bag = new ArrayDeque<>();

    public SevenBagRandomizer(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public synchronized PieceType next() {
        if (bag.isEmpty()) {
            refill();
        }
        return bag.removeFirst();
    }

    private void refill() {
        List<PieceType> pieces = new ArrayList<>(List.of(PieceType.values()));
        Collections.shuffle(pieces, random);
        bag.addAll(pieces);
    }

    /**
     * 仅供演示/测试：生成一袋打乱序列。
     */
    public static List<PieceType> shuffleBag(Random random) {
        List<PieceType> pieces = new ArrayList<>(List.of(PieceType.values()));
        Collections.shuffle(pieces, random);
        return pieces;
    }
}
