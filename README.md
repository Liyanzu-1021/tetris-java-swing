# Tetris · 俄罗斯方块（Java Swing）

> 本项目 AI 使用率大概 50%，README 由 AI 书写。

![Java](https://img.shields.io/badge/Java-17%2B-2F6DB5?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-5A6CF0)
![Tests](https://img.shields.io/badge/tests-977%20assertions-brightgreen)
![Dependencies](https://img.shields.io/badge/dependencies-0-success)
![License](https://img.shields.io/badge/license-MIT-green)

> 面向对象程序设计课程设计 · 单机俄罗斯方块
> 标准 10×20 棋盘 · SRS 旋转 · 7-bag 随机 · 暂存 · 幽灵落点 · 连击计分 · 音效 · 最高分存档

![游戏运行界面](docs/images/live-window.png)

---

## 目录

- [1. 项目主题与选题理由](#1-项目主题与选题理由)
- [2. 相关研究](#2-相关研究)
- [3. 程序设计](#3-程序设计)
- [4. 实施](#4-实施)
- [5. 程序运行与结果](#5-程序运行与结果)
- [6. 结果分析与讨论](#6-结果分析与讨论)
- [7. 参考文献](#7-参考文献)
- [8. 源代码与注释](#8-源代码与注释)
- [9. 附录](#9-附录)

---

## 1. 项目主题与选题理由

### 1.1 主题

本项目实现一个**可直接游玩的单机俄罗斯方块**：Java 17 + Swing，零第三方依赖，同时提供完整的
构建脚本、自动化测试、文档截图工具、对局模拟器与性能基准。

核心规则遵循现代俄罗斯方块的常见约定：

- 10 列 × 20 行棋盘，7 种方块（I/J/L/O/S/T/Z）；
- **SRS**（Super Rotation System）旋转与完整踢墙表；
- **7-bag** 随机（每 7 个方块恰好各出现一次），5 个“下一个”预览；
- 暂存（Hold，每个方块限一次）、幽灵落点（Ghost）、锁定延迟 500 ms；
- 软降 1 分/格、硬降 2 分/格，单/双/三/四行 100/300/500/800 × 等级，连击奖励；
- 每 10 行升一级，20 级重力曲线，最高分本地持久化，实时合成音效。

### 1.2 为什么选俄罗斯方块

1. **规则闭环，正确性可判定。** 碰撞、旋转、消行、计分都有唯一正确答案，适合写自动化测试，
   而不是“看起来能跑”的演示程序。
2. **覆盖面广。** 一个完整游戏天然串起课程第 5–16 章的大部分内容：继承与接口、集合与泛型、
   IO、Swing 组件与绘图、事件、多线程、菜单/对话框/音频。比“图书管理系统”更能体现并发与绘图。
3. **并发模型典型。** “游戏循环线程 + 界面线程”是本课程最容易写出卡顿或竞态的场景，
   项目必须正面解决它，而不是用 `Thread.sleep` 阻塞 EDT。
4. **结果可量化。** 断言数量、帧耗时、碰撞检测耗时、模拟对局消行数都能写成可复现的数据，
   便于第六章的“结果分析与讨论”。
5. **扩展自然。** T-spin、联机对战、回放、AI 都能在现有架构上增量实现，不会推翻重写。

### 1.3 与课程知识点的对应

| 课件章节 | 知识点 | 本项目落点 |
|---|---|---|
| Ch.05 | 继承、多态、抽象类、接口 | `AbstractPiece` + 7 个子类；`ScorePolicy`、`HighScoreRepository` 接口 |
| Ch.06 | 包、`Object`、`String`、`Math` | 分层包结构；`String.format`；`Math.sin` 合成音效 |
| Ch.07 | 集合、泛型、`Iterator` | `ArrayDeque` 预览队列、`List` 快照、`EnumMap` 缓存 |
| Ch.08 | 字符流/字节流、`File` | properties 最高分存档、原子写入、`Path`/`Files` |
| Ch.09 | Swing 基础、布局管理器 | `JFrame` + `BorderLayout` + 自绘面板 |
| Ch.10 | 事件、监听器、适配器 | `KeyAdapter`、`MouseAdapter`、菜单 `ActionListener` |
| Ch.11 | Swing 组件 | 组件模型与布局思想；棋盘、侧栏、预览均为自绘组件 |
| Ch.12 | `paintComponent`、`Graphics2D` | 棋盘、方块渐变、幽灵、遮罩、侧栏全部自绘 |
| Ch.13 | 线程、同步、生命周期 | 独立游戏循环线程、`synchronized` 引擎、daemon 线程 |
| Ch.14 | 菜单、对话框、音频 | `JMenuBar`、`JOptionPane`、`javax.sound.sampled.Clip` |
| Ch.15 | Socket | 未使用；列为扩展方向（联机对战） |
| Ch.16 | JDBC | 未使用；列为扩展方向（在线排行榜） |

> 说明：Ch.15/16 不在 1.0 范围内。单机版本先把规则、并发、测试做扎实；网络与数据库属于
> 明确的后续迭代（第 6.5 节），而不是为了“用上”而勉强拼接。

### 1.4 项目目标

- **功能目标**：12 项核心功能全部可演示（见 5.4 验收表）。
- **工程目标**：零依赖、一条命令构建、一条命令测试、可打包为可执行 jar。
- **文档目标**：README 覆盖选题、研究、设计、实施、结果、分析、参考文献、源码说明；
  另附设计文档、测试报告、用户手册与原始运行输出。

---

## 2. 相关研究

### 2.1 历史与影响

俄罗斯方块由阿列克谢·帕基特诺夫（Alexey Pajitnov）于 1984 年在苏联科学院计算中心用
Electronika 60 编写。1989 年任天堂 Game Boy 版使其成为全球现象级游戏，也是最早被系统研究
“游戏性”与“心流”的电子游戏之一。此后出现的 Guideline（2001 年前后）统一了旋转、随机、
锁定延迟等规则，使不同平台的竞技比较成为可能。

### 2.2 规则体系的演进

现代俄罗斯方块与早期版本的关键差异，正是本项目实现的几项机制：

- **SRS（Super Rotation System）**：规定每种方块的四个旋转状态与踢墙偏移，使贴墙旋转、
  T-spin 等高级技巧成为可能；
- **7-bag 随机**：替代独立均匀随机，保证任意 7 个连续方块各出现一次，消除“长旱”；
- **Hold / Ghost / Lock delay / DAS**：降低操作门槛，同时保留竞技深度；
- **连击与等级重力**：把“消行效率”转化为可比较的分数。

这些规则并非随意设定，而是长期竞技实践中形成的共识，属于本项目“相关研究”中最直接的部分。

### 2.3 计算复杂性

俄罗斯方块不只是娱乐对象，也是理论计算机科学的研究素材：

- Burgiel 在 1997 年证明：存在特定的方块序列，使得无论玩家如何操作都最终失败，
  并给出了“如何输掉俄罗斯方块”的构造；
- Demaine、Hohenberger 与 Liben-Nowell 在 2003 年证明：在给定初始局面与方块序列下，
  判断能否存活/清空是 NP-hard 的，甚至连近似也很困难。

这说明“最优玩法”不可计算，实际程序只能依赖启发式；也解释了为什么本项目把 AI 放在
`tools` 包中作为可选实验，而不是游戏本体的一部分。

### 2.4 AI 与评估函数

俄罗斯方块的 AI 研究通常把局面压缩为若干特征：列高、空洞数、崎岖度（相邻列高差）、
最大高度、消行数，再用加权代价选择落点。Gabillon 等人在 NIPS 2013 的工作用近似动态规划
在俄罗斯方块上取得了很强的表现。

本项目的 `SimpleBot` 使用同一类特征（空洞 ×7、总高度 ×0.55、最大高度 ×1.1、
崎岖度 ×0.35、消行 ×−14）做单步贪心，仅用于压力测试与统计数据，不追求竞技强度。
它的意义是：**证明规则引擎的公开 API 足以支撑外部智能体**。

### 2.5 工程实践

- **Swing 单线程规则**：所有界面修改必须在事件调度线程（EDT）上；耗时逻辑不能占用 EDT。
- **固定时间步**：游戏循环以约 60 FPS 推进，并对异常大的帧间隔截断，避免“瞬移”。
- **快照模式**：游戏线程生成不可变快照，EDT 只读快照绘制，从结构上消除“边改边画”。
- **设计模式**：工厂（方块创建）、策略（计分）、模板方法（`AbstractPiece` 的旋转预计算）、
  观察者（`GameLoop.Listener`）。

### 2.6 本项目的定位

| 维度 | 常见课程作业 | 本项目 |
|---|---|---|
| 依赖 | 常引入 JUnit、图片/音频资源 | 零依赖，音效实时合成 |
| 规则 | 简化的矩阵旋转，无踢墙 | 完整 SRS 踢墙表、7-bag、锁定延迟 |
| 并发 | `Thread.sleep` 写在事件回调里 | 独立循环线程 + 不可变快照 |
| 验证 | 手工点几下 | 977 条断言、模拟器、基准、CI |
| 文档 | 几页说明 | 报告级 README + 设计/测试/手册 + 可复现数据 |

---

## 3. 程序设计

### 3.1 需求分析

**功能需求**

| 编号 | 需求 | 验收方式 |
|---|---|---|
| F1 | 7 种方块、SRS 旋转与踢墙 | 单元测试 + 贴墙旋转演示 |
| F2 | 7-bag 随机、5 个预览 | 700 次抽取断言；界面显示 |
| F3 | 左右移动、软降、硬降、DAS | 手动 + 边界测试 |
| F4 | 暂存（每个方块一次） | 集成测试 |
| F5 | 幽灵落点 | 界面可见 |
| F6 | 锁定延迟与重置上限 | 手动 + 代码审阅 |
| F7 | 消行、计分、连击、等级、重力 | 策略测试 + 模拟 |
| F8 | 暂停、继续、重开、结束 | 手动 + 状态测试 |
| F9 | 最高分持久化 | 仓储测试（含损坏文件） |
| F10 | 音效与静音 | 手动 |
| F11 | 菜单、状态栏、关于/操作说明 | 手动 |
| F12 | 截图、模拟、基准工具 | 命令行运行 |

**非功能需求**

| 编号 | 需求 | 结果 |
|---|---|---|
| N1 | JDK 17+，零第三方依赖 | 满足，`javac` 直接构建 |
| N2 | 普通笔记本 60 FPS | 单帧绘制 1.25 ms，余量充足 |
| N3 | 规则层可无界面测试 | `GameEngine` 不依赖 Swing |
| N4 | 中文界面与文档 | 满足 |
| N5 | 代码可读、注释充分 | 3,572 行主代码，逐类 Javadoc |

### 3.2 总体架构

```mermaid
flowchart LR
    A[Main / GameApplication] --> B[GameFrame]
    B --> C[GameLoop 线程]
    C --> D[GameEngine 规则引擎]
    D --> E[Board / AbstractPiece]
    D --> F[ScorePolicy]
    D --> G[SevenBagRandomizer]
    C --> H[GameSnapshot 快照]
    H --> I[GamePanel 棋盘]
    H --> J[SidePanel 侧栏]
    B --> K[InputState]
    K --> C
    B --> L[SoundManager]
    B --> M[FileHighScoreRepository]
```

分层原则：**模型不知道界面，界面不写规则，循环只负责“推进时间 + 转发输入”**。
因此规则层可以在无显示器环境下被 977 条断言直接测试。

### 3.3 包结构与职责

| 包 | 职责 | 文件数 |
|---|---|---|
| `com.tetris.app` | 入口、命令行参数、装配 | 3 |
| `com.tetris.model` | 棋盘、方块类型、快照、状态 | 14 |
| `com.tetris.core` | 规则引擎、循环、计分策略、随机、重力 | 8 |
| `com.tetris.ui` | 窗口、棋盘/侧栏绘制、主题 | 5 |
| `com.tetris.input` | 按键状态、一次性动作 | 2 |
| `com.tetris.service` | 最高分仓储、路径解析 | 3 |
| `com.tetris.audio` | 音效合成与播放 | 1 |
| `com.tetris.tools` | 截图、模拟、基准、机器人、冒烟测试 | 5 |
| `com.tetris.util` | 常量 | 1 |

### 3.4 核心类图

```mermaid
classDiagram
    class AbstractPiece {
        <<abstract>>
        -int[][][] shapes
        +type() PieceType
        +cells() int[][]
        +cellsAt(int) int[][]
        +move(int,int)
        +setTransform(int,int,int)
    }
    AbstractPiece <|-- IPiece
    AbstractPiece <|-- JPiece
    AbstractPiece <|-- LPiece
    AbstractPiece <|-- OPiece
    AbstractPiece <|-- SPiece
    AbstractPiece <|-- TPiece
    AbstractPiece <|-- ZPiece

    class Board {
        -byte[][] grid
        +canPlace(cells,x,y) boolean
        +lock(piece) boolean
        +clearFullRows() int
        +copyGrid() byte[][]
    }

    class GameEngine {
        -Board board
        -AbstractPiece current
        -Deque~PieceType~ nextQueue
        +startNewGame()
        +move(int) boolean
        +rotate(int) boolean
        +hardDrop()
        +hold()
        +tick(int)
        +snapshot() GameSnapshot
    }

    class GameLoop {
        +start()
        +stop()
    }

    class GameSnapshot {
        +grid() byte[][]
        +pieceCells() int[][]
        +status() GameStatus
    }

    class GameFrame
    class GamePanel
    class SidePanel
    class SoundManager
    class HighScoreRepository {
        <<interface>>
    }
    class FileHighScoreRepository

    GameEngine *-- Board
    GameEngine *-- AbstractPiece
    GameEngine ..> GameSnapshot
    GameLoop --> GameEngine
    GameFrame --> GamePanel
    GameFrame --> SidePanel
    GameFrame --> SoundManager
    GameFrame --> HighScoreRepository
    HighScoreRepository <|.. FileHighScoreRepository
```

### 3.5 关键数据结构

**棋盘**：`byte[20][10]`，0 表示空，1..7 表示 `PieceType.id() + 1`。
用 `byte` 而不是 `PieceType[][]`，既省内存，也让快照拷贝只需 `System.arraycopy`。

**方块**：每个子类只提供初始形状矩阵，基类在构造时预计算 4 个旋转状态：

```java
int[][][] shapes = new int[4][][];   // [旋转][格子][0=x,1=y]
```

**快照**：`GameSnapshot` 持有棋盘深拷贝、当前方块绝对坐标、幽灵坐标、预览列表与计分状态。
所有坐标数组在构造时新建，界面线程怎么读都不会影响引擎。

**预览队列**：`ArrayDeque<PieceType>`，构造时填 6 个，每次生成“取一个、补一个”，
对外展示前 5 个。

### 3.6 核心算法

#### 3.6.1 旋转：矩阵顺时针旋转

屏幕坐标 y 向下，视觉上的顺时针旋转对应：

```java
rotated[col][n - 1 - row] = matrix[row][col];
```

即 `(x, y) -> (n-1-y, x)`。先对矩阵旋转，再提取非零格坐标，四个状态一次算好，
运行期旋转只做数组下标切换。

#### 3.6.2 SRS 踢墙

直接旋转可能碰撞（贴墙、贴堆叠）。按标准表依次尝试 5 个候选偏移，第一个合法的生效：

```java
for (int[] offset : KickTables.offsets(type, from, to)) {
    int nx = x + offset[0];
    int ny = y + offset[1];
    if (board.canPlace(cellsAt(to), nx, ny)) {
        piece.setTransform(to, nx, ny);
        return true;
    }
}
```

- J/L/S/T/Z 与 I 使用不同的偏移表，O 形不旋转；
- 官方表以 y 向上为正，本项目屏幕坐标 y 向下，因此表中 y 分量已统一取反；
- 候选顺序固定，保证同一局面旋转结果可复现。

#### 3.6.3 碰撞与锁定

`Board.canPlace` 对每个格子检查：左右越界、越过底部、与已固定格子重叠。
允许 `y < 0`（棋盘上方），使顶部踢墙合法；但 `lock` 时若有格子仍在棋盘上方，
说明堆到顶了，返回失败并触发游戏结束。

#### 3.6.4 消行：自底向上的写指针

```java
int writeRow = ROWS - 1;
for (int readRow = ROWS - 1; readRow >= 0; readRow--) {
    if (!isRowFull(readRow)) {
        if (writeRow != readRow) {
            System.arraycopy(grid[readRow], 0, grid[writeRow], 0, COLS);
        }
        writeRow--;
    }
}
```

一趟扫描完成“删除满行 + 上方整体下移”，时间 O(行×列)，无需反复创建数组。

#### 3.6.5 计分、连击与等级

| 消行数 | 基础分 | 说明 |
|---|---|---|
| 1 | 100 | × 等级 |
| 2 | 300 | × 等级 |
| 3 | 500 | × 等级 |
| 4 | 800 | × 等级，额外播放 Tetris 音效 |

连续消行时，从第二次起额外 `50 × (combo−1) × 等级`；未消行则连击清零。
等级 = `1 + 消行数 / 10`，上限 20。计分被抽象为 `ScorePolicy` 接口，
换成“经典 FC 计分”只需新增实现。

#### 3.6.6 7-bag 随机

把 7 种方块放入列表、`Collections.shuffle` 后依次发放，发完再洗下一袋。
测试对 100 袋逐一断言“袋内不重复、每袋恰好 7 个”，并验证相同种子序列一致。

#### 3.6.7 锁定延迟与 DAS

- 方块贴地后不立即锁定，最多再等 500 ms；
- 期间每次成功移动/旋转可重置计时，但最多重置 15 次，防止无限拖延；
- 按住左右键：首次立即移动，160 ms 后以 40 ms 间隔连续移动（DAS）。

#### 3.6.8 重力曲线

等级 1 为 800 ms/格，逐级加快，20 级为 33 ms/格；软降固定 40 ms/格。
时间推进由外部传入 `dt`，因此测试可以瞬间模拟 10 秒，而不必真的等待。

### 3.7 并发模型

```mermaid
sequenceDiagram
    participant L as GameLoop 线程
    participant E as GameEngine
    participant F as GameFrame
    participant D as EDT
    participant P as GamePanel

    loop 每 16 ms
        L->>E: setSoftDrop() + tick(dt)
        L->>E: drainEvents()
        L->>E: snapshot()
        E-->>L: 不可变快照（深拷贝）
        L->>F: onFrame(snapshot, events)
        F->>D: invokeLater(applyFrame)
        D->>P: setSnapshot + repaint
    end
```

要点：

1. **耗时逻辑不在 EDT**：重力、锁定、消行全部在循环线程完成，EDT 只做绘制。
2. **不共享可变状态**：引擎方法 `synchronized`，快照生成时复制，绘制期间无需加锁。
3. **背压控制**：每帧只投递一次 `invokeLater`，`repaint` 自动合并，不会淹没 EDT。
4. **daemon 线程**：窗口关闭时循环线程随进程退出，不会阻止 JVM 结束。

### 3.8 状态机

```mermaid
stateDiagram-v2
    [*] --> READY
    READY --> RUNNING: startNewGame()
    RUNNING --> PAUSED: togglePause()
    PAUSED --> RUNNING: togglePause()
    RUNNING --> GAME_OVER: 新方块无法放入
    GAME_OVER --> RUNNING: Enter / F2
    RUNNING --> RUNNING: 消行 / 升级
```

`tick`、`move`、`rotate` 在非 `RUNNING` 状态下直接返回，因此暂停时计时与输入都被冻结；
游戏结束后仍可生成快照用于绘制最终棋盘。

---

## 4. 实施

### 4.1 开发环境

| 项目 | 值 |
|---|---|
| 操作系统 | Windows 11 家庭版 中文版 |
| CPU / 内存 | Intel Core Ultra 9 275HX / 15.4 GB |
| JDK | 25.0.5 LTS（`--release 17` 编译，兼容 17+） |
| 构建 | PowerShell 脚本（主）/ Maven 3.9.9（可选） |
| 依赖 | 无 |
| 显示 | 1707×1067，150% 缩放（截图已适配） |

### 4.2 目录结构

```
Tetris/
├── README.md                     # 本文件（完整报告）
├── CHANGELOG.md
├── LICENSE                       # MIT
├── pom.xml                       # Maven 打包（可选）
├── .gitignore / .editorconfig
├── .github/workflows/build.yml   # CI：编译 + 测试 + 无头截图
├── docs/
│   ├── 设计文档.md               # 架构、算法、扩展指南
│   ├── 测试报告.md               # 用例明细、结果、性能
│   ├── 用户手册.md               # 安装、操作、FAQ
│   ├── 附录-运行输出.txt         # 原始测试/模拟/基准输出
│   └── images/
│       ├── live-window.png       # 真实窗口
│       ├── gameplay.png          # 离屏对局截图
│       └── game-over.png         # 结束画面
├── scripts/
│   ├── build.ps1 / build.bat
│   ├── test.ps1  / test.bat
│   ├── run.ps1   / run.bat
│   └── demo.ps1
└── src/
    ├── main/java/com/tetris/…    # 42 个源文件，3,572 行
    └── test/java/com/tetris/test # 9 个测试文件，582 行
```

### 4.3 构建与运行

**方式一：脚本（推荐）**

```powershell
.\scripts\test.ps1     # 编译 + 运行全部测试
.\scripts\run.ps1      # 编译 + 启动游戏
.\scripts\demo.ps1     # 重新生成 docs/images 截图
```

**方式二：直接使用 javac / java**

```powershell
$files = Get-ChildItem src/main/java -Recurse -Filter *.java | % FullName
javac -encoding UTF-8 --release 17 -d out/classes $files
java -cp out/classes com.tetris.app.Main
```

**方式三：Maven（需本机安装 Maven）**

```bash
mvn -DskipTests package
java -jar target/tetris.jar
```

> 本项目不使用 JUnit，因此 `mvn package` 不会执行测试；测试请用 `scripts/test.ps1`，
> 这样在只装了 JDK 的机器上也能完整验证。

### 4.4 迭代过程

| 阶段 | 内容 | 产出 |
|---|---|---|
| 1 | 规则原型：形状、旋转、碰撞、消行 | 可跑的控制台模拟 |
| 2 | 引擎完善：7-bag、暂存、锁定延迟、计分 | `GameEngine` + 单元测试 |
| 3 | 界面：棋盘/侧栏绘制、主题、预览 | 可玩窗口 |
| 4 | 输入与循环：DAS、暂停、重开、快照 | 60 FPS 流畅操作 |
| 5 | 外围：音效、最高分、菜单、对话框 | 完整应用 |
| 6 | 工程化：测试扩充、截图/模拟/基准、文档 | 可交付版本 |

### 4.5 关键实现片段

**引擎每帧推进（`GameEngine.tick`）**

```java
long interval = softDrop ? SOFT_DROP_MS : Gravity.intervalMs(level);
gravityMs += deltaMs;
while (gravityMs >= interval) {
    gravityMs -= interval;
    if (board.canPlace(current.cells(), current.x(), current.y() + 1)) {
        current.move(0, 1);
        if (softDrop) score += scorePolicy.softDrop(1);
    } else {
        gravityMs = 0;
        break;
    }
}
if (!canMoveDown()) {
    lockMs += deltaMs;
    if (lockMs >= LOCK_DELAY_MS) lockCurrent();
} else {
    lockMs = 0;
}
```

**快照（`GameEngine.snapshot`）**

```java
return new GameSnapshot(
        board.copyGrid(), pieceCells, pieceType, pieceRotation, ghostCells,
        held, next, score, level, lines, combo, status);
```

**界面绘制（`GamePanel.paintBoard`）**

先画外框与背景，再按 `snapshot.grid()` 画堆叠，然后画幽灵与当前方块，最后按状态叠加
“暂停/结束”遮罩。所有尺寸由 `cellSize()` 根据面板大小实时计算，窗口缩放不糊。

### 4.6 编码规范

- 每类一段 Javadoc，说明“职责 + 为什么这样设计”，而不是重复方法名；
- 公共方法标注参数与返回值，关键分支解释原因（如为什么允许 `y < 0`）；
- 常量集中在 `Constants`/`Theme`，不出现魔法数字；
- 命名：模型用名词（`Board`、`GameSnapshot`），动作方法用动词（`move`、`rotate`、`lock`）；
- 不吞异常：IO 失败打印并降级，音频不可用自动静音，单帧异常不终止循环。

---

## 5. 程序运行与结果

### 5.1 启动

```powershell
java -cp out/classes com.tetris.app.Main
```

常用参数：

| 参数 | 作用 |
|---|---|
| `--mute` | 静音启动 |
| `--seed <n>` | 指定随机种子（复现同一局） |
| `--data-dir <dir>` | 指定存档目录（默认 `~/.tetris`） |
| `--demo [dir]` | 离屏生成文档截图 |
| `--simulate <n>` | 运行 n 局随机 + n 局机器人模拟 |
| `--bench` | 运行微基准 |
| `--screenshot <file>` | 启动真实窗口、自动落子、截图退出 |
| `--help` / `--version` | 帮助 / 版本 |

### 5.2 操作

| 按键 | 功能 |
|---|---|
| ← → / A D | 左右移动（按住连续移动） |
| ↑ / X / W | 顺时针旋转 |
| Z | 逆时针旋转 |
| ↓ / S | 软降（每格 +1 分） |
| 空格 | 硬降（每格 +2 分） |
| C / Shift | 暂存 |
| P / Esc | 暂停 / 继续 |
| F2 | 重新开始 |
| Enter | 游戏结束后重开 |
| M | 静音 |
| G / H | 网格 / 幽灵显示 |

### 5.3 界面

**真实窗口（含菜单、侧栏、状态栏）**

![真实窗口](docs/images/live-window.png)

**对局与结束画面**（离屏渲染，`--demo` 可复现）

| 对局中 | 游戏结束 |
|---|---|
| ![对局](docs/images/gameplay.png) | ![结束](docs/images/game-over.png) |

界面说明：

- 左侧棋盘：堆叠、当前方块、幽灵落点、网格（可关闭）；
- 右侧侧栏：得分、最高分、等级、消行、连击、暂存区、5 个预览；
- 顶部菜单：游戏 / 视图 / 声音 / 帮助；
- 底部状态栏：完整按键提示。

### 5.4 功能验收

| 功能 | 状态 | 验证方式 |
|---|---|---|
| 7 种方块与 SRS 踢墙 | ✅ | 旋转测试 + 贴墙演示 |
| 7-bag 与预览 | ✅ | 700 次抽取断言 |
| 移动/软降/硬降/DAS | ✅ | 手动 + 边界测试 |
| 暂存 | ✅ | 集成测试 |
| 幽灵落点 | ✅ | 截图可见 |
| 锁定延迟 | ✅ | 手动 + 代码 |
| 消行/计分/连击/等级 | ✅ | 策略与棋盘测试 |
| 暂停/重开/结束 | ✅ | 状态测试 |
| 最高分持久化 | ✅ | 仓储测试（含损坏文件） |
| 音效/静音 | ✅ | 手动 |
| 菜单/对话框 | ✅ | 手动 |
| 截图/模拟/基准 | ✅ | 命令行运行 |

### 5.5 自动化测试

- 8 组测试、**977 条断言、0 失败**，总耗时约 70 ms（随机器负载略有波动）；
- 覆盖棋盘几何、消行、旋转状态、踢墙表、计分、7-bag、存档、引擎流程、快照不可变、重力曲线。

原始输出见 [`docs/附录-运行输出.txt`](docs/附录-运行输出.txt)，明细见
[`docs/测试报告.md`](docs/测试报告.md)。

### 5.6 模拟与性能

**对局模拟（200 局）**

| 指标 | 随机操作 | 启发式机器人 |
|---|---|---|
| 平均每局得分 | 206.7 | 982,207.5 |
| 平均每局消行 | 0.0 | 440.3 |
| 平均每局方块 | — | 1,132 |
| 单局最高分 | 292 | 5,256,620 |
| 单局最高消行 | 0 | 1,999 |
| 吞吐 | — | 56,126 方块/秒 |

随机操作阶段的意义是**稳定性**：7,065 次无意义输入，200 局全部正常结束、无异常；
机器人阶段证明规则可被正常游玩，能稳定消行并升到 20 级。

**微基准（本机 JDK 25）**

| 项目 | 规模 | 结果 |
|---|---|---|
| `Board.canPlace` | 5,000,000 次 | 4.3 ns/次 |
| `GameEngine.snapshot` | 200,000 次 | 630.1 ns/次 |
| 单帧绘制（GamePanel） | 300 帧 | 1.25 ms/帧（约 803 FPS 上限） |

60 FPS 的预算是 16.7 ms/帧，绘制只占约 7.5%，剩余时间足够处理输入与规则更新。

### 5.7 可执行 jar

```text
target/tetris.jar   约 74 KB
$ java -jar target/tetris.jar --version
Tetris 1.0.0 (Java 25.0.5)
```

---

## 6. 结果分析与讨论

### 6.1 功能完成度

12 项功能需求全部实现。其中“暂存、幽灵、锁定延迟、SRS、7-bag”属于超出基础要求的
现代规则，是本项目与普通课程作业的主要差异。

### 6.2 性能分析

- **碰撞检测 4.3 ns**：一次 `canPlace` 平均检查 4 个格子，属于纯数组访问，已接近 JVM 下限；
  即便每帧做上百次候选判断也不会成为瓶颈。
- **快照 630 ns**：每帧复制 200 字节棋盘 + 少量坐标，成本可忽略；换来的是界面线程零锁竞争，
  这是典型的“用一点拷贝换并发正确性”。
- **绘制 1.25 ms**：主要成本在渐变与圆角方块；即便 60 FPS 也只占单核约 7.5%。
  在集成显卡/远程桌面上仍有余量。

### 6.3 设计得失

**做对的**

1. 规则层与界面彻底分离，才能用 977 条断言在毫秒级验证核心逻辑；
2. 快照模式消除了“边改边画”，比在 `paintComponent` 里加锁更简单可靠；
3. `AbstractPiece` + 工厂让新增方块只需一个矩阵和一个类；
4. 计分策略接口让规则可替换，测试无需构造完整对局。

**代价**

1. 7 个方块子类带来约 100 行“重复”代码，但换来了继承体系的清晰演示；
2. 每帧复制快照有固定开销，不过实测仅 0.6 µs；
3. 完全自绘意味着放弃 Swing 组件的现成外观，需要自己处理字体与 DPI（截图阶段确实踩坑）。

### 6.4 局限

- 未实现 T-spin 判定与消行动画，观赏性略弱；
- 仅单机，最高分只存本机，无法跨设备比较；
- 音效为程序合成，音色单一；
- 没有回放/录像，无法复盘；
- UI 自动化测试只做到“启动 + 截图”冒烟，交互仍以手工验证为主。

### 6.5 改进方向

1. **规则**：T-spin 识别、B2B、消行逐行闪光与粒子效果；
2. **联机**：基于 Ch.15 的 Socket 做双人对战，服务端权威判定，客户端只发操作；
3. **数据**：Ch.16 JDBC + 排行榜，记录玩家、分数、时间；
4. **AI**：把 `SimpleBot` 升级为多步搜索，提供“演示模式”；
5. **体验**：主题皮肤、按键自定义、回放文件（复用快照序列）。

### 6.6 与同类实现对比

| 维度 | 常见实现 | 本项目 |
|---|---|---|
| 旋转 | 矩阵旋转，无踢墙 | SRS 完整踢墙表 |
| 随机 | `Random` 逐个取 | 7-bag + 种子复现 |
| 线程 | `Timer` 或 `Thread.sleep` 在 EDT | 独立循环 + 快照 |
| 测试 | 无 | 977 断言 + CI |
| 可复现性 | 靠手气 | 固定种子、离屏截图、基准脚本 |

---

## 7. 参考文献

1. Pajitnov, A. *Tetris* [Computer game]. Moscow: Computing Centre of the USSR Academy of Sciences, 1984.
2. Burgiel, H. How to Lose at Tetris. *The Mathematical Gazette*, 1997, 81(491): 194–200.
3. Demaine, E. D., Hohenberger, S., Liben-Nowell, D. Tetris is Hard, Even to Approximate.
   In: *Computing and Combinatorics (COCOON 2003)*, LNCS 2697. arXiv:cs/0210020.
4. Tetris Wiki. *Super Rotation System*. https://tetris.wiki/Super_Rotation_System
5. Tetris Wiki. *Random Generator*（7-bag）. https://tetris.wiki/Random_Generator
6. Gabillon, V., Ghavamzadeh, M., Scherrer, B. Approximate Dynamic Programming Finally Performs
   Well in the Game of Tetris. *Advances in Neural Information Processing Systems (NIPS)*, 2013.
7. Oracle. *The Java Tutorials: Concurrency in Swing*.
   https://docs.oracle.com/javase/tutorial/uiswing/concurrency/
8. Oracle. *Painting in AWT and Swing*.
   https://www.oracle.com/java/technologies/painting.html
9. Oracle. *Java SE 17 API Specification*. https://docs.oracle.com/en/java/javase/17/docs/api/
10. Gamma, E., Helm, R., Johnson, R., Vlissides, J. *Design Patterns: Elements of Reusable
    Object-Oriented Software*. Addison-Wesley, 1994.
11. Bloch, J. *Effective Java*, 3rd Edition. Addison-Wesley, 2018.
12. 《명품 JAVA Programming》第 5–16 章讲义（继承与接口、集合与泛型、IO、Swing、事件、
    绘图、多线程、菜单与音频、Socket、JDBC），课程课件。

---

## 8. 源代码与注释

### 8.1 代码规模

| 范围 | 文件数 | 行数 |
|---|---|---|
| 主源码 `src/main/java` | 42 | 3,572 |
| 测试源码 `src/test/java` | 9 | 582 |
| 合计 | 51 | 4,154 |

分模块：

| 包 | 文件数 | 行数 | 代表类 |
|---|---|---|---|
| `app` | 3 | 251 | `Main`、`Options`、`GameApplication` |
| `model` | 14 | 725 | `Board`、`GameSnapshot`、`AbstractPiece` + 7 子类 |
| `core` | 8 | 690 | `GameEngine`、`GameLoop`、`SevenBagRandomizer` |
| `ui` | 5 | 893 | `GameFrame`、`GamePanel`、`SidePanel`、`Theme` |
| `input` | 2 | 119 | `InputState`、`InputAction` |
| `service` | 3 | 115 | `FileHighScoreRepository`、`AppPaths` |
| `audio` | 1 | 170 | `SoundManager` |
| `tools` | 5 | 558 | `DemoRenderer`、`Simulation`、`Benchmark`、`SimpleBot` |
| `util` | 1 | 51 | `Constants` |

### 8.2 注释规范

- **类注释**：说明职责、边界与设计理由。例如 `GameEngine` 注明“不依赖 Swing，可无界面测试”；
- **公开方法**：`@param`/`@return`，并解释容易误解的规则（如 `canPlace` 允许 `y < 0`）；
- **算法分支**：写“为什么”，例如为什么快照要深拷贝、为什么踢墙表 y 取反；
- **测试用例名**：中文描述期望行为，失败时能直接读出问题。

示例（`Board.canPlace`）：

```java
/**
 * 判断一组相对格子能否放在指定位置。
 *
 * <p>允许格子在棋盘上方（y &lt; 0），这样踢墙到顶边之外仍然合法；
 * 但不允许越过左右边界或落到棋盘底部之外。</p>
 */
public boolean canPlace(int[][] cells, int px, int py) { … }
```

### 8.3 阅读路线

建议按“入口 → 规则 → 循环 → 界面”的顺序阅读：

1. `Main` / `Options`：程序如何启动、有哪些模式；
2. `GameApplication`：对象如何装配；
3. `Board` → `AbstractPiece` → `GameEngine`：规则核心；
4. `GameLoop` → `InputState`：时间与输入；
5. `GameFrame` → `GamePanel` / `SidePanel`：绘制与交互；
6. `src/test/java`：每条规则是如何被验证的。

更细的类说明、时序图与扩展步骤见 [`docs/设计文档.md`](docs/设计文档.md)。

---

## 9. 附录

### A. 原始运行输出

[`docs/附录-运行输出.txt`](docs/附录-运行输出.txt)：环境信息、构建日志、测试输出、
模拟结果、基准数据。

### B. 存档文件

- 位置：`~/.tetris/highscore.properties`（Windows 为 `C:\Users\<用户>\.tetris\`）；
- 格式：`best=12345`，UTF-8；
- 写入：临时文件 + 原子移动；内容损坏时按 0 处理；
- 可用 `--data-dir` 指向其他目录，便于演示或多存档。

### C. 构建脚本

| 脚本 | 作用 |
|---|---|
| `scripts/build.ps1` | 编译主源码与测试（`out/classes`、`out/test-classes`） |
| `scripts/test.ps1` | 编译并运行 977 条断言 |
| `scripts/run.ps1` | 编译并启动游戏 |
| `scripts/demo.ps1` | 重新生成文档截图 |
| `scripts/*.bat` | cmd 下的等价入口 |

### D. 文档索引

| 文档 | 内容 |
|---|---|
| [课程设计报告](docs/课程设计报告.md) | 可直接提交的正式报告（摘要、正文、结论） |
| [设计文档](docs/设计文档.md) | 架构、类职责、算法伪代码、并发、扩展指南 |
| [测试报告](docs/测试报告.md) | 测试策略、用例表、结果、性能、缺陷记录 |
| [用户手册](docs/用户手册.md) | 安装、操作、计分、存档、FAQ |
| [更新记录](CHANGELOG.md) | 版本变更与已知限制 |

### E. 许可证

本项目使用 [MIT License](LICENSE)，可自由用于学习、修改与分发。

---

**复现本文数据**

```powershell
.\scripts\test.ps1
java -cp out/classes com.tetris.app.Main --simulate 200
java -cp out/classes com.tetris.app.Main --bench
```
