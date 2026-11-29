package com.tetris.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import java.util.EnumMap;
import java.util.Map;

/**
 * 音效管理器。
 *
 * <p>不依赖外部音频文件：启动时用正弦波实时合成短音，再通过 {@link Clip} 播放。
 * 这样仓库不需要附带二进制资源，也避免路径找不到的问题；
 * 若运行环境没有可用音频设备，则静默降级，不影响游戏。</p>
 */
public final class SoundManager implements AutoCloseable {

    /** 可播放的音效。 */
    public enum Sound {
        ROTATE,
        HARD_DROP,
        LOCK,
        LINE_CLEAR,
        TETRIS,
        HOLD,
        LEVEL_UP,
        GAME_OVER
    }

    private static final int SAMPLE_RATE = 44_100;
    private static final int GAP_SAMPLES = 60;

    private final Map<Sound, Clip> clips = new EnumMap<>(Sound.class);

    private boolean muted;
    private boolean available = true;

    public SoundManager(boolean muted) {
        this.muted = muted;
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        if (muted) {
            for (Clip clip : clips.values()) {
                if (clip.isRunning()) {
                    clip.stop();
                }
            }
        }
    }

    /** @return 切换后的静音状态 */
    public boolean toggleMute() {
        setMuted(!muted);
        return muted;
    }

    /** 播放音效；失败后不再反复尝试。 */
    public void play(Sound sound) {
        if (muted || !available) {
            return;
        }
        try {
            Clip clip = clips.computeIfAbsent(sound, this::createClip);
            if (clip == null) {
                return;
            }
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        } catch (RuntimeException ex) {
            available = false;
            System.err.println("[Tetris] 音频不可用，已自动静音: " + ex.getMessage());
        }
    }

    private Clip createClip(Sound sound) {
        try {
            byte[] pcm = synthesize(notesFor(sound));
            AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
            Clip clip = AudioSystem.getClip();
            clip.open(format, pcm, 0, pcm.length);
            applyVolume(clip, 0.55f);
            return clip;
        } catch (LineUnavailableException | IllegalArgumentException ex) {
            available = false;
            System.err.println("[Tetris] 音频初始化失败，已自动静音: " + ex.getMessage());
            return null;
        }
    }

    private static void applyVolume(Clip clip, float linear) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float decibels = (float) (20.0 * Math.log10(linear));
        gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), decibels)));
    }

    private record Note(double frequency, int durationMs) {
    }

    private static Note[] notesFor(Sound sound) {
        return switch (sound) {
            case ROTATE -> new Note[]{new Note(620, 35)};
            case HARD_DROP -> new Note[]{new Note(150, 60)};
            case LOCK -> new Note[]{new Note(110, 55)};
            case LINE_CLEAR -> new Note[]{new Note(660, 55), new Note(880, 70)};
            case TETRIS -> new Note[]{
                    new Note(523, 60), new Note(659, 60), new Note(784, 60), new Note(1047, 110)};
            case HOLD -> new Note[]{new Note(440, 45)};
            case LEVEL_UP -> new Note[]{new Note(659, 55), new Note(880, 55), new Note(1047, 90)};
            case GAME_OVER -> new Note[]{
                    new Note(392, 140), new Note(330, 140), new Note(262, 140), new Note(196, 220)};
        };
    }

    /**
     * 把音符序列合成为 16-bit 单声道 PCM。
     */
    private static byte[] synthesize(Note[] notes) {
        int totalSamples = 0;
        for (Note note : notes) {
            totalSamples += samples(note.durationMs()) + GAP_SAMPLES;
        }
        byte[] data = new byte[totalSamples * 2];
        int offset = 0;
        for (Note note : notes) {
            int count = samples(note.durationMs());
            for (int i = 0; i < count; i++) {
                double time = i / (double) SAMPLE_RATE;
                double envelope = envelope(i, count);
                double value = Math.sin(2 * Math.PI * note.frequency() * time) * 0.22
                        + Math.sin(4 * Math.PI * note.frequency() * time) * 0.05;
                value *= envelope;
                short sample = (short) (Math.max(-1.0, Math.min(1.0, value)) * Short.MAX_VALUE);
                data[offset++] = (byte) (sample & 0xFF);
                data[offset++] = (byte) ((sample >> 8) & 0xFF);
            }
            // 音符之间留一小段静音，避免爆音
            for (int i = 0; i < GAP_SAMPLES; i++) {
                data[offset++] = 0;
                data[offset++] = 0;
            }
        }
        return data;
    }

    private static int samples(int durationMs) {
        return Math.max(1, SAMPLE_RATE * durationMs / 1000);
    }

    private static double envelope(int index, int total) {
        double attack = Math.min(1.0, index / (0.004 * SAMPLE_RATE));
        double release = Math.min(1.0, (total - index) / (0.025 * SAMPLE_RATE));
        return Math.max(0.0, Math.min(attack, release));
    }

    @Override
    public void close() {
        for (Clip clip : clips.values()) {
            clip.stop();
            clip.close();
        }
        clips.clear();
    }
}
