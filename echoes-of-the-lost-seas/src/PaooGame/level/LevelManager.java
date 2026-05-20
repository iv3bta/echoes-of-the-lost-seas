package PaooGame.level;

import PaooGame.entity.enemy.EnemySpawn;
import PaooGame.entity.enemy.EnemyType;
import PaooGame.graphics.Assets;
import PaooGame.map.GameMap;
import PaooGame.tile.Tile;

import java.awt.Point;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @brief Gestioneaza progresul intre niveluri si configuratiile asociate fiecarui nivel
 */
public class LevelManager {
    private static final int MAX_LEVELS = 4;

    private final Map<Integer, LevelConfig> levelConfigs;

    private int currentLevel;
    private GameMap currentMap;

    public LevelManager() {
        currentLevel = 1;
        levelConfigs = new HashMap<>();

        initLevelConfigs();
    }

    private void initLevelConfigs() {
        levelConfigs.put(
                1,
                new LevelConfig(
                        "res/level/1/FirstLevel_Main.csv",
                        "res/level/1/FirstLevel_ForestDec.csv",
                        "res/level/1/FirstLevel_Wood.csv",
                        "res/level/1/FirstLevel_Rope.csv",
                        "res/level/1/FirstLevel_Spike.csv",
                        "res/level/1/FirstLevel_Flag.csv",
                        null,
                        null,
                        new Point(5 * Tile.TILE_WIDTH, 5 * Tile.TILE_HEIGHT),
                        List.of(),
                        new RampConfig(
                                Set.of(),       // ramp left
                                Set.of(),       // ramp right
                                Set.of(105),       // long ramp right lower
                                Set.of(106),       // long ramp right upper
                                Set.of(149),       // long ramp left upper
                                Set.of(150)        // long ramp left lower
                        )
                )
        );

        levelConfigs.put(
                2,
                new LevelConfig(
                        "res/level/2/SecondLevel_Main2.csv",
                        "res/level/2/SecondLevel_IceDec.csv",
                        null,
                        null,
                        "res/level/2/SecondLevel_IceSpike.csv",
                        "res/level/2/SecondLevel_IceFlag.csv",
                        null,
                        null,
                        new Point(10 * Tile.TILE_WIDTH, 5 * Tile.TILE_HEIGHT),
                        List.of(
                                new EnemySpawn(
                                        EnemyType.YETI,
                                        38 * Tile.TILE_WIDTH,
                                        16 * Tile.TILE_HEIGHT
                                ),
                                new EnemySpawn(
                                        EnemyType.YETI,
                                        114 * Tile.TILE_WIDTH,
                                        17 * Tile.TILE_HEIGHT
                                ),
                                new EnemySpawn(
                                        EnemyType.FROZEN_GUARDIAN,
                                        77 * Tile.TILE_WIDTH,
                                        25 * Tile.TILE_HEIGHT
                                )
                        ),
                        new RampConfig(
                                Set.of(8),       // ramp left
                                Set.of(7),       // ramp right
                                Set.of(),       // long ramp right lower
                                Set.of(),       // long ramp right upper
                                Set.of(),       // long ramp left upper
                                Set.of()        // long ramp left lower
                        )
                )
        );

        levelConfigs.put(
                3,
                new LevelConfig(
                        "res/level/3/ThirdLevel_Main3.csv",
                        "res/level/3/ThirdLevel_FireDec.csv",
                        null,
                        null,
                        "res/level/3/ThirdLevel_Lava.csv",
                        "res/level/3/ThirdLevel_FireFlag.csv",
                        "res/level/3/ThirdLevel_Breakable.csv",
                        null,
                        new Point(15 * Tile.TILE_WIDTH, 8 * Tile.TILE_HEIGHT),
                        List.of(
                                new EnemySpawn(
                                        EnemyType.FIRE_MONSTER,
                                        58 * Tile.TILE_WIDTH,
                                        12 * Tile.TILE_HEIGHT
                                ),
                                new EnemySpawn(
                                        EnemyType.FIRE_MONSTER,
                                        104 * Tile.TILE_WIDTH,
                                        17 * Tile.TILE_HEIGHT
                                )
                        ),
                        new RampConfig(
                                Set.of(41),      // ramp left
                                Set.of(40),      // ramp right
                                Set.of(42),    // long ramp right lower
                                Set.of(43),    // long ramp right upper
                                Set.of(44),    // long ramp left upper
                                Set.of(45)     // long ramp left lower
                        )
                )
        );

        levelConfigs.put(
                4,
                new LevelConfig(
                        "res/level/4/FourthLevel_Main4.csv",
                        "res/level/4/FourthLevel_CastleDec.csv",
                        null,
                        null,
                        "res/level/4/FourthLevel_Spike.csv",
                        null,
                        null,
                        "res/level/4/FourthLevel_Chest.csv",
                        new Point(20 * Tile.TILE_WIDTH, 10 * Tile.TILE_HEIGHT),
                        List.of(),
                        new RampConfig(
                                Set.of(),       // ramp left
                                Set.of(),       // ramp right
                                Set.of(),       // long ramp right lower
                                Set.of(),       // long ramp right upper
                                Set.of(),       // long ramp left upper
                                Set.of()        // long ramp left lower
                        )
                )
        );
    }

    /**
     * @brief Gestioneaza tranzitia sau configurarea nivelului, pastrand progresul intr-o stare coerenta
     * @param level nivelul pentru care se executa operatia
     */
    public void loadLevel(int level) {
        LevelConfig config = levelConfigs.get(level);

        if (config == null) {
            throw new IllegalArgumentException("Nivel invalid: " + level);
        }

        currentLevel = level;

        Assets.loadLevelAssets(level);
        Tile.InitTiles();

        currentMap = new GameMap(
                config.getMainLayerPath(),
                config.getDecorationLayerPath(),
                config.getWoodLayerPath(),
                config.getRopeLayerPath(),
                config.getSpikeLayerPath(),
                config.getFlagLayerPath(),
                config.getBreakableLayerPath(),
                config.getChestLayerPath(),
                config.getRampConfig()
        );
    }

    public void loadNextLevel() {
        if (!hasNextLevel()) {
            return;
        }

        loadLevel(currentLevel + 1);
    }

    public void resetCurrentLevel() {
        loadLevel(currentLevel);
    }

    public boolean hasNextLevel() {
        return currentLevel < MAX_LEVELS;
    }

    public Point getSpawnPoint() {
        LevelConfig config = levelConfigs.get(currentLevel);

        if (config == null) {
            throw new IllegalArgumentException("Nivel invalid pentru spawn: " + currentLevel);
        }

        return config.getSpawnPoint();
    }

    public List<EnemySpawn> getEnemySpawns() {
        LevelConfig config = levelConfigs.get(currentLevel);

        if (config == null) {
            throw new IllegalArgumentException("Nivel invalid pentru inamici: " + currentLevel);
        }

        return config.getEnemySpawns();
    }

    public GameMap getCurrentMap() {
        return currentMap;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public int getMaxLevels() {
        return MAX_LEVELS;
    }
}