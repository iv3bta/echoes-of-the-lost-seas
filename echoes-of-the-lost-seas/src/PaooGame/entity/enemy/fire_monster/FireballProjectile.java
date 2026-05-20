package PaooGame.entity.enemy.fire_monster;

import PaooGame.core.Game;
import PaooGame.entity.player.Player;
import PaooGame.graphics.Assets;
import PaooGame.map.GameMap;
import PaooGame.tile.Tile;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * @brief Proiectil tras de monstrul de foc, cu miscare si coliziuni proprii
 */
public class FireballProjectile {
    private static final int WIDTH = 16;
    private static final int HEIGHT = 16;

    private static final int DRAW_WIDTH = 32;
    private static final int DRAW_HEIGHT = 32;

    private static final float SPEED = 2.0f;
    private static final int ANIMATION_SPEED = 6;

    private final Game game;
    private final boolean movingRight;

    private float x;
    private float y;

    private boolean active;

    private int animTick;
    private int animIndex;

    public FireballProjectile(Game game, float x, float y, boolean movingRight) {
        this.game = game;
        this.x = x;
        this.y = y;
        this.movingRight = movingRight;

        this.active = true;

        this.animTick = 0;
        this.animIndex = 0;
    }

    /**
     * @brief Actualizeaza starea obiectului pentru cadrul curent si aplica efectele dependente de timp
     */
    public void tick() {
        if (!active) {
            return;
        }

        x += movingRight ? SPEED : -SPEED;

        updateAnimation();
        checkTileCollision();
        checkMapBounds();
        checkPlayerCollision();
    }

    private void updateAnimation() {
        BufferedImage[] animation = getAnimation();

        if (animation == null || animation.length == 0) {
            animIndex = 0;
            animTick = 0;
            return;
        }

        animTick++;

        if (animTick >= ANIMATION_SPEED) {
            animTick = 0;
            animIndex++;

            if (animIndex >= animation.length) {
                animIndex = 0;
            }
        }
    }

    private BufferedImage[] getAnimation() {
        return movingRight ? Assets.fireballRight : Assets.fireballLeft;
    }

    private void checkTileCollision() {
        if (collisionWithTile((int) x, (int) y)
                || collisionWithTile((int) (x + WIDTH - 1), (int) y)
                || collisionWithTile((int) x, (int) (y + HEIGHT - 1))
                || collisionWithTile((int) (x + WIDTH - 1), (int) (y + HEIGHT - 1))) {
            active = false;
        }
    }

    private boolean collisionWithTile(int futureX, int futureY) {
        if (game == null) {
            return false;
        }

        GameMap map = game.getMap();

        if (map == null) {
            return false;
        }

        int tileX = futureX / Tile.TILE_WIDTH;
        int tileY = futureY / Tile.TILE_HEIGHT;

        return map.isSolidTile(tileX, tileY);
    }

    private void checkMapBounds() {
        if (game == null) {
            return;
        }

        GameMap map = game.getMap();

        if (map == null) {
            return;
        }

        int mapWidth = map.getWidth() * Tile.TILE_WIDTH;
        int mapHeight = map.getHeight() * Tile.TILE_HEIGHT;

        if (x + WIDTH < 0 || x > mapWidth || y + HEIGHT < 0 || y > mapHeight) {
            active = false;
        }
    }

    private void checkPlayerCollision() {
        if (game == null) {
            return;
        }

        Player player = game.getPlayer();

        if (player == null) {
            return;
        }

        if (getCollisionBounds().intersects(player.getCollisionBounds())) {
            player.takeDamage((int) x);
            active = false;
        }
    }

    /**
     * @brief Deseneaza obiectul pe contextul grafic primit, folosind pozitiile si resursele curente
     * @param g contextul grafic pe care se deseneaza elementul
     * @param cameraX valoarea folosita de metoda in logica descrisa
     */
    public void render(Graphics g, int cameraX) {
        if (g == null || !active) {
            return;
        }

        BufferedImage frame = getCurrentFrame();

        int drawX = (int) (x - cameraX);
        int drawY = (int) y;

        if (frame != null) {
            g.drawImage(frame, drawX, drawY, DRAW_WIDTH, DRAW_HEIGHT, null);
            return;
        }

        g.setColor(Color.ORANGE);
        g.fillOval(drawX, drawY, WIDTH, HEIGHT);
    }

    private BufferedImage getCurrentFrame() {
        BufferedImage[] animation = getAnimation();

        if (animation == null || animation.length == 0) {
            return null;
        }

        if (animIndex < 0 || animIndex >= animation.length) {
            animIndex = 0;
        }

        return animation[animIndex];
    }

    public Rectangle getCollisionBounds() {
        return new Rectangle((int) x, (int) y, WIDTH, HEIGHT);
    }

    public boolean isActive() {
        return active;
    }
}