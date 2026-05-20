package PaooGame.entity.enemy;

import PaooGame.core.Game;
import PaooGame.entity.enemy.fire_monster.FireMonster;
import PaooGame.entity.enemy.frozen_guardian.FrozenGuardian;
import PaooGame.entity.enemy.spirit_boss.SpiritBoss;
import PaooGame.entity.enemy.yeti.Yeti;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Construieste instante concrete de inamici plecand de la tipul si pozitia de spawn
 */
public final class EnemyFactory {
    private EnemyFactory() {
    }

    /**
     * @brief Creeaza obiecte de gameplay pe baza configuratiei primite, izoland logica de instantiere
     * @param game instanta principala a jocului, folosita pentru acces la resurse si stare
     * @param type tipul obiectului care trebuie creat
     * @param x coordonata X in lume sau pe ecran, in functie de context
     * @param y coordonata Y in lume sau pe ecran, in functie de context
     * @return rezultatul operatiei sau informatia calculata de metoda
     */
    public static Enemy createEnemy(Game game, EnemyType type, float x, float y) {
        if (game == null) {
            throw new IllegalArgumentException("Game cannot be null.");
        }

        if (type == null) {
            throw new IllegalArgumentException("Enemy type cannot be null.");
        }

        switch (type) {
            case FIRE_MONSTER:
                return new FireMonster(game, x, y);

            case FROZEN_GUARDIAN:
                return new FrozenGuardian(game, x, y);

            case YETI:
                return new Yeti(game, x, y);

            case SPIRIT_BOSS:
                return new SpiritBoss(game, x, y);

            default:
                throw new IllegalArgumentException("Unsupported enemy type: " + type);
        }
    }

    public static List<Enemy> createEnemies(Game game, List<EnemySpawn> enemySpawns) {
        List<Enemy> enemies = new ArrayList<>();

        if (enemySpawns == null) {
            return enemies;
        }

        for (EnemySpawn spawn : enemySpawns) {
            if (spawn == null) {
                continue;
            }

            enemies.add(createEnemy(game, spawn.getType(), spawn.getX(), spawn.getY()));
        }

        return enemies;
    }
}