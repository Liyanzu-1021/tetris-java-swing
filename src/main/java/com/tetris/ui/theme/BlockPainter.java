package com.tetris.ui.theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

/**
 * 方块绘制工具：普通方块、幽灵方块、预览方块共用同一套画法。
 */
public final class BlockPainter {

    private BlockPainter() {
    }

    /**
     * 画一个实心方块（带渐变与高光，避免纯色块显得扁平）。
     *
     * @param g2     画笔
     * @param x      左上角 x
     * @param y      左上角 y
     * @param size   格子边长
     * @param base   主色
     */
    public static void paint(Graphics2D g2, int x, int y, int size, Color base) {
        int inset = Math.max(1, Math.round(size * 0.08f));
        int w = size - inset * 2;
        if (w <= 1) {
            return;
        }
        float arc = size * 0.22f;
        RoundRectangle2D shape = new RoundRectangle2D.Float(x + inset, y + inset, w, w, arc, arc);

        g2.setPaint(new GradientPaint(
                x, y, base.brighter(),
                x, y + size, base.darker()));
        g2.fill(shape);

        // 顶部高光
        g2.setColor(new Color(255, 255, 255, 55));
        g2.setStroke(new BasicStroke(Math.max(1f, size * 0.06f)));
        g2.draw(new RoundRectangle2D.Float(
                x + inset + 1.5f, y + inset + 1.5f, w - 3f, w * 0.42f, arc, arc));

        // 外描边
        g2.setColor(base.darker().darker());
        g2.setStroke(new BasicStroke(Math.max(1f, size * 0.05f)));
        g2.draw(shape);
    }

    /**
     * 画幽灵落点：半透明填充 + 虚线描边。
     */
    public static void paintGhost(Graphics2D g2, int x, int y, int size, Color base) {
        int inset = Math.max(1, Math.round(size * 0.1f));
        int w = size - inset * 2;
        if (w <= 1) {
            return;
        }
        float arc = size * 0.22f;
        RoundRectangle2D shape = new RoundRectangle2D.Float(x + inset, y + inset, w, w, arc, arc);
        g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), 45));
        g2.fill(shape);
        g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), 170));
        g2.setStroke(new BasicStroke(Math.max(1f, size * 0.06f)));
        g2.draw(shape);
    }
}
