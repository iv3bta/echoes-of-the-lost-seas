package PaooGame.entity.npc;

import PaooGame.graphics.Assets;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

/**
 * @brief Reprezinta un personaj non-jucator cu dialog si conditii de afisare
 */
public class Npc {
    private static final int FRAME_DELAY = 9;

    private final float x;
    private final float y;
    private final BufferedImage[] idleFrames;

    private int currentFrameIndex;
    private int frameTimer;

    public Npc(float x, float y, BufferedImage[] idleFrames) {
        this.x = x;
        this.y = y;
        this.idleFrames = idleFrames;
        this.currentFrameIndex = 0;
        this.frameTimer = 0;
    }

    /**
     * @brief Actualizeaza starea obiectului pentru cadrul curent si aplica efectele dependente de timp
     */
    public void tick() {
        if (idleFrames == null || idleFrames.length <= 1) {
            return;
        }

        frameTimer++;

        if (frameTimer >= FRAME_DELAY) {
            frameTimer = 0;
            currentFrameIndex = (currentFrameIndex + 1) % idleFrames.length;
        }
    }

    /**
     * @brief Deseneaza obiectul pe contextul grafic primit, folosind pozitiile si resursele curente
     * @param g contextul grafic pe care se deseneaza elementul
     * @param cameraX valoarea folosita de metoda in logica descrisa
     */
    public void render(Graphics g, int cameraX) {
        if (g == null || idleFrames == null || idleFrames.length == 0) {
            return;
        }

        BufferedImage currentFrame = idleFrames[currentFrameIndex];

        if (currentFrame == null) {
            return;
        }

        g.drawImage(
                currentFrame,
                (int) x - cameraX,
                (int) y,
                Assets.PLAYER_FRAME_WIDTH,
                Assets.PLAYER_FRAME_HEIGHT,
                null
        );
    }
}