package PaooGame.core;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.awt.image.BufferStrategy;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import PaooGame.audio.AudioManager;
import PaooGame.camera.Camera;
import PaooGame.core.state.GameOverState;
import PaooGame.core.state.LevelCompleteState;
import PaooGame.core.state.LevelSelectState;
import PaooGame.core.state.MainMenuState;
import PaooGame.core.state.OptionsState;
import PaooGame.core.state.PauseState;
import PaooGame.core.state.PlayingState;
import PaooGame.core.state.State;
import PaooGame.core.state.StoryCatalog;
import PaooGame.database.DatabaseManager;
import PaooGame.database.SaveGame;
import PaooGame.database.SaveGameDAO;
import PaooGame.entity.enemy.Enemy;
import PaooGame.entity.enemy.EnemyFactory;
import PaooGame.entity.enemy.spirit_boss.SpiritBossFightController;
import PaooGame.entity.npc.NpcManager;
import PaooGame.entity.player.Player;
import PaooGame.graphics.Assets;
import PaooGame.input.KeyManager;
import PaooGame.input.MouseManager;
import PaooGame.level.LevelManager;
import PaooGame.map.GameMap;
import PaooGame.ui.GameOverMenu;
import PaooGame.ui.HUD;
import PaooGame.ui.LevelCompleteMenu;
import PaooGame.ui.LevelSelectMenu;
import PaooGame.ui.MenuButton;
import PaooGame.ui.OptionsMenu;
import PaooGame.ui.PauseMenu;
import PaooGame.window.GameWindow;

/**
 * @brief Clasa centrala a aplicatiei: initializeaza resursele, gestioneaza starile jocului si ruleaza bucla principala
 */
public class Game implements Runnable {
    public static final int LEVEL3_TOTAL_URNS = 3;
    private static final int LEVEL_1_TIME_SECONDS = 3 * 60;
    private static final int LEVEL_2_TIME_SECONDS = 3 * 60;
    private static final int LEVEL_3_TIME_SECONDS = 3 * 60;

    public KeyManager keyManager;
    public MouseManager mouseManager;
    public AudioManager audioManager;

    public MenuButton playMenuButton;
    public MenuButton continueMenuButton;
    public MenuButton optionsMenuButton;
    public MenuButton quitMenuButton;

    public OptionsMenu optionsMenu;
    public PauseMenu pauseMenu;
    public LevelCompleteMenu levelCompleteMenu;
    public GameOverMenu gameOverMenu;
    public LevelSelectMenu levelSelectMenu;
    public HUD hud;

    public Player player;
    public GameMap map;
    public LevelManager levelManager;
    public SaveGameDAO saveGameDAO;
    public Camera camera;

    public List<Enemy> enemies;
    public NpcManager npcManager;
    public SpiritBossFightController spiritBossFightController;

    public Image background1;
    public Image background2;

    public GameWindow wnd;
    public boolean previousLeftPressed;
    public boolean previousEscapePressed;
    public boolean previousAttackPressed;

    public boolean level3KeyCollected;
    public int level3BrokenUrns;
    public int remainingLevelSeconds;
    public long lastTimerUpdate;

    private boolean runState;
    private Thread gameThread;
    private BufferStrategy bs;
    private Graphics g;

    private GameState gameState;
    private final Map<GameState, State> states;
    private PlayingState playingState;

    /**
     * @brief Construieste obiectul si initializeaza starile interne necesare functionarii lui
     * @param title valoarea folosita de metoda in logica descrisa
     * @param width latimea elementului
     * @param height inaltimea elementului
     */
    public Game(String title, int width, int height) {
        wnd = new GameWindow(title, width, height);
        runState = false;
        previousLeftPressed = false;
        previousEscapePressed = false;
        previousAttackPressed = false;
        gameState = GameState.MAIN_MENU;
        remainingLevelSeconds = LEVEL_1_TIME_SECONDS;
        lastTimerUpdate = System.currentTimeMillis();
        states = new EnumMap<>(GameState.class);
    }

