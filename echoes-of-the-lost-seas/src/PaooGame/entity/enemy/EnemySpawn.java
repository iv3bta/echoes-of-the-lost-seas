package PaooGame.entity.enemy;

/**
 * @brief Descrie rolul clasei EnemySpawn in arhitectura jocului
 */
public class EnemySpawn {
    private final EnemyType type;
    private final float x;
    private final float y;

    public EnemySpawn(EnemyType type, float x, float y) {
        if (type == null) {
            throw new IllegalArgumentException("Enemy type cannot be null.");
        }

        this.type = type;
        this.x = x;
        this.y = y;
    }

    public EnemyType getType() {
        return type;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }
}