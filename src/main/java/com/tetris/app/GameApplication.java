package com.tetris.app;

import com.tetris.audio.SoundManager;
import com.tetris.core.GameEngine;
import com.tetris.core.SevenBagRandomizer;
import com.tetris.input.InputState;
import com.tetris.service.AppPaths;
import com.tetris.service.FileHighScoreRepository;
import com.tetris.service.HighScoreRepository;
import com.tetris.tools.SmokeRunner;
import com.tetris.ui.GameFrame;

/**
 * 图形界面启动装配：创建仓储、音效、引擎、窗口，并把它们连接起来。
 */
public final class GameApplication {

    private final Options options;

    public GameApplication(Options options) {
        this.options = options;
    }

    public void start() {
        HighScoreRepository repository =
                new FileHighScoreRepository(AppPaths.dataDir(options.dataDir));
        if (options.screenshot != null) {
            // 截图演示用：写入一个历史最高分，避免截图中“最高 0”被误认为缺陷
            repository.updateIfHigher(12_400);
        }
        SoundManager sound = new SoundManager(options.mute);
        GameEngine engine = new GameEngine(new SevenBagRandomizer(options.seed));
        InputState input = new InputState();

        GameFrame frame = new GameFrame(engine, input, sound, repository);
        frame.setVisible(true);

        if (options.screenshot != null) {
            SmokeRunner.run(frame, engine, options.screenshot);
        }
    }
}