    /**
     * @brief Initializeaza fereastra, resursele, input-ul, meniurile, harta logica si starile jocului
     */
    private void InitGame() {
        wnd.BuildGameWindow();
        Assets.Init();

        audioManager = new AudioManager();
        audioManager.playMenuMusic();

        background1 = Assets.background1;
        background2 = Assets.background2;

        createMainMenuButtons();

        keyManager = new KeyManager();
        mouseManager = new MouseManager();
        registerInputListeners();

        optionsMenu = new OptionsMenu(wnd.GetWndWidth(), wnd.GetWndHeight());
        levelSelectMenu = new LevelSelectMenu();
        hud = new HUD();
        pauseMenu = new PauseMenu();
        levelCompleteMenu = new LevelCompleteMenu();
        gameOverMenu = new GameOverMenu();

        camera = new Camera();
        enemies = new ArrayList<>();
        npcManager = new NpcManager();
        spiritBossFightController = new SpiritBossFightController(this);
        levelManager = new LevelManager();

        DatabaseManager.initDatabase();
        saveGameDAO = new SaveGameDAO();

        player = null;
        map = null;
        camera.reset();

        initStates();
        states.get(gameState).onEnter();
    }

    /**
     * @brief Gestioneaza o portiune importanta a logicii clasei, unde mai multe stari trebuie pastrate sincronizate
     */
    private void initStates() {
        playingState = new PlayingState(this);

        states.put(GameState.MAIN_MENU, new MainMenuState(this));
        states.put(GameState.LEVEL_SELECT, new LevelSelectState(this));
        states.put(GameState.OPTIONS, new OptionsState(this));
        states.put(GameState.GAME, playingState);
        states.put(GameState.PAUSED, new PauseState(this));
        states.put(GameState.LEVEL_COMPLETE, new LevelCompleteState(this));
        states.put(GameState.GAME_OVER, new GameOverState(this));

        StoryCatalog.register(this, states);
    }

    private void createMainMenuButtons() {
        int buttonX = 455;
        int buttonY = 255;
        int buttonWidth = 370;
        int buttonHeight = 48;
        int buttonSpacing = 70;

        playMenuButton = new MenuButton(buttonX, buttonY, buttonWidth, buttonHeight, Assets.playButtonNormal, Assets.playButtonPressed);
        continueMenuButton = new MenuButton(buttonX, buttonY + buttonSpacing, buttonWidth, buttonHeight, Assets.continueButtonNormal, Assets.continueButtonPressed);
        optionsMenuButton = new MenuButton(buttonX, buttonY + 2 * buttonSpacing, buttonWidth, buttonHeight, Assets.optionsButtonNormal, Assets.optionsButtonPressed);
        quitMenuButton = new MenuButton(buttonX, buttonY + 3 * buttonSpacing, buttonWidth, buttonHeight, Assets.quitButtonNormal, Assets.quitButtonPressed);
    }

    /**
     * @brief Transforma input-ul brut in actiuni de joc sau navigare prin interfata
     */
    private void registerInputListeners() {
        wnd.GetWndFrame().addKeyListener(keyManager);
        wnd.GetCanvas().addKeyListener(keyManager);
        wnd.GetWndFrame().addMouseListener(mouseManager);
        wnd.GetWndFrame().addMouseMotionListener(mouseManager);
        wnd.GetCanvas().addMouseListener(mouseManager);
        wnd.GetCanvas().addMouseMotionListener(mouseManager);
        wnd.GetCanvas().setFocusable(true);
        wnd.GetCanvas().requestFocus();
    }

    /**
     * @brief Schimba starea activa si executa tranzitia dintre ecranele jocului
     * @param newState noua stare care devine activa
     */
    public void setGameState(GameState newState) {
        if (newState == null || gameState == newState) {
            return;
        }

        State oldState = states.get(gameState);
        if (oldState != null) {
            oldState.onExit();
        }

        gameState = newState;
        updateMusicForState();

        State currentState = states.get(gameState);
        if (currentState != null) {
            currentState.onEnter();
        }
    }

    private void updateMusicForState() {
        if (audioManager == null) {
            return;
        }

        switch (gameState) {
            case MAIN_MENU:
            case LEVEL_SELECT:
            case OPTIONS:
            case STORY_ENDING:
            case GAME_OVER:
                audioManager.playMenuMusic();
                break;
            case STORY_LEVEL_1:
            case STORY_LEVEL_2:
            case STORY_LEVEL_3:
            case STORY_LEVEL_4:
            case GAME:
                audioManager.playLevelMusic();
                break;
            default:
                break;
        }
    }

