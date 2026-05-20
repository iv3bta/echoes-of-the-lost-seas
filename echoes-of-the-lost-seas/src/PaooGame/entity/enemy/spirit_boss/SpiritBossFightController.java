package PaooGame.entity.enemy.spirit_boss;

import PaooGame.core.Game;
import PaooGame.entity.enemy.Enemy;
import PaooGame.entity.enemy.EnemyFactory;
import PaooGame.entity.enemy.EnemyType;
import PaooGame.entity.player.Player;
import PaooGame.map.GameMap;

import java.util.List;

/**
 * @brief Coordoneaza lupta cu boss-ul: activare, atacuri, proiectile si conditii de final
 */
public class SpiritBossFightController {

    private static final int TILE_SIZE = 24;

    private static final int LEVEL4_BOSS_ROOM_TRIGGER_X = 85 * TILE_SIZE;
    private static final int LEVEL4_BOSS_ROOM_CENTER_X = 118 * TILE_SIZE;
    private static final int LEVEL4_BOSS_ENTRANCE_LOCK_X = LEVEL4_BOSS_ROOM_TRIGGER_X + 5 * TILE_SIZE;

    private static final int LEVEL4_BOSS_SPAWN_OFFSET_X = 300;
    private static final int LEVEL4_BOSS_SPAWN_OFFSET_Y = -200;

    // Spawn fix in centrul arenei pentru phase 2
    // X este in coordonate world. Y nu are camera verticala in proiectul actual
    private static final float PHASE_2_BOSS_SPAWN_X = LEVEL4_BOSS_ROOM_CENTER_X - 48.0f;
    private static final float PHASE_2_BOSS_SPAWN_Y = 260.0f;

    private final Game game;

    private BossFightState state;
    private SpiritBoss activeBoss;
    private boolean phase2Spawned;
    private boolean arenaEntranceBlocked;

    /**
     * @brief Construieste obiectul si initializeaza starile interne necesare functionarii lui
     * @param game instanta principala a jocului, folosita pentru acces la resurse si stare
     */
    public SpiritBossFightController(Game game) {
        this.game = game;
        this.state = BossFightState.INACTIVE;
        this.activeBoss = null;
        this.phase2Spawned = false;
        this.arenaEntranceBlocked = false;
    }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     * @param player jucatorul folosit pentru interactiuni sau urmarire
     * @param enemies valoarea folosita de metoda in logica descrisa
     */
    public void update(Player player, List<Enemy> enemies) {
        if (player == null || enemies == null) {
            return;
        }

        switch (state) {
            case INACTIVE:
                updateInactive(player);
                break;

            case PLAYER_ENTERING_ARENA:
                updatePlayerEnteringArena(player);
                break;

            case SPAWNING_PHASE_1:
                spawnPhase1(player, enemies);
                break;

            case PHASE_1:
                updatePhase1();
                break;

            case PHASE_1_FINISHED:
                updatePhase1Finished();
                break;

            case PHASE_2_INTRO:
                updatePhase2Intro(enemies);
                break;

            case PHASE_2:
                updatePhase2();
                break;

            case FINISHED:
                break;
        }
    }

    private void updateInactive(Player player) {
        if (player.getX() >= LEVEL4_BOSS_ROOM_TRIGGER_X) {
            player.startAutoMoveToX(LEVEL4_BOSS_ROOM_CENTER_X);
            state = BossFightState.PLAYER_ENTERING_ARENA;

            System.out.println("SpiritBoss fight: player entering arena.");
        }
    }

    private void updatePlayerEnteringArena(Player player) {
        updateArenaEntranceLock(player);

        if (!player.isAutoMoving()) {
            lockArenaEntrance();
            state = BossFightState.SPAWNING_PHASE_1;
        }
    }

    private void updateArenaEntranceLock(Player player) {
        if (arenaEntranceBlocked || player == null) {
            return;
        }

        if (player.getX() >= LEVEL4_BOSS_ENTRANCE_LOCK_X + TILE_SIZE) {
            lockArenaEntrance();
        }
    }

    /**
     * @brief Gestioneaza o portiune importanta a logicii clasei, unde mai multe stari trebuie pastrate sincronizate
     */
    private void lockArenaEntrance() {
        if (arenaEntranceBlocked) {
            return;
        }

        GameMap map = game.getMap();

        if (map == null) {
            return;
        }

        map.setBossEntranceBlocked(true);
        arenaEntranceBlocked = true;

        System.out.println("SpiritBoss fight: arena entrance locked at trigger + 5 tiles.");
    }

