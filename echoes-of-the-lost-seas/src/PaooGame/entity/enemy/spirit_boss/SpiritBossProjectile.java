package PaooGame.entity.enemy.spirit_boss;

import PaooGame.core.Game;
import PaooGame.entity.player.Player;
import PaooGame.graphics.Assets;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * @brief Proiectil folosit in lupta cu boss-ul, gestionat separat pentru claritate
 */
public class SpiritBossProjectile {
    public static final int DEFAULT_WIDTH = 28;
    public static final int DEFAULT_HEIGHT = 28;

    private static final int DRAW_WIDTH = 48;
    private static final int DRAW_HEIGHT = 48;
    private static final int DESPAWN_BUFFER = 80;
    private static final int ANIMATION_SPEED = 6;

    private final Game game;

    private float x;
    private float y;
    private final float velocityX;
    private final float velocityY;

    private final int width;
    private final int height;
    private final int damage;

    private boolean active;

    private int animationTick;
    private int animationIndex;

    public SpiritBossProjectile(Game game, float x, float y, float velocityX, float velocityY, int width, int height, int damage) {
        this.game = game;
        this.x = x;
        this.y = y;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.width = width;
        this.height = height;
        this.damage = damage;
        this.active = true;
        this.animationTick = 0;
        this.animationIndex = 0;
    }

    /**
     * @brief Actualizeaza starea obiectului pentru cadrul curent si aplica efectele dependente de timp
     */
    public void tick() {
        if (!active) {
            return;
        }

        x += velocityX;
        y += velocityY;

        updateAnimation();
        checkPlayerCollision();
        checkScreenBounds();
    }

    private void updateAnimation() {
        BufferedImage[] animation = Assets.finalBossProjectile;

        if (animation == null || animation.length == 0) {
            animationIndex = 0;
            animationTick = 0;
            return;
        }

        animationTick++;

        if (animationTick >= ANIMATION_SPEED) {
            animationTick = 0;
            animationIndex++;

            if (animationIndex >= animation.length) {
                animationIndex = 0;
            }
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
            player.takeDamage((int) x, damage);
            active = false;
        }
    }

    /**
     * @brief Rezolva verificari de coliziune sau limite, parte sensibila pentru deplasarea corecta in harta
     */
    private void checkScreenBounds() {
        if (game == null || game.getWnd() == null || game.getCamera() == null) {
            return;
        }

        int cameraX = game.getCamera().getX();
        int screenWidth = game.getWnd().GetWndWidth();
        int screenHeight = game.getWnd().GetWndHeight();

        float minX = cameraX - DESPAWN_BUFFER;
        float maxX = cameraX + screenWidth + DESPAWN_BUFFER;
        float minY = -DESPAWN_BUFFER;
        float maxY = screenHeight + DESPAWN_BUFFER;

        if (x + width < minX || x > maxX || y + height < minY || y > maxY) {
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

        int drawX = (int) (x - cameraX) - (DRAW_WIDTH - width) / 2;
        int drawY = (int) y - (DRAW_HEIGHT - height) / 2;

        BufferedImage frame = getCurrentFrame();

        if (frame != null) {
            g.drawImage(frame, drawX, drawY, DRAW_WIDTH, DRAW_HEIGHT, null);
            return;
        }

        g.setColor(Color.CYAN);
        g.fillOval(drawX, drawY, DRAW_WIDTH, DRAW_HEIGHT);
    }

    private BufferedImage getCurrentFrame() {
        BufferedImage[] animation = Assets.finalBossProjectile;

        if (animation == null || animation.length == 0) {
            return null;
        }

        if (animationIndex < 0 || animationIndex >= animation.length) {
            animationIndex = 0;
        }

        return animation[animationIndex];
    }

    public Rectangle getCollisionBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    public boolean isActive() {
        return active;
    }

    public int getDamage() {
        return damage;
    }
}
