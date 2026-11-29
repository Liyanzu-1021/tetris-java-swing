package com.tetris.ui;

import com.tetris.model.GameSnapshot;
import com.tetris.model.GameStatus;
import com.tetris.model.PieceType;
import com.tetris.ui.theme.BlockPainter;
import com.tetris.ui.theme.Theme;
import com.tetris.util.Constants;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * 棋盘绘制面板。
 *
 * <p>只负责“把快照画出来”，不参与任何规则计算；窗口缩放时格子尺寸自适应。</p>
 */
@SuppressWarnings("serial")
public final class GamePanel extends JPanel {

    private static final int INSET = 12;

    private GameSnapshot snapshot;
    private boolean showGrid = true;
    private boolean showGhost = true;

    public GamePanel() {
        setBackground(Theme.WINDOW_BACKGROUND);
        setPreferredSize(new Dimension(
                Constants.COLS * Constants.CELL_SIZE + INSET * 2,
                Constants.ROWS * Constants.CELL_SIZE + INSET * 2));
        setFocusable(true);
        setOpaque(true);
    }

    /** 更新要显示的快照并触发重绘。 */
    public void setSnapshot(GameSnapshot snapshot) {
        this.snapshot = snapshot;
        repaint();
    }

    public boolean isShowGrid() {
        return showGrid;
    }

    public void setShowGrid(boolean showGrid) {
        this.showGrid = showGrid;
        repaint();
    }

    public boolean isShowGhost() {
        return showGhost;
    }

    public void setShowGhost(boolean showGhost) {
        this.showGhost = showGhost;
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
            paintBoard(g2);
        } finally {
            g2.dispose();
        }
    }

    private void paintBoard(Graphics2D g2) {
        int cell = cellSize();
        int boardW = cell * Constants.COLS;
        int boardH = cell * Constants.ROWS;
        int ox = (getWidth() - boardW) / 2;
        int oy = (getHeight() - boardH) / 2;

        // 外框
        g2.setColor(new Color(0x171B2A));
        g2.fill(new RoundRectangle2D.Float(ox - 9, oy - 9, boardW + 18, boardH + 18, 18, 18));
        g2.setColor(new Color(0x2B3350));
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(new RoundRectangle2D.Float(ox - 9, oy - 9, boardW + 18, boardH + 18, 18, 18));

        // 棋盘背景
        g2.setPaint(new GradientPaint(ox, oy, Theme.BOARD_BACKGROUND,
                ox, oy + boardH, new Color(0x080A10)));
        g2.fillRect(ox, oy, boardW, boardH);

        if (snapshot == null) {
            drawCentered(g2, "准备中…", ox, oy, boardW, boardH, Theme.FONT_MEDIUM, Theme.TEXT_MUTED);
            return;
        }

        if (showGrid) {
            g2.setColor(new Color(255, 255, 255, 10));
            g2.setStroke(new BasicStroke(1f));
            for (int col = 1; col < Constants.COLS; col++) {
                int x = ox + col * cell;
                g2.drawLine(x, oy, x, oy + boardH);
            }
            for (int row = 1; row < Constants.ROWS; row++) {
                int y = oy + row * cell;
                g2.drawLine(ox, y, ox + boardW, y);
            }
        }

        // 已固定的堆叠
        byte[][] grid = snapshot.grid();
        for (int row = 0; row < Constants.ROWS; row++) {
            for (int col = 0; col < Constants.COLS; col++) {
                byte value = grid[row][col];
                if (value != 0) {
                    PieceType type = PieceType.byId(value - 1);
                    BlockPainter.paint(g2, ox + col * cell, oy + row * cell,
                            cell, Theme.blockColor(type));
                }
            }
        }

        // 幽灵落点
        if (showGhost && snapshot.ghostCells() != null && snapshot.pieceType() != null) {
            Color color = Theme.blockColor(snapshot.pieceType());
            for (int[] c : snapshot.ghostCells()) {
                if (c[1] >= 0) {
                    BlockPainter.paintGhost(g2, ox + c[0] * cell, oy + c[1] * cell, cell, color);
                }
            }
        }

        // 当前方块
        if (snapshot.pieceCells() != null && snapshot.pieceType() != null) {
            Color color = Theme.blockColor(snapshot.pieceType());
            for (int[] c : snapshot.pieceCells()) {
                if (c[1] >= 0) {
                    BlockPainter.paint(g2, ox + c[0] * cell, oy + c[1] * cell, cell, color);
                }
            }
        }

        GameStatus status = snapshot.status();
        if (status == GameStatus.PAUSED) {
            drawOverlay(g2, ox, oy, boardW, boardH, "已暂停", "按 P 或 Esc 继续");
        } else if (status == GameStatus.GAME_OVER) {
            drawOverlay(g2, ox, oy, boardW, boardH, "游戏结束",
                    "得分 " + snapshot.score() + " · 按 Enter 重新开始");
        }
    }

    private void drawOverlay(Graphics2D g2, int ox, int oy, int w, int h,
                             String title, String subtitle) {
        g2.setColor(Theme.OVERLAY);
        g2.fillRect(ox, oy, w, h);

        FontMetrics titleMetrics = g2.getFontMetrics(Theme.FONT_OVERLAY_TITLE);
        g2.setFont(Theme.FONT_OVERLAY_TITLE);
        g2.setColor(Theme.TEXT);
        int titleX = ox + (w - titleMetrics.stringWidth(title)) / 2;
        g2.drawString(title, titleX, oy + h / 2 - 6);

        g2.setFont(Theme.FONT_OVERLAY_TEXT);
        g2.setColor(Theme.ACCENT);
        FontMetrics subMetrics = g2.getFontMetrics();
        int subX = ox + (w - subMetrics.stringWidth(subtitle)) / 2;
        g2.drawString(subtitle, subX, oy + h / 2 + 26);
    }

    private void drawCentered(Graphics2D g2, String text, int x, int y, int w, int h,
                              java.awt.Font font, Color color) {
        g2.setFont(font);
        g2.setColor(color);
        FontMetrics metrics = g2.getFontMetrics();
        g2.drawString(text, x + (w - metrics.stringWidth(text)) / 2, y + h / 2);
    }

    private int cellSize() {
        int byWidth = (getWidth() - INSET * 2) / Constants.COLS;
        int byHeight = (getHeight() - INSET * 2) / Constants.ROWS;
        return Math.max(8, Math.min(byWidth, byHeight));
    }
}