    /**
     * @brief Gestioneaza o portiune importanta a logicii clasei, unde mai multe stari trebuie pastrate sincronizate
     */
    private void unlockArenaEntrance() {
        if (!arenaEntranceBlocked) {
            return;
        }

        GameMap map = game.getMap();

        if (map != null) {
            map.setBossEntranceBlocked(false);
        }

        arenaEntranceBlocked = false;

        System.out.println("SpiritBoss fight: arena entrance unlocked.");
    }

    /**
     * @brief Creeaza obiecte de gameplay pe baza configuratiei primite, izoland logica de instantiere
     * @param player jucatorul folosit pentru interactiuni sau urmarire
     * @param enemies valoarea folosita de metoda in logica descrisa
     */
    private void spawnPhase1(Player player, List<Enemy> enemies) {
        if (activeBoss != null) {
            state = BossFightState.PHASE_1;
            return;
        }

        float bossX = player.getX() + LEVEL4_BOSS_SPAWN_OFFSET_X;
        float bossY = player.getY() + LEVEL4_BOSS_SPAWN_OFFSET_Y;

        Enemy enemy = EnemyFactory.createEnemy(
                game,
                EnemyType.SPIRIT_BOSS,
                bossX,
                bossY
        );

        if (!(enemy instanceof SpiritBoss)) {
            System.out.println("SpiritBoss fight: failed to spawn phase 1 boss.");
            state = BossFightState.INACTIVE;
            return;
        }

        activeBoss = (SpiritBoss) enemy;
        enemies.add(activeBoss);

        state = BossFightState.PHASE_1;

        System.out.println("SpiritBoss fight: phase 1 started.");
    }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     */
    private void updatePhase1() {
        if (activeBoss == null) {
            state = BossFightState.PHASE_1_FINISHED;
            return;
        }

        if (activeBoss.shouldStartPhase2()) {
            activeBoss.despawnForPhaseTransition();
            state = BossFightState.PHASE_1_FINISHED;

            System.out.println("SpiritBoss fight: phase 1 stopped at half timer. Playing reverse spawn animation.");
            return;
        }

        if (activeBoss.isPhaseFinished() || !activeBoss.isAlive()) {
            activeBoss = null;
            state = BossFightState.PHASE_1_FINISHED;
        }
    }

    private void updatePhase1Finished() {
        if (activeBoss != null) {
            if (!activeBoss.isPhaseTransitionDespawnFinished() && activeBoss.isAlive()) {
                return;
            }

            activeBoss = null;
        }

        state = BossFightState.PHASE_2_INTRO;

        System.out.println("SpiritBoss fight: phase 1 reverse spawn finished.");
    }

    private void updatePhase2Intro(List<Enemy> enemies) {
        if (!phase2Spawned) {
            SpiritBoss phase2Boss = new SpiritBoss(
                    game,
                    PHASE_2_BOSS_SPAWN_X,
                    PHASE_2_BOSS_SPAWN_Y,
                    SpiritBoss.SpiritBossPhase.PHASE_2
            );

            activeBoss = phase2Boss;
            enemies.add(phase2Boss);
            phase2Spawned = true;

            System.out.println("SpiritBoss fight: phase 2 boss spawned in arena center.");
        }

        state = BossFightState.PHASE_2;

        System.out.println("SpiritBoss fight: phase 2 started.");
    }

    /**
     * @brief Actualizeaza o stare interna care influenteaza gameplay-ul in cadrele urmatoare
     */
    private void updatePhase2() {
        if (activeBoss == null) {
            state = BossFightState.FINISHED;
            return;
        }

        if (activeBoss.isPhaseFinished() || !activeBoss.isAlive()) {
            activeBoss = null;
            unlockArenaEntrance();
            state = BossFightState.FINISHED;

            System.out.println("SpiritBoss fight: finished.");
        }
    }

    public SpiritBoss getActiveBoss() {
        if (activeBoss != null && activeBoss.isAlive()) {
            return activeBoss;
        }

        return null;
    }

    public BossFightState getState() {
        return state;
    }

    public boolean isActive() {
        return state != BossFightState.INACTIVE && state != BossFightState.FINISHED;
    }

    /**
     * @brief Descrie rolul clasei BossFightState in arhitectura jocului
     */
    public enum BossFightState {
        INACTIVE,
        PLAYER_ENTERING_ARENA,
        SPAWNING_PHASE_1,
        PHASE_1,
        PHASE_1_FINISHED,
        PHASE_2_INTRO,
        PHASE_2,
        FINISHED
    }
}
