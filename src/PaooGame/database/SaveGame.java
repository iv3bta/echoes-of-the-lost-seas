package PaooGame.database;

/**
 * @brief Model simplu pentru datele salvate despre progresul jucatorului
 */
public class SaveGame {
    private final int level;
    private final float playerX;
    private final float playerY;
    private final int lives;
    private final int wood;
    private final int rope;
    private final int remainingTime;
    private final int score;

    public SaveGame(int level, float playerX, float playerY, int lives,
                    int wood, int rope, int remainingTime, int score) {
        this.level = level;
        this.playerX = playerX;
        this.playerY = playerY;
        this.lives = lives;
        this.wood = wood;
        this.rope = rope;
        this.remainingTime = remainingTime;
        this.score = score;
    }

    public int getLevel() {
        return level;
    }

    public float getPlayerX() {
        return playerX;
    }

    public float getPlayerY() {
        return playerY;
    }

    public int getLives() {
        return lives;
    }

    public int getWood() {
        return wood;
    }

    public int getRope() {
        return rope;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public int getScore() {
        return score;
    }
}
