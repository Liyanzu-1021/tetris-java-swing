package com.tetris.ui;

import com.tetris.model.GameSnapshot;
import com.tetris.model.GameStatus;
import com.tetris.model.PieceType;
import com.tetris.model.piece.PieceFactory;
import com.tetris.ui.theme.BlockPainter;
import com.tetris.ui.theme.Theme;
import com.tetris.util.Constants;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.EnumMap;
import java.util.Map;

/**
 * 侧栏：得分、最高分、等级、消行、连击、暂存区与“下一个”队列。
 */
@SuppressWarnings("serial")
public final class SidePanel extends JPanel {

    private static final int WIDTH = 236;
    private static final int PAD = 22;

    private final PieceFactory factory = new PieceFactory();
    private final Map<PieceType, int[][]> previewCache = new EnumMap<>(PieceType.class);

    private GameSnapshot snapshot;
    private int best;

    public SidePanel() {
        setPreferredSize(new Dimension(WIDTH,
                Constants.ROWS * Constants.CELL_SIZE + 2 * 12));
        setBackground(Theme.PANEL_BACKGROUND);
        setOpaque(true);
    }

    public void setSnapshot(GameSnapshot snapshot) {
        this.snapshot = snapshot;
        repaint();
    }

    public void setBest(int best) {
        this.best = best;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            paintContent(g2);
        } finally {
            g2.dispose();
        }
    }

    private void paintContent(Graphics2D g2) {
        g2.setPaint(new GradientPaint(0, 0, Theme.PANEL_BACKGROUND, 0, getHeight(),
                new Color(0x0E111C)));
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setFont(Theme.FONT_TITLE);
        g2.setColor(Theme.ACCENT);
        g2.drawString("TETRIS", PAD, 52);
        g2.setFont(Theme.FONT_SUBTITLE);
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawString("JAVA · SWING · 2026", PAD, 70);

        g2.setColor(new Color(0x252B42));
        g2.fillRect(PAD, 84, WIDTH - PAD * 2, 1);

        int score = snapshot == null ? 0 : snapshot.score();
        int level = snapshot == null ? 1 : snapshot.level();
        int lines = snapshot == null ? 0 : snapshot.lines();
        int combo = snapshot == null ? 0 : snapshot.combo();

        label(g2, "得分", 112);
        g2.setFont(Theme.FONT_VALUE);
        g2.setColor(Theme.TEXT);
        g2.drawString(format(score), PAD, 146);

        label(g2, "最高", 174);
        g2.setFont(Theme.FONT_MEDIUM);
        g2.setColor(new Color(0xF2C14E));
        g2.drawString(format(best), PAD, 198);

        label(g2, "等级", 228);
        g2.setFont(Theme.FONT_MEDIUM);
        g2.setColor(Theme.TEXT);
        g2.drawString(Integer.toString(level), PAD, 252);

        label(g2, "消行", 228, 112);
        g2.setFont(Theme.FONT_MEDIUM);
        g2.setColor(Theme.TEXT);
        g2.drawString(Integer.toString(lines), PAD + 112, 252);

        if (combo > 1) {
            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(Theme.ACCENT);
            g2.drawString("COMBO ×" + combo, PAD, 276);
        } else if (snapshot != null && snapshot.status() == GameStatus.GAME_OVER) {
            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(new Color(0xEF4F6C));
            g2.drawString("按 Enter 重新开始", PAD, 276);
        }

        // 暂存区
        label(g2, "暂存 (C)", 310);
        int holdY = 322;
        int holdH = 74;
        RoundRectangle2D holdBox = new RoundRectangle2D.Float(PAD, holdY,
                WIDTH - PAD * 2, holdH, 12, 12);
        g2.setColor(new Color(0x0B0E17));
        g2.fill(holdBox);
        g2.setColor(new Color(0x2A3048));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(holdBox);
        if (snapshot != null && snapshot.heldType() != null) {
            drawPreview(g2, snapshot.heldType(), PAD, holdY, WIDTH - PAD * 2, holdH);
        }

        // 下一个
        label(g2, "下一个", 428);
        int previewY = 440;
        int previewH = 32;
        int step = 35;
        if (snapshot != null) {
            int index = 0;
            for (PieceType type : snapshot.nextQueue()) {
                if (index >= Constants.NEXT_COUNT) {
                    break;
                }
                drawPreview(g2, type, PAD, previewY + index * step,
                        WIDTH - PAD * 2, previewH);
                index++;
            }
        }
    }

    private void label(Graphics2D g2, String text, int y) {
        label(g2, text, y, 0);
    }

    private void label(Graphics2D g2, String text, int y, int offsetX) {
        g2.setFont(Theme.FONT_LABEL);
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawString(text, PAD + offsetX, y);
    }

    private void drawPreview(Graphics2D g2, PieceType type, int boxX, int boxY,
                             int boxW, int boxH) {
        int[][] cells = previewCache.computeIfAbsent(type, factory::previewCells);
        int minX = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (int[] cell : cells) {
            minX = Math.min(minX, cell[0]);
            maxX = Math.max(maxX, cell[0]);
            minY = Math.min(minY, cell[1]);
            maxY = Math.max(maxY, cell[1]);
        }
        int cellSize = 13;
        int width = (maxX - minX + 1) * cellSize;
        int height = (maxY - minY + 1) * cellSize;
        int originX = boxX + (boxW - width) / 2 - minX * cellSize;
        int originY = boxY + (boxH - height) / 2 - minY * cellSize;

        for (int[] cell : cells) {
            BlockPainter.paint(g2, originX + cell[0] * cellSize,
                    originY + cell[1] * cellSize, cellSize, Theme.blockColor(type));
        }
    }

    private static String format(int value) {
        return String.format("%,d", value);
    }
}