    /**
     * @brief Gestioneaza tranzitia sau configurarea nivelului, pastrand progresul intr-o stare coerenta
     * @param level nivelul pentru care se executa operatia
     */
    public void startLevel(int level) {
        try {
            levelManager.loadLevel(level);
            map = levelManager.getCurrentMap();
            background1 = Assets.background1;
            background2 = Assets.background2;

            if (player == null) {
                player = new Player(this, 0, 0);
            }

            applyPlayerSpawn();
            player.resetForReplay();
            createEnemiesForCurrentLevel();
            createNpcsForCurrentLevel();
            resetLevelTimer();
            resetSpiritBossFightController();
            camera.reset();

            setGameState(GameState.GAME);
        } catch (RuntimeException e) {
            System.out.println("Nu se poate incarca nivelul " + level + ": " + e.getMessage());
            setGameState(GameState.LEVEL_SELECT);
        }
    }

    private void applyPlayerSpawn() {
        if (player == null || levelManager == null) {
            return;
        }

        Point spawnPoint = levelManager.getSpawnPoint();
        player.setSpawnPoint(spawnPoint.x, spawnPoint.y);
        player.respawn();
    }

    private void resetLevelTimer() {
        remainingLevelSeconds = getLevelTimeSeconds();
        lastTimerUpdate = System.currentTimeMillis();
    }

    private int getLevelTimeSeconds() {
        return levelManager == null ? LEVEL_1_TIME_SECONDS : getLevelTimeSecondsByLevel(levelManager.getCurrentLevel());
    }

    private int getLevelTimeSecondsByLevel(int level) {
        switch (level) {
            case 1: return LEVEL_1_TIME_SECONDS;
            case 2: return LEVEL_2_TIME_SECONDS;
            case 3: return LEVEL_3_TIME_SECONDS;
            case 4: return 0;
            default: return LEVEL_1_TIME_SECONDS;
        }
    }

    private void resetSpiritBossFightController() {
        spiritBossFightController = new SpiritBossFightController(this);
    }

    public boolean isLevel4BossDefeated() {
        return spiritBossFightController != null
                && spiritBossFightController.getState() == SpiritBossFightController.BossFightState.FINISHED;
    }

    /**
     * @brief Gestioneaza tranzitia sau configurarea nivelului, pastrand progresul intr-o stare coerenta
     */
    public void resetCurrentLevel() {
        if (levelManager == null) {
            return;
        }

        try {
            levelManager.resetCurrentLevel();
            map = levelManager.getCurrentMap();
            background1 = Assets.background1;
            background2 = Assets.background2;

            if (player == null) {
                player = new Player(this, 0, 0);
            }

            applyPlayerSpawn();
            createEnemiesForCurrentLevel();
            createNpcsForCurrentLevel();
            resetLevelTimer();

            if (levelManager.getCurrentLevel() == 3) {
                level3KeyCollected = false;
                level3BrokenUrns = 0;
            }

            resetSpiritBossFightController();
            player.resetForReplay();

            if (camera != null) {
                camera.reset();
            }

            setGameState(GameState.GAME);
            System.out.println("Nivelul " + levelManager.getCurrentLevel() + " a fost resetat.");
        } catch (RuntimeException e) {
            System.out.println("Nu se poate reseta nivelul: " + e.getMessage());
        }
    }

    /**
     * @brief Gestioneaza tranzitia sau configurarea nivelului, pastrand progresul intr-o stare coerenta
     */
    public void nextLevel() {
        if (levelManager == null) {
            return;
        }

        if (levelManager.getCurrentLevel() == 3 && !level3KeyCollected) {
            System.out.println("Nu poti trece la nivelul 4! Trebuie sa gasesti cheia.");
            return;
        }

        saveProgressAfterLevelComplete();
        levelCompleteMenu.setResults(remainingLevelSeconds, calculateScore());
        setGameState(GameState.LEVEL_COMPLETE);
        System.out.println("Nivel completat: " + levelManager.getCurrentLevel());
    }

    /**
     * @brief Gestioneaza tranzitia sau configurarea nivelului, pastrand progresul intr-o stare coerenta
     */
    private void createEnemiesForCurrentLevel() {
        if (levelManager == null) {
            enemies = new ArrayList<>();
            return;
        }

        enemies = EnemyFactory.createEnemies(this, levelManager.getEnemySpawns());
        System.out.println("Inamici creati pentru level " + levelManager.getCurrentLevel() + ": " + enemies.size());
    }

