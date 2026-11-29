package com.tetris.ui;

import com.tetris.audio.SoundManager;
import com.tetris.core.GameEngine;
import com.tetris.core.GameEvent;
import com.tetris.core.GameLoop;
import com.tetris.input.InputAction;
import com.tetris.input.InputState;
import com.tetris.model.GameSnapshot;
import com.tetris.model.GameStatus;
import com.tetris.service.HighScoreRepository;
import com.tetris.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/**
 * 主窗口：组合棋盘、侧栏、菜单、状态栏与键盘输入，并驱动游戏循环。
 */
@SuppressWarnings("serial")
public final class GameFrame extends JFrame implements GameLoop.Listener {

    private final GameEngine engine;
    private final InputState input;
    private final SoundManager sound;
    private final HighScoreRepository highScores;

    private final GamePanel gamePanel = new GamePanel();
    private final SidePanel sidePanel = new SidePanel();
    private final GameLoop loop;
    private final JLabel statusBar = new JLabel();

    private JCheckBoxMenuItem soundItem;
    private JCheckBoxMenuItem gridItem;
    private JCheckBoxMenuItem ghostItem;

    static {
        // 默认的浅色菜单在深色窗口上几乎不可见，这里统一成深色主题
        Color menuBackground = new Color(0x121522);
        Color selection = new Color(0x2A3150);
        Font menuFont = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        UIManager.put("MenuBar.font", menuFont);
        UIManager.put("Menu.font", menuFont);
        UIManager.put("MenuItem.font", menuFont);
        UIManager.put("CheckBoxMenuItem.font", menuFont);
        UIManager.put("MenuBar.background", menuBackground);
        UIManager.put("MenuBar.foreground", Theme.TEXT);
        UIManager.put("Menu.background", menuBackground);
        UIManager.put("Menu.foreground", Theme.TEXT);
        UIManager.put("Menu.selectionBackground", selection);
        UIManager.put("Menu.selectionForeground", Color.WHITE);
        UIManager.put("MenuItem.background", menuBackground);
        UIManager.put("MenuItem.foreground", Theme.TEXT);
        UIManager.put("MenuItem.selectionBackground", selection);
        UIManager.put("MenuItem.selectionForeground", Color.WHITE);
        UIManager.put("CheckBoxMenuItem.background", menuBackground);
        UIManager.put("CheckBoxMenuItem.foreground", Theme.TEXT);
        UIManager.put("CheckBoxMenuItem.selectionBackground", selection);
        UIManager.put("CheckBoxMenuItem.selectionForeground", Color.WHITE);
        UIManager.put("PopupMenu.background", menuBackground);
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(selection));
    }

    private int best;
    private boolean scoreSaved;
    private GameStatus lastStatus = GameStatus.READY;

    public GameFrame(GameEngine engine,
                     InputState input,
                     SoundManager sound,
                     HighScoreRepository highScores) {
        super("俄罗斯方块 · Tetris");
        this.engine = engine;
        this.input = input;
        this.sound = sound;
        this.highScores = highScores;
        this.best = highScores.load();

        buildUi();
        installKeyboard();
        installLifecycle();

        engine.startNewGame();
        this.loop = new GameLoop(engine, input, this);
        this.loop.start();
    }

    // ------------------------------------------------------------------
    // 界面搭建
    // ------------------------------------------------------------------

    private void buildUi() {
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setBackground(Theme.WINDOW_BACKGROUND);

        JPanel content = new JPanel(new BorderLayout(10, 0));
        content.setBackground(Theme.WINDOW_BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        content.add(gamePanel, BorderLayout.CENTER);
        content.add(sidePanel, BorderLayout.EAST);
        add(content, BorderLayout.CENTER);

        statusBar.setText("← → 移动　↑/X 旋转　Z 反向　↓ 软降　空格 硬降　C 暂存　P 暂停　F2 重开");
        statusBar.setFont(Theme.FONT_SMALL);
        statusBar.setForeground(Theme.TEXT_MUTED);
        statusBar.setBackground(new Color(0x0E111C));
        statusBar.setOpaque(true);
        statusBar.setVerticalAlignment(javax.swing.SwingConstants.CENTER);
        statusBar.setBorder(BorderFactory.createEmptyBorder(5, 14, 6, 14));
        add(statusBar, BorderLayout.SOUTH);

        setJMenuBar(buildMenuBar());
        pack();
        // 给状态栏留一点余量，避免不同字体度量下文字被窗口底边裁切
        setSize(getWidth(), getHeight() + 8);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(new Color(0x121522));
        bar.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));

        JMenu gameMenu = new JMenu("游戏");
        JMenuItem newGame = new JMenuItem("新游戏  (F2)");
        newGame.addActionListener(e -> restart());
        JMenuItem pause = new JMenuItem("暂停 / 继续  (P)");
        pause.addActionListener(e -> togglePause());
        JMenuItem exit = new JMenuItem("退出");
        exit.addActionListener(e -> shutdown());
        gameMenu.add(newGame);
        gameMenu.add(pause);
        gameMenu.addSeparator();
        gameMenu.add(exit);

        JMenu viewMenu = new JMenu("视图");
        gridItem = new JCheckBoxMenuItem("显示网格  (G)", gamePanel.isShowGrid());
        gridItem.addActionListener(e -> gamePanel.setShowGrid(gridItem.isSelected()));
        ghostItem = new JCheckBoxMenuItem("显示幽灵方块  (H)", gamePanel.isShowGhost());
        ghostItem.addActionListener(e -> gamePanel.setShowGhost(ghostItem.isSelected()));
        viewMenu.add(gridItem);
        viewMenu.add(ghostItem);

        JMenu soundMenu = new JMenu("声音");
        soundItem = new JCheckBoxMenuItem("音效  (M)", !sound.isMuted());
        soundItem.addActionListener(e -> sound.setMuted(!soundItem.isSelected()));
        soundMenu.add(soundItem);

        JMenu helpMenu = new JMenu("帮助");
        JMenuItem controls = new JMenuItem("操作说明");
        controls.addActionListener(e -> showControls());
        JMenuItem about = new JMenuItem("关于");
        about.addActionListener(e -> showAbout());
        helpMenu.add(controls);
        helpMenu.add(about);

        bar.add(gameMenu);
        bar.add(viewMenu);
        bar.add(soundMenu);
        bar.add(helpMenu);
        return bar;
    }

    // ------------------------------------------------------------------
    // 输入
    // ------------------------------------------------------------------

    private void installKeyboard() {
        KeyAdapter keys = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();
                boolean firstPress = input.press(code);
                if (!firstPress) {
                    return; // 过滤操作系统产生的自动重复
                }
                switch (code) {
                    case KeyEvent.VK_SPACE -> input.enqueue(InputAction.HARD_DROP);
                    case KeyEvent.VK_UP, KeyEvent.VK_X -> input.enqueue(InputAction.ROTATE_CW);
                    case KeyEvent.VK_Z -> input.enqueue(InputAction.ROTATE_CCW);
                    case KeyEvent.VK_C, KeyEvent.VK_SHIFT -> input.enqueue(InputAction.HOLD);
                    case KeyEvent.VK_P, KeyEvent.VK_ESCAPE -> togglePause();
                    case KeyEvent.VK_F2 -> restart();
                    case KeyEvent.VK_ENTER -> {
                        if (engine.status() == GameStatus.GAME_OVER) {
                            restart();
                        }
                    }
                    case KeyEvent.VK_M -> toggleSound();
                    case KeyEvent.VK_G -> toggleGrid();
                    case KeyEvent.VK_H -> toggleGhost();
                    default -> {
                        // 方向键等持续输入由 InputState 维护，无需在此处理
                    }
                }
                e.consume();
            }

            @Override
            public void keyReleased(KeyEvent e) {
                input.release(e.getKeyCode());
            }
        };

        gamePanel.addKeyListener(keys);
        addKeyListener(keys);
        gamePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                gamePanel.requestFocusInWindow();
            }
        });
    }

    private void installLifecycle() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                gamePanel.requestFocusInWindow();
            }

            @Override
            public void windowLostFocus(WindowEvent e) {
                input.clear();
            }

            @Override
            public void windowClosing(WindowEvent e) {
                shutdown();
            }
        });
    }

    // ------------------------------------------------------------------
    // 游戏循环回调
    // ------------------------------------------------------------------

    @Override
    public void onFrame(GameSnapshot snapshot, List<GameEvent> events) {
        SwingUtilities.invokeLater(() -> applyFrame(snapshot, events));
    }

    private void applyFrame(GameSnapshot snapshot, List<GameEvent> events) {
        gamePanel.setSnapshot(snapshot);
        sidePanel.setBest(best);
        sidePanel.setSnapshot(snapshot);

        for (GameEvent event : events) {
            playSound(event);
        }

        if (snapshot.status() == GameStatus.GAME_OVER && lastStatus != GameStatus.GAME_OVER) {
            handleGameOver(snapshot.score());
        }
        lastStatus = snapshot.status();
    }

    private void handleGameOver(int score) {
        if (scoreSaved) {
            return;
        }
        scoreSaved = true;
        best = highScores.updateIfHigher(score);
        sidePanel.setBest(best);
    }

    private void playSound(GameEvent event) {
        switch (event) {
            case ROTATE -> sound.play(SoundManager.Sound.ROTATE);
            case HARD_DROP -> sound.play(SoundManager.Sound.HARD_DROP);
            case HOLD -> sound.play(SoundManager.Sound.HOLD);
            case LOCK -> sound.play(SoundManager.Sound.LOCK);
            case LINE_CLEAR -> sound.play(SoundManager.Sound.LINE_CLEAR);
            case TETRIS -> sound.play(SoundManager.Sound.TETRIS);
            case LEVEL_UP -> sound.play(SoundManager.Sound.LEVEL_UP);
            case GAME_OVER -> sound.play(SoundManager.Sound.GAME_OVER);
        }
    }

    // ------------------------------------------------------------------
    // 菜单动作
    // ------------------------------------------------------------------

    private void restart() {
        engine.startNewGame();
        scoreSaved = false;
        lastStatus = GameStatus.RUNNING;
        gamePanel.requestFocusInWindow();
    }

    private void togglePause() {
        engine.togglePause();
        gamePanel.requestFocusInWindow();
    }

    private void toggleSound() {
        boolean muted = sound.toggleMute();
        if (soundItem != null) {
            soundItem.setSelected(!muted);
        }
        gamePanel.requestFocusInWindow();
    }

    private void toggleGrid() {
        gamePanel.setShowGrid(!gamePanel.isShowGrid());
        if (gridItem != null) {
            gridItem.setSelected(gamePanel.isShowGrid());
        }
        gamePanel.requestFocusInWindow();
    }

    private void toggleGhost() {
        gamePanel.setShowGhost(!gamePanel.isShowGhost());
        if (ghostItem != null) {
            ghostItem.setSelected(gamePanel.isShowGhost());
        }
        gamePanel.requestFocusInWindow();
    }

    private void showControls() {
        String[] lines = {
                "← → / A D      左右移动（按住可连续移动）",
                "↑ / X / W      顺时针旋转",
                "Z              逆时针旋转",
                "↓ / S          软降（每格 +1 分）",
                "空格            硬降（每格 +2 分）",
                "C / Shift      暂存方块",
                "P / Esc        暂停 / 继续",
                "F2             重新开始",
                "Enter          游戏结束后重开",
                "M              静音开关",
                "G / H          显示网格 / 幽灵方块"
        };
        JOptionPane.showMessageDialog(this, lines, "操作说明", JOptionPane.INFORMATION_MESSAGE);
        gamePanel.requestFocusInWindow();
    }

    private void showAbout() {
        String[] lines = {
                "俄罗斯方块 · Tetris 1.0.0",
                "Java Swing 课程设计项目",
                "",
                "运行环境：Java " + System.getProperty("java.version"),
                "项目结构：Maven 标准目录（src/main/java、src/test/java）",
                "存档位置：~/.tetris/highscore.properties",
                "",
                "功能：7-bag 随机、SRS 踢墙、幽灵落点、暂存、",
                "      锁定延迟、连击计分、音效、最高分持久化"
        };
        JOptionPane.showMessageDialog(this, lines, "关于", JOptionPane.INFORMATION_MESSAGE);
        gamePanel.requestFocusInWindow();
    }

    private void shutdown() {
        loop.stop();
        input.clear();
        sound.close();
        dispose();
        System.exit(0);
    }

    // ------------------------------------------------------------------
    // 供截图工具使用
    // ------------------------------------------------------------------

    public GamePanel gamePanel() {
        return gamePanel;
    }
}
