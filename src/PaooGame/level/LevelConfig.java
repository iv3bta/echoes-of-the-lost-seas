package PaooGame.level;

import PaooGame.entity.enemy.EnemySpawn;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Descrie parametrii importanti ai unui nivel
 */
public class LevelConfig {
    private final String mainLayerPath;
    private final String decorationLayerPath;
    private final String woodLayerPath;
    private final String ropeLayerPath;
    private final String spikeLayerPath;
    private final String flagLayerPath;
    private final String breakableLayerPath;
    private final String chestLayerPath;

    private final Point spawnPoint;
    private final List<EnemySpawn> enemySpawns;

    private final RampConfig rampConfig;

    public LevelConfig(String mainLayerPath,
                       String decorationLayerPath,
                       String woodLayerPath,
                       String ropeLayerPath,
                       String spikeLayerPath,
                       String flagLayerPath,
                       String breakableLayerPath,
                       String chestLayerPath,
                       Point spawnPoint,
                       List<EnemySpawn> enemySpawns,
                       RampConfig rampConfig) {
        this.mainLayerPath = mainLayerPath;
        this.decorationLayerPath = decorationLayerPath;
        this.woodLayerPath = woodLayerPath;
        this.ropeLayerPath = ropeLayerPath;
        this.spikeLayerPath = spikeLayerPath;
        this.flagLayerPath = flagLayerPath;
        this.breakableLayerPath = breakableLayerPath;
        this.chestLayerPath = chestLayerPath;
        this.spawnPoint = spawnPoint;

        if (enemySpawns == null) {
            this.enemySpawns = new ArrayList<>();
        } else {
            this.enemySpawns = new ArrayList<>(enemySpawns);
        }

        if (rampConfig == null) {
            this.rampConfig = RampConfig.empty();
        } else {
            this.rampConfig = rampConfig;
        }
    }

    public String getMainLayerPath() {
        return mainLayerPath;
    }

    public String getDecorationLayerPath() {
        return decorationLayerPath;
    }

    public String getWoodLayerPath() {
        return woodLayerPath;
    }

    public String getRopeLayerPath() {
        return ropeLayerPath;
    }

    public String getSpikeLayerPath() {
        return spikeLayerPath;
    }

    public String getFlagLayerPath() {
        return flagLayerPath;
    }

    public String getBreakableLayerPath() {
        return breakableLayerPath;
    }

    public Point getSpawnPoint() {
        return spawnPoint;
    }

    public List<EnemySpawn> getEnemySpawns() {
        return Collections.unmodifiableList(enemySpawns);
    }

    public RampConfig getRampConfig() {
        return rampConfig;
    }

    public String getChestLayerPath() {
        return chestLayerPath;
    }
}