    /**
     * @brief Gestioneaza tranzitia sau configurarea nivelului, pastrand progresul intr-o stare coerenta
     */
    private void createNpcsForCurrentLevel() {
        if (npcManager == null) {
            npcManager = new NpcManager();
        }

        if (levelManager == null) {
            npcManager.clear();
            return;
        }

        npcManager.createNpcsForLevel(levelManager.getCurrentLevel());
    }

    /**
     * @brief Gestioneaza tranzitia sau configurarea nivelului, pastrand progresul intr-o stare coerenta
     */
    public void updateLevelTimer() {
        if (levelManager != null && levelManager.getCurrentLevel() == 4) {
            return;
        }

        long currentTime = System.currentTimeMillis();
        if (currentTime - lastTimerUpdate >= 1000) {
            remainingLevelSeconds--;
            lastTimerUpdate = currentTime;

            if (remainingLevelSeconds <= 0) {
                remainingLevelSeconds = 0;
                setGameState(GameState.GAME_OVER);
                System.out.println("GAME OVER!");
            }
        }
    }

    /**
     * @brief Gestioneaza tranzitia sau configurarea nivelului, pastrand progresul intr-o stare coerenta
     */
    public void loadNextLevelAfterComplete() {
        if (levelManager == null) {
            return;
        }

        if (levelManager.getCurrentLevel() == 1) {
            setGameState(GameState.STORY_LEVEL_2);
            return;
        }
        if (levelManager.getCurrentLevel() == 2) {
            setGameState(GameState.STORY_LEVEL_3);
            return;
        }
        if (levelManager.getCurrentLevel() == 3) {
            setGameState(GameState.STORY_LEVEL_4);
            return;
        }
        if (levelManager.getCurrentLevel() == 4) {
            setGameState(GameState.STORY_ENDING);
            return;
        }

        if (levelManager.hasNextLevel()) {
            try {
                levelManager.loadNextLevel();
                map = levelManager.getCurrentMap();
                background1 = Assets.background1;
                background2 = Assets.background2;

                if (player == null) {
                    player = new Player(this, 0, 0);
                }

                applyPlayerSpawn();
                player.resetForReplay();
                createEnemiesForCurrentLevel();
                createNpcsForCurrentLevel();
                resetLevelTimer();
                resetSpiritBossFightController();
                camera.reset();
                setGameState(GameState.GAME);

                System.out.println("Ai trecut la nivelul " + levelManager.getCurrentLevel());
            } catch (RuntimeException e) {
                System.out.println("Nu se poate incarca nivelul urmator: " + e.getMessage());
            }
        } else {
            System.out.println("Ai terminat toate nivelele!");
            setGameState(GameState.MAIN_MENU);
        }
    }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     */
    private void Update() {
        if (keyManager != null) {
            keyManager.tick();
        }

        State currentState = states.get(gameState);
        if (currentState != null) {
            currentState.update();
        }
    }

    /**
     * @brief Deseneaza o parte importanta a scenei sau a interfetei
     */
    private void Draw() {
        bs = wnd.GetCanvas().getBufferStrategy();
        if (bs == null) {
            try {
                wnd.GetCanvas().createBufferStrategy(3);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return;
        }

        g = bs.getDrawGraphics();
        try {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, wnd.GetWndWidth(), wnd.GetWndHeight());

            State currentState = states.get(gameState);
            if (currentState != null) {
                currentState.draw(g);
            }

            bs.show();
        } finally {
            if (g != null) {
                g.dispose();
            }
        }
    }

    public int calculateScore() {
        int baseScore;
        if (remainingLevelSeconds >= 60) {
            baseScore = 2000;
        } else if (remainingLevelSeconds >= 30) {
            baseScore = 1000;
        } else {
            baseScore = 500;
        }
        return baseScore + remainingLevelSeconds * 10;
    }

    public void saveCurrentGame() {
        if (saveGameDAO == null) {
            System.out.println("Baza de date nu este initializata.");
            return;
        }
        if (player == null || levelManager == null) {
            System.out.println("Nu exista joc de salvat.");
            return;
        }

        SaveGame saveGame = new SaveGame(
                getCurrentLevel(),
                player.getX(),
                player.getY(),
                player.getLives(),
                player.getWoodCount(),
                player.getRopeCount(),
                remainingLevelSeconds,
                calculateScore()
        );

        saveGameDAO.save(saveGame);
        System.out.println("Joc salvat in baza de date. Nivel: " + saveGame.getLevel() + ", Scor: " + saveGame.getScore());
    }

