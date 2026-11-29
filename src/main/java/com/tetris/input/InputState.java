package com.tetris.input;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * 键盘输入状态。
 *
 * <p>分为两类：</p>
 * <ul>
 *   <li><b>持续输入</b>：左右键、下键。界面线程只维护“按下集合”，
 *       游戏循环按帧计算 DAS，从而得到平滑的连续移动；</li>
 *   <li><b>一次性动作</b>：旋转、硬降、暂存。放入线程安全队列，由循环逐帧取出。</li>
 * </ul>
 */
public final class InputState {

    private final Set<Integer> held = ConcurrentHashMap.newKeySet();
    private final Queue<InputAction> actions = new ConcurrentLinkedQueue<>();

    /** 左右同时按下时，以最后按下的方向为准。 */
    private volatile int lastHorizontal;

    /**
     * 记录按下。
     *
     * @return 是否是“从抬起变为按下”的第一次（用于过滤系统自动重复）
     */
    public boolean press(int keyCode) {
        boolean first = held.add(keyCode);
        if (first) {
            if (isLeft(keyCode)) {
                lastHorizontal = -1;
            } else if (isRight(keyCode)) {
                lastHorizontal = 1;
            }
        }
        return first;
    }

    /** 记录抬起。 */
    public void release(int keyCode) {
        held.remove(keyCode);
    }

    public boolean isHeld(int... keyCodes) {
        for (int code : keyCodes) {
            if (held.contains(code)) {
                return true;
            }
        }
        return false;
    }

    /** 当前水平方向：-1 左，+1 右，0 不动。 */
    public int horizontalDirection() {
        boolean left = isHeld(KeyEvent.VK_LEFT, KeyEvent.VK_A);
        boolean right = isHeld(KeyEvent.VK_RIGHT, KeyEvent.VK_D);
        if (left && right) {
            return lastHorizontal;
        }
        return left ? -1 : (right ? 1 : 0);
    }

    /** 是否按住软降。 */
    public boolean softDropHeld() {
        return isHeld(KeyEvent.VK_DOWN, KeyEvent.VK_S);
    }

    /** 入队一个一次性动作。 */
    public void enqueue(InputAction action) {
        actions.add(action);
    }

    /** 取出当前所有一次性动作。 */
    public List<InputAction> drainActions() {
        List<InputAction> drained = new ArrayList<>();
        InputAction action;
        while ((action = actions.poll()) != null) {
            drained.add(action);
        }
        return drained;
    }

    /** 窗口失焦时清空，避免“卡键”。 */
    public void clear() {
        held.clear();
        actions.clear();
        lastHorizontal = 0;
    }

    private static boolean isLeft(int keyCode) {
        return keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_A;
    }

    private static boolean isRight(int keyCode) {
        return keyCode == KeyEvent.VK_RIGHT || keyCode == KeyEvent.VK_D;
    }
}
