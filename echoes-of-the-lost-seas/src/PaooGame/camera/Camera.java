package PaooGame.camera;

import PaooGame.entity.player.Player;
import PaooGame.map.GameMap;
import PaooGame.tile.Tile;

import java.util.Random;

/**
 * @brief Calculeaza offset-ul de desenare astfel incat camera sa urmareasca jucatorul fara sa iasa din harta
 */
public class Camera {
    private float x;

    private final Random random;

    private int shakeDuration;
    private int shakeTimer;
    private int shakeIntensity;
    private int shakeOffsetX;
    private int shakeOffsetY;

    public Camera() {
        this.x = 0;
        this.random = new Random();

        this.shakeDuration = 0;
        this.shakeTimer = 0;
        this.shakeIntensity = 0;
        this.shakeOffsetX = 0;
        this.shakeOffsetY = 0;
    }

    /**
     * @brief Gestioneaza o portiune importanta a logicii clasei, unde mai multe stari trebuie pastrate sincronizate
     * @param player jucatorul folosit pentru interactiuni sau urmarire
     * @param map harta pe care se fac verificarile
     * @param windowWidth valoarea folosita de metoda in logica descrisa
     */
    public void follow(Player player, GameMap map, int windowWidth) {
        if (player == null || map == null) {
            return;
        }

        x = player.getX() - windowWidth / 2.0f + player.getWidth() / 2.0f;

        if (x < 0) {
            x = 0;
        }

        float maxX = map.getWidth() * Tile.TILE_WIDTH - windowWidth;

        if (maxX < 0) {
            maxX = 0;
        }

        if (x > maxX) {
            x = maxX;
        }
    }

    public void updateShake() {
        if (shakeTimer > 0) {
            shakeTimer--;

            float progress = shakeDuration == 0 ? 0 : (float) shakeTimer / shakeDuration;
            int currentIntensity = Math.max(1, (int) (shakeIntensity * progress));

            shakeOffsetX = random.nextInt(currentIntensity * 2 + 1) - currentIntensity;
            shakeOffsetY = random.nextInt(currentIntensity * 2 + 1) - currentIntensity;
        } else {
            shakeOffsetX = 0;
            shakeOffsetY = 0;
        }
    }

    public void startShake(int duration, int intensity) {
        if (duration <= 0 || intensity <= 0) {
            return;
        }

        this.shakeDuration = duration;
        this.shakeTimer = duration;
        this.shakeIntensity = intensity;
    }

    public boolean isShaking() {
        return shakeTimer > 0;
    }

    public int getX() {
        return (int) x + shakeOffsetX;
    }

    public float getRawX() {
        return x + shakeOffsetX;
    }

    public int getShakeOffsetX() {
        return shakeOffsetX;
    }

    public int getShakeOffsetY() {
        return shakeOffsetY;
    }

    public void stopShake() {
        shakeDuration = 0;
        shakeTimer = 0;
        shakeIntensity = 0;
        shakeOffsetX = 0;
        shakeOffsetY = 0;
    }

    public void reset() {
        x = 0;
        stopShake();
    }
}