    public void saveProgressAfterLevelComplete() {
        if (saveGameDAO == null) {
            System.out.println("Baza de date nu este initializata.");
            return;
        }
        if (player == null || levelManager == null) {
            System.out.println("Nu exista progres de salvat.");
            return;
        }

        int completedLevel = levelManager.getCurrentLevel();
        int nextLevel = completedLevel + 1;
        levelSelectMenu.setUnlockedLevels(nextLevel);

        if (!levelManager.hasNextLevel()) {
            nextLevel = completedLevel;
        }

        SaveGame saveGame = new SaveGame(
                nextLevel,
                0,
                0,
                0,
                0,
                0,
                getLevelTimeSecondsByLevel(nextLevel),
                calculateScore()
        );

        saveGameDAO.save(saveGame);
        System.out.println("Progres salvat. Continue va porni de la nivelul " + nextLevel);
    }

    public void loadSavedGame() {
        if (saveGameDAO == null) {
            System.out.println("Baza de date nu este initializata.");
            return;
        }
        if (!saveGameDAO.hasSave()) {
            System.out.println("Nu exista salvare in baza de date.");
            return;
        }

        SaveGame saveGame = saveGameDAO.load();
        if (saveGame == null) {
            System.out.println("Nu s-a putut incarca salvarea.");
            return;
        }

        startLevel(saveGame.getLevel());
        levelSelectMenu.setUnlockedLevels(saveGame.getLevel());

        if (player != null) {
            boolean isProgressSave = saveGame.getPlayerX() == 0
                    && saveGame.getPlayerY() == 0
                    && saveGame.getLives() == 0;

            if (isProgressSave) {
                applyPlayerSpawn();
                player.resetForReplay();
                resetLevelTimer();
            } else {
                player.setPosition(saveGame.getPlayerX(), saveGame.getPlayerY());
                player.setLives(saveGame.getLives());
                player.setWoodCount(saveGame.getWood());
                player.setRopeCount(saveGame.getRope());
                remainingLevelSeconds = saveGame.getRemainingTime();
                lastTimerUpdate = System.currentTimeMillis();
            }
        }

        System.out.println("Continue: salvare incarcata din baza de date. Nivel: " + saveGame.getLevel() + ", Scor: " + saveGame.getScore());
    }

    /**
     * @brief Ruleaza bucla principala a jocului, alternand intre actualizare logica si desenare
     */
    @Override
    public void run() {
        InitGame();
        final int framesPerSecond = 60;
        final double timeFrame = 1_000_000_000.0 / framesPerSecond;
        long oldTime = System.nanoTime();

        while (runState) {
            try {
                long currentTime = System.nanoTime();

                if ((currentTime - oldTime) >= timeFrame) {
                    Update();
                    Draw();
                    oldTime = currentTime;
                } else {
                    Thread.sleep(1);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * @brief Gestioneaza o portiune importanta a logicii clasei, unde mai multe stari trebuie pastrate sincronizate
     */
    public synchronized void StartGame() {
        if (runState) {
            return;
        }
        runState = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    /**
     * @brief Gestioneaza o portiune importanta a logicii clasei, unde mai multe stari trebuie pastrate sincronizate
     */
    public synchronized void StopGame() {
        if (!runState) {
            return;
        }
        runState = false;

        if (audioManager != null) {
            audioManager.stopAll();
        }

        try {
            if (gameThread != null && Thread.currentThread() != gameThread) {
                gameThread.join();
            }
        } catch (InterruptedException ex) {
            ex.printStackTrace();
        }
    }

    public PlayingState getPlayingState() { return playingState; }
    public KeyManager getKeyManager() { return keyManager; }
    public MouseManager getMouseManager() { return mouseManager; }
    public AudioManager getAudioManager() { return audioManager; }
    public Player getPlayer() { return player; }
    public GameWindow getWnd() { return wnd; }
    public Camera getCamera() { return camera; }
    public int getCurrentLevel() { return levelManager == null ? 1 : levelManager.getCurrentLevel(); }
    public GameMap getMap() { return map; }
    public GameState getGameState() { return gameState; }
